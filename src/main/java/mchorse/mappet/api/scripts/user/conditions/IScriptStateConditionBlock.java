package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around a state condition block.
 *
 * <p>Created with
 * {@code mappet.getConditionFactory().createStateConditionBlock()}. The block
 * compares a state value of its target (for example {@code "subject"} or a
 * selector) against a value or expression, and also offers helpers for
 * inspecting array, object and string states.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createStateConditionBlock();
 *
 *     block.setTarget("subject");
 *     block.setId("inventory_items");
 *     block.setComparison("greater");
 *     block.setValue(0);
 *
 *     var condition = factory.createCondition();
 *
 *     condition.add(block);
 *     c.send("Inventory entries: " + block.size("inventory_items"));
 *     c.send("Condition result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptStateConditionBlock extends IScriptPropertyConditionBlock
{
    /**
     * Check whether the state with the given ID in the block's target states is
     * an array. Evaluated against the default server context and returns
     * {@code false} when the state is missing or not an array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     c.send("Is array state: " + block.isArray("inventory_items"));
     * }
     * }</pre>
     *
     * @param id state ID
     * @return true if the state is an array
     */
    boolean isArray(String id);

    /**
     * Check whether the state with the given ID in the block's target states is
     * an object. Evaluated against the default server context and returns
     * {@code false} when the state is missing or not an object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     c.send("Is object state: " + block.isObject("player_data"));
     * }
     * }</pre>
     *
     * @param id state ID
     * @return true if the state is an object
     */
    boolean isObject(String id);

    /**
     * Check whether an array or object state with the given ID contains the
     * given value. Evaluated against the default server context and returns
     * {@code false} when the state is missing or has another type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     c.send("Contains diamond: " + block.contains("inventory_items", "minecraft:diamond"));
     * }
     * }</pre>
     *
     * @param id state ID
     * @param value value to look for
     * @return true if the state contains the value
     */
    boolean contains(String id, Object value);

    /**
     * Get the length of a string state or the size of an array/object state
     * with the given ID, or {@code 0} when the state is missing or has another
     * type. Evaluated against the default server context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     c.send("Inventory size: " + block.size("inventory_items"));
     * }
     * }</pre>
     *
     * @param id state ID
     * @return length or size of the state, or 0
     */
    int size(String id);
}
