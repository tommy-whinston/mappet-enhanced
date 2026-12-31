package mchorse.mappet.api.scripts.code.content;

import it.unimi.dsi.fastutil.longs.LongSet;
import mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity;
import mchorse.mappet.mixins.ThreadedAnvilChunkStorageAccessor;
import mchorse.mappet.tile.TileRegion;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Helpers for locating region block entities in loaded chunks.
 */
public final class ScriptRegionSupport
{
    private ScriptRegionSupport()
    {}

    public static IScriptRegionTileEntity wrap(BlockEntity blockEntity)
    {
        return blockEntity instanceof TileRegion region ? new ScriptRegionTileEntity(region) : null;
    }

    public static IScriptRegionTileEntity findRegion(World world, int x, int y, int z)
    {
        if (world == null)
        {
            return null;
        }

        BlockPos pos = new BlockPos(x, y, z);
        BlockEntity blockEntity = world.getBlockEntity(pos);

        return wrap(blockEntity);
    }

    public static List<IScriptRegionTileEntity> findRegions(World world)
    {
        List<IScriptRegionTileEntity> result = new ArrayList<IScriptRegionTileEntity>();

        if (!(world instanceof ServerWorld serverWorld))
        {
            return result;
        }

        ThreadedAnvilChunkStorageAccessor storage =
            (ThreadedAnvilChunkStorageAccessor) serverWorld.getChunkManager().threadedAnvilChunkStorage;
        LongSet loaded = storage.mappet$getLoadedChunks();

        if (loaded == null)
        {
            return result;
        }

        for (long packed : loaded.toLongArray())
        {
            int chunkX = ChunkPos.getPackedX(packed);
            int chunkZ = ChunkPos.getPackedZ(packed);
            WorldChunk chunk = serverWorld.getChunkManager().getWorldChunk(chunkX, chunkZ);

            if (chunk == null)
            {
                continue;
            }

            for (BlockEntity blockEntity : chunk.getBlockEntities().values())
            {
                if (blockEntity instanceof TileRegion region)
                {
                    result.add(new ScriptRegionTileEntity(region));
                }
            }
        }

        return result;
    }

    public static List<IScriptRegionTileEntity> findRegions(World world, String name)
    {
        List<IScriptRegionTileEntity> result = new ArrayList<IScriptRegionTileEntity>();

        if (name == null || name.isEmpty())
        {
            return findRegions(world);
        }

        for (IScriptRegionTileEntity region : findRegions(world))
        {
            if (name.equals(region.getName()))
            {
                result.add(region);
            }
        }

        return result;
    }
}
