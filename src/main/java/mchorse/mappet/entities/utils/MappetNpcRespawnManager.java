package mchorse.mappet.entities.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.entities.EntityNpc;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class MappetNpcRespawnManager extends PersistentState
{
    public static final String DATA_NAME = Mappet.MOD_ID + "_RespawnData";
    public final List<DiedNpcHolder> diedNpcHolders = new ArrayList<>();
    private World world;

    public MappetNpcRespawnManager() {}

    public void onTick()
    {
        List<DiedNpcHolder> ready = new ArrayList<>();

        for (DiedNpcHolder holder : this.diedNpcHolders)
        {
            BlockPos pos = BlockPos.ofFloored(holder.posX, holder.posY, holder.posZ);

            if (holder.respawnTime <= this.world.getTime() && this.world.isChunkLoaded(pos))
            {
                holder.spawn(this.world);
                ready.add(holder);
            }
        }

        if (!ready.isEmpty())
        {
            this.diedNpcHolders.removeAll(ready);
            this.markDirty();
        }
    }

    public void addDiedNpc(EntityNpc npc)
    {
        long time = npc.getWorld().getTime() + npc.getState().respawnDelay.get();
        double x = npc.getState().respawnOnCoordinates.get() ? npc.getState().respawnPosX.get() : npc.getX();
        double y = npc.getState().respawnOnCoordinates.get() ? npc.getState().respawnPosY.get() : npc.getY();
        double z = npc.getState().respawnOnCoordinates.get() ? npc.getState().respawnPosZ.get() : npc.getZ();
        this.diedNpcHolders.add(new DiedNpcHolder(npc, time, x, y, z));
        this.markDirty();
    }

    public static MappetNpcRespawnManager fromNbt(NbtCompound root)
    {
        MappetNpcRespawnManager data = new MappetNpcRespawnManager();
        NbtList list = root.getList("DiedNPCHolders", Constants.NBT.TAG_COMPOUND);

        for (NbtElement element : list)
        {
            NbtCompound tag = (NbtCompound) element;
            data.diedNpcHolders.add(new DiedNpcHolder(tag.getCompound("NBT"), tag.getString("UUID"),
                tag.getLong("RespawnTime"), tag.getInt("WorldID"), tag.getDouble("PosX"),
                tag.getDouble("PosY"), tag.getDouble("PosZ")));
        }

        return data;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound root)
    {
        NbtList list = new NbtList();

        for (DiedNpcHolder holder : this.diedNpcHolders)
        {
            NbtCompound tag = new NbtCompound();
            tag.put("NBT", holder.nbt.copy());
            tag.putString("UUID", holder.uuid);
            tag.putLong("RespawnTime", holder.respawnTime);
            tag.putInt("WorldID", holder.worldID);
            tag.putDouble("PosX", holder.posX);
            tag.putDouble("PosY", holder.posY);
            tag.putDouble("PosZ", holder.posZ);
            list.add(tag);
        }

        root.put("DiedNPCHolders", list);
        return root;
    }

    public static MappetNpcRespawnManager get(World world)
    {
        MappetNpcRespawnManager data = ((ServerWorld) world).getPersistentStateManager()
            .getOrCreate(MappetNpcRespawnManager::fromNbt, MappetNpcRespawnManager::new, DATA_NAME);
        data.world = world;
        return data;
    }
}
