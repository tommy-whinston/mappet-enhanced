package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.List;

/**
 * Script wrapper around one state of an NPC template.
 *
 * <p>Obtained from an NPC template with {@code npc.getState(id)}, for example
 * after looking it up via {@code mappet.getNpc("guard")}. It exposes the
 * state's name, morph, faction, editable properties and trigger, and can save
 * the owning template.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var npc = mappet.getNpc("guard");
 *
 *     if (npc === null)
 *     {
 *         c.send("NPC template 'guard' not found");
 *         return;
 *     }
 *
 *     var state = npc.getState("default");
 *
 *     if (state === null)
 *     {
 *         c.send("State 'default' not found");
 *         return;
 *     }
 *
 *     state.setStateName("Guard");
 *     state.setFaction("guards");
 *     state.edit("maxHealth", "40");
 *
 *     if (state.save())
 *     {
 *         c.send("Saved state " + state.getId() + " of template " + state.getTemplateId() + " (max HP 40)");
 *     }
 * }
 * }</pre>
 */
public interface IScriptNpcState
{
    /**
     * Get the ID of this state within its NPC template.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         if (state !== null)
     *         {
     *             c.send("State ID: " + state.getId());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return state ID
     */
    String getId();

    /**
     * Get the display name of this state. Returns an empty string when no name
     * is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         if (state !== null)
     *         {
     *             c.send("State name: " + state.getStateName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return state display name
     */
    String getStateName();

    /**
     * Set the display name of this state. Passing null sets it to an empty
     * string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         state.setStateName("Guard");
     *         npc.save();
     *     }
     * }
     * }</pre>
     *
     * @param name new display name
     */
    void setStateName(String name);

    /**
     * Get the ID of the NPC template that owns this state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         if (state !== null)
     *         {
     *             c.send("Template ID: " + state.getTemplateId());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return owning NPC template ID
     */
    String getTemplateId();

    /**
     * Get the morph assigned to this state, or null when the state has no
     * morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *         var morph = state.getMorph();
     *
     *         if (morph !== null)
     *         {
     *             c.send("State morph: " + morph);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return state morph, or null
     */
    AbstractMorph getMorph();

    /**
     * Set the morph displayed by this state. Passing null removes the morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         state.setMorph(mappet.createMorph('{Name:"blockbuster.fred"}'));
     *         npc.save();
     *     }
     * }
     * }</pre>
     *
     * @param morph morph to display, or null to remove it
     */
    void setMorph(AbstractMorph morph);

    /**
     * Get the faction ID assigned to this state, or an empty string when none
     * is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         c.send("Faction: " + state.getFaction());
     *     }
     * }
     * }</pre>
     *
     * @return faction ID
     */
    String getFaction();

    /**
     * Set the faction ID for this state. Passing null clears the faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         state.setFaction("guards");
     *         npc.save();
     *     }
     * }
     * }</pre>
     *
     * @param faction faction ID, or null to clear it
     */
    void setFaction(String faction);

    /**
     * Edits a single NPC state property via {@code NpcState.edit()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         if (state.edit("maxHealth", "40"))
     *         {
     *             npc.save();
     *             c.send("Updated max health");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param property state property name, for example {@code "maxHealth"}
     * @param value new property value as a string
     * @return true when the property was updated
     */
    boolean edit(String property, String value);

    /**
     * Get the list of trigger type names supported by an NPC state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *         var types = state.getTriggerTypes();
     *
     *         for (var i = 0; i < types.size(); i++)
     *         {
     *             c.send("Trigger type: " + types.get(i));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of trigger type names
     */
    List<String> getTriggerTypes();

    /**
     * Trigger types: initialize, interact, damaged, died, tick, target, collision, respawn.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *         var trigger = state.getTrigger("interact");
     *         var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *         block.setString("/say Hands off!");
     *         trigger.add(block);
     *         npc.save();
     *     }
     * }
     * }</pre>
     *
     * @param type trigger type name
     * @return trigger wrapper, or null when the type is unknown
     */
    IScriptTrigger getTrigger(String type);

    /**
     * Save the NPC template that owns this state. Returns true when the
     * template was saved successfully.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("guard");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.getState("default");
     *
     *         state.setFaction("guards");
     *
     *         if (state.save())
     *         {
     *             c.send("NPC template saved");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return true when the owning NPC template was saved
     */
    boolean save();
}
