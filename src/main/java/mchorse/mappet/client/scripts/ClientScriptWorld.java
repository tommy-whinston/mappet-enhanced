package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptBlockState;
import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.client.user.IScriptTileEntity;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientScriptWorld implements IScriptWorld
{
    private final ClientWorld world;

    public ClientScriptWorld(ClientWorld world)
    {
        this.world = world;
    }

    @Override
    public World getMinecraftWorld()
    {
        return this.world;
    }

    @Override
    public int getDimensionId()
    {
        if (this.world.getRegistryKey() == World.NETHER)
        {
            return -1;
        }

        if (this.world.getRegistryKey() == World.END)
        {
            return 1;
        }

        return 0;
    }

    @Override
    public long getTime()
    {
        return this.world.getTimeOfDay();
    }

    @Override
    public boolean isRaining()
    {
        return this.world.isRaining();
    }

    @Override
    public IScriptBlockState getBlock(int x, int y, int z)
    {
        return new ClientScriptBlockState(this.world.getBlockState(new BlockPos(x, y, z)));
    }

    @Override
    public IScriptBlockState getBlock(ScriptVector pos)
    {
        return this.getBlock((int) pos.x, (int) pos.y, (int) pos.z);
    }

    @Override
    public void setBlock(IScriptBlockState state, int x, int y, int z)
    {
        if (state != null)
        {
            this.world.setBlockState(new BlockPos(x, y, z), state.getMinecraftBlockState(), net.minecraft.block.Block.NOTIFY_ALL);
        }
    }

    @Override
    public void setBlock(String blockId, int x, int y, int z)
    {
        IScriptBlockState state = this.createBlockState(blockId);

        if (state != null)
        {
            this.setBlock(state, x, y, z);
        }
    }

    @Override
    public void removeBlock(int x, int y, int z)
    {
        this.world.removeBlock(new BlockPos(x, y, z), false);
    }

    @Override
    public IScriptBlockState createBlockState(String blockId)
    {
        return ClientScriptBlockState.parse(blockId);
    }

    @Override
    public IScriptBlockState createBlockState(String blockId, int meta)
    {
        if (blockId == null || blockId.isEmpty())
        {
            return null;
        }

        net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(blockId);

        if (id == null)
        {
            return null;
        }

        net.minecraft.block.Block block = net.minecraft.registry.Registries.BLOCK.get(id);

        if (block == null)
        {
            return null;
        }

        java.util.List<net.minecraft.block.BlockState> states = block.getStateManager().getStates();
        net.minecraft.block.BlockState state = meta >= 0 && meta < states.size() ? states.get(meta) : block.getDefaultState();

        return new ClientScriptBlockState(state);
    }

    @Override
    public boolean hasBlockEntity(int x, int y, int z)
    {
        return this.world.getBlockEntity(new BlockPos(x, y, z)) != null;
    }

    @Override
    public IScriptTileEntity getBlockEntity(int x, int y, int z)
    {
        net.minecraft.block.entity.BlockEntity entity = this.world.getBlockEntity(new BlockPos(x, y, z));

        return entity == null ? null : new ClientScriptTileEntity(entity);
    }

    @Override
    public String getBiome(int x, int y, int z)
    {
        return this.world.getBiome(new BlockPos(x, y, z)).getKey()
                .map(key -> key.getValue().toString())
                .orElse("");
    }

    @Override
    public int getLight(int x, int y, int z)
    {
        return this.world.getLightLevel(new BlockPos(x, y, z));
    }

    @Override
    public String getDimensionKey()
    {
        return this.world.getRegistryKey().getValue().toString();
    }

    @Override
    public boolean isAir(int x, int y, int z)
    {
        return this.world.getBlockState(new BlockPos(x, y, z)).isAir();
    }

    @Override
    public int getBlockLight(int x, int y, int z)
    {
        return this.world.getLightLevel(net.minecraft.world.LightType.BLOCK, new BlockPos(x, y, z));
    }

    @Override
    public int getSkyLight(int x, int y, int z)
    {
        return this.world.getLightLevel(net.minecraft.world.LightType.SKY, new BlockPos(x, y, z));
    }

    @Override
    public IScriptEntity getEntity(String uuid)
    {
        if (uuid == null || uuid.isEmpty())
        {
            return null;
        }

        try
        {
            UUID id = UUID.fromString(uuid);

            for (Entity entity : this.world.getEntities())
            {
                if (entity.getUuid().equals(id))
                {
                    return new ClientScriptEntity(entity);
                }
            }
        }
        catch (Exception e)
        {}

        return null;
    }

    @Override
    public IScriptEntity getEntityById(int id)
    {
        Entity entity = this.world.getEntityById(id);

        return entity == null ? null : new ClientScriptEntity(entity);
    }

    @Override
    public List<IScriptEntity> getEntities()
    {
        List<IScriptEntity> entities = new ArrayList<>();

        for (Entity entity : this.world.getEntities())
        {
            entities.add(new ClientScriptEntity(entity));
        }

        return entities;
    }

    @Override
    public List<IScriptEntity> getPlayers()
    {
        List<IScriptEntity> players = new ArrayList<>();

        for (Entity entity : this.world.getEntities())
        {
            if (entity instanceof net.minecraft.client.network.ClientPlayerEntity player)
            {
                players.add(new ClientScriptPlayer(player));
            }
            else if (entity instanceof PlayerEntity)
            {
                players.add(new ClientScriptEntity(entity));
            }
        }

        return players;
    }

    @Override
    public List<IScriptEntity> getEntitiesInRadius(double x, double y, double z, double radius)
    {
        List<IScriptEntity> entities = new ArrayList<>();
        double radiusSquared = radius * radius;

        for (Entity entity : this.world.getEntities())
        {
            if (entity.getPos().squaredDistanceTo(x, y, z) <= radiusSquared)
            {
                entities.add(new ClientScriptEntity(entity));
            }
        }

        return entities;
    }

    /* Client-side particles */

    @SuppressWarnings("unchecked")
    private static ParticleEffect resolveParticle(String particleId)
    {
        if (particleId == null || particleId.isEmpty())
        {
            return null;
        }

        Identifier id = Identifier.tryParse(particleId);

        if (id == null)
        {
            return null;
        }

        ParticleType<?> type = Registries.PARTICLE_TYPE.get(id);

        if (type instanceof DefaultParticleType def)
        {
            return def;
        }

        if (type == ParticleTypes.DUST)
        {
            return new DustParticleEffect(new Vector3f(1f, 1f, 1f), 1f);
        }

        if (type == ParticleTypes.BLOCK || type == ParticleTypes.BLOCK_MARKER || type == ParticleTypes.FALLING_DUST)
        {
            return new BlockStateParticleEffect((ParticleType<BlockStateParticleEffect>) type, Blocks.STONE.getDefaultState());
        }

        if (type == ParticleTypes.ITEM)
        {
            return new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Blocks.STONE));
        }

        return null;
    }

    private void spawnEffect(ParticleEffect effect, int count, double x, double y, double z, double dx, double dy, double dz, double speed)
    {
        int amount = Math.max(1, count);

        for (int i = 0; i < amount; i++)
        {
            double px = x + (Math.random() * 2.0 - 1.0) * dx;
            double py = y + (Math.random() * 2.0 - 1.0) * dy;
            double pz = z + (Math.random() * 2.0 - 1.0) * dz;
            double vx = (Math.random() - 0.5) * speed;
            double vy = (Math.random() - 0.5) * speed;
            double vz = (Math.random() - 0.5) * speed;

            this.world.addParticle(effect, px, py, pz, vx, vy, vz);
        }
    }

    @Override
    public void spawnParticle(String particleId, double x, double y, double z, double velocityX, double velocityY, double velocityZ)
    {
        ParticleEffect effect = resolveParticle(particleId);

        if (effect != null)
        {
            this.world.addParticle(effect, x, y, z, velocityX, velocityY, velocityZ);
        }
    }

    @Override
    public void spawnParticles(String particleId, int count, double x, double y, double z, double dx, double dy, double dz, double speed)
    {
        ParticleEffect effect = resolveParticle(particleId);

        if (effect != null)
        {
            this.spawnEffect(effect, count, x, y, z, dx, dy, dz, speed);
        }
    }

    @Override
    public void spawnBlockParticles(IScriptBlockState state, int count, double x, double y, double z, double dx, double dy, double dz, double speed)
    {
        if (state == null)
        {
            return;
        }

        this.spawnEffect(new BlockStateParticleEffect(ParticleTypes.BLOCK, state.getMinecraftBlockState()),
            count, x, y, z, dx, dy, dz, speed);
    }

    @Override
    public void spawnItemParticles(IScriptItemStack stack, int count, double x, double y, double z, double dx, double dy, double dz, double speed)
    {
        if (stack == null || stack.isEmpty())
        {
            return;
        }

        this.spawnEffect(new ItemStackParticleEffect(ParticleTypes.ITEM, stack.getMinecraftItemStack()),
            count, x, y, z, dx, dy, dz, speed);
    }

    @Override
    public void spawnDustParticles(int color, float size, int count, double x, double y, double z, double dx, double dy, double dz, double speed)
    {
        float r = ((color >> 16) & 0xff) / 255f;
        float g = ((color >> 8) & 0xff) / 255f;
        float b = (color & 0xff) / 255f;

        this.spawnEffect(new DustParticleEffect(new Vector3f(r, g, b), Math.max(0.01f, size)),
            count, x, y, z, dx, dy, dz, speed);
    }
}

