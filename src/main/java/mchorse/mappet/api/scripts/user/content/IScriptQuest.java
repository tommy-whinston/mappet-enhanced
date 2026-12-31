package mchorse.mappet.api.scripts.user.content;

/**
 * Quest progress helper bound to a target entity and a quest id. Progress is
 * stored in states under predictable keys:
 * {@code quests.<id>.state} and {@code quests.<id>.objectives.<objective>}.
 */
public interface IScriptQuest
{
    String getQuestId();

    boolean start();

    String getState();

    boolean setState(String state);

    boolean complete();

    boolean fail();

    boolean reset();

    double getProgress(String objectiveId);

    double setProgress(String objectiveId, double value);

    double addProgress(String objectiveId, double amount);

    boolean completeObjective(String objectiveId);

    boolean isObjectiveComplete(String objectiveId);

    boolean isRewardClaimed();

    boolean reward();
}
