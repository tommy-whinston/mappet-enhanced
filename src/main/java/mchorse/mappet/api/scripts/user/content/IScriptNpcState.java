package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.List;

/**
 * Script wrapper around one state of an NPC template.
 */
public interface IScriptNpcState
{
    String getId();

    String getStateName();

    void setStateName(String name);

    String getTemplateId();

    AbstractMorph getMorph();

    void setMorph(AbstractMorph morph);

    String getFaction();

    void setFaction(String faction);

    /** Edits a single NPC state property via {@code NpcState.edit()}. */
    boolean edit(String property, String value);

    List<String> getTriggerTypes();

    /** Trigger types: initialize, interact, damaged, died, tick, target, collision, respawn. */
    IScriptTrigger getTrigger(String type);

    boolean save();
}
