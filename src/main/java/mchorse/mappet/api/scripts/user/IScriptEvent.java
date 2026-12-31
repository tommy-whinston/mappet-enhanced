package mchorse.mappet.api.scripts.user;

import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Script event.
 *
 * <p>This interface represent the event, the only argument that was passed
 * into script's function. It contains many different useful methods to
 * interact with MinecraftClient on the server side.</p>
 *
 * <p>The event is passed as the {@code c} argument to script functions and
 * gives access to the event subject, object, world, server and extra values,
 * as well as helpers for canceling, scheduling and sending messages.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *     var world = c.getWorld();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     c.setValue("greeted", true);
 *     c.send("Triggered by " + player.getName() + " in dimension " + world.getDimensionId());
 *     c.scheduleScript(20, function(event)
 *     {
 *         event.send("Hello again! Greeted: " + event.getValue("greeted"));
 *     });
 * }
 * }</pre>
 */
public interface IScriptEvent
{
    /**
     * Get script's ID to which this event was passed to.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Running script: " + c.getScript());
     * }
     * }</pre>
     *
     * @return script ID
     */
    public String getScript();

    /**
     * Get script's function name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Current function: " + c.getFunction());
     * }
     * }</pre>
     *
     * @return name of the function currently being executed
     */
    public String getFunction();

    /**
     * Get subject (primary) entity that was passed into the event.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     if (subject !== null)
     *     {
     *         c.send("Subject: " + subject.getName());
     *     }
     * }
     * }</pre>
     *
     * @return subject entity, or {@code null} when the event has no subject
     */
    public IScriptEntity getSubject();

    /**
     * Get object (secondary) entity that was passed into the event.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var object = c.getObject();
     *
     *     if (object !== null)
     *     {
     *         c.send("Object: " + object.getName());
     *     }
     * }
     * }</pre>
     *
     * @return object entity, or {@code null} when the event has no object
     */
    public IScriptEntity getObject();

    /**
     * Get the first player from either subject or object (or <code>null</code>, if there is no player).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         player.send("Hello, player!");
     *     }
     * }
     * }</pre>
     *
     * @return player from the event, or {@code null}
     */
    public IScriptPlayer getPlayer();

    /**
     * Get the first Mappet NPC from either subject or object (or <code>null</code>, if there is no NPC).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getNPC();
     *
     *     if (npc !== null)
     *     {
     *         c.send("NPC: " + npc.getName());
     *     }
     * }
     * }</pre>
     *
     * @return Mappet NPC from the event, or {@code null}
     */
    public IScriptNpc getNPC();

    /**
     * Get the world in which this event happened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getWorld();
     *
     *     c.send("Event happened in dimension " + world.getDimensionId());
     * }
     * }</pre>
     *
     * @return world of the event
     */
    public IScriptWorld getWorld();

    /**
     * Get the server in which this event happened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Online players: " + server.getPlayerCount());
     * }
     * }</pre>
     *
     * @return server of the event
     */
    public IScriptServer getServer();

    /**
     * Get a map of extra context values that was passed into the event.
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
    public Map<String, Object> getValues();

    /**
     * Get a value for given key (might be a <code>null</code>).
     *
     * <p>For {@code client_data} events, {@code getValue("nbt")} returns the
     * raw NBT payload and {@code getValue("obj")} returns the same payload as
     * a real JS object. Top-level fields are also available directly, so
     * {@code sendToServer({id: 1})} can be read with {@code getValue("id")}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = c.getValue("block");
     *
     *     c.send("Block from event: " + block);
     * }
     * }</pre>
     *
     * @param key key of the event value
     * @return value stored under the key, or {@code null}
     */
    public Object getValue(String key);

    /**
     * Check whether a value with given key is present in event data,
     * even when its value is <code>null</code>.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.hasValue("target"))
     *     {
     *         c.send("Target: " + c.getValue("target"));
     *     }
     * }
     * }</pre>
     *
     * @param key key of the event value
     * @return true if the event contains the given key
     */
    public boolean hasValue(String key);

    /**
     * Get a value for given key, or provided default value when the key is missing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var name = c.getValue("name", "Player");
     *
     *     c.send("Hello, " + name + "!");
     * }
     * }</pre>
     *
     * @param key key of the event value
     * @param defaultValue value returned when the key is missing
     * @return value stored under the key, or {@code defaultValue}
     */
    public Object getValue(String key, Object defaultValue);

    /**
     * Remove a value with given key from event data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.setValue("temp", 123);
     *     c.removeValue("temp");
     *     c.send("Has temp: " + c.hasValue("temp"));
     * }
     * }</pre>
     *
     * @param key key of the event value to remove
     */
    public void removeValue(String key);

    /**
     * Get a copy of all event values including standard context values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.setValue("score", 10);
     *
     *     var values = c.copyValues();
     *
     *     values.put("score", 99);
     *     c.send("Original: " + c.getValue("score") + ", copy: " + values.get("score"));
     * }
     * }</pre>
     *
     * @return independent copy of the event values map
     */
    public Map<String, Object> copyValues();

    /**
     * Set a value for given key in extra data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.setValue("coins", 50);
     *     c.send("Coins: " + c.getValue("coins"));
     * }
     * }</pre>
     *
     * @param key key under which the value is stored
     * @param value value to store
     */
    public void setValue(String key, Object value);

    /* Useful methods */

    /**
     * Cancel the trigger event.
     *
     * <p>Depending on the type of event, it can prevent the
     * default behavior (for example for chat trigger, if you cancel it, it won't
     * send the message into the chat).</p>
     *
     * <p>For custom blocks, canceling {@code triggerInteract} prevents the
     * interaction (door or trapdoor toggle, button press and opening the block
     * inventory), canceling {@code triggerBreak} or {@code triggerClick}
     * prevents breaking the block, and canceling {@code triggerPlace} or
     * {@code triggerPlacedByEntity} prevents placing it.</p>
     *
     * <pre>{@code
     *    // Assuming this script was attached to global trigger "On block placed,"
     *    // this script will cancel placing of the block by a player
     *    function main(c)
     *    {
     *        if (c.getValue("block") === "minecraft:stone")
     *        {
     *            c.cancel();
     *        }
     *    }
     * }</pre>
     */
    public void cancel();

    /**
     * Отменяет событие триггера и передаёт строковую причину отмены.
     *
     * <p>Работает так же, как {@link #cancel()}, но дополнительно сохраняет
     * причину в контексте события. Мод, вызвавший триггер, может прочитать её
     * через {@code DataContext.getCancelReason()} и по-разному обработать —
     * например, {@code "nomoney"} означает «недостаточно средств», а любой
     * другой текст — общую отмену. Если передать {@code null}, причина будет
     * пустой строкой.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var cost = c.getValue("cost");
     *     var money = c.getServer().getStates().getNumber("money");
     *
     *     if (money < cost)
     *     {
     *         c.cancel("nomoney");
     *     }
     * }
     * }</pre>
     */
    public void cancel(String reason);

    /**
     * Whether this event has been canceled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.isCanceled())
     *     {
     *         c.send("This event was canceled");
     *     }
     * }
     * }</pre>
     *
     * @return true if the event was canceled
     */
    public boolean isCanceled();

    /**
     * Reason passed to {@link #cancel(String)}, or null when the event was
     * not canceled or canceled without a reason.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.isCanceled())
     *     {
     *         c.send("Cancel reason: " + c.getCancelReason());
     *     }
     * }
     * }</pre>
     *
     * @return cancel reason, or {@code null}
     */
    public String getCancelReason();

    /**
     * Schedule execution of the same script (with same function)
     * given ticks forward.
     *
     * <p>Read {@link #scheduleScript(String, String, int)} for more information.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var states = c.getServer().getStates();
     *        var counter = states.getNumber("counter");
     *
     *        if (counter < 10)
     *        {
     *            c.send(counter + " Mississippi...");
     *            states.add("counter", 1);
     *
     *            c.scheduleScript(20);
     *        }
     *        else
     *        {
     *            states.reset("counter");
     *            c.send("Here I go!");
     *        }
     *    }
     * }</pre>
     *
     * @param delay How many ticks should pass before scheduled script will be executed.
     */
    public default void scheduleScript(int delay)
    {
        this.scheduleScript(this.getFunction(), delay);
    }

    /**
     * Schedule execution of the same script with given function
     * given ticks forward.
     *
     * <p>Read {@link #scheduleScript(String, String, int)} for more information.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        // Schedule script execution of function other
     *        // within same script a second later
     *        c.scheduleScript("other", 20);
     *    }
     *
     *    function other(c)
     *    {
     *        c.send("A second ago, function \"main\" told me to say \"hi\" to you... :)")
     *    }
     * }</pre>
     */
    public default void scheduleScript(String function, int delay)
    {
        this.scheduleScript(this.getScript(), function, delay);
    }

    /**
     * Schedule execution of given script with specific function
     * given ticks forward.
     *
     * <p>When scheduling a script, it will use same data which were passed
     * into current script's function. I.e. subject, object, world, server
     * and values.</p>
     *
     * <p><b>ProTip</b>: if you put some values into this context using
     * {@link #setValue(String, Object)}, then that value will be also available
     * when the scheduled script will be executed.</p>
     *
     * <pre>{@code
     *    // Script "a"
     *    function main(c)
     *    {
     *        // As ProTip states, you can pass some value using
     *        // setValue() and getValue() event's functions
     *        c.setValue("message", "Hello!");
     *
     *        // Schedule script "b" execution a second later
     *        c.scheduleScript("b", "main", 20);
     *    }
     *
     *    // Script "b"
     *    function main(c)
     *    {
     *        c.send("A second ago, script \"a\" told me deliver this message: " + c.getValue("message"));
     *    }
     * }</pre>
     */
    public void scheduleScript(String script, String function, int delay);

    /**
     * Schedule a JavaScript function (instead of script). Once the timer has expired,
     * given function will be called with this context as the only argument.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.scheduleScript(60, function (context)
     *        {
     *            context.send("This was called three seconds later!");
     *        });
     *    }
     * }</pre>
     */
    public void scheduleScript(int delay, ScriptObjectMirror function);

    /**
     * Schedule a function (instead of script). Once the timer has expired,
     * given function will be called with this context as the only argument.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.scheduleScript(20, function (event)
     *     {
     *         event.send("One second later!");
     *     });
     * }
     * }</pre>
     *
     * @param delay delay in ticks before the function is called
     * @param consumer function to invoke with this event context
     */
    public void scheduleScript(int delay, Consumer<IScriptEvent> consumer);

    /**
     * Get block position of this event as integer coordinates, or null when the
     * event is not tied to a block.
     *
     * <pre>{@code
     *    var pos = c.getBlockPos();
     *
     *    if (pos != null)
     *    {
     *        c.getWorld().setBlock("minecraft:gold_block", pos.x, pos.y, pos.z);
     *    }
     * }</pre>
     */
    public ScriptVector getBlockPos();

    /**
     * Get the block state at this event's block position, or null when the
     * event is not tied to a block. An unloaded chunk returns an air state.
     *
     * <pre>{@code
     *    var state = c.getBlockState();
     *
     *    if (state != null && state.getState("lit") === "true")
     *    {
     *        c.send("Lamp is on");
     *    }
     * }</pre>
     */
    public IScriptBlockState getBlockState();

    /**
     * Get the entity involved in this event: the entity that walked on or
     * collided with the block (including mobs), the projectile that hit it,
     * the source entity of an explosion, or the player/subject of the event.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getEntity();
     *
     *     if (entity !== null)
     *     {
     *         c.send("Event entity: " + entity.getName() + " (" + entity.getUniqueId() + ")");
     *     }
     * }
     * }</pre>
     *
     * @return entity involved in the event, or {@code null}
     */
    public IScriptEntity getEntity();

    /**
     * Get the projectile that hit the block in a projectile hit event, or null
     * for other events.
     *
     * <pre>{@code
     *    var projectile = c.getProjectile();
     *
     *    if (projectile != null)
     *    {
     *        c.send("Hit by " + projectile.getEntityId());
     *    }
     * }</pre>
     */
    public IScriptEntity getProjectile();

    /**
     * Get position of the changed neighbor block for "block neighbor changed"
     * events, or null for other events.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getNeighborBlockPos();
     *
     *     if (pos !== null)
     *     {
     *         c.send("Neighbor changed at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     *
     * @return position of the changed neighbor block, or {@code null}
     */
    public ScriptVector getNeighborBlockPos();

    /**
     * Get registry ID of the changed neighbor block for "block neighbor changed"
     * events, or null for other events.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = c.getNeighborBlock();
     *
     *     if (block !== null)
     *     {
     *         c.send("Neighbor block: " + block);
     *     }
     * }
     * }</pre>
     *
     * @return registry ID of the changed neighbor block, or {@code null}
     */
    public String getNeighborBlock();

    /**
     * Execute a command.
     *
     * <pre>{@code
     *    c.executeCommand("/kick Creeper501");
     * }</pre>
     *
     * @return How many successful commands were run. 0 - command errored, 1 - command was successful,
     * 2 or above - multiple commands were executed using target selectors.
     */
    public int executeCommand(String command);

    /**
     * Send a message to all players in the chat.
     *
     * <pre>{@code
     *    c.send("Hi :)");
     * }</pre>
     */
    public void send(String message);
}