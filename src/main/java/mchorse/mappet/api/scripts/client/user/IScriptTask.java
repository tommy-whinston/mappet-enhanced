package mchorse.mappet.api.scripts.client.user;

/**
 * Handle to a delayed or repeating client task. Such handles are returned by
 * {@code c.getClient().schedule(...)} and
 * {@code c.getClient().scheduleRepeating(...)}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var task = c.getClient().scheduleRepeating(20, 20, 5, function(c)
 *     {
 *         c.send("Repeating message");
 *     });
 *
 *     c.send("Ticks left: " + task.getTicksLeft());
 *     task.cancel();
 *     c.send("Cancelled: " + task.isCancelled());
 * }
 * }</pre>
 */
public interface IScriptTask
{
    /**
     * Cancels this task so it will not run again. Cancelling an already
     * finished or cancelled task has no effect.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var task = c.getClient().schedule(60, function(c)
     *     {
     *         c.send("This message will never appear");
     *     });
     *
     *     task.cancel();
     * }
     * }</pre>
     */
    void cancel();

    /**
     * Checks whether this task has been cancelled. A task that has naturally
     * finished is not marked as cancelled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var task = c.getClient().schedule(60, function(c)
     *     {
     *         c.send("Delayed message");
     *     });
     *
     *     c.send("Cancelled before cancel: " + task.isCancelled());
     *     task.cancel();
     *     c.send("Cancelled after cancel: " + task.isCancelled());
     * }
     * }</pre>
     *
     * @return true if this task was cancelled
     */
    boolean isCancelled();

    /**
     * Ticks remaining until the next (or only) execution.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var task = c.getClient().schedule(40, function(c)
     *     {
     *         c.send("Delayed message!");
     *     });
     *
     *     c.send("Ticks left: " + task.getTicksLeft());
     * }
     * }</pre>
     *
     * @return ticks left before execution, or 0 when cancelled or finished
     */
    int getTicksLeft();
}
