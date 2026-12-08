package mchorse.mappet.utils;

import mchorse.mappet.utils.rhino.MappetRhinoEngine;
import org.mozilla.javascript.Callable;

import javax.script.ScriptException;

/**
 * A JavaScript function that was passed to Java (scheduled callbacks and UI
 * callbacks). It remembers the engine which created the function, because
 * Rhino functions have to be called with a context from the same engine
 * (otherwise the client script sandbox could be bypassed).
 */
public final class JSFunction
{
    private final MappetRhinoEngine engine;
    private final Object function;

    private JSFunction(MappetRhinoEngine engine, Object function)
    {
        this.engine = engine;
        this.function = function;
    }

    public static JSFunction create(Object function)
    {
        if (function == null)
        {
            return null;
        }

        MappetRhinoEngine engine = MappetRhinoEngine.getCurrentEngine();

        if (engine == null)
        {
            engine = MappetRhinoEngine.findEngine(function);
        }

        return new JSFunction(engine, function);
    }

    public Object getFunction()
    {
        return this.function;
    }

    public boolean isValid()
    {
        return this.engine != null && this.function instanceof Callable;
    }

    public Object call(Object... args) throws ScriptException
    {
        if (!this.isValid())
        {
            throw new ScriptException("Given object is not a JavaScript function");
        }

        return this.engine.callFunction(this.function, args);
    }
}
