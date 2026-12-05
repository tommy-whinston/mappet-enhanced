package mchorse.mappet.api.scripts;

import javax.script.ScriptEngine;

/**
 * Implemented by event objects that can expose their NBT payload as real
 * JavaScript objects for the current script engine.
 */
public interface IJSDataEvent
{
    void prepareJSData(ScriptEngine engine);
}
