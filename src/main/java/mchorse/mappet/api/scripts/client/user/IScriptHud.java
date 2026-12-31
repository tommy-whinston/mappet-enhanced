package mchorse.mappet.api.scripts.client.user;

/**
 * Non-blocking client HUD overlay. It is rendered on top of the vanilla HUD
 * without opening a screen and without capturing any user input.
 *
 * <p>Coordinates and sizes are in scaled GUI pixels, with {@code (0, 0)} in
 * the top-left corner of the game window.</p>
 */
public interface IScriptHud
{
    /** Unique ID of this overlay. */
    String getId();

    void setVisible(boolean visible);

    boolean isVisible();

    /** Sets overlay origin in scaled GUI pixels. */
    void setPosition(double x, double y);

    void setScale(double scale);

    /** Sets pivot anchor of the overlay in {@code 0..1} range. */
    void setAnchor(float anchorX, float anchorY);

    /** Removes all elements from this overlay. */
    void clear();

    /** Removes this overlay from the client. */
    void remove();

    IScriptHudText text(String text, double x, double y, int color, float scale);

    IScriptHudBar bar(double x, double y, double width, double height, double progress, int fillColor, int backgroundColor);

    IScriptHudImage image(String texture, double x, double y, double width, double height, int color);

    IScriptHudIcon icon(String icon, double x, double y, int color);

    IScriptHudItem item(IScriptItemStack stack, double x, double y, double size);
}
