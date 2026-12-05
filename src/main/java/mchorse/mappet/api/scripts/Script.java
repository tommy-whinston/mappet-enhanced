package mchorse.mappet.api.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.events.RegisterScriptVariablesEvent;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.Utils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import org.apache.commons.lang3.StringUtils;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Script extends AbstractData
{
    public String code = "";

    public boolean unique = true;

    public boolean globalLibrary = false;

    public List<String> libraries = new ArrayList<String>();

    private ScriptEngine engine;
    private CompiledScript compiled;
    private Bindings baseBindings;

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
        ScriptEngine newEngine = manager.createEngine();
        newEngine.getContext().setAttribute("javax.script.filename", this.getId(), ScriptContext.ENGINE_SCOPE);
        Mappet.EVENT_BUS.post(new RegisterScriptVariablesEvent(newEngine));
        newEngine.put("mappet", manager.createScriptFactory());

        String source = this.composeSource(manager);
        CompiledScript newCompiled = ((Compilable) newEngine).compile(source);
        Bindings newBaseBindings = newEngine.createBindings();
        newBaseBindings.putAll(newEngine.getBindings(ScriptContext.ENGINE_SCOPE));

        if (this.unique)
        {
            newCompiled.eval();
        }

        this.engine = newEngine;
        this.compiled = newCompiled;
        this.baseBindings = newBaseBindings;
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
        this.ranges = null;
    }

    private String composeSource(ScriptManager manager) throws ScriptException
    {
        StringBuilder finalCode = new StringBuilder();
        Set<String> alreadyLoaded = new HashSet<>();
        List<String> allLibraries = new ArrayList<>();
        int total = 0;

        this.ranges = new ArrayList<ScriptRange>();
        allLibraries.addAll(manager.globalLibraries.keySet());
        allLibraries.addAll(this.libraries);

        for (String library : allLibraries)
        {
            if (library.equals(this.getId()) || !alreadyLoaded.add(library))
            {
                continue;
            }

            Script libraryScript = manager.getCachedScript(library);

            if (libraryScript == null)
            {
                throw new ScriptException("Missing script library: " + library, this.getId(), 1);
            }

            String libraryCode = libraryScript.code;
            finalCode.append(libraryCode).append("\n");
            this.ranges.add(new ScriptRange(total, library));
            total += StringUtils.countMatches(libraryCode, "\n") + 1;
        }

        this.ranges.add(new ScriptRange(total, this.getId()));
        finalCode.append(this.code);

        return finalCode.toString();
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

        this.prepareEvents(args);
        this.engine.put("context", context);

        try
        {
            return ((Invocable) this.engine).invokeFunction(function, args);
        }
        catch (ScriptException e)
        {
            ScriptException exception = processScriptException(e);

            Mappet.logger.error(e.getMessage());

            throw exception == null ? e : exception;
        }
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

        return ((Invocable) this.engine).invokeFunction(function, event);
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
        NbtList libraries = new NbtList();

        for (String library : this.libraries)
        {
            libraries.add(NbtString.of(library));
        }

        tag.putBoolean("Unique", this.unique);
        tag.putBoolean("GlobalLibrary", this.globalLibrary);
        tag.put("Libraries", libraries);
        tag.putByteArray("Code", this.code.getBytes(StandardCharsets.UTF_8));

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.unique = tag.getBoolean("Unique");

        if (tag.contains("Libraries", Constants.NBT.TAG_LIST))
        {
            NbtList libraries = tag.getList("Libraries", Constants.NBT.TAG_STRING);

            this.libraries.clear();

            for (int i = 0, c = libraries.size(); i < c; i++)
            {
                this.libraries.add(libraries.getString(i));
            }
        }

        if (tag.contains("GlobalLibrary"))
        {
            this.globalLibrary = tag.getBoolean("GlobalLibrary");
        }

        this.code = new String(tag.getByteArray("Code"), StandardCharsets.UTF_8);
    }
}
