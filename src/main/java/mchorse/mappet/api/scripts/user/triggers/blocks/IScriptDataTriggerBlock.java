package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a data trigger block that stores custom data in
 * addition to its string value.
 *
 * <p>When such a trigger block executes, its custom data string is parsed and
 * merged into the event context, so scripts executed by the trigger can read
 * those values through {@code c.getValue(...)}. Obtain one through
 * {@code mappet.getTriggerFactory().createScriptTriggerBlock()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createScriptTriggerBlock();
 *
 *     block.setString("example.js");
 *     block.setFunction("onTrigger");
 *     block.setData('{message:"Hello from trigger!", reward:50}');
 *     trigger.add(block);
 *
 *     c.send("Trigger data: " + block.getData());
 * }
 * }</pre>
 */
public interface IScriptDataTriggerBlock extends IScriptStringTriggerBlock
{
    /**
     * Get the custom data string stored in this trigger block.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *        block.setData('{message:"Hello from trigger!"}');
     *
     *        c.send("Data: " + block.getData());
     *    }
     * }</pre>
     *
     * @return custom data string
     */
    String getData();

    /**
     * Set the custom data string that will be parsed and merged into the event
     * context when this trigger block executes.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *        block.setFunction("onTrigger");
     *        block.setData('{message:"Hello from trigger!"}');
     *    }
     * }</pre>
     *
     * @param data custom data string in NBT-like syntax, for example {@code {message:"Hello"}}
     */
    void setData(String data);
}
