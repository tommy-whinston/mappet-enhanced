package mchorse.mappet.api.expressions.functions.inventory;

import mchorse.mclib.math.IValue;
import net.minecraft.entity.player.PlayerEntity;

public class InventoryArmor extends InventoryFunction
{
    public InventoryArmor(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    protected boolean isTrue(String id, PlayerEntity player)
    {
        return InventoryHas.compareInventory(id, player.getInventory().armor);
    }
}