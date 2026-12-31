package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Typed script wrapper around a custom item definition from
 * {@code config/mappet/items}.
 */
public interface IScriptCustomItem
{
    /** Config definition id (file name without extension). */
    String getId();

    /** Stable registry slug assigned to the definition. */
    String getRegistryId();

    /** Full item registry id, e.g. {@code mappet:custom_item/foo} or {@code ns:foo}. */
    String getItemId();

    /** Human-readable item name. */
    String getName();

    /** Names of all item state properties declared by the definition. */
    List<String> getStateProperties();

    /** Creates one item stack of this custom item. */
    IScriptItemStack createStack();

    /** Creates an item stack with the given count. */
    IScriptItemStack createStack(int count);

    /** Whether the item is currently registered in Minecraft's item registry. */
    boolean isRegistered();

    /** Supported trigger type names for {@link #getTrigger(String)}. */
    List<String> getTriggerTypes();

    /** Returns the trigger for the given type (use, crafted, held_tick, ...), or null. */
    IScriptTrigger getTrigger(String type);

    /** Tags this item belongs to. */
    List<String> getTags();

    void setTags(List<String> tags);

    void addTag(String tag);

    /** Persists the definition and synchronizes clients/live item settings. */
    boolean save();

    /** Deletes the definition and removes it from the live manager. */
    boolean delete();
}
