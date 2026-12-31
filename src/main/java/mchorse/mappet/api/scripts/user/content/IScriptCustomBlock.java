package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;
import java.util.Map;

/**
 * Typed script wrapper around a custom block definition from
 * {@code config/mappet/blocks}.
 */
public interface IScriptCustomBlock
{
    /** Config definition id (file name without extension). */
    String getId();

    /** Stable registry slug assigned to the definition. */
    String getRegistryId();

    /** Full block registry id, e.g. {@code mappet:custom/demo} or {@code ns:demo}. */
    String getBlockId();

    /** Full block item registry id. */
    String getItemId();

    /** Human-readable block name. */
    String getName();

    /** Block form: full, stairs, slab, door, etc. */
    String getForm();

    /** Names of all state properties declared by the definition and block state. */
    List<String> getStateProperties();

    /** Default block state, or an air state when the block is not registered. */
    IScriptBlockState getDefaultState();

    /** Builds a block state from the default state with the given properties applied. */
    IScriptBlockState createState(Map<String, Object> states);

    /** Builds a block state by parsing properties from a string like {@code facing=east,lit=true}. */
    IScriptBlockState createState(String properties);

    /** Whether the block is currently registered in Minecraft's block registry. */
    boolean isRegistered();

    /** Supported trigger type names for {@link #getTrigger(String)}. */
    List<String> getTriggerTypes();

    /** Returns the trigger for the given type (place, break, interact, ...), or null. */
    IScriptTrigger getTrigger(String type);

    /** Tags this block belongs to. */
    List<String> getTags();

    void setTags(List<String> tags);

    void addTag(String tag);

    /** Persists the definition and synchronizes clients/live block schema. */
    boolean save();

    /** Deletes the definition and removes it from the live manager. */
    boolean delete();
}
