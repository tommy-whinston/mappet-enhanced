package mchorse.mappet.api.scripts.client.user;

import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.Map;

/**
 * Client-side script event passed to the script's {@code main} function as
 * the {@code c} variable.
 */
public interface IScriptEvent
{
    /** ID of the client script being executed. */
    String getScript();

    /** Function which is currently being executed. */
    String getFunction();

    /** Local client. */
    IScriptClient getClient();

    /** Local player, or null if no world is loaded. */
    IScriptPlayer getPlayer();

    /** Server connection. */
    IScriptServer getServer();

    /** Local world, or null if no world is loaded. */
    IScriptWorld getWorld();

    /**
     * Local entity that caused the event, if the client knows it. This can be
     * a player; player wrappers also expose all entity methods.
     */
    IScriptEntity getSubject();

    /**
     * Local entity the event targets, if the client knows it. This can be a
     * player; player wrappers also expose all entity methods.
     */
    IScriptEntity getObject();

    /** Sends a chat message to the local player. */
    void send(String message);

    /** Cancels the event where cancellation is supported. */
    void cancel();

    /** Cancels the event with a reason string (e.g. {@code "nomoney"}). */
    void cancel(String reason);

    /** Whether this event has been canceled. */
    boolean isCanceled();

    /** Reason passed to {@link #cancel(String)}, or null when not canceled or canceled without a reason. */
    String getCancelReason();

    /** Sends a command to the server as the local player. */
    void executeCommand(String command);

    /** Extra event values as a map. */
    Map<String, Object> getValues();

    /**
     * Get one event value. For data events, {@code getValue("nbt")} returns
     * the raw NBT payload and {@code getValue("obj")} returns the same payload
     * as a real JS object (compounds become objects, lists become arrays).
     * Top-level fields are also available directly, so a payload like
     * {@code {id: 1}} can be read with {@code getValue("id")}.
     */
    Object getValue(String key);

    /** Set one event value. */
    void setValue(String key, Object value);

    /** Schedules the currently executed function again after the given delay. */
    default void scheduleScript(int delayTicks)
    {
        this.scheduleScript(this.getFunction(), delayTicks);
    }

    /** Schedules a function of the same script after the given delay. */
    default void scheduleScript(String function, int delayTicks)
    {
        this.scheduleScript(this.getScript(), function, delayTicks);
    }

    /** Schedules a function of the given script after the given delay. */
    void scheduleScript(String script, String function, int delayTicks);

    /** Schedules a JavaScript callback after the given delay. */
    void scheduleScript(int delayTicks, ScriptObjectMirror callback);
}
