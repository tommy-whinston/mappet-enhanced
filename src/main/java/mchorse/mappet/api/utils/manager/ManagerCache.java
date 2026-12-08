package mchorse.mappet.api.utils.manager;

import net.minecraft.nbt.NbtCompound;

public class ManagerCache
{
    public NbtCompound tag;
    public long lastUpdated;
    public long lastChecked;
    public long lastUsed;

    public ManagerCache(NbtCompound tag, long lastUpdated)
    {
        this.tag = tag;
        this.lastUpdated = lastUpdated;
        this.lastChecked = System.currentTimeMillis();
        this.update();
    }

    public void update()
    {
        this.lastUsed = System.currentTimeMillis();
    }
}