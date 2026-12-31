package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Typed script wrapper around a custom item definition from
 * {@code config/mappet/items}.
 *
 * <p>Obtain a definition with {@code mappet.getCustomItem(id)} or spawn a stack
 * directly with {@code mappet.createCustomItem(id)}. The wrapper exposes item
 * metadata, state properties, triggers and tags, and can create item stacks.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var item = mappet.getCustomItem("demo_sword");
 *
 *     if (item !== null)
 *     {
 *         c.send("Item: " + item.getName() + " (" + item.getItemId() + ")");
 *
 *         var stack = item.createStack(1);
 *
 *         if (!stack.isEmpty())
 *         {
 *             c.getSubject().giveItem(stack);
 *         }
 *
 *         item.addTag("legendary");
 *
 *         if (item.save())
 *         {
 *             c.send("Saved tags: " + item.getTags());
 *         }
 *     }
 * }
 * }</pre>
 */
public interface IScriptCustomItem
{
    /**
     * Config definition id (file name without extension).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Definition ID: " + item.getId());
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
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Registry ID: " + item.getRegistryId());
     *     }
     * }
     * }</pre>
     *
     * @return registry slug of the custom item
     */
    String getRegistryId();

    /**
     * Full item registry id, e.g. {@code mappet:custom_item/foo} or {@code ns:foo}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Item ID: " + item.getItemId());
     *     }
     * }
     * }</pre>
     *
     * @return full item registry ID
     */
    String getItemId();

    /**
     * Human-readable item name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Item name: " + item.getName());
     *     }
     * }
     * }</pre>
     *
     * @return display name of the item
     */
    String getName();

    /**
     * Names of all item state properties declared by the definition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         for each (var property in item.getStateProperties())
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
     * Creates one item stack of this custom item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         var stack = item.createStack();
     *
     *         if (!stack.isEmpty())
     *         {
     *             c.getSubject().setMainItem(stack);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return created item stack, or an empty stack when the item is not registered
     */
    IScriptItemStack createStack();

    /**
     * Creates an item stack with the given count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         var stack = item.createStack(16);
     *
     *         if (!stack.isEmpty())
     *         {
     *             c.getSubject().giveItem(stack);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param count item stack size, clamped between 1 and 64; non-positive values return an empty stack
     * @return created item stack
     */
    IScriptItemStack createStack(int count);

    /**
     * Whether the item is currently registered in Minecraft's item registry.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Registered: " + item.isRegistered());
     *     }
     * }
     * }</pre>
     *
     * @return true if the custom item is registered
     */
    boolean isRegistered();

    /**
     * Supported trigger type names for {@link #getTrigger(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         for each (var type in item.getTriggerTypes())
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
     * Returns the trigger for the given type (use, crafted, held_tick, ...), or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         var trigger = item.getTrigger("use");
     *
     *         if (trigger !== null)
     *         {
     *             c.send("Use trigger blocks: " + trigger.size());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param type trigger type name, for example {@code "use"}
     * @return matching trigger, or {@code null} when unknown or absent
     */
    IScriptTrigger getTrigger(String type);

    /**
     * Tags this item belongs to.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         for each (var tag in item.getTags())
     *         {
     *             c.send("Tag: " + tag);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of item tags
     */
    List<String> getTags();

    /**
     * Replace all tags of this custom item definition with the given list of
     * tags. Changes are stored in memory until {@link #save()} is called.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         item.setTags(["weapon", "rare"]);
     *         item.save();
     *     }
     * }
     * }</pre>
     *
     * @param tags new tags for this item
     */
    void setTags(List<String> tags);

    /**
     * Add a tag to this custom item definition. Null, empty and duplicate tags
     * are ignored. Changes are stored in memory until {@link #save()} is called.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         item.addTag("legendary");
     *         item.save();
     *     }
     * }
     * }</pre>
     *
     * @param tag tag to add
     */
    void addTag(String tag);

    /**
     * Persists the definition and synchronizes clients/live item settings.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         item.addTag("legendary");
     *
     *         if (item.save())
     *         {
     *             c.send("Custom item saved");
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
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null && item.delete())
     *     {
     *         c.send("Custom item deleted");
     *     }
     * }
     * }</pre>
     *
     * @return true if the definition was deleted
     */
    boolean delete();
}
