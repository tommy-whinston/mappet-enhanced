package mchorse.mappet.network.client.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.MappetClient;
import mchorse.mappet.network.common.blocks.PacketCustomBlocksSync;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Environment(EnvType.CLIENT)
public class ClientHandlerCustomBlocks extends ClientMessageHandler<PacketCustomBlocksSync>
{
    private static final String[] VISUAL_BLOCK_KEYS = {
        "RegistryId", "Form", "Model", "Textures", "Blocks", "SourceFaces",
        "FacesInitialized", "States", "RotationMode", "CanTilt", "BothSides", "ItemTexture",
        "ParticleTexture", "TintType", "Transparent", "RenderType", "HideFluidTexture", "LightOpacity",
        "Waterlogged", "CustomHitbox", "Collidable", "HitboxPos1", "HitboxPos2", "Boxes"
    };

    private static String lastVisualSignature;
    private static boolean pendingReload;

    @Override
    public void run(ClientPlayerEntity player, PacketCustomBlocksSync message)
    {
        String visualSignature = visualSignature(message.blocks);
        boolean visualChanged = lastVisualSignature != null && !lastVisualSignature.equals(visualSignature);

        lastVisualSignature = visualSignature;

        boolean registered = false;

        if (Mappet.customBlocks != null)
        {
            Mappet.customBlocks.applySnapshot(message.blocks);
            List<mchorse.mappet.blocks.BlockCustom> added =
                mchorse.mappet.api.blocks.RuntimeCustomBlocks.ensureActiveBlocks();

            registered = !added.isEmpty();
        }

        if (Mappet.creativeTabs != null)
        {
            Mappet.creativeTabs.applySnapshot(message.tabs);

            for (mchorse.mappet.api.blocks.CreativeTabData tab : Mappet.creativeTabs.getTabs())
            {
                Mappet.creativeTabs.ensureRegistered(tab);
            }
        }

        final boolean reload = visualChanged || registered;
        MinecraftClient client = MinecraftClient.getInstance();

        client.execute(() ->
        {
            boolean needReload = reload;

            if (Mappet.customBlocks != null)
            {
                for (mchorse.mappet.blocks.BlockCustom block : Mappet.customBlocks.getRegisteredBlocks())
                {
                    if (MappetClient.registerCustomBlockLayers(block))
                    {
                        needReload = true;
                    }
                }
            }

            if (Mappet.customBlocks != null)
            {
                mchorse.mappet.client.RuntimeCustomBlocksClient.ensureModels(client);
            }

            if (needReload)
            {
                if (client.world != null && client.player != null)
                {
                    mchorse.mappet.client.CustomBlockPack.allowMaterialRetry();
                    MappetClient.reloadResourcesSeamless(client, () -> refreshCreativeTabs(client));
                }
                else
                {
                    pendingReload = true;
                }
            }
            else
            {
                refreshCreativeTabs(client);
            }
        });
    }

    public static void tick(MinecraftClient client)
    {
        if (pendingReload && client.world != null && client.player != null)
        {
            pendingReload = false;
            MappetClient.reloadResourcesSeamless(client, () -> refreshCreativeTabs(client));
        }

        mchorse.mappet.client.RuntimeCustomBlocksClient.ensureModels(client);
    }

    private static String visualSignature(NbtCompound blocks)
    {
        if (blocks == null)
        {
            return "";
        }

        List<String> ids = new ArrayList<String>(blocks.getKeys());

        Collections.sort(ids);
        StringBuilder builder = new StringBuilder();

        for (String id : ids)
        {
            NbtCompound block = blocks.getCompound(id);

            builder.append(id).append('{');

            for (String key : VISUAL_BLOCK_KEYS)
            {
                if (block.contains(key))
                {
                    builder.append(key).append('=').append(block.get(key)).append(';');
                }
            }

            builder.append("}|");
        }

        return builder.toString();
    }

    /** Rebuilds creative tab entries/icons from the refreshed definitions. */
    private static void refreshCreativeTabs(MinecraftClient client)
    {
        if (client.player == null || client.world == null)
        {
            return;
        }

        try
        {
            ItemGroup.DisplayContext context = new ItemGroup.DisplayContext(
                client.player.networkHandler.getEnabledFeatures(),
                client.player.isCreativeLevelTwoOp(),
                client.world.getRegistryManager());
            /* Update every pool slot too, so removed tabs clear their search entries. */
            java.util.List<ItemGroup> groups = Registries.ITEM_GROUP.stream().toList();

            for (ItemGroup group : groups)
            {
                group.updateEntries(context);
            }

            /* Search tab collects stacks from other groups, so refresh it last. */
            ItemGroup search = ItemGroups.getSearchGroup();

            if (search != null)
            {
                search.updateEntries(context);
            }
        }
        catch (Exception ignored)
        {
        }
    }
}
