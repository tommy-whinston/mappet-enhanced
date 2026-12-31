package mchorse.mappet.api.scripts.client.user;

/**
 * McLib icon element of a client HUD overlay.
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
