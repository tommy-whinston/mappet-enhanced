package mchorse.mappet.api.data;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.DefaultedList;
import mchorse.mappet.compat.Constants;

public class Data extends AbstractData
{
    public States global = new States();
    public States player = new States();
    public DefaultedList<ItemStack> inventory = DefaultedList.of();

    public void save(PlayerEntity player)
    {
        ICharacter character = Character.get(player);

        if (character != null)
        {
            this.global.copy(Mappet.states);
            this.player.copy(character.getStates());

            for (int i = 0, c = player.getInventory().size(); i < c; i++)
            {
                this.inventory.add(player.getInventory().getStack(i).copy());
            }
        }
    }

    public void apply(PlayerEntity player, boolean global)
    {
        ICharacter character = Character.get(player);

        if (character != null)
        {
            if (global)
            {
                Mappet.states.copy(this.global);
            }

            character.getStates().copy(this.player);

            player.getInventory().clear();

            for (int i = 0, c = Math.min(this.inventory.size(), player.getInventory().size()); i < c; i++)
            {
                player.getInventory().setStack(i, this.inventory.get(i).copy());
            }
        }
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.put("Global", this.global.serializeNBT());
        tag.put("Player", this.player.serializeNBT());

        NbtList inventory = new NbtList();

        for (ItemStack stack : this.inventory)
        {
            inventory.add(mchorse.mappet.compat.NbtCompat.write(stack));
        }

        tag.put("Inventory", inventory);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Global"))
        {
            this.global.deserializeNBT(tag.getCompound("Global"));
        }

        if (tag.contains("Player"))
        {
            this.player.deserializeNBT(tag.getCompound("Player"));
        }

        NbtList inventory = tag.getList("Inventory", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < inventory.size(); i++)
        {
            this.inventory.add(ItemStack.fromNbt(inventory.getCompound(i)));
        }
    }
}