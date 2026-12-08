package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * Client-safe view of the local player.
 */
public interface IScriptPlayer
{
    /** Local player entity instance. */
    ClientPlayerEntity getMinecraftPlayer();

    /** Player's profile name. */
    String getName();

    /** Player's UUID as a string. */
    String getUUID();

    /** Player's position as a script vector ({@code .x}, {@code .y}, {@code .z}). */
    ScriptVector getPosition();

    /** Player's yaw in degrees. */
    float getYaw();

    /** Player's pitch in degrees. */
    float getPitch();

    /** World in which the player currently is. */
    IScriptWorld getWorld();

    /** Entity the player is currently riding, or null. */
    IScriptEntity getVehicle();

    /** Player's health. */
    float getHealth();

    /** Player's maximum health. */
    float getMaxHealth();

    /** Player's food level. */
    int getFoodLevel();

    /** Player's saturation. */
    float getSaturation();

    /** Player's experience level. */
    int getXPLevel();

    /** Player's total experience. */
    int getXP();

    /** Player's armor value. */
    int getArmor();

    /** Player's remaining air. */
    int getAir();

    /** Currently selected hotbar slot (0-8). */
    int getSelectedSlot();

    /** Local player inventory: 36 main slots, 4 armor slots and offhand. */
    List<IScriptItemStack> getInventory();

    /** Item in the given inventory slot, or an empty stack. */
    IScriptItemStack getItem(int slot);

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

    /** Get the client camera controller. */
    IMinecraftCamera getCamera();

    /** Get a client HUD element by name. */
    IMinecraftHUD getMinecraftHUD(String hud);

    /** Get a client hand render controller. */
    IMinecraftArmRender getArmRender(int hand);

    /** Reset all HUD transforms. */
    void resetAllMinecraftHUDs();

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
}
