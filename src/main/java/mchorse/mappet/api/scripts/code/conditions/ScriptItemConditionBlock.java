package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.conditions.IScriptItemConditionBlock;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import net.minecraft.item.ItemStack;

public class ScriptItemConditionBlock extends ScriptTargetConditionBlock<ItemConditionBlock> implements IScriptItemConditionBlock
{
    public ScriptItemConditionBlock(ItemConditionBlock block)
    {
        super(block);
    }

    @Override
    public IScriptItemStack getItemStack()
    {
        return ScriptItemStack.create(this.conditionBlock.stack);
    }

    @Override
    public void setItemStack(IScriptItemStack stack)
    {
        this.conditionBlock.stack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack();
    }

    @Override
    public String getCheckType()
    {
        return this.conditionBlock.check.name();
    }

    @Override
    public void setCheckType(String type)
    {
        this.conditionBlock.check = ItemConditionBlock.ItemCheck.valueOf(type.toUpperCase());
    }
}
