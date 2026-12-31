package mchorse.mappet.api.scripts.code;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.blocks.ScriptTileEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptNpc;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.mappet.MappetSchematic;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptEntityItem;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.utils.RayTracing;
import mchorse.mappet.client.morphs.WorldMorph;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.utils.MathUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.MorphManager;
import net.minecraft.block.Block;
import net.minecraft.state.property.Property;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;

import javax.vecmath.Vector3d;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class ScriptWorld implements IScriptWorld
{
    public static final int MAX_VOLUME = 100;

    private record PendingState(BlockPos pos, BlockState state) {}

    /**
     * State an event is about before it is applied to the world (for example a
     * block being placed). Scripts querying that position through the world
     * during the synchronous trigger see this state instead of the old block.
     */
    private static final ThreadLocal<ArrayDeque<PendingState>> PENDING_STATES =
        ThreadLocal.withInitial(ArrayDeque::new);

    private World world;
    private BlockPos.Mutable pos = new BlockPos.Mutable();

    public static void pushPendingState(BlockPos pos, BlockState state)
    {
        if (pos != null && state != null)
        {
            PENDING_STATES.get().push(new PendingState(pos.toImmutable(), state));
        }
    }

    public static void popPendingState()
    {
        ArrayDeque<PendingState> stack = PENDING_STATES.get();

        if (!stack.isEmpty())
        {
            stack.pop();
        }

        if (stack.isEmpty())
        {
            PENDING_STATES.remove();
        }
    }

    private static BlockState getPendingState(int x, int y, int z)
    {
        ArrayDeque<PendingState> stack = PENDING_STATES.get();

        if (!stack.isEmpty())
        {
            PendingState top = stack.peek();
            BlockPos pos = top.pos();

            if (pos.getX() == x && pos.getY() == y && pos.getZ() == z)
            {
                return top.state();
            }
        }

        return null;
    }

    public ScriptWorld(World world)
    {
        this.world = world;
    }

    @Override
    public World getMinecraftWorld()
    {
        return this.world;
    }

    @Override
    public void setGameRule(String gameRule, Object value)
    {
        if (value instanceof Boolean || value instanceof String || value instanceof Integer)
        {
            this.world.getServer().getCommandManager().executeWithPrefix(this.world.getServer().getCommandSource(), "gamerule " + gameRule + " " + value);
        }
        else
        {
            throw new IllegalArgumentException("Unsupported game rule value type: " + value.getClass());
        }
    }

    @Override
    public Object getGameRule(String gameRule)
    {
        if (this.world.getGameRules().toNbt().contains(gameRule))
        {
            String value = this.world.getGameRules().toNbt().getString(gameRule);

            if (value.equals("true") || value.equals("false"))
            {
                return Boolean.valueOf(value);
            }
            else
            {
                try
                {
                    return Integer.valueOf(value);
                }
                catch (NumberFormatException e)
                {
                    return value;
                }
            }
        }
        else
        {
            throw new IllegalArgumentException("No such game rule: " + gameRule);
        }
    }


    @Override
    public void setBlock(IScriptBlockState state, int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return;
        }

        this.world.setBlockState(this.pos, state.getMinecraftBlockState(), 2 | 4);
    }

    @Override
    public void setBlock(String blockId, int x, int y, int z)
    {
        this.setBlock(ScriptBlockState.parse(blockId), x, y, z);
    }

    @Override
    public void removeBlock(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return;
        }

        this.world.removeBlock(this.pos, false);
    }

    @Override
    public IScriptBlockState getBlock(int x, int y, int z)
    {
        BlockState pending = getPendingState(x, y, z);

        if (pending != null)
        {
            return ScriptBlockState.create(pending);
        }

        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return ScriptBlockState.AIR;
        }

        BlockState blockState = this.world.getBlockState(this.pos);

        return ScriptBlockState.create(blockState);
    }

    @Override
    public IScriptBlockState getBlock(ScriptVector pos)
    {
        return getBlock((int) pos.x, (int) pos.y, (int) pos.z);
    }

    @Override
    public boolean hasBlockEntity(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return false;
        }

        return this.world.getBlockEntity(this.pos) != null;
    }


    //@Override
    public void replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, Vector3d pos, int radius)
    {
        processBlocksInRegion(pos, radius, (x, y, z) ->
        {
            IScriptBlockState currentBlock = getBlock(x, y, z);

            if (currentBlock.isSame(blockToBeReplaced))
            {
                setBlock(newBlock, x, y, z);
            }
        });
    }

    //@Override
    public void replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, Vector3d pos, int radius)
    {
        processBlocksInRegion(pos, radius, (x, y, z) ->
        {
            IScriptBlockState currentBlock = getBlock(x, y, z);

            if (currentBlock.isSame(blockToBeReplaced))
            {
                setBlockEntity(x, y, z, newBlock, tileData);
            }
        });
    }

    private void processBlocksInRegion(Vector3d pos, int radius, BlockPosConsumer consumer)
    {
        int minX = (int) Math.floor(pos.x - radius);
        int maxX = (int) Math.ceil(pos.x + radius);
        int minY = (int) Math.floor(pos.y - radius);
        int maxY = (int) Math.ceil(pos.y + radius);
        int minZ = (int) Math.floor(pos.z - radius);
        int maxZ = (int) Math.ceil(pos.z + radius);

        for (int x = minX; x <= maxX; x++)
        {
            for (int y = minY; y <= maxY; y++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
                    {
                        continue;
                    }

                    double dx = pos.x - (x + 0.5);
                    double dy = pos.y - (y + 0.5);
                    double dz = pos.z - (z + 0.5);
                    double distanceSquared = dx * dx + dy * dy + dz * dz;

                    if (distanceSquared <= (radius * radius))
                    {
                        consumer.accept(x, y, z);
                    }
                }
            }
        }
    }

    @Override
    public void replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, Vector3d pos1, Vector3d pos2)
    {
        processBlocksInRegion(pos1, pos2, (x, y, z) ->
        {
            IScriptBlockState currentBlock = getBlock(x, y, z);

            if (currentBlock.isSame(blockToBeReplaced))
            {
                setBlock(newBlock, x, y, z);
            }
        });
    }

    @Override
    public void replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, Vector3d pos1, Vector3d pos2)
    {
        processBlocksInRegion(pos1, pos2, (x, y, z) ->
        {
            IScriptBlockState currentBlock = getBlock(x, y, z);

            if (currentBlock.isSame(blockToBeReplaced))
            {
                setBlockEntity(x, y, z, newBlock, tileData);
            }
        });
    }

    private void processBlocksInRegion(Vector3d pos1, Vector3d pos2, BlockPosConsumer consumer)
    {
        for (int x = (int) Math.min(pos1.x, pos2.x); x <= Math.max(pos1.x, pos2.x); x++)
        {
            for (int y = (int) Math.min(pos1.y, pos2.y); y <= Math.max(pos1.y, pos2.y); y++)
            {
                for (int z = (int) Math.min(pos1.z, pos2.z); z <= Math.max(pos1.z, pos2.z); z++)
                {
                    if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
                    {
                        continue;
                    }

                    consumer.accept(x, y, z);
                }
            }
        }
    }

    @FunctionalInterface
    private interface BlockPosConsumer
    {
        void accept(int x, int y, int z);
    }

    @Override
    public IScriptTileEntity getBlockEntity(int x, int y, int z)
    {
        if (!this.hasBlockEntity(x, y, z))
        {
            return null;
        }

        return ScriptTileEntity.create(this.world.getBlockEntity(this.pos.set(x, y, z)));
    }

    @Override
    public boolean hasInventory(int x, int y, int z)
    {
        this.pos.set(x, y, z);

        return this.world.isChunkLoaded(this.pos) && this.world.getBlockEntity(this.pos) instanceof Inventory;
    }

    @Override
    public IScriptInventory getInventory(int x, int y, int z)
    {
        if (this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            BlockEntity tile = this.world.getBlockEntity(this.pos);

            if (tile instanceof Inventory)
            {
                return new ScriptInventory((Inventory) tile);
            }
        }

        return null;
    }

    @Override
    public boolean isRaining()
    {
        return this.world.isRaining();
    }

    @Override
    public void setRaining(boolean raining)
    {
        ((ServerWorld) this.world).setWeather(0, raining ? 6000 : 0, raining, raining);
    }

    @Override
    public long getTime()
    {
        return this.world.getTimeOfDay();
    }

    @Override
    public void setTime(long time)
    {
        ((ServerWorld) this.world).setTimeOfDay(time);
    }

    @Override
    public long getTotalTime()
    {
        return this.world.getTime();
    }

    @Override
    public int getDimensionId()
    {
        return this.world.getRegistryKey() == World.NETHER ? -1 : this.world.getRegistryKey() == World.END ? 1 : 0;
    }

    @Override
    public String getBiome(int x, int y, int z)
    {
        return this.world.getBiome(new BlockPos(x, y, z)).getKey().map((key) -> key.getValue().toString()).orElse("");
    }

    @Override
    public String getBiome(ScriptVector pos)
    {
        return this.getBiome((int) pos.x, (int) pos.y, (int) pos.z);
    }

    @Override
    public int getLight(int x, int y, int z)
    {
        return this.world.getLightLevel(new BlockPos(x, y, z));
    }

    @Override
    public int getLight(ScriptVector pos)
    {
        return this.getLight((int) pos.x, (int) pos.y, (int) pos.z);
    }

    @Override
    public int getLight(int x, int y, int z, boolean checkNeighbors)
    {
        return this.world.getLightLevel(new BlockPos(x, y, z));
    }

    @Override
    public int getLight(ScriptVector pos, boolean checkNeighbors)
    {
        return this.getLight((int) pos.x, (int) pos.y, (int) pos.z, checkNeighbors);
    }

    @Override
    public boolean isChunkLoaded(int x, int z)
    {
        return this.world.isChunkLoaded(x >> 4, z >> 4);
    }

    @Override
    public void loadChunk(int x, int z)
    {
        this.world.getChunk(x >> 4, z >> 4);
    }

    @Override
    public void delete()
    {
        throw new UnsupportedOperationException("Cannot delete the vanilla dimension!");
    }

    @Override
    public void spawnParticles(ParticleType type, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed, int... args)
    {
        ((ServerWorld) this.world).spawnParticles((ParticleEffect) type, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnParticles(IScriptPlayer entity, ParticleType type, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed, int... args)
    {
        if (entity == null)
        {
            return;
        }

        ((ServerWorld) this.world).spawnParticles(entity.getMinecraftPlayer(), (ParticleEffect) type, longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public IScriptEntity spawnEntity(String id, double x, double y, double z, INBTCompound compound)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return null;
        }

        NbtCompound tag = new NbtCompound();

        if (compound != null)
        {
            tag.copyFrom(compound.getNbtCompound());
        }

        tag.putString("id", id);

        Entity entity = EntityType.loadEntityWithPassengers(tag, this.world, loaded -> {
            loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(), loaded.getPitch());
            this.world.spawnEntity(loaded);
            return loaded;
        });

        return entity == null ? null : ScriptEntity.create(entity);
    }

    @Override
    public IScriptNpc spawnNpc(String id, String state, double x, double y, double z)
    {
        Npc npc = Mappet.npcs.load(id);

        if (npc == null)
        {
            return null;
        }

        NpcState npcState = npc.states.get(state);

        if (npcState == null)
        {
            return null;
        }

        EntityNpc entity = new EntityNpc(Mappet.npcEntity, this.world);

        entity.setPosition(x, y, z);
        entity.setNpc(npc, npcState);

        entity.getWorld().spawnEntity(entity);
        entity.initialize();

        if (!npc.serializeNBT().getString("StateName").equals("default"))
        {
            entity.setStringInData("StateName", state);
        }

        return new ScriptNpc(entity);
    }

    @Override
    public IScriptNpc spawnNpc(String id, String state, double x, double y, double z, float yaw, float pitch, float headYaw)
    {
        Npc npc = Mappet.npcs.load(id);

        if (npc == null)
        {
            return null;
        }

        NpcState npcState = npc.states.get(state);

        if (npcState == null)
        {
            return null;
        }

        EntityNpc entity = new EntityNpc(Mappet.npcEntity, this.world);

        entity.refreshPositionAndAngles(x, y, z, yaw, pitch);
        entity.setHeadYaw(headYaw);
        entity.setNpc(npc, npcState);

        entity.getWorld().spawnEntity(entity);
        entity.initialize();

        if (!npc.serializeNBT().getString("StateName").equals("default"))
        {
            entity.setStringInData("StateName", state);
        }

        return new ScriptNpc(entity);
    }

    @Override
    public List<IScriptEntity> getEntities(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return getEntities(x1, y1, z1, x2, y2, z2, false);
    }

    @Override
    public List<IScriptEntity> getEntities(double x1, double y1, double z1, double x2, double y2, double z2, boolean ignoreVolumeLimit)
    {
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        double minX = Math.min(x1, x2);
        double minY = Math.min(y1, y2);
        double minZ = Math.min(z1, z2);
        double maxX = Math.max(x1, x2);
        double maxY = Math.max(y1, y2);
        double maxZ = Math.max(z1, z2);

        if (!ignoreVolumeLimit && (maxX - minX > MAX_VOLUME || maxY - minY > MAX_VOLUME || maxZ - minZ > MAX_VOLUME))
        {
            return entities;
        }

        for (Entity entity : this.world.getOtherEntities(null, new Box(minX, minY, minZ, maxX, maxY, maxZ)))
        {
            entities.add(ScriptEntity.create(entity));
        }

        return entities;
    }

    @Override
    public List<IScriptEntity> getEntities(double x, double y, double z, double radius)
    {
        radius = Math.abs(radius);
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        if (radius > MAX_VOLUME / 2)
        {
            return entities;
        }

        double minX = x - radius;
        double minY = y - radius;
        double minZ = z - radius;
        double maxX = x + radius;
        double maxY = y + radius;
        double maxZ = z + radius;

        if (!this.world.isChunkLoaded(this.pos.set(minX, minY, minZ)) || !this.world.isChunkLoaded(this.pos.set(maxX, maxY, maxZ)))
        {
            return entities;
        }

        for (Entity entity : this.world.getOtherEntities(null, new Box(minX, minY, minZ, maxX, maxY, maxZ)))
        {
            Box box = entity.getBoundingBox();
            double eX = (box.minX + box.maxX) / 2D;
            double eY = (box.minY + box.maxY) / 2D;
            double eZ = (box.minZ + box.maxZ) / 2D;

            double dX = x - eX;
            double dY = y - eY;
            double dZ = z - eZ;

            if (dX * dX + dY * dY + dZ * dZ < radius * radius)
            {
                entities.add(ScriptEntity.create(entity));
            }
        }

        return entities;
    }

    @Override
    public void playSound(String event, double x, double y, double z, float volume, float pitch)
    {
        for (ServerPlayerEntity player : this.world.getServer().getPlayerManager().getPlayerList())
        {
            WorldUtils.playSound(player, event, x, y, z, volume, pitch);
        }
    }

    @Override
    public void stopSound(String event, String category)
    {
        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);
        SoundCategory soundCategory = category == null || category.isEmpty() ? null : SoundCategory.valueOf(category.toUpperCase(java.util.Locale.ROOT));

        for (ServerPlayerEntity player : this.world.getServer().getPlayerManager().getPlayerList())
        {
            player.networkHandler.sendPacket(new StopSoundS2CPacket(id, soundCategory));
        }
    }

    @Override
    public IScriptEntityItem dropItemStack(IScriptItemStack stack, double x, double y, double z, double mx, double my, double mz)
    {
        if (stack == null || stack.isEmpty())
        {
            return null;
        }

        ItemEntity item = new ItemEntity(this.world, x, y, z, stack.getMinecraftItemStack().copy());

        item.setVelocity(mx, my, mz);

        this.world.spawnEntity(item);

        return (IScriptEntityItem) ScriptEntity.create(item);
    }

    @Override
    public void explode(IScriptEntity exploder, double x, double y, double z, float distance, boolean blazeGround, boolean destroyTerrain)
    {
        this.world.createExplosion(exploder == null ? null : exploder.getMinecraftEntity(), x, y, z, distance, blazeGround,
            destroyTerrain ? World.ExplosionSourceType.TNT : World.ExplosionSourceType.NONE);
    }

    @Override
    public IScriptRayTrace rayTrace(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new ScriptRayTrace(RayTracing.rayTraceWithEntity(this.world, x1, y1, z1, x2, y2, z2));
    }

    @Override
    public IScriptRayTrace rayTraceBlock(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new ScriptRayTrace(RayTracing.rayTrace(this.world, x1, y1, z1, x2, y2, z2));
    }

    @Override
    public boolean isActive(int x, int y, int z)
    {
        return this.world.getEmittedRedstonePower(new BlockPos(x, y, z), Direction.UP) > 0;
    }

    @Override
    public boolean testForBlock(int x, int y, int z, String blockId, int meta)
    {
        Block value = Registries.BLOCK.get(new Identifier(blockId));
        List<BlockState> validStates = value.getStateManager().getStates();
        BlockState state = meta >= 0 && meta < validStates.size() ? validStates.get(meta) : value.getDefaultState();

        return this.getBlock(x, y, z).isSame(ScriptBlockState.create(state));
    }

    @Override
    public void fill(IScriptBlockState state, int x1, int y1, int z1, int x2, int y2, int z2)
    {
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    this.setBlock(state, x, y, z);
                }
            }
        }
    }

    @Override
    public IScriptEntity summonFallingBlock(double x, double y, double z, String blockId, int meta)
    {
        NbtCompound nbt = new NbtCompound();

        nbt.putString("Block", blockId);
        nbt.putInt("Data", meta);
        nbt.putInt("Time", 1);

        return this.spawnEntity("minecraft:falling_block", x, y, z, new ScriptNBTCompound(nbt));
    }

    @Override
    public IScriptEntity setFallingBlock(int x, int y, int z)
    {
        IScriptBlockState state = getBlock(x, y, z);

        if (state.isAir())
        {
            return null;
        }

        NbtCompound nbt = new NbtCompound();

        nbt.putString("Block", state.getBlockId());
        nbt.putInt("Data", state.getMeta());
        nbt.putInt("Time", 1);

        Block block = Registries.BLOCK.get(new Identifier(state.getBlockId()));

        if (block != null)
        {
            List<BlockState> states = block.getStateManager().getStates();
            BlockState blockState = state.getMeta() >= 0 && state.getMeta() < states.size() ? states.get(state.getMeta()) : block.getDefaultState();

            for (Property<?> property : blockState.getProperties())
            {
                nbt.putString(property.getName(), blockState.get(property).toString());
            }
        }

        if (hasBlockEntity(x, y, z))
        {
            nbt.put("BlockEntityData", this.getBlockEntity(x, y, z).getData().getNbtCompound());
        }

        this.world.removeBlockEntity(this.pos.set(x, y, z));
        this.world.setBlockState(this.pos.set(x, y, z), Blocks.AIR.getDefaultState(), 3);

        return this.spawnEntity("minecraft:falling_block", x + 0.5, y + 0.5, z + 0.5, new ScriptNBTCompound(nbt));
    }

    @Override
    public void setBlockEntity(int x, int y, int z, IScriptBlockState blockState, INBTCompound tileData)
    {
        setBlock(blockState, x, y, z);
        tileData.setInt("x", x);
        tileData.setInt("y", y);
        tileData.setInt("z", z);
        getBlockEntity(x, y, z).setData(tileData);
    }

    @Override
    public void fillTileEntities(int x1, int y1, int z1, int x2, int y2, int z2, IScriptBlockState blockState, INBTCompound tileData)
    {
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    setBlockEntity(x, y, z, blockState, tileData);
                }
            }
        }
    }

    @Override
    public void clone(int x, int y, int z, int xNew, int yNew, int zNew)
    {
        IScriptBlockState state = getBlock(x, y, z);

        if (!state.getBlockId().equals("minecraft:air"))
        {
            setBlock(state, xNew, yNew, zNew);

            if (getBlockEntity(x, y, z) != null)
            {
                INBTCompound tile = getBlockEntity(x, y, z).getData();
                tile.setInt("x", xNew);
                tile.setInt("y", yNew);
                tile.setInt("z", zNew);
                setBlock(state, x, y, z);
                getBlockEntity(xNew, yNew, zNew).setData(tile);
            }
        }
    }

    @Override
    public void clone(int x1, int y1, int z1, int x2, int y2, int z2, int xNew, int yNew, int zNew)
    {
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);
        int xCentre = (xMin + xMax) / 2;
        int yCentre = (yMin + yMax) / 2;
        int zCentre = (zMin + zMax) / 2;

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    clone(x, y, z, xNew + x - xCentre, yNew + y - yCentre, zNew + z - zCentre);
                }
            }
        }
    }

    @Override
    public IScriptItemStack getBlockStackWithTile(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return ScriptItemStack.EMPTY;
        }

        BlockState blockState = this.world.getBlockState(this.pos);
        Block block = blockState.getBlock();

        if (block == Blocks.AIR)
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack itemStack;
        Item itemFromBlock = block.asItem();

        if (itemFromBlock == Items.AIR)
        {
            itemStack = block.getPickStack(this.world, this.pos, blockState);

            if (itemStack.isEmpty())
            {
                return ScriptItemStack.EMPTY;
            }
        }
        else
        {
            itemStack = new ItemStack(itemFromBlock);
        }

        BlockEntity tileEntity = this.world.getBlockEntity(this.pos);

        if (tileEntity != null)
        {
            NbtCompound tileEntityNBT = tileEntity.createNbtWithId();

            NbtCompound itemStackNBT = new NbtCompound();

            itemStackNBT.put("BlockEntityTag", tileEntityNBT);
            itemStack.setNbt(itemStackNBT);
        }

        return ScriptItemStack.create(itemStack);
    }

    /* Mappet stuff */

    @Override
    public void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, int range, IScriptPlayer player)
    {
        if (morph == null)
        {
            return;
        }

        WorldMorph worldMorph = new WorldMorph();

        worldMorph.morph = morph;
        worldMorph.expiration = expiration;
        worldMorph.x = x;
        worldMorph.y = y;
        worldMorph.z = z;
        worldMorph.yaw = yaw;
        worldMorph.pitch = pitch;

        if (player == null)
        {
            double distance = MathUtils.clamp(range, 1, 256);

            for (ServerPlayerEntity target : this.world.getServer().getPlayerManager().getPlayerList())
            {
                if (target.getWorld() == this.world && target.squaredDistanceTo(x, y, z) <= distance * distance)
                {
                    Dispatcher.sendTo(new PacketWorldMorph(worldMorph), target);
                }
            }
        }
        else
        {
            Dispatcher.sendTo(new PacketWorldMorph(worldMorph), player.getMinecraftPlayer());
        }
    }

    @Override
    public MappetSchematic createSchematic()
    {
        return MappetSchematic.create(this);
    }


    /* BlockBuster stuff */

    @Override
    public IScriptEntity shootBBGunProjectile(IScriptEntity shooter, double x, double y, double z, double yaw, double pitch, String gunPropsNbtString)
    {
        if (shooter.getMinecraftEntity() instanceof LivingEntity && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("blockbuster"))
        {
            try
            {
                return this.shootBBGunProjectileMethod(shooter, x, y, z, yaw, pitch, gunPropsNbtString);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        return null;
    }
    private IScriptEntity shootBBGunProjectileMethod(IScriptEntity shooter, double x, double y, double z, double yaw, double pitch, String gunPropsNbtString) throws CommandSyntaxException
    {
        ScriptFactory factory = new ScriptFactory();

        LivingEntity entityLivingBase = (LivingEntity) shooter.getMinecraftEntity();
        GunProps gunProps = new GunProps((factory.createCompound(gunPropsNbtString)).getCompound("Gun").getCompound("Projectile").getNbtCompound());

        gunProps.fromNBT(factory.createCompound(gunPropsNbtString).getCompound("Gun").getNbtCompound());

        EntityGunProjectile projectile = new EntityGunProjectile(entityLivingBase.getWorld(), gunProps, MorphManager.INSTANCE.morphFromNBT(gunProps.projectileMorph));

        projectile.setPosition(x, y, z);
        projectile.setPitch((float) pitch);
        projectile.setYaw((float) yaw);
        projectile.shootFrom(entityLivingBase);
        projectile.setInitialMotion();
        entityLivingBase.getWorld().spawnEntity(projectile);

        IScriptEntity spawnedEntity = ScriptEntity.create(projectile);

        return spawnedEntity;
    }
}
