package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EnumUtils;
import mchorse.mappet.utils.InventoryUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ItemConditionBlock extends TargetConditionBlock
{
    public ItemStack stack = ItemStack.EMPTY;
    public ItemCheck check = ItemCheck.HELD;

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        if (this.target.mode != TargetMode.GLOBAL)
        {
            PlayerEntity player = this.target.getPlayer(context);

            if (player != null)
            {
                if (this.check == ItemCheck.HELD)
                {
                    ItemStack main = player.getEquippedStack(EquipmentSlot.MAINHAND);
                    ItemStack off = player.getEquippedStack(EquipmentSlot.OFFHAND);

                    boolean a = InventoryUtils.areStacksSimilar(main, this.stack);
                    boolean b = InventoryUtils.areStacksSimilar(off, this.stack);

                    return a || b;
                }
                else if (this.check == ItemCheck.EQUIPMENT)
                {
                    return InventoryUtils.countItems(player.getInventory().armor, this.stack, true) >= this.stack.getCount();
                }

                return InventoryUtils.countItems(player.getInventory().main, this.stack, true) >= this.stack.getCount();
            }
        }

        return false;
    }

    @Override
    protected TargetMode getDefaultTarget()
    {
        return TargetMode.SUBJECT;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        String name = this.stack.getName().getString();

        if (this.check == ItemCheck.HELD)
        {
            return I18n.translate("mappet.gui.conditions.item.holds", name);
        }
        else if (this.check == ItemCheck.EQUIPMENT)
        {
            return I18n.translate("mappet.gui.conditions.item.equipment", name);
        }

        return I18n.translate("mappet.gui.conditions.item.inventory", name + " x" + this.stack.getCount());
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.put("Stack", mchorse.mappet.compat.NbtCompat.write(this.stack));
        tag.putInt("Check", this.check.ordinal());
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.stack = ItemStack.fromNbt(tag.getCompound("Stack"));
        this.check = EnumUtils.getValue(tag.getInt("Check"), ItemCheck.values(), ItemCheck.HELD);
    }

    public static enum ItemCheck
    {
        HELD, EQUIPMENT, INVENTORY
    }
}
