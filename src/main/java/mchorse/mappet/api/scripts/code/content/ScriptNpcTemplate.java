package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.user.content.IScriptNpcState;
import mchorse.mappet.api.scripts.user.content.IScriptNpcTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Script wrapper around an NPC template managed by {@code NpcManager}.
 */
public class ScriptNpcTemplate implements IScriptNpcTemplate
{
    private final String id;
    private final Npc npc;

    public ScriptNpcTemplate(String id, Npc npc)
    {
        this.id = id;
        this.npc = npc;
    }

    public Npc getNpc()
    {
        return this.npc;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public List<String> getStateIds()
    {
        List<String> ids = new ArrayList<String>(this.npc.states.keySet());

        Collections.sort(ids);

        return ids;
    }

    @Override
    public IScriptNpcState getState(String id)
    {
        NpcState state = id == null ? null : this.npc.states.get(id);

        return state == null ? null : new ScriptNpcState(this, id, state);
    }

    @Override
    public IScriptNpcState createState(String id)
    {
        if (id == null || id.trim().isEmpty() || this.npc.states.containsKey(id))
        {
            return null;
        }

        NpcState state = new NpcState();

        this.npc.states.put(id, state);

        return new ScriptNpcState(this, id, state);
    }

    @Override
    public boolean removeState(String id)
    {
        return id != null && this.npc.states.remove(id) != null;
    }

    @Override
    public boolean save()
    {
        if (Mappet.npcs == null || this.id == null)
        {
            return false;
        }

        this.npc.setId(this.id);

        return Mappet.npcs.save(this.id, this.npc);
    }

    @Override
    public boolean delete()
    {
        return Mappet.npcs != null && this.id != null && Mappet.npcs.delete(this.id);
    }
}
