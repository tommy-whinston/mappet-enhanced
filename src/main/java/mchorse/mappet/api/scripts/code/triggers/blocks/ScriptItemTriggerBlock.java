package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.utils.TargetMode;
import net.minecraft.item.ItemStack;

public class ScriptItemTriggerBlock extends ScriptTriggerBlock<ItemTriggerBlock> implements IScriptItemTriggerBlock
{
    public ScriptItemTriggerBlock(ItemTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getTarget()
    {
        return this.triggerBlock.target.mode.name();
    }

    @Override
    public void setTarget(String target)
    {
        this.triggerBlock.target.mode = TargetMode.valueOf(target.toUpperCase());
    }

    @Override
    public String getMode()
    {
        return this.triggerBlock.mode.name();
    }

    @Override
    public void setMode(String mode)
    {
        this.triggerBlock.mode = ItemTriggerBlock.ItemMode.valueOf(mode.toUpperCase());
    }

    @Override
    public IScriptItemStack getItemStack()
    {
        return ScriptItemStack.create(this.triggerBlock.stack);
    }

    @Override
    public void setItemStack(IScriptItemStack stack)
    {
        this.triggerBlock.stack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack();
    }

    @Override
    public boolean isIgnoreNBT()
    {
        return this.triggerBlock.ignoreNBT;
    }

    @Override
    public void setIgnoreNBT(boolean ignore)
    {
        this.triggerBlock.ignoreNBT = ignore;
    }

    @Override
    public String getSelector()
    {
        return this.triggerBlock.target.selector;
    }

    @Override
    public void setSelector(String selector)
    {
        this.triggerBlock.target.selector = selector == null ? "" : selector;
    }
}
