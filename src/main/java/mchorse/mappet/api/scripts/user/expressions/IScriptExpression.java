package mchorse.mappet.api.scripts.user.expressions;

import mchorse.mappet.api.scripts.user.IScriptEvent;

/**
 * A compiled Mappet expression that can be evaluated from scripts.
 */
public interface IScriptExpression
{
    /**
     * Evaluate this expression as a number.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var expr = mappet.createExpression("2 + 3 * 4");
     *
     *     c.send("Result: " + expr.asNumber());
     * }
     * }</pre>
     */
    double asNumber();

    /**
     * Evaluate this expression as a boolean.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var expr = mappet.createExpression("10 > 5");
     *
     *     if (expr.asBoolean())
     *     {
     *         c.send("Condition is true");
     *     }
     * }
     * }</pre>
     */
    boolean asBoolean();

    /**
     * Evaluate this expression as a string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var expr = mappet.createExpression("2 + 2");
     *
     *     c.send("Result as string: " + expr.asString());
     * }
     * }</pre>
     */
    String asString();

    /**
     * Evaluate this expression using variables from given event context.
     * When event is null, the default server context is used.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var expr = mappet.createExpression('state("score") + 5');
     *     var value = expr.eval(c);
     *
     *     c.send("Value: " + value);
     * }
     * }</pre>
     */
    Object eval(IScriptEvent event);
}
