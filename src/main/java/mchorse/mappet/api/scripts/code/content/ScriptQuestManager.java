package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.integration.GlobalTriggers;
import mchorse.mappet.api.scripts.user.content.IScriptQuest;
import mchorse.mappet.api.scripts.user.content.IScriptQuestManager;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.states.States;
import mchorse.mappet.utils.EntityUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Quest progress helpers stored in entity states.
 */
public class ScriptQuestManager implements IScriptQuestManager
{
    public static final String PREFIX = "quests.";

    private static States states(IScriptEntity entity)
    {
        if (entity == null || entity.getMinecraftEntity() == null)
        {
            return null;
        }

        return EntityUtils.getStates(entity.getMinecraftEntity());
    }

    public static String stateKey(String questId)
    {
        return PREFIX + questId + ".state";
    }

    public static String objectiveKey(String questId, String objectiveId)
    {
        return PREFIX + questId + ".objectives." + objectiveId;
    }

    public static String objectiveCompleteKey(String questId, String objectiveId)
    {
        return objectiveKey(questId, objectiveId) + ".complete";
    }

    public static String rewardKey(String questId)
    {
        return PREFIX + questId + ".rewarded";
    }

    @Override
    public IScriptQuest getQuest(IScriptEntity target, String questId)
    {
        return new ScriptQuest(this, target, questId);
    }

    @Override
    public boolean start(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        states.setString(stateKey(questId), "active");
        GlobalTriggers.fireQuest(GlobalTriggers.QUEST_STARTED, questId, null, 0, target.getMinecraftEntity());

        return true;
    }

    @Override
    public String getState(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return "inactive";
        }

        String value = states.getString(stateKey(questId));

        return value == null || value.isEmpty() ? "inactive" : value;
    }

    @Override
    public boolean setState(IScriptEntity target, String questId, String state)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        states.setString(stateKey(questId), state == null ? "inactive" : state.trim().toLowerCase(Locale.ROOT));

        return true;
    }

    @Override
    public boolean complete(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        states.setString(stateKey(questId), "completed");
        GlobalTriggers.fireQuest(GlobalTriggers.QUEST_COMPLETED, questId, null, 100, target.getMinecraftEntity());

        return true;
    }

    @Override
    public boolean fail(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        states.setString(stateKey(questId), "failed");
        GlobalTriggers.fireQuest(GlobalTriggers.QUEST_FAILED, questId, null, 0, target.getMinecraftEntity());

        return true;
    }

    @Override
    public boolean reset(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        states.resetMasked(PREFIX + questId + ".*");

        return true;
    }

    @Override
    public List<String> getActive(IScriptEntity target)
    {
        List<String> result = new ArrayList<String>();
        States states = states(target);

        if (states == null)
        {
            return result;
        }

        for (String key : states.keysMasked(PREFIX + "*.state"))
        {
            if (!key.startsWith(PREFIX) || !key.endsWith(".state"))
            {
                continue;
            }

            if ("active".equals(states.getString(key)))
            {
                String questId = key.substring(PREFIX.length(), key.length() - ".state".length());

                if (!questId.isEmpty() && !result.contains(questId))
                {
                    result.add(questId);
                }
            }
        }

        return result;
    }

    @Override
    public double getProgress(IScriptEntity target, String questId, String objectiveId)
    {
        States states = states(target);

        if (states == null || questId == null || objectiveId == null)
        {
            return 0D;
        }

        return states.getNumber(objectiveKey(questId, objectiveId));
    }

    @Override
    public double setProgress(IScriptEntity target, String questId, String objectiveId, double value)
    {
        States states = states(target);

        if (states == null || questId == null || objectiveId == null)
        {
            return 0D;
        }

        states.setNumber(objectiveKey(questId, objectiveId), value);
        GlobalTriggers.fireQuest(GlobalTriggers.QUEST_OBJECTIVE, questId, objectiveId, value,
            target.getMinecraftEntity());

        return value;
    }

    @Override
    public double addProgress(IScriptEntity target, String questId, String objectiveId, double amount)
    {
        double next = this.getProgress(target, questId, objectiveId) + amount;

        this.setProgress(target, questId, objectiveId, next);

        return next;
    }

    @Override
    public boolean completeObjective(IScriptEntity target, String questId, String objectiveId)
    {
        States states = states(target);

        if (states == null || questId == null || objectiveId == null)
        {
            return false;
        }

        states.setNumber(objectiveCompleteKey(questId, objectiveId), 1D);
        GlobalTriggers.fireQuest(GlobalTriggers.QUEST_OBJECTIVE, questId, objectiveId,
            states.getNumber(objectiveKey(questId, objectiveId)), target.getMinecraftEntity());

        return true;
    }

    @Override
    public boolean isObjectiveComplete(IScriptEntity target, String questId, String objectiveId)
    {
        States states = states(target);

        if (states == null || questId == null || objectiveId == null)
        {
            return false;
        }

        return states.getNumber(objectiveCompleteKey(questId, objectiveId)) != 0D;
    }

    @Override
    public boolean isRewardClaimed(IScriptEntity target, String questId)
    {
        States states = states(target);

        return states != null && questId != null && states.getBoolean(rewardKey(questId));
    }

    @Override
    public boolean reward(IScriptEntity target, String questId)
    {
        States states = states(target);

        if (states == null || questId == null || questId.isEmpty())
        {
            return false;
        }

        String key = rewardKey(questId);

        if (states.getBoolean(key))
        {
            return false;
        }

        states.setBoolean(key, true);

        return true;
    }
}
