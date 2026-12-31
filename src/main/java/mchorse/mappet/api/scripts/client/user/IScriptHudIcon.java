package mchorse.mappet.api.scripts.client.user;

/**
 * McLib icon element of a client HUD overlay.
 *
 * <p>Created with {@link IScriptHud#icon(String, double, double, int)} on a
 * non-blocking HUD overlay obtained from {@code c.getClient().createHud(...)}.
 * Its icon, tint color, position and scale can be changed at any time.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("status");
 *     var icon = hud.icon("other_star", 10, 10, 0xffffffff);
 *
 *     icon.setIcon("solid_like");
 *     icon.setColor(0xffff3333);
 *     icon.setPosition(20, 30);
 *     icon.setScale(1.5);
 *
 *     c.send("Status icon configured on HUD: " + hud.getId());
 * }
 * }</pre>
 */
public interface IScriptHudIcon extends IScriptHudElement
{
    /**
     * Icon ID from McLib's icon registry. Unknown icon IDs are rendered as an
     * empty icon.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var icon = hud.icon("other_star", 10, 10, 0xffffffff);
     *
     *     icon.setIcon("solid_like");
     * }
     * }</pre>
     */
    void setIcon(String icon);

    /**
     * Set the tint color of this icon in ARGB hex format, for example
     * {@code 0xffff3333} for red.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("status");
     *     var icon = hud.icon("other_star", 10, 10, 0xffffffff);
     *
     *     icon.setColor(0xffff3333);
     * }
     * }</pre>
     */
    void setColor(int color);
}
