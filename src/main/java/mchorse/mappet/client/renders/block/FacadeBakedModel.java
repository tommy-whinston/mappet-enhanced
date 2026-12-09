package mchorse.mappet.client.renders.block;

import mchorse.mappet.Mappet;
import mchorse.mappet.mixins.SpriteContentsAccessor;
import mchorse.mappet.tile.TileFacade;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Chunk-baked facade model.
 *
 * <p>Indium (and Fabric's own renderer) call {@link #emitBlockQuads}, so the
 * facade is baked straight into chunk meshes. Sodium without Indium ignores
 * that hook and only reads {@link #getQuads}; in that case the mod switches
 * to {@code FacadeFallbackRenderer} and this model emits no block quads at
 * all, so the plain purple facade skin doesn't cover the real materials.</p>
 *
 * <p>Faces are routed to solid, cutout or translucent materials depending on
 * the pixels of the applied texture. That keeps transparent facades working
 * instead of turning their alpha into opaque purple or black pixels.</p>
 */
public class FacadeBakedModel implements BakedModel, FabricBakedModel
{
    private static final Map<SpriteKey, FaceTexture> FACE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Sprite, FaceLayer> SPRITE_LAYER_CACHE = new ConcurrentHashMap<>();
    private static final Map<FaceLayer, RenderMaterial> MATERIAL_CACHE = new ConcurrentHashMap<>();
    private static final Object MATERIAL_LOCK = new Object();

    private static boolean fallbackRendererActive;

    public enum FaceLayer
    {
        OPAQUE, CUTOUT, TRANSLUCENT
    }

    public record FaceTexture(Sprite sprite, FaceLayer layer) {}

    private record SpriteKey(BlockState state, Direction sourceFace) {}

    private final BakedModel fallback;

    /** Enabled on Sodium clients without Indium, which can't use FabricBakedModel. */
    public static void setFallbackRendererActive(boolean active)
    {
        fallbackRendererActive = active;
    }

    public static boolean isFallbackRendererActive()
    {
        return fallbackRendererActive;
    }

    public FacadeBakedModel(BakedModel fallback)
    {
        this.fallback = fallback;
    }

    @Override
    public boolean isVanillaAdapter()
    {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockRenderView view, BlockState state, BlockPos pos, Supplier<Random> randomSupplier, RenderContext context)
    {
        Object renderData = ((FabricBlockView) view).getBlockEntityRenderData(pos);

        if (!(renderData instanceof TileFacade.FacadeRenderData))
        {
            /*
             * Some renderers (Sodium/Iris/Axiom combinations, for example) do
             * not expose Fabric's render data attachment. Reading the block
             * entity directly keeps facades textured instead of falling back
             * to the plain facade model.
             */
            if (view.getBlockEntity(pos) instanceof TileFacade tile)
            {
                renderData = tile.getRenderData();
            }
        }

        if (!(renderData instanceof TileFacade.FacadeRenderData facadeData))
        {
            context.fallbackConsumer().accept(this.fallback);
            return;
        }

        QuadEmitter emitter = context.getEmitter();

        for (Direction targetFace : Direction.values())
        {
            if (context.isFaceCulled(targetFace))
            {
                continue;
            }

            TileFacade.FaceRenderData faceData = facadeData.faces()[targetFace.getId()];
            BlockState material = faceData.state();

            if (material == null || material.isAir())
            {
                continue;
            }

            FaceTexture texture = resolveFaceTexture(material, faceData.sourceFace(), randomSupplier.get());

            if (texture == null)
            {
                continue;
            }

            RenderMaterial renderMaterial = materialFor(texture.layer());

            if (renderMaterial != null)
            {
                emitter.material(renderMaterial);
            }

            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(texture.sprite(), MutableQuadView.BAKE_LOCK_UV)
                .color(-1, -1, -1, -1)
                .colorIndex(-1)
                .emit();
        }
    }

    /** Sprite painted on a facade face rendered out of given material and its source face. */
    public static Sprite resolveFaceSprite(BlockState material, Direction sourceFace, Random random)
    {
        FaceTexture texture = resolveFaceTexture(material, sourceFace, random);

        return texture == null ? null : texture.sprite();
    }

    /** Sprite and alpha class painted on a facade face. */
    public static FaceTexture resolveFaceTexture(BlockState material, Direction sourceFace, Random random)
    {
        if (material == null || material.isAir())
        {
            return null;
        }

        SpriteKey key = new SpriteKey(material, sourceFace);
        FaceTexture cached = FACE_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        BakedModel sourceModel = MinecraftClient.getInstance().getBlockRenderManager().getModel(material);
        BakedQuad sourceQuad = firstQuad(sourceModel, material, sourceFace, random);
        Sprite sprite = sourceQuad == null ? sourceModel.getParticleSprite() : sourceQuad.getSprite();

        if (sprite == null)
        {
            return null;
        }

        FaceTexture texture = new FaceTexture(sprite, resolveLayer(material, sprite));

        /* Keep the cache bounded for heavily modded packs. */
        if (FACE_CACHE.size() > 16384)
        {
            FACE_CACHE.clear();
        }

        FACE_CACHE.put(key, texture);

        return texture;
    }

    /** Whether a facade face is fully opaque and may safely hide the neighbour's face. */
    public static boolean isFaceOpaque(BlockState material, Direction sourceFace)
    {
        if (material == null || material.isAir())
        {
            return false;
        }

        FaceTexture texture = resolveFaceTexture(material, sourceFace, Random.create());

        return texture != null && texture.layer() == FaceLayer.OPAQUE;
    }

    /** Called when block models are reloaded, so cached sprites never outlive their atlas. */
    public static void clearSpriteCache()
    {
        FACE_CACHE.clear();
        SPRITE_LAYER_CACHE.clear();
        MATERIAL_CACHE.clear();
    }

    /** Sprite used by step/break particles on a facade: the texture of requested side's material. */
    public static Sprite getFacadeSideSprite(TileFacade tile, Direction side)
    {
        FaceTexture texture = getFacadeSideTexture(tile, side);

        return texture == null ? null : texture.sprite();
    }

    /** Sprite and alpha class of requested facade side. */
    public static FaceTexture getFacadeSideTexture(TileFacade tile, Direction side)
    {
        BlockState material = tile.getMaterial(side);

        if (material == null || material.isAir())
        {
            return null;
        }

        return resolveFaceTexture(material, tile.getSourceFace(side), Random.create());
    }

    /**
     * Particle sprite for a facade. Prefer the face the particle belongs to,
     * but fall back to any textured face when that side is empty. Otherwise
     * running on a facade with an empty top face shows the plain facade skin.
     */
    public static Sprite getFacadeParticleSprite(TileFacade tile, Direction preferredSide)
    {
        Sprite sprite = getFacadeSideSprite(tile, preferredSide);

        if (sprite != null)
        {
            return sprite;
        }

        for (Direction side : Direction.values())
        {
            sprite = getFacadeSideSprite(tile, side);

            if (sprite != null)
            {
                return sprite;
            }
        }

        return null;
    }

    private static FaceLayer resolveLayer(BlockState material, Sprite sprite)
    {
        RenderLayer blockLayer = RenderLayers.getBlockLayer(material);

        if (blockLayer == RenderLayer.getTranslucent()
            || blockLayer == RenderLayer.getTranslucentMovingBlock()
            || blockLayer == RenderLayer.getTranslucentNoCrumbling())
        {
            return FaceLayer.TRANSLUCENT;
        }

        return SPRITE_LAYER_CACHE.computeIfAbsent(sprite, FacadeBakedModel::scanSpriteAlpha);
    }

    private static FaceLayer scanSpriteAlpha(Sprite sprite)
    {
        try
        {
            SpriteContents contents = sprite.getContents();
            NativeImage image = ((SpriteContentsAccessor) (Object) contents).mappet$getImage();
            boolean transparent = false;

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int alpha = (image.getColor(x, y) >>> 24) & 0xFF;

                    if (alpha == 0)
                    {
                        transparent = true;
                    }
                    else if (alpha < 0xFF)
                    {
                        return FaceLayer.TRANSLUCENT;
                    }
                }
            }

            return transparent ? FaceLayer.CUTOUT : FaceLayer.OPAQUE;
        }
        catch (Exception ignored)
        {
            /* A sprite may be released during a resource reload. Cutout is safe. */
            return FaceLayer.CUTOUT;
        }
    }

    private static RenderMaterial materialFor(FaceLayer layer)
    {
        RenderMaterial cached = MATERIAL_CACHE.get(layer);

        if (cached != null)
        {
            return cached;
        }

        Renderer renderer = RendererAccess.INSTANCE.getRenderer();

        if (renderer == null)
        {
            return null;
        }

        synchronized (MATERIAL_LOCK)
        {
            cached = MATERIAL_CACHE.get(layer);

            if (cached == null)
            {
                MaterialFinder finder = renderer.materialFinder();
                finder.clear();
                finder.blendMode(switch (layer)
                {
                    case OPAQUE -> BlendMode.SOLID;
                    case CUTOUT -> BlendMode.CUTOUT;
                    case TRANSLUCENT -> BlendMode.TRANSLUCENT;
                });
                cached = finder.find();
                MATERIAL_CACHE.put(layer, cached);
            }
        }

        return cached;
    }

    private static BakedQuad firstQuad(BakedModel model, BlockState state, Direction face, Random random)
    {
        List<BakedQuad> quads = model.getQuads(state, face, random);

        if (!quads.isEmpty())
        {
            return quads.get(0);
        }

        for (BakedQuad quad : model.getQuads(state, null, random))
        {
            if (quad.getFace() == face)
            {
                return quad;
            }
        }

        return null;
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<Random> randomSupplier, RenderContext context)
    {
        net.minecraft.nbt.NbtCompound tag = net.minecraft.item.BlockItem.getBlockEntityNbt(stack);

        if (tag == null)
        {
            context.fallbackConsumer().accept(this.fallback);
            return;
        }

        QuadEmitter emitter = context.getEmitter();
        int emitted = 0;

        for (Direction targetFace : Direction.values())
        {
            net.minecraft.nbt.NbtCompound face = tag.getCompound(targetFace.getName());
            BlockState material = net.minecraft.nbt.NbtHelper.toBlockState(
                net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));

            if (material.isAir())
            {
                continue;
            }

            Direction sourceFace = Direction.byId(face.getInt("SourceFace"));
            FaceTexture texture = resolveFaceTexture(material, sourceFace, randomSupplier.get());

            if (texture == null)
            {
                continue;
            }

            RenderMaterial renderMaterial = materialFor(texture.layer());

            if (renderMaterial != null)
            {
                emitter.material(renderMaterial);
            }

            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(texture.sprite(), MutableQuadView.BAKE_LOCK_UV)
                .color(-1, -1, -1, -1)
                .colorIndex(-1)
                .emit();
            emitted++;
        }

        /*
         * Picking a pristine facade copies its NBT with all six faces air,
         * so nothing above produced any geometry. Render such stacks with
         * the plain facade skin instead of turning the item invisible.
         */
        if (emitted == 0)
        {
            context.fallbackConsumer().accept(this.fallback);
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, Random random)
    {
        /*
         * Only suppress the block model. The item model is still rendered
         * through getQuads by a few third-party item renderers, and the
         * fallback renderer only replaces facade blocks in the world.
         */
        if (fallbackRendererActive && state != null && state.getBlock() == Mappet.facadeBlock)
        {
            return Collections.emptyList();
        }

        return this.fallback.getQuads(state, face, random);
    }

    @Override public boolean useAmbientOcclusion() { return this.fallback.useAmbientOcclusion(); }
    @Override public boolean hasDepth() { return this.fallback.hasDepth(); }
    @Override public boolean isSideLit() { return this.fallback.isSideLit(); }
    @Override public boolean isBuiltin() { return this.fallback.isBuiltin(); }
    @Override public Sprite getParticleSprite() { return this.fallback.getParticleSprite(); }
    @Override public ModelTransformation getTransformation() { return this.fallback.getTransformation(); }
    @Override public ModelOverrideList getOverrides() { return this.fallback.getOverrides(); }
}
