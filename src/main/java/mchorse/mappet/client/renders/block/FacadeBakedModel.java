package mchorse.mappet.client.renders.block;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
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
 */
public class FacadeBakedModel implements BakedModel, FabricBakedModel
{
    private static final Map<SpriteKey, Sprite> SPRITE_CACHE = new ConcurrentHashMap<>();

    private static boolean fallbackRendererActive;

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

            Sprite sprite = resolveFaceSprite(material, faceData.sourceFace(), randomSupplier.get());

            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(sprite, MutableQuadView.BAKE_LOCK_UV)
                .color(-1, -1, -1, -1)
                .colorIndex(-1)
                .emit();
        }
    }

    /** Sprite painted on a facade face rendered out of given material and its source face. */
    public static Sprite resolveFaceSprite(BlockState material, Direction sourceFace, Random random)
    {
        SpriteKey key = new SpriteKey(material, sourceFace);
        Sprite cached = SPRITE_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        BakedModel sourceModel = MinecraftClient.getInstance().getBlockRenderManager().getModel(material);
        BakedQuad sourceQuad = firstQuad(sourceModel, material, sourceFace, random);
        Sprite sprite = sourceQuad == null ? sourceModel.getParticleSprite() : sourceQuad.getSprite();

        if (sprite != null)
        {
            /* Keep the cache bounded for heavily modded packs. */
            if (SPRITE_CACHE.size() > 16384)
            {
                SPRITE_CACHE.clear();
            }

            SPRITE_CACHE.put(key, sprite);
        }

        return sprite;
    }

    /** Called when block models are reloaded, so cached sprites never outlive their atlas. */
    public static void clearSpriteCache()
    {
        SPRITE_CACHE.clear();
    }

    /** Sprite used by step/break particles on a facade: the texture of requested side's material. */
    public static Sprite getFacadeSideSprite(TileFacade tile, Direction side)
    {
        BlockState material = tile.getMaterial(side);

        if (material == null || material.isAir())
        {
            return null;
        }

        return resolveFaceSprite(material, tile.getSourceFace(side), Random.create());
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

            if (material.isAir()) continue;
            Direction sourceFace = Direction.byId(face.getInt("SourceFace"));
            BakedModel sourceModel = MinecraftClient.getInstance().getBlockRenderManager().getModel(material);
            BakedQuad sourceQuad = firstQuad(sourceModel, material, sourceFace, randomSupplier.get());
            Sprite sprite = sourceQuad == null ? sourceModel.getParticleSprite() : sourceQuad.getSprite();
            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(sprite, MutableQuadView.BAKE_LOCK_UV)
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
