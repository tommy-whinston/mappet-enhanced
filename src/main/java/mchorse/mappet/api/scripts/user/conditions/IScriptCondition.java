package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

import java.util.List;

/**
 * Script wrapper around a Mappet condition.
 *
 * <p>A condition is an ordered list of condition blocks combined with AND/OR
 * operators. An empty condition evaluates to its default value. Conditions
 * can be created with {@code mappet.getConditionFactory().createCondition()},
 * edited, copied, tested against a script event and serialized to NBT.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var condition = factory.createCondition();
 *     var block = factory.createExpressionConditionBlock();
 *
 *     block.setExpression("1 + 1 == 2");
 *     condition.add(block);
 *     c.send("Condition result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptCondition
{
    /**
     * Get the underlying {@link Condition} instance wrapped by this script
     * condition. Prefer working through the script methods instead of touching
     * the raw Java object directly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *     var raw = condition.getCondition();
     *
     *     c.send("Raw condition: " + raw);
     * }
     * }</pre>
     *
     * @return wrapped condition instance
     */
    @Deprecated
    Condition getCondition();

    /**
     * Get a snapshot list of all condition blocks in this condition. The
     * returned list is a copy, so modifying it does not change the condition
     * until it is passed back to {@link #setBlocks(List)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *     var blocks = condition.getBlocks();
     *
     *     c.send("Condition has " + blocks.size() + " block(s)");
     * }
     * }</pre>
     *
     * @return list of condition blocks
     */
    List<IScriptConditionBlock> getBlocks();

    /**
     * Replace all condition blocks in this condition with the given list of
     * condition blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *
     *     var blocks = condition.getBlocks();
     *
     *     blocks.add(block);
     *     condition.setBlocks(blocks);
     *     c.send("Blocks: " + condition.size());
     * }
     * }</pre>
     *
     * @param blocks new condition blocks
     */
    void setBlocks(List<IScriptConditionBlock> blocks);

    /**
     * Remove the condition block at the given zero-based index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *
     *     condition.add(factory.createExpressionConditionBlock());
     *     condition.remove(0);
     *     c.send("Blocks left: " + condition.size());
     * }
     * }</pre>
     *
     * @param index zero-based block index
     */
    void remove(int index);

    /**
     * Append a condition block to the end of this condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     condition.add(block);
     *     c.send("Result: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param block condition block to append
     */
    void add(IScriptConditionBlock block);

    /**
     * Get the condition block at the given zero-based index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *
     *     condition.add(factory.createExpressionConditionBlock());
     *
     *     var first = condition.get(0);
     *
     *     c.send("First block inverted: " + first.isNot());
     * }
     * }</pre>
     *
     * @param index zero-based block index
     * @return condition block at the given index
     */
    IScriptConditionBlock get(int index);

    /**
     * Replace the condition block at the given zero-based index with another
     * block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var first = factory.createExpressionConditionBlock();
     *     var second = factory.createExpressionConditionBlock();
     *
     *     first.setExpression("1 == 2");
     *     second.setExpression("1 == 1");
     *     condition.add(first);
     *     condition.set(0, second);
     *     c.send("Result: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param index zero-based block index
     * @param block replacement condition block
     */
    void set(int index, IScriptConditionBlock block);

    /**
     * Return whether this condition has no blocks. An empty condition evaluates
     * to the value returned by {@link #getDefaultValue()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *
     *     if (condition.isEmpty())
     *     {
     *         c.send("Condition is empty");
     *     }
     * }
     * }</pre>
     *
     * @return true if this condition has no blocks
     */
    boolean isEmpty();

    /**
     * Get the boolean result returned when this condition has no blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition(true);
     *
     *     c.send("Default value: " + condition.getDefaultValue());
     * }
     * }</pre>
     *
     * @return default result of an empty condition
     */
    boolean getDefaultValue();

    /**
     * Set the boolean result returned when this condition has no blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *
     *     condition.setDefaultValue(true);
     *     c.send("Empty condition result: " + condition.test());
     * }
     * }</pre>
     *
     * @param value default result for an empty condition
     */
    void setDefaultValue(boolean value);

    /**
     * Get the number of condition blocks in this condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *
     *     c.send("Condition size: " + condition.size());
     * }
     * }</pre>
     *
     * @return number of blocks
     */
    int size();

    /**
     * Remove all blocks from this condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *
     *     condition.add(factory.createExpressionConditionBlock());
     *     condition.clear();
     *     c.send("Blocks after clear: " + condition.size());
     * }
     * }</pre>
     */
    void clear();

    /**
     * Append a block joined to the previous block using AND and return this
     * condition for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     condition.addAnd(block);
     *     c.send("Result: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param block condition block to append with AND
     * @return this condition
     */
    IScriptCondition addAnd(IScriptConditionBlock block);

    /**
     * Append a block joined to the previous block using OR and return this
     * condition for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var first = factory.createExpressionConditionBlock();
     *     var second = factory.createExpressionConditionBlock();
     *
     *     first.setExpression("1 == 2");
     *     second.setExpression("1 == 1");
     *     condition.add(first);
     *     condition.addOr(second);
     *     c.send("Result: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param block condition block to append with OR
     * @return this condition
     */
    IScriptCondition addOr(IScriptConditionBlock block);

    /**
     * Create a deep copy of this condition. Later modifications to either
     * condition do not affect the other.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     condition.add(block);
     *
     *     var copy = condition.copy();
     *
     *     condition.clear();
     *     c.send("Original: " + condition.test() + ", copy: " + copy.test());
     * }
     * }</pre>
     *
     * @return independent copy of this condition
     */
    IScriptCondition copy();

    /**
     * Evaluate this condition using the given script event as context, so
     * blocks can access the event's subject, object, world and states.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var condition = factory.createCondition();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     condition.add(block);
     *     c.send("Condition passed: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param event script event used as evaluation context
     * @return true if the condition passes
     */
    boolean test(IScriptEvent event);

    /**
     * Evaluate this condition without an event context, using the default
     * server context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition(true);
     *
     *     c.send("Condition passed: " + condition.test());
     * }
     * }</pre>
     *
     * @return true if the condition passes
     */
    boolean test();

    /**
     * Serialize this condition into an NBT compound that can be restored with
     * {@link #fromNBT(INBTCompound)} or
     * {@link IScriptConditionFactory#createCondition(INBTCompound)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition(true);
     *     var tag = condition.toNBT();
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @return serialized condition as an NBT compound
     */
    INBTCompound toNBT();

    /**
     * Load this condition's state (default value and blocks) from an NBT
     * compound previously produced by {@link #toNBT()}. Passing {@code null}
     * does nothing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var original = factory.createCondition(true);
     *     var tag = original.toNBT();
     *     var restored = factory.createCondition();
     *
     *     restored.fromNBT(tag);
     *     c.send("Restored condition: " + restored.test());
     * }
     * }</pre>
     *
     * @param tag NBT compound containing serialized condition state
     */
    void fromNBT(INBTCompound tag);
}
