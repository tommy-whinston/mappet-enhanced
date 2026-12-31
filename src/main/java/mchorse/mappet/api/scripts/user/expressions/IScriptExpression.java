package mchorse.mappet.api.scripts.user.expressions;

import mchorse.mappet.api.scripts.user.IScriptEvent;

/**
 * A compiled Mappet expression that can be evaluated from scripts.
 */
public interface IScriptExpression
{
    /** Evaluate this expression as a number. */
    double asNumber();

    /** Evaluate this expression as a boolean. */
    boolean asBoolean();

    /** Evaluate this expression as a string. */
    String asString();

    /**
     * Evaluate this expression using variables from given event context.
     * When event is null, the default server context is used.
     */
    Object eval(IScriptEvent event);
}
