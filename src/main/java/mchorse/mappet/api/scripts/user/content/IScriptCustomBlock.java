package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;
import java.util.Map;

/**
 * Typed script wrapper around a custom block definition from
 * {@code config/mappet/blocks}.
 *
 * <p>Obtained with {@code mappet.getCustomBlock(id)}. It exposes the block's
 * identifiers, state properties, triggers and tags, and can build block states
 * for placing with the world API. Changes to tags must be persisted with
 * {@link #save()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getCustomBlock("demo_lamp");
 *
 *     if (block === null)
 *     {
 *         return;
 *     }
 *
 *     var state = block.createState({lit: true, color: "green"});
 *
 *     block.addTag("interactive");
 *     c.getWorld().setBlock(state, 10, 64, 10);
 *
 *     if (block.save())
 *     {
 *         c.send("Placed " + block.getName() + " (" + block.getBlockId() + "), form: " + block.getForm());
 *     }
 * }
 * }</pre>
 */
public interface IScriptCustomBlock
{
    /**
     * Config definition id (file name without extension).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Definition ID: " + block.getId());
     *     }
     * }
     * }</pre>
     *
     * @return config definition ID
     */
    String getId();

    /**
     * Stable registry slug assigned to the definition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Registry ID: " + block.getRegistryId());
     *     }
     * }
     * }</pre>
     *
     * @return registry slug of the custom block
     */
    String getRegistryId();

    /**
     * Full block registry id, e.g. {@code mappet:custom/demo} or {@code ns:demo}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Block ID: " + block.getBlockId());
     *     }
     * }
     * }</pre>
     *
     * @return full block registry ID
     */
    String getBlockId();

    /**
     * Full block item registry id.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Item ID: " + block.getItemId());
     *     }
     * }
     * }</pre>
     *
     * @return full item registry ID
     */
    String getItemId();

    /**
     * Human-readable block name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Block name: " + block.getName());
     *     }
     * }
     * }</pre>
     *
     * @return display name of the block
     */
    String getName();

    /**
     * Block form: full, stairs, slab, door, etc.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Block form: " + block.getForm());
     *     }
     * }
     * }</pre>
     *
     * @return block form name
     */
    String getForm();

    /**
     * Names of all state properties declared by the definition and block state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         for each (var property in block.getStateProperties())
     *         {
     *             c.send("Property: " + property);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of state property names
     */
    List<String> getStateProperties();

    /**
     * Default block state, or an air state when the block is not registered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         var state = block.getDefaultState();
     *
     *         c.send("Default state: " + state.getBlockId());
     *     }
     * }
     * }</pre>
     *
     * @return default block state of this definition
     */
    IScriptBlockState getDefaultState();

    /**
     * Builds a block state from the default state with the given properties applied.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         var state = block.createState({lit: true, color: "green"});
     *
     *         c.getWorld().setBlock(state, 10, 64, 10);
     *     }
     * }
     * }</pre>
     *
     * @param states map of property names to values
     * @return block state with the given properties applied
     */
    IScriptBlockState createState(Map<String, Object> states);

    /**
     * Builds a block state by parsing properties from a string like {@code facing=east,lit=true}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         var state = block.createState("lit=true,color=green");
     *
     *         c.getWorld().setBlock(state, 10, 64, 10);
     *     }
     * }
     * }</pre>
     *
     * @param properties comma-separated {@code property=value} pairs
     * @return block state with the given properties applied
     */
    IScriptBlockState createState(String properties);

    /**
     * Whether the block is currently registered in Minecraft's block registry.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send("Registered: " + block.isRegistered());
     *     }
     * }
     * }</pre>
     *
     * @return true if the custom block is registered
     */
    boolean isRegistered();

    /**
     * Supported trigger type names for {@link #getTrigger(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         for each (var type in block.getTriggerTypes())
     *         {
     *             c.send("Trigger type: " + type);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of supported trigger type names
     */
    List<String> getTriggerTypes();

    /**
     * Returns the trigger for the given type (place, break, interact, ...), or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         var trigger = block.getTrigger("interact");
     *
     *         if (trigger !== null)
     *         {
     *             c.send("Interact trigger blocks: " + trigger.size());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param type trigger type name, for example {@code "interact"}
     * @return matching trigger, or {@code null} when unknown or absent
     */
    IScriptTrigger getTrigger(String type);

    /**
     * Tags this block belongs to.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         for each (var tag in block.getTags())
     *         {
     *             c.send("Tag: " + tag);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of block tags
     */
    List<String> getTags();

    /**
     * Replace all tags of this custom block definition with the given list of
     * tags. Changes are stored in memory until {@link #save()} is called.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         block.setTags(["building", "lamp"]);
     *         block.save();
     *     }
     * }
     * }</pre>
     *
     * @param tags new tags for this block
     */
    void setTags(List<String> tags);

    /**
     * Add a tag to this custom block definition. Null, empty and duplicate tags
     * are ignored. Changes are stored in memory until {@link #save()} is called.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         block.addTag("interactive");
     *         block.save();
     *     }
     * }
     * }</pre>
     *
     * @param tag tag to add
     */
    void addTag(String tag);

    /**
     * Persists the definition and synchronizes clients/live block schema.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         block.addTag("interactive");
     *
     *         if (block.save())
     *         {
     *             c.send("Custom block saved");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return true if the definition was saved
     */
    boolean save();

    /**
     * Deletes the definition and removes it from the live manager.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null && block.delete())
     *     {
     *         c.send("Custom block deleted");
     *     }
     * }
     * }</pre>
     *
     * @return true if the definition was deleted
     */
    boolean delete();
}
