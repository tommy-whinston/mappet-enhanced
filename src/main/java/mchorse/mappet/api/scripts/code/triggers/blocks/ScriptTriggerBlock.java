package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

public class ScriptTriggerBlock<T extends AbstractTriggerBlock> implements IScriptTriggerBlock
{
    protected T triggerBlock;

    public ScriptTriggerBlock(T triggerBlock)
    {
        this.triggerBlock = triggerBlock;
    }

    @Override
    public T getTriggerBlock()
    {
        return this.triggerBlock;
    }

    @Override
    public boolean isEmpty()
    {
        return this.triggerBlock.isEmpty();
    }

    @Override
    public int getFrequency()
    {
        return this.triggerBlock.frequency;
    }

    @Override
    public void setFrequency(int frequency)
    {
        this.triggerBlock.frequency = Math.max(1, frequency);
    }

    @Override
    public String getType()
    {
        if (CommonProxy.getTriggerBlocks() == null)
        {
            return "";
        }

        try
        {
            return CommonProxy.getTriggerBlocks().getType(this.triggerBlock);
        }
        catch (Exception e)
        {
            return "";
        }
    }

    protected AbstractTriggerBlock copyBlock()
    {
        AbstractTriggerBlock copy = null;

        try
        {
            if (CommonProxy.getTriggerBlocks() != null)
            {
                copy = CommonProxy.getTriggerBlocks().create(this.getType());
            }
        }
        catch (Exception ignored)
        {}

        if (copy == null)
        {
            try
            {
                copy = this.triggerBlock.getClass().getDeclaredConstructor().newInstance();
            }
            catch (Exception ignored)
            {}
        }

        if (copy == null)
        {
            return null;
        }

        copy.deserializeNBT(this.triggerBlock.serializeNBT());

        return copy;
    }

    @Override
    public IScriptTriggerBlock copy()
    {
        AbstractTriggerBlock copy = this.copyBlock();

        return copy == null ? null : ScriptTrigger.createTriggerBlock(copy);
    }
}
