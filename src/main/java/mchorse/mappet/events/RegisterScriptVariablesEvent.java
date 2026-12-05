package mchorse.mappet.events;

import mchorse.mappet.compat.events.Event;

import javax.script.ScriptEngine;

public class RegisterScriptVariablesEvent extends Event
{
    private ScriptEngine engine;

    public RegisterScriptVariablesEvent(ScriptEngine engine)
    {
        this.engine = engine;
    }

    public ScriptEngine getEngine()
    {
        return engine;
    }

    public void register(String key, Object value)
    {
        this.engine.put(key, value);
    }
}