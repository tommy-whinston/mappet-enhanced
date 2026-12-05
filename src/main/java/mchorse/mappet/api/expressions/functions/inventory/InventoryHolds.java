package mchorse.mappet.api.expressions.functions.inventory;

import mchorse.mclib.math.IValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EquipmentSlot;

public class InventoryHolds extends InventoryFunction
{
    public InventoryHolds(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    protected boolean isTrue(String id, PlayerEntity player)
    {
        return InventoryHas.compareItemById(id, player.getEquippedStack(EquipmentSlot.MAINHAND)) || InventoryHas.compareItemById(id, player.getEquippedStack(EquipmentSlot.OFFHAND));
    }
}