package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

/**
 * Image UI component.
 *
 * <p>Draws a texture resource location inside the component's frame. The
 * texture is scaled to fit the component size.</p>
 *
 * <p>Created with {@code ui.image(texture)} or
 * {@code ui.image(texture, width, height)} on a builder obtained from
 * {@code mappet.createUI(...)}. Texture path, tint color and source texture
 * size can be changed later with the component's setters.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var image = ui.image("minecraft:textures/gui/container/inventory.png", 176, 166);
 *
 *     image.texture("minecraft:textures/item/diamond.png")
 *         .textureSize(16, 16)
 *         .color(0xffffffff)
 *         .id("icon");
 *     image.rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var image = ui.image("minecraft:textures/gui/container/inventory.png", 176, 166);
 *
 *     image.texture("minecraft:textures/item/diamond.png")
 *         .textureSize(16, 16)
 *         .color(0xffffffff)
 *         .id("icon");
 *     image.rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
 *     c.getClient().openUI(ui);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UIImageComponent extends UIComponent
{
    public String texture = "";
    public int color = 0xffffffff;
    public int textureWidth = 256;
    public int textureHeight = 256;

    /**
     * Optional tint color (ARGB hex) used while the mouse cursor hovers over
     * this component. When {@code null}, the normal tint color is used.
     */
    public Integer hoverColor;

    /**
     * Optional tint color (ARGB hex) used while this component is disabled.
     * When {@code null}, the normal tint color is used.
     */
    public Integer disabledColor;

    /**
     * Optional background color drawn behind the image (ARGB hex).
     */
    public Integer background;

    /**
     * Optional background color used while the mouse cursor hovers over this component.
     */
    public Integer hoverBackground;

    /**
     * Optional background color used while this component is disabled.
     */
    public Integer disabledBackground;

    /** Optional border color drawn around the component frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over this component. */
    public Integer hoverBorderColor;

    /** Optional border color used while this component is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /**
     * Corner radius of the background and border in pixels, clamped to
     * {@code 0..32}. Zero draws sharp rectangular corners. The texture itself
     * is not clipped to the rounded shape.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png").radius(6);
     * }</pre>
     */
    public int radius = 0;

    /** Horizontal offset in pixels of the texture region inside the source texture. */
    public int regionX;

    /** Vertical offset in pixels of the texture region inside the source texture. */
    public int regionY;

    /**
     * Width in pixels of the texture region. A value of {@code 0} (together
     * with {@link #regionHeight}{@code == 0}) means the whole texture is used.
     */
    public int regionWidth;

    /** Height in pixels of the texture region. See {@link #regionWidth}. */
    public int regionHeight;

    /** Whether the image should preserve its source aspect ratio when fitted into the frame. */
    public boolean keepAspect;

    /** Whether the texture should be tiled (repeated) across the frame. */
    public boolean tile;

    /**
     * Set the resource location of the texture drawn by this component, for
     * example {@code "minecraft:textures/item/diamond.png"}. Passing
     * {@code null} clears the texture. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png");
     *
     *     image.texture("minecraft:textures/item/gold_ingot.png").id("icon");
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png");
     *
     *     image.texture("minecraft:textures/item/gold_ingot.png").id("icon");
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param texture texture resource location, or {@code null} to clear it
     * @return this component
     */
    public UIImageComponent texture(String texture)
    {
        String value = texture == null ? "" : texture;

        if (!this.texture.equals(value))
        {
            this.change("Texture");
            this.texture = value;
        }

        return this;
    }

    /**
     * Set the tint color applied to the texture as an ARGB integer
     * ({@code 0xAARRGGBB}). The default is white ({@code 0xffffffff}), which
     * leaves the texture unchanged. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").color(0x80ffffff).id("icon");
     *
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").color(0x80ffffff).id("icon");
     *
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param color ARGB tint color
     * @return this component
     */
    public UIImageComponent color(int color)
    {
        if (this.color != color)
        {
            this.change("Color");
            this.color = color;
        }

        return this;
    }

    /**
     * Set the tint color applied to the texture while the mouse cursor hovers
     * over this component, as an ARGB integer ({@code 0xAARRGGBB}). When no
     * hover color is set, hovering keeps the normal tint color. Returns this
     * component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.hoverColor(0xffffff88).disabledColor(0x55ffffff);
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.hoverColor(0xffffff88).disabledColor(0x55ffffff);
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * <p>Updating the hover color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").hoverColor(0xffffaa00);
     * }</pre>
     *
     * @param color hover tint color as an ARGB hex integer
     * @return this component
     */
    public UIImageComponent hoverColor(int color)
    {
        this.change("HoverColor");

        this.hoverColor = color;

        return this;
    }

    /**
     * Set the tint color applied to the texture while this component is
     * disabled through {@link #enabled(boolean)} with {@code false}, as an ARGB
     * integer ({@code 0xAARRGGBB}). When no disabled color is set, the
     * component keeps its normal tint color when disabled. Returns this
     * component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.hoverColor(0xffffff88).disabledColor(0x55ffffff).enabled(false);
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.hoverColor(0xffffff88).disabledColor(0x55ffffff).enabled(false);
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * <p>Updating the disabled color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").disabledColor(0x55ffffff);
     * }</pre>
     *
     * @param color disabled tint color as an ARGB hex integer
     * @return this component
     */
    public UIImageComponent disabledColor(int color)
    {
        this.change("DisabledColor");

        this.disabledColor = color;

        return this;
    }

    /**
     * Set the source texture dimensions in pixels used when scaling the texture
     * to the component's frame. Width and height are clamped to at least 1 and
     * both default to 256. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/gui/container/inventory.png").textureSize(176, 166).id("panel");
     *
     *     image.rxy(0.5, 0.5).wh(176, 166).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/gui/container/inventory.png").textureSize(176, 166).id("panel");
     *
     *     image.rxy(0.5, 0.5).wh(176, 166).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param width texture width in pixels
     * @param height texture height in pixels
     * @return this component
     */
    public UIImageComponent textureSize(int width, int height)
    {
        this.change("TextureWidth", "TextureHeight");

        this.textureWidth = Math.max(1, width);
        this.textureHeight = Math.max(1, height);

        return this;
    }

    /**
     * Set the texture region (sprite) to draw from the source texture. The
     * region is specified in texture pixels and allows drawing a fragment of a
     * larger atlas or sprite sheet. Passing a width or height of {@code 0}
     * resets the region to the whole texture.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/gui/container/inventory.png")
     *     .textureSize(256, 256)
     *     .region(0, 0, 176, 166);}</pre>
     *
     * @param x horizontal offset in texture pixels
     * @param y vertical offset in texture pixels
     * @param width region width in texture pixels, or 0 to use the whole texture
     * @param height region height in texture pixels, or 0 to use the whole texture
     * @return this component
     */
    public UIImageComponent region(int x, int y, int width, int height)
    {
        this.change("RegionX", "RegionY", "RegionWidth", "RegionHeight");

        this.regionX = Math.max(0, x);
        this.regionY = Math.max(0, y);
        this.regionWidth = Math.max(0, width);
        this.regionHeight = Math.max(0, height);

        return this;
    }

    /**
     * Enable or disable preserving the source aspect ratio when scaling the
     * image into the component frame. When enabled, the image is fitted and
     * centered inside the frame instead of being stretched.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .textureSize(16, 16).keepAspect(true);}</pre>
     *
     * @param keepAspect {@code true} to keep aspect ratio, {@code false} to stretch
     * @return this component
     */
    public UIImageComponent keepAspect(boolean keepAspect)
    {
        this.change("KeepAspect");

        this.keepAspect = keepAspect;

        return this;
    }

    /**
     * Enable or disable tiling (repeating) the texture across the component
     * frame. Tiles are drawn using the configured region (or whole texture) at
     * its natural pixel size and clipped to the component frame.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/block/stone.png")
     *     .textureSize(16, 16).tile(true);}</pre>
     *
     * @param tile {@code true} to tile the texture, {@code false} to draw it once
     * @return this component
     */
    public UIImageComponent tile(boolean tile)
    {
        this.change("Tile");

        this.tile = tile;

        return this;
    }

    /**
     * Alias for {@link #tile(boolean)} that enables or disables texture tiling.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/block/stone.png")
     *     .textureSize(16, 16).repeat(true);}</pre>
     *
     * @param repeat {@code true} to repeat the texture, {@code false} to draw it once
     * @return this component
     */
    public UIImageComponent repeat(boolean repeat)
    {
        return this.tile(repeat);
    }

    /**
     * Set the background color drawn behind the image as an ARGB hex integer.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .background(0xff202020).borderColor(0xffffffff).borderThickness(1);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIImageComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * image component. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .background(0xff202020).hoverBackground(0xff334455);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIImageComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this image component is disabled.
     * When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png").enabled(false)
     *     .background(0xff202020).disabledBackground(0xff111111);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIImageComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the component frame.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png").borderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIImageComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this
     * component.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIImageComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this component is disabled.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png").enabled(false)
     *     .borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIImageComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIImageComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this component in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIImageComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the background and border in pixels and mark
     * the {@code "Radius"} property as changed. Values are clamped to the
     * {@code 0..32} range; {@code 0} draws sharp rectangular corners. The
     * texture itself is not clipped to the rounded shape.
     *
     * <pre>{@code
     * ui.image("minecraft:textures/item/diamond.png")
     *     .background(0xff202020).borderColor(0xffffffff).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIImageComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the underlying client-side image GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the image element configured
     * with this component's texture, tint, texture size and layout properties.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *
     *     image.rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledImageElement element = new StyledImageElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Internal helper that copies this component's texture, tint colors and
     * texture dimensions onto the given image element.
     *
     * @param element image element to configure
     */
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiImageElement element)
    {
        element.texture = this.texture;
        element.color = this.color;
        element.textureWidth = this.textureWidth;
        element.textureHeight = this.textureHeight;
        element.regionX = this.regionX;
        element.regionY = this.regionY;
        element.regionWidth = this.regionWidth;
        element.regionHeight = this.regionHeight;
        element.keepAspect = this.keepAspect;
        element.tile = this.tile;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);

        if (element instanceof StyledImageElement styled)
        {
            styled.hoverColor = this.hoverColor;
            styled.disabledColor = this.disabledColor;
            styled.radius = Math.max(0, Math.min(32, this.radius));
        }
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiImageElement image)
        {
            this.applyTo(image);
        }
    }

    /**
     * Serialize this component and its image settings into the given NBT
     * compound under the keys {@code Texture}, {@code Color},
     * {@code TextureWidth} and {@code TextureHeight}, in addition to the base
     * component fields. Optional {@code HoverColor} and {@code DisabledColor}
     * keys are only written when those colors are set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var image = ui.image("minecraft:textures/item/diamond.png").id("icon");
     *     var tag = mappet.createCompound();
     *
     *     image.color(0x80ffffff).textureSize(16, 16);
     *     image.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Texture", this.texture);
        tag.putInt("Color", this.color);

        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }

        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }

        tag.putInt("TextureWidth", this.textureWidth);
        tag.putInt("TextureHeight", this.textureHeight);
        tag.putInt("RegionX", this.regionX);
        tag.putInt("RegionY", this.regionY);
        tag.putInt("RegionWidth", this.regionWidth);
        tag.putInt("RegionHeight", this.regionHeight);
        tag.putBoolean("KeepAspect", this.keepAspect);
        tag.putBoolean("Tile", this.tile);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }
        if (this.disabledBorderColor != null)
        {
            tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        }
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", Math.max(0, Math.min(32, this.radius)));
    }

    /**
     * Load this component's texture, tint color and texture dimensions from the
     * given NBT compound when the {@code Texture}, {@code Color},
     * {@code TextureWidth} and {@code TextureHeight} fields are present.
     * Optional {@code HoverColor} and {@code DisabledColor} fields are read
     * when present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var image = mappet.createUI(c, "handler").image("minecraft:textures/item/diamond.png").id("icon");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Texture", "minecraft:textures/item/gold_ingot.png");
     *     tag.setInt("Color", 0xffffffff);
     *     tag.setInt("TextureWidth", 16);
     *     tag.setInt("TextureHeight", 16);
     *     image.deserializeNBT(tag.getNbtCompound());
     *     c.send("Texture: " + image.texture);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Texture"))
        {
            this.texture = tag.getString("Texture");
        }
        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
        if (tag.contains("TextureWidth"))
        {
            this.textureWidth = tag.getInt("TextureWidth");
        }
        if (tag.contains("TextureHeight"))
        {
            this.textureHeight = tag.getInt("TextureHeight");
        }
        if (tag.contains("RegionX"))
        {
            this.regionX = Math.max(0, tag.getInt("RegionX"));
        }
        if (tag.contains("RegionY"))
        {
            this.regionY = Math.max(0, tag.getInt("RegionY"));
        }
        if (tag.contains("RegionWidth"))
        {
            this.regionWidth = Math.max(0, tag.getInt("RegionWidth"));
        }
        if (tag.contains("RegionHeight"))
        {
            this.regionHeight = Math.max(0, tag.getInt("RegionHeight"));
        }
        if (tag.contains("KeepAspect"))
        {
            this.keepAspect = tag.getBoolean("KeepAspect");
        }
        if (tag.contains("Tile"))
        {
            this.tile = tag.getBoolean("Tile");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }

    /**
     * Internal image element that temporarily substitutes its tint color while
     * drawing when it is disabled or hovered and a corresponding color was
     * configured on the component, and restores the original color afterwards.
     */
    private class StyledImageElement extends GuiImageElement
    {
        public Integer hoverColor;
        public Integer disabledColor;
        public int radius = 0;

        public StyledImageElement(MinecraftClient mc)
        {
            super(mc);
        }

        private static int normalizeColor(int color)
        {
            return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        }

        @Override
        public void draw(GuiContext context)
        {
            int originalColor = this.color;
            int radius = Math.max(0, Math.min(32, this.radius));

            if (radius <= 0)
            {
                try
                {
                    if (!this.isEnabled() && this.disabledColor != null)
                    {
                        this.color = this.disabledColor;
                    }
                    else if (this.area.isInside(context) && this.hoverColor != null)
                    {
                        this.color = this.hoverColor;
                    }

                    super.draw(context);
                }
                finally
                {
                    this.color = originalColor;
                }

                return;
            }

            DrawContext draw = context.drawContext;
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            Integer background = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                this.disabledBackground, disabled, hovered);
            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, disabled, hovered);
            int thickness = Math.max(1, this.borderThickness);
            Integer originalBackground = this.background;
            Integer originalHoverBackground = this.hoverBackground;
            Integer originalDisabledBackground = this.disabledBackground;
            Integer originalBorderColor = this.borderColor;
            Integer originalHoverBorderColor = this.hoverBorderColor;
            Integer originalDisabledBorderColor = this.disabledBorderColor;

            try
            {
                if (disabled && this.disabledColor != null)
                {
                    this.color = this.disabledColor;
                }
                else if (hovered && this.hoverColor != null)
                {
                    this.color = this.hoverColor;
                }

                this.background = null;
                this.hoverBackground = null;
                this.disabledBackground = null;
                this.borderColor = null;
                this.hoverBorderColor = null;
                this.disabledBorderColor = null;

                if (draw != null && this.area.w > 0 && this.area.h > 0 && background != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(background), radius);
                }

                super.draw(context);

                if (draw != null && this.area.w > 0 && this.area.h > 0 && border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), thickness, radius);
                }
            }
            finally
            {
                this.color = originalColor;
                this.background = originalBackground;
                this.hoverBackground = originalHoverBackground;
                this.disabledBackground = originalDisabledBackground;
                this.borderColor = originalBorderColor;
                this.hoverBorderColor = originalHoverBorderColor;
                this.disabledBorderColor = originalDisabledBorderColor;
            }
        }
    }
}
