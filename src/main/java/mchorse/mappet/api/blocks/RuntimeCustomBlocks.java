package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.items.BlockItemCustom;
import mchorse.mappet.mixins.BlockEntityTypeAccessor;
import mchorse.mappet.mixins.SimpleRegistryAccessor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Registers new custom blocks into the already frozen block/item registries.
 * Minecraft's registries reject writes after startup; temporarily lifting the
 * frozen flag lets a block created in the editor become a real registered block
 * without restarting the game. Fabric's registry callbacks still run, so state
 * IDs and block-item mappings are updated as usual.
 */
public final class RuntimeCustomBlocks
{
    private static final Object LOCK = new Object();
    private static final Map<String, List<BlockState>> LEGACY_STATES = new HashMap<String, List<BlockState>>();
    private static volatile int schemaVersion;

    private RuntimeCustomBlocks() {}

    public static Map<String, List<BlockState>> getLegacyStates()
    {
        return LEGACY_STATES;
    }

    public static int getSchemaVersion()
    {
        return schemaVersion;
    }

    public static BlockCustom buildBlock(CustomBlockData data)
    {
        if (data == null || data.registryId == null || data.registryId.isEmpty())
        {
            return null;
        }

        final String registryId = data.registryId;

        BlockCustom.PENDING_STATE_PROPERTIES.set(BlockCustom.createStateProperties(data));
        BlockCustom.PENDING_ROTATION_MODE.set(data.rotationMode == null ? "none" : data.rotationMode);
        BlockCustom.PENDING_CAN_TILT.set(data.canTilt);
        BlockCustom.PENDING_FORM.set(data.form == null ? "full" : data.form);

        try
        {
            AbstractBlock.Settings settings = Block.Settings.create().mapColor(state ->
                {
                    CustomBlockData current = CustomContentHelper.getBlockByRegistryId(registryId);

                    return BlockCustom.resolveMapColor(current == null ? "default" : current.mapColor);
                })
                .offset("XZ".equals(data.randomOffset) ? AbstractBlock.OffsetType.XZ
                    : "XYZ".equals(data.randomOffset) ? AbstractBlock.OffsetType.XYZ
                    : AbstractBlock.OffsetType.NONE)
                .strength(1.5F, 6.0F).dynamicBounds().nonOpaque();

            if (data.burnable)
            {
                settings.burnable();
            }

            BlockCustom block = new BlockCustom(registryId, settings);
            block.applyStateDefaults(data);

            return block;
        }
        finally
        {
            BlockCustom.PENDING_STATE_PROPERTIES.remove();
            BlockCustom.PENDING_ROTATION_MODE.remove();
            BlockCustom.PENDING_CAN_TILT.remove();
            BlockCustom.PENDING_FORM.remove();
        }
    }

    public static BlockItemCustom buildItem(BlockCustom block)
    {
        return new BlockItemCustom(block, new Item.Settings());
    }

    private static <T, R extends T> R withUnfrozen(Registry<T> registry, Supplier<R> action)
    {
        if (!(registry instanceof SimpleRegistry<?>))
        {
            return action.get();
        }

        SimpleRegistryAccessor accessor = (SimpleRegistryAccessor) registry;
        boolean frozen = accessor.mappet$isFrozen();

        accessor.mappet$setFrozen(false);

        try
        {
            return action.get();
        }
        finally
        {
            accessor.mappet$setFrozen(frozen);
        }
    }

    /** Registers a definition that was not part of the startup config. */
    public static BlockCustom ensureRegistered(CustomBlockData data)
    {
        if (data == null || Mappet.customBlocks == null || data.registryId == null
            || !data.registryId.matches("[a-z0-9_]+"))
        {
            return null;
        }

        synchronized (LOCK)
        {
            final Identifier id = CustomContentHelper.registryIdentifier(data.registryId);
            BlockCustom existing = Mappet.customBlocks.getBlockInstance(data.registryId);

            if (existing != null && Registries.BLOCK.get(id) == existing)
            {
                syncSchema(existing, data);
                data.runtimeActive = true;
                return existing;
            }

            if (Registries.BLOCK.get(id) instanceof BlockCustom registered)
            {
                Item item = Registries.ITEM.get(id);
                Mappet.customBlocks.registerRuntime(data, registered, item);
                syncSchema(registered, data);
                data.runtimeActive = true;
                return registered;
            }

            if (Registries.BLOCK.get(id) != null)
            {
                return null;
            }

            try
            {
                BlockCustom block = withUnfrozen(Registries.BLOCK, () ->
                {
                    BlockCustom created = buildBlock(data);

                    if (created == null)
                    {
                        return null;
                    }

                    Registry.register(Registries.BLOCK, id, created);
                    return created;
                });

                if (block == null)
                {
                    return null;
                }

                BlockItemCustom item = withUnfrozen(Registries.ITEM, () ->
                {
                    BlockItemCustom created = buildItem(block);

                    Registry.register(Registries.ITEM, id, created);
                    return created;
                });

                addBlockEntitySupport(block);
                Mappet.customBlocks.registerRuntime(data, block, item);
                data.runtimeActive = true;

                Mappet.LOGGER.info("Registered custom block {} at runtime", id);

                return block;
            }
            catch (Exception e)
            {
                data.runtimeActive = false;
                Mappet.LOGGER.error("Failed to register custom block {} at runtime", data.registryId, e);
                return null;
            }
        }
    }

    private static void syncSchema(BlockCustom block, CustomBlockData data)
    {
        if (block == null || data == null)
        {
            return;
        }

        String expected = BlockCustom.schemaSignature(data);
        String actual = block.currentSchemaSignature();

        if (expected.equals(actual))
        {
            return;
        }

        List<BlockState> legacy = LEGACY_STATES.computeIfAbsent(block.getRegistryId(), key -> new ArrayList<BlockState>());

        for (BlockState oldState : block.getStateManager().getStates())
        {
            if (!legacy.contains(oldState))
            {
                legacy.add(oldState);
            }
        }

        block.rebuildStateManager(data);
        schemaVersion++;
        Mappet.LOGGER.info("Rebuilt live state schema for custom block {}", block.getRegistryId());
    }

    private static void addBlockEntitySupport(Block block)
    {
        BlockEntityType<?> type = Mappet.customBlockTile;

        if (type == null)
        {
            return;
        }

        BlockEntityTypeAccessor accessor = (BlockEntityTypeAccessor) type;
        Set<Block> current = accessor.mappet$getBlocks();

        if (current != null && current.contains(block))
        {
            return;
        }

        Set<Block> updated = new HashSet<Block>();

        if (current != null)
        {
            updated.addAll(current);
        }

        updated.add(block);
        accessor.mappet$setBlocks(Collections.unmodifiableSet(updated));
    }

    /** Registers every definition marked active that the local registry is missing. */
    public static List<BlockCustom> ensureActiveBlocks()
    {
        List<BlockCustom> added = new ArrayList<BlockCustom>();

        if (Mappet.customBlocks == null)
        {
            return added;
        }

        List<CustomBlockData> definitions = Mappet.customBlocks.getDefinitions();
        definitions.sort(Comparator.comparing(data -> data.getId() == null ? "" : data.getId()));

        for (CustomBlockData data : definitions)
        {
            if (data == null || !data.runtimeActive)
            {
                continue;
            }

            boolean existed = Mappet.customBlocks.getBlockInstance(data.registryId) != null;
            BlockCustom block = ensureRegistered(data);

            if (block != null && !existed)
            {
                added.add(block);
            }
        }

        return added;
    }
}
