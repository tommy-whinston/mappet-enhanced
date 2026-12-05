package mchorse.mappet.api.scripts.code.entities;

import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.entities.IScriptEntityItem;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.compat.EntityData;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class ScriptEntityItem extends ScriptEntity<ItemEntity> implements IScriptEntityItem
{
    public ScriptEntityItem(ItemEntity entity) { super(entity); }
    @Override public int getAge() { return this.entity.age; }
    @Override public void setAge(int age) { this.entity.age = age; }

    @Override
    public int getPickupDelay()
    {
        NbtCompound tag = new NbtCompound();
        this.entity.writeNbt(tag);
        return tag.getShort("PickupDelay");
    }

    @Override public void setPickupDelay(int delay) { this.entity.setPickupDelay(delay); }
    @Override public int getLifespan() { return EntityData.get(this.entity).contains("Lifespan") ? EntityData.get(this.entity).getInt("Lifespan") : 6000; }
    @Override public void setLifespan(int lifespan) { EntityData.get(this.entity).putInt("Lifespan", lifespan); }
    @Override
    public String getOwner()
    {
        net.minecraft.entity.Entity owner = this.entity.getOwner();

        return owner == null ? EntityData.get(this.entity).getString("OwnerName") : owner.getName().getString();
    }

    @Override
    public void setOwner(String owner)
    {
        String name = owner == null ? "" : owner;
        EntityData.get(this.entity).putString("OwnerName", name);

        if (name.isEmpty())
        {
            this.entity.setOwner(null);
        }
        else if (this.entity.getServer() != null)
        {
            this.entity.getServer().getUserCache().findByName(name)
                .ifPresent(profile -> this.entity.setOwner(profile.getId()));
        }
    }
    @Override public String getThrower() { return EntityData.get(this.entity).getString("ThrowerName"); }
    @Override
    public void setThrower(String thrower)
    {
        String name = thrower == null ? "" : thrower;
        EntityData.get(this.entity).putString("ThrowerName", name);

        if (name.isEmpty())
        {
            this.entity.setThrower(null);
        }
        else if (this.entity.getServer() != null)
        {
            this.entity.getServer().getUserCache().findByName(name)
                .ifPresent(profile -> this.entity.setThrower(profile.getId()));
        }
    }
    @Override public IScriptItemStack getItem() { return ScriptItemStack.create(this.entity.getStack()); }
    @Override public void setItem(IScriptItemStack stack) { this.entity.setStack(stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack()); }
    @Override public void setInfinitePickupDelay() { this.entity.setPickupDelayInfinite(); }
    @Override public void setDefaultPickupDelay() { this.entity.setToDefaultPickupDelay(); }
    @Override public void setNoDespawn() { this.entity.setNeverDespawn(); }
    @Override public boolean canPickup() { return !this.entity.cannotPickup(); }
}
