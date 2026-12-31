package mchorse.mappet.api.scripts.code.scheduling;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.IExecutable;

/**
 * Delayed script execution fork that supports passing extra arguments.
 */
public class ScheduledScriptFork implements IExecutable
{
    private final DataContext context;
    private final String script;
    private final String function;
    private final Object[] args;
    private int timer;

    public ScheduledScriptFork(DataContext context, String script, String function, int delayTicks, Object... args)
    {
        this.context = context;
        this.script = script;
        this.function = function;
        this.args = args;
        this.timer = Math.max(0, delayTicks);
    }

    @Override
    public String getId()
    {
        return this.script == null ? "" : this.script;
    }

    @Override
    public boolean update()
    {
        if (this.timer <= 0)
        {
            try
            {
                Mappet.scripts.execute(this.script, this.function, this.context, this.args);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }

            return true;
        }

        this.timer -= 1;

        return false;
    }
}
