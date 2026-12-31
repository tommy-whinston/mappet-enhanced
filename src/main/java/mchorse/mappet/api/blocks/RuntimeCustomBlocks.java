package mchorse.mappet.api.blocks;

import it.unimi.dsi.fastutil.longs.LongSet;
import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.items.BlockItemCustom;
import mchorse.mappet.mixins.BlockEntityTypeAccessor;
import mchorse.mappet.mixins.SimpleRegistryAccessor;
import mchorse.mappet.mixins.ThreadedAnvilChunkStorageAccessor;
import mchorse.mappet.utils.WorldEditBlockCompat;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
        BlockCustom.PENDING_WATERLOGGED.set(data.waterlogged);
        BlockCustom.PENDING_PLANT_STAGES.set(data.plantStages);

        try
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);
            AbstractBlock.Settings settings = Block.Settings.create().mapColor(state ->
                {
                    CustomBlockData current = CustomContentHelper.getBlockByRegistryId(registryId);

                    return BlockCustom.resolveMapColor(current == null ? "default" : current.mapColor);
                })
                .offset("XZ".equals(data.randomOffset) ? AbstractBlock.OffsetType.XZ
                    : "XYZ".equals(data.randomOffset) ? AbstractBlock.OffsetType.XYZ
                    : AbstractBlock.OffsetType.NONE)
                .strength(1.5F, 6.0F).dynamicBounds();

            /* MCreator .noOcclusion(): only when the block has transparent parts
               (leaves base always gets it). Opaque basic blocks stay solid. */
            if (data.transparent || form == CustomBlockForm.LEAVES || form == CustomBlockForm.PLANT)
            {
                settings.nonOpaque();
            }

            if (BlockCustom.isMaterialIgnitedByLava(data))
            {
                settings.burnable();
            }

            BlockCustom block = form == CustomBlockForm.PLANT
                ? new mchorse.mappet.blocks.BlockCustomPlant(registryId, settings)
                : new BlockCustom(registryId, settings);
            block.applyStateDefaults(data);

            return block;
        }
        finally
        {
            BlockCustom.PENDING_STATE_PROPERTIES.remove();
            BlockCustom.PENDING_ROTATION_MODE.remove();
            BlockCustom.PENDING_CAN_TILT.remove();
            BlockCustom.PENDING_FORM.remove();
            BlockCustom.PENDING_WATERLOGGED.remove();
            BlockCustom.PENDING_PLANT_STAGES.remove();
        }
    }

    public static BlockItemCustom buildItem(BlockCustom block)
    {
        return new BlockItemCustom(block, new Item.Settings());
    }

    private static <T, R extends T> R withUnfrozen(Registry<T> registry, Supplier<R> action)
    {
        return withUnfrozen(registry, action, false);
    }

    private static <T, R extends T> R withUnfrozen(Registry<T> registry, Supplier<R> action, boolean intrusive)
    {
        if (!(registry instanceof SimpleRegistry<?>))
        {
            return action.get();
        }

        SimpleRegistryAccessor accessor = (SimpleRegistryAccessor) registry;
        boolean frozen = accessor.mappet$isFrozen();
        Map oldIntrusive = intrusive ? accessor.mappet$getIntrusiveValueToEntry() : null;

        if (intrusive && oldIntrusive == null)
        {
            /* Vanilla clears the intrusive holder map when freezing the registry,
               but Block/Item constructors call createEntry() on these registries. */
            accessor.mappet$setIntrusiveValueToEntry(new java.util.IdentityHashMap<Object, Object>());
        }

        accessor.mappet$setFrozen(false);

        try
        {
            return action.get();
        }
        finally
        {
            accessor.mappet$setFrozen(frozen);

            if (intrusive && oldIntrusive == null)
            {
                accessor.mappet$setIntrusiveValueToEntry(null);
            }
        }
    }

    /** Registers a value into a frozen simple registry and returns the registered instance. */
    public static <T> T registerUnfrozen(Registry<T> registry, Identifier id, T value)
    {
        return withUnfrozen(registry, () -> Registry.register(registry, id, value));
    }

    /** Builds and registers a value in a frozen simple registry, restoring its intrusive holder map. */
    public static <T> T registerUnfrozenIntrusive(Registry<T> registry, Identifier id,
        java.util.function.Supplier<T> builder)
    {
        return withUnfrozen(registry, () -> Registry.register(registry, id, builder.get()), true);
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
            /* Block and item registries are defaulted (get returns AIR for missing ids),
               so use getOrEmpty to distinguish a missing registration from a real entry. */
            Block registeredBlock = Registries.BLOCK.getOrEmpty(id).orElse(null);

            if (existing != null && registeredBlock == existing)
            {
                syncSchema(existing, data);
                return existing;
            }

            if (registeredBlock instanceof BlockCustom registered)
            {
                Item item = Registries.ITEM.getOrEmpty(id).orElse(null);
                Mappet.customBlocks.registerRuntime(data, registered, item);
                syncSchema(registered, data);
                registered.initializeStateCaches();
                return registered;
            }

            if (registeredBlock != null)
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
                }, true);

                if (block == null)
                {
                    return null;
                }

                BlockItemCustom item = withUnfrozen(Registries.ITEM, () ->
                {
                    BlockItemCustom created = buildItem(block);

                    Registry.register(Registries.ITEM, id, created);
                    return created;
                }, true);

                addBlockEntitySupport(block);
                Mappet.customBlocks.registerRuntime(data, block, item);
                block.initializeStateCaches();

                Mappet.LOGGER.info("Registered custom block {} at runtime", id);

                return block;
            }
            catch (Exception e)
            {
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
            block.applyStateDefaults(data);
            block.refreshStateCachesIfChanged(data);
            WorldEditBlockCompat.ensureBlockType(block);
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
        migrateLoadedStates(block);
        WorldEditBlockCompat.refreshBlockType(block);
        Mappet.LOGGER.info("Rebuilt live state schema for custom block {}", block.getRegistryId());
    }

    /** Maps an old block state onto the rebuilt schema. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static BlockState mapState(BlockState oldState, BlockCustom block)
    {
        if (block == null)
        {
            return oldState;
        }

        BlockState result = block.getDefaultState();
        StateManager<Block, BlockState> manager = block.getStateManager();

        if (oldState == null)
        {
            return result;
        }

        for (Map.Entry<Property<?>, Comparable<?>> entry : oldState.getEntries().entrySet())
        {
            Property<?> oldProperty = entry.getKey();
            Property<?> newProperty = manager.getProperty(oldProperty.getName());

            if (newProperty == null)
            {
                if ("horizontal_facing".equals(oldProperty.getName()))
                {
                    newProperty = manager.getProperty("facing");
                }
                else if ("facing".equals(oldProperty.getName()))
                {
                    newProperty = manager.getProperty("horizontal_facing");
                }
                else if ("door_half".equals(oldProperty.getName()))
                {
                    newProperty = manager.getProperty("half");
                }
            }

            if (newProperty == null)
            {
                continue;
            }

            String valueName = ((Property) oldProperty).name((Comparable) entry.getValue());
            Optional<?> parsed = parseMappedValue(newProperty, valueName);

            if (parsed.isPresent())
            {
                result = result.with((Property) newProperty, (Comparable) parsed.get());
            }
        }

        return result;
    }

    @SuppressWarnings("rawtypes")
    private static Optional<?> parseMappedValue(Property property, String valueName)
    {
        Optional<?> parsed = property.parse(valueName);

        if (parsed.isPresent())
        {
            return parsed;
        }

        String mapped = alternatePropertyValue(property.getName(), valueName);

        return mapped.equals(valueName) ? Optional.empty() : property.parse(mapped);
    }

    private static String alternatePropertyValue(String propertyName, String valueName)
    {
        if (!"half".equals(propertyName) || valueName == null)
        {
            return valueName;
        }

        return switch (valueName)
        {
            case "lower" -> "bottom";
            case "upper" -> "top";
            case "bottom" -> "lower";
            case "top" -> "upper";
            default -> valueName;
        };
    }

    /**
     * Removes unknown or invalid saved properties from custom block palette entries
     * before Minecraft decodes a chunk with the current schema.
     */
    public static void sanitizeChunkTag(NbtCompound nbt)
    {
        if (nbt == null)
        {
            return;
        }

        CustomContentMigration.translateChunkTag(nbt);

        if (!nbt.contains("sections", NbtElement.LIST_TYPE))
        {
            return;
        }

        NbtList sections = nbt.getList("sections", NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < sections.size(); i++)
        {
            NbtCompound section = sections.getCompound(i);

            if (!section.contains("block_states", NbtElement.COMPOUND_TYPE))
            {
                continue;
            }

            NbtCompound blockStates = section.getCompound("block_states");

            if (!blockStates.contains("palette", NbtElement.LIST_TYPE))
            {
                continue;
            }

            NbtList palette = blockStates.getList("palette", NbtElement.COMPOUND_TYPE);

            for (int j = 0; j < palette.size(); j++)
            {
                NbtCompound entry = palette.getCompound(j);
                Identifier id = Identifier.tryParse(entry.getString("Name"));

                if (id == null)
                {
                    continue;
                }

                Block block = Registries.BLOCK.get(id);

                if (!(block instanceof BlockCustom custom)
                    || !entry.contains("Properties", NbtElement.COMPOUND_TYPE))
                {
                    continue;
                }

                NbtCompound properties = entry.getCompound("Properties");
                StateManager<Block, BlockState> manager = custom.getStateManager();

                for (String key : new ArrayList<String>(properties.getKeys()))
                {
                    Property<?> property = manager.getProperty(key);

                    if (property == null)
                    {
                        properties.remove(key);
                        continue;
                    }

                    String value = properties.getString(key);
                    Optional<?> parsed = parseMappedValue(property, value);

                    if (parsed.isPresent())
                    {
                        String mapped = alternatePropertyValue(property.getName(), value);

                        if (!mapped.equals(value) && property.parse(value).isEmpty())
                        {
                            properties.putString(key, mapped);
                        }

                        continue;
                    }

                    properties.remove(key);
                }

                if (properties.getKeys().isEmpty())
                {
                    entry.remove("Properties");
                }
            }
        }
    }

    /** Replaces old states of the block in every loaded server chunk so saving stays valid. */
    private static void migrateLoadedStates(BlockCustom block)
    {
        MinecraftServer server = Mappet.server;

        if (server == null || server.getThread() != Thread.currentThread())
        {
            return;
        }

        Map<ServerWorld, List<BlockPos>> changed = new HashMap<ServerWorld, List<BlockPos>>();

        for (ServerWorld world : server.getWorlds())
        {
            if (world == null)
            {
                continue;
            }

            ThreadedAnvilChunkStorageAccessor storage =
                (ThreadedAnvilChunkStorageAccessor) world.getChunkManager().threadedAnvilChunkStorage;
            LongSet loaded = storage.mappet$getLoadedChunks();

            if (loaded == null)
            {
                continue;
            }

            List<BlockPos> worldChanged = changed.computeIfAbsent(world, key -> new ArrayList<BlockPos>());

            for (long packed : loaded.toLongArray())
            {
                int chunkX = ChunkPos.getPackedX(packed);
                int chunkZ = ChunkPos.getPackedZ(packed);
                WorldChunk chunk = world.getChunkManager().getWorldChunk(chunkX, chunkZ);

                if (chunk == null)
                {
                    continue;
                }

                ChunkSection[] sections = chunk.getSectionArray();

                for (int index = 0; index < sections.length; index++)
                {
                    ChunkSection section = sections[index];

                    if (section == null || section.isEmpty()
                        || !section.hasAny(state -> state.getBlock() == block))
                    {
                        continue;
                    }

                    int baseY = chunk.getBottomY() + index * 16;

                    for (int y = 0; y < 16; y++)
                    {
                        for (int z = 0; z < 16; z++)
                        {
                            for (int x = 0; x < 16; x++)
                            {
                                BlockState old = section.getBlockState(x, y, z);

                                if (old.getBlock() != block)
                                {
                                    continue;
                                }

                                BlockState mapped = mapState(old, block);

                                if (mapped != old)
                                {
                                    BlockPos pos = new BlockPos(chunkX * 16 + x, baseY + y, chunkZ * 16 + z);
                                    world.setBlockState(pos, mapped,
                                        Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                                    worldChanged.add(pos);
                                }
                            }
                        }
                    }
                }
            }
        }

        int changedCount = 0;

        /* Update neighbour-dependent states only after every old state is replaced. */
        for (Map.Entry<ServerWorld, List<BlockPos>> entry : changed.entrySet())
        {
            ServerWorld world = entry.getKey();

            for (BlockPos pos : entry.getValue())
            {
                BlockState current = world.getBlockState(pos);

                if (current.getBlock() == block)
                {
                    BlockState updated = block.updateMigratedState(current, world, pos);

                    if (updated != current)
                    {
                        world.setBlockState(pos, updated, Block.NOTIFY_ALL | Block.FORCE_STATE);
                        current = updated;
                    }

                    current.updateNeighbors(world, pos, Block.NOTIFY_LISTENERS);
                }
            }

            changedCount += entry.getValue().size();
        }

        if (changedCount > 0)
        {
            Mappet.LOGGER.info("Migrated {} placed state(s) of custom block {}", changedCount, block.getRegistryId());
        }
    }

    /**
     * Re-checks sky light around loose custom models after their opacity rules
     * changed, so previously saved dark light data is corrected on chunk load.
     */
    public static void relightLooseBlocks(ServerWorld world, WorldChunk chunk)
    {
        if (world == null || chunk == null)
        {
            return;
        }

        ChunkSection[] sections = chunk.getSectionArray();

        for (int index = 0; index < sections.length; index++)
        {
            ChunkSection section = sections[index];

            if (section == null || section.isEmpty() || !section.hasAny(RuntimeCustomBlocks::isLooseCustomState))
            {
                continue;
            }

            int baseY = chunk.getBottomY() + index * 16;

            for (int y = 0; y < 16; y++)
            {
                for (int z = 0; z < 16; z++)
                {
                    for (int x = 0; x < 16; x++)
                    {
                        BlockState state = section.getBlockState(x, y, z);

                        if (!isLooseCustomState(state))
                        {
                            continue;
                        }

                        BlockPos pos = new BlockPos(chunk.getPos().getStartX() + x, baseY + y,
                            chunk.getPos().getStartZ() + z);

                        if (world.getLightLevel(LightType.SKY, pos) < world.getMaxLightLevel())
                        {
                            world.getChunkManager().getLightingProvider().checkBlock(pos);
                        }
                    }
                }
            }
        }
    }

    private static boolean isLooseCustomState(BlockState state)
    {
        if (!(state.getBlock() instanceof BlockCustom block))
        {
            return false;
        }

        CustomBlockData data = block.getDefinition();

        if (data == null || data.form == null || !"full".equals(data.form))
        {
            return false;
        }

        if (data.isModelOversized())
        {
            return true;
        }

        return data.model != null && !data.model.trim().isEmpty()
            && !mchorse.mappet.client.renders.block.ConfigMeshParser.isModelFullCube(data.model);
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

    /** Registers every config definition that the local registry is missing. */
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
            if (data == null)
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
