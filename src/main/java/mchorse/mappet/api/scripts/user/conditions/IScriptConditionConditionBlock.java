package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;

/**
 * Script wrapper around a nested condition block that evaluates another
 * condition when it is checked. Such blocks can be created with
 * {@code mappet.getConditionFactory().createConditionConditionBlock()}.
 *
 * <p>The wrapped nested condition is accessible and replaceable through
 * {@link #getScriptCondition()} and {@link #setScriptCondition(IScriptCondition)},
 * making it possible to reuse a condition as a single block inside a larger one.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createConditionConditionBlock();
 *     var nested = block.getScriptCondition();
 *     var expression = factory.createExpressionConditionBlock();
 *
 *     expression.setExpression("1 + 1 == 2");
 *     nested.add(expression);
 *
 *     var condition = factory.createCondition();
 *
 *     condition.add(block);
 *     c.send("Nested blocks: " + nested.size() + ", result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptConditionConditionBlock extends IScriptConditionBlock
{
    /**
     * Get wrapped nested condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createConditionConditionBlock();
     *     var nested = block.getScriptCondition();
     *     var expression = factory.createExpressionConditionBlock();
     *
     *     expression.setExpression("1 + 1 == 2");
     *     nested.add(expression);
     *     c.send("Nested blocks: " + nested.size());
     * }
     * }</pre>
     *
     * @return script wrapper around the nested condition
     */
    IScriptCondition getScriptCondition();

    /**
     * Set wrapped nested condition. Passing {@code null} replaces the nested
     * condition with a new empty condition whose default value is false.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createConditionConditionBlock();
     *     var nested = factory.createCondition(true);
     *
     *     block.setScriptCondition(nested);
     *     c.send("Nested default: " + block.getScriptCondition().getDefaultValue());
     * }
     * }</pre>
     *
     * @param condition nested condition to evaluate
     */
    void setScriptCondition(IScriptCondition condition);

    /**
     * Get the wrapped raw {@link Condition} instance. Use
     * {@link #getScriptCondition()} instead of working with the raw object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createConditionConditionBlock();
     *     var raw = block.getCondition();
     *
     *     raw.setDefaultValue(true);
     *     c.send("Nested default: " + block.getScriptCondition().getDefaultValue());
     * }
     * }</pre>
     *
     * @return raw nested condition
     */
    @Deprecated
    Condition getCondition();

    /**
     * Replace the wrapped raw nested {@link Condition} instance. Passing
     * {@code null} resets it to an empty condition with default value false.
     * Use {@link #setScriptCondition(IScriptCondition)} instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createConditionConditionBlock();
     *     var Raw = Java.type("mchorse.mappet.api.conditions.Condition");
     *     var raw = new Raw(true);
     *
     *     block.setCondition(raw);
     *     c.send("Nested default: " + block.getScriptCondition().getDefaultValue());
     * }
     * }</pre>
     *
     * @param condition raw nested condition, or null
     */
    @Deprecated
    void setCondition(Condition condition);

    /**
     * Get the underlying Java {@link ConditionConditionBlock} instance wrapped
     * by this script block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createConditionConditionBlock();
     *     var raw = block.getConditionBlock();
     *
     *     raw.condition.setDefaultValue(true);
     *     c.send("Nested default: " + block.getScriptCondition().getDefaultValue());
     * }
     * }</pre>
     *
     * @return underlying condition block instance
     */
    @Override
    ConditionConditionBlock getConditionBlock();
}
