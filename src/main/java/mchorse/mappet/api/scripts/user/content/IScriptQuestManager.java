package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

import java.util.List;

/**
 * Quest helpers built on top of entity states.
 */
public interface IScriptQuestManager
{
    IScriptQuest getQuest(IScriptEntity target, String questId);

    boolean start(IScriptEntity target, String questId);

    String getState(IScriptEntity target, String questId);

    boolean setState(IScriptEntity target, String questId, String state);

    boolean complete(IScriptEntity target, String questId);

    boolean fail(IScriptEntity target, String questId);

    boolean reset(IScriptEntity target, String questId);

    List<String> getActive(IScriptEntity target);

    double getProgress(IScriptEntity target, String questId, String objectiveId);

    double setProgress(IScriptEntity target, String questId, String objectiveId, double value);

    double addProgress(IScriptEntity target, String questId, String objectiveId, double amount);

    boolean completeObjective(IScriptEntity target, String questId, String objectiveId);

    boolean isObjectiveComplete(IScriptEntity target, String questId, String objectiveId);

    boolean isRewardClaimed(IScriptEntity target, String questId);

    boolean reward(IScriptEntity target, String questId);
}
