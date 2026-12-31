package mchorse.mappet.api.scripts.user.expressions;

import mchorse.mappet.api.scripts.user.IScriptEvent;

/**
 * A compiled Mappet expression that can be evaluated from scripts. Create one
 * with {@code mappet.createExpression(expression)} and evaluate it as a
 * number, boolean, string or with a specific event context.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var arithmetic = mappet.createExpression("2 + 3 * 4");
 *     var score = mappet.createExpression('state("score") * 2 + 1');
 *
 *     c.send("Arithmetic: " + arithmetic.asNumber());
 *     c.send("As text: " + arithmetic.asString() + ", truthy: " + arithmetic.asBoolean());
 *     c.send("Score expression: " + score.eval(c));
 * }
 * }</pre>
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
