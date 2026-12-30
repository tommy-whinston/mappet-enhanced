package mchorse.mappet.network.client.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.MappetClient;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.mixins.ItemGroupFieldsAccessor;
import mchorse.mappet.network.common.blocks.PacketCustomBlocksSync;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.ItemModels;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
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
    private static final String[] VISUAL_ITEM_KEYS = {
        "RegistryId", "Name", "Texture", "ModelType", "Model", "ExtraInfo", "Rarity", "Glow",
        "StateProperties", "StateDefinitions", "IsMusicDisc", "DiscDescription",
        "ArmorSet", "ArmorPieceEnabled", "ArmorPieceNames", "ArmorPieceTextures",
        "ArmorPieceGlow", "ArmorPieceRegistryIds", "ArmorTexture1", "ArmorTexture2"
    };

    private static String lastVisualSignature;
    private static boolean pendingReload;

    @Override
    public void run(ClientPlayerEntity player, PacketCustomBlocksSync message)
    {
        String visualSignature = visualSignature(message.blocks, message.items);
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

        if (Mappet.customItems != null)
        {
            Mappet.customItems.applySnapshot(message.items);
            List<mchorse.mappet.items.ItemCustom> addedItems =
                mchorse.mappet.api.items.RuntimeCustomItems.ensureActiveItems();

            if (!addedItems.isEmpty())
            {
                registered = true;
            }

            mchorse.mappet.api.items.RuntimeCustomItems.refreshAll();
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
                registerItemModels(client);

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

    private static String visualSignature(NbtCompound blocks, NbtCompound items)
    {
        StringBuilder builder = new StringBuilder();

        if (blocks != null)
        {
            List<String> ids = new ArrayList<String>(blocks.getKeys());

            Collections.sort(ids);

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
        }

        builder.append("items|");

        if (items != null)
        {
            List<String> ids = new ArrayList<String>(items.getKeys());

            Collections.sort(ids);

            for (String id : ids)
            {
                NbtCompound item = items.getCompound(id);

                builder.append(id).append('{');

                for (String key : VISUAL_ITEM_KEYS)
                {
                    if (item.contains(key))
                    {
                        builder.append(key).append('=').append(item.get(key)).append(';');
                    }
                }

                builder.append("}|");
            }
        }

        return builder.toString();
    }

    /**
     * Item models are mapped once in ItemRenderer's constructor, so items
     * registered at runtime have to be added to ItemModels manually before the
     * resource reload bakes them. Otherwise they render as the missing model.
     */
    public static void registerItemModels(MinecraftClient client)
    {
        if (client == null || client.getItemRenderer() == null)
        {
            return;
        }

        ItemModels models = client.getItemRenderer().getModels();

        if (Mappet.customBlocks != null)
        {
            for (BlockCustom block : Mappet.customBlocks.getRegisteredBlocks())
            {
                Item item = Mappet.customBlocks.getItemInstance(block.getRegistryId());

                if (item == null || item == Items.AIR)
                {
                    continue;
                }

                Identifier id = CustomContentHelper.registryIdentifier(block.getRegistryId());

                if (Registries.ITEM.getOrEmpty(id).orElse(null) != item)
                {
                    continue;
                }

                ModelIdentifier modelId = new ModelIdentifier(id, "inventory");

                if (!modelId.equals(models.modelIds.get(Item.getRawId(item))))
                {
                    models.putModel(item, modelId);
                }
            }
        }

        if (Mappet.customItems != null)
        {
            for (java.util.Map.Entry<String, Item> entry : Mappet.customItems.getRuntimeItems().entrySet())
            {
                Item item = entry.getValue();

                if (item == null || item == Items.AIR)
                {
                    continue;
                }

                Identifier id = CustomContentHelper.customItemIdentifier(entry.getKey());

                if (Registries.ITEM.getOrEmpty(id).orElse(null) != item)
                {
                    continue;
                }

                ModelIdentifier modelId = new ModelIdentifier(id, "inventory");

                if (!modelId.equals(models.modelIds.get(Item.getRawId(item))))
                {
                    models.putModel(item, modelId);
                }
            }
        }
    }

    /** Rebuilds creative tab entries/icons from the refreshed definitions. */
    public static void refreshCreativeTabs(MinecraftClient client)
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
            List<ItemGroup> groups = Registries.ITEM_GROUP.stream().toList();

            for (ItemGroup group : groups)
            {
                Identifier groupId = Registries.ITEM_GROUP.getId(group);

                /* Custom tab contents depend on editable block and tab definitions,
                   so refresh them directly instead of relying on the group's cached
                   entries collector. */
                if (groupId != null && Mappet.MOD_ID.equals(groupId.getNamespace())
                    && groupId.getPath().startsWith("tab/"))
                {
                    String registryId = groupId.getPath().substring("tab/".length());
                    List<ItemStack> stacks = CustomContentHelper.getTabStacks(registryId);
                    ItemGroupFieldsAccessor accessor = (ItemGroupFieldsAccessor) group;

                    accessor.mappet$setDisplayStacks(new LinkedHashSet<ItemStack>(stacks));
                    accessor.mappet$setSearchTabStacks(new LinkedHashSet<ItemStack>(stacks));
                    continue;
                }

                try
                {
                    group.updateEntries(context);
                }
                catch (Exception ignored)
                {
                }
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
