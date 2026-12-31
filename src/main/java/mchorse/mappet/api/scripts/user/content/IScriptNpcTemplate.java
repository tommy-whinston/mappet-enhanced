package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around an NPC template stored by {@code NpcManager}.
 */
public interface IScriptNpcTemplate
{
    /**
     * Get the ID of this NPC template.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("guard");
     *
     *        if (npc !== null)
     *        {
     *            c.send("NPC template ID: " + npc.getId());
     *        }
     *    }
     * }</pre>
     *
     * @return NPC template ID
     */
    String getId();

    /**
     * Get a sorted list of all state IDs defined in this NPC template.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("guard");
     *
     *        if (npc !== null)
     *        {
     *            var states = npc.getStateIds();
     *
     *            for (var i = 0; i < states.size(); i++)
     *            {
     *                c.send("State: " + states.get(i));
     *            }
     *        }
     *    }
     * }</pre>
     *
     * @return list of state IDs
     */
    List<String> getStateIds();

    /**
     * Get a state of this NPC template by its ID, or null if it doesn't exist.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("guard");
     *
     *        if (npc !== null)
     *        {
     *            var state = npc.getState("default");
     *
     *            if (state !== null)
     *            {
     *                c.send("Default state name: " + state.getStateName());
     *            }
     *        }
     *    }
     * }</pre>
     *
     * @param id state ID
     * @return state wrapper, or null when no state with this ID exists
     */
    IScriptNpcState getState(String id);

    /**
     * Create a new empty state with the given ID in this NPC template. Returns
     * null if the ID is blank or a state with this ID already exists. Call
     * {@link #save()} to persist the change.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.createNpc("merchant");
     *
     *        if (npc !== null)
     *        {
     *            var state = npc.createState("trade");
     *
     *            state.setMorph(mappet.createMorph('{Name:"blockbuster.fred"}'));
     *            npc.save();
     *        }
     *    }
     * }</pre>
     *
     * @param id ID of the new state
     * @return created state wrapper, or null if it could not be created
     */
    IScriptNpcState createState(String id);

    /**
     * Remove a state with the given ID from this NPC template. Call
     * {@link #save()} to persist the change.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("merchant");
     *
     *        if (npc !== null && npc.removeState("trade"))
     *        {
     *            npc.save();
     *            c.send("Removed trade state");
     *        }
     *    }
     * }</pre>
     *
     * @param id ID of the state to remove
     * @return true if the state existed and was removed
     */
    boolean removeState(String id);

    /**
     * Save this NPC template to Mappet's NPC manager so changes are persisted
     * to disk.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("guard");
     *
     *        if (npc !== null)
     *        {
     *            npc.getState("default").setFaction("guards");
     *
     *            if (npc.save())
     *            {
     *                c.send("NPC template saved");
     *            }
     *        }
     *    }
     * }</pre>
     *
     * @return true if the template was saved successfully
     */
    boolean save();

    /**
     * Delete this NPC template from Mappet's NPC manager and disk.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var npc = mappet.getNpc("merchant");
     *
     *        if (npc !== null && npc.delete())
     *        {
     *            c.send("NPC template deleted");
     *        }
     *    }
     * }</pre>
     *
     * @return true if the template was deleted
     */
    boolean delete();
}
