package mchorse.mappet.compat;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;

public final class EntityData
{
    private EntityData() {}
    public static NbtCompound get(Entity entity) { return ((EntityDataHolder) entity).mappet$getPersistentData(); }
}
