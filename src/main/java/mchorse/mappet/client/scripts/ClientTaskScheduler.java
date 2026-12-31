package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.client.user.IScriptTask;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.ArrayList;
import java.util.List;

/**
 * Tick-based scheduler for client-side delayed and repeating tasks.
 */
public final class ClientTaskScheduler
{
    private static final List<Task> TASKS = new ArrayList<Task>();

    private ClientTaskScheduler()
    {}

    public static IScriptTask scheduleScript(int delayTicks, String script, String function)
    {
        return schedule(delayTicks, 1, 1, () ->
        {
            ClientScriptManager.get().execute(script, function == null || function.isEmpty() ? "main" : function);
        });
    }

    public static IScriptTask scheduleCallback(int delayTicks, ClientScriptEvent source, ScriptObjectMirror callback)
    {
        if (callback == null || !callback.isFunction() || source == null)
        {
            return new Task(0, 1, 0, null);
        }

        return schedule(delayTicks, 1, 1, () ->
        {
            ClientScriptEvent event = source.scheduledCopy();

            callback.call(null, event);
        });
    }

    public static IScriptTask scheduleRepeating(int delayTicks, int intervalTicks, int repetitions, ClientScriptEvent source, ScriptObjectMirror callback)
    {
        if (callback == null || !callback.isFunction() || source == null)
        {
            return new Task(0, 1, 0, null);
        }

        return schedule(delayTicks, Math.max(1, intervalTicks), repetitions, () ->
        {
            ClientScriptEvent event = source.scheduledCopy();

            callback.call(null, event);
        });
    }

    public static IScriptTask schedule(int delayTicks, int intervalTicks, int repetitions, Runnable action)
    {
        Task task = new Task(Math.max(0, delayTicks), Math.max(1, intervalTicks), repetitions, action);

        if (repetitions == 0 || action == null)
        {
            task.cancelled = true;
            task.finished = true;

            return task;
        }

        TASKS.add(task);

        return task;
    }

    public static void tick()
    {
        if (TASKS.isEmpty())
        {
            return;
        }

        List<Task> snapshot = new ArrayList<Task>(TASKS);

        for (Task task : snapshot)
        {
            if (task.cancelled)
            {
                continue;
            }

            task.runTick();
        }

        TASKS.removeIf(task -> task.cancelled || task.finished);
    }

    /** Cancels every pending task (called on world unload and script reload). */
    public static void reset()
    {
        for (Task task : TASKS)
        {
            task.cancelled = true;
            task.finished = true;
        }

        TASKS.clear();
    }

    public static int size()
    {
        return TASKS.size();
    }

    private static final class Task implements IScriptTask
    {
        private int ticksLeft;
        private final int interval;
        private int repetitions;
        private final Runnable action;
        private boolean cancelled;
        private boolean finished;

        private Task(int ticksLeft, int interval, int repetitions, Runnable action)
        {
            this.ticksLeft = ticksLeft;
            this.interval = interval;
            this.repetitions = repetitions;
            this.action = action;
        }

        private void runTick()
        {
            if (this.ticksLeft > 0)
            {
                this.ticksLeft--;

                return;
            }

            try
            {
                if (this.action != null)
                {
                    this.action.run();
                }
            }
            catch (Throwable e)
            {
                Mappet.LOGGER.error("Client scheduled task failed: {}", e.getMessage());
                Mappet.logClientError("Client scheduled task failed: " + e.getMessage());
            }

            if (this.repetitions > 0)
            {
                this.repetitions--;

                if (this.repetitions == 0)
                {
                    this.finished = true;

                    return;
                }
            }

            this.ticksLeft = Math.max(0, this.interval - 1);
        }

        @Override
        public void cancel()
        {
            this.cancelled = true;
            this.finished = true;
        }

        @Override
        public boolean isCancelled()
        {
            return this.cancelled;
        }

        @Override
        public int getTicksLeft()
        {
            return this.cancelled || this.finished ? 0 : Math.max(0, this.ticksLeft);
        }
    }
}
