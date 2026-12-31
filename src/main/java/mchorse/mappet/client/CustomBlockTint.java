package mchorse.mappet.client;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.BlockRenderView;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCreator-compatible tint colours for custom blocks. Generated block models
 * use tint indices 6..11 to request a per-face tint (custom texture tint
 * type, or the source block's own tint when a vanilla block material is
 * used on that face). Custom JSON models keep their own tint indices (0..N),
 * which receive the block-wide tint type like in MCreator.
 */
@Environment(EnvType.CLIENT)
public final class CustomBlockTint
{
    public static final int FACE_TINT_OFFSET = 6;

    private static final Map<String, BlockState> MATERIAL_STATES = new ConcurrentHashMap<String, BlockState>();
    private static final ThreadLocal<Random> FACE_RANDOM = ThreadLocal.withInitial(() -> Random.create(42L));
    private static final ThreadLocal<BlockTintCache> TINT_CACHE = ThreadLocal.withInitial(BlockTintCache::new);

    private static final class BlockTintCache
    {
        BlockView world;
        long pos = Long.MIN_VALUE;
        String type;
        int color = -1;
        boolean valid;
    }
    private static final net.minecraft.world.biome.ColorResolver SKY_COLOR =
        (biome, x, z) -> biome.getSkyColor();
    private static final net.minecraft.world.biome.ColorResolver FOG_COLOR =
        (biome, x, z) -> biome.getFogColor();
    private static final net.minecraft.world.biome.ColorResolver WATER_FOG_COLOR =
        (biome, x, z) -> biome.getWaterFogColor();

    private CustomBlockTint() {}

    /** Colour returned by the block colour provider. -1 means untinted. */
    public static int blockFaceTint(BlockCustom block, CustomBlockData data, BlockState state, BlockView world,
        BlockPos pos, int index)
    {
        if (data == null)
        {
            return -1;
        }

        if (index >= FACE_TINT_OFFSET && index < FACE_TINT_OFFSET + 6)
        {
            Direction side = Direction.byId(index - FACE_TINT_OFFSET);

            if (side == null)
            {
                return -1;
            }

            if (isUsableTexture(data.getTexture(side)))
            {
                return blockTintColor(data.tintType, world, pos);
            }

            BlockState material = materialState(data.getBlockMaterial(side));

            if (material == null)
            {
                return -1;
            }

            BlockRenderView view = world instanceof BlockRenderView renderView ? renderView : null;
            FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveFaceTexture(material,
                data.getSourceFace(side), FACE_RANDOM.get());

            if (texture == null || texture.sprite() == null)
            {
                return -1;
            }

            int color = FacadeBakedModel.resolveTintColor(material, texture, view, pos);

            return color == -1 ? -1 : color & 0xffffff;
        }

        /* Faces of user JSON models: block-wide tint type. */
        return blockTintColor(data.tintType, world, pos);
    }

    /**
     * Item tint colour for a generated block model face. Block materials keep
     * their source block's tint even without the item tint toggle, while
     * custom textures and custom JSON model faces use the block's tint type
     * only when the item tint toggle is enabled.
     */
    public static int itemTintColor(CustomBlockData data, int index)
    {
        if (data == null)
        {
            return -1;
        }

        if (index >= FACE_TINT_OFFSET && index < FACE_TINT_OFFSET + 6)
        {
            Direction side = Direction.byId(index - FACE_TINT_OFFSET);

            if (side == null)
            {
                return -1;
            }

            if (isUsableTexture(data.getTexture(side)))
            {
                return data.itemTint ? itemTintColor(data.tintType) : -1;
            }

            BlockState material = materialState(data.getBlockMaterial(side));

            if (material == null)
            {
                return -1;
            }

            FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveFaceTexture(material,
                data.getSourceFace(side), FACE_RANDOM.get());

            if (texture == null || texture.sprite() == null)
            {
                return -1;
            }

            int color = FacadeBakedModel.resolveTintColor(material, texture, null, null);

            return color == -1 ? -1 : color & 0xffffff;
        }

        return data.itemTint ? itemTintColor(data.tintType) : -1;
    }

    /** Item tint colour, following MCreator's itemColorLoad defaults. */
    public static int itemTintColor(CustomBlockData data)
    {
        if (data == null || !data.itemTint)
        {
            return -1;
        }

        return itemTintColor(data.tintType);
    }

    public static int itemTintColor(String type)
    {
        if (type == null || "No tint".equals(type))
        {
            return -1;
        }

        return switch (type)
        {
            case "Grass" -> 0x91BD59;
            /* FoliageColor.getDefaultColor() in Minecraft/MCreator. */
            case "Foliage", "Default foliage" -> 0x48B518;
            case "Birch foliage" -> 0x80A755;
            case "Spruce foliage" -> 0x619961;
            case "Water" -> 3694022;
            case "Sky" -> 8562943;
            case "Fog" -> 12638463;
            case "Water fog" -> 329011;
            default -> -1;
        };
    }

    /**
     * Position/biome dependent block tint colour (MCreator blockColorLoad).
     * Falls back to the item/default constants when no world position is
     * available (e.g. item icons and editor previews outside a world).
     */
    public static int blockTintColor(String type, BlockView world, BlockPos pos)
    {
        if (type == null || "No tint".equals(type))
        {
            return -1;
        }

        if (world != null && pos != null)
        {
            BlockTintCache cache = TINT_CACHE.get();
            long packedPos = pos.asLong();

            if (cache.valid && cache.world == world && cache.pos == packedPos && type.equals(cache.type))
            {
                return cache.color;
            }

            int color = computeBlockTintColor(type, world, pos);

            cache.world = world;
            cache.pos = packedPos;
            cache.type = type;
            cache.color = color;
            cache.valid = true;

            return color;
        }

        return computeBlockTintColor(type, world, pos);
    }

    private static int computeBlockTintColor(String type, BlockView world, BlockPos pos)
    {
        BlockRenderView view = world instanceof BlockRenderView renderView ? renderView : null;

        if (view != null && pos != null)
        {
            try
            {
                switch (type)
                {
                    case "Grass":
                        return BiomeColors.getGrassColor(view, pos) & 0xffffff;
                    case "Foliage":
                        return BiomeColors.getFoliageColor(view, pos) & 0xffffff;
                    case "Water":
                        return BiomeColors.getWaterColor(view, pos) & 0xffffff;
                    case "Sky":
                        return view.getColor(pos, SKY_COLOR) & 0xffffff;
                    case "Fog":
                        return view.getColor(pos, FOG_COLOR) & 0xffffff;
                    case "Water fog":
                        return view.getColor(pos, WATER_FOG_COLOR) & 0xffffff;
                    default:
                        break;
                }
            }
            catch (Exception ignored)
            {
            }
        }

        if ("Water".equals(type))
        {
            return -1;
        }

        return itemTintColor(type);
    }

    public static boolean isUsableTexture(String texture)
    {
        return texture != null && !texture.isEmpty() && !"air".equals(texture) && !"minecraft:air".equals(texture);
    }

    public static BlockState materialState(String blockId)
    {
        if (!isUsableTexture(blockId))
        {
            return null;
        }

        BlockState cached = MATERIAL_STATES.get(blockId);

        if (cached != null)
        {
            return cached == Blocks.AIR.getDefaultState() ? null : cached;
        }

        Identifier id = Identifier.tryParse(blockId);
        Block block = id == null ? null : Registries.BLOCK.get(id);

        if (block == null || block == Blocks.AIR || block instanceof BlockCustom)
        {
            MATERIAL_STATES.put(blockId, Blocks.AIR.getDefaultState());
            return null;
        }

        BlockState state = block.getDefaultState();
        MATERIAL_STATES.put(blockId, state);

        return state;
    }
}
