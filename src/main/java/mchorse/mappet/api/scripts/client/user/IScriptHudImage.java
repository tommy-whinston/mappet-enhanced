package mchorse.mappet.api.scripts.client.user;

/**
 * Textured image element of a client HUD overlay.
 *
 * <p>Create one with {@code hud.image(texture, x, y, width, height, color)}.
 * Its texture, tint color, size and position can be changed after creation.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().createHud("images");
 *     var image = hud.image("minecraft:textures/gui/container/inventory.png", 10, 10, 176, 166, 0xffffffff);
 *
 *     image.setTexture("minecraft:textures/gui/widgets.png");
 *     image.setSize(64, 64);
 *     image.setColor(0x80ffffff);
 *     image.setPosition(20, 20);
 *     image.setVisible(true);
 *
 *     c.send("Image added to " + hud.getId());
 * }
 * }</pre>
 */
public interface IScriptHudImage extends IScriptHudElement
{
    /**
     * Replace the texture displayed by this image element. The texture is a
     * namespaced resource identifier such as {@code minecraft:textures/...} or
     * one of your resource pack's textures.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("example_hud");
     *     var image = hud.image("minecraft:textures/gui/icons.png", 10, 10, 16, 16, 0xffffff);
     *
     *     image.setTexture("minecraft:textures/gui/widgets.png");
     * }
     * }</pre>
     *
     * @param texture texture identifier
     */
    void setTexture(String texture);

    /**
     * Set the tint color multiplied with the image texture when it is drawn.
     * The color is an ARGB integer like {@code 0xffffffff} for no tint or
     * {@code 0x80ff3333} for translucent red.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("example_hud");
     *     var image = hud.image("minecraft:textures/gui/icons.png", 10, 10, 16, 16, 0xffffff);
     *
     *     image.setColor(0x80ff3333);
     * }
     * }</pre>
     *
     * @param color ARGB tint color
     */
    void setColor(int color);

    /**
     * Change the rendered width and height of this image element in scaled GUI
     * pixels. Non-positive sizes prevent the image from being drawn.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().createHud("example_hud");
     *     var image = hud.image("minecraft:textures/gui/icons.png", 10, 10, 16, 16, 0xffffff);
     *
     *     image.setSize(32, 24);
     * }
     * }</pre>
     *
     * @param width new width in scaled GUI pixels
     * @param height new height in scaled GUI pixels
     */
    void setSize(double width, double height);
}
