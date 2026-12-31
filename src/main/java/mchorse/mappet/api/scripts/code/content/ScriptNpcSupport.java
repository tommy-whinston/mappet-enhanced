package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.entities.EntityNpc;

/**
 * Helpers used by {@code ScriptNpc} hooks for faction and state switching.
 */
public final class ScriptNpcSupport
{
    private ScriptNpcSupport()
    {}

    /**
     * Changes the faction of a live NPC, updating its state and broadcasting
     * {@code PacketNpcStateChange}.
     */
    public static boolean setFaction(IScriptNpc npc, String faction)
    {
        if (npc == null || npc.getMappetNpc() == null)
        {
            return false;
        }

        EntityNpc entity = npc.getMappetNpc();
        NpcState state = entity.getState();

        state.faction.set(faction == null ? "" : faction);
        entity.setState(state, true);

        return true;
    }

    /**
     * Switches a live NPC to a template state without falling back to
     * {@code default}. Returns false when the state does not exist.
     */
    public static boolean setState(IScriptNpc npc, String stateId)
    {
        if (npc == null || npc.getMappetNpc() == null || stateId == null)
        {
            return false;
        }

        EntityNpc entity = npc.getMappetNpc();
        String npcId = entity.getNpcId();

        if (npcId == null || npcId.isEmpty() || Mappet.npcs == null)
        {
            return false;
        }

        Npc template = Mappet.npcs.load(npcId);

        if (template == null)
        {
            return false;
        }

        NpcState state = template.states.get(stateId);

        if (state == null)
        {
            return false;
        }

        entity.setNpc(template, state);
        entity.setStringInData("StateName", stateId);
        entity.sendNpcStateChangePacket();

        return true;
    }
}
