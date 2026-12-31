package mchorse.mappet.api.scripts.client.user;

/**
 * Handle to a delayed or repeating client task.
 */
public interface IScriptTask
{
    void cancel();

    boolean isCancelled();

    /** Ticks remaining until the next (or only) execution. */
    int getTicksLeft();
}
