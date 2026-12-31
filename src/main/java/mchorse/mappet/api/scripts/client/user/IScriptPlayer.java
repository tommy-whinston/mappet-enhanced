package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * Client-safe view of the local player.
 */
public interface IScriptPlayer extends IScriptEntity
{
    /** Local player entity instance. */
    ClientPlayerEntity getMinecraftPlayer();

    /** Player's profile name. */
    String getName();

    /** Player's UUID as a string. */
    String getUniqueId();

    /** Player's position as a script vector ({@code .x}, {@code .y}, {@code .z}). */
    ScriptVector getPosition();

    /** Player's yaw in degrees. */
    float getYaw();

    /** Player's pitch in degrees. */
    float getPitch();

    /** World in which the player currently is. */
    IScriptWorld getWorld();

    /** Entity the player is currently riding, or null. */
    IScriptEntity getMount();

    /** Player's health. */
    float getHp();

    /** Player's maximum health. */
    float getMaxHp();

    /** Player's food level. */
    int getFoodLevel();

    /** Player's saturation. */
    float getSaturation();

    /** Player's experience level. */
    int getXpLevel();

    /** Player's total experience. */
    int getXpPoints();

    /** Player's armor value. */
    int getArmor();

    /** Player's remaining air. */
    int getAir();

    /** Currently selected hotbar slot (0-8). */
    int getHotbarIndex();

    /** Local player inventory. */
    IScriptInventory getInventory();

    /** Item in the main hand. */
    IScriptItemStack getMainItem();

    /** Item in the offhand. */
    IScriptItemStack getOffItem();

    /** Sends a chat message to this player. */
    void send(String message);

    /** Player's game mode ID (0 - survival, 1 - creative, etc.). */
    int getGameMode();

    /** Get the player's language code. */
    String getLanguage();

    /** Reload client sounds. */
    void soundUpdate();

    /** Refresh the current client screen. */
    void textureUpdate();

    /** Set the client perspective. */
    void setPerspective(Integer perspective);

    /** Get the client perspective through a callback. */
    void getPerspective(Consumer<Object> callback);

    /** Set the client clipboard. */
    void setClipboard(String text);

    /** Get the client clipboard through a callback. */
    void getClipboard(Consumer<Object> callback);

    /** Open a web link. */
    void openWebLink(String address);

    /** Set the mouse position. */
    void setMousePosition(int x, int y, boolean insideWindow);

    /** Get the mouse position through a callback. */
    void getMousePosition(Consumer<Object> callback, boolean insideWindow);

    /** Set a client setting. */
    void setSetting(String key, Object value);

    /** Get a client setting through a callback. */
    void getSetting(String key, Consumer<Object> callback);

    /** Get the client resolution through a callback. */
    void getResolution(Consumer<Object> callback);

    /**
     * Get the local player's morph, or null if the player isn't morphed.
     * This only reads the morph that is currently rendered on this client.
     */
    AbstractMorph getMorph();

    /**
     * Set the local player's morph. This is client-side only: the morph is
     * rendered locally and isn't sent to the server. Pass null to demorph.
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

    /** Item held on the cursor in the currently open container, or null/empty. */
    IScriptItemStack getCursorItem();

    /** Remaining cooldown progress (0..1) of the given item stack. */
    float getCooldown(IScriptItemStack stack);

    /** Remaining cooldown progress (0..1) of the item in the inventory slot. */
    float getCooldown(int inventorySlot);

    /** Attack cooldown progress (0..1). */
    float getAttackCooldown();

    boolean isFallFlying();

    boolean isSwimming();

    /** Experience progress (0..1) within the current level. */
    float getXpProgress();

    /** Total accumulated experience. */
    int getTotalXp();

    /* Local notifications */

    void sendTitle(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks);

    void sendActionBar(String message);

    void clearTitle();

    /**
     * Shows a local toast notification. {@code icon} accepts a McLib icon ID
     * or {@code item:<itemId>}.
     */
    void showToast(String icon, String title, String description);

    /* Direct client getters */

    int getPerspectiveValue();

    String getClipboardValue();

    Object getSettingValue(String key);

    boolean setSettingValue(String key, Object value);

    List<String> getSettingKeys();

    boolean saveSettings();

    /** Scaled GUI resolution ({@code x}, {@code y}). */
    ScriptVector getResolutionVector();

    /** Current mouse position in scaled GUI pixels; {@code z} is 1 when inside the window. */
    ScriptVector getMousePositionNow();
}
