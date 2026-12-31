package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

/**
 * Factory for creating script condition objects and condition blocks.
 *
 * <p>Available through {@code mappet.getConditionFactory()}. Each factory
 * method either creates a fresh empty wrapper or wraps an existing underlying
 * Mappet condition object.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var condition = factory.createCondition();
 *     var expression = factory.createExpressionConditionBlock();
 *     var stateBlock = factory.createStateConditionBlock();
 *     var timeBlock = factory.createWorldTimeConditionBlock();
 *
 *     expression.setExpression("1 + 1 == 2");
 *     stateBlock.setTarget("subject");
 *     stateBlock.setId("quest_stage");
 *     stateBlock.setComparison("greater");
 *     stateBlock.setValue(0);
 *     timeBlock.setTime("range");
 *     timeBlock.setMin(0);
 *     timeBlock.setMax(12000);
 *
 *     condition.add(expression);
 *     condition.add(stateBlock);
 *     condition.add(timeBlock);
 *
 *     c.send("Condition blocks: " + condition.size() + ", result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptConditionFactory
{
    /**
     * Create a new empty checker in {@code "condition"} mode with default value
     * {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     c.send("Checker mode: " + checker.getMode() + ", default: " + checker.getDefaultValue());
     * }
     * }</pre>
     *
     * @return new empty checker
     */
    IScriptChecker createChecker();

    /**
     * Wrap an existing underlying {@link Checker} instance. When {@code null}
     * is passed, an empty checker is created instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Checker = Java.type("mchorse.mappet.api.conditions.Checker");
     *     var raw = new Checker(true);
     *     var checker = mappet.getConditionFactory().createChecker(raw);
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param checker underlying checker to wrap
     * @return checker wrapping the given instance
     */
    IScriptChecker createChecker(Checker checker);

    /**
     * Create a new empty checker whose default value is returned when the
     * checker has no expression or condition blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker(true);
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     c.send("Result: " + checker.check(c));
     * }
     * }</pre>
     *
     * @param defaultValue result returned when the checker is empty
     * @return new empty checker with the given default value
     */
    IScriptChecker createChecker(boolean defaultValue);

    /**
     * Create a new empty condition with default value {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition();
     *
     *     c.send("Condition is empty: " + condition.isEmpty());
     * }
     * }</pre>
     *
     * @return new empty condition
     */
    IScriptCondition createCondition();

    /**
     * Create a new empty condition with the given default result.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var condition = mappet.getConditionFactory().createCondition(true);
     *
     *     c.send("Empty condition result: " + condition.test());
     * }
     * }</pre>
     *
     * @param defaultValue result returned when the condition has no blocks
     * @return new empty condition with the given default value
     */
    IScriptCondition createCondition(boolean defaultValue);

    /**
     * Wrap an existing underlying {@link Condition} instance. When {@code null}
     * is passed, an empty condition with default value {@code false} is
     * created instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Condition = Java.type("mchorse.mappet.api.conditions.Condition");
     *     var raw = new Condition(true);
     *     var condition = mappet.getConditionFactory().createCondition(raw);
     *
     *     c.send("Condition result: " + condition.test());
     * }
     * }</pre>
     *
     * @param condition underlying condition to wrap
     * @return condition wrapping the given instance
     */
    IScriptCondition createCondition(Condition condition);

    /**
     * Create a condition from an NBT compound produced by {@link IScriptCondition#toNBT()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var original = factory.createCondition(true);
     *     var serialized = original.toNBT();
     *     var copy = factory.createCondition(serialized);
     *
     *     c.send("Restored condition result: " + copy.test());
     * }
     * }</pre>
     *
     * @param nbt serialized condition compound
     * @return restored condition
     */
    IScriptCondition createCondition(INBTCompound nbt);

    /**
     * Create a new empty nested condition block that holds another condition.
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
     * @return new condition condition block
     */
    IScriptConditionConditionBlock createConditionConditionBlock();

    /**
     * Wrap an existing underlying {@link ConditionConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.ConditionConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createConditionConditionBlock(raw);
     *
     *     block.getScriptCondition().setDefaultValue(true);
     *     c.send("Nested default: " + block.getScriptCondition().getDefaultValue());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return condition block wrapping the given instance
     */
    IScriptConditionConditionBlock createConditionConditionBlock(ConditionConditionBlock block);

    /**
     * Create a new empty expression condition block. Set its JavaScript/Mappet
     * expression with {@link IScriptExpressionConditionBlock#setExpression(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Result: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new expression condition block
     */
    IScriptExpressionConditionBlock createExpressionConditionBlock();

    /**
     * Wrap an existing underlying {@link ExpressionConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock(raw);
     *
     *     block.setExpression("1 + 1 == 2");
     *     c.send("Expression: " + block.getExpression());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return expression condition block wrapping the given instance
     */
    IScriptExpressionConditionBlock createExpressionConditionBlock(ExpressionConditionBlock block);

    /**
     * Create a new empty item condition block that checks a player's held,
     * equipped or inventory items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createItemConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setItemStack(mappet.createItem("minecraft:diamond"));
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Holds diamond: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new item condition block
     */
    IScriptItemConditionBlock createItemConditionBlock();

    /**
     * Wrap an existing underlying {@link ItemConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.ItemConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createItemConditionBlock(raw);
     *
     *     block.setItemStack(mappet.createItem("minecraft:diamond"));
     *     c.send("Item condition ready");
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return item condition block wrapping the given instance
     */
    IScriptItemConditionBlock createItemConditionBlock(ItemConditionBlock block);

    /**
     * Create a new empty morph condition block that compares an entity's morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createMorphConditionBlock();
     *
     *     block.setTarget("player");
     *     block.setMorph(mappet.createMorph("{Name:\"blockbuster.steve\"}"));
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Morph check: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new morph condition block
     */
    IScriptMorphConditionBlock createMorphConditionBlock();

    /**
     * Wrap an existing underlying {@link MorphConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.MorphConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createMorphConditionBlock(raw);
     *
     *     block.setOnlyName(true);
     *     c.send("Only name: " + block.isOnlyName());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return morph condition block wrapping the given instance
     */
    IScriptMorphConditionBlock createMorphConditionBlock(MorphConditionBlock block);

    /**
     * Create a new world time condition block. Its default check is
     * {@code "DAY"}; set {@code "NIGHT"} or {@code "RANGE"} with
     * {@link IScriptWorldTimeConditionBlock#setTime(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createWorldTimeConditionBlock();
     *
     *     block.setTime("range");
     *     block.setMin(0);
     *     block.setMax(12000);
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Daytime: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new world time condition block
     */
    IScriptWorldTimeConditionBlock createWorldTimeConditionBlock();

    /**
     * Wrap an existing underlying {@link WorldTimeConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock(raw);
     *
     *     block.setTime("night");
     *     c.send("Time check: " + block.getTime());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return world time condition block wrapping the given instance
     */
    IScriptWorldTimeConditionBlock createWorldTimeConditionBlock(WorldTimeConditionBlock block);

    /**
     * Create a new empty state condition block that compares a state value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createStateConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setId("quest_stage");
     *     block.setComparison("greater");
     *     block.setValue(1);
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Quest check: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new state condition block
     */
    IScriptStateConditionBlock createStateConditionBlock();

    /**
     * Wrap an existing underlying {@link StateConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.StateConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createStateConditionBlock(raw);
     *
     *     block.setTarget("subject");
     *     block.setId("quest_stage");
     *     c.send("State ID: " + block.getId());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return state condition block wrapping the given instance
     */
    IScriptStateConditionBlock createStateConditionBlock(StateConditionBlock block);

    /**
     * Create a new empty faction condition block that checks faction score or
     * attitude.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createFactionConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setId("guards");
     *     block.setFactionCheck("friendly");
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Friendly with guards: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new faction condition block
     */
    IScriptFactionConditionBlock createFactionConditionBlock();

    /**
     * Wrap an existing underlying {@link FactionConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.FactionConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createFactionConditionBlock(raw);
     *
     *     block.setId("guards");
     *     block.setFactionCheck("score");
     *     c.send("Faction check: " + block.getFactionCheck());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return faction condition block wrapping the given instance
     */
    IScriptFactionConditionBlock createFactionConditionBlock(FactionConditionBlock block);

    /**
     * Create a new empty entity property condition block (for example to check
     * {@code "hp"} or {@code "xp_level"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createEntityConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setId("hp");
     *     block.setComparison("less");
     *     block.setValue(10);
     *
     *     var condition = factory.createCondition();
     *
     *     condition.add(block);
     *     c.send("Low health: " + condition.test(c));
     * }
     * }</pre>
     *
     * @return new entity condition block
     */
    IScriptEntityConditionBlock createEntityConditionBlock();

    /**
     * Wrap an existing underlying {@link EntityConditionBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.EntityConditionBlock");
     *     var raw = new Raw();
     *     var block = mappet.getConditionFactory().createEntityConditionBlock(raw);
     *
     *     block.setTarget("subject");
     *     block.setId("hp");
     *     c.send("Entity property: " + block.getId());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return entity condition block wrapping the given instance
     */
    IScriptEntityConditionBlock createEntityConditionBlock(EntityConditionBlock block);

    /**
     * Create a condition block by registered type ID (e.g. "state", "expression", "item").
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createConditionBlock("expression");
     *
     *     if (block !== null)
     *     {
     *         block.setNot(true);
     *         c.send("Created block: " + block.getConditionBlock());
     *     }
     * }
     * }</pre>
     *
     * @param type registered condition block type ID
     * @return created condition block, or {@code null} when the type is unknown
     */
    IScriptConditionBlock createConditionBlock(String type);

    /**
     * Wrap an existing underlying condition block instance into its matching
     * script wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var Raw = Java.type("mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock");
     *     var raw = new Raw();
     *     var block = factory.createConditionBlock(raw);
     *
     *     block.setNot(true);
     *     c.send("Wrapped block: " + block.getConditionBlock());
     * }
     * }</pre>
     *
     * @param block underlying condition block to wrap
     * @return script wrapper around the given block
     */
    IScriptConditionBlock createConditionBlock(AbstractConditionBlock block);
}
