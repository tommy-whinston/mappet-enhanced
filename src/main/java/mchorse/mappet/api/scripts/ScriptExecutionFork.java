package mchorse.mappet.api.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.IExecutable;
import mchorse.mappet.utils.JSFunction;

import java.util.function.Consumer;

public class ScriptExecutionFork implements IExecutable
{
    public DataContext context;
    public JSFunction function;
    public Consumer<IScriptEvent> consumer;
    public String script;
    public String functionName;
    public int timer;

    public ScriptExecutionFork(DataContext context, String script, String function, int timer)
    {
        this.context = context;
        this.script = script;
        this.functionName = function;
        this.timer = timer;
    }

    public ScriptExecutionFork(DataContext context, JSFunction function, int timer)
    {
        this.context = context;
        this.function = function;
        this.timer = timer;
    }

    public ScriptExecutionFork(DataContext context, Consumer<IScriptEvent> consumer, int timer)
    {
        this.context = context;
        this.consumer = consumer;
        this.timer = timer;
    }

    @Override
    public String getId()
    {
        return this.script;
    }

    @Override
    public boolean update()
    {
        if (this.timer <= 0)
        {
            try
            {
                if (this.function != null)
                {
                    this.function.call(new ScriptEvent(this.context, null, null));
                }
                else if (this.consumer != null)
                {
                    this.consumer.accept(new ScriptEvent(this.context, null, null));
                }
                else
                {
                    Mappet.scripts.execute(this.script, this.functionName, this.context);
                }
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
