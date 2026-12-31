package mchorse.mappet.api.scripts.client.user;

/**
 * Progress bar element of a client HUD overlay.
 *
 * <p>Created with {@code hud.bar(...)} on a HUD overlay returned by
 * {@code c.getClient().createHud(...)}. It renders a filled progress bar with
 * optional label that can be updated at any time.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("status");
 *     var bar = hud.bar(10, 10, 140, 12, 0.5, 0xff3fa34d, 0x88000000);
 *
 *     bar.setLabel("Health");
 *     bar.setProgress(0.75);
 *     bar.setColors(0xffff5252, 0xaa000000);
 *     bar.setPosition(20, 30);
 * }
 * }</pre>
 */
public interface IScriptHudBar extends IScriptHudElement
{
    /**
     * Sets the progress fill within the {@code 0..1} range. Values outside this
     * range are clamped when the bar is rendered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var bar = hud.bar(10, 10, 120, 10, 0.25, 0xff3fa34d, 0x88000000);
     *
     *     bar.setProgress(0.75);
     * }
     * }</pre>
     *
     * @param progress fill amount from 0 (empty) to 1 (full)
     */
    void setProgress(double progress);

    /**
     * Sets the fill and background colors of this progress bar in ARGB hex
     * format.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var bar = hud.bar(10, 10, 120, 10, 0.5, 0xff3fa34d, 0x88000000);
     *
     *     bar.setColors(0xffffcc00, 0xaa000000);
     * }
     * }</pre>
     *
     * @param fillColor color of the filled part in ARGB hex format
     * @param backgroundColor color of the unfilled part in ARGB hex format
     */
    void setColors(int fillColor, int backgroundColor);

    /**
     * Sets the text label displayed on this progress bar.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var bar = hud.bar(10, 10, 120, 10, 0.5, 0xff3fa34d, 0x88000000);
     *
     *     bar.setLabel("Health");
     * }
     * }</pre>
     *
     * @param label label text to display
     */
    void setLabel(String label);
}
