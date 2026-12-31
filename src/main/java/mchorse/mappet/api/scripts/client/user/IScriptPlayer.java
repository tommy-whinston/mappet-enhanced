package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * Client-safe view of the local player.
 *
 * <p>Obtained via {@code c.getPlayer()} in client scripts. It exposes the local
 * player's position, health, inventory, client services (camera, HUD, voice
 * chat) and client-only notifications.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *     var pos = player.getPosition();
 *
 *     c.send("Hello, " + player.getName() + "! HP: " + player.getHp() + "/" + player.getMaxHp());
 *     c.send("Position: " + pos.x + ", " + pos.y + ", " + pos.z);
 *
 *     player.sendActionBar("Game mode: " + player.getGameMode());
 *     player.sendTitle("Welcome!", "Enjoy your stay", 10, 60, 20);
 *     player.showToast("item:minecraft:diamond", "Status", "Health: " + player.getHp());
 *
 *     var resolution = player.getResolutionVector();
 *
 *     c.send("GUI resolution: " + resolution.x + "x" + resolution.y);
 * }
 * }</pre>
 */
public interface IScriptPlayer extends IScriptEntity
{
    /**
     * Local player entity instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mcPlayer = c.getPlayer().getMinecraftPlayer();
     *
     *     c.send("Minecraft player: " + mcPlayer);
     * }
     * }</pre>
     *
     * @return underlying Minecraft client player instance
     */
    ClientPlayerEntity getMinecraftPlayer();

    /**
     * Player's profile name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hello, " + c.getPlayer().getName() + "!");
     * }
     * }</pre>
     *
     * @return player's name
     */
    String getName();

    /**
     * Player's UUID as a string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("UUID: " + c.getPlayer().getUniqueId());
     * }
     * }</pre>
     *
     * @return player's UUID
     */
    String getUniqueId();

    /**
     * Player's position as a script vector ({@code .x}, {@code .y}, {@code .z}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *
     *     c.send("Position: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     *
     * @return player's position
     */
    ScriptVector getPosition();

    /**
     * Player's yaw in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Yaw: " + c.getPlayer().getYaw() + " degrees");
     * }
     * }</pre>
     *
     * @return player's yaw
     */
    float getYaw();

    /**
     * Player's pitch in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Pitch: " + c.getPlayer().getPitch() + " degrees");
     * }
     * }</pre>
     *
     * @return player's pitch
     */
    float getPitch();

    /**
     * World in which the player currently is.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getPlayer().getWorld();
     *
     *     c.send("Dimension: " + world.getDimensionKey());
     * }
     * }</pre>
     *
     * @return player's world
     */
    IScriptWorld getWorld();

    /**
     * Entity the player is currently riding, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mount = c.getPlayer().getMount();
     *
     *     if (mount !== null)
     *     {
     *         c.send("Riding: " + mount.getName());
     *     }
     * }
     * }</pre>
     *
     * @return ridden entity, or null
     */
    IScriptEntity getMount();

    /**
     * Player's health.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     c.send("Health: " + player.getHp() + "/" + player.getMaxHp());
     * }
     * }</pre>
     *
     * @return player's health
     */
    float getHp();

    /**
     * Player's maximum health.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Max health: " + c.getPlayer().getMaxHp());
     * }
     * }</pre>
     *
     * @return player's maximum health
     */
    float getMaxHp();

    /**
     * Player's food level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Food level: " + c.getPlayer().getFoodLevel());
     * }
     * }</pre>
     *
     * @return player's food level
     */
    int getFoodLevel();

    /**
     * Player's saturation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Saturation: " + c.getPlayer().getSaturation());
     * }
     * }</pre>
     *
     * @return player's saturation
     */
    float getSaturation();

    /**
     * Player's experience level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("XP level: " + c.getPlayer().getXpLevel());
     * }
     * }</pre>
     *
     * @return player's experience level
     */
    int getXpLevel();

    /**
     * Player's total experience.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Total experience: " + c.getPlayer().getXpPoints());
     * }
     * }</pre>
     *
     * @return player's total experience points
     */
    int getXpPoints();

    /**
     * Player's armor value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Armor: " + c.getPlayer().getArmor());
     * }
     * }</pre>
     *
     * @return player's armor value
     */
    int getArmor();

    /**
     * Player's remaining air.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Air: " + c.getPlayer().getAir());
     * }
     * }</pre>
     *
     * @return remaining air in ticks
     */
    int getAir();

    /**
     * Currently selected hotbar slot (0-8).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var index = c.getPlayer().getHotbarIndex();
     *
     *     c.send("Selected hotbar slot: " + index);
     * }
     * }</pre>
     *
     * @return selected hotbar slot index
     */
    int getHotbarIndex();

    /**
     * Local player inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Inventory slots: " + inventory.size());
     * }
     * }</pre>
     *
     * @return player's local inventory
     */
    IScriptInventory getInventory();

    /**
     * Item in the main hand.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Main hand: " + stack.getDisplayName() + " x" + stack.getCount());
     * }
     * }</pre>
     *
     * @return item stack in the main hand
     */
    IScriptItemStack getMainItem();

    /**
     * Item in the offhand.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getOffItem();
     *
     *     c.send("Off hand: " + stack.getDisplayName() + " x" + stack.getCount());
     * }
     * }</pre>
     *
     * @return item stack in the offhand
     */
    IScriptItemStack getOffItem();

    /**
     * Sends a chat message to this player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().send("Hello from the client script!");
     * }
     * }</pre>
     *
     * @param message chat message text
     */
    void send(String message);

    /**
     * Player's game mode ID (0 - survival, 1 - creative, etc.).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mode = c.getPlayer().getGameMode();
     *
     *     c.send("Game mode ID: " + mode);
     * }
     * }</pre>
     *
     * @return game mode ID
     */
    int getGameMode();

    /**
     * Get the player's language code.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Language: " + c.getPlayer().getLanguage());
     * }
     * }</pre>
     *
     * @return language code, for example {@code "en_us"}
     */
    String getLanguage();

    /**
     * Reload client sounds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().soundUpdate();
     *     c.send("Reloaded client sounds");
     * }
     * }</pre>
     */
    void soundUpdate();

    /**
     * Refresh the current client screen.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().textureUpdate();
     * }
     * }</pre>
     */
    void textureUpdate();

    /**
     * Set the client perspective.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     player.setPerspective(1);
     *     c.send("Perspective: " + player.getPerspectiveValue());
     * }
     * }</pre>
     *
     * @param perspective perspective ID (0 - first person, 1 - third person back,
     *                    2 - third person front), or null for 0
     */
    void setPerspective(Integer perspective);

    /**
     * Get the client perspective through a callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().getPerspective(function (perspective)
     *     {
     *         c.send("Current perspective: " + perspective);
     *     });
     * }
     * }</pre>
     *
     * @param callback callback that receives the current perspective ID
     */
    void getPerspective(Consumer<Object> callback);

    /**
     * Set the client clipboard.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setClipboard("Hello from Mappet!");
     * }
     * }</pre>
     *
     * @param text text to place into the clipboard
     */
    void setClipboard(String text);

    /**
     * Get the client clipboard through a callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().getClipboard(function (text)
     *     {
     *         c.send("Clipboard: " + text);
     *     });
     * }
     * }</pre>
     *
     * @param callback callback that receives the clipboard text
     */
    void getClipboard(Consumer<Object> callback);

    /**
     * Open a web link.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().openWebLink("https://example.com");
     * }
     * }</pre>
     *
     * @param address URL to open in the default browser
     */
    void openWebLink(String address);

    /**
     * Set the mouse position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setMousePosition(100, 120, true);
     * }
     * }</pre>
     *
     * @param x mouse X coordinate
     * @param y mouse Y coordinate
     * @param insideWindow whether the mouse position is inside the game window
     */
    void setMousePosition(int x, int y, boolean insideWindow);

    /**
     * Get the mouse position through a callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().getMousePosition(function (pos)
     *     {
     *         if (pos !== null)
     *         {
     *             c.send("Mouse position: " + pos.x + ", " + pos.y);
     *         }
     *     }, true);
     * }
     * }</pre>
     *
     * @param callback callback that receives a script vector with mouse coordinates
     * @param insideWindow whether the mouse position is inside the game window
     */
    void getMousePosition(Consumer<Object> callback, boolean insideWindow);

    /**
     * Set a client setting.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setSetting("options.fov", 100);
     * }
     * }</pre>
     *
     * @param key client setting key, for example {@code "options.fov"}
     * @param value new setting value
     */
    void setSetting(String key, Object value);

    /**
     * Get a client setting through a callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().getSetting("options.fov", function (value)
     *     {
     *         c.send("FOV: " + value);
     *     });
     * }
     * }</pre>
     *
     * @param key client setting key, for example {@code "options.fov"}
     * @param callback callback that receives the setting value
     */
    void getSetting(String key, Consumer<Object> callback);

    /**
     * Get the client resolution through a callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().getResolution(function (resolution)
     *     {
     *         c.send("Resolution: " + resolution.x + "x" + resolution.y);
     *     });
     * }
     * }</pre>
     *
     * @param callback callback that receives a script vector with the resolution
     */
    void getResolution(Consumer<Object> callback);

    /**
     * Get the local player's morph, or null if the player isn't morphed.
     * This only reads the morph that is currently rendered on this client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = c.getPlayer().getMorph();
     *
     *     if (morph !== null)
     *     {
     *         c.send("Player is currently morphed");
     *     }
     * }
     * }</pre>
     *
     * @return local player's morph, or null
     */
    AbstractMorph getMorph();

    /**
     * Set the local player's morph. This is client-side only: the morph is
     * rendered locally and isn't sent to the server. Pass null to demorph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *     var changed = c.getPlayer().setMorph(morph);
     *
     *     c.send("Morph changed: " + changed);
     * }
     * }</pre>
     *
     * @return whether the morph was changed.
     */
    boolean setMorph(AbstractMorph morph);

    /**
     * Read-only Simple Voice Chat state of the local player, or {@code null}
     * if Simple Voice Chat is not installed on the client.
     *
     * <p>This is the same client voice chat view as
     * {@code c.getClient().getVoiceChat()}.</p>
     *
     * <pre>{@code
     * var vc = c.getPlayer().getVoiceChat();
     *
     * c.send("Микрофон выключен: " + vc.isMuted());
     * }</pre>
     */
    IScriptClientVoiceChat getVoiceChat();

    /**
     * Item held on the cursor in the currently open container, or null/empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var cursor = c.getPlayer().getCursorItem();
     *
     *     if (cursor !== null && !cursor.isEmpty())
     *     {
     *         c.send("Cursor item: " + cursor.getDisplayName());
     *     }
     * }
     * }</pre>
     *
     * @return item stack on the cursor
     */
    IScriptItemStack getCursorItem();

    /**
     * Remaining cooldown progress (0..1) of the given item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var stack = player.getMainItem();
     *
     *     if (!stack.isEmpty())
     *     {
     *         c.send("Cooldown: " + player.getCooldown(stack));
     *     }
     * }
     * }</pre>
     *
     * @param stack item stack to check
     * @return cooldown progress between 0 and 1
     */
    float getCooldown(IScriptItemStack stack);

    /**
     * Remaining cooldown progress (0..1) of the item in the inventory slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var slot = player.getHotbarIndex();
     *
     *     c.send("Slot cooldown: " + player.getCooldown(slot));
     * }
     * }</pre>
     *
     * @param inventorySlot inventory slot index
     * @return cooldown progress between 0 and 1
     */
    float getCooldown(int inventorySlot);

    /**
     * Attack cooldown progress (0..1).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Attack cooldown: " + c.getPlayer().getAttackCooldown());
     * }
     * }</pre>
     *
     * @return attack cooldown progress between 0 and 1
     */
    float getAttackCooldown();

    /**
     * Whether the player is currently flying with an elytra.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Fall flying: " + c.getPlayer().isFallFlying());
     * }
     * }</pre>
     *
     * @return true if the player is fall flying
     */
    boolean isFallFlying();

    /**
     * Whether the player is currently swimming.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Swimming: " + c.getPlayer().isSwimming());
     * }
     * }</pre>
     *
     * @return true if the player is swimming
     */
    boolean isSwimming();

    /**
     * Experience progress (0..1) within the current level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("XP progress: " + c.getPlayer().getXpProgress());
     * }
     * }</pre>
     *
     * @return experience progress between 0 and 1
     */
    float getXpProgress();

    /**
     * Total accumulated experience.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Total XP: " + c.getPlayer().getTotalXp());
     * }
     * }</pre>
     *
     * @return total experience points
     */
    int getTotalXp();

    /* Local notifications */

    /**
     * Display a local title and subtitle on the client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().sendTitle("Welcome!", "Your adventure begins", 10, 60, 20);
     * }
     * }</pre>
     *
     * @param title title text
     * @param subtitle subtitle text
     * @param fadeInTicks fade-in duration in ticks
     * @param stayTicks duration to stay on screen in ticks
     * @param fadeOutTicks fade-out duration in ticks
     */
    void sendTitle(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks);

    /**
     * Display a local action bar message above the hotbar.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().sendActionBar("Health: " + c.getPlayer().getHp());
     * }
     * }</pre>
     *
     * @param message action bar message text
     */
    void sendActionBar(String message);

    /**
     * Clear any title and subtitle currently displayed on the client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().clearTitle();
     * }
     * }</pre>
     */
    void clearTitle();

    /**
     * Shows a local toast notification. {@code icon} accepts a McLib icon ID
     * or {@code item:<itemId>}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().showToast("item:minecraft:diamond", "Achievement", "Collected a diamond!");
     * }
     * }</pre>
     *
     * @param icon McLib icon ID or {@code item:<itemId>}
     * @param title toast title
     * @param description toast description
     */
    void showToast(String icon, String title, String description);

    /* Direct client getters */

    /**
     * Get the current client perspective ordinal directly: 0 - first person,
     * 1 - third person back, 2 - third person front.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Perspective: " + c.getPlayer().getPerspectiveValue());
     * }
     * }</pre>
     *
     * @return current perspective ordinal
     */
    int getPerspectiveValue();

    /**
     * Get the current client clipboard text directly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Clipboard: " + c.getPlayer().getClipboardValue());
     * }
     * }</pre>
     *
     * @return clipboard text
     */
    String getClipboardValue();

    /**
     * Get the current value of a client setting directly, or null when the
     * setting key is unknown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var value = c.getPlayer().getSettingValue("options.fov");
     *
     *     c.send("FOV: " + value);
     * }
     * }</pre>
     *
     * @param key client setting key, for example {@code "options.fov"}
     * @return current setting value, or null
     */
    Object getSettingValue(String key);

    /**
     * Set a client setting directly and return whether the value was parsed
     * and applied. The same keys as {@link #getSettingKeys()} are supported,
     * for example {@code "options.fov"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getPlayer().setSettingValue("options.fov", 100))
     *     {
     *         c.send("FOV updated");
     *     }
     * }
     * }</pre>
     *
     * @param key client setting key, for example {@code "options.fov"}
     * @param value new setting value
     * @return true if the setting was applied
     */
    boolean setSettingValue(String key, Object value);

    /**
     * Get the list of client setting keys that can be read or changed through
     * this API.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var keys = c.getPlayer().getSettingKeys();
     *
     *     c.send("Available settings: " + keys.size());
     * }
     * }</pre>
     *
     * @return list of setting keys
     */
    List<String> getSettingKeys();

    /**
     * Save the Minecraft client options to disk and return whether saving
     * succeeded.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getPlayer().saveSettings())
     *     {
     *         c.send("Client settings saved");
     *     }
     * }
     * }</pre>
     *
     * @return true if settings were saved
     */
    boolean saveSettings();

    /**
     * Scaled GUI resolution ({@code x}, {@code y}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var resolution = c.getPlayer().getResolutionVector();
     *
     *     c.send("GUI resolution: " + resolution.x + "x" + resolution.y);
     * }
     * }</pre>
     *
     * @return scaled GUI resolution
     */
    ScriptVector getResolutionVector();

    /**
     * Current mouse position in scaled GUI pixels; {@code z} is 1 when inside the window.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mouse = c.getPlayer().getMousePositionNow();
     *
     *     c.send("Mouse: " + mouse.x + ", " + mouse.y + " (inside: " + (mouse.z === 1) + ")");
     * }
     * }</pre>
     *
     * @return mouse position vector
     */
    ScriptVector getMousePositionNow();
}
