package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.mixins.LootManagerAccessor;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.loot.LootDataKey;
import net.minecraft.loot.LootDataType;
import net.minecraft.loot.LootManager;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.SurvivesExplosionLootCondition;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Builds the default block loot table for custom blocks that use a loot table.
 * A data pack can override the table by providing
 * {@code data/mappet/loot_tables/blocks/custom/<registryId>.json}.
 */
public final class CustomBlockLootTables
{
    private static final Set<Identifier> INJECTED = ConcurrentHashMap.newKeySet();

    private CustomBlockLootTables()
    {}

    public static void register()
    {
        LootTableEvents.ALL_LOADED.register(CustomBlockLootTables::onLootTablesLoaded);
    }

    /** Loot table id of a custom block; matches vanilla's block loot table naming. */
    public static Identifier lootTableId(String registryId)
    {
        return new Identifier(Mappet.MOD_ID, "blocks/custom/" + registryId);
    }

    private static void onLootTablesLoaded(ResourceManager resourceManager, LootManager lootManager)
    {
        INJECTED.clear();

        if (Mappet.customBlocks == null || lootManager == null)
        {
            return;
        }

        Map<LootDataKey<?>, Object> current = ((LootManagerAccessor) lootManager).mappet$getKeyToValue();
        Map<LootDataKey<?>, Object> updated = null;

        for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
        {
            CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

            if (data == null || !data.useLootTable)
            {
                continue;
            }

            Identifier id = lootTableId(registryId);
            LootDataKey<LootTable> key = new LootDataKey<LootTable>(LootDataType.LOOT_TABLES, id);

            if (!current.containsKey(key))
            {
                if (updated == null)
                {
                    updated = new HashMap<LootDataKey<?>, Object>(current);
                }

                updated.put(key, buildDefault(data, registryId));
                INJECTED.add(id);
            }
        }

        if (updated != null)
        {
            ((LootManagerAccessor) lootManager).mappet$setKeyToValue(updated);
        }
    }

    /**
     * Makes sure the default loot table exists for a block whose
     * {@code useLootTable} flag was turned on after the last resource reload.
     * User provided data pack tables are never overwritten.
     */
    public static void ensure(MinecraftServer server, String registryId, CustomBlockData data)
    {
        if (server == null || data == null || registryId == null || registryId.isEmpty() || !data.useLootTable)
        {
            return;
        }

        LootManager lootManager = server.getLootManager();

        if (lootManager == null)
        {
            return;
        }

        LootManagerAccessor accessor = (LootManagerAccessor) lootManager;
        Identifier id = lootTableId(registryId);
        LootDataKey<LootTable> key = new LootDataKey<LootTable>(LootDataType.LOOT_TABLES, id);
        Map<LootDataKey<?>, Object> current = accessor.mappet$getKeyToValue();

        if (INJECTED.contains(id) || !current.containsKey(key))
        {
            Map<LootDataKey<?>, Object> updated = new HashMap<LootDataKey<?>, Object>(current);
            updated.put(key, buildDefault(data, registryId));
            INJECTED.add(id);
            accessor.mappet$setKeyToValue(updated);
        }
    }

    /** Default table contents follow the block's drop item, count and drops-self settings. */
    public static LootTable buildDefault(CustomBlockData data, String registryId)
    {
        LootTable.Builder builder = LootTable.builder().type(LootContextTypes.BLOCK);
        Item item = null;
        int count = 0;
        boolean custom = false;

        if (data != null && data.dropItem != null && !data.dropItem.isEmpty())
        {
            Identifier itemId = Identifier.tryParse(data.dropItem);

            if (itemId != null)
            {
                Item found = Registries.ITEM.get(itemId);

                if (found != null && found != Items.AIR)
                {
                    custom = true;
                    item = found;
                    count = Math.max(0, Math.min(64, data.dropCount));
                }
            }
        }

        if (!custom && data != null && data.dropsSelf)
        {
            Item self = CustomContentHelper.itemFor(registryId);

            if (self != null && self != Items.AIR)
            {
                item = self;
                count = 1;
            }
        }

        if (item == null || count <= 0)
        {
            return builder.build();
        }

        LootPool.Builder pool = LootPool.builder()
            .rolls(ConstantLootNumberProvider.create(1F))
            .with(ItemEntry.builder(item)
                .apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create((float) count))))
            .conditionally(SurvivesExplosionLootCondition.builder());

        return builder.pool(pool).build();
    }
}
