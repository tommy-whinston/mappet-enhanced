package mchorse.mappet.entities.utils;

import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.Mappet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import java.util.UUID;

public class DiedNpcHolder
{
    public NbtCompound nbt;
    public long respawnTime;
    public String uuid;
    public int worldID;
    public double posX;
    public double posY;
    public double posZ;

    public DiedNpcHolder(EntityNpc npc, long respawnTime, double posX, double posY, double posZ)
    {
        this.nbt = npc.writeNbt(new NbtCompound());
        this.uuid = npc.getUuid().toString();
        this.respawnTime = respawnTime;
        this.worldID = npc.getWorld().getRegistryKey() == World.NETHER ? -1 : npc.getWorld().getRegistryKey() == World.END ? 1 : 0;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public DiedNpcHolder(NbtCompound nbt, String uuid, long respawnTime, int worldID, double posX, double posY, double posZ)
    {
        this.nbt = nbt;
        this.uuid = uuid;
        this.respawnTime = respawnTime;
        this.worldID = worldID;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public void spawn(World world)
    {
        EntityNpc npc = new EntityNpc(Mappet.npcEntity, world);

        npc.readNbt(this.nbt);
        npc.setPosition(this.posX, this.posY, this.posZ);
        npc.setHealth(npc.getMaxHealth());

        if (npc.getState().respawnSaveUUID.get())
        {
            npc.setUuid(UUID.fromString(this.uuid));
        }

        world.spawnEntity(npc);
        npc.getState().triggerRespawn.trigger(npc);
    }
}
