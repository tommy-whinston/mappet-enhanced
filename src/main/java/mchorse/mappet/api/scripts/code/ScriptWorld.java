package mchorse.mappet.api.scripts.code;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.blocks.ScriptTileEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptNpc;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.mappet.MappetSchematic;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.code.scheduling.ScheduledScriptFork;
import mchorse.mappet.api.scripts.code.scoreboard.ScriptScoreboard;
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
import mchorse.mappet.api.scripts.user.scoreboard.IScriptScoreboard;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.RayTracing;
import mchorse.mappet.client.morphs.WorldMorph;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.utils.MathUtils;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.EntitySelectorReader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Property;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

import javax.vecmath.Vector3d;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ScriptWorld implements IScriptWorld
{
    public static final int MAX_VOLUME = 100;

    /** Maximum number of blocks touched by fill/replace/clone operations. */
    public static final int MAX_BLOCK_VOLUME = 32768;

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
        Object actual = value;

        if (value instanceof Number number)
        {
            double doubleValue = number.doubleValue();

            if (doubleValue == Math.rint(doubleValue))
            {
                actual = (int) doubleValue;
            }
        }

        if (actual instanceof Boolean || actual instanceof String || actual instanceof Integer)
        {
            this.world.getServer().getCommandManager().executeWithPrefix(this.world.getServer().getCommandSource(), "gamerule " + gameRule + " " + actual);
        }
        else
        {
            throw new IllegalArgumentException("Unsupported game rule value type: " + (value == null ? "null" : value.getClass()));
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
        return null;
    }


    @Override
    public void setBlock(IScriptBlockState state, int x, int y, int z)
    {
        this.setBlockAndUpdate(state, x, y, z);
    }

    @Override
    public boolean setBlock(IScriptBlockState state, int x, int y, int z, int flags)
    {
        if (state == null || !this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return false;
        }

        return this.world.setBlockState(this.pos, state.getMinecraftBlockState(), flags);
    }

    @Override
    public boolean setBlock(IScriptBlockState state, int x, int y, int z, boolean notifyNeighbors)
    {
        return this.setBlock(state, x, y, z, notifyNeighbors ? 3 : 2);
    }

    @Override
    public boolean setBlockAndUpdate(IScriptBlockState state, int x, int y, int z)
    {
        return this.setBlock(state, x, y, z, 3);
    }

    @Override
    public boolean breakBlock(int x, int y, int z, boolean dropItems, IScriptEntity breaker)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return false;
        }

        Entity entity = breaker == null ? null : breaker.getMinecraftEntity();

        return this.world.breakBlock(this.pos, dropItems, entity, 3);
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
        return pos == null ? ScriptBlockState.AIR : getBlock((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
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


    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, Vector3d pos, int radius)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, null, new ScriptVector(pos.x, pos.y, pos.z), radius);
    }

    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, Vector3d pos, int radius)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, tileData, new ScriptVector(pos.x, pos.y, pos.z), radius);
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, Vector3d pos1, Vector3d pos2)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, null, new ScriptVector(pos1.x, pos1.y, pos1.z), new ScriptVector(pos2.x, pos2.y, pos2.z));
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, Vector3d pos1, Vector3d pos2)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, tileData, new ScriptVector(pos1.x, pos1.y, pos1.z), new ScriptVector(pos2.x, pos2.y, pos2.z));
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, ScriptVector pos1, ScriptVector pos2)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, null, pos1, pos2);
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, ScriptVector pos1, ScriptVector pos2)
    {
        if (blockToBeReplaced == null || newBlock == null || pos1 == null || pos2 == null)
        {
            return 0;
        }

        int xMin = (int) Math.floor(Math.min(pos1.x, pos2.x));
        int xMax = (int) Math.floor(Math.max(pos1.x, pos2.x));
        int yMin = (int) Math.floor(Math.min(pos1.y, pos2.y));
        int yMax = (int) Math.floor(Math.max(pos1.y, pos2.y));
        int zMin = (int) Math.floor(Math.min(pos1.z, pos2.z));
        int zMax = (int) Math.floor(Math.max(pos1.z, pos2.z));

        long volume = (long) (xMax - xMin + 1) * (long) (yMax - yMin + 1) * (long) (zMax - zMin + 1);

        if (volume <= 0 || volume > MAX_BLOCK_VOLUME)
        {
            return 0;
        }

        int count = 0;

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
                    {
                        continue;
                    }

                    IScriptBlockState currentBlock = getBlock(x, y, z);

                    if (currentBlock != null && currentBlock.isSame(blockToBeReplaced))
                    {
                        boolean replaced = tileData == null
                            ? this.setBlock(newBlock, x, y, z, 3)
                            : this.setBlockEntity(x, y, z, newBlock, tileData);

                        if (replaced)
                        {
                            count++;
                        }
                    }
                }
            }
        }

        return count;
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, ScriptVector center, int radius)
    {
        return this.replaceBlocks(blockToBeReplaced, newBlock, null, center, radius);
    }

    @Override
    public int replaceBlocks(IScriptBlockState blockToBeReplaced, IScriptBlockState newBlock, INBTCompound tileData, ScriptVector center, int radius)
    {
        if (blockToBeReplaced == null || newBlock == null || center == null)
        {
            return 0;
        }

        int r = Math.abs(radius);
        double estimatedVolume = Math.ceil((4.0 / 3.0) * Math.PI * r * r * r);

        if (r > 0 && estimatedVolume > MAX_BLOCK_VOLUME)
        {
            return 0;
        }

        int minX = (int) Math.floor(center.x - r);
        int maxX = (int) Math.ceil(center.x + r);
        int minY = (int) Math.floor(center.y - r);
        int maxY = (int) Math.ceil(center.y + r);
        int minZ = (int) Math.floor(center.z - r);
        int maxZ = (int) Math.ceil(center.z + r);
        double radiusSquared = (double) r * r;
        int count = 0;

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

                    double dx = center.x - (x + 0.5);
                    double dy = center.y - (y + 0.5);
                    double dz = center.z - (z + 0.5);

                    if (dx * dx + dy * dy + dz * dz > radiusSquared)
                    {
                        continue;
                    }

                    IScriptBlockState currentBlock = getBlock(x, y, z);

                    if (currentBlock != null && currentBlock.isSame(blockToBeReplaced))
                    {
                        boolean replaced = tileData == null
                            ? this.setBlock(newBlock, x, y, z, 3)
                            : this.setBlockEntity(x, y, z, newBlock, tileData);

                        if (replaced)
                        {
                            count++;
                        }
                    }
                }
            }
        }

        return count;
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
    public IScriptTileEntity getBlockEntity(ScriptVector pos)
    {
        return pos == null ? null : this.getBlockEntity((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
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
    public boolean triggerCustomBlock(int x, int y, int z, String type, mchorse.mappet.api.scripts.user.IScriptEvent event)
    {
        return new ScriptFactory().triggerCustomBlock(this, x, y, z, type, event);
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity getRegion(int x, int y, int z)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptRegionSupport.findRegion(this.world, x, y, z);
    }

    @Override
    public List<mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity> getRegions()
    {
        return mchorse.mappet.api.scripts.code.content.ScriptRegionSupport.findRegions(this.world);
    }

    @Override
    public List<mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity> getRegions(String name)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptRegionSupport.findRegions(this.world, name);
    }

    @Override
    public boolean isRaining()
    {
        return this.world.isRaining();
    }

    @Override
    public void setRaining(boolean raining)
    {
        this.setWeather(0, raining ? 6000 : 0, raining, false);
    }

    @Override
    public boolean isThundering()
    {
        return this.world.isThundering();
    }

    @Override
    public void setThundering(boolean thundering)
    {
        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.setWeather(0, 6000, thundering || this.world.isRaining(), thundering);
        }
    }

    @Override
    public void setWeather(int clearTicks, int rainTicks, boolean raining, boolean thundering)
    {
        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.setWeather(Math.max(0, clearTicks), Math.max(0, rainTicks), raining, thundering);
        }
    }

    @Override
    public float getRainGradient(float delta)
    {
        return this.world.getRainGradient(delta);
    }

    @Override
    public float getThunderGradient(float delta)
    {
        return this.world.getThunderGradient(delta);
    }

    @Override
    public long getTime()
    {
        return this.world.getTimeOfDay();
    }

    @Override
    public void setTime(long time)
    {
        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.setTimeOfDay(time);
        }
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
    public String getDimensionKey()
    {
        RegistryKey<World> key = this.world.getRegistryKey();

        return key == null ? "" : key.getValue().toString();
    }

    @Override
    public String getBiome(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return "";
        }

        return this.world.getBiome(new BlockPos(x, y, z)).getKey().map((key) -> key.getValue().toString()).orElse("");
    }

    @Override
    public String getBiome(ScriptVector pos)
    {
        return pos == null ? "" : this.getBiome((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
    }

    @Override
    public int getLight(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return 0;
        }

        return this.world.getLightLevel(new BlockPos(x, y, z));
    }

    @Override
    public int getLight(ScriptVector pos)
    {
        return pos == null ? 0 : this.getLight((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
    }

    @Override
    public int getLight(int x, int y, int z, boolean checkNeighbors)
    {
        if (!checkNeighbors)
        {
            return this.getLight(x, y, z);
        }

        BlockPos pos = new BlockPos(x, y, z);
        int light = this.world.getLightLevel(pos);

        for (Direction direction : Direction.values())
        {
            light = Math.max(light, this.world.getLightLevel(pos.offset(direction)));
        }

        return light;
    }

    @Override
    public int getLight(ScriptVector pos, boolean checkNeighbors)
    {
        return this.getLight(pos);
    }

    @Override
    public int getBlockLight(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return 0;
        }

        return this.world.getLightLevel(LightType.BLOCK, this.pos);
    }

    @Override
    public int getSkyLight(int x, int y, int z)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return 0;
        }

        return this.world.getLightLevel(LightType.SKY, this.pos);
    }

    @Override
    public int getTopY(int x, int z)
    {
        return this.world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
    }

    @Override
    public boolean isBlockLoaded(int x, int y, int z)
    {
        return this.world.isChunkLoaded(this.pos.set(x, y, z));
    }

    @Override
    public ScriptVector getSpawnPoint()
    {
        BlockPos spawn = this.world.getSpawnPos();

        return new ScriptVector(spawn.getX(), spawn.getY(), spawn.getZ());
    }

    @Override
    public void setSpawnPoint(double x, double y, double z, float angle)
    {
        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.setSpawnPos(BlockPos.ofFloored(x, y, z), angle);
        }
    }

    @Override
    public boolean isDay()
    {
        return this.world.isDay();
    }

    @Override
    public boolean isNight()
    {
        return this.world.isNight();
    }

    @Override
    public List<IScriptPlayer> getPlayers()
    {
        List<IScriptPlayer> players = new ArrayList<IScriptPlayer>();

        for (PlayerEntity player : this.world.getPlayers())
        {
            if (player instanceof ServerPlayerEntity serverPlayer)
            {
                players.add(new ScriptPlayer(serverPlayer));
            }
        }

        return players;
    }

    @Override
    public IScriptPlayer getClosestPlayer(double x, double y, double z, double maxDistance)
    {
        PlayerEntity player = this.world.getClosestPlayer(x, y, z, maxDistance, false);

        return player instanceof ServerPlayerEntity serverPlayer ? new ScriptPlayer(serverPlayer) : null;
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
        ParticleEffect effect = this.resolveParticle(type, args);

        if (effect != null)
        {
            this.spawnParticleEffect(null, effect, longDistance, x, y, z, n, dx, dy, dz, speed);
        }
    }

    @Override
    public void spawnParticles(IScriptPlayer entity, ParticleType type, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed, int... args)
    {
        ParticleEffect effect = this.resolveParticle(type, args);

        if (entity != null && effect != null)
        {
            this.spawnParticleEffect(entity.getMinecraftPlayer(), effect, longDistance, x, y, z, n, dx, dy, dz, speed);
        }
    }

    @Override
    public void spawnParticles(ParticleEffect effect, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        this.spawnParticleEffect(null, effect, longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnParticles(IScriptPlayer player, ParticleEffect effect, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        if (player != null)
        {
            this.spawnParticleEffect(player.getMinecraftPlayer(), effect, longDistance, x, y, z, n, dx, dy, dz, speed);
        }
    }

    @Override
    public void spawnDustParticles(int red, int green, int blue, float scale, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        this.spawnDustParticles(null, red, green, blue, scale, longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnDustParticles(IScriptPlayer player, int red, int green, int blue, float scale, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        Vector3f color = new Vector3f(clampColor(red) / 255F, clampColor(green) / 255F, clampColor(blue) / 255F);

        this.spawnParticleEffect(player == null ? null : player.getMinecraftPlayer(), new DustParticleEffect(color, Math.max(0.01F, scale)), longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnBlockParticles(IScriptBlockState state, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        this.spawnBlockParticles(null, state, longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnBlockParticles(IScriptPlayer player, IScriptBlockState state, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        if (state == null || state.getMinecraftBlockState() == null)
        {
            return;
        }

        this.spawnParticleEffect(player == null ? null : player.getMinecraftPlayer(), new BlockStateParticleEffect(ParticleTypes.BLOCK, state.getMinecraftBlockState()), longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnItemParticles(IScriptItemStack stack, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        this.spawnItemParticles(null, stack, longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    @Override
    public void spawnItemParticles(IScriptPlayer player, IScriptItemStack stack, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        if (stack == null || stack.getMinecraftItemStack() == null || stack.isEmpty())
        {
            return;
        }

        this.spawnParticleEffect(player == null ? null : player.getMinecraftPlayer(), new ItemStackParticleEffect(ParticleTypes.ITEM, stack.getMinecraftItemStack().copy()), longDistance, x, y, z, n, dx, dy, dz, speed);
    }

    private static int clampColor(int value)
    {
        return Math.max(0, Math.min(255, value));
    }

    private ParticleEffect resolveParticle(ParticleType<?> type, int... args)
    {
        if (type == null)
        {
            return null;
        }

        if (type instanceof ParticleEffect effect)
        {
            return effect;
        }

        if (ParticleTypes.DUST.equals(type))
        {
            int r = 255;
            int g = 255;
            int b = 255;
            float scale = 1F;

            if (args != null && args.length > 0)
            {
                if (args.length == 1 || args.length == 2)
                {
                    int rgb = args[0];

                    r = (rgb >> 16) & 0xFF;
                    g = (rgb >> 8) & 0xFF;
                    b = rgb & 0xFF;

                    if (args.length == 2)
                    {
                        scale = args[1];
                    }
                }
                else
                {
                    r = args[0];
                    g = args[1];
                    b = args[2];

                    if (args.length > 3)
                    {
                        scale = args[3];
                    }
                }
            }

            return new DustParticleEffect(new Vector3f(clampColor(r) / 255F, clampColor(g) / 255F, clampColor(b) / 255F), Math.max(0.01F, scale));
        }

        if (ParticleTypes.BLOCK.equals(type) || ParticleTypes.FALLING_DUST.equals(type) || ParticleTypes.BLOCK_MARKER.equals(type))
        {
            Block block = args != null && args.length > 0 ? Registries.BLOCK.get(args[0]) : Blocks.STONE;

            if (block == null)
            {
                block = Blocks.STONE;
            }

            BlockState state = block.getDefaultState();

            if (ParticleTypes.BLOCK.equals(type))
            {
                return new BlockStateParticleEffect(ParticleTypes.BLOCK, state);
            }

            if (ParticleTypes.FALLING_DUST.equals(type))
            {
                return new BlockStateParticleEffect(ParticleTypes.FALLING_DUST, state);
            }

            return new BlockStateParticleEffect(ParticleTypes.BLOCK_MARKER, state);
        }

        if (ParticleTypes.ITEM.equals(type))
        {
            Item item = args != null && args.length > 0 ? Registries.ITEM.get(args[0]) : Items.STONE;

            if (item == null || item == Items.AIR)
            {
                item = Items.STONE;
            }

            return new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(item));
        }

        return null;
    }

    private void spawnParticleEffect(ServerPlayerEntity target, ParticleEffect effect, boolean longDistance, double x, double y, double z, int n, double dx, double dy, double dz, double speed)
    {
        if (effect == null || !(this.world instanceof ServerWorld serverWorld))
        {
            return;
        }

        if (target != null)
        {
            serverWorld.spawnParticles(target, effect, longDistance, x, y, z, n, dx, dy, dz, speed);
        }
        else if (longDistance)
        {
            for (ServerPlayerEntity player : this.getPlayersInWorld())
            {
                serverWorld.spawnParticles(player, effect, true, x, y, z, n, dx, dy, dz, speed);
            }
        }
        else
        {
            serverWorld.spawnParticles(effect, x, y, z, n, dx, dy, dz, speed);
        }
    }

    private List<ServerPlayerEntity> getPlayersInWorld()
    {
        List<ServerPlayerEntity> players = new ArrayList<ServerPlayerEntity>();

        for (ServerPlayerEntity player : this.world.getServer().getPlayerManager().getPlayerList())
        {
            if (player.getWorld() == this.world)
            {
                players.add(player);
            }
        }

        return players;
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
        return this.spawnNpcAt(id, state, x, y, z, false, 0, 0, 0);
    }

    @Override
    public IScriptNpc spawnNpc(String id, String state, double x, double y, double z, float yaw, float pitch, float headYaw)
    {
        return this.spawnNpcAt(id, state, x, y, z, true, yaw, pitch, headYaw);
    }

    private IScriptNpc spawnNpcAt(String id, String state, double x, double y, double z, boolean rotation, float yaw, float pitch, float headYaw)
    {
        if (!this.world.isChunkLoaded(BlockPos.ofFloored(x, y, z)))
        {
            return null;
        }

        Npc npc = Mappet.npcs.load(id);

        if (npc == null)
        {
            return null;
        }

        String stateKey = state == null ? "default" : state;
        NpcState npcState = npc.states.get(stateKey);

        if (npcState == null)
        {
            stateKey = "default";
            npcState = npc.states.get(stateKey);
        }

        if (npcState == null)
        {
            return null;
        }

        EntityNpc entity = new EntityNpc(Mappet.npcEntity, this.world);

        if (rotation)
        {
            entity.refreshPositionAndAngles(x, y, z, yaw, pitch);
            entity.setHeadYaw(headYaw);
        }
        else
        {
            entity.setPosition(x, y, z);
        }

        entity.setNpc(npc, npcState);

        entity.getWorld().spawnEntity(entity);
        entity.initialize();

        if (!"default".equals(stateKey))
        {
            entity.setStringInData("StateName", stateKey);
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
        this.playSound(event, "master", x, y, z, volume, pitch);
    }

    @Override
    public void playSound(String event, String category, double x, double y, double z, float volume, float pitch)
    {
        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);

        if (id == null)
        {
            return;
        }

        SoundEvent sound = SoundEvent.of(id);
        SoundCategory soundCategory = this.resolveSoundCategory(category, SoundCategory.MASTER);

        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.playSound(null, x, y, z, RegistryEntry.of(sound), soundCategory, volume, pitch, serverWorld.getRandom().nextLong());
        }
        else
        {
            this.world.playSound(null, x, y, z, sound, soundCategory, volume, pitch);
        }
    }

    @Override
    public void playSound(IScriptEntity source, String event, String category, float volume, float pitch)
    {
        if (source == null || source.getMinecraftEntity() == null)
        {
            return;
        }

        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);

        if (id == null)
        {
            return;
        }

        SoundEvent sound = SoundEvent.of(id);
        SoundCategory soundCategory = this.resolveSoundCategory(category, SoundCategory.MASTER);

        if (this.world instanceof ServerWorld serverWorld)
        {
            serverWorld.playSoundFromEntity(null, source.getMinecraftEntity(), RegistryEntry.of(sound), soundCategory, volume, pitch, serverWorld.getRandom().nextLong());
        }
        else
        {
            this.world.playSoundFromEntity(null, source.getMinecraftEntity(), sound, soundCategory, volume, pitch);
        }
    }

    private SoundCategory resolveSoundCategory(String category, SoundCategory fallback)
    {
        if (category == null || category.isEmpty())
        {
            return fallback;
        }

        try
        {
            return SoundCategory.valueOf(category.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e)
        {
            return fallback;
        }
    }

    private SoundCategory resolveStopSoundCategory(String category)
    {
        if (category == null || category.isEmpty())
        {
            return null;
        }

        try
        {
            return SoundCategory.valueOf(category.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }

    @Override
    public void stopSound(String event, String category)
    {
        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);
        SoundCategory soundCategory = this.resolveStopSoundCategory(category);

        for (ServerPlayerEntity player : this.getPlayersInWorld())
        {
            player.networkHandler.sendPacket(new StopSoundS2CPacket(id, soundCategory));
        }
    }

    @Override
    public void stopSound(IScriptPlayer player, String event, String category)
    {
        if (player == null || player.getMinecraftPlayer() == null)
        {
            return;
        }

        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);
        SoundCategory soundCategory = this.resolveStopSoundCategory(category);

        player.getMinecraftPlayer().networkHandler.sendPacket(new StopSoundS2CPacket(id, soundCategory));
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
    public void explode(IScriptEntity exploder, double x, double y, double z, float power, boolean createFire, String mode)
    {
        World.ExplosionSourceType type;

        if (mode == null)
        {
            type = World.ExplosionSourceType.NONE;
        }
        else
        {
            type = switch (mode.trim().toLowerCase(Locale.ROOT))
            {
                case "none" -> World.ExplosionSourceType.NONE;
                case "tnt" -> World.ExplosionSourceType.TNT;
                case "block" -> World.ExplosionSourceType.BLOCK;
                case "mob" -> World.ExplosionSourceType.MOB;
                default -> throw new IllegalArgumentException("Unknown explosion mode: " + mode);
            };
        }

        this.world.createExplosion(exploder == null ? null : exploder.getMinecraftEntity(), x, y, z, power, createFire, type);
    }

    @Override
    public IScriptRayTrace rayTrace(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return this.rayTrace(x1, y1, z1, x2, y2, z2, true, false);
    }

    @Override
    public IScriptRayTrace rayTraceBlock(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return this.rayTrace(x1, y1, z1, x2, y2, z2, false, false);
    }

    @Override
    public IScriptRayTrace rayTrace(double x1, double y1, double z1, double x2, double y2, double z2, boolean hitEntities, boolean hitFluids)
    {
        return this.performRayTrace(new Vec3d(x1, y1, z1), new Vec3d(x2, y2, z2), hitEntities, hitFluids);
    }

    @Override
    public IScriptRayTrace rayTrace(ScriptVector origin, ScriptVector direction, double maxDistance, boolean hitEntities, boolean hitFluids)
    {
        if (origin == null || direction == null)
        {
            return new ScriptRayTrace(BlockHitResult.createMissed(Vec3d.ZERO, Direction.NORTH, BlockPos.ORIGIN), this.world, Vec3d.ZERO);
        }

        Vec3d start = new Vec3d(origin.x, origin.y, origin.z);
        Vec3d dir = new Vec3d(direction.x, direction.y, direction.z);
        double length = dir.length();

        if (length == 0)
        {
            return new ScriptRayTrace(BlockHitResult.createMissed(start, Direction.NORTH, BlockPos.ofFloored(start)), this.world, start);
        }

        Vec3d end = start.add(dir.multiply(Math.max(0, maxDistance) / length));

        return this.performRayTrace(start, end, hitEntities, hitFluids);
    }

    private IScriptRayTrace performRayTrace(Vec3d start, Vec3d end, boolean hitEntities, boolean hitFluids)
    {
        return this.performRayTrace(start, end, hitEntities, hitFluids, Entity::canHit);
    }

    public IScriptRayTrace rayTrace(ScriptVector origin, ScriptVector direction, double maxDistance,
        boolean hitEntities, boolean hitFluids, java.util.function.Predicate<Entity> entityFilter)
    {
        if (origin == null || direction == null)
        {
            return new ScriptRayTrace(BlockHitResult.createMissed(Vec3d.ZERO, Direction.NORTH, BlockPos.ORIGIN), this.world, Vec3d.ZERO);
        }

        Vec3d start = new Vec3d(origin.x, origin.y, origin.z);
        Vec3d dir = new Vec3d(direction.x, direction.y, direction.z);
        double length = dir.length();

        if (length <= 1.0E-7D || maxDistance <= 0)
        {
            return new ScriptRayTrace(BlockHitResult.createMissed(start, Direction.NORTH, BlockPos.ofFloored(start)), this.world, start);
        }

        Vec3d end = start.add(dir.multiply(Math.max(0, maxDistance) / length));

        return this.performRayTrace(start, end, hitEntities, hitFluids, entityFilter == null ? Entity::canHit : entityFilter);
    }

    private IScriptRayTrace performRayTrace(Vec3d start, Vec3d end, boolean hitEntities, boolean hitFluids, java.util.function.Predicate<Entity> entityFilter)
    {
        RaycastContext.FluidHandling fluidHandling = hitFluids ? RaycastContext.FluidHandling.SOURCE_ONLY : RaycastContext.FluidHandling.NONE;
        HitResult blockResult = this.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE, fluidHandling, null));
        HitResult result = blockResult;

        if (hitEntities)
        {
            double closest = blockResult.getType() == HitResult.Type.MISS ? start.squaredDistanceTo(end) : start.squaredDistanceTo(blockResult.getPos());
            Entity target = null;
            Vec3d hitPoint = null;

            for (Entity entity : this.world.getOtherEntities(null, new Box(start, end).expand(1D), entityFilter))
            {
                Optional<Vec3d> point = entity.getBoundingBox().expand(entity.getTargetingMargin()).raycast(start, end);

                if (point.isPresent())
                {
                    double distance = start.squaredDistanceTo(point.get());

                    if (distance < closest)
                    {
                        closest = distance;
                        target = entity;
                        hitPoint = point.get();
                    }
                }
            }

            if (target != null)
            {
                result = new EntityHitResult(target, hitPoint);
            }
        }

        return new ScriptRayTrace(result, this.world, start);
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
    public int fill(IScriptBlockState state, int x1, int y1, int z1, int x2, int y2, int z2)
    {
        return this.fill(state, x1, y1, z1, x2, y2, z2, true);
    }

    @Override
    public int fill(IScriptBlockState state, int x1, int y1, int z1, int x2, int y2, int z2, boolean notifyNeighbors)
    {
        if (state == null)
        {
            return 0;
        }

        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);
        long volume = (long) (xMax - xMin + 1) * (long) (yMax - yMin + 1) * (long) (zMax - zMin + 1);

        if (volume <= 0 || volume > MAX_BLOCK_VOLUME)
        {
            return 0;
        }

        int flags = notifyNeighbors ? 3 : 2;
        int count = 0;

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    if (this.setBlock(state, x, y, z, flags))
                    {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    @Override
    public int fill(IScriptBlockState state, ScriptVector pos1, ScriptVector pos2)
    {
        if (pos1 == null || pos2 == null)
        {
            return 0;
        }

        return this.fill(state,
            (int) Math.floor(pos1.x), (int) Math.floor(pos1.y), (int) Math.floor(pos1.z),
            (int) Math.floor(pos2.x), (int) Math.floor(pos2.y), (int) Math.floor(pos2.z));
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
    public boolean setBlockEntity(int x, int y, int z, IScriptBlockState blockState, INBTCompound tileData)
    {
        if (blockState == null || !this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return false;
        }

        this.world.setBlockState(this.pos, blockState.getMinecraftBlockState(), 3);

        if (tileData == null)
        {
            return true;
        }

        IScriptTileEntity tile = getBlockEntity(x, y, z);

        if (tile == null)
        {
            return false;
        }

        NbtCompound copy = tileData.getNbtCompound().copy();

        copy.putInt("x", x);
        copy.putInt("y", y);
        copy.putInt("z", z);
        tile.setData(new ScriptNBTCompound(copy));

        return true;
    }

    @Override
    public int fillTileEntities(int x1, int y1, int z1, int x2, int y2, int z2, IScriptBlockState blockState, INBTCompound tileData)
    {
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);
        long volume = (long) (xMax - xMin + 1) * (long) (yMax - yMin + 1) * (long) (zMax - zMin + 1);

        if (volume <= 0 || volume > MAX_BLOCK_VOLUME)
        {
            return 0;
        }

        int count = 0;

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    if (this.setBlockEntity(x, y, z, blockState, tileData))
                    {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    @Override
    public boolean clone(int x, int y, int z, int xNew, int yNew, int zNew)
    {
        if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
        {
            return false;
        }

        BlockState state = this.world.getBlockState(this.pos);
        BlockEntity sourceTile = this.world.getBlockEntity(this.pos);
        NbtCompound tile = sourceTile == null ? null : sourceTile.createNbtWithId();

        if (!this.world.isChunkLoaded(this.pos.set(xNew, yNew, zNew)))
        {
            return false;
        }

        boolean same = x == xNew && y == yNew && z == zNew;

        if (!same)
        {
            this.world.setBlockState(this.pos, state, 3);
        }

        if (tile != null)
        {
            BlockEntity target = this.world.getBlockEntity(this.pos);

            if (target != null)
            {
                tile.putInt("x", xNew);
                tile.putInt("y", yNew);
                tile.putInt("z", zNew);
                target.readNbt(tile);
                target.markDirty();
            }
        }

        return true;
    }

    @Override
    public int clone(int x1, int y1, int z1, int x2, int y2, int z2, int xNew, int yNew, int zNew)
    {
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int yMin = Math.min(y1, y2);
        int yMax = Math.max(y1, y2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);
        long volume = (long) (xMax - xMin + 1) * (long) (yMax - yMin + 1) * (long) (zMax - zMin + 1);

        if (volume <= 0 || volume > MAX_BLOCK_VOLUME)
        {
            return 0;
        }

        int xCentre = (xMin + xMax) / 2;
        int yCentre = (yMin + yMax) / 2;
        int zCentre = (zMin + zMax) / 2;
        List<CloneEntry> snapshot = new ArrayList<CloneEntry>();

        for (int x = xMin; x <= xMax; x++)
        {
            for (int y = yMin; y <= yMax; y++)
            {
                for (int z = zMin; z <= zMax; z++)
                {
                    if (!this.world.isChunkLoaded(this.pos.set(x, y, z)))
                    {
                        continue;
                    }

                    BlockState state = this.world.getBlockState(this.pos);
                    BlockEntity tileEntity = this.world.getBlockEntity(this.pos);
                    NbtCompound tile = tileEntity == null ? null : tileEntity.createNbtWithId();

                    snapshot.add(new CloneEntry(x, y, z, state, tile));
                }
            }
        }

        int count = 0;

        for (CloneEntry entry : snapshot)
        {
            int tx = xNew + entry.x - xCentre;
            int ty = yNew + entry.y - yCentre;
            int tz = zNew + entry.z - zCentre;

            if (!this.world.isChunkLoaded(this.pos.set(tx, ty, tz)))
            {
                continue;
            }

            if (this.world.setBlockState(this.pos, entry.state, 3))
            {
                count++;
            }

            if (entry.tile != null)
            {
                BlockEntity target = this.world.getBlockEntity(this.pos);

                if (target != null)
                {
                    NbtCompound copy = entry.tile.copy();

                    copy.putInt("x", tx);
                    copy.putInt("y", ty);
                    copy.putInt("z", tz);
                    target.readNbt(copy);
                    target.markDirty();
                }
            }
        }

        return count;
    }

    private record CloneEntry(int x, int y, int z, BlockState state, NbtCompound tile) {}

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

    @Override
    public int executeCommand(String command)
    {
        if (command == null || this.world.getServer() == null)
        {
            return 0;
        }

        ServerCommandSource source = this.world.getServer().getCommandSource();

        if (this.world instanceof ServerWorld serverWorld)
        {
            BlockPos spawn = serverWorld.getSpawnPos();

            source = source.withWorld(serverWorld).withPosition(new Vec3d(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5));
        }

        return this.world.getServer().getCommandManager().executeWithPrefix(source, stripSlash(command));
    }

    @Override
    public int executeCommand(double x, double y, double z, String command)
    {
        if (command == null || this.world.getServer() == null)
        {
            return 0;
        }

        ServerCommandSource source = this.world.getServer().getCommandSource();

        if (this.world instanceof ServerWorld serverWorld)
        {
            source = source.withWorld(serverWorld).withPosition(new Vec3d(x, y, z));
        }

        return this.world.getServer().getCommandManager().executeWithPrefix(source, stripSlash(command));
    }

    private static String stripSlash(String command)
    {
        return command.startsWith("/") ? command.substring(1) : command;
    }

    @Override
    public List<IScriptEntity> getEntities(String targetSelector)
    {
        if (!(this.world instanceof ServerWorld serverWorld) || this.world.getServer() == null)
        {
            return new ArrayList<IScriptEntity>();
        }

        BlockPos spawn = serverWorld.getSpawnPos();
        ServerCommandSource source = this.world.getServer().getCommandSource()
            .withWorld(serverWorld)
            .withPosition(new Vec3d(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5));

        return this.queryEntities(targetSelector, source);
    }

    @Override
    public List<IScriptEntity> getEntities(String targetSelector, double x, double y, double z)
    {
        if (!(this.world instanceof ServerWorld serverWorld) || this.world.getServer() == null)
        {
            return new ArrayList<IScriptEntity>();
        }

        ServerCommandSource source = this.world.getServer().getCommandSource()
            .withWorld(serverWorld)
            .withPosition(new Vec3d(x, y, z));

        return this.queryEntities(targetSelector, source);
    }

    private List<IScriptEntity> queryEntities(String targetSelector, ServerCommandSource source)
    {
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        if (targetSelector == null)
        {
            return entities;
        }

        try
        {
            EntitySelector selector = new EntitySelectorReader(new StringReader(targetSelector), true).read();

            for (Entity entity : selector.getEntities(source))
            {
                entities.add(ScriptEntity.create(entity));
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to parse entity selector '{}': {}", targetSelector, e.getMessage());
        }

        return entities;
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks)
    {
        this.scheduleScript(script, function, delayTicks, new Object[0]);
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks, Object... args)
    {
        if (CommonProxy.eventHandler != null)
        {
            CommonProxy.eventHandler.addExecutable(new ScheduledScriptFork(new DataContext(this.world), script, function, delayTicks, args));
        }
    }

    @Override
    public IScriptScoreboard getScoreboard()
    {
        return this.world.getServer() == null ? null : new ScriptScoreboard(this.world.getServer());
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
