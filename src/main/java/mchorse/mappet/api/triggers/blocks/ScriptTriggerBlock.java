package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.rhino.MappetRhinoEngine;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Formatting;

import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

public class ScriptTriggerBlock extends DataTriggerBlock
{
    private static final long ERROR_LOG_INTERVAL = 5000L;

    public String function = "";

    public boolean inline = false;
    public String code = "";

    private transient long lastErrorLog;
    private transient int suppressedErrors;

    private transient Script cachedScript;
    private transient ScriptManager cachedManager;
    private transient int cachedGeneration = Integer.MIN_VALUE;
    private transient String cachedId;

    private transient MappetRhinoEngine inlineEngine;
    private transient CompiledScript inlineCompiled;
    private transient String inlineCode = "";
    private transient boolean inlineRunning;

    public ScriptTriggerBlock()
    {
        super();
    }

    public ScriptTriggerBlock(String string, String function)
    {
        super(string);

        this.function = function;
    }

    @Override
    public boolean isEmpty()
    {
        return this.inline ? this.code.isEmpty() : this.string.isEmpty();
    }

    @Override
    public String stringify()
    {
        if (this.string.isEmpty())
        {
            return super.stringify();
        }

        String id = this.string.endsWith(".js") ? this.string : this.string + ".js";

        if (!this.function.isEmpty())
        {
            return id + " (" + Formatting.GRAY + this.function + Formatting.RESET + ")";
        }

        return id;
    }

    @Override
    public void trigger(DataContext context)
    {
        if (this.inline)
        {
            try
            {
                /* Re-entrant trigger executions must not replace the outer
                 * execution's scope on the cached engine. */
                if (this.inlineRunning)
                {
                    Mappet.scripts.eval(ScriptUtils.createEngine(), this.code, context);
                }
                else
                {
                    this.inlineRunning = true;

                    try
                    {
                        this.executeInline(context);
                    }
                    finally
                    {
                        this.inlineRunning = false;
                    }
                }
            }
            catch (Exception scriptException)
            {
                this.logError(scriptException);
            }
        }

        if (!this.string.isEmpty())
        {
            try
            {
                DataContext data = this.apply(context);
                Script script = this.resolveScript();

                if (script != null)
                {
                    Mappet.scripts.execute(script, this.function.trim(), data);
                }

                if (!context.isCanceled())
                {
                    context.cancel(data.isCanceled());
                }
            }
            catch (Exception e)
            {
                this.logError(e);
            }
        }
    }

    private void executeInline(DataContext context) throws ScriptException
    {
        if (this.inlineEngine == null)
        {
            this.inlineEngine = (MappetRhinoEngine) ScriptUtils.createEngine();
        }

        if (this.inlineCompiled == null || !this.code.equals(this.inlineCode))
        {
            this.inlineEngine.getContext().setAttribute(ScriptEngine.FILENAME, "<inline>", ScriptContext.ENGINE_SCOPE);

            this.inlineCompiled = ((Compilable) this.inlineEngine).compile(this.code);
            this.inlineCode = this.code;
        }

        Mappet.scripts.eval(this.inlineEngine, this.inlineCompiled, context);
    }

    private Script resolveScript()
    {
        ScriptManager manager = Mappet.scripts;

        if (manager == null || this.string.isEmpty())
        {
            return null;
        }

        int generation = manager.getGeneration();

        if (this.cachedManager == manager && this.cachedGeneration == generation && this.string.equals(this.cachedId))
        {
            return this.cachedScript;
        }

        this.cachedManager = manager;
        this.cachedGeneration = generation;
        this.cachedId = this.string;
        this.cachedScript = manager.getCompiledScript(this.string);

        return this.cachedScript;
    }

    private void logError(Throwable error)
    {
        long now = System.currentTimeMillis();
        String id = this.string.isEmpty() ? "<inline>" : this.string;

        if (this.lastErrorLog == 0L || now - this.lastErrorLog >= ERROR_LOG_INTERVAL)
        {
            if (this.suppressedErrors > 0)
            {
                Mappet.LOGGER.error("Script trigger {}:{} suppressed {} errors", id, this.function, this.suppressedErrors);
            }

            this.lastErrorLog = now;
            this.suppressedErrors = 0;
            Mappet.LOGGER.error("Script trigger {}:{} failed", id, this.function, error);
        }
        else
        {
            this.suppressedErrors++;
        }
    }

    @Override
    protected String getKey()
    {
        return "Script";
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Function", this.function);
        tag.putBoolean("Inline", this.inline);
        tag.putString("Code", this.code);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.function = tag.getString("Function");

        if (tag.contains("Inline"))
        {
            this.inline = tag.getBoolean("Inline");
        }

        if (tag.contains("Code"))
        {
            this.code = tag.getString("Code");
        }

        this.cachedScript = null;
        this.cachedManager = null;
        this.cachedGeneration = Integer.MIN_VALUE;
        this.cachedId = null;

        this.inlineEngine = null;
        this.inlineCompiled = null;
        this.inlineCode = "";
        this.inlineRunning = false;
    }
}