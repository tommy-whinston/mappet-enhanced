package mchorse.mappet.api.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.events.RegisterScriptVariablesEvent;
import net.minecraft.nbt.NbtCompound;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openjdk.nashorn.api.scripting.NashornException;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

public class Script extends AbstractData
{
    public String code = "";

    public boolean unique = true;

    private ScriptEngine engine;
    private CompiledScript compiled;
    private Bindings baseBindings;
    private Invocable invocable;
    private final Map<String, ScriptObjectMirror> functions = new HashMap<String, ScriptObjectMirror>();
    private long compiledFingerprint;
    private boolean deferredInit;

    private List<ScriptRange> ranges;

    public Script()
    {
    }

    /**
     * Compile this script and all of its cached libraries without reading from
     * disk. The compiled state is published only after the complete source was
     * compiled (and, for unique scripts, initialized) successfully.
     */
    public void compile(ScriptManager manager) throws ScriptException
    {
        this.compile(manager, this.composeSource(manager));
    }

    /**
     * Compiles an already composed source. The manager uses this overload to
     * fingerprint the source and skip unchanged scripts during a rebuild.
     */
    void compile(ScriptManager manager, ScriptImportResolver.Result source) throws ScriptException
    {
        ScriptEngine newEngine = manager.createEngine();
        newEngine.getContext().setAttribute("javax.script.filename", this.getId(), ScriptContext.ENGINE_SCOPE);

        /* Compilation can run on several preload workers; keep event
         * listeners from being invoked concurrently. */
        synchronized (Mappet.EVENT_BUS)
        {
            Mappet.EVENT_BUS.post(new RegisterScriptVariablesEvent(newEngine));
        }

        newEngine.put("mappet", manager.createScriptFactory());

        CompiledScript newCompiled = ((Compilable) newEngine).compile(source.code);
        Bindings newBaseBindings = newEngine.createBindings();
        newBaseBindings.putAll(newEngine.getBindings(ScriptContext.ENGINE_SCOPE));

        if (this.unique)
        {
            if (manager.isDeferUniqueInit())
            {
                this.deferredInit = true;
            }
            else
            {
                newCompiled.eval();
            }
        }

        this.engine = newEngine;
        this.compiled = newCompiled;
        this.baseBindings = newBaseBindings;
        this.invocable = (Invocable) newEngine;
        this.functions.clear();
        this.ranges = source.ranges;
        this.compiledFingerprint = fingerprint(source);
    }

    /** Kept for compatibility with existing callers. */
    public void start(ScriptManager manager) throws ScriptException
    {
        if (this.compiled == null)
        {
            this.compile(manager);
        }
    }

    public boolean isCompiled()
    {
        return this.compiled != null;
    }

    public void clearCompiled()
    {
        this.engine = null;
        this.compiled = null;
        this.baseBindings = null;
        this.invocable = null;
        this.functions.clear();
        this.ranges = null;
        this.compiledFingerprint = 0L;
        this.deferredInit = false;
    }

    /**
     * Runs the top-level code of a script whose compilation was deferred.
     * Returns false when initialization failed and the compiled state was
     * discarded.
     */
    public boolean initializeDeferred()
    {
        if (!this.deferredInit || this.compiled == null)
        {
            return true;
        }

        try
        {
            this.compiled.eval();
            this.deferredInit = false;

            return true;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Mappet script '{}' failed to initialize: {}", this.getId(), e.getMessage());
            this.clearCompiled();

            return false;
        }
    }

    ScriptImportResolver.Result composeSource(ScriptManager manager) throws ScriptException
    {
        return ScriptImportResolver.compose(this.getId(), this.code, id ->
        {
            Script script = manager.getCachedScript(id);

            return script == null ? null : script.code;
        });
    }

    /** Fingerprint of the composed source and its error line mapping. */
    static long fingerprint(ScriptImportResolver.Result source)
    {
        long hash = 1125899906842597L;

        hash = hash * 31 + source.code.length();

        for (int i = 0; i < source.code.length(); i++)
        {
            hash = hash * 31 + source.code.charAt(i);
        }

        for (ScriptRange range : source.ranges)
        {
            hash = hash * 31 + range.lineOffset;
            hash = hash * 31 + range.script.hashCode();
            hash = hash * 31 + range.script.length();
        }

        for (String script : source.scripts)
        {
            hash = hash * 31 + script.hashCode();
            hash = hash * 31 + script.length();
        }

        return hash;
    }

    long getCompiledFingerprint()
    {
        return this.compiledFingerprint;
    }

    public String getScriptExtension()
    {
        return "js";
    }

    public Object execute(String function, DataContext context, Object... args) throws ScriptException, NoSuchMethodException
    {
        if (function.isEmpty())
        {
            function = "main";
        }

        if (this.compiled == null || this.engine == null)
        {
            throw new ScriptException("Script is not compiled: " + this.getId());
        }

        if (!this.unique)
        {
            Bindings bindings = this.engine.createBindings();
            bindings.putAll(this.baseBindings);
            this.compiled.eval(bindings);
            this.engine.setBindings(bindings, ScriptContext.ENGINE_SCOPE);
        }

        /*
         * The varargs overload can also be selected by a scripting engine's
         * overload resolution when the caller did not pass extra arguments.
         * In that case the function still has to receive the default ScriptEvent,
         * matching the execute(function, context) overload.
         */
        if (args.length == 0)
        {
            args = new Object[] { new ScriptEvent(context, this.getId(), function) };
        }

        this.prepareEvents(args);
        this.engine.put("context", context);

        try
        {
            return this.invoke(function, args);
        }
        catch (ScriptException e)
        {
            ScriptException exception = processScriptException(e);

            Mappet.logger.error(e.getMessage());

            throw exception == null ? e : exception;
        }
    }

    private Object invoke(String function, Object... args) throws ScriptException, NoSuchMethodException
    {
        if (this.unique)
        {
            ScriptObjectMirror cached = this.functions.get(function);

            if (cached == null)
            {
                Object value = this.engine.get(function);

                if (value instanceof ScriptObjectMirror && ((ScriptObjectMirror) value).isFunction())
                {
                    cached = (ScriptObjectMirror) value;
                    this.functions.put(function, cached);
                }
            }

            if (cached != null)
            {
                try
                {
                    return cached.call(null, args);
                }
                catch (NashornException e)
                {
                    /* Mirror NashornScriptEngine.throwAsScriptException() so
                     * callers keep receiving line-aware ScriptExceptions. */
                    ScriptException exception = new ScriptException(e.getMessage(), e.getFileName(), e.getLineNumber(), e.getColumnNumber());

                    exception.initCause(e);

                    throw exception;
                }
            }
        }

        return this.invocable.invokeFunction(function, args);
    }

    public Object execute(String function, DataContext context) throws ScriptException, NoSuchMethodException
    {
        return this.execute(function, context, new ScriptEvent(context, this.getId(), function));
    }

    /**
     * Execute a function with an arbitrary event object bound as {@code c}.
     * Used by the client runtime, whose event is not a server DataContext.
     */
    public Object executeWithEvent(String function, Object event) throws ScriptException, NoSuchMethodException
    {
        if (function.isEmpty())
        {
            function = "main";
        }

        if (this.compiled == null || this.engine == null)
        {
            throw new ScriptException("Script is not compiled: " + this.getId());
        }

        if (!this.unique)
        {
            Bindings bindings = this.engine.createBindings();
            bindings.putAll(this.baseBindings);
            this.compiled.eval(bindings);
            this.engine.setBindings(bindings, ScriptContext.ENGINE_SCOPE);
        }

        this.prepareEvent(event);
        this.engine.put("c", event);

        return this.invoke(function, event);
    }

    private void prepareEvents(Object... events)
    {
        for (Object event : events)
        {
            this.prepareEvent(event);
        }
    }

    private void prepareEvent(Object event)
    {
        if (event instanceof IJSDataEvent)
        {
            ((IJSDataEvent) event).prepareJSData(this.engine);
        }
    }

    private ScriptException processScriptException(ScriptException e)
    {
        if (this.ranges == null)
        {
            return null;
        }

        ScriptRange range = null;

        for (int i = this.ranges.size() - 1; i >= 0; i--)
        {
            ScriptRange possibleRange = this.ranges.get(i);

            if (possibleRange.lineOffset <= e.getLineNumber() - 1)
            {
                range = possibleRange;

                break;
            }
        }

        if (range != null)
        {
            String message = e.getMessage();
            int lineNumber = e.getLineNumber() - range.lineOffset;
            message = message.replaceFirst(this.getId(), range.script + " (in " + this.getId() + ")");
            message = message.replaceFirst("at line number [\\d]+", "at line number " + lineNumber);

            return new ScriptException(message, range.script, lineNumber, e.getColumnNumber());
        }

        return null;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putBoolean("Unique", this.unique);
        tag.putByteArray("Code", this.code.getBytes(StandardCharsets.UTF_8));

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.unique = tag.getBoolean("Unique");
        this.code = new String(tag.getByteArray("Code"), StandardCharsets.UTF_8);
    }
}
