package mchorse.mappet.api.scripts.user.entities;

import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatPlayer;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Set;

/**
 * Player entity interface.
 *
 * <p>This interface represents a player entity.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        if (c.getSubject().isPlayer())
 *        {
 *            // Do something with the player...
 *        }
 *    }
 * }</pre>
 */
public interface IScriptPlayer extends IScriptEntity
{
    /**
     * Get MinecraftClient player entity instance. <b>BEWARE:</b> you need to know the
     * MCP mappings in order to directly call methods on this instance!
     */
    public ServerPlayerEntity getMinecraftPlayer();

    /**
     * Get player's game mode.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var player = c.getSubject();
     *    var gamemode = player.getGameMode();
     *
     *    if (gamemode === 0)
     *    {
     *        player.send("You're in survival mode!");
     *    }
     * }</pre>
     *
     * @return Player's game mode as an integer, <code>0</code> is survival, <code>1</code>
     * is creative, <code>2</code> is adventure , and <code>3</code> is spectator.
     */
    public int getGameMode();

    /**
     * Set player's game mode.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var player = c.getSubject();
     *    var gamemode = c.getSubject().getGameMode();
     *
     *    // When player exits the mining region, set their game mode back to adventure
     *    if (gamemode === 0 && !player.getStates().has("region.mining_factory"))
     *    {
     *        player.setGameMode(2);
     *    }
     * }</pre>
     *
     * @param gameMode Player's game mode <code>0</code> is survival, <code>1</code>
     * is creative, <code>2</code> is adventure , and <code>3</code> is spectator.
     */
    public void setGameMode(int gameMode);

    /**
     * Get player's inventory.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getInventory();
     *    var item = mappet.createItem("minecraft:diamond_sword");
     *
     *    // This will change the first slot in the hotbar to a diamond sword
     *    inventory.setStack(0, item);
     * }</pre>
     */
    public IScriptInventory getInventory();

    /**
     * Get player's ender chest inventory.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getEnderChest();
     *    var item = mappet.createItem("minecraft:diamond_sword");
     *
     *    // This will change the first slot in player's ender chest to a diamond sword
     *    inventory.setStack(0, item);
     * }</pre>
     */
    public IScriptInventory getEnderChest();

    /**
     * Executes a command as a player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().executeCommand("/kill");
     *    }
     * }</pre>
     */
    public int executeCommand(String command);

    /**
     * Sets the player's spawn point.
     *
     * <pre>{@code
     *   c.getSubject().setSpawnPoint(0, 0, 0);
     * }</pre>
     */
    public void setSpawnPoint(double x, double y, double z);

    /**
     * Sets the player's spawn point in the current dimension with a yaw angle.
     */
    public void setSpawnPoint(double x, double y, double z, float angle);

    /**
     * Sets the player's spawn point with a yaw angle and dimension registry key,
     * for example {@code "minecraft:overworld"} or {@code "minecraft:the_nether"}.
     */
    public void setSpawnPoint(double x, double y, double z, float angle, String dimensionKey);

    /**
     * Gets the player's spawn point.
     *
     * <pre>{@code
     *   var spawnPoint = c.getSubject().getSpawnPoint();
     *   c.send("Spawn point: " + spawnPoint.x + ", " + spawnPoint.y + ", " + spawnPoint.z);
     * }</pre>
     */
    public ScriptVector getSpawnPoint();

    /**
     * Get the registry key of the dimension where the player's spawn point is
     * located, for example {@code "minecraft:overworld"}.
     */
    public String getSpawnPointDimension();

    /**
     * Get the yaw angle of the player's spawn point.
     */
    public float getSpawnPointAngle();

    /**
     * Get the player's remaining air in ticks.
     */
    public int getAir();

    /**
     * Set the player's remaining air in ticks.
     */
    public void setAir(int ticks);

    /**
     * Get the player's maximum air.
     */
    public int getMaxAir();

    /**
     * Get the player's exhaustion value.
     */
    public float getExhaustion();

    /**
     * Set the player's exhaustion value.
     */
    public void setExhaustion(float value);

    /**
     * Enable or disable flying for this player without changing whether flight
     * is allowed.
     */
    public void setFlying(boolean flying);

    /**
     * Whether this player is allowed to fly (may-fly ability).
     */
    public boolean isFlyingAllowed();

    /**
     * Returns if the player is flying.
     *
     * <pre>{@code
     *    function main(c) {
     *        c.send("Is the player flying? " + c.getSubject().isFlying());
     *    }
     * }</pre>
     */
    public boolean isFlying();

    /**
     * Returns if the walk speed of the player.
     *
     * <pre>{@code
     *    function main(c) {
     *        c.send("The walk speed of the player is: " + c.getSubject().getWalkSpeed());
     *    }
     * }</pre>
     */
    public float getWalkSpeed();

    /**
     * Allows the player to fly in whatever game mode they're in.
     *
     * <pre>{@code
     * c.getSubject().setFlyingEnabled(true);
     * }</pre>
     *
     * @param enabled Whether the player can fly or not.
     */
    void setFlyingEnabled(boolean enabled);

    /**
     * Returns if the flight speed of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.send("The flight speed of the player is: " + c.getSubject().getFlySpeed());
     *    }
     * }</pre>
     */
    public float getFlySpeed();

    /**
     * Set the walk speed of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().setWalkSpeed(0.5);
     *    }
     * }</pre>
     */
    public void setWalkSpeed(float speed);

    /**
     * Set the flight speed of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().setFlySpeed(0.5);
     *    }
     * }</pre>
     */
    public void setFlySpeed(float speed);

    /**
     * Reset the flight speed of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().resetFlySpeed();
     *    }
     * }</pre>
     */
    public void resetFlySpeed();

    /**
     * Reset the walking speed of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().resetWalkSpeed();
     *    }
     * }</pre>
     */
    public void resetWalkSpeed();

    /**
     * Get cooldown of a particular inventory index of the player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getSubject();
     *     var cooldown = player.getCooldown(40); // tip: 40 is the offhand slot
     *
     *     c.send(The held item cooldown " + ((1 - cooldown) * 100) + " percent expired.");
     * }
     * }</pre>
     */
    public float getCooldown(int inventorySlot);

    /**
     * Get cooldown of a particular inventory index of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *        var item = mappet.createItem("minecraft:diamond_sword");
     *        var cooldown = player.getCooldown(item);
     *
     *        c.send(The held item cooldown " + ((1 - cooldown) * 100) + " percent expired.");
     *    }
     * }</pre>
     */
    public float getCooldown(IScriptItemStack item);

    /**
     * Set cooldown of a particular inventory index of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *
     *        player.setCooldown(player.getHotbarIndex(), 100); // tip: 40 is the offhand slot
     *    }
     * }</pre>
     */
    public void setCooldown(int inventorySlot, int ticks);

    /**
     * Set cooldown for given item.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *        var item = mappet.createItem("minecraft:diamond_sword");
     *
     *        player.setCooldown(item, 100);
     *    }
     * }</pre>
     */
    public void setCooldown(IScriptItemStack item, int ticks);

    /**
     * Reset cooldown for given item.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *
     *        player.resetCooldown(player.getMainItemInventoryIndex()); // tip: 40 is the offhand slot
     *    }
     * }</pre>
     */
    public void resetCooldown(int inventorySlot);

    /**
     * Reset cooldown of a particular inventory index of the player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *        var item = mappet.createItem("minecraft:diamond_sword");
     *
     *        player.resetCooldown(item);
     *    }
     * }</pre>
     */
    public void resetCooldown(IScriptItemStack item);

    /**
     * Get the inventory index of main item. Useful for e.g. main hand's cooldown methods.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var player = c.getSubject();
     *
     *        player.setCooldown(player.getHotbarIndex(), 100); //tip: 40 is the offhand slot
     *    }
     * }</pre>
     */
    public int getHotbarIndex();

    /**
     * Set forcefully player's current hotbar inventory index. Acceptable values are <code>0</code> - <code>8</code>.
     */
    public void setHotbarIndex(int slot);

    /**
     * Send a message to this player.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    c.send("I love all my players equally.");
     *    c.getSubject().send("...but between you and me, you're my favorite player ;)");
     * }</pre>
     */
    public void send(String message);

    /**
     * Send a message to this player using text component (like <code>/tellraw</code> command).
     *
     * <pre>{@code
     *    var message = mappet.createCompound();
     *
     *    message.putString("text", "This message displays an item...");
     *    message.putString("color", "gold");
     *    message.setNBT("hoverEvent",'{action:"show_item",value:"{id:\\"minecraft:diamond_hoe\\",Count:1b}"}');
     *
     *    c.getSubject().sendRaw(message);
     * }</pre>
     */
    public void sendRaw(INBT message);

    /**
     * Get player's skin.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var player = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"blockbuster.fred",Skin:"' + player.getSkin() + '",Pose:"dabbing"}');
     *
     *    player.setMorph(morph);
     * }</pre>
     *
     * @return Resource location in format of "minecraft:skins/..." (which can be used in morphs)
     */
    public String getSkin();

    /**
     * Get the local morph that was last set for this player using
     * {@code setLocalMorph()}. This value is stored on the server, so it
     * doesn't include morphs changed directly by client-side scripts.
     * Calling {@code setMorph()} on this player clears it.
     *
     * @return the last local morph, or null if none was set.
     */
    public AbstractMorph getLocalMorph();

    /**
     * Set a morph that is only visible to this player. Unlike
     * {@code setMorph()}, this doesn't change the server-side player and isn't
     * sent to other players: the server only tells this player's client to
     * render the morph locally. The last set morph is remembered on the server
     * and returned by {@code getLocalMorph()}. Calling {@code setMorph()} on
     * this player clears the local morph.
     *
     * <pre>{@code
     *    var player = c.getPlayer();
     *
     *    player.setLocalMorph(mappet.createMorph('{Name:"blockbuster.fred"}'));
     *    player.setLocalMorph(null); // remove the local morph
     * }</pre>
     *
     * @param morph morph to render locally, or null to demorph.
     */
    public void setLocalMorph(AbstractMorph morph);

    /**
     * Set a morph on this player that is visible only to the given viewer.
     * Other players and the server-side player keep their normal appearance.
     * The override is remembered on the server and reapplied when the viewer
     * reconnects, changes dimension or starts tracking this player again.
     * It is saved in the world and survives server restarts.
     * Changing the player's normal morph with {@code setMorph()} clears the
     * override, so the old visible-only morph won't come back. Passing null
     * removes the override and restores the player's normal morph for that
     * viewer.
     *
     * <pre>{@code
     *    var target = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"blockbuster.fred"}');
     *    var viewer = c.getServer().getPlayer("Notch");
     *
     *    target.setMorphVisibleTo(morph, viewer);
     *    target.setMorphVisibleTo(null, viewer); // remove it for that viewer
     * }</pre>
     *
     * @param morph morph to show, or null to remove it for the viewer.
     * @param viewer player who should see this morph.
     */
    public void setMorphVisibleTo(AbstractMorph morph, IScriptPlayer viewer);

    /**
     * Set a morph on this player that is visible only to the given viewers.
     * Other players and the server-side player keep their normal appearance.
     * The overrides are remembered on the server and reapplied when a viewer
     * reconnects, changes dimension or starts tracking this player again.
     * They are saved in the world and survive server restarts.
     * Changing the player's normal morph with {@code setMorph()} clears the
     * overrides. Passing null restores the player's normal morph for those
     * viewers.
     *
     * <pre>{@code
     *    var target = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"blockbuster.fred"}');
     *    var viewers = [c.getServer().getPlayer("Notch"), c.getServer().getPlayer("Steve")];
     *
     *    target.setMorphVisibleTo(morph, viewers);
     *    target.setMorphVisibleTo(null, viewers); // remove it for those viewers
     * }</pre>
     *
     * @param morph morph to show, or null to remove it for the viewers.
     * @param viewers players who should see this morph.
     */
    public void setMorphVisibleTo(AbstractMorph morph, List<IScriptPlayer> viewers);

    /**
     * Send title and subtitle durations (in ticks, <code>20</code> ticks = <code>1</code> second).
     * These must be sent before sending title or subtitle.
     *
     * <p><b>BEWARE</b>: these durations will stay the same until player logs out, so you may want
     * to change them before every time you send title and subtitle.</p>
     *
     * <p>Default values are: fadeIn = <code>10</code> ticks, idle = <code>70</code> ticks,
     * fadeOut = <code>20</code> ticks.</p>
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *
     *    player.sendTitleDurations(5, 10, 5);
     *    player.sendTitle("Quick!");
     *    player.sendSubtitle("Get into cover!");
     * }</pre>
     *
     * @param fadeIn How many ticks it will take for title and subtitle to appear.
     * @param idle For how many ticks will title and subtitle stay after fading in.
     * @param fadeOut How many ticks it will take for title and subtitle to disappear after idling.
     */
    public void sendTitleDurations(int fadeIn, int idle, int fadeOut);

    /**
     * Send the title to this player that will be displayed in the middle of the screen.
     *
     * <pre>{@code
     *    c.getSubject().sendTitle("Hello, world!");
     * }</pre>
     */
    public void sendTitle(String title);

    /**
     * Send the subtitle to this player that will be displayed in the middle of the
     * screen. Title must be sent as well, using {@link #sendTitle(String)}, in order
     * for subtitle to appear.
     *
     * <pre>{@code
     *    c.getSubject().sendTitle("Hello,");
     *    c.getSubject().sendSubtitle("world!");
     * }</pre>
     */
    public void sendSubtitle(String title);

    /**
     * Send a message to this player that will be displayed in action bar. The duration
     * of action bar line is <code>60</code> ticks (<code>3</code> seconds).
     */
    public void sendActionBar(String title);

    /**
     * Send title and subtitle with the given timings in ticks.
     */
    public void sendTitle(String title, String subtitle, int fadeIn, int idle, int fadeOut);

    /**
     * Send title and subtitle from raw JSON text components.
     */
    public void sendTitleRaw(String titleJson, String subtitleJson, int fadeIn, int idle, int fadeOut);

    /**
     * Clear the currently displayed title without resetting the title timings.
     */
    public void clearTitle();

    /**
     * Clear the currently displayed title and reset its timings.
     */
    public void resetTitle();

    /**
     * Send a chat message using a raw JSON text component, for example
     * {@code {"text":"Hello","color":"gold"}}.
     */
    public void sendRaw(String json);

    /**
     * Send an action bar message from a raw JSON text component.
     */
    public void sendActionBarRaw(String json);

    /**
     * Send a tab list header and footer.
     */
    public void sendTabHeaderFooter(String header, String footer);

    /**
     * Alias for {@link #sendTabHeaderFooter(String, String)}.
     */
    public default void sendTabHeader(String header, String footer)
    {
        this.sendTabHeaderFooter(header, footer);
    }

    /**
     * Send a tab list header and footer from raw JSON text components.
     */
    public void sendTabHeaderFooterRaw(String headerJson, String footerJson);

    /**
     * Clear the tab list header and footer.
     */
    public void clearTabHeaderFooter();

    /* XP methods */

    /**
     * Set experience level and amount of points for that level.
     *
     * <pre>{@code
     *    // For more information of how levels work (i.e. how many points per
     *    // level to level up) see this table:
     *    // https://minecraft.fandom.com/wiki/Experience#Leveling_up
     *
     *    // Set player's XP level to 17 and half of the bar (level 17 has
     *    // 42 points in total to level up)
     *    c.getSubject().setXp(17, 21);
     * }</pre>
     *
     * @param level Experience level.
     * @param points Amount of experience points in that particular level.
     */
    public void setXp(int level, int points);

    /**
     * Add experience points to this player. Inputting more points than player's
     * current level can contain will result into leveling up one or more times.
     *
     * <pre>{@code
     *    // For more information of how levels work (i.e. how many points per
     *    // level to level up) see this table:
     *    // https://minecraft.fandom.com/wiki/Experience#Leveling_up
     *
     *    // Add 1000 experience points
     *    c.getSubject().addXp(1000);
     * }</pre>
     *
     * @param points Amount of experience points to add to player.
     */
    public void addXp(int points);

    /**
     * Get player's current experience level.
     *
     * <pre>{@code
     *    // For more information of how levels work (i.e. how many points per
     *    // level to level up) see this table:
     *    // https://minecraft.fandom.com/wiki/Experience#Leveling_up
     *
     *    var s = c.getSubject();
     *
     *    if (s.getXpLevel() < 50)
     *    {
     *        var section = "\u00A7";
     *
     *        // Teleport the player out of the area
     *        s.setPosition(10, 4, -15);
     *        s.send("Come back when you're level" + section + "7 50" + section + "r!");
     *    }
     * }</pre>
     */
    public int getXpLevel();

    /**
     * Get player's experience points in their current level.
     */
    public int getXpPoints();

    /* Hunger */

    public void setHunger(int value);

    public int getHunger();

    public void setSaturation(float value);

    public float getSaturation();

    /* Sounds */

    /**
     * Play a sound event only to this player.
     *
     * <p>For all possible sound event IDs, please refer to either <code>/playsound</code>
     * command, or script editor's sound picker.</p>
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *    var pos = player.getPosition();
     *
     *    player.playSound("minecraft:entity.pig.ambient", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public default void playSound(String event, double x, double y, double z)
    {
        this.playSound(event, x, y, z, 1F, 1F);
    }

    /**
     * Play a sound event only to this player at specific sound channel.
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *    var pos = player.getPosition();
     *
     *    player.playSound("minecraft:entity.pig.ambient", "voice", pos.x, pos.y, pos.z);
     * }</pre>
     */
    public void playSound(String event, String soundCategory, double x, double y, double z);

    /**
     * Play a sound event only to this player with volume and pitch at specific channel.
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *    var pos = player.getPosition();
     *
     *    player.playSound("minecraft:entity.pig.ambient", "voice", pos.x, pos.y, pos.z, 1.0, 0.8);
     * }</pre>
     */
    public void playSound(String event, String soundCategory, double x, double y, double z, float volume, float pitch);

    /**
     * Play a sound event only to this player with volume and pitch.
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *    var pos = player.getPosition();
     *
     *    player.playSound("minecraft:entity.pig.ambient", pos.x, pos.y, pos.z, 1.0, 0.8);
     * }</pre>
     */
    public void playSound(String event, double x, double y, double z, float volume, float pitch);

    /**
     * Stop all playing sound events for this player.
     *
     * <pre>{@code
     *    c.getWorld().stopAllSounds();
     * }</pre>
     */
    public default void stopAllSounds()
    {
        this.stopSound("", "");
    }

    /**
     * Stop specific sound event for this player.
     *
     * <pre>{@code
     *    c.getWorld().stopSound("minecraft:entity.pig.ambient");
     * }</pre>
     */
    public default void stopSound(String event)
    {
        this.stopSound(event, "");
    }

    /**
     * <p>Stop specific sound event in given sound category for this player.</p>
     *
     * <p>For list of sound categories, type into chat
     * <code>/playsound minecraft:entity.pig.ambient</code>, press space, and press
     * Tab key. The list of sounds categories will be displayed.</p>
     *
     * <pre>{@code
     *    c.getWorld().stopSound("minecraft:entity.pig.ambient", "master");
     * }</pre>
     */
    public void stopSound(String event, String category);

    /**
     * Play a sound event to this player stationary.
     *
     * <p>The difference between this method and {@link #playSound(String, double, double, double, float, float)}
     * is that if player will get teleported, the sound will continue playing.</p>
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *
     *    player.playStaticSound("minecraft:block.portal.ambient", 1.0, 0.8);
     *
     *    c.scheduleScript(20, function (c)
     *    {
     *        c.getSubject().setPosition(-15, 4, 561);
     *    });
     * }</pre>
     */
    public void playStaticSound(String event, float volume, float pitch);

    /**
     * Play a sound event to this player stationary at specific channel.
     *
     * <p>The difference between this method and {@link #playSound(String, double, double, double, float, float)}
     * is that if player will get teleported, the sound will continue playing.</p>
     *
     * <pre>{@code
     *    var player = c.getSubject();
     *
     *    player.playStaticSound("minecraft:block.portal.ambient", "voice", 1.0, 0.8);
     *
     *    c.scheduleScript(20, function (c)
     *    {
     *        c.getSubject().setPosition(-15, 4, 561);
     *    });
     * }</pre>
     */
    public void playStaticSound(String event, String soundCategory, float volume, float pitch);

    /* Mappet stuff */


    /**
     * Open UI for this player.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var button = ui.button("Push me").id("button");
     *
     *        // Place a button in the middle of the screen
     *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     */
    public default void openUI(IMappetUIBuilder builder)
    {
        this.openUI(builder, false);
    }

    /**
     * Open UI for this player with default data populated.
     *
     * <p>By default, default data population is disabled, meaning that
     * once the UI was opened, UI context's data will be empty. By enabling
     * default data population, UI context's data gets filled with all
     * component's default data.</p>
     *
     * <p>This is useful when you need to data to be present in the handler
     * at start, so you wouldn't need to do extra checks.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var button = ui.button("Push me").id("button");
     *        var name = ui.textbox("John").id("name");
     *        var lastname = ui.textbox("Smith").id("lastname");
     *
     *        // Place a button in the middle of the screen
     *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *        name.rx(0.5).ry(0.5, 25).wh(80, 20).anchor(0.5);
     *        lastname.rx(0.5).ry(0.5, 50).wh(80, 20).anchor(0.5);
     *
     *        // Open the UI with default data populated
     *        c.getSubject().openUI(ui, true);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *        var data = uiContext.getData();
     *
     *        // If false was passed into openUI as second argument
     *        // Then name or last name wouldn't be immediately populated
     *        // as John Smith
     *        c.send("Your name is: " + data.getString("name") + " " + data.getString("lastname"));
     *    }
     * }</pre>
     */
    public boolean openUI(IMappetUIBuilder builder, boolean defaultData);

    /**
     * Close the user interface.
     *
     * <p>You can use this method to close any GUI that player has opened, inventory,
     * chests, command block menu, Mappet dashboard, etc. However, Mappet won't close
     * the in-game pause menu (to avoid potential griefing).</p>
     */
    public void closeUI();

    /** Make this player spectate the given entity (spectator mode only). */
    public void setSpectating(IScriptEntity entity);

    /** Check whether this player is sleeping. */
    public boolean isSleeping();

    /** Get the player's language code. */
    public String getLanguage();

    /** Ask the client to reload sounds. */
    public void soundUpdate();

    /** Ask the client to refresh the current screen. */
    public void textureUpdate();

    /** Get this player's ping in milliseconds. */
    public int getPing();

    /** Get remaining respawn invulnerability ticks. */
    public int getRespawnInvulnerability();

    /** Send a resource pack to this player. */
    public void loadResourcePack(String url, String hash);

    /**
     * Send a resource pack to this player with required flag and prompt text.
     *
     * @param url resource pack URL
     * @param hash SHA-1 hash of the pack (empty string if unknown)
     * @param required whether the pack is required
     * @param prompt prompt shown to the player
     */
    public void loadResourcePack(String url, String hash, boolean required, String prompt);

    /**
     * Open a container screen backed by the given inventory. The inventory
     * size must be a multiple of 9 between 9 and 54 slots.
     *
     * @return whether the screen was opened.
     */
    public boolean openInventory(IScriptInventory inventory, String title);

    /**
     * Open the container screen of the block entity at the given position
     * (chest, barrel, furnace, etc.).
     *
     * @return whether the screen was opened.
     */
    public boolean openBlockInventory(int x, int y, int z);

    /**
     * Close the currently opened container screen.
     */
    public void closeInventory();

    /**
     * Grant a single criterion of an advancement.
     *
     * @return whether the criterion progress changed.
     */
    public boolean grantAdvancement(String advancementId, String criterion);

    /**
     * Grant all criteria of an advancement.
     *
     * @return whether the advancement is completed after the call.
     */
    public boolean grantAdvancement(String advancementId);

    /**
     * Revoke a single criterion of an advancement.
     *
     * @return whether the criterion progress changed.
     */
    public boolean revokeAdvancement(String advancementId, String criterion);

    /**
     * Revoke all criteria of an advancement.
     *
     * @return whether any criterion was revoked.
     */
    public boolean revokeAdvancement(String advancementId);

    /**
     * Check whether this player has completed the given advancement.
     */
    public boolean hasAdvancement(String advancementId);

    /**
     * Check whether this player has obtained a specific advancement criterion.
     */
    public boolean hasAdvancementCriterion(String advancementId, String criterion);

    /**
     * Unlock a recipe in this player's recipe book.
     *
     * @return number of recipes unlocked (0 if the recipe wasn't found).
     */
    public int unlockRecipe(String recipeId);

    /** Get the server this player is connected to. */
    public IScriptServer getServer();

    /** Check whether this player is currently eating. */
    public boolean isEat();

    /** Check whether this player is currently drinking a potion. */
    public boolean isDrink();

    /** Disconnect this player with the given reason. */
    public void disconnect(String reason);

    /** Set the client perspective (0 first person, 1 third back, 2 third front). */
    public void setPerspective(Integer perspective);

    /** Request the client perspective through a callback. */
    public void getPerspective(java.util.function.Consumer<Object> callback);

    /** Set the client clipboard. */
    public void setClipboard(String text);

    /** Request the client clipboard through a callback. */
    public void getClipboard(java.util.function.Consumer<Object> callback);

    /** Open a web link on the client. */
    public void openWebLink(String address);

    /** Set the client mouse position. */
    public void setMousePosition(int x, int y, boolean insideWindow);

    /** Request the client mouse position through a callback. */
    public void getMousePosition(java.util.function.Consumer<Object> callback, boolean insideWindow);

    /** Set a client setting. */
    public void setSetting(String key, Object value);

    /** Request a client setting through a callback. */
    public void getSetting(String key, java.util.function.Consumer<Object> callback);

    /** Request the client resolution through a callback. */
    public void getResolution(java.util.function.Consumer<Object> callback);

    /** Get the client camera controller. */
    public IMinecraftCamera getCamera();

    /**
     * Get a client HUD element by name (case-insensitive).
     *
     * <p>Available HUD names:</p>
     * <ul>
     *     <li><code>ALL</code> — the whole main HUD (hotbar, status bars, crosshair, experience, etc.)</li>
     *     <li><code>HOTBAR</code> — hotbar slots and items</li>
     *     <li><code>CROSSHAIRS</code> — crosshair</li>
     *     <li><code>HEALTH</code>, <code>ARMOR</code>, <code>FOOD</code>, <code>AIR</code> — health, armor, hunger and air bars (drawn as one block, disabling any of them hides the whole block)</li>
     *     <li><code>EXPERIENCE</code> — experience bar</li>
     *     <li><code>HEALTHMOUNT</code> — ridden mount health</li>
     *     <li><code>JUMPBAR</code> — ridden mount jump bar</li>
     *     <li><code>POTION_ICONS</code> — status effect icons</li>
     *     <li><code>VIGNETTE</code> — screen vignette (fire, blindness, underwater, etc.)</li>
     *     <li><code>PORTAL</code> — portal/nausea overlay</li>
     *     <li><code>TEXT</code> — held item name above the hotbar</li>
     *     <li><code>BOSSHEALTH</code>, <code>BOSSINFO</code> — boss bars (disabling either hides all boss bars)</li>
     *     <li><code>CHAT</code> — chat</li>
     *     <li><code>PLAYER_LIST</code> — tab player list</li>
     *     <li><code>SUBTITLES</code> — sound subtitles</li>
     *     <li><code>DEBUG</code>, <code>FPS_GRAPH</code> — F3 debug overlay and FPS graph (disabling either hides the whole debug HUD)</li>
     * </ul>
     *
     * @param hud HUD name, for example {@code "HOTBAR"}.
     */
    public IMinecraftHUD getMinecraftHUD(String hud);

    /** Get a client hand render controller (0 main hand, 1 off hand). */
    public IMinecraftArmRender getArmRender(int hand);

    /** Reset transforms, scale and visibility of all vanilla HUD elements. */
    public void resetAllMinecraftHUDs();

    /**
     * Send data to this client. The client trigger {@code server_data} runs
     * automatically. Accepts an {@link INBTCompound} or a plain JS object,
     * which is converted to NBT using the same rules as
     * {@link mchorse.mappet.api.scripts.user.factory.IScriptFactory#createCompoundFromJS(Object)}.
     *
     * <pre>{@code
     * c.getPlayer().sendToClient({action: "ping", value: 1});
     * }</pre>
     */
    public void sendToClient(Object data);

    /**
     * Send data to this client with a channel. The client trigger
     * {@code server_data} sees it as {@code c.getValue("channel")}.
     *
     * <pre>{@code
     * c.getSubject().sendToClient("shop:open", {item: "sword"});
     * }</pre>
     */
    public void sendToClient(String channel, Object data);

    /**
     * Get the UI context of currently opened user UI. See {@link IMappetUIContext}
     * for code examples.
     */
    public IMappetUIContext getUIContext();

    /**
     * Returns the faction of the npc as a string
     *
     * <pre>{@code
     * for each (var faction in c.getSubject().getFactions()){
     *    c.send(faction)
     * }
     * }</pre>
     */
    public Set<String> getFactions();

    /** Get entities in the player's world matching a command selector. */
    public java.util.List<IScriptEntity> getEntities(String selector);

    /** Schedule a script function to run after the given delay ticks. */
    public void scheduleScript(String script, String function, int delayTicks);

    /** Schedule a script function with arguments to run after the given delay ticks. */
    public void scheduleScript(String script, String function, int delayTicks, Object... args);

    /** Check whether this player is a server operator. */
    public boolean isOp();

    /** Get this player's permission level (0-4). */
    public int getPermissionLevel();

    /** Check whether this player has at least the given permission level. */
    public boolean hasPermissionLevel(int level);

    /** Get this player's score in the given faction. */
    public int getFactionScore(String id);

    /** Check whether this player belongs to the given faction. */
    public boolean hasFaction(String id);

    /** Set this player's score in the given faction. */
    public void setFactionScore(String id, int score);

    /** Add to this player's score in the given faction. */
    public void addFactionScore(String id, int amount);

    /** Join this player to a faction. */
    public boolean joinFaction(String id);

    /** Remove this player from a faction. */
    public boolean leaveFaction(String id);

    /** Get this player's attitude name toward a faction. */
    public String getFactionAttitude(String id);

    /** Start a quest for this player. */
    public boolean startQuest(String questId);

    /** Get quest state for this player. */
    public String getQuestState(String questId);

    /** Set quest state for this player. */
    public boolean setQuestState(String questId, String state);

    /** Complete a quest for this player. */
    public boolean completeQuest(String questId);

    /** Fail a quest for this player. */
    public boolean failQuest(String questId);

    /** Get IDs of active quests for this player. */
    public java.util.List<String> getActiveQuests();

    /** Get current progress of a quest objective for this player. */
    public double getObjective(String questId, String objectiveId);

    /** Set progress of a quest objective for this player. */
    public double setObjective(String questId, String objectiveId, double value);

    /** Add progress to a quest objective for this player. */
    public double addObjective(String questId, String objectiveId, double amount);

    /** Mark a quest objective completed for this player. */
    public boolean completeObjective(String questId, String objectiveId);

    /** Check whether a quest objective is completed for this player. */
    public boolean isObjectiveComplete(String questId, String objectiveId);

    /* HUD scenes API */

    /**
     * Setup (initiate) an HUD scene for this player.
     *
     * @param id HUD scene's ID/filename.
     */
    public boolean setupHUD(String id);

    /**
     * Change a morph in a HUD scene at given index with given morph.
     *
     * @param id HUD scene's ID/filename.
     * @param index Index of the morph in the scene that should be changed (0 is the first, and so on).
     */
    public void changeHUDMorph(String id, int index, AbstractMorph morph);

    /**
     * Change a morph in a HUD scene at given index with a morph described by given NBT data.
     *
     * @param id HUD scene's ID/filename.
     * @param index Index of the morph in the scene that should be changed (0 is the first, and so on).
     * @param morph NBT data of the morph.
     */
    public void changeHUDMorph(String id, int index, INBTCompound morph);

    /**
     * Close all HUD scenes.
     */
    public default void closeAllHUD()
    {
        this.closeHUD(null);
    }

    /**
     * Close specific HUD scene for this player.
     *
     * @param id HUD scene's ID/filename.
     */
    public void closeHUD(String id);

    /**
     * Get all HUD scenes (including global HUDs) that are currently displayed for this player.
     *
     * <pre>{@code
     *   var player = c.getSubject();
     *   var huds = player.getDisplayedHUDs();
     *   print(huds);
     * }</pre>
     */
    public INBTCompound getDisplayedHUDs();

    /**
     * Get all global HUD scenes that are currently saved on player and displayed for him and other players.
     *
     * <pre>{@code
     *   var player = c.getSubject();
     *   var huds = player.getGlobalDisplayedHUDs();
     *   print(huds);
     * }</pre>
     */
    public INBTCompound getGlobalDisplayedHUDs();


    /**
     * Plays an Aperture scene for this player.
     *
     * <pre>{@code
     * c.getSubject().playScene("scene_name");
     * }</pre>
     *
     * @param sceneName Scene's ID.
     */
    public void playScene(String sceneName);


    /**
     * Plays Aperture scenes for this player.
     *
     * <pre>{@code
     * c.getSubject().stopScene();
     * }</pre>
     */
    public void stopScene();

    /**
     * Voice chat state and controls for this player (Simple Voice Chat), or
     * {@code null} if Simple Voice Chat is not installed on the server.
     *
     * <pre>{@code
     * var vc = c.getSubject().getVoiceChat();
     *
     * vc.setMute(true);
     * c.send("Замучен: " + vc.isMuted());
     * }</pre>
     */
    public IScriptVoiceChatPlayer getVoiceChat();
}