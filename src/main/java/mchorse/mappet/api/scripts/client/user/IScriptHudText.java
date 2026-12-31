package mchorse.mappet.api.scripts.client.user;

/**
 * Text element of a client HUD overlay. Returned by
 * {@link IScriptHud#text(String, double, double, int, float)} and can be used
 * to update the displayed text, color, shadow and alignment at runtime.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("status");
 *     var label = hud.text("Coins: 0", 10, 10, 0xffffffff, 1.0);
 *
 *     label.setText("Coins: 120");
 *     label.setColor(0xffffcc00);
 *     label.setShadow(false);
 *     label.setAlign(0.5, 0.5);
 * }
 * }</pre>
 */
public interface IScriptHudText extends IScriptHudElement
{
    /**
     * Set the text displayed by this HUD text element. Passing null sets the
     * text to an empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var label = hud.text("Loading...", 10, 10, 0xffffffff, 1.0);
     *
     *     label.setText("Online: " + c.getClient().getPlayerCount());
     * }
     * }</pre>
     *
     * @param text text to display
     */
    void setText(String text);

    /**
     * Set the text color in ARGB hex format, for example {@code 0xffffcc00}
     * for yellow.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var label = hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
     *
     *     label.setColor(0xffffcc00);
     * }
     * }</pre>
     *
     * @param color text color in ARGB hex format
     */
    void setColor(int color);

    /**
     * Enable or disable the drop shadow rendered behind the text.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var label = hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
     *
     *     label.setShadow(false);
     * }
     * }</pre>
     *
     * @param shadow true to render text shadow, false to disable it
     */
    void setShadow(boolean shadow);

    /**
     * Sets both horizontal and vertical text alignment anchor ({@code 0..1}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var title = hud.text("Centered", 160, 80, 0xffffffff, 1.5);
     *
     *     title.setAlign(0.5, 0.5);
     * }
     * }</pre>
     */
    void setAlign(float anchorX, float anchorY);
}
