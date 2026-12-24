package mchorse.mappet.client;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.RuntimeCustomBlocks;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.mixins.BlockModelsAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.BakedModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Maps old block states left in existing chunks to the freshly rebuilt models. */
@Environment(EnvType.CLIENT)
public final class RuntimeCustomBlocksClient
{
    private static Object lastModels;
    private static int lastVersion = -1;
    private static boolean lastEmpty = true;

    private RuntimeCustomBlocksClient() {}

    public static void ensureModels(MinecraftClient client)
    {
        if (client == null || client.world == null || client.getBlockRenderManager() == null)
        {
            return;
        }

        BlockModels blockModels = client.getBlockRenderManager().getModels();
        BlockModelsAccessor accessor = (BlockModelsAccessor) blockModels;
        Map<BlockState, BakedModel> current = accessor.mappet$getModels();
        int version = RuntimeCustomBlocks.getSchemaVersion();
        boolean empty = RuntimeCustomBlocks.getLegacyStates().isEmpty();

        if (current == lastModels && version == lastVersion && empty == lastEmpty)
        {
            return;
        }

        lastModels = current;
        lastVersion = version;
        lastEmpty = empty;

        if (empty)
        {
            return;
        }

        Map<BlockState, BakedModel> updated = new HashMap<BlockState, BakedModel>(current);
        boolean changed = false;

        for (Map.Entry<String, List<BlockState>> entry : RuntimeCustomBlocks.getLegacyStates().entrySet())
        {
            BlockCustom block = Mappet.customBlocks == null ? null : Mappet.customBlocks.getBlockInstance(entry.getKey());

            if (block == null)
            {
                continue;
            }

            BakedModel fallback = current.get(block.getDefaultState());

            for (BlockState oldState : entry.getValue())
            {
                BlockState mapped = mapState(oldState, block);
                BakedModel model = current.get(mapped);

                if (model == null && fallback != null)
                {
                    model = fallback;
                }

                if (model != null)
                {
                    updated.put(oldState, model);
                    changed = true;
                }
            }
        }

        if (changed)
        {
            accessor.mappet$setModels(updated);
            lastModels = updated;
        }
    }

    private static BlockState mapState(BlockState oldState, BlockCustom block)
    {
        return RuntimeCustomBlocks.mapState(oldState, block);
    }
}
