package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import net.minecraft.item.ItemStack;

public interface IScriptItemConditionBlock extends IScriptTargetConditionBlock
{
    ItemStack getItemStack();

    void setItemStack(ItemStack stack);

    String getCheckType();

    void setCheckType(String type);
}
