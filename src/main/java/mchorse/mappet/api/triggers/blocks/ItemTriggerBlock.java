package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.Target;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EnumUtils;
import mchorse.mappet.utils.InventoryUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Formatting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ItemTriggerBlock extends AbstractTriggerBlock
{
    public Target target = new Target(TargetMode.SUBJECT);
    public ItemStack stack = ItemStack.EMPTY;
    public ItemMode mode = ItemMode.TAKE;
    public boolean ignoreNBT = true;

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        String displayName = this.stack.getName().getString();

        if (this.stack.getCount() > 1)
        {
            displayName += Formatting.GOLD + " (" + Formatting.GRAY + this.stack.getCount() + Formatting.GOLD + ")";
        }


        if (this.mode == ItemMode.GIVE)
        {
            return I18n.translate("mappet.gui.nodes.item.give", displayName);
        }

        if (!this.ignoreNBT)
        {
            displayName += String.valueOf(Formatting.DARK_PURPLE) + Formatting.ITALIC + " (+NBT)";
        }

        return I18n.translate("mappet.gui.nodes.item.take", displayName);
    }

    @Override
    public void trigger(DataContext context)
    {
        PlayerEntity player;

        if (this.stack.isEmpty() || (player = this.target.getPlayer(context)) == null)
        {
            context.cancel();

            return;
        }

        /* Give the item stack to player */
        if (this.mode == ItemMode.GIVE)
        {
            ItemStack copy = this.stack.copy();

            if (!player.getInventory().insertStack(copy) && !copy.isEmpty())
            {
                player.dropItem(copy, false);
            }

            return;
        }

        if (InventoryUtils.countItems(player, this.stack, true, this.ignoreNBT) >= this.stack.getCount())
        {
            NbtCompound nbt = this.ignoreNBT ? null : this.stack.getNbt();
            InventoryUtils.removeItems(player, this.stack, this.stack.getCount(), this.ignoreNBT);
        }
        else
        {
            context.cancel();
        }
    }

    @Override
    public boolean isEmpty()
    {
        return this.stack.isEmpty();
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.put("Target", this.target.serializeNBT());
        tag.put("Stack", mchorse.mappet.compat.NbtCompat.write(this.stack));
        tag.putInt("Mode", this.mode.ordinal());
        tag.putBoolean("IgnoreNBT", this.ignoreNBT);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Target"))
        {
            this.target.deserializeNBT(tag.getCompound("Target"));
        }

        if (tag.contains("Stack"))
        {
            this.stack = ItemStack.fromNbt(tag.getCompound("Stack"));
        }

        if (tag.contains("Mode"))
        {
            this.mode = EnumUtils.getValue(tag.getInt("Mode"), ItemMode.values(), ItemMode.TAKE);
        }

        if (tag.contains("IgnoreNBT"))
        {
            this.ignoreNBT = tag.getBoolean("IgnoreNBT");
        }
    }

    public static enum ItemMode
    {
        TAKE, GIVE
    }
}
