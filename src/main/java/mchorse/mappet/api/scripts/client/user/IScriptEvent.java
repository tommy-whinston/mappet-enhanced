package mchorse.mappet.api.scripts.client.user;

import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.Map;

/**
 * Client-side script event passed to the script's {@code main} function as
 * the {@code c} variable.
 *
 * <p>It gives access to the local client, player, world and server connection,
 * event values, cancellation state and script scheduling helpers.</p>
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
 *     var payload = c.getValue("obj");
 *
 *     c.setValue("last_script", c.getScript());
 *     c.send("Running " + c.getFunction() + " for " + player.getName());
 *
 *     if (payload !== null)
 *     {
 *         c.send("Payload id: " + payload.id);
 *     }
 *
 *     c.scheduleScript("onLater", 20);
 * }
 *
 * function onLater(c)
 * {
 *     c.send("One second later, last script: " + c.getValue("last_script"));
 * }
 * }</pre>
 */
public interface IScriptEvent
{
    /**
     * ID of the client script being executed. Returns an empty string when the
     * script ID is unknown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Running client script: " + c.getScript());
     * }
     * }</pre>
     *
     * @return client script ID
     */
    String getScript();

    /**
     * Name of the function which is currently being executed. Returns an empty
     * string when the function name is unknown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Current function: " + c.getFunction());
     * }
     * }</pre>
     *
     * @return name of the currently executed function
     */
    String getFunction();

    /**
     * Local client wrapper. Provides access to client state, overlays, HUDs,
     * sounds, input and other client-side helpers.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var client = c.getClient();
     *
     *     c.send("Singleplayer: " + client.isSingleplayer() + ", ping: " + client.getPing());
     * }
     * }</pre>
     *
     * @return local client wrapper
     */
    IScriptClient getClient();

    /**
     * Local player wrapper, or {@code null} if no world is loaded.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send("Local player: " + player.getName());
     *     }
     * }
     * }</pre>
     *
     * @return local player, or null when no world is loaded
     */
    IScriptPlayer getPlayer();

    /**
     * Client-side view of the server connection. Can be used to get the server
     * address and send data to the server with {@code sendToServer}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Connected to " + c.getServer().getAddress());
     * }
     * }</pre>
     *
     * @return server connection wrapper
     */
    IScriptServer getServer();

    /**
     * Local world wrapper, or {@code null} if no world is loaded.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getWorld();
     *
     *     if (world !== null)
     *     {
     *         c.send("Dimension: " + world.getDimensionId());
     *     }
     * }
     * }</pre>
     *
     * @return local world, or null when no world is loaded
     */
    IScriptWorld getWorld();

    /**
     * Local entity that caused the event, if the client knows it. This can be
     * a player; player wrappers also expose all entity methods. Returns
     * {@code null} when the event has no known subject.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     if (subject !== null)
     *     {
     *         c.send("Subject: " + subject.getName() + " (" + subject.getEntityId() + ")");
     *     }
     * }
     * }</pre>
     *
     * @return event subject entity, or null
     */
    IScriptEntity getSubject();

    /**
     * Local entity the event targets, if the client knows it. This can be a
     * player; player wrappers also expose all entity methods. Returns
     * {@code null} when the event has no known object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var object = c.getObject();
     *
     *     if (object !== null)
     *     {
     *         c.send("Target: " + object.getName());
     *     }
     * }
     * }</pre>
     *
     * @return event target entity, or null
     */
    IScriptEntity getObject();

    /**
     * Sends a chat message to the local player. Does nothing when there is no
     * local player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hello from the client script!");
     * }
     * }</pre>
     *
     * @param message chat message to display
     */
    void send(String message);

    /**
     * Cancels the event where cancellation is supported and clears any
     * previously set cancel reason.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getValue("locked") === true)
     *     {
     *         c.cancel();
     *     }
     * }
     * }</pre>
     */
    void cancel();

    /**
     * Cancels the event with a reason string (e.g. {@code "nomoney"}). Passing
     * {@code null} stores an empty reason string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getValue("locked") === true)
     *     {
     *         c.cancel("locked");
     *     }
     * }
     * }</pre>
     *
     * @param reason cancellation reason
     */
    void cancel(String reason);

    /**
     * Whether this event has been canceled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.cancel();
     *     c.send("Canceled: " + c.isCanceled());
     * }
     * }</pre>
     *
     * @return true when the event was canceled
     */
    boolean isCanceled();

    /**
     * Reason passed to {@link #cancel(String)}, or null when not canceled or canceled without a reason.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.cancel("nomoney");
     *     c.send("Cancel reason: " + c.getCancelReason());
     * }
     * }</pre>
     *
     * @return cancellation reason, or null
     */
    String getCancelReason();

    /**
     * Sends a command to the server as the local player. Does nothing when
     * there is no local player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.executeCommand("me waves");
     * }
     * }</pre>
     *
     * @param command command text without the leading slash
     */
    void executeCommand(String command);

    /**
     * Extra event values as a map. Keys can include {@code "nbt"},
     * {@code "obj"}, {@code "channel"} and top-level payload fields.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var values = c.getValues();
     *
     *     for each (var key in values.keySet())
     *     {
     *         c.send(key + " = " + values.get(key));
     *     }
     * }
     * }</pre>
     *
     * @return map of event values
     */
    Map<String, Object> getValues();

    /**
     * Get one event value. For data events, {@code getValue("nbt")} returns
     * the raw NBT payload and {@code getValue("obj")} returns the same payload
     * as a real JS object (compounds become objects, lists become arrays).
     * Top-level fields are also available directly, so a payload like
     * {@code {id: 1}} can be read with {@code getValue("id")}. Returns
     * {@code null} when the key is missing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var payload = c.getValue("obj");
     *
     *     if (payload !== null)
     *     {
     *         c.send("Received id: " + payload.id);
     *     }
     * }
     * }</pre>
     *
     * @param key value key
     * @return event value, or null when missing
     */
    Object getValue(String key);

    /**
     * Set one event value. The value becomes available through
     * {@link #getValue(String)} and {@link #getValues()}, including in
     * scheduled executions of this script.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.setValue("message", "Hello!");
     *     c.send("Stored value: " + c.getValue("message"));
     * }
     * }</pre>
     *
     * @param key value key
     * @param value value to store
     */
    void setValue(String key, Object value);

    /**
     * Schedules the currently executed function of the same script again after
     * the given delay in ticks (20 ticks = 1 second).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Waiting a second...");
     *     c.scheduleScript(20);
     * }
     * }</pre>
     *
     * @param delayTicks delay in ticks before the function runs again
     */
    default void scheduleScript(int delayTicks)
    {
        this.scheduleScript(this.getFunction(), delayTicks);
    }

    /**
     * Schedules a function of the same script after the given delay in ticks
     * (20 ticks = 1 second).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.scheduleScript("onTimer", 20);
     * }
     *
     * function onTimer(c)
     * {
     *     c.send("Timer fired!");
     * }
     * }</pre>
     *
     * @param function function name to execute
     * @param delayTicks delay in ticks
     */
    default void scheduleScript(String function, int delayTicks)
    {
        this.scheduleScript(this.getScript(), function, delayTicks);
    }

    /**
     * Schedules a function of the given client script after the given delay in
     * ticks (20 ticks = 1 second).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.scheduleScript("other_script", "main", 40);
     * }
     * }</pre>
     *
     * @param script client script ID/filename
     * @param function function name to execute; {@code "main"} when empty
     * @param delayTicks delay in ticks
     */
    void scheduleScript(String script, String function, int delayTicks);

    /**
     * Schedules a JavaScript callback after the given delay in ticks (20 ticks
     * = 1 second). The callback is called with this event as its only argument.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.scheduleScript(20, function (context)
     *     {
     *         context.send("Called a second later!");
     *     });
     * }
     * }</pre>
     *
     * @param delayTicks delay in ticks
     * @param callback JavaScript function to call
     */
    void scheduleScript(int delayTicks, ScriptObjectMirror callback);
}
