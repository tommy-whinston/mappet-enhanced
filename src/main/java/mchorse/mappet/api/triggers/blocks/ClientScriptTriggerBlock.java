package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.api.utils.DataContext;

/**
 * A script trigger block that is executed by the client trigger runtime.
 * The server keeps it as data only and never runs it.
 */
public class ClientScriptTriggerBlock extends ScriptTriggerBlock
{
    public ClientScriptTriggerBlock()
    {
        super();
    }

    public ClientScriptTriggerBlock(String script, String function)
    {
        super(script, function);
    }

    @Override
    public void trigger(DataContext context)
    {
        /* Client-only block; execution happens in ClientTriggerManager. */
    }
}
