package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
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
        this.change("Texture");

        this.texture = texture == null ? "" : texture;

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
        this.change("Color");

        this.color = color;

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
        this.change("TextureSize");

        this.textureWidth = Math.max(1, width);
        this.textureHeight = Math.max(1, height);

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

        if (element instanceof StyledImageElement styled)
        {
            styled.hoverColor = this.hoverColor;
            styled.disabledColor = this.disabledColor;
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

        public StyledImageElement(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            int originalColor = this.color;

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
        }
    }
}
