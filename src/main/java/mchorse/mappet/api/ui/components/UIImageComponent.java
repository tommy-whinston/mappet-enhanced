package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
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
        GuiImageElement element = new GuiImageElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiImageElement element)
    {
        element.texture = this.texture;
        element.color = this.color;
        element.textureWidth = this.textureWidth;
        element.textureHeight = this.textureHeight;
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
     * component fields.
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
        tag.putInt("TextureWidth", this.textureWidth);
        tag.putInt("TextureHeight", this.textureHeight);
    }

    /**
     * Load this component's texture, tint color and texture dimensions from the
     * given NBT compound when the {@code Texture}, {@code Color},
     * {@code TextureWidth} and {@code TextureHeight} fields are present.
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
        if (tag.contains("TextureWidth"))
        {
            this.textureWidth = tag.getInt("TextureWidth");
        }
        if (tag.contains("TextureHeight"))
        {
            this.textureHeight = tag.getInt("TextureHeight");
        }
    }
}
