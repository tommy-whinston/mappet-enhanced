package mchorse.mappet.api.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.events.RegisterScriptVariablesEvent;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.rhino.MappetRhinoEngine;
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

public class Script extends AbstractData
{
    public String code = "";

    public boolean unique = true;

    private ScriptEngine engine;
    private CompiledScript compiled;
    private Bindings baseBindings;
    private Invocable invocable;
    private final Map<String, Object> functions = new HashMap<String, Object>();
    private long compiledFingerprint;
    private boolean initialized;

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
        this.prepare(manager, source);

        try
        {
            this.initialize();
        }
        catch (ScriptException e)
        {
            this.clearCompiled();

            throw e;
        }
    }

    /**
     * Creates the engine and compiles the source without evaluating unique
     * scripts' top level code. Used by the manager to compile scripts in
     * parallel and run their top level code on the server thread afterwards.
     */
    void prepare(ScriptManager manager, ScriptImportResolver.Result source) throws ScriptException
    {
        ScriptEngine newEngine = manager.createEngine();
        newEngine.getContext().setAttribute("javax.script.filename", this.getId(), ScriptContext.ENGINE_SCOPE);

        /* Script extension listeners usually register engine variables.
         * Serializing the event keeps parallel compilation from invoking
         * plugins concurrently. */
        synchronized (Mappet.EVENT_BUS)
        {
            Mappet.EVENT_BUS.post(new RegisterScriptVariablesEvent(newEngine));
        }

        newEngine.put("mappet", manager.createScriptFactory());

        CompiledScript newCompiled = ((Compilable) newEngine).compile(source.code);
        Bindings newBaseBindings = newEngine.createBindings();
        newBaseBindings.putAll(newEngine.getBindings(ScriptContext.ENGINE_SCOPE));

        this.engine = newEngine;
        this.compiled = newCompiled;
        this.baseBindings = newBaseBindings;
        this.invocable = (Invocable) newEngine;
        this.functions.clear();
        this.ranges = source.ranges;
        this.compiledFingerprint = fingerprint(source);
        this.initialized = false;
    }

    /**
     * Evaluates a unique script's top level code once. Non-unique scripts are
     * evaluated per execution, so there is nothing to initialize here.
     */
    void initialize() throws ScriptException
    {
        if (this.initialized)
        {
            return;
        }

        if (this.unique)
        {
            this.compiled.eval();
        }

        this.initialized = true;
    }

    /** Kept for compatibility with existing callers. */
    public void start(ScriptManager manager) throws ScriptException
    {
        if (this.compiled == null)
        {
            this.compile(manager);
        }
        else
        {
            this.initialize();
        }
    }

    public boolean isCompiled()
    {
        return this.compiled != null;
    }

    boolean isInitialized()
    {
        return this.initialized;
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
        this.initialized = false;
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

        if (!this.initialized)
        {
            this.initialize();
        }

        if (!this.unique)
        {
            Bindings bindings = this.engine.createBindings();
            bindings.putAll(this.baseBindings);
            this.compiled.eval(bindings);
            this.engine.setBindings(bindings, ScriptContext.ENGINE_SCOPE);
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
            Object cached = this.functions.get(function);

            if (cached == null)
            {
                Object value = this.engine.get(function);

                if (ScriptUtils.isFunction(value))
                {
                    cached = value;
                    this.functions.put(function, cached);
                }
            }

            if (cached != null)
            {
                return ((MappetRhinoEngine) this.engine).callFunction(cached, args);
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

        if (!this.initialized)
        {
            this.initialize();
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
            /* The root script with no imports already reports the correct
             * file and line. Re-wrapping it would duplicate the location
             * suffix (Rhino's message already includes it). */
            if (range.script.equals(this.getId()) && range.lineOffset == 0)
            {
                return null;
            }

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
