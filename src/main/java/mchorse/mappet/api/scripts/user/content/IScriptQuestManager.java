package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

import java.util.List;

/**
 * Quest helpers built on top of entity states.
 *
 * <p>Available as {@code mappet.getQuests()}. It can start, complete, fail and
 * reset quests for an entity, track objective progress and manage reward flags
 * through the entity state system.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *     var quests = mappet.getQuests();
 *
 *     if (player === null || !quests.start(player, "intro"))
 *     {
 *         return;
 *     }
 *
 *     quests.setProgress(player, "intro", "wood", 3);
 *     quests.addProgress(player, "intro", "wood", 2);
 *
 *     c.send("Wood collected: " + quests.getProgress(player, "intro", "wood"));
 *
 *     if (quests.completeObjective(player, "intro", "wood"))
 *     {
 *         c.send("Objective complete! Active quests: " + quests.getActive(player));
 *     }
 * }
 * }</pre>
 */
public interface IScriptQuestManager
{
    /**
     * Get a quest helper bound to the given target entity and quest ID. The
     * helper can be used to work with that quest's state, objectives and reward
     * flags through {@link IScriptQuest}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuests().getQuest(player, "intro");
     *
     *         quest.start();
     *         c.send("Quest state: " + quest.getState());
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return quest helper bound to the target and quest ID
     */
    IScriptQuest getQuest(IScriptEntity target, String questId);

    /**
     * Start the quest for the target by setting its state to {@code "active"}
     * and firing the {@code quest_started} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().start(player, "intro"))
     *     {
     *         c.send("Quest started!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the quest was started, or false when the target or quest ID is invalid
     */
    boolean start(IScriptEntity target, String questId);

    /**
     * Get the current state of a quest for the target, or {@code "inactive"}
     * when the quest hasn't been started or the target or quest ID is invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var state = mappet.getQuests().getState(player, "intro");
     *
     *         c.send("Quest state: " + state);
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return quest state, for example {@code "inactive"}, {@code "active"},
     *         {@code "completed"} or {@code "failed"}
     */
    String getState(IScriptEntity target, String questId);

    /**
     * Set a custom quest state for the target. The state is trimmed and
     * lower-cased; passing {@code null} stores {@code "inactive"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quests = mappet.getQuests();
     *
     *         quests.setState(player, "intro", "ready_to_turn_in");
     *         c.send("New state: " + quests.getState(player, "intro"));
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param state new quest state name
     * @return true if the state was changed
     */
    boolean setState(IScriptEntity target, String questId, String state);

    /**
     * Mark the quest as {@code "completed"} for the target and fire the
     * {@code quest_completed} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().complete(player, "intro"))
     *     {
     *         c.send("Quest completed!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the quest was marked as completed
     */
    boolean complete(IScriptEntity target, String questId);

    /**
     * Mark the quest as {@code "failed"} for the target and fire the
     * {@code quest_failed} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().fail(player, "intro"))
     *     {
     *         c.send("Quest failed!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the quest was marked as failed
     */
    boolean fail(IScriptEntity target, String questId);

    /**
     * Reset the quest for the target by removing all of its stored states
     * (state, objective progress, completion flags and reward flag).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().reset(player, "intro"))
     *     {
     *         c.send("Quest reset!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the quest data was reset
     */
    boolean reset(IScriptEntity target, String questId);

    /**
     * Get a list of quest IDs that are currently in the {@code "active"} state
     * for the target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var active = mappet.getQuests().getActive(player);
     *
     *         for (var i = 0; i < active.size(); i++)
     *         {
     *             c.send("Active quest: " + active.get(i));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @return list of active quest IDs
     */
    List<String> getActive(IScriptEntity target);

    /**
     * Get the numeric progress of the given quest objective for the target, or
     * 0 when it hasn't been set or the target or IDs are invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var progress = mappet.getQuests().getProgress(player, "intro", "wood");
     *
     *         c.send("Wood collected: " + progress);
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param objectiveId objective ID
     * @return current objective progress
     */
    double getProgress(IScriptEntity target, String questId, String objectiveId);

    /**
     * Set the numeric progress of a quest objective for the target and fire the
     * {@code quest_objective} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quests = mappet.getQuests();
     *
     *         quests.setProgress(player, "intro", "wood", 5);
     *         c.send("Wood collected: " + quests.getProgress(player, "intro", "wood"));
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param objectiveId objective ID
     * @param value new progress value
     * @return the value that was set, or 0 when the target or IDs are invalid
     */
    double setProgress(IScriptEntity target, String questId, String objectiveId, double value);

    /**
     * Add the given amount to a quest objective's progress for the target, fire
     * the {@code quest_objective} global trigger, and return the new progress.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var total = mappet.getQuests().addProgress(player, "intro", "wood", 1);
     *
     *         c.send("Wood collected: " + total);
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param objectiveId objective ID
     * @param amount amount to add to the current progress
     * @return new objective progress
     */
    double addProgress(IScriptEntity target, String questId, String objectiveId, double amount);

    /**
     * Mark a quest objective as complete for the target and fire the
     * {@code quest_objective} global trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().completeObjective(player, "intro", "wood"))
     *     {
     *         c.send("Objective completed!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param objectiveId objective ID
     * @return true if the objective was marked as complete
     */
    boolean completeObjective(IScriptEntity target, String questId, String objectiveId);

    /**
     * Check whether a quest objective is marked as complete for the target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var done = mappet.getQuests().isObjectiveComplete(player, "intro", "wood");
     *
     *         c.send("Wood done: " + done);
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @param objectiveId objective ID
     * @return true if the objective is complete
     */
    boolean isObjectiveComplete(IScriptEntity target, String questId, String objectiveId);

    /**
     * Check whether the quest reward has already been claimed for the target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var claimed = mappet.getQuests().isRewardClaimed(player, "intro");
     *
     *         c.send("Reward claimed: " + claimed);
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the reward flag is set
     */
    boolean isRewardClaimed(IScriptEntity target, String questId);

    /**
     * Mark the quest reward as claimed for the target. Returns false if the
     * reward was already claimed or the target or quest ID is invalid. This
     * only updates the reward flag and doesn't grant rewards by itself.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getQuests().reward(player, "intro"))
     *     {
     *         c.send("Reward claimed!");
     *     }
     * }
     * }</pre>
     *
     * @param target entity that owns the quest progress
     * @param questId quest ID
     * @return true if the reward was marked as claimed now
     */
    boolean reward(IScriptEntity target, String questId);
}
