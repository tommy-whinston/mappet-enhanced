package mchorse.mappet.api.scripts.client.user;

/**
 * Base interface for elements of a non-blocking client HUD overlay.
 */
public interface IScriptHudElement
{
    /**
     * Local-only position change in scaled GUI pixels.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var hud = c.getClient().createHud("example_hud");
     *        var text = hud.text("Hello, world!", 10, 10, 0xffffff, 1.0);
     *
     *        text.setPosition(20, 30);
     *    }
     * }</pre>
     *
     * @param x new horizontal position in scaled GUI pixels
     * @param y new vertical position in scaled GUI pixels
     */
    void setPosition(double x, double y);

    /**
     * Toggle visibility of this element.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var hud = c.getClient().createHud("example_hud");
     *        var text = hud.text("Toggle me", 10, 10, 0xffffff, 1.0);
     *
     *        text.setVisible(false);
     *        text.setVisible(true);
     *    }
     * }</pre>
     *
     * @param visible true to show the element, false to hide it
     */
    void setVisible(boolean visible);

    /**
     * Scale factor of this element.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var hud = c.getClient().createHud("example_hud");
     *        var text = hud.text("Big text", 10, 10, 0xffffff, 1.0);
     *
     *        text.setScale(2.0);
     *    }
     * }</pre>
     *
     * @param scale scale multiplier applied to this element
     */
    void setScale(float scale);

    /**
     * Removes this element from its HUD overlay.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var hud = c.getClient().createHud("example_hud");
     *        var text = hud.text("Temporary text", 10, 10, 0xffffff, 1.0);
     *
     *        text.remove();
     *    }
     * }</pre>
     */
    void remove();
}
