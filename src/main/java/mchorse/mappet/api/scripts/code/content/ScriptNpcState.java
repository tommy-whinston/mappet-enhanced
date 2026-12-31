package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.content.IScriptNpcState;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Script wrapper around one NPC template state.
 */
public class ScriptNpcState implements IScriptNpcState
{
    public static final List<String> TRIGGER_TYPES = Collections.unmodifiableList(Arrays.asList(
        "initialize", "interact", "damaged", "died", "tick", "target", "collision", "respawn"
    ));

    private final ScriptNpcTemplate template;
    private final String id;
    private final NpcState state;

    public ScriptNpcState(ScriptNpcTemplate template, String id, NpcState state)
    {
        this.template = template;
        this.id = id;
        this.state = state;
    }

    public NpcState getState()
    {
        return this.state;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public String getStateName()
    {
        return this.state.stateName.get() == null ? "" : this.state.stateName.get();
    }

    @Override
    public void setStateName(String name)
    {
        this.state.stateName.set(name == null ? "" : name);
    }

    @Override
    public String getTemplateId()
    {
        return this.template.getId();
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.state.morph;
    }

    @Override
    public void setMorph(AbstractMorph morph)
    {
        this.state.morph = morph;
    }

    @Override
    public String getFaction()
    {
        return this.state.faction.get() == null ? "" : this.state.faction.get();
    }

    @Override
    public void setFaction(String faction)
    {
        this.state.faction.set(faction == null ? "" : faction);
    }

    @Override
    public boolean edit(String property, String value)
    {
        if (property == null || value == null)
        {
            return false;
        }

        try
        {
            return this.state.edit(property, value);
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private static Trigger getTrigger(NpcState state, String type)
    {
        if (state == null || type == null)
        {
            return null;
        }

        return switch (type.trim().toLowerCase(Locale.ROOT))
        {
            case "initialize", "init" -> state.triggerInitialize;
            case "interact", "interaction" -> state.triggerInteract;
            case "damaged", "damage" -> state.triggerDamaged;
            case "died", "death", "die" -> state.triggerDied;
            case "tick" -> state.triggerTick;
            case "target" -> state.triggerTarget;
            case "collision", "entity_collision" -> state.triggerEntityCollision;
            case "respawn" -> state.triggerRespawn;
            default -> null;
        };
    }

    @Override
    public List<String> getTriggerTypes()
    {
        return new ArrayList<String>(TRIGGER_TYPES);
    }

    @Override
    public IScriptTrigger getTrigger(String type)
    {
        Trigger trigger = getTrigger(this.state, type);

        return trigger == null ? null : new ScriptTrigger(trigger);
    }

    @Override
    public boolean save()
    {
        return this.template.save();
    }
}
