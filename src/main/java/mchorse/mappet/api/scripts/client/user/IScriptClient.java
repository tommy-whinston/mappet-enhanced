package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side view of the local game client.
 */
public interface IScriptClient
{
    IScriptWorld getWorld();

    MinecraftClient getMinecraft();

    /** Current latency to the server in milliseconds (0 in singleplayer). */
    int getPing();

    /** Server address, or an empty string in singleplayer. */
    String getServerAddress();

    /** Whether the client is in singleplayer. */
    boolean isSingleplayer();

    /** Number of players currently listed in the tab list. */
    int getPlayerCount();

    /**
     * Client states, stored locally in {@code config/mappet/states/} for the
     * current server or singleplayer world.
     */
    IMappetStates getStates();

    /**
     * Executes the {@code main} function of another client script locally.
     *
     * @param scriptName client script's ID/filename.
     */
    void executeScript(String scriptName);

    /**
     * Executes a function of another client script locally.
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

    /** Gets the local camera controls for rotation, shaking, and entity tracking. */
    IMinecraftCamera getCamera();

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

    /** Gets controls for rendering the main hand ({@code 0}) or offhand ({@code 1}). */
    IMinecraftArmRender getArmRender(int hand);

    /** Resets transforms, scale and visibility of all vanilla HUD elements. */
    void resetAllMinecraftHUDs();

    /**
     * Displays a fresh local copy of a scene from the synced HUD library.
     * Calling this for an already displayed scene refreshes it.
     *
     * @param id HUD scene ID/filename.
     * @return whether the scene was displayed.
     */
    boolean setupHUD(String id);

    /**
     * Changes a morph in a displayed HUD scene or in the local library.
     *
     * @param id HUD scene ID/filename.
     * @param index morph index in the scene.
     * @param morph replacement morph.
     */
    void changeHUDMorph(String id, int index, AbstractMorph morph);

    /** NBT overload of {@link #changeHUDMorph(String, int, AbstractMorph)}. */
    void changeHUDMorph(String id, int index, INBTCompound morph);

    /**
     * Closes the specified scene, or all locally displayed scenes if ID is null or empty.
     *
     * @return whether any scene was closed.
     */
    boolean closeHUD(String id);

    /** Closes all HUD scenes displayed by client scripts. */
    default void closeAllHUD()
    {
        this.closeHUD(null);
    }

    /** Gets the active local UI context, or {@code null} if none is available. */
    IMappetUIContext getUIContext();

    /**
     * Opens a Mappet UI locally on this client. The handler is taken from the
     * builder, or from the current client script when the builder has no handler.
     */
    void openUI(IMappetUIBuilder builder);

    /** Closes the locally open Mappet UI, if there is one. */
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
