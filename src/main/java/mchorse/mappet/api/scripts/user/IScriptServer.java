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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mcServer = c.getServer().getMinecraftServer();
     *
     *     c.send("Minecraft server: " + mcServer);
     * }
     * }</pre>
     *
     * @return underlying Minecraft server instance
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var nether = c.getServer().getWorld("minecraft:the_nether");
     *
     *     if (nether !== null)
     *     {
     *         c.send("Nether time: " + nether.getTime());
     *     }
     * }
     * }</pre>
     *
     * @param dimensionKey dimension registry key
     * @return loaded world, or {@code null}
     */
    public IScriptWorld getWorld(String dimensionKey);

    /**
     * Get all currently loaded worlds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var worlds = c.getServer().getWorlds();
     *
     *     for (var i = 0; i < worlds.size(); i++)
     *     {
     *         c.send("Loaded dimension: " + worlds.get(i).getDimensionId());
     *     }
     * }
     * }</pre>
     *
     * @return list of loaded worlds
     */
    public List<IScriptWorld> getWorlds();

    /**
     * Execute a command as the server console (permission level 4).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getServer().executeCommand("/time set day");
     *
     *     c.send("Executed commands: " + result);
     * }
     * }</pre>
     *
     * @return number of successful command executions
     */
    public int executeCommand(String command);

    /**
     * Execute a command in the given world at the given position with
     * permission level 4.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getServer().executeCommand(c.getWorld(), 0, 64, 0, "/summon minecraft:lightning_bolt");
     *
     *     c.send("Executed commands: " + result);
     * }
     * }</pre>
     *
     * @return number of successful command executions
     */
    public int executeCommand(IScriptWorld world, double x, double y, double z, String command);

    /**
     * Check whether a player (online or known to the user cache) is an operator.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().isOp("Notch"))
     *     {
     *         c.send("Notch is an operator");
     *     }
     * }
     * }</pre>
     *
     * @param username player username
     * @return true if the player is an operator
     */
    public boolean isOp(String username);

    /**
     * Alias for {@link #isOp(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().isPlayerOp("Notch"))
     *     {
     *         c.send("Notch is an operator");
     *     }
     * }
     * }</pre>
     *
     * @param username player username
     * @return true if the player is an operator
     */
    public default boolean isPlayerOp(String username)
    {
        return this.isOp(username);
    }

    /**
     * Grant or revoke operator status to a player by username.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var changed = c.getServer().setOp("Notch", true);
     *
     *     c.send("Operator status changed: " + changed);
     * }
     * }</pre>
     *
     * @param username player username
     * @param op true to grant operator status, false to revoke it
     * @return whether the player profile was found and updated
     */
    public boolean setOp(String username, boolean op);

    /**
     * Get an online player by their UUID string, or null if not online/invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getServer().getPlayerByUuid("29a91933-86f2-4683-8a87-218084d8c927");
     *
     *     if (player !== null)
     *     {
     *         c.send("Online: " + player.getName());
     *     }
     * }
     * }</pre>
     *
     * @param uuid player UUID string
     * @return online player, or {@code null}
     */
    public IScriptPlayer getPlayerByUuid(String uuid);

    /**
     * Get the number of online players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Players online: " + c.getServer().getPlayerCount() + "/" + c.getServer().getMaxPlayers());
     * }
     * }</pre>
     *
     * @return online player count
     */
    public int getPlayerCount();

    /**
     * Get the maximum number of players allowed on the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Server capacity: " + c.getServer().getMaxPlayers());
     * }
     * }</pre>
     *
     * @return maximum player count
     */
    public int getMaxPlayers();

    /**
     * Save all worlds and player data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().saveAll())
     *     {
     *         c.send("World and player data saved");
     *     }
     * }
     * }</pre>
     *
     * @return whether the save succeeded
     */
    public boolean saveAll();

    /**
     * Set server difficulty: {@code "peaceful"}, {@code "easy"},
     * {@code "normal"} or {@code "hard"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().setDifficulty("hard");
     *     c.send("Difficulty: " + c.getServer().getDifficulty());
     * }
     * }</pre>
     *
     * @param difficulty difficulty name
     */
    public void setDifficulty(String difficulty);

    /**
     * Lock or unlock the server difficulty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().setDifficultyLocked(true);
     *     c.send("Difficulty locked: " + c.getServer().isDifficultyLocked());
     * }
     * }</pre>
     *
     * @param locked true to lock the difficulty, false to unlock it
     */
    public void setDifficultyLocked(boolean locked);

    /**
     * Whether the world is in hardcore mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().isHardcore())
     *     {
     *         c.send("This world is in hardcore mode");
     *     }
     * }
     * }</pre>
     *
     * @return true if the world is in hardcore mode
     */
    public boolean isHardcore();

    /**
     * Whether difficulty is locked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Difficulty locked: " + c.getServer().isDifficultyLocked());
     * }
     * }</pre>
     *
     * @return true if the difficulty is locked
     */
    public boolean isDifficultyLocked();

    /**
     * Schedule a script with the default function to run after the given delay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Run "main" function of script "announcer" after 5 seconds (100 ticks)
     *     c.getServer().scheduleScript("announcer", "main", 100);
     * }
     * }</pre>
     *
     * @param script script ID/filename
     * @param function function name in the script
     * @param delayTicks delay in ticks
     */
    public void scheduleScript(String script, String function, int delayTicks);

    /**
     * Schedule a script with arguments to run after the given delay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Run "give" function of script "reward" after 2 seconds with two arguments
     *     c.getServer().scheduleScript("reward", "give", 40, 2, "diamond");
     * }
     * }</pre>
     *
     * @param script script ID/filename
     * @param function function name in the script
     * @param delayTicks delay in ticks
     * @param args arguments passed to the scheduled function
     */
    public void scheduleScript(String script, String function, int delayTicks, Object... args);

    /**
     * Get or create a scripted boss bar with the given id.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("raid");
     *
     *     bar.setTitle("Raid in progress");
     *     bar.setProgress(1.0);
     *     bar.addAllPlayers();
     * }
     * }</pre>
     *
     * @param id unique boss bar id
     * @return scripted boss bar
     */
    public IScriptBossBar getBossBar(String id);

    /**
     * Remove a scripted boss bar by id.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().removeBossBar("raid"))
     *     {
     *         c.send("Boss bar removed");
     *     }
     * }
     * }</pre>
     *
     * @param id boss bar id
     * @return whether the boss bar existed and was removed
     */
    public boolean removeBossBar(String id);

    /**
     * Get ids of all scripted boss bars.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Boss bars: " + c.getServer().getBossBarIds());
     * }
     * }</pre>
     *
     * @return list of boss bar ids
     */
    public List<String> getBossBarIds();

    /**
     * Get the server scoreboard wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var board = c.getServer().getScoreboard();
     *
     *     board.createObjective("kills", "playerKillCount", "Kills");
     *     board.displaySidebar("kills");
     * }
     * }</pre>
     *
     * @return server scoreboard wrapper
     */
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

    /**
     * Check whether this server is a singleplayer integrated server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Singleplayer: " + c.getServer().isSinglePlayer());
     * }
     * }</pre>
     *
     * @return true for an integrated singleplayer server
     */
    public boolean isSinglePlayer();

    /**
     * Check whether this server is a dedicated server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().isDedicatedServer())
     *     {
     *         c.send("Running on a dedicated server");
     *     }
     * }
     * }</pre>
     *
     * @return true for a dedicated server
     */
    public boolean isDedicatedServer();

    /**
     * Get names of all operators.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Operators: " + c.getServer().getOppedPlayerNames());
     * }
     * }</pre>
     *
     * @return list of operator usernames
     */
    public List<String> getOppedPlayerNames();

    /**
     * Get the current difficulty name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Current difficulty: " + c.getServer().getDifficulty());
     * }
     * }</pre>
     *
     * @return difficulty name
     */
    public String getDifficulty();

    /**
     * Stop the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().stopServer();
     * }
     * }</pre>
     */
    public void stopServer();

    /**
     * Check whether the server is in online mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Online mode: " + c.getServer().isServerInOnlineMode());
     * }
     * }</pre>
     *
     * @return true if the server authenticates players with Mojang
     */
    public boolean isServerInOnlineMode();

    /**
     * Get a global trigger by its type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     if (trigger !== null)
     *     {
     *         c.send("Trigger has " + trigger.getBlocks().size() + " block(s)");
     *     }
     * }
     * }</pre>
     *
     * @param type global trigger type
     * @return global trigger, or {@code null} when not registered
     */
    public mchorse.mappet.api.scripts.user.triggers.IScriptTrigger getGlobalTrigger(String type);

    /**
     * Get all registered dimension IDs.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var dimension in c.getServer().getRegisteredDimensions())
     *     {
     *         c.send("Dimension: " + dimension);
     *     }
     * }
     * }</pre>
     *
     * @return list of dimension registry keys
     */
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

    /**
     * Get script wrappers for all user-defined server commands configured on
     * the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var commands = c.getServer().getCustomCommands();
     *
     *     for each (var command in commands)
     *     {
     *         c.send("/" + command.getName() + " - " + command.getUsage());
     *     }
     * }
     * }</pre>
     *
     * @return list of custom command wrappers
     */
    public java.util.List<mchorse.mappet.api.scripts.user.content.IScriptCustomCommand> getCustomCommands();

    /**
     * Find a custom command by its main label or alias.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = c.getServer().getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Usage: " + command.getUsage());
     *     }
     * }
     * }</pre>
     *
     * @param label command main name or alias
     * @return matching command wrapper, or {@code null} when not found
     */
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand getCustomCommand(String label);

    /**
     * Create a new custom command with the given main name, or return null when
     * it already exists or the name is invalid. Call
     * {@link #applyCustomCommands()} afterwards to persist the changes and
     * rebuild the command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = c.getServer().createCustomCommand("spawnvote");
     *
     *     if (command !== null)
     *     {
     *         command.setPermissionLevel(0);
     *         command.setCooldown(600);
     *         c.getServer().applyCustomCommands();
     *     }
     * }
     * }</pre>
     *
     * @param name main command name
     * @return created command wrapper, or {@code null}
     */
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand createCustomCommand(String name);

    /**
     * Remove a custom command by its main name or alias. Call
     * {@link #applyCustomCommands()} afterwards to persist the changes and
     * rebuild the command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().removeCustomCommand("spawnvote"))
     *     {
     *         c.getServer().applyCustomCommands();
     *         c.send("Command removed");
     *     }
     * }
     * }</pre>
     *
     * @param name main command name or alias
     * @return whether the command existed and was removed
     */
    public boolean removeCustomCommand(String name);

    /**
     * Persist custom command changes, rebuild the server command tree and
     * synchronize the updated command list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = c.getServer().getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.setCooldown(200);
     *         c.getServer().applyCustomCommands();
     *     }
     * }
     * }</pre>
     */
    public void applyCustomCommands();

    /**
     * Get the custom command manager, which can list, create, remove and apply
     * user-defined server commands.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var commands = c.getServer().getCommands();
     *     var command = commands.create("spawnvote");
     *
     *     if (command !== null)
     *     {
     *         command.setPermissionLevel(0);
     *         commands.apply();
     *     }
     * }
     * }</pre>
     *
     * @return custom command manager
     */
    public mchorse.mappet.api.scripts.user.content.IScriptCommandManager getCommands();

    /**
     * Reload custom blocks, items and recipes from disk.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().reloadCustomContent();
     *     c.send("Custom content reloaded");
     * }
     * }</pre>
     */
    public void reloadCustomContent();

    /**
     * Reload custom block definitions from disk, activate any new custom blocks
     * and synchronize them with clients.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().reloadCustomBlocks();
     *     c.send("Custom blocks reloaded");
     * }
     * }</pre>
     */
    public void reloadCustomBlocks();

    /**
     * Reload custom item definitions from disk, activate any new custom items
     * and refresh existing custom item stacks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().reloadCustomItems();
     *     c.send("Custom items reloaded");
     * }
     * }</pre>
     */
    public void reloadCustomItems();

    /**
     * Get definition IDs of all custom recipes from
     * {@code config/mappet/recipes}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in c.getServer().getRecipeIds())
     *     {
     *         c.send("Recipe: " + id);
     *     }
     * }
     * }</pre>
     *
     * @return list of recipe definition IDs
     */
    public java.util.List<String> getRecipeIds();

    /**
     * Get a custom recipe by its definition ID, or null when it doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = c.getServer().getRecipe("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Result: " + recipe.getResult());
     *     }
     * }
     * }</pre>
     *
     * @param id recipe definition ID
     * @return recipe wrapper, or {@code null}
     */
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe getRecipe(String id);

    /**
     * Create a new unsaved custom recipe with the given ID, or null when the ID
     * is empty or a recipe with that ID already exists. Call
     * {@link mchorse.mappet.api.scripts.user.content.IScriptRecipe#save()} to
     * persist it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = c.getServer().createRecipe("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setType("crafting");
     *         recipe.setResult("minecraft:diamond_pickaxe");
     *         recipe.setIngredient(0, "minecraft:diamond");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param id new recipe definition ID
     * @return created recipe wrapper, or {@code null}
     */
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe createRecipe(String id);

    /**
     * Remove a custom recipe by its ID and synchronize the recipe list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().removeRecipe("ruby_pickaxe"))
     *     {
     *         c.send("Recipe removed");
     *     }
     * }
     * }</pre>
     *
     * @param id recipe definition ID
     * @return whether the recipe existed and was removed
     */
    public boolean removeRecipe(String id);

    /**
     * Get the custom recipe manager for listing, creating and removing custom
     * recipes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipes = c.getServer().getRecipes();
     *
     *     c.send("Recipes: " + recipes.getIds());
     * }
     * }</pre>
     *
     * @return custom recipe manager
     */
    public mchorse.mappet.api.scripts.user.content.IScriptRecipeManager getRecipes();

    /**
     * Save the given player's states and inventory into a data slot. Data slots
     * are shared with the {@code /mp data save|load} command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && c.getServer().saveDataSlot("checkpoint_1", player))
     *     {
     *         c.send("Game saved!");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @param player player whose data should be saved
     * @return whether the slot was saved
     */
    public boolean saveDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player);

    /**
     * Load a data slot into the given player. When {@code global} is true,
     * global server states from the slot are restored as well.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && c.getServer().loadDataSlot("checkpoint_1", player, false))
     *     {
     *         c.send("Player data loaded");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @param player player into which the data should be loaded
     * @param global whether to restore global server states from the slot
     * @return whether the slot existed and was loaded
     */
    public boolean loadDataSlot(String id, mchorse.mappet.api.scripts.user.entities.IScriptPlayer player, boolean global);

    /**
     * Check whether a data save slot with the given ID exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().hasDataSlot("checkpoint_1"))
     *     {
     *         c.send("Checkpoint exists");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @return true if the slot exists
     */
    public boolean hasDataSlot(String id);

    /**
     * Get IDs of all existing data save slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in c.getServer().getDataSlotIds())
     *     {
     *         c.send("Save slot: " + id);
     *     }
     * }
     * }</pre>
     *
     * @return list of data slot IDs
     */
    public java.util.List<String> getDataSlotIds();

    /**
     * Delete a data save slot by its ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().deleteDataSlot("checkpoint_1"))
     *     {
     *         c.send("Save slot deleted");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @return whether the slot existed and was deleted
     */
    public boolean deleteDataSlot(String id);

    /**
     * Get the data save slot manager, which can save, load, list and delete
     * player data slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slots = c.getServer().getDataSlots();
     *
     *     c.send("Data slots: " + slots.getIds());
     * }
     * }</pre>
     *
     * @return data slot manager
     */
    public mchorse.mappet.api.scripts.user.content.IScriptDataSlots getDataSlots();
}