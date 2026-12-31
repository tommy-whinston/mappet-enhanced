package mchorse.mappet.api.scripts.user.content;

/**
 * Quest progress helper bound to a target entity and a quest id. Progress is
 * stored in states under predictable keys:
 * {@code quests.<id>.state} and {@code quests.<id>.objectives.<objective>}.
 *
 * <p>Obtained with {@code mappet.getQuest(target, questId)}. It can start,
 * complete, fail and reset the quest, update objective progress, and track
 * whether the reward was claimed.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var quest = mappet.getQuest(player, "intro");
 *
 *     if (quest.getState() === "inactive")
 *     {
 *         quest.start();
 *     }
 *
 *     var total = quest.addProgress("wood", 3);
 *
 *     if (total >= 5)
 *     {
 *         quest.completeObjective("wood");
 *         quest.complete();
 *     }
 *
 *     if (!quest.isRewardClaimed())
 *     {
 *         quest.reward();
 *     }
 *
 *     c.send("Quest " + quest.getQuestId() + " is " + quest.getState()
 *         + ", wood: " + quest.getProgress("wood"));
 * }
 * }</pre>
 */
public interface IScriptQuest
{
    /**
     * Get the quest ID this helper is bound to.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         c.send("Quest ID: " + quest.getQuestId());
     *     }
     * }
     * }</pre>
     *
     * @return quest ID
     */
    String getQuestId();

    /**
     * Start the quest for the bound target by setting its state to
     * {@code "active"} and firing the {@code quest_started} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         if (quest.start())
     *         {
     *             c.send("Quest started!");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the quest was started, or false when the target or quest
     *         ID is invalid
     */
    boolean start();

    /**
     * Get the current quest state of the bound target. Returns
     * {@code "inactive"} when the quest hasn't been started or the target is
     * invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         c.send("Quest state: " + quest.getState());
     *     }
     * }
     * }</pre>
     *
     * @return quest state, for example {@code "inactive"}, {@code "active"},
     *         {@code "completed"} or {@code "failed"}
     */
    String getState();

    /**
     * Set a custom quest state for the bound target. The state is trimmed,
     * lower-cased and stored in {@code quests.<id>.state}; {@code null} stores
     * {@code "inactive"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         quest.setState("ready_to_turn_in");
     *         c.send("New state: " + quest.getState());
     *     }
     * }
     * }</pre>
     *
     * @param state new quest state name
     * @return whether the state was changed
     */
    boolean setState(String state);

    /**
     * Mark the quest as {@code "completed"} and fire the
     * {@code quest_completed} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         if (quest.complete())
     *         {
     *             c.send("Quest completed!");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the quest was marked as completed
     */
    boolean complete();

    /**
     * Mark the quest as {@code "failed"} and fire the {@code quest_failed}
     * global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         if (quest.fail())
     *         {
     *             c.send("Quest failed!");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the quest was marked as failed
     */
    boolean fail();

    /**
     * Reset the quest by removing all of its stored states (state, objective
     * progress, completion flags and reward flag).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         quest.reset();
     *         c.send("Quest state after reset: " + quest.getState());
     *     }
     * }
     * }</pre>
     *
     * @return whether the quest data was reset
     */
    boolean reset();

    /**
     * Get the current numeric progress of the given objective, or 0 when it
     * hasn't been set yet.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         c.send("Wood collected: " + quest.getProgress("wood"));
     *     }
     * }
     * }</pre>
     *
     * @param objectiveId objective ID
     * @return current objective progress
     */
    double getProgress(String objectiveId);

    /**
     * Set the numeric progress of the given objective and fire the
     * {@code quest_objective} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         quest.setProgress("wood", 5);
     *         c.send("Wood collected: " + quest.getProgress("wood"));
     *     }
     * }
     * }</pre>
     *
     * @param objectiveId objective ID
     * @param value new progress value
     * @return the value that was set
     */
    double setProgress(String objectiveId, double value);

    /**
     * Add the given amount to the objective's current progress, fire the
     * {@code quest_objective} global trigger and return the new value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *         var total = quest.addProgress("wood", 1);
     *
     *         c.send("Wood collected: " + total);
     *     }
     * }
     * }</pre>
     *
     * @param objectiveId objective ID
     * @param amount amount to add to the current progress
     * @return new objective progress
     */
    double addProgress(String objectiveId, double amount);

    /**
     * Mark the given objective as complete and fire the
     * {@code quest_objective} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         if (quest.completeObjective("wood"))
     *         {
     *             c.send("Objective completed!");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param objectiveId objective ID
     * @return whether the objective was marked as complete
     */
    boolean completeObjective(String objectiveId);

    /**
     * Check whether the given objective is marked as complete.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         c.send("Wood done: " + quest.isObjectiveComplete("wood"));
     *     }
     * }
     * }</pre>
     *
     * @param objectiveId objective ID
     * @return true if the objective is complete
     */
    boolean isObjectiveComplete(String objectiveId);

    /**
     * Check whether the quest reward has already been claimed for the bound
     * target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         c.send("Reward claimed: " + quest.isRewardClaimed());
     *     }
     * }
     * }</pre>
     *
     * @return true if the reward flag is set
     */
    boolean isRewardClaimed();

    /**
     * Mark the quest reward as claimed for the bound target. Returns false if
     * the reward was already claimed or the target or quest ID is invalid. This
     * method only updates the reward flag and doesn't grant rewards by itself.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         if (quest.reward())
     *         {
     *             c.send("Reward claimed!");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return true if the reward was marked as claimed now
     */
    boolean reward();
}
