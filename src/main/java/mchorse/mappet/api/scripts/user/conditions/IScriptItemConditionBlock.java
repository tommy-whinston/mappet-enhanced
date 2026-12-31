package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;

/**
 * Script wrapper around an item condition block that checks whether a target
 * player is holding, wearing or carrying a specific item stack. Obtain one
 * through {@code mappet.getConditionFactory().createItemConditionBlock()}.
 *
 * <p>Add the configured block to a condition with
 * {@code condition.add(block)} and test the condition against a script
 * event.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var condition = factory.createCondition();
 *     var block = factory.createItemConditionBlock();
 *
 *     block.setTarget("subject");
 *     block.setCheckType("inventory");
 *     block.setItemStack(mappet.createItem("minecraft:diamond", 5));
 *     condition.add(block);
 *
 *     c.send("Checking target " + block.getTarget() + " for 5 diamonds in " + block.getCheckType());
 *     c.send("Condition result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptItemConditionBlock extends IScriptTargetConditionBlock
{
    /**
     * Get the item stack compared by this condition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createItemConditionBlock();
     *
     *     block.setItemStack(mappet.createItem("minecraft:diamond", 1));
     *
     *     var stack = block.getItemStack();
     *
     *     c.send("Checking item: " + stack.getItem().getId() + " x " + stack.getCount());
     * }
     * }</pre>
     *
     * @return item stack compared by this condition
     */
    IScriptItemStack getItemStack();

    /**
     * Set the item stack compared by this condition. Passing {@code null}
     * stores an empty item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createItemConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setCheckType("inventory");
     *     block.setItemStack(mappet.createItem("minecraft:diamond", 5));
     *
     *     c.send("Condition ready");
     * }
     * }</pre>
     *
     * @param stack item stack to compare against
     */
    void setItemStack(IScriptItemStack stack);

    /**
     * Get the item check type in upper case: {@code "HELD"} (main or off
     * hand), {@code "EQUIPMENT"} (armor slots) or {@code "INVENTORY"} (main
     * inventory).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createItemConditionBlock();
     *
     *     block.setCheckType("inventory");
     *     c.send("Check type: " + block.getCheckType());
     * }
     * }</pre>
     *
     * @return uppercase item check type name
     */
    String getCheckType();

    /**
     * Set the item check type (case-insensitive): {@code "held"} checks main
     * and off hand, {@code "equipment"} checks armor slots and
     * {@code "inventory"} checks the main inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createItemConditionBlock();
     *
     *     block.setCheckType("held");
     *     block.setItemStack(mappet.createItem("minecraft:diamond_sword"));
     *     c.send("Check type: " + block.getCheckType());
     * }
     * }</pre>
     *
     * @param type item check type, {@code "held"}, {@code "equipment"} or
     *             {@code "inventory"}
     */
    void setCheckType(String type);
}
