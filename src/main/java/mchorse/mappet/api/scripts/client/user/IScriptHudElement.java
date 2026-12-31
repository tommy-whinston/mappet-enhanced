package mchorse.mappet.api.scripts.client.user;

/**
 * Base interface for elements of a non-blocking client HUD overlay.
 *
 * <p>Concrete elements such as text, bars, images, icons and item stacks are
 * created through an {@code IScriptHud} overlay. Every element can be moved,
 * scaled, hidden and removed independently.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("elements");
 *     var text = hud.text("Hello, world!", 10, 10, 0xffffffff, 1.0);
 *     var bar = hud.bar(10, 34, 120, 10, 0.5, 0xff3fa34d, 0x88000000);
 *
 *     text.setPosition(20, 20);
 *     text.setScale(1.5);
 *     bar.setPosition(20, 44);
 *     bar.setVisible(false);
 *
 *     text.setVisible(true);
 *     text.remove();
 * }
 * }</pre>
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
