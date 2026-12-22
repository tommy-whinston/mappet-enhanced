package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Formatting;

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
                Mappet.scripts.eval(ScriptUtils.createEngine(), this.code, context);
            }
            catch (Exception exception)
            {
                /* Nashorn propagates Java RuntimeExceptions from c.send(null)
                 * and similar calls directly, not wrapped in ScriptException.
                 * A bad trigger must never take the server thread down. */
                this.logError(exception);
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

                if (!context.isCanceled() && data.isCanceled())
                {
                    String reason = data.getCancelReason();

                    if (reason == null)
                    {
                        context.cancel();
                    }
                    else
                    {
                        context.cancel(reason);
                    }
                }
            }
            catch (Exception e)
            {
                this.logError(e);
            }
        }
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
        String id = this.inline ? "<inline>" : (this.string.isEmpty() ? "<empty>" : this.string);
        String source = this.inline ? id + " " + shorten(this.code) : id + ":" + this.function;
        String detail = errorText(error);

        if (this.lastErrorLog == 0L || now - this.lastErrorLog >= ERROR_LOG_INTERVAL)
        {
            if (this.suppressedErrors > 0)
            {
                String suppressed = "Script trigger " + source + " suppressed " + this.suppressedErrors + " errors";

                Mappet.LOGGER.error(suppressed);
                this.logToMappet(suppressed);
            }

            this.lastErrorLog = now;
            this.suppressedErrors = 0;

            String message = "Script trigger " + source + " failed: " + detail;

            Mappet.LOGGER.error(message, error);
            this.logToMappet(message);
        }
        else
        {
            this.suppressedErrors++;
        }
    }

    private void logToMappet(String message)
    {
        if (Mappet.logger != null)
        {
            Mappet.logger.error(message);
        }
    }

    private static String errorText(Throwable error)
    {
        String message = error.getMessage();
        String text = error.getClass().getSimpleName() + (message == null ? "" : ": " + message);

        return text.replace('\n', ' ').replace('\r', ' ');
    }

    private static String shorten(String code)
    {
        String text = code == null ? "" : code.replace('\n', ' ').replace('\r', ' ');

        return text.length() > 120 ? text.substring(0, 120) + "..." : text;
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
    }
}