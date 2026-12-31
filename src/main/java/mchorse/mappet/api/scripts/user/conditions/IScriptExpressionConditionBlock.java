package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;

/**
 * Script wrapper around an expression condition block.
 *
 * <p>Expression condition blocks evaluate a JavaScript/Mappet expression to a
 * boolean. Create one with
 * {@code mappet.getConditionFactory().createExpressionConditionBlock()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
 *
 *     block.setExpression("1 + 1 == 2");
 *     c.send("Expression: " + block.getExpression());
 * }
 * }</pre>
 */
public interface IScriptExpressionConditionBlock extends IScriptConditionBlock
{
    /**
     * Get the expression evaluated by this condition block. Returns an empty
     * string when no expression was set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     c.send("Expression: " + block.getExpression());
     * }
     * }</pre>
     *
     * @return expression string evaluated by this block
     */
    String getExpression();

    /**
     * Set the expression evaluated by this condition block. Passing {@code null}
     * stores an empty string; the next evaluation compiles the new expression.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     c.send("Expression: " + block.getExpression());
     * }
     * }</pre>
     *
     * @param expression expression string to evaluate
     */
    void setExpression(String expression);

    /**
     * Get the underlying {@link ExpressionConditionBlock} instance wrapped by
     * this script object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     c.send("Underlying block: " + block.getConditionBlock());
     * }
     * }</pre>
     *
     * @return wrapped expression condition block
     */
    @Override
    ExpressionConditionBlock getConditionBlock();
}
