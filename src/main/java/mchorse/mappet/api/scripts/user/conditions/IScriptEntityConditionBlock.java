package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around an entity property condition block.
 *
 * <p>Checks an entity property such as health or XP level against a value.
 * Create one with
 * {@code mappet.getConditionFactory().createEntityConditionBlock()} and add it
 * to an {@code IScriptCondition} to evaluate it.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createEntityConditionBlock();
 *     var condition = factory.createCondition();
 *
 *     block.setTarget("subject");
 *     block.setId("hp");
 *     block.setComparison("less");
 *     block.setValue(10);
 *     condition.add(block);
 *
 *     c.send("Subject is low on health: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptEntityConditionBlock extends IScriptPropertyConditionBlock
{
}
