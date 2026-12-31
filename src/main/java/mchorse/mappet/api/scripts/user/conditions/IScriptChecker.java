package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

/**
 * Script wrapper around a Mappet checker. A checker evaluates either an
 * expression string ({@code "expression"} mode) or a condition
 * ({@code "condition"} mode). Checkers can be created with
 * {@code mappet.getConditionFactory().createChecker()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var checker = mappet.getConditionFactory().createChecker();
 *
 *     checker.setMode("expression");
 *     checker.setExpression("1 + 1 == 2");
 *     c.send("Check result: " + checker.check(c));
 * }
 * }</pre>
 */
public interface IScriptChecker
{
    /**
     * Get the current checker mode name, either {@code "EXPRESSION"} or
     * {@code "CONDITION"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     c.send("Checker mode: " + checker.getMode());
     * }
     * }</pre>
     *
     * @return uppercase checker mode name
     */
    String getMode();

    /**
     * Set the checker mode. Accepts {@code "expression"} to evaluate the
     * expression string or {@code "condition"} to evaluate wrapped condition
     * blocks (case-insensitive).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("2 * 2 == 4");
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param mode checker mode, {@code "expression"} or {@code "condition"}
     */
    void setMode(String mode);

    /**
     * Get the expression string evaluated in {@code "expression"} mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setExpression("1 + 1 == 2");
     *     c.send("Expression: " + checker.getExpression());
     * }
     * }</pre>
     *
     * @return expression string
     */
    String getExpression();

    /**
     * Set the expression string evaluated in {@code "expression"} mode. Passing
     * null clears the expression.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param expression expression string
     */
    void setExpression(String expression);

    /**
     * Get result used when checker is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker(true);
     *
     *     c.send("Default value: " + checker.getDefaultValue());
     * }
     * }</pre>
     *
     * @return result of an empty checker
     */
    boolean getDefaultValue();

    /**
     * Set result used when checker is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setDefaultValue(true);
     *     c.send("Empty checker result: " + checker.check());
     * }
     * }</pre>
     *
     * @param value result of an empty checker
     */
    void setDefaultValue(boolean value);

    /**
     * Get wrapped condition used in "condition" mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *     var condition = checker.getScriptCondition();
     *
     *     c.send("Condition blocks: " + condition.size());
     * }
     * }</pre>
     *
     * @return wrapped condition
     */
    IScriptCondition getScriptCondition();

    /**
     * Set wrapped condition used in "condition" mode. Passing null resets it
     * to an empty condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var checker = factory.createChecker();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     condition.add(block);
     *     checker.setMode("condition");
     *     checker.setScriptCondition(condition);
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param condition condition to evaluate in {@code "condition"} mode
     */
    void setScriptCondition(IScriptCondition condition);

    /**
     * Execute this checker using given script event as expression context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param event script event providing the expression context
     * @return true when the checker passes
     */
    boolean check(IScriptEvent event);

    /**
     * Execute this checker without an event context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker(true);
     *
     *     checker.setMode("expression");
     *     checker.setExpression("2 * 2 == 4");
     *     c.send("Result: " + checker.check());
     * }
     * }</pre>
     *
     * @return true when the checker passes
     */
    boolean check();

    /**
     * Serialize this checker into an NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     c.send(checker.toNBT().stringify());
     * }
     * }</pre>
     *
     * @return serialized checker as an NBT compound
     */
    INBTCompound toNBT();

    /**
     * Load checker state from an NBT compound. Passing null does nothing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var original = factory.createChecker();
     *     var restored = factory.createChecker();
     *
     *     original.setMode("expression");
     *     original.setExpression("1 + 1 == 2");
     *     restored.fromNBT(original.toNBT());
     *     c.send("Restored result: " + restored.check(c));
     * }
     * }</pre>
     *
     * @param tag NBT compound produced by {@link #toNBT()}
     */
    void fromNBT(INBTCompound tag);

    /**
     * Get the underlying condition used by this checker. Deprecated, use
     * {@link #getScriptCondition()} instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *     var condition = checker.getCondition();
     *
     *     c.send("Checker condition: " + condition);
     * }
     * }</pre>
     *
     * @return underlying condition
     */
    @Deprecated
    Condition getCondition();

    /**
     * Set the underlying condition used by this checker. Deprecated, use
     * {@link #setScriptCondition(IScriptCondition)} instead. Passing null
     * resets it to an empty condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *     var Condition = Java.type("mchorse.mappet.api.conditions.Condition");
     *
     *     checker.setCondition(new Condition(true));
     *     c.send("Checker mode: " + checker.getMode());
     * }
     * }</pre>
     *
     * @param condition underlying condition
     */
    @Deprecated
    void setCondition(Condition condition);
}
