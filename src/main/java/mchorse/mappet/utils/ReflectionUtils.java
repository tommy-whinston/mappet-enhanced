package mchorse.mappet.utils;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.ChunkPos;

import java.util.LinkedHashSet;
import java.util.Set;

/** Loaded client block-entity lookup replacing Forge's RenderGlobal reflection. */
public class ReflectionUtils
{
    public static Set<BlockEntity> getGlobalTiles(WorldRenderer ignored)
    {
        Set<BlockEntity> result = new LinkedHashSet<>();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return result;

        ChunkPos center = client.player.getChunkPos();
        int radius = client.options.getViewDistance().getValue() + 1;
        for (int x = center.x - radius; x <= center.x + radius; x++) for (int z = center.z - radius; z <= center.z + radius; z++)
        {
            if (client.world.getChunkManager().isChunkLoaded(x, z)) result.addAll(client.world.getChunk(x, z).getBlockEntities().values());
        }
        return result;
    }
}
