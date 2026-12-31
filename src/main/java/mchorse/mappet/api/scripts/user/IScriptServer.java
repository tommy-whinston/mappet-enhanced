package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.scripts.user.bossbar.IScriptBossBar;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.scoreboard.IScriptScoreboard;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChat;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/**
 * This interface represent the server passed in the event.
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var server = c.getServer();
 *
 *        // Do something with server...
 *    }
 * }</pre>
 */
public interface IScriptServer
{
    /**
     * Get MinecraftClient server instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     */
    public MinecraftServer getMinecraftServer();

    /**
     * Get world at dimension ID.
     *
     * <pre>{@code
     *    var overworld = c.getServer().getWorld(0);
     *
     *    // Do something with the world...
     * }</pre>
     */
    public IScriptWorld getWorld(int dimension);

    /**
     * Get a world by its dimension key (e.g. {@code "minecraft:overworld"},
     * {@code "minecraft:the_nether"}, {@code "minecraft:the_end"} or a custom
     * dimension key like {@code "mymod:custom"}). Returns null if not loaded.
     */
    public IScriptWorld getWorld(String dimensionKey);

    /** Get all currently loaded worlds. */
    public List<IScriptWorld> getWorlds();

    /**
     * Execute a command as the server console (permission level 4).
     *
     * @return number of successful command executions
     */
    public int executeCommand(String command);

    /**
     * Execute a command in the given world at the given position with
     * permission level 4.
     *
     * @return number of successful command executions
     */
    public int executeCommand(IScriptWorld world, double x, double y, double z, String command);

    /**
     * Check whether a player (online or known to the user cache) is an operator.
     */
    public boolean isOp(String username);

    /** Alias for {@link #isOp(String)}. */
    public default boolean isPlayerOp(String username)
    {
        return this.isOp(username);
    }

    /** Grant or revoke operator status to a player by username. */
    public boolean setOp(String username, boolean op);

    /** Get an online player by their UUID string, or null if not online/invalid. */
    public IScriptPlayer getPlayerByUuid(String uuid);

    /** Get the number of online players. */
    public int getPlayerCount();

    /** Get the maximum number of players allowed on the server. */
    public int getMaxPlayers();

    /** Save all worlds and player data. */
    public boolean saveAll();

    /**
     * Set server difficulty: {@code "peaceful"}, {@code "easy"},
     * {@code "normal"} or {@code "hard"}.
     */
    public void setDifficulty(String difficulty);

    /** Lock or unlock the server difficulty. */
    public void setDifficultyLocked(boolean locked);

    /** Whether the world is in hardcore mode. */
    public boolean isHardcore();

    /** Whether difficulty is locked. */
    public boolean isDifficultyLocked();

    /**
     * Schedule a script with the default function to run after the given delay.
     */
    public void scheduleScript(String script, String function, int delayTicks);

    /** Schedule a script with arguments to run after the given delay. */
    public void scheduleScript(String script, String function, int delayTicks, Object... args);

    /**
     * Get or create a scripted boss bar with the given id.
     */
    public IScriptBossBar getBossBar(String id);

    /** Remove a scripted boss bar by id. */
    public boolean removeBossBar(String id);

    /** Get ids of all scripted boss bars. */
    public List<String> getBossBarIds();

    /** Get the server scoreboard wrapper. */
    public IScriptScoreboard getScoreboard();

    /**
     * Get all entities matching giving target selector.
     *
     * <pre>{@code
     *    var cows = c.getServer().getEntities("@e[type=minecraft:cow]");
     *
     *    // Despawn all cows
     *    for (var i in cows)
     *    {
     *        cows[i].remove();
     *    }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(String targetSelector);

    /**
     * Get an entity by its UUID.
     *
     * <pre>{@code
     *    var uuid = "29a91933-86f2-4683-8a87-218084d8c927";
     *    var entity = c.getServer().getEntity(uuid);
     *
     *    print(entity.getUniqueId() === uuid); // true
     * }</pre>
     */
    public IScriptEntity getEntity(String uuid);

    /**
     * Get all players on the server.
     *
     * <pre>{@code
     *    var players = c.getServer().getAllPlayers();
     *
     *    for (var i in players)
     *    {
     *        // Surprise :)
     *        players[i].setMotion(0, 0.5, 0);
     *    }
     * }</pre>
     */
    public List<IScriptPlayer> getAllPlayers();

    /**
     * Get a player by their username.
     *
     * <pre>{@code
     *    var player = c.getServer().getPlayer("Notch");
     *
     *    if (player)
     *    {
     *        // I'm about to pull a prank on Notch... >:)
     *        //
     *        // Or give a nice present... :)
     *    }
     * }</pre>
     */
    public IScriptPlayer getPlayer(String username);

    /**
     * Check if a player is online.
     *
     * <pre>{@code
     *    if (!c.getServer().isOnline("McHorse"))
     *    {
     *        c.send("McHorse is not online. :(")
     *    }
     * }</pre>
     */
    public default boolean isOnline(String username)
    {
        return this.getPlayer(username) != null;
    }

    /**
     * Send data to every online player. The client trigger {@code server_data}
     * runs automatically. Accepts an NBT compound or a plain JS object, which
     * is converted to NBT using the same rules as
     * {@link mchorse.mappet.api.scripts.user.factory.IScriptFactory#createCompoundFromJS(Object)}.
     *
     * <pre>{@code
     * c.getServer().sendToAllClients({action: "ping"});
     * }</pre>
     */
    public void sendToAllClients(Object data);

    /**
     * Send data to every online player with a channel. The client trigger
     * {@code server_data} sees it as {@code c.getValue("channel")}.
     *
     * <pre>{@code
     * c.getServer().sendToAllClients("shop:update", {discount: 10});
     * }</pre>
     */
    public void sendToAllClients(String channel, Object data);

    /** Check whether this server is a singleplayer integrated server. */
    public boolean isSinglePlayer();

    /** Check whether this server is a dedicated server. */
    public boolean isDedicatedServer();

    /** Get names of all operators. */
    public List<String> getOppedPlayerNames();

    /** Get the current difficulty name. */
    public String getDifficulty();

    /** Stop the server. */
    public void stopServer();

    /** Check whether the server is in online mode. */
    public boolean isServerInOnlineMode();

    /** Get a global trigger by its type. */
    public mchorse.mappet.api.scripts.user.triggers.IScriptTrigger getGlobalTrigger(String type);

    /** Get all registered dimension IDs. */
    public List<String> getRegisteredDimensions();

    /**
     * Get global (server) states.
     *
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    if (states.getNumber("total_money_earned") > 1000000000)
     *    {
     *        // Give all players an achievement or something...
     *    }
     * }</pre>
     */
    public IMappetStates getStates();

    /**
     * Check if an entity with given UUID exists.
     *
     * <pre>{@code
     *    if (c.getServer().entityExists("29a91933-86f2-4683-8a87-218084d8c927"))
     *    {
     *        // Do something...
     *    }
     * }</pre>
     *
     * @param uuid The UUID of the entity to check for existence.
     * @return true if an entity with the specified UUID exists, false otherwise.
     */
    public boolean entityExists(String uuid);

    /**
     * Execute a script with a given script name and the default function "main".
     *
     * <pre>{@code
     *    c.getServer().executeScript("example_script.js");
     * }</pre>
     *
     * @param scriptName The name of the script to execute.
     */
    public void executeScript(String scriptName);

    /**
     * Execute a script with a given script name and a specified function.
     *
     * <pre>{@code
     *    c.getServer().executeScript("example_script.js", "custom_function");
     * }</pre>
     *
     * @param scriptName The name of the script to execute.
     * @param function The name of the function within the script to execute.
     */
    public void executeScript(String scriptName, String function);

    /**
     * Execute a script with a given script name, a specified function and arguments.
     *
     * <pre>{@code
     * c.getServer().executeScript("example_script.js", "func_with_context", c, 1, 2, 3);
     * c.getServer().executeScript("example_script.js", "func_without_context", 1, 2, 3);
     *
     * // example_script.js
     * function func_with_context(c, arg1, arg2, arg3)
     * {
     *     c.send("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     *
     * function func_without_context(arg1, arg2, arg3)
     * {
     *     print("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     * }</pre>
     *
     * @param scriptName The name of the script to execute.
     * @param function The name of the function within the script to execute.
     * @param args The arguments to pass to the function.
     */
    void executeScript(String scriptName, String function, Object... args);

    /**
     * Simple Voice Chat manager for the server, or {@code null} if Simple
     * Voice Chat is not installed on the server.
     *
     * <p>When installed, check {@code isAvailable()} to see whether its voice
     * server is currently running.</p>
     *
     * <pre>{@code
     * var vc = c.getServer().getVoiceChat();
     *
     * if (vc.isAvailable()) {
     *     var group = vc.createGroup("Отряд");
     *     c.getSubject().getVoiceChat().joinGroup(group);
     * }
     * }</pre>
     */
    IScriptVoiceChat getVoiceChat();

    /* Custom content API */

    public java.util.List<mchorse.mappet.api.scripts.user.content.IScriptCustomCommand> getCustomCommands();
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand getCustomCommand(String label);
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand createCustomCommand(String name);
    public boolean removeCustomCommand(String name);
    public void applyCustomCommands();
    public mchorse.mappet.api.scripts.user.content.IScriptCommandManager getCommands();

    /** Reload custom blocks, items and recipes from disk. */
    public void reloadCustomContent();
    public void reloadCustomBlocks();
    public void reloadCustomItems();

    public java.util.List<String> getRecipeIds();
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe getRecipe(String id);
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe createRecipe(String id);
    public boolean removeRecipe(String id);
    public mchorse.mappet.api.scripts.user.content.IScriptRecipeManager getRecipes();

    public boolean saveDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player);
    public boolean loadDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player, boolean global);
    public boolean hasDataSlot(String id);
    public java.util.List<String> getDataSlotIds();
    public boolean deleteDataSlot(String id);
    public mchorse.mappet.api.scripts.user.content.IScriptDataSlots getDataSlots();
}