package mchorse.mappet.client.renders.block;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.CustomBlockTint;
import mchorse.mappet.client.renders.tile.FacadeCustomTextureRenderer;
import mchorse.mappet.mixins.MinecraftClientAccessor;
import mchorse.mappet.mixins.SpriteContentsAccessor;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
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
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalConnectingBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.WallMountLocation;
import net.minecraft.block.enums.WallShape;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Chunk-baked facade model.
 *
 * <p>Indium (and Fabric's own renderer) call {@link #emitBlockQuads}, so the
 * facade is baked straight into chunk meshes. Indium is a required client
 * dependency, so that hook is always available where facades are rendered.</p>
 *
 * <p>Faces are routed to solid, cutout or translucent materials depending on
 * the pixels of the applied texture. That keeps transparent facades working
 * instead of turning their alpha into opaque purple or black pixels.</p>
 *
 * <p>Slabs and stairs copy the geometry of the matching vanilla model, so
 * corners, overhangs and UVs are the same as vanilla. Faces that use a direct
 * texture (instead of a block material) are skipped here and drawn by
 * {@link FacadeCustomTextureRenderer}, because those images are not in the
 * block atlas.</p>
 */
public class FacadeBakedModel implements BakedModel, FabricBakedModel
{
    private static final Map<BlockState, FaceTexture[]> FACE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Sprite, FaceLayer> SPRITE_LAYER_CACHE = new ConcurrentHashMap<>();
    private static final Map<FaceLayer, RenderMaterial> MATERIAL_CACHE = new ConcurrentHashMap<>();
    private static final Map<BlockState, TemplateQuads> TEMPLATE_QUADS_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Sprite> ATLAS_SPRITE_CACHE = new ConcurrentHashMap<>();
    private static final Set<Identifier> ATLAS_SPRITE_MISSES = ConcurrentHashMap.newKeySet();
    private static final Map<Identifier, FaceTexture> DIRECT_TEXTURE_CACHE = new ConcurrentHashMap<>();
    private static final FaceTexture DIRECT_TEXTURE_MISSING = new FaceTexture(null, FaceLayer.OPAQUE, -1);
    private static final Object MATERIAL_LOCK = new Object();
    private static volatile int SPRITE_GENERATION;

    public enum FaceLayer
    {
        OPAQUE, CUTOUT, TRANSLUCENT
    }

    public record FaceTexture(Sprite sprite, FaceLayer layer, int colorIndex) {}
    public record FacadeParticle(Sprite sprite, Identifier texture, int tint) {}

    private record TemplateQuads(List<List<BakedQuad>> groups)
    {
        List<BakedQuad> get(Direction direction)
        {
            return this.groups.get(direction == null ? 6 : direction.getId());
        }
    }
    private record EmittedFace(Sprite sprite, RenderMaterial material, int tint) {}

    private final BakedModel fallback;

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

        if (FacadeMeshRenderer.emitBlock(emitter, facadeData, state, view, pos, randomSupplier))
        {
            return;
        }

        FacadeForm form = FacadeForm.of(state);

        if (form == FacadeForm.FULL)
        {
            this.emitFullBlock(facadeData, emitter, randomSupplier, context, view, pos);
        }
        else
        {
            this.emitTemplateQuads(BlockFacade.template(state), facadeData, emitter, randomSupplier, view, pos);
        }
    }

    private void emitFullBlock(TileFacade.FacadeRenderData facadeData, QuadEmitter emitter, Supplier<Random> randomSupplier, RenderContext context, BlockRenderView view, BlockPos pos)
    {
        for (Direction targetFace : Direction.values())
        {
            if (context.isFaceCulled(targetFace))
            {
                continue;
            }

            TileFacade.FaceRenderData faceData = facadeData.faces()[targetFace.getId()];
            FaceTexture texture;
            int tint;

            if (faceData.texture() != null)
            {
                texture = resolveDirectTexture(faceData.texture());

                if (texture == null)
                {
                    /* Not in the block atlas: drawn by the block entity renderer. */
                    continue;
                }

                tint = -1;
            }
            else
            {
                BlockState material = faceData.state();

                if (material == null || material.isAir())
                {
                    continue;
                }

                texture = resolveFaceTexture(material, faceData.sourceFace(), randomSupplier.get());

                if (texture == null)
                {
                    continue;
                }

                tint = resolveTintColor(material, texture, view, pos);
            }

            RenderMaterial renderMaterial = materialFor(texture.layer());

            if (renderMaterial != null)
            {
                emitter.material(renderMaterial);
            }

            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(texture.sprite(), MutableQuadView.BAKE_LOCK_UV)
                .color(tint, tint, tint, tint)
                .colorIndex(-1)
                .emit();
        }
    }

    /**
     * Emits the quads of a vanilla geometry template (stone slab/stairs) with
     * the facade's per-face sprites substituted. Vanilla UVs are kept, so
     * stairs look identical to their vanilla counterparts.
     */
    private void emitTemplateQuads(BlockState templateState, TileFacade.FacadeRenderData facadeData, QuadEmitter emitter, Supplier<Random> randomSupplier, BlockRenderView view, BlockPos pos)
    {
        BlockState fallbackMaterial = dominantMaterial(facadeData);

        if (!hasDrawableFace(facadeData, fallbackMaterial))
        {
            return;
        }

        TemplateQuads templateQuads = getTemplateQuads(templateState);
        EmittedFace[] resolved = new EmittedFace[6];
        boolean[] done = new boolean[6];

        for (Direction direction : Direction.values())
        {
            this.emitTemplateList(templateQuads.get(direction), facadeData, emitter, randomSupplier, fallbackMaterial, view, pos,
                direction, resolved, done);
        }

        this.emitTemplateList(templateQuads.get(null), facadeData, emitter, randomSupplier, fallbackMaterial, view, pos,
            null, resolved, done);
    }

    private static boolean hasDrawableFace(TileFacade.FacadeRenderData facadeData, BlockState fallbackMaterial)
    {
        for (TileFacade.FaceRenderData faceData : facadeData.faces())
        {
            if (faceData.texture() != null)
            {
                if (resolveDirectTexture(faceData.texture()) != null)
                {
                    return true;
                }

                continue;
            }

            BlockState material = faceData.state();

            if (material == null || material.isAir())
            {
                material = fallbackMaterial;
            }

            if (material != null && !material.isAir())
            {
                return true;
            }
        }

        return false;
    }

    private static TemplateQuads getTemplateQuads(BlockState templateState)
    {
        TemplateQuads cached = TEMPLATE_QUADS_CACHE.get(templateState);

        if (cached != null)
        {
            return cached;
        }

        BakedModel model = MinecraftClient.getInstance().getBlockRenderManager().getModel(templateState);
        Random random = Random.create(42L);
        List<List<BakedQuad>> groups = new ArrayList<>(7);

        for (Direction direction : Direction.values())
        {
            groups.add(model.getQuads(templateState, direction, random));
        }

        groups.add(model.getQuads(templateState, null, random));

        TemplateQuads result = new TemplateQuads(groups);

        if (TEMPLATE_QUADS_CACHE.size() > 4096)
        {
            TEMPLATE_QUADS_CACHE.clear();
        }

        TEMPLATE_QUADS_CACHE.put(templateState, result);

        return result;
    }

    private void emitTemplateList(List<BakedQuad> quads, TileFacade.FacadeRenderData facadeData, QuadEmitter emitter,
        Supplier<Random> randomSupplier, BlockState fallbackMaterial, BlockRenderView view, BlockPos pos, Direction cullFace,
        EmittedFace[] resolved, boolean[] done)
    {
        for (BakedQuad quad : quads)
        {
            Direction face = quad.getFace() != null ? quad.getFace() : quadDirection(quad);

            if (face == null)
            {
                continue;
            }

            int faceId = face.getId();

            if (!done[faceId])
            {
                resolved[faceId] = resolveTemplateFace(facadeData.faces()[faceId], fallbackMaterial, randomSupplier, view, pos);
                done[faceId] = true;
            }

            EmittedFace emitted = resolved[faceId];

            if (emitted == null)
            {
                continue;
            }

            emitter.fromVanilla(quad, emitted.material(), cullFace);

            for (int i = 0; i < 4; i++)
            {
                emitter.uv(i, quadRelU(quad, i), quadRelV(quad, i));
            }

            emitter.spriteBake(emitted.sprite(), MutableQuadView.BAKE_NORMALIZED);
            int tint = emitted.tint();

            emitter.color(tint, tint, tint, tint).colorIndex(-1);
            emitter.emit();
        }
    }

    private static EmittedFace resolveTemplateFace(TileFacade.FaceRenderData faceData, BlockState fallbackMaterial,
        Supplier<Random> randomSupplier, BlockRenderView view, BlockPos pos)
    {
        if (faceData.texture() != null)
        {
            FaceTexture texture = resolveDirectTexture(faceData.texture());

            return texture == null ? null : new EmittedFace(texture.sprite(), materialFor(texture.layer()), -1);
        }

        BlockState material = faceData.state();

        if (material == null || material.isAir())
        {
            material = fallbackMaterial;
        }

        if (material == null || material.isAir())
        {
            return null;
        }

        FaceTexture texture = resolveFaceTexture(material, faceData.sourceFace(), randomSupplier.get());

        if (texture == null)
        {
            return null;
        }

        return new EmittedFace(texture.sprite(), materialFor(texture.layer()), resolveTintColor(material, texture, view, pos));
    }

    /** Sprite painted on a facade face rendered out of given material and its source face. */
    public static Sprite resolveFaceSprite(BlockState material, Direction sourceFace, Random random)
    {
        FaceTexture texture = resolveFaceTexture(material, sourceFace, random);

        return texture == null ? null : texture.sprite();
    }

    /**
     * Biome/block tint for a facade face, as ARGB. Returns white ({@code -1})
     * when the source face does not use a tint. For item/editor contexts both
     * {@code view} and {@code pos} may be {@code null}, in which case the
     * source block's default (non-positional) tint is used.
     */
    public static int resolveTintColor(BlockState material, FaceTexture texture, BlockRenderView view, BlockPos pos)
    {
        if (material == null || texture == null || texture.colorIndex() < 0)
        {
            return -1;
        }

        int color = -1;

        try
        {
            color = MinecraftClient.getInstance().getBlockColors().getColor(material, view, pos, texture.colorIndex());
        }
        catch (RuntimeException ignored)
        {
            /* Modded color providers may require a world and fail with null. */
        }

        if (color == -1 && (view == null || pos == null))
        {
            color = resolveDefaultTintColor(material, texture.colorIndex());
        }

        return color == -1 ? -1 : 0xFF000000 | color;
    }

    /**
     * Default tint used outside the world (item icons, editor previews). The
     * block color provider is queried first, then the corresponding block
     * item's item color provider, and finally the block's map color.
     */
    private static int resolveDefaultTintColor(BlockState material, int colorIndex)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        int color = -1;

        try
        {
            color = mc.getBlockColors().getColor(material, null, null, colorIndex);
        }
        catch (RuntimeException ignored)
        {
        }

        if (color == -1)
        {
            Item item = material.getBlock().asItem();

            if (item != Items.AIR)
            {
                try
                {
                    ItemColors itemColors = ((MinecraftClientAccessor) (Object) mc).mappet$getItemColors();

                    if (itemColors != null)
                    {
                        color = itemColors.getColor(new ItemStack(item), colorIndex);
                    }
                }
                catch (RuntimeException ignored)
                {
                }
            }
        }

        if (color == -1)
        {
            MapColor mapColor = material.getBlock().getDefaultMapColor();

            if (mapColor != null && mapColor != MapColor.CLEAR)
            {
                color = mapColor.color;
            }
        }

        return color;
    }

    /** Sprite and alpha class painted on a facade face. */
    public static FaceTexture resolveFaceTexture(BlockState material, Direction sourceFace, Random random)
    {
        if (material == null || material.isAir())
        {
            return null;
        }

        int faceIndex = sourceFace == null ? 6 : sourceFace.getId();
        FaceTexture[] cached = FACE_CACHE.get(material);

        if (cached != null)
        {
            FaceTexture texture = cached[faceIndex];

            if (texture != null)
            {
                return texture;
            }
        }

        BakedModel sourceModel = MinecraftClient.getInstance().getBlockRenderManager().getModel(material);
        BakedQuad sourceQuad = firstQuad(sourceModel, material, sourceFace, random);
        Sprite sprite = sourceQuad == null ? sourceModel.getParticleSprite() : sourceQuad.getSprite();

        if (sprite == null)
        {
            return null;
        }

        /* Models without geometry (liquids, for example) fall back to tint index 0. */
        FaceTexture texture = new FaceTexture(sprite, resolveLayer(material, sprite), sourceQuad == null ? 0 : sourceQuad.getColorIndex());

        /* Keep the cache bounded for heavily modded packs. */
        if (FACE_CACHE.size() > 16384)
        {
            FACE_CACHE.clear();
        }

        FaceTexture[] slot = cached;

        if (slot == null)
        {
            slot = new FaceTexture[7];
            FaceTexture[] previous = FACE_CACHE.putIfAbsent(material, slot);

            if (previous != null)
            {
                slot = previous;
            }
        }

        slot[faceIndex] = texture;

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

    /** Opacity of a whole facade face, including direct custom textures. */
    public static boolean isFaceOpaque(TileFacade tile, Direction side)
    {
        return isFaceOpaque(tile, side, false);
    }

    /**
     * Opacity of a whole facade face. Partial shapes render their template
     * with the dominant material on an empty face, so culling has to use the
     * same fallback there.
     */
    public static boolean isFaceOpaque(TileFacade tile, Direction side, boolean fallbackDominant)
    {
        Identifier texture = tile.getTexture(side);

        if (texture != null)
        {
            return FacadeTextures.isOpaque(texture);
        }

        BlockState material = tile.getMaterial(side);

        if (fallbackDominant && (material == null || material.isAir()))
        {
            material = tile.getDominantMaterial();
        }

        return isFaceOpaque(material, tile.getSourceFace(side));
    }

    /** Called when block models are reloaded, so cached sprites never outlive their atlas. */
    public static void clearSpriteCache()
    {
        FACE_CACHE.clear();
        SPRITE_LAYER_CACHE.clear();
        MATERIAL_CACHE.clear();
        TEMPLATE_QUADS_CACHE.clear();
        ATLAS_SPRITE_CACHE.clear();
        ATLAS_SPRITE_MISSES.clear();
        DIRECT_TEXTURE_CACHE.clear();
        SPRITE_GENERATION++;
        BlockFacade.clearTemplateCache();
        FacadeTextures.clearCache();
        FacadeCustomTextureRenderer.clearCache();
    }

    /** Incremented whenever atlas sprites are invalidated (resource reload). */
    public static int spriteGeneration()
    {
        return SPRITE_GENERATION;
    }

    /**
     * Face texture and render layer for a direct facade texture when its
     * image is stitched into the block atlas, or {@code null} when it has to
     * be drawn by the direct-texture renderer instead.
     */
    public static FaceTexture resolveDirectTexture(Identifier directTexture)
    {
        if (directTexture == null)
        {
            return null;
        }

        Identifier resolved = FacadeTextures.resolve(directTexture);
        FaceTexture cached = DIRECT_TEXTURE_CACHE.get(resolved);

        if (cached != null)
        {
            return cached == DIRECT_TEXTURE_MISSING ? null : cached;
        }

        FaceTexture texture = resolveDirectAtlasTexture(resolved);

        DIRECT_TEXTURE_CACHE.put(resolved, texture == null ? DIRECT_TEXTURE_MISSING : texture);

        return texture;
    }

    private static FaceTexture resolveDirectAtlasTexture(Identifier resolved)
    {
        Sprite sprite = resolveAtlasSprite(resolved);

        if (sprite == null)
        {
            return null;
        }

        return new FaceTexture(sprite, FacadeTextures.layer(resolved), -1);
    }

    /** Whether a direct facade texture is baked into the chunk mesh rather than drawn by the block entity renderer. */
    public static boolean isDirectTextureBaked(Identifier directTexture)
    {
        return resolveDirectTexture(directTexture) != null;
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
     * Particle sprite and tint for a facade. Prefer the face the particle
     * belongs to, but fall back to any textured face when that side is empty.
     * Otherwise running on a facade with an empty top face shows the plain
     * facade skin.
     */
    public static FacadeParticle getFacadeParticle(TileFacade tile, Direction preferredSide)
    {
        FacadeParticle particle = particleFor(tile, preferredSide);

        if (particle != null)
        {
            return particle;
        }

        for (Direction side : Direction.values())
        {
            if (side == preferredSide)
            {
                continue;
            }

            particle = particleFor(tile, side);

            if (particle != null)
            {
                return particle;
            }
        }

        return null;
    }

    private static FacadeParticle particleFor(TileFacade tile, Direction side)
    {
        Identifier directTexture = tile.getTexture(side);

        if (directTexture != null)
        {
            Identifier resolved = FacadeTextures.resolve(directTexture);
            Sprite atlasSprite = resolveAtlasSprite(resolved);

            if (atlasSprite != null)
            {
                return new FacadeParticle(atlasSprite, null, -1);
            }

            return new FacadeParticle(null, resolved, -1);
        }

        BlockState material = tile.getMaterial(side);

        if (material == null || material.isAir())
        {
            return null;
        }

        FaceTexture texture = resolveFaceTexture(material, tile.getSourceFace(side), Random.create());
        BlockRenderView view = tile.getWorld();

        if (texture == null)
        {
            return null;
        }

        return new FacadeParticle(texture.sprite(), null,
            resolveTintColor(material, texture, view, view == null ? null : tile.getPos()));
    }

    public static Sprite getFacadeParticleSprite(TileFacade tile, Direction preferredSide)
    {
        FacadeParticle particle = getFacadeParticle(tile, preferredSide);

        return particle == null ? null : particle.sprite();
    }

    /**
     * Particle sprite and tint for a custom block: the material or texture
     * painted on the broken face, including the source block's tint.
     */
    public static FacadeParticle getCustomBlockParticle(BlockCustom block, Direction preferredSide, BlockRenderView view,
        BlockPos pos)
    {
        CustomBlockData data = block == null ? null : block.getDefinition();

        if (data == null)
        {
            return null;
        }

        FacadeParticle particle = customBlockParticleFor(block, data, preferredSide, view, pos);

        if (particle != null)
        {
            return particle;
        }

        for (Direction side : Direction.values())
        {
            if (side == preferredSide)
            {
                continue;
            }

            particle = customBlockParticleFor(block, data, side, view, pos);

            if (particle != null)
            {
                return particle;
            }
        }

        return null;
    }

    private static FacadeParticle customBlockParticleFor(BlockCustom block, CustomBlockData data, Direction side,
        BlockRenderView view, BlockPos pos)
    {
        if (side == null)
        {
            return null;
        }

        BlockView blockView = view instanceof BlockView ? (BlockView) view : null;
        int tint = CustomBlockTint.blockFaceTint(block, data, block.getDefaultState(), blockView, pos,
            CustomBlockTint.FACE_TINT_OFFSET + side.getId());

        if (CustomBlockTint.isUsableTexture(data.getTexture(side)))
        {
            Identifier id = Identifier.tryParse(data.getTexture(side));

            if (id == null)
            {
                return null;
            }

            Sprite atlasSprite = resolveAtlasSprite(id);

            if (atlasSprite != null)
            {
                return new FacadeParticle(atlasSprite, null, tint);
            }

            return new FacadeParticle(null, FacadeTextures.resolve(id), tint);
        }

        BlockState material = CustomBlockTint.materialState(data.getBlockMaterial(side));

        if (material == null)
        {
            return null;
        }

        FaceTexture texture = resolveFaceTexture(material, data.getSourceFace(side), Random.create());

        if (texture == null)
        {
            return null;
        }

        return new FacadeParticle(texture.sprite(), null, tint);
    }

    /**
     * Sprite for a custom facade texture when the image is stitched into the
     * block atlas. Texture-picker files that live under {@code textures/block}
     * (including runtime pack files served by {@link mchorse.mappet.client.CustomBlockPack})
     * are part of the block atlas, so particles can use them through the
     * regular terrain sheet instead of a separate direct-texture sheet.
     */
    public static Sprite resolveAtlasSprite(Identifier texture)
    {
        if (texture == null)
        {
            return null;
        }

        Sprite cached = ATLAS_SPRITE_CACHE.get(texture);

        if (cached != null)
        {
            return cached;
        }

        if (ATLAS_SPRITE_MISSES.contains(texture))
        {
            return null;
        }

        Sprite sprite = lookupAtlasSprite(texture);

        if (sprite != null)
        {
            ATLAS_SPRITE_CACHE.put(texture, sprite);
            return sprite;
        }

        ATLAS_SPRITE_MISSES.add(texture);

        return null;
    }

    private static Sprite lookupAtlasSprite(Identifier texture)
    {
        String path = texture.getPath();

        if (!path.startsWith("textures/") || !path.endsWith(".png"))
        {
            return null;
        }

        Identifier spriteId = new Identifier(texture.getNamespace(),
            path.substring("textures/".length(), path.length() - ".png".length()));

        try
        {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc == null || mc.getBakedModelManager() == null)
            {
                return null;
            }

            Sprite sprite = mc.getBakedModelManager()
                .getAtlas(net.minecraft.client.texture.SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)
                .getSprite(spriteId);

            if (sprite == null)
            {
                return null;
            }

            SpriteContents contents = sprite.getContents();

            if (contents == null || !spriteId.equals(contents.getId()))
            {
                return null;
            }

            return sprite;
        }
        catch (Exception ignored)
        {
            return null;
        }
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

    public static RenderMaterial materialFor(FaceLayer layer)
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

    private static BlockState dominantMaterial(TileFacade.FacadeRenderData facadeData)
    {
        BlockState dominant = null;
        int maximum = 0;

        for (TileFacade.FaceRenderData face : facadeData.faces())
        {
            BlockState state = face.state();

            if (state == null || state.isAir())
            {
                continue;
            }

            int count = 0;

            for (TileFacade.FaceRenderData other : facadeData.faces())
            {
                if (state.equals(other.state()))
                {
                    count++;
                }
            }

            if (count > maximum)
            {
                dominant = state;
                maximum = count;
            }
        }

        return dominant;
    }

    /** Nominal direction of a baked quad, mirroring Indigo's lighting face. */
    public static Direction quadDirection(BakedQuad quad)
    {
        if (quad.getFace() != null)
        {
            return quad.getFace();
        }

        int[] data = quad.getVertexData();

        if (data.length < 32)
        {
            return null;
        }

        float x0 = Float.intBitsToFloat(data[0]);
        float y0 = Float.intBitsToFloat(data[1]);
        float z0 = Float.intBitsToFloat(data[2]);
        float x1 = Float.intBitsToFloat(data[8]);
        float y1 = Float.intBitsToFloat(data[9]);
        float z1 = Float.intBitsToFloat(data[10]);
        float x2 = Float.intBitsToFloat(data[16]);
        float y2 = Float.intBitsToFloat(data[17]);
        float z2 = Float.intBitsToFloat(data[18]);
        float x3 = Float.intBitsToFloat(data[24]);
        float y3 = Float.intBitsToFloat(data[25]);
        float z3 = Float.intBitsToFloat(data[26]);

        float dx0 = x2 - x0;
        float dy0 = y2 - y0;
        float dz0 = z2 - z0;
        float dx1 = x3 - x1;
        float dy1 = y3 - y1;
        float dz1 = z3 - z1;

        float nx = dy0 * dz1 - dz0 * dy1;
        float ny = dz0 * dx1 - dx0 * dz1;
        float nz = dx0 * dy1 - dy0 * dx1;
        float ax = Math.abs(nx);
        float ay = Math.abs(ny);
        float az = Math.abs(nz);

        if (ax == 0 && ay == 0 && az == 0)
        {
            return null;
        }

        if (ax >= ay && ax >= az)
        {
            return nx > 0 ? Direction.EAST : Direction.WEST;
        }

        if (ay >= az)
        {
            return ny > 0 ? Direction.UP : Direction.DOWN;
        }

        return nz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    public static float quadX(BakedQuad quad, int vertex)
    {
        return Float.intBitsToFloat(quad.getVertexData()[vertex * 8]);
    }

    public static float quadY(BakedQuad quad, int vertex)
    {
        return Float.intBitsToFloat(quad.getVertexData()[vertex * 8 + 1]);
    }

    public static float quadZ(BakedQuad quad, int vertex)
    {
        return Float.intBitsToFloat(quad.getVertexData()[vertex * 8 + 2]);
    }

    /** Raw atlas U of a baked quad vertex. */
    public static float quadU(BakedQuad quad, int vertex)
    {
        return Float.intBitsToFloat(quad.getVertexData()[vertex * 8 + 4]);
    }

    /** Raw atlas V of a baked quad vertex. */
    public static float quadV(BakedQuad quad, int vertex)
    {
        return Float.intBitsToFloat(quad.getVertexData()[vertex * 8 + 5]);
    }

    /** Sprite-relative U (0..1) of a baked quad vertex. */
    public static float quadRelU(BakedQuad quad, int vertex)
    {
        Sprite sprite = quad.getSprite();

        if (sprite == null)
        {
            return quadU(quad, vertex);
        }

        float span = sprite.getMaxU() - sprite.getMinU();

        return span == 0 ? 0F : (quadU(quad, vertex) - sprite.getMinU()) / span;
    }

    /** Sprite-relative V (0..1) of a baked quad vertex. */
    public static float quadRelV(BakedQuad quad, int vertex)
    {
        Sprite sprite = quad.getSprite();

        if (sprite == null)
        {
            return quadV(quad, vertex);
        }

        float span = sprite.getMaxV() - sprite.getMinV();

        return span == 0 ? 0F : (quadV(quad, vertex) - sprite.getMinV()) / span;
    }

    /** Vanilla directional shading, so custom-texture faces match block faces. */
    public static float faceShade(Direction side)
    {
        return switch (side)
        {
            case UP -> 1F;
            case DOWN -> 0.5F;
            case NORTH, SOUTH -> 0.8F;
            case EAST, WEST -> 0.6F;
        };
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
        FacadeForm form = BlockFacade.formOf(stack);

        if (FacadeMeshRenderer.emitItem(emitter, tag, form, context))
        {
            return;
        }

        if (form == FacadeForm.FULL)
        {
            this.emitItemFull(tag, emitter, randomSupplier, context);
        }
        else
        {
            this.emitItemTemplate(itemTemplate(form), form, tag, emitter, randomSupplier, context);
        }
    }

    public static BlockState itemTemplate(FacadeForm form)
    {
        return switch (form)
        {
            case SLAB, SLAB_TOP, SLAB_DOUBLE -> net.minecraft.block.Blocks.STONE_SLAB.getDefaultState();
            case STAIRS -> net.minecraft.block.Blocks.STONE_STAIRS.getDefaultState();
            case FENCE -> net.minecraft.block.Blocks.OAK_FENCE.getDefaultState()
                .with(HorizontalConnectingBlock.NORTH, true)
                .with(HorizontalConnectingBlock.SOUTH, true);
            case FENCE_GATE -> net.minecraft.block.Blocks.OAK_FENCE_GATE.getDefaultState();
            case WALL -> net.minecraft.block.Blocks.COBBLESTONE_WALL.getDefaultState()
                .with(WallBlock.UP, true)
                .with(WallBlock.NORTH_SHAPE, WallShape.TALL)
                .with(WallBlock.SOUTH_SHAPE, WallShape.TALL);
            case CHAIN -> net.minecraft.block.Blocks.CHAIN.getDefaultState();
            case BARS -> net.minecraft.block.Blocks.IRON_BARS.getDefaultState()
                .with(HorizontalConnectingBlock.NORTH, true)
                .with(HorizontalConnectingBlock.SOUTH, true);
            case TRAPDOOR -> net.minecraft.block.Blocks.OAK_TRAPDOOR.getDefaultState()
                .with(HorizontalFacingBlock.FACING, Direction.NORTH)
                .with(TrapdoorBlock.OPEN, false)
                .with(TrapdoorBlock.HALF, BlockHalf.BOTTOM)
                .with(TrapdoorBlock.POWERED, false)
                .with(TrapdoorBlock.WATERLOGGED, false);
            case PRESSURE_PLATE -> net.minecraft.block.Blocks.STONE_PRESSURE_PLATE.getDefaultState()
                .with(PressurePlateBlock.POWERED, false);
            case BUTTON -> net.minecraft.block.Blocks.STONE_BUTTON.getDefaultState()
                .with(WallMountedBlock.FACE, WallMountLocation.FLOOR)
                .with(HorizontalFacingBlock.FACING, Direction.NORTH)
                .with(ButtonBlock.POWERED, false);
            case DOOR -> net.minecraft.block.Blocks.OAK_DOOR.getDefaultState()
                .with(DoorBlock.FACING, Direction.NORTH)
                .with(DoorBlock.OPEN, false)
                .with(DoorBlock.HINGE, DoorHinge.LEFT)
                .with(DoorBlock.POWERED, false)
                .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            default -> net.minecraft.block.Blocks.STONE.getDefaultState();
        };
    }

    private void emitItemFull(net.minecraft.nbt.NbtCompound tag, QuadEmitter emitter, Supplier<Random> randomSupplier, RenderContext context)
    {
        int emitted = 0;
        int custom = 0;

        for (Direction targetFace : Direction.values())
        {
            net.minecraft.nbt.NbtCompound face = tag.getCompound(targetFace.getName());
            FaceTexture texture;
            int tint;

            if (face.contains("Texture"))
            {
                texture = resolveDirectTexture(Identifier.tryParse(face.getString("Texture")));

                if (texture == null)
                {
                    /* Drawn by the custom item renderer, not the item atlas mesh. */
                    custom++;
                    continue;
                }

                tint = -1;
            }
            else
            {
                BlockState material = net.minecraft.nbt.NbtHelper.toBlockState(
                    net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));

                if (material.isAir())
                {
                    continue;
                }

                Direction sourceFace = Direction.byId(face.getInt("SourceFace"));
                texture = resolveFaceTexture(material, sourceFace, randomSupplier.get());

                if (texture == null)
                {
                    continue;
                }

                tint = resolveTintColor(material, texture, null, null);
            }

            Sprite sprite = texture.sprite();
            FaceLayer layer = texture.layer();

            RenderMaterial renderMaterial = materialFor(layer);

            if (renderMaterial != null)
            {
                emitter.material(renderMaterial);
            }

            emitter.square(targetFace, 0, 0, 1, 1, 0)
                .spriteBake(sprite, MutableQuadView.BAKE_LOCK_UV)
                .color(tint, tint, tint, tint)
                .colorIndex(-1)
                .emit();
            emitted++;
        }

        /*
         * Picking a pristine facade copies its NBT with all six faces air,
         * so nothing above produced any geometry. Render such stacks with
         * the plain facade skin instead of turning the item invisible.
         */
        if (emitted == 0 && custom == 0)
        {
            context.fallbackConsumer().accept(this.fallback);
        }
    }

    private void emitItemTemplate(BlockState templateState, FacadeForm form, net.minecraft.nbt.NbtCompound tag, QuadEmitter emitter, Supplier<Random> randomSupplier, RenderContext context)
    {
        BakedModel model = MinecraftClient.getInstance().getBlockRenderManager().getModel(templateState);
        Random random = randomSupplier.get();
        List<BakedQuad> all = new ArrayList<>();
        BlockState fallbackMaterial = itemDominantMaterial(tag);

        for (Direction direction : Direction.values())
        {
            all.addAll(model.getQuads(templateState, direction, random));
        }

        all.addAll(model.getQuads(templateState, null, random));

        int emitted = 0;
        int custom = 0;

        for (BakedQuad quad : all)
        {
            Direction face = quad.getFace() != null ? quad.getFace() : quadDirection(quad);

            if (face == null)
            {
                continue;
            }

            net.minecraft.nbt.NbtCompound faceTag = tag.getCompound(face.getName());
            FaceTexture texture;
            int tint;

            if (faceTag.contains("Texture"))
            {
                texture = resolveDirectTexture(Identifier.tryParse(faceTag.getString("Texture")));

                if (texture == null)
                {
                    /* Drawn by the custom item renderer. */
                    custom++;
                    continue;
                }

                tint = -1;
            }
            else
            {
                BlockState material = net.minecraft.nbt.NbtHelper.toBlockState(
                    net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(), faceTag.getCompound("State"));

                if (material.isAir())
                {
                    material = fallbackMaterial;
                }

                if (material == null || material.isAir())
                {
                    continue;
                }

                Direction sourceFace = Direction.byId(faceTag.getInt("SourceFace"));
                texture = resolveFaceTexture(material, sourceFace, randomSupplier.get());

                if (texture == null)
                {
                    continue;
                }

                tint = resolveTintColor(material, texture, null, null);
            }

            Sprite sprite = texture.sprite();
            FaceLayer layer = texture.layer();

            RenderMaterial renderMaterial = materialFor(layer);

            emitter.fromVanilla(quad, renderMaterial, quad.getFace());

            for (int i = 0; i < 4; i++)
            {
                emitter.uv(i, quadRelU(quad, i), quadRelV(quad, i));
            }

            if (form.rotatesItem())
            {
                rotateItemGeometry(emitter);
            }
            else if (form == FacadeForm.DOOR && context.itemTransformationMode() == ModelTransformationMode.GUI)
            {
                rotateDoorItemGeometry(emitter);
            }

            emitter.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED);
            emitter.color(tint, tint, tint, tint).colorIndex(-1);
            emitter.emit();
            emitted++;
        }

        if (emitted == 0 && custom == 0)
        {
            context.fallbackConsumer().accept(this.fallback);
        }
    }

    private static BlockState itemDominantMaterial(net.minecraft.nbt.NbtCompound tag)
    {
        return TileFacade.getDominantMaterial(tag);
    }

    /**
     * Vanilla stairs and fence/wall item models override the GUI display
     * rotation by 90 degrees compared to block/cube. The facade item uses the
     * cube model's transform, so the generated geometry is pre-rotated to
     * keep the inventory icon facing the same way.
     */
    public static void rotateItemGeometry(QuadEmitter emitter)
    {
        for (int i = 0; i < 4; i++)
        {
            float x = emitter.x(i);
            float y = emitter.y(i);
            float z = emitter.z(i);

            emitter.pos(i, 1F - z, y, x);
        }
    }

    /**
     * Centers the thin door panel and turns it 45 degrees for the cube GUI
     * transform, so the hotbar icon faces the viewer as an upright door.
     */
    public static void rotateDoorItemGeometry(QuadEmitter emitter)
    {
        float diagonal = 0.70710678F;

        for (int i = 0; i < 4; i++)
        {
            float x = emitter.x(i);
            float y = emitter.y(i);
            float z = emitter.z(i) - 0.40625F;
            float rx = 0.5F + diagonal * (x - z);
            float rz = 0.5F + diagonal * (x + z - 1F);

            emitter.pos(i, rx, y, rz);
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, Random random)
    {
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
