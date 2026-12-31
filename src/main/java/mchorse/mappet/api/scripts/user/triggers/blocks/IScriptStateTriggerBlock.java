package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a state trigger block that changes a state when the
 * trigger fires. Such blocks can be created with
 * {@code mappet.getTriggerFactory().createStateTriggerBlock()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createStateTriggerBlock();
 *
 *     block.setTarget("selector");
 *     block.setSelector("@p[distance=..10]");
 *     block.setString("coins");
 *     block.setMode("add");
 *     block.setValue(25);
 *     trigger.add(block);
 *
 *     c.send("Target: " + block.getTarget() + ", selector: " + block.getSelector());
 *     c.send("State: " + block.getString() + " " + block.getMode() + " " + block.getValue());
 * }
 * }</pre>
 */
public interface IScriptStateTriggerBlock extends IScriptStringTriggerBlock
{
    /**
     * Get the target mode of this state trigger block, for example
     * {@code "GLOBAL"}, {@code "SUBJECT"}, {@code "OBJECT"}, {@code "SELECTOR"},
     * {@code "PLAYER"} or {@code "NPC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setTarget("subject");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @return target mode name
     */
    String getTarget();

    /**
     * Set the target mode of this state trigger block (case-insensitive), for
     * example {@code "subject"}, {@code "selector"} or {@code "global"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..5]");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param target target mode name
     */
    void setTarget(String target);

    /**
     * Get entity selector used in "selector" target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@a[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @return entity selector string
     */
    String getSelector();

    /**
     * Set entity selector used in "selector" target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@a[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @param selector entity selector string
     */
    void setSelector(String selector);

    /**
     * Get the value applied to the state by this trigger block. Depending on the
     * block's mode and configuration, it can be a number, boolean, string, list
     * or object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setString("coins");
     *     block.setMode("set");
     *     block.setValue(100);
     *     c.send("State value: " + block.getValue());
     * }
     * }</pre>
     *
     * @return value applied to the state
     */
    Object getValue();

    /**
     * Set the value applied to the state by this trigger block. Numbers,
     * booleans, strings, lists and objects are supported; how the value is used
     * depends on the block's mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setString("coins");
     *     block.setMode("add");
     *     block.setValue(10);
     *     c.send("State value: " + block.getValue());
     * }
     * }</pre>
     *
     * @param value value to apply to the state
     */
    void setValue(Object value);

    /**
     * Get the operation mode of this state trigger block: {@code "ADD"},
     * {@code "SET"}, {@code "REMOVE"}, {@code "APPEND"} or
     * {@code "REMOVE_ELEMENT"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setMode("add");
     *     c.send("State mode: " + block.getMode());
     * }
     * }</pre>
     *
     * @return state operation mode name
     */
    String getMode();

    /**
     * Set the operation mode of this state trigger block (case-insensitive).
     * {@code "add"} adds to a numeric state, {@code "set"} replaces it,
     * {@code "remove"} resets matching states, {@code "append"} appends values
     * to an array state, and {@code "remove_element"} removes matching values
     * from an array state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createStateTriggerBlock();
     *
     *     block.setString("coins");
     *     block.setMode("add");
     *     block.setValue(10);
     *     trigger.add(block);
     *     trigger.trigger(c);
     * }
     * }</pre>
     *
     * @param mode state operation mode name
     */
    void setMode(String mode);
}
