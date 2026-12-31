package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.List;
import java.util.Set;

/**
 * Client-side view of the local game client.
 *
 * <p>Obtained with {@code c.getClient()} in client scripts. It exposes the
 * local world, synchronized and local states, HUD overlays, camera, sounds,
 * input hotkeys, scheduling and local UI screens.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var client = c.getClient();
 *     var world = client.getWorld();
 *
 *     if (world === null || !client.isStatesLoaded())
 *     {
 *         return;
 *     }
 *
 *     var states = client.getStates();
 *
 *     states.setNumber("coins", states.getNumber("coins") + 10);
 *     client.flushStates();
 *
 *     var hud = client.createHud("status");
 *
 *     hud.text("Coins: " + states.getNumber("coins"), 10, 10, 0xffffcc00, 1.0);
 *     client.playSound("minecraft:entity.experience_orb.pickup", 1.0, 1.0);
 *
 *     c.send("Ping: " + client.getPing() + " ms, players: " + client.getPlayerCount());
 * }
 * }</pre>
 */
public interface IScriptClient
{
    /**
     * Get the client-side world wrapper for the local client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getClient().getWorld();
     *
     *     c.send("Dimension: " + world.getDimensionKey());
     * }
     * }</pre>
     *
     * @return client world wrapper, or {@code null} when no world is loaded
     */
    IScriptWorld getWorld();

    /**
     * Get the underlying Minecraft client instance. <b>BEWARE:</b> you need to
     * know the Yarn mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var minecraft = c.getClient().getMinecraft();
     *
     *     c.send("Minecraft client: " + minecraft);
     * }
     * }</pre>
     *
     * @return underlying Minecraft client instance
     */
    MinecraftClient getMinecraft();

    /**
     * Current latency to the server in milliseconds (0 in singleplayer).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Ping: " + c.getClient().getPing() + " ms");
     * }
     * }</pre>
     *
     * @return latency in milliseconds
     */
    int getPing();

    /**
     * Server address, or an empty string in singleplayer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Server address: " + c.getClient().getServerAddress());
     * }
     * }</pre>
     *
     * @return server address, or an empty string in singleplayer
     */
    String getServerAddress();

    /**
     * Whether the client is in singleplayer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().isSingleplayer())
     *     {
     *         c.send("Playing in singleplayer");
     *     }
     * }
     * }</pre>
     *
     * @return true when playing in singleplayer
     */
    boolean isSingleplayer();

    /**
     * Number of players currently listed in the tab list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Players in tab list: " + c.getClient().getPlayerCount());
     * }
     * }</pre>
     *
     * @return player count from the tab list
     */
    int getPlayerCount();

    /**
     * Client states synchronized with the server copy stored in the player's
     * NBT. Changes are synced periodically and on explicit {@link #flushStates()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     *
     * @return synchronized client states
     */
    IMappetStates getStates();

    /**
     * Local client states persisted in {@code config/mappet/client_states/}
     * separately for the current server or singleplayer world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getLocalStates();
     *
     *     states.setString("language", "en");
     *     c.send("Language: " + states.getString("language"));
     * }
     * }</pre>
     *
     * @return local client states
     */
    IMappetStates getLocalStates();

    /**
     * Local client states persisted in {@code config/mappet/client_states/}
     * and shared between all servers and worlds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getGlobalStates();
     *
     *     states.setNumber("tutorial_step", 2);
     *     c.send("Tutorial step: " + states.getNumber("tutorial_step"));
     * }
     * }</pre>
     *
     * @return global client states
     */
    IMappetStates getGlobalStates();

    /**
     * Immediately sends the current synchronized client states to the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 150);
     *     c.getClient().flushStates();
     * }
     * }</pre>
     */
    void flushStates();

    /**
     * Whether the server-side client state snapshot has been received.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().isStatesLoaded())
     *     {
     *         c.send("Client states received from server");
     *     }
     * }
     * }</pre>
     *
     * @return true if the client state snapshot has been received
     */
    boolean isStatesLoaded();

    /**
     * Executes the {@code main} function of another client script locally.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().executeScript("example_script.js");
     * }
     * }</pre>
     *
     * @param scriptName client script's ID/filename.
     */
    void executeScript(String scriptName);

    /**
     * Executes a function of another client script locally.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().executeScript("example_script.js", "refresh_hud");
     * }
     * }</pre>
     *
     * @param scriptName client script's ID/filename.
     * @param function function name; {@code main} when empty.
     */
    void executeScript(String scriptName, String function);

    /**
     * Executes a function of another client script locally with arguments.
     *
     * <pre>{@code
     * c.getClient().executeScript("example_script.js", "func_with_context", c, 1, 2, 3);
     * c.getClient().executeScript("example_script.js", "func_without_context", 1, 2, 3);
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
     * @param scriptName client script's ID/filename.
     * @param function function name; {@code main} when empty.
     * @param args arguments passed to the function.
     */
    void executeScript(String scriptName, String function, Object... args);

    /**
     * Gets the local camera controls for rotation, shaking, and entity tracking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setFov(90);
     * }
     * }</pre>
     *
     * @return local client camera controller
     */
    IClientCamera getCamera();

    /* Non-blocking HUD overlays */

    /**
     * Creates and shows a new HUD overlay with an auto-generated ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud();
     *
     *     hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
     *     c.send("Created HUD: " + hud.getId());
     * }
     * }</pre>
     *
     * @return newly created HUD overlay
     */
    IScriptHud createHud();

    /**
     * Creates (or replaces) and shows a HUD overlay with the given ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Wave 1", 10, 10, 0xffffffff, 1.0);
     * }
     * }</pre>
     *
     * @param id HUD overlay ID
     * @return created HUD overlay
     */
    IScriptHud createHud(String id);

    /**
     * Returns a HUD overlay by ID, or {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getHud("status");
     *
     *     if (hud !== null)
     *     {
     *         hud.setVisible(false);
     *     }
     * }
     * }</pre>
     *
     * @param id HUD overlay ID
     * @return HUD overlay with the given ID, or {@code null}
     */
    IScriptHud getHud(String id);

    /**
     * Removes a HUD overlay by ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().removeHud("status"))
     *     {
     *         c.send("HUD overlay removed");
     *     }
     * }
     * }</pre>
     *
     * @param id HUD overlay ID
     * @return true if the HUD overlay existed and was removed
     */
    boolean removeHud(String id);

    /**
     * Removes all script-created HUD overlays.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().createHud("status");
     *     c.getClient().clearHuds();
     * }
     * }</pre>
     */
    void clearHuds();

    /* World-space overlay */

    /**
     * Local world render overlay for shapes, markers and labels.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var overlay = c.getClient().getWorldOverlay();
     *
     *     overlay.line(mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     * }
     * }</pre>
     *
     * @return local world overlay
     */
    IScriptWorldOverlay getWorldOverlay();

    /* Local sounds */

    /**
     * Plays a non-positional local sound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSound("minecraft:block.note_block.bell", 1.0, 1.2);
     *
     *     if (sound !== null)
     *     {
     *         c.send("Playing: " + sound.isPlaying());
     *     }
     * }
     * }</pre>
     *
     * @param soundId sound event registry ID
     * @param volume sound volume
     * @param pitch sound pitch
     * @return sound handle, or {@code null} when the sound ID is invalid
     */
    IScriptSound playSound(String soundId, float volume, float pitch);

    /**
     * Plays a non-positional local sound, optionally looping.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSound("minecraft:block.note_block.bell", 1.0, 1.2, true);
     *
     *     if (sound !== null)
     *     {
     *         c.send("Looping sound: " + sound.isPlaying());
     *     }
     * }
     * }</pre>
     *
     * @param soundId sound event registry ID
     * @param volume sound volume
     * @param pitch sound pitch
     * @param loop true to loop the sound until stopped
     * @return sound handle, or {@code null} when the sound ID is invalid
     */
    IScriptSound playSound(String soundId, float volume, float pitch, boolean loop);

    /**
     * Plays a local sound at the given world position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSoundAt(
     *         "minecraft:entity.creeper.primed", 10, 64, 10, 1.0, 1.0, 16.0);
     *
     *     if (sound !== null)
     *     {
     *         c.send("Playing at position: " + sound.isPlaying());
     *     }
     * }
     * }</pre>
     *
     * @param soundId sound event registry ID
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param z world Z coordinate
     * @param volume sound volume
     * @param pitch sound pitch
     * @param range audible range in blocks
     * @return sound handle, or {@code null} when the sound ID is invalid
     */
    IScriptSound playSoundAt(String soundId, double x, double y, double z, float volume, float pitch, float range);

    /**
     * Plays a local sound at the given world position, optionally looping.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSoundAt(
     *         "minecraft:block.portal.ambient", 10, 64, 10, 1.0, 1.0, 16.0, true);
     *
     *     if (sound !== null)
     *     {
     *         c.send("Looping sound at position: " + sound.isPlaying());
     *     }
     * }
     * }</pre>
     *
     * @param soundId sound event registry ID
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param z world Z coordinate
     * @param volume sound volume
     * @param pitch sound pitch
     * @param range audible range in blocks
     * @param loop true to loop the sound until stopped
     * @return sound handle, or {@code null} when the sound ID is invalid
     */
    IScriptSound playSoundAt(String soundId, double x, double y, double z, float volume, float pitch, float range, boolean loop);

    /* Scheduling */

    /**
     * Schedules a JavaScript callback after the given delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var task = c.getClient().schedule(20, function(c)
     *     {
     *         c.send("One second later");
     *     });
     *
     *     c.send("Ticks left: " + task.getTicksLeft());
     * }
     * }</pre>
     *
     * @param delayTicks delay in ticks before executing the callback
     * @param callback JavaScript function that receives the client event
     * @return task handle
     */
    IScriptTask schedule(int delayTicks, ScriptObjectMirror callback);

    /**
     * Schedules a client script function after the given delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().schedule(60, c.getScript(), "onTimer");
     * }
     *
     * function onTimer(c)
     * {
     *     c.send("Timer fired");
     * }
     * }</pre>
     *
     * @param delayTicks delay in ticks before executing the function
     * @param script client script ID/filename
     * @param function function name; {@code main} when empty
     * @return task handle
     */
    IScriptTask schedule(int delayTicks, String script, String function);

    /**
     * Schedules a repeating JavaScript callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var task = c.getClient().scheduleRepeating(20, 20, 5, function(c)
     *     {
     *         c.send("Tick");
     *     });
     *
     *     c.send("Repeating task started: " + task.getTicksLeft());
     * }
     * }</pre>
     *
     * @param delayTicks initial delay in ticks
     * @param intervalTicks interval between executions in ticks
     * @param repetitions number of executions; negative values repeat forever.
     * @param callback JavaScript function that receives the client event
     * @return task handle
     */
    IScriptTask scheduleRepeating(int delayTicks, int intervalTicks, int repetitions, ScriptObjectMirror callback);

    /* Input */

    /**
     * Check whether a keyboard key is currently held down. Accepts legacy
     * LWJGL2 key codes; codes {@code >= 1000} are routed to the corresponding
     * mouse button.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().isKeyDown(34))
     *     {
     *         c.send("The G key is held down");
     *     }
     * }
     * }</pre>
     *
     * @param keyCode legacy LWJGL2 key code
     * @return true while the key is held down
     */
    boolean isKeyDown(int keyCode);

    /**
     * Check whether a mouse button is currently held down. Button {@code 0} is
     * the left button, {@code 1} is the right button and {@code 2} is the middle
     * button.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().isMouseButtonDown(0))
     *     {
     *         c.send("Left mouse button is held down");
     *     }
     * }
     * }</pre>
     *
     * @param button mouse button index from 0 to 7
     * @return true while the mouse button is held down
     */
    boolean isMouseButtonDown(int button);

    /**
     * Register a dynamic hotkey with an auto-generated ID such as
     * {@code hotkey_1}. When pressed, the given function of the script is
     * executed with event data containing {@code key}, {@code key_name} and
     * {@code down}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey(34, c.getScript(), "onKey", false, false);
     *
     *     c.send("Registered hotkey: " + hotkey.getId());
     * }
     *
     * function onKey(c)
     * {
     *     c.send("G key pressed");
     * }
     * }</pre>
     *
     * @param keyCode legacy LWJGL2 key code
     * @param script script ID/filename to execute
     * @param function function name to execute
     * @param toggle true to also call the function when the key is released
     * @param activeInGui true to trigger the hotkey while a GUI screen is open
     * @return registered hotkey handle
     */
    IClientHotkey registerHotkey(int keyCode, String script, String function, boolean toggle, boolean activeInGui);

    /**
     * Register a dynamic hotkey with an explicit ID, replacing any existing
     * hotkey with the same ID. When pressed, the given function of the script is
     * executed with event data containing {@code key}, {@code key_name} and
     * {@code down}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("menu", 34, c.getScript(), "onKey", false, false);
     *
     *     c.send("Registered hotkey: " + hotkey.getId());
     * }
     *
     * function onKey(c)
     * {
     *     c.send("G key pressed");
     * }
     * }</pre>
     *
     * @param id unique hotkey ID
     * @param keyCode legacy LWJGL2 key code
     * @param script script ID/filename to execute
     * @param function function name to execute
     * @param toggle true to also call the function when the key is released
     * @param activeInGui true to trigger the hotkey while a GUI screen is open
     * @return registered hotkey handle
     */
    IClientHotkey registerHotkey(String id, int keyCode, String script, String function, boolean toggle, boolean activeInGui);

    /**
     * Unregister a dynamic hotkey so it no longer receives input.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("menu", 34, c.getScript(), "onKey", false, false);
     *
     *     c.getClient().unregisterHotkey(hotkey);
     * }
     *
     * function onKey(c)
     * {
     *     c.send("G key pressed");
     * }
     * }</pre>
     *
     * @param hotkey hotkey handle to unregister
     */
    void unregisterHotkey(IClientHotkey hotkey);

    /**
     * Get all currently registered dynamic client hotkeys.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkeys = c.getClient().getHotkeys();
     *
     *     for (var i = 0; i < hotkeys.size(); i++)
     *     {
     *         c.send("Hotkey: " + hotkeys.get(i).getId());
     *     }
     * }
     * }</pre>
     *
     * @return list of registered hotkeys
     */
    List<IClientHotkey> getHotkeys();

    /**
     * Gets controls for a vanilla HUD element by its name (case-insensitive).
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
     * <p>Example:</p>
     * <pre>{@code
     * var hud = c.getClient().getMinecraftHUD("HOTBAR");
     * hud.setRender(false); // hide the hotbar
     * hud.setPosition(0, 20); // move it down by 20 pixels
     * }</pre>
     *
     * @param hud HUD name, for example {@code "HOTBAR"}.
     */
    IMinecraftHUD getMinecraftHUD(String hud);

    /**
     * Gets controls for rendering the main hand ({@code 0}) or offhand ({@code 1}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setRotate(25, 0, 1, 0);
     * }
     * }</pre>
     *
     * @param hand hand index: {@code 0} for the main hand, {@code 1} for the offhand
     * @return arm render controller for the given hand
     */
    IMinecraftArmRender getArmRender(int hand);

    /**
     * Resets transforms, scale and visibility of all vanilla HUD elements.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var client = c.getClient();
     *
     *     client.getMinecraftHUD("HOTBAR").setPosition(0, 20);
     *     client.resetAllMinecraftHUDs();
     * }
     * }</pre>
     */
    void resetAllMinecraftHUDs();

    /**
     * Displays a fresh local copy of a scene from the synced HUD library.
     * Calling this for an already displayed scene refreshes it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().setupHUD("intro"))
     *     {
     *         c.send("HUD scene displayed");
     *     }
     * }
     * }</pre>
     *
     * @param id HUD scene ID/filename.
     * @return whether the scene was displayed.
     */
    boolean setupHUD(String id);

    /**
     * Changes a morph in a displayed HUD scene or in the local library.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *
     *     c.getClient().changeHUDMorph("intro", 0, morph);
     * }
     * }</pre>
     *
     * @param id HUD scene ID/filename.
     * @param index morph index in the scene.
     * @param morph replacement morph.
     */
    void changeHUDMorph(String id, int index, AbstractMorph morph);

    /**
     * NBT overload of {@link #changeHUDMorph(String, int, AbstractMorph)}. The
     * given compound is converted into a morph; invalid morph NBT is ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.toNBT(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *
     *     if (morph !== null)
     *     {
     *         c.getClient().changeHUDMorph("intro", 0, morph);
     *     }
     * }
     * }</pre>
     *
     * @param id HUD scene ID/filename.
     * @param index morph index in the scene.
     * @param morph replacement morph as an NBT compound.
     */
    void changeHUDMorph(String id, int index, INBTCompound morph);

    /**
     * Closes the specified scene, or all locally displayed scenes if ID is null or empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().closeHUD("intro"))
     *     {
     *         c.send("HUD scene closed");
     *     }
     * }
     * }</pre>
     *
     * @return whether any scene was closed.
     */
    boolean closeHUD(String id);

    /**
     * Closes all HUD scenes displayed by client scripts.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().closeAllHUD();
     * }
     * }</pre>
     */
    default void closeAllHUD()
    {
        this.closeHUD(null);
    }

    /**
     * IDs of all currently displayed HUD scenes (server and client).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ids = c.getClient().getHUDIds();
     *
     *     for each (var id in ids)
     *     {
     *         c.send("HUD scene: " + id);
     *     }
     * }
     * }</pre>
     *
     * @return set of displayed HUD scene IDs
     */
    Set<String> getHUDIds();

    /**
     * Check whether a HUD scene with the given ID is currently displayed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().isHUDShown("intro"))
     *     {
     *         c.send("Intro HUD is on screen");
     *     }
     * }
     * }</pre>
     *
     * @param id HUD scene ID/filename
     * @return true if the HUD scene is currently displayed
     */
    boolean isHUDShown(String id);

    /**
     * Closes only HUD scenes displayed by client scripts.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getClient().closeClientHUDs();
     * }
     * }</pre>
     */
    default void closeClientHUDs()
    {
        this.closeHUD(null);
    }

    /**
     * Gets the active local UI context, or {@code null} if none is available.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext !== null)
     *     {
     *         c.send("Last changed field: " + uiContext.getLast());
     *     }
     * }
     * }</pre>
     *
     * @return active local UI context, or {@code null}
     */
    IMappetUIContext getUIContext();

    /**
     * Opens a Mappet UI locally on this client. The handler is taken from the
     * builder, or from the current client script when the builder has no handler.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Press me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     *
     * @param builder UI builder to display
     */
    void openUI(IMappetUIBuilder builder);

    /**
     * Opens a Mappet UI locally, optionally skipping default component data
     * population.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("Steve", 32).id("name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *
     *     var opened = c.getClient().openUI(ui, true);
     *
     *     c.send("UI opened: " + opened);
     * }
     * }</pre>
     *
     * @param builder UI builder to display
     * @param defaultData true to populate default component values into UI data
     * @return whether the UI was opened.
     */
    boolean openUI(IMappetUIBuilder builder, boolean defaultData);

    /**
     * Closes the locally open Mappet UI, if there is one.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getClient().getUIContext() !== null)
     *     {
     *         c.getClient().closeUI();
     *     }
     * }
     * }</pre>
     */
    void closeUI();

    /**
     * Read-only Simple Voice Chat state of the local client, or {@code null}
     * if Simple Voice Chat is not installed on the client.
     *
     * <p>When installed, check {@code isAvailable()} to see whether Simple
     * Voice Chat's client API has initialized.</p>
     *
     * <pre>{@code
     * var vc = c.getClient().getVoiceChat();
     *
     * if (vc.isAvailable() && vc.isMuted()) {
     *     c.send("Микрофон выключен");
     * }
     * }</pre>
     */
    IScriptClientVoiceChat getVoiceChat();
}
