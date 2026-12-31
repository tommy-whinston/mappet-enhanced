package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.scripts.user.content.IScriptQuest;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

/**
 * Quest handle bound to one entity and quest id.
 */
public class ScriptQuest implements IScriptQuest
{
    private final ScriptQuestManager manager;
    private final IScriptEntity target;
    private final String questId;

    public ScriptQuest(ScriptQuestManager manager, IScriptEntity target, String questId)
    {
        this.manager = manager;
        this.target = target;
        this.questId = questId;
    }

    @Override
    public String getQuestId()
    {
        return this.questId;
    }

    @Override
    public boolean start()
    {
        return this.manager.start(this.target, this.questId);
    }

    @Override
    public String getState()
    {
        return this.manager.getState(this.target, this.questId);
    }

    @Override
    public boolean setState(String state)
    {
        return this.manager.setState(this.target, this.questId, state);
    }

    @Override
    public boolean complete()
    {
        return this.manager.complete(this.target, this.questId);
    }

    @Override
    public boolean fail()
    {
        return this.manager.fail(this.target, this.questId);
    }

    @Override
    public boolean reset()
    {
        return this.manager.reset(this.target, this.questId);
    }

    @Override
    public double getProgress(String objectiveId)
    {
        return this.manager.getProgress(this.target, this.questId, objectiveId);
    }

    @Override
    public double setProgress(String objectiveId, double value)
    {
        return this.manager.setProgress(this.target, this.questId, objectiveId, value);
    }

    @Override
    public double addProgress(String objectiveId, double amount)
    {
        return this.manager.addProgress(this.target, this.questId, objectiveId, amount);
    }

    @Override
    public boolean completeObjective(String objectiveId)
    {
        return this.manager.completeObjective(this.target, this.questId, objectiveId);
    }

    @Override
    public boolean isObjectiveComplete(String objectiveId)
    {
        return this.manager.isObjectiveComplete(this.target, this.questId, objectiveId);
    }

    @Override
    public boolean isRewardClaimed()
    {
        return this.manager.isRewardClaimed(this.target, this.questId);
    }

    @Override
    public boolean reward()
    {
        return this.manager.reward(this.target, this.questId);
    }
}
