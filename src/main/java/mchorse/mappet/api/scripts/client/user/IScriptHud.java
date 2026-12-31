package mchorse.mappet.api.scripts.client.user;

/**
 * Non-blocking client HUD overlay. It is rendered on top of the vanilla HUD
 * without opening a screen and without capturing any user input.
 *
 * <p>Coordinates and sizes are in scaled GUI pixels, with {@code (0, 0)} in
 * the top-left corner of the game window.</p>
 *
 * <p>Create an overlay with {@code c.getClient().createHud("id")} and populate
 * it with text, bars, images, icons or item stacks. The overlay can be moved,
 * scaled, anchored, hidden, cleared or removed at any time.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("status");
 *
 *     hud.setPosition(10, 10);
 *     hud.setScale(1.0);
 *     hud.setAnchor(0, 0);
 *
 *     var title = hud.text("Player status", 0, 0, 0xffffcc00, 1.2);
 *
 *     title.setShadow(true);
 *
 *     var health = hud.bar(0, 24, 120, 10, 0.75, 0xff3fa34d, 0x88000000);
 *
 *     health.setLabel("HP");
 *
 *     var icon = hud.icon("other_star", 0, 42, 0xffffffff);
 *
 *     icon.setColor(0xffffcc00);
 *     hud.setVisible(true);
 *
 *     c.send("HUD " + hud.getId() + " visible: " + hud.isVisible());
 * }
 * }</pre>
 */
public interface IScriptHud
{
    /**
     * Unique ID of this overlay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     c.send("Created HUD: " + hud.getId());
     * }
     * }</pre>
     *
     * @return unique ID of this overlay
     */
    String getId();

    /**
     * Shows or hides this overlay without removing it or its elements. Hidden
     * overlays stay registered and can be shown again later.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
     *     hud.setVisible(false);
     * }
     * }</pre>
     *
     * @param visible true to show the overlay, false to hide it
     */
    void setVisible(boolean visible);

    /**
     * Checks whether this overlay is currently visible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
     *     c.send("Visible: " + hud.isVisible());
     *
     *     hud.setVisible(false);
     *     c.send("Visible after hiding: " + hud.isVisible());
     * }
     * }</pre>
     *
     * @return true when the overlay is shown, false when it is hidden
     */
    boolean isVisible();

    /**
     * Sets overlay origin in scaled GUI pixels.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Top left", 0, 0, 0xffffffff, 1.0);
     *     hud.setPosition(20, 30);
     * }
     * }</pre>
     *
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     */
    void setPosition(double x, double y);

    /**
     * Sets the scale multiplier applied to the whole overlay and all of its
     * elements.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Scaled text", 10, 10, 0xffffffff, 1.0);
     *     hud.setScale(1.5);
     * }
     * }</pre>
     *
     * @param scale scale multiplier, 1.0 is the default size
     */
    void setScale(double scale);

    /**
     * Sets pivot anchor of the overlay in {@code 0..1} range.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Centered", 0, 0, 0xffffffff, 1.0);
     *     hud.setPosition(120, 60);
     *     hud.setAnchor(0.5, 0.5);
     * }
     * }</pre>
     *
     * @param anchorX horizontal pivot, 0 is left and 1 is right
     * @param anchorY vertical pivot, 0 is top and 1 is bottom
     */
    void setAnchor(float anchorX, float anchorY);

    /**
     * Removes all elements from this overlay. The overlay itself stays
     * registered and visible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Temporary text", 10, 10, 0xffffffff, 1.0);
     *     hud.clear();
     * }
     * }</pre>
     */
    void clear();

    /**
     * Removes this overlay from the client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *
     *     hud.text("Goodbye", 10, 10, 0xffffffff, 1.0);
     *     hud.remove();
     * }
     * }</pre>
     */
    void remove();

    /**
     * Adds a text element to this overlay at the given position. The returned
     * element can be used to change the text, color, shadow or alignment later.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var title = hud.text("Hello, world!", 10, 10, 0xffffcc00, 1.2);
     *
     *     title.setShadow(true);
     * }
     * }</pre>
     *
     * @param text text to display
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     * @param color text color in ARGB hex format
     * @param scale text scale multiplier
     * @return added text element
     */
    IScriptHudText text(String text, double x, double y, int color, float scale);

    /**
     * Adds a progress bar element to this overlay. The progress value is
     * clamped to the {@code 0..1} range when the bar is rendered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var bar = hud.bar(10, 10, 120, 10, 0.75, 0xff3fa34d, 0x88000000);
     *
     *     bar.setLabel("Health");
     * }
     * }</pre>
     *
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     * @param width bar width in scaled GUI pixels
     * @param height bar height in scaled GUI pixels
     * @param progress fill amount in the {@code 0..1} range
     * @param fillColor filled part color in ARGB hex format
     * @param backgroundColor unfilled part color in ARGB hex format
     * @return added bar element
     */
    IScriptHudBar bar(double x, double y, double width, double height, double progress, int fillColor, int backgroundColor);

    /**
     * Adds a textured image element to this overlay. The texture is a resource
     * identifier such as {@code minecraft:textures/gui/container/inventory.png},
     * tinted by the given ARGB color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var image = hud.image("minecraft:textures/gui/container/inventory.png", 10, 10, 176, 166, 0xffffffff);
     *
     *     image.setPosition(20, 20);
     * }
     * }</pre>
     *
     * @param texture texture resource identifier
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     * @param width image width in scaled GUI pixels
     * @param height image height in scaled GUI pixels
     * @param color tint color in ARGB hex format
     * @return added image element
     */
    IScriptHudImage image(String texture, double x, double y, double width, double height, int color);

    /**
     * Adds an icon element from McLib's icon registry to this overlay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var icon = hud.icon("other_star", 10, 10, 0xffffffff);
     *
     *     icon.setColor(0xffffcc00);
     * }
     * }</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     * @param color tint color in ARGB hex format
     * @return added icon element
     */
    IScriptHudIcon icon(String icon, double x, double y, int color);

    /**
     * Adds an item stack element to this overlay. The item stack is copied from
     * the local client view, and passing {@code null} renders an empty slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("held_item");
     *     var item = c.getPlayer().getMainItem();
     *     var element = hud.item(item, 10, 10, 32);
     *
     *     element.setPosition(20, 20);
     * }
     * }</pre>
     *
     * @param stack item stack to display
     * @param x horizontal position in scaled GUI pixels
     * @param y vertical position in scaled GUI pixels
     * @param size rendered item size in scaled GUI pixels
     * @return added item element
     */
    IScriptHudItem item(IScriptItemStack stack, double x, double y, double size);
}
