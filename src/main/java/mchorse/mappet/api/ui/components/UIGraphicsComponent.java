package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiGraphics;
import mchorse.mappet.client.gui.utils.graphics.EllipseGraphic;
import mchorse.mappet.client.gui.utils.graphics.GradientGraphic;
import mchorse.mappet.client.gui.utils.graphics.Graphic;
import mchorse.mappet.client.gui.utils.graphics.IconGraphic;
import mchorse.mappet.client.gui.utils.graphics.ImageGraphic;
import mchorse.mappet.client.gui.utils.graphics.LineGraphic;
import mchorse.mappet.client.gui.utils.graphics.OutlineGraphic;
import mchorse.mappet.client.gui.utils.graphics.RectGraphic;
import mchorse.mappet.client.gui.utils.graphics.RoundedRectGraphic;
import mchorse.mappet.client.gui.utils.graphics.ShadowGraphic;
import mchorse.mappet.client.gui.utils.graphics.TextGraphic;
import mchorse.mappet.client.gui.utils.graphics.VignetteGraphic;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

/**
 * Graphics UI component.
 *
 * <p>This component allows drawing solid colored rectangles, gradient rectangles,
 * images loaded through MinecraftClient's texture manager, text and McLib icons. Think
 * of it as a very primitive canvas implementation.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#graphics()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *
 *        // Background rendering
 *        var back = ui.graphics().rx(0.5, -150).ry(1, -250).wh(300, 250);
 *        var icons = Java.type("mchorse.mclib.client.gui.utils.IconRegistry").icons.keySet();
 *
 *        back.shadow(80, 80, 300 - 160, 250 - 160, 0x88ff1493, 0x00ff1493, 80);
 *        back.shadow(80, 80, 300 - 160, 250 - 160, 0x880088ff, 0x000088ff, 40);
 *
 *        for each (var icon in icons)
 *        {
 *            var x = Math.random() * 280 + 10;
 *            var y = Math.random() * 230 + 10;
 *
 *            back.icon(icon, x - 1, y - 1, 0xff000000 + Math.random() * 0xffffff);
 *        }
 *
 *        // Draw my favorite "me"
 *        var m = mappet.createMorph("{Skin:\"blockbuster:textures/entity/mchorse/skin.png\",CustomPose:{Size:[0.6f,1.8f,0.6f],Poses:{right_arm:{P:[-6.0f,-2.0f,0.0f],R:[-90.0f,-31.0f,0.0f]},left_leg:{P:[2.0f,-12.0f,0.0f]},right_armwear:{P:[0.0f,-4.0f,0.0f]},outer:{P:[0.0f,4.0f,0.0f]},left_legwear:{P:[0.0f,-6.0f,0.0f]},body:{P:[0.0f,8.0f,0.0f],R:[0.0f,-29.0f,0.0f]},bodywear:{P:[0.0f,-6.0f,0.0f]},head:{P:[0.0f,8.0f,0.0f],R:[7.0f,-51.0f,0.0f]},left_arm:{P:[6.0f,-2.0f,0.0f]},right_leg:{P:[-2.0f,-12.0f,0.0f]},right_legwear:{P:[0.0f,-6.0f,0.0f]},anchor:{P:[0.0f,16.0f,0.0f]},left_armwear:{P:[0.0f,-4.0f,0.0f]}}},BodyParts:[{Limb:\"head\",Morph:{Settings:{Hands:1b},Name:\"blockbuster.mchorse/head\"}}],Settings:{Hands:1b},Name:\"blockbuster.fred_3d\"}");
 *        var morph = ui.morph(m).id("icon");
 *
 *        morph.rx(0.5, -150).ry(1, -250).wh(300, 250).position(-0.017, 1.367, 0).rotation(0, 0).distance(2.2).fov(40).enabled(false);
 *
 *        // Draw foreground
 *        var graphics = ui.graphics().rx(0.5, -150).ry(1, -250).wh(300, 250);
 *
 *        // Draw small rectangles
 *        for (var i = 0; i < 100; i++)
 *        {
 *            var x = Math.random() * 280 + 10;
 *            var y = Math.random() * 230 + 10;
 *
 *            graphics.rect(x - 1, y - 1, 2, 2, 0x88000000 + Math.random() * 0xffffff);
 *        }
 *
 *        graphics.gradient(0, 210, 300, 40, 0x00ff0000, 0xffff0000);
 *        // This is Thanos' infinity gauntlet. just sayin in case it gets removed xd
 *        graphics.image("https://i.pinimg.com/originals/6d/5a/99/6d5a99fa0f01dff1dd5de5e3b8244f8d.png", 0, 75, 55, 100);
 *        graphics.text("McThanos", 120, 230, 0xffffff);
 *
 *        ui.label("Graphic Design is my passion").color(0x00ff00).background(0x88000000).rxy(0.5, 0.25).wh(100, 20).anchor(0.5).labelAnchor(0.5);
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 */
public class UIGraphicsComponent extends UIComponent
{
    public List<Graphic> graphics = new ArrayList<Graphic>();

    /**
     * Remove all graphics (rectangles, gradients, images, text, icons and
     * shadows) from this graphics component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     ui.button("Clear").id("clear").rx(0.5).ry(0.5, 80).wh(80, 20).anchor(0.5);
     *
     *     canvas.rect(0, 0, 200, 120, 0x88000000);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "clear")
     *     {
     *         uiContext.get("canvas").removeAll();
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     ui.button("Clear").id("clear").rx(0.5).ry(0.5, 80).wh(80, 20).anchor(0.5);
     *
     *     canvas.rect(0, 0, 200, 120, 0x88000000);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.getLast() === "clear")
     *     {
     *         uiContext.get("canvas").removeAll();
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return this graphics component
     */
    public UIGraphicsComponent removeAll()
    {
        this.change("Graphics");
        this.graphics.clear();

        return this;
    }

    /**
     * Draw a solid colored rectangle.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // The returned graphic can be positioned and sized by chaining
     *     var box = canvas.rect(0x88ff0000);
     *
     *     box.xy(20, 20).wh(160, 80);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // The returned graphic can be positioned and sized by chaining
     *     var box = canvas.rect(0x88ff0000);
     *
     *     box.xy(20, 20).wh(160, 80);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param color ARGB color that fills the rectangle.
     * @return created rectangle graphic
     */
    public Graphic rect(int color)
    {
        return this.rect(0, 0, 0, 0, color);
    }

    /**
     * Draw a solid colored rectangle relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X coordinate of the rectangle relative to the graphics component.
     * @param y Y coordinate of the rectangle relative to the graphics component.
     * @param w Width of the rectangle.
     * @param h Height of the rectangle.
     * @param color ARGB color that fills the rectangle.
     * @return created rectangle graphic
     */
    public Graphic rect(int x, int y, int w, int h, int color)
    {
        return this.addGraphic(new RectGraphic(x, y, w, h, color));
    }

    /**
     * Draw a vertical gradient rectangle.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var bar = canvas.gradient(0xff00ff00, 0x0000ff00);
     *
     *     bar.xy(20, 20).wh(160, 40);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var bar = canvas.gradient(0xff00ff00, 0x0000ff00);
     *
     *     bar.xy(20, 20).wh(160, 40);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param primary ARGB color that fills top part of the gradient.
     * @param secondary ARGB color that fills bottom part of the gradient.
     * @return created gradient graphic
     */
    public Graphic gradient(int primary, int secondary)
    {
        return this.gradient(primary, secondary, false);
    }

    /**
     * Draw a vertical/horizontal gradient rectangle.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var bar = canvas.gradient(0xff00ff00, 0x0000ff00, true);
     *
     *     bar.xy(20, 20).wh(160, 40);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var bar = canvas.gradient(0xff00ff00, 0x0000ff00, true);
     *
     *     bar.xy(20, 20).wh(160, 40);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param primary ARGB color that fills left part of the gradient.
     * @param secondary ARGB color that fills right part of the gradient.
     * @param horizontal Whether gradient is horizontal (<code>true</code>) or vertical (<code>false</code>).
     * @return created gradient graphic
     */
    public Graphic gradient(int primary, int secondary, boolean horizontal)
    {
        return this.gradient(0, 0, 0, 0, primary, secondary, horizontal);
    }

    /**
     * Draw a vertical gradient rectangle relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.gradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.gradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X coordinate of the gradient relative to the graphics component.
     * @param y Y coordinate of the gradient relative to the graphics component.
     * @param w Width of the rectangle.
     * @param h Height of the rectangle.
     * @param primary ARGB color that fills top part of the gradient.
     * @param secondary ARGB color that fills bottom part of the gradient.
     * @return created gradient graphic
     */
    public Graphic gradient(int x, int y, int w, int h, int primary, int secondary)
    {
        return this.gradient(x, y, w, h, primary, secondary, false);
    }

    /**
     * Draw a gradient rectangle relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.gradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00, true);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.gradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00, true);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X coordinate of the gradient relative to the graphics component.
     * @param y Y coordinate of the gradient relative to the graphics component.
     * @param w Width of the rectangle.
     * @param h Height of the rectangle.
     * @param primary ARGB color that fills left part of the gradient.
     * @param secondary ARGB color that fills right part of the gradient.
     * @param horizontal Whether gradient is horizontal (<code>true</code>) or vertical (<code>false</code>).
     * @return created gradient graphic
     */
    public Graphic gradient(int x, int y, int w, int h, int primary, int secondary, boolean horizontal)
    {
        return this.addGraphic(new GradientGraphic(x, y, w, h, primary, secondary, horizontal));
    }

    /**
     * Draw an image at the graphics component's origin with the given texture
     * dimensions. The returned graphic can be positioned and sized by chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var icon = canvas.image("minecraft:textures/item/diamond.png", 16, 16);
     *
     *     icon.xy(20, 20).wh(32, 32);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var icon = canvas.image("minecraft:textures/item/diamond.png", 16, 16);
     *
     *     icon.xy(20, 20).wh(32, 32);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param image resource location or URL of the image.
     * @param textureWidth width of the source texture in pixels.
     * @param textureHeight height of the source texture in pixels.
     * @return created image graphic
     */
    public Graphic image(String image, int textureWidth, int textureHeight)
    {
        return this.image(image, textureWidth, textureHeight, 0xffffffff);
    }

    /**
     * Draw an image at the graphics component's origin with the given texture
     * dimensions and ARGB tint color. The returned graphic can be positioned
     * and sized by chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var icon = canvas.image("minecraft:textures/item/diamond.png", 16, 16, 0xffffff80);
     *
     *     icon.xy(20, 20).wh(32, 32);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     var icon = canvas.image("minecraft:textures/item/diamond.png", 16, 16, 0xffffff80);
     *
     *     icon.xy(20, 20).wh(32, 32);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param image resource location or URL of the image.
     * @param textureWidth width of the source texture in pixels.
     * @param textureHeight height of the source texture in pixels.
     * @param primary ARGB tint color applied to the image.
     * @return created image graphic
     */
    public Graphic image(String image, int textureWidth, int textureHeight, int primary)
    {
        return this.image(image, 0, 0, 0, 0, textureWidth, textureHeight, primary);
    }

    /**
     * Draw an image relative to graphics component's frame.
     *
     * <p>Image argument is a so called "resource location." For example, if you want
     * to draw pig's skin on the screen you can input "minecraft:textures/entity/pig/pig.png"
     * and it will draw it on the screen.</p>
     *
     * <p>If you have Blockbuster enabled, it can also display images from internet
     * by inputting image's URL. Although, sometimes it won't work due to incorrect headers
     * that doesn't identify a web-browser.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 64);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 64);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param image resource location or URL of the image.
     * @param x X coordinate of the image relative to the graphics component.
     * @param y Y coordinate of the image relative to the graphics component.
     * @param w width of the drawn image.
     * @param h height of the drawn image.
     * @return created image graphic
     */
    public Graphic image(String image, int x, int y, int w, int h)
    {
        return this.image(image, x, y, w, h, w, h, 0xffffffff);
    }

    /**
     * Draw an image relative to graphics component's frame with known texture size.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 32, 64, 32);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 32, 64, 32);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param image resource location or URL of the image.
     * @param x X coordinate of the image relative to the graphics component.
     * @param y Y coordinate of the image relative to the graphics component.
     * @param w width of the drawn image.
     * @param h height of the drawn image.
     * @param textureWidth width of the source texture in pixels.
     * @param textureHeight height of the source texture in pixels.
     * @return created image graphic
     */
    public Graphic image(String image, int x, int y, int w, int h, int textureWidth, int textureHeight)
    {
        return this.image(image, x, y, w, h, textureWidth, textureHeight, 0xffffffff);
    }

    /**
     * Draw an image relative to graphics component's frame with known texture size and color.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 32, 64, 32, 0xffff8888);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.image("minecraft:textures/entity/pig/pig.png", 20, 20, 64, 32, 64, 32, 0xffff8888);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param image resource location or URL of the image.
     * @param x X coordinate of the image relative to the graphics component.
     * @param y Y coordinate of the image relative to the graphics component.
     * @param w width of the drawn image.
     * @param h height of the drawn image.
     * @param textureWidth width of the source texture in pixels.
     * @param textureHeight height of the source texture in pixels.
     * @param primary ARGB tint color applied to the image.
     * @return created image graphic
     */
    public Graphic image(String image, int x, int y, int w, int h, int textureWidth, int textureHeight, int primary)
    {
        return this.addGraphic(new ImageGraphic(RLUtils.create(image), x, y, w, h, textureWidth, textureHeight, primary));
    }

    /**
     * Draw a text label relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Score: 42", 20, 20, 0xffffffff);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Score: 42", 20, 20, 0xffffffff);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param text text to draw.
     * @param x X coordinate of the text relative to the graphics component.
     * @param y Y coordinate of the text relative to the graphics component.
     * @param color ARGB text's font color.
     * @return created text graphic
     */
    public Graphic text(String text, int x, int y, int color)
    {
        return this.text(text, x, y, color, 0, 0);
    }

    /**
     * Draw a text label with an anchor relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Center", 100, 60, 0xffffffff, 0.5, 0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Center", 100, 60, 0xffffffff, 0.5, 0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param text text to draw.
     * @param x X coordinate of the text relative to the graphics component.
     * @param y Y coordinate of the text relative to the graphics component.
     * @param color ARGB text's font color.
     * @param anchorX Horizontal anchor (<code>0..1</code>).
     * @param anchorY Vertical anchor (<code>0..1</code>).
     * @return created text graphic
     */
    public Graphic text(String text, int x, int y, int color, float anchorX, float anchorY)
    {
        return this.text(text, x, y, 0, 0, color, anchorX, anchorY);
    }

    /**
     * Draw a text label with an anchor relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Centered in box", 20, 20, 160, 80, 0xffffffff, 0.5, 0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.text("Centered in box", 20, 20, 160, 80, 0xffffffff, 0.5, 0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param text text to draw.
     * @param x X coordinate of the text box relative to the graphics component.
     * @param y Y coordinate of the text box relative to the graphics component.
     * @param w width of the text box.
     * @param h height of the text box.
     * @param color ARGB text's font color.
     * @param anchorX Horizontal anchor (<code>0..1</code>).
     * @param anchorY Vertical anchor (<code>0..1</code>).
     * @return created text graphic
     */
    public Graphic text(String text, int x, int y, int w, int h, int color, float anchorX, float anchorY)
    {
        return this.addGraphic(new TextGraphic(text, x, y, w, h, color, anchorX, anchorY));
    }

    /**
     * Draw a McLib icon relative to graphics component's frame.
     *
     * <p>Most of the icons are <code>16x16</code> so keep that in mind.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.icon("gear", 20, 20, 0xffffffff);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.icon("gear", 20, 20, 0xffffffff);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param icon McLib icon name.
     * @param x X coordinate of the icon relative to the graphics component.
     * @param y Y coordinate of the icon relative to the graphics component.
     * @param color ARGB color that used to render an icon.
     * @return created icon graphic
     */
    public Graphic icon(String icon, int x, int y, int color)
    {
        return this.icon(icon, x, y, color, 0, 0);
    }

    /**
     * Draw a McLib icon with an anchor relative to graphics component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.icon("gear", 100, 60, 0xffffffff, 0.5, 0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.icon("gear", 100, 60, 0xffffffff, 0.5, 0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param icon McLib icon name.
     * @param x X coordinate of the icon relative to the graphics component.
     * @param y Y coordinate of the icon relative to the graphics component.
     * @param color ARGB color that used to render an icon.
     * @param anchorX Horizontal anchor (<code>0..1</code>).
     * @param anchorY Vertical anchor (<code>0..1</code>).
     * @return created icon graphic
     */
    public Graphic icon(String icon, int x, int y, int color, float anchorX, float anchorY)
    {
        return this.addGraphic(new IconGraphic(icon, x, y, color, anchorX, anchorY));
    }

    /**
     * Draw a drop shadow.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // The returned graphic can be positioned and sized by chaining
     *     var shadow = canvas.shadow(0xff000000, 0x00000000, 20);
     *
     *     shadow.xy(40, 40).wh(120, 60);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // The returned graphic can be positioned and sized by chaining
     *     var shadow = canvas.shadow(0xff000000, 0x00000000, 20);
     *
     *     shadow.xy(40, 40).wh(120, 60);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param primary ARGB color that fills inside.
     * @param secondary ARGB color that fills outside.
     * @param offset Fading shadow's distance from the given box using <code>x</code>,
     * <code>y</code>, <code>w</code>, and <code>h</code> arguments.
     * @return created shadow graphic
     */
    public Graphic shadow(int primary, int secondary, int offset)
    {
        return this.shadow(0, 0, 0, 0, primary, secondary, offset);
    }

    /**
     * Draw a drop shadow.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.shadow(40, 40, 120, 60, 0xff000000, 0x00000000, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.shadow(40, 40, 120, 60, 0xff000000, 0x00000000, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X coordinate of the rectangle relative to the graphics component.
     * @param y Y coordinate of the rectangle relative to the graphics component.
     * @param w Width of the rectangle.
     * @param h Height of the rectangle.
     * @param primary ARGB color that fills inside.
     * @param secondary ARGB color that fills outside.
     * @param offset Fading shadow's distance from the given box using <code>x</code>,
     * <code>y</code>, <code>w</code>, and <code>h</code> arguments.
     * @return created shadow graphic
     */
    public Graphic shadow(int x, int y, int w, int h, int primary, int secondary, int offset)
    {
        return this.addGraphic(new ShadowGraphic(x, y, w, h, primary, secondary, offset));
    }

    /**
     * Draw a hollow rectangle (frame) with a one pixel thick border.
     *
     * <pre>{@code
     * canvas.outline(20, 20, 160, 80, 0xffffffff);
     * }</pre>
     *
     * @param x X coordinate of the frame relative to the graphics component.
     * @param y Y coordinate of the frame relative to the graphics component.
     * @param w width of the frame.
     * @param h height of the frame.
     * @param color ARGB color of the frame.
     * @return created outline graphic
     */
    public Graphic outline(int x, int y, int w, int h, int color)
    {
        return this.outline(x, y, w, h, color, 1);
    }

    /**
     * Draw a hollow rectangle (frame) with a custom border thickness.
     *
     * <pre>{@code
     * canvas.outline(20, 20, 160, 80, 0xffffffff, 3);
     * }</pre>
     *
     * @param x X coordinate of the frame relative to the graphics component.
     * @param y Y coordinate of the frame relative to the graphics component.
     * @param w width of the frame.
     * @param h height of the frame.
     * @param color ARGB color of the frame.
     * @param thickness border thickness in pixels, at least {@code 1}.
     * @return created outline graphic
     */
    public Graphic outline(int x, int y, int w, int h, int color, int thickness)
    {
        return this.addGraphic(new OutlineGraphic(x, y, w, h, color, thickness));
    }

    /**
     * Draw a hollow rectangle at the origin. Position and size can be set by
     * chaining on the returned graphic ({@code .xy(..).wh(..)}).
     *
     * <pre>{@code
     * canvas.outline(0xffffffff).xy(20, 20).wh(160, 80);
     * }</pre>
     *
     * @param color ARGB color of the frame.
     * @return created outline graphic
     */
    public Graphic outline(int color)
    {
        return this.addGraphic(new OutlineGraphic(0, 0, 0, 0, color, 1));
    }

    /**
     * Draw a straight line with a one pixel thickness.
     *
     * <pre>{@code
     * canvas.line(10, 10, 190, 110, 0xffffffff);
     * }</pre>
     *
     * @param x1 X coordinate of the start point.
     * @param y1 Y coordinate of the start point.
     * @param x2 X coordinate of the end point.
     * @param y2 Y coordinate of the end point.
     * @param color ARGB color of the line.
     * @return created line graphic
     */
    public Graphic line(int x1, int y1, int x2, int y2, int color)
    {
        return this.line(x1, y1, x2, y2, color, 1);
    }

    /**
     * Draw a straight line with a custom thickness.
     *
     * <pre>{@code
     * canvas.line(10, 10, 190, 110, 0xff00ff00, 2);
     * }</pre>
     *
     * @param x1 X coordinate of the start point.
     * @param y1 Y coordinate of the start point.
     * @param x2 X coordinate of the end point.
     * @param y2 Y coordinate of the end point.
     * @param color ARGB color of the line.
     * @param thickness line thickness in pixels, at least {@code 1}.
     * @return created line graphic
     */
    public Graphic line(int x1, int y1, int x2, int y2, int color, int thickness)
    {
        return this.addGraphic(new LineGraphic(x1, y1, x2, y2, color, thickness));
    }

    /**
     * Draw a filled circle centered at the given point.
     *
     * <pre>{@code
     * canvas.circle(100, 60, 32, 0xff3366cc);
     * }</pre>
     *
     * @param x center X coordinate relative to the graphics component.
     * @param y center Y coordinate relative to the graphics component.
     * @param radius circle radius in pixels.
     * @param color ARGB fill color.
     * @return created ellipse graphic
     */
    public Graphic circle(int x, int y, int radius, int color)
    {
        int r = Math.max(0, radius);

        return this.ellipse(x - r, y - r, r * 2, r * 2, color);
    }

    /**
     * Draw a circle outline (ring) centered at the given point.
     *
     * <pre>{@code
     * canvas.ring(100, 60, 32, 0xffffffff, 2);
     * }</pre>
     *
     * @param x center X coordinate relative to the graphics component.
     * @param y center Y coordinate relative to the graphics component.
     * @param radius circle radius in pixels.
     * @param color ARGB ring color.
     * @param thickness ring thickness in pixels, at least {@code 1}.
     * @return created ellipse graphic
     */
    public Graphic ring(int x, int y, int radius, int color, int thickness)
    {
        int r = Math.max(0, radius);

        return this.ellipse(x - r, y - r, r * 2, r * 2, color, thickness);
    }

    /**
     * Draw a filled ellipse inside the given bounding box.
     *
     * <pre>{@code
     * canvas.ellipse(20, 20, 160, 80, 0x88ff6600);
     * }</pre>
     *
     * @param x X coordinate of the bounding box.
     * @param y Y coordinate of the bounding box.
     * @param w width of the bounding box.
     * @param h height of the bounding box.
     * @param color ARGB fill color.
     * @return created ellipse graphic
     */
    public Graphic ellipse(int x, int y, int w, int h, int color)
    {
        return this.ellipse(x, y, w, h, color, 0);
    }

    /**
     * Draw an outlined ellipse inside the given bounding box.
     *
     * <pre>{@code
     * canvas.ellipse(20, 20, 160, 80, 0xffffffff, 2);
     * }</pre>
     *
     * @param x X coordinate of the bounding box.
     * @param y Y coordinate of the bounding box.
     * @param w width of the bounding box.
     * @param h height of the bounding box.
     * @param color ARGB outline color.
     * @param thickness outline thickness in pixels, or {@code 0} for a filled ellipse.
     * @return created ellipse graphic
     */
    public Graphic ellipse(int x, int y, int w, int h, int color, int thickness)
    {
        return this.addGraphic(new EllipseGraphic(x, y, w, h, color, thickness));
    }

    /**
     * Draw a filled rounded rectangle with the given corner radius.
     *
     * <pre>{@code
     * canvas.roundedRect(20, 20, 160, 80, 8, 0xcc15181d);
     * }</pre>
     *
     * @param x X coordinate of the rectangle.
     * @param y Y coordinate of the rectangle.
     * @param w width of the rectangle.
     * @param h height of the rectangle.
     * @param radius corner radius in pixels.
     * @param color ARGB fill color.
     * @return created rounded rectangle graphic
     */
    public Graphic roundedRect(int x, int y, int w, int h, int radius, int color)
    {
        return this.roundedRect(x, y, w, h, radius, color, 0);
    }

    /**
     * Draw a rounded rectangle, either filled or outlined depending on the
     * thickness value. A thickness of {@code 0} draws a solid shape, while a
     * positive value draws only a border of that thickness.
     *
     * <pre>{@code
     * canvas.roundedRect(20, 20, 160, 80, 8, 0xffffffff, 2);
     * }</pre>
     *
     * @param x X coordinate of the rectangle.
     * @param y Y coordinate of the rectangle.
     * @param w width of the rectangle.
     * @param h height of the rectangle.
     * @param radius corner radius in pixels.
     * @param color ARGB fill or outline color.
     * @param thickness outline thickness in pixels, or {@code 0} for a filled shape.
     * @return created rounded rectangle graphic
     */
    public Graphic roundedRect(int x, int y, int w, int h, int radius, int color, int thickness)
    {
        return this.addGraphic(new RoundedRectGraphic(x, y, w, h, radius, color, thickness));
    }

    /**
     * Draw a vertical gradient. Alias of
     * {@link #gradient(int, int, int, int, int, int, boolean)} with
     * {@code horizontal = false}.
     *
     * <pre>{@code
     * canvas.verticalGradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00);
     * }</pre>
     *
     * @param x X coordinate of the gradient.
     * @param y Y coordinate of the gradient.
     * @param w width of the gradient.
     * @param h height of the gradient.
     * @param primary ARGB color at the top.
     * @param secondary ARGB color at the bottom.
     * @return created gradient graphic
     */
    public Graphic verticalGradient(int x, int y, int w, int h, int primary, int secondary)
    {
        return this.gradient(x, y, w, h, primary, secondary, false);
    }

    /**
     * Draw a vertical gradient at the origin. Position and size can be set by
     * chaining on the returned graphic.
     *
     * <pre>{@code
     * canvas.verticalGradient(0xff00ff00, 0x0000ff00).xy(20, 20).wh(160, 40);
     * }</pre>
     *
     * @param primary ARGB color at the top.
     * @param secondary ARGB color at the bottom.
     * @return created gradient graphic
     */
    public Graphic verticalGradient(int primary, int secondary)
    {
        return this.gradient(primary, secondary, false);
    }

    /**
     * Draw a horizontal gradient. Alias of
     * {@link #gradient(int, int, int, int, int, int, boolean)} with
     * {@code horizontal = true}.
     *
     * <pre>{@code
     * canvas.horizontalGradient(20, 20, 160, 40, 0xff00ff00, 0x0000ff00);
     * }</pre>
     *
     * @param x X coordinate of the gradient.
     * @param y Y coordinate of the gradient.
     * @param w width of the gradient.
     * @param h height of the gradient.
     * @param primary ARGB color at the left.
     * @param secondary ARGB color at the right.
     * @return created gradient graphic
     */
    public Graphic horizontalGradient(int x, int y, int w, int h, int primary, int secondary)
    {
        return this.gradient(x, y, w, h, primary, secondary, true);
    }

    /**
     * Draw a horizontal gradient at the origin. Position and size can be set by
     * chaining on the returned graphic.
     *
     * <pre>{@code
     * canvas.horizontalGradient(0xff00ff00, 0x0000ff00).xy(20, 20).wh(160, 40);
     * }</pre>
     *
     * @param primary ARGB color at the left.
     * @param secondary ARGB color at the right.
     * @return created gradient graphic
     */
    public Graphic horizontalGradient(int primary, int secondary)
    {
        return this.gradient(primary, secondary, true);
    }

    /**
     * Draw an edge vignette filling the whole graphics component frame. The
     * color fades to transparent towards the center.
     *
     * <pre>{@code
     * canvas.vignette(0xaa000000);
     * }</pre>
     *
     * @param color ARGB vignette color at the outer edges.
     * @return created vignette graphic
     */
    public Graphic vignette(int color)
    {
        return this.vignette(color, 24);
    }

    /**
     * Draw an edge vignette filling the whole graphics component frame with a
     * custom fade width.
     *
     * <pre>{@code
     * canvas.vignette(0xaa000000, 40);
     * }</pre>
     *
     * @param color ARGB vignette color at the outer edges.
     * @param size width of the fading band in pixels.
     * @return created vignette graphic
     */
    public Graphic vignette(int color, int size)
    {
        VignetteGraphic graphic = new VignetteGraphic(0, 0, 0, 0, color, size);

        graphic.relativeW = 1F;
        graphic.relativeH = 1F;

        return this.addGraphic(graphic);
    }

    /**
     * Draw an edge vignette inside the given box.
     *
     * <pre>{@code
     * canvas.vignette(20, 20, 160, 80, 0xaa000000, 24);
     * }</pre>
     *
     * @param x X coordinate of the vignette box.
     * @param y Y coordinate of the vignette box.
     * @param w width of the vignette box.
     * @param h height of the vignette box.
     * @param color ARGB vignette color at the outer edges.
     * @param size width of the fading band in pixels.
     * @return created vignette graphic
     */
    public Graphic vignette(int x, int y, int w, int h, int color, int size)
    {
        return this.addGraphic(new VignetteGraphic(x, y, w, h, color, size));
    }

    @DiscardMethod
    private <T extends Graphic> T addGraphic(T graphic)
    {
        this.change("Graphics");
        graphic.setOwner(this);
        this.graphics.add(graphic);

        return graphic;
    }

    /**
     * Marks this graphics component as changed for live UI updates. Call this
     * after modifying the graphics list or graphic properties directly so the
     * updated graphics are sent to the client.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     ui.button("Toggle").id("toggle").rx(0.5).ry(0.5, 80).wh(80, 20).anchor(0.5);
     *
     *     canvas.rect(20, 20, 60, 30, 0xff00ff00);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "toggle")
     *     {
     *         var canvas = uiContext.get("canvas");
     *
     *         canvas.graphics.get(0).primary = 0xffff0000;
     *         canvas.markGraphicsChanged();
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     ui.button("Toggle").id("toggle").rx(0.5).ry(0.5, 80).wh(80, 20).anchor(0.5);
     *
     *     canvas.rect(20, 20, 60, 30, 0xff00ff00);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.getLast() === "toggle")
     *     {
     *         var canvas = uiContext.get("canvas");
     *
     *         canvas.graphics.get(0).primary = 0xffff0000;
     *         canvas.markGraphicsChanged();
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void markGraphicsChanged()
    {
        this.change("Graphics");
    }

    /**
     * Create the client-side GUI widget for this graphics component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created graphics widget
     * copies this component's list of graphics and then receives the remaining
     * component properties. You normally create graphics components through
     * {@link IMappetUIBuilder#graphics()} instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply this component's properties
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiGraphics element = new GuiGraphics(mc);

        element.graphics.addAll(this.graphics);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (key.equals("Graphics"))
        {
            GuiGraphics graphics = (GuiGraphics) element;

            graphics.graphics.clear();
            graphics.graphics.addAll(this.graphics);
        }
    }

    /**
     * Serialize this graphics component's properties into the given NBT
     * compound, writing its list of drawn graphics under the {@code "Graphics"}
     * key. Used internally when the UI is sent between the server and client or
     * stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // Graphics are serialized together with the component's other properties
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     // Graphics are serialized together with the component's other properties
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (Graphic graphic : this.graphics)
        {
            list.add(Graphic.toNBT(graphic));
        }

        tag.put("Graphics", list);
    }

    /**
     * Deserialize this graphics component's properties from the given NBT
     * compound, restoring its list of drawn graphics from the {@code "Graphics"}
     * key when present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "canvas")
     *     {
     *         uiContext.get("canvas").rect(40, 40, 40, 40, 0xffffffff);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var canvas = ui.graphics().id("canvas").rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *
     *     canvas.rect(20, 20, 160, 80, 0x88ff0000);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "canvas")
     *     {
     *         uiContext.get("canvas").rect(40, 40, 40, 40, 0xffffffff);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Graphics"))
        {
            NbtList list = tag.getList("Graphics", Constants.NBT.TAG_COMPOUND);

            this.graphics.clear();

            for (int i = 0, c = list.size(); i < c; i++)
            {
                Graphic graphic = Graphic.fromNBT(list.getCompound(i));

                if (graphic != null)
                {
                    this.graphics.add(graphic);
                }
            }
        }
    }
}
