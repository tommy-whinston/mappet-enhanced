package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mappet.client.gui.utils.MappetTexturePicker;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

/**
 * Texture picker UI component.
 *
 * <p>Displays a texture resource location inside the component's frame and
 * lets the player pick a different texture by clicking on it. Clicking opens
 * Mappet's texture picker ({@link MappetTexturePicker}); selecting a texture
 * updates the displayed image and, when the component has an ID, sends the
 * new resource location string to the handler script under that ID.</p>
 *
 * <p>The component is created with {@code ui.texture(texture)} (or with a
 * width and height variant) on a builder obtained from
 * {@code mappet.createUI(...)}. The texture path, ARGB tint color and source
 * texture size can be changed later with this component's setters.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var picker = ui.texture("minecraft:textures/block/stone.png");
 *
 *     picker.textureSize(16, 16).color(0xffffffff).id("texture");
 *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *
 *     if (uiContext.getLast() === "texture")
 *     {
 *         c.send("Selected texture: " + uiContext.getData().getString("texture"));
 *     }
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var picker = ui.texture("minecraft:textures/block/stone.png");
 *
 *     picker.textureSize(16, 16).color(0xffffffff).id("texture");
 *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UITextureComponent extends UIComponent
{
    public String texture = "";
    public int color = 0xffffffff;
    public int textureWidth = 256;
    public int textureHeight = 256;

    /**
     * Set the resource location of the texture displayed by this component, for
     * example {@code "minecraft:textures/block/stone.png"}. Passing {@code null}
     * clears the texture (resets it to an empty string). Returns this component
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var picker = ui.texture("minecraft:textures/block/stone.png").id("texture");
     *
     *     picker.texture("minecraft:textures/block/oak_planks.png");
     *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param texture texture resource location, or {@code null} to clear it
     * @return this component
     */
    public UITextureComponent texture(String texture)
    {
        this.change("Texture");

        this.texture = texture == null ? "" : texture;

        return this;
    }

    /**
     * Set the tint color applied to the displayed texture as an ARGB integer
     * ({@code 0xAARRGGBB}). The default is white ({@code 0xffffffff}), which
     * leaves the texture colors unchanged. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var picker = ui.texture("minecraft:textures/block/stone.png").color(0x80ffffff).id("texture");
     *
     *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB tint color
     * @return this component
     */
    public UITextureComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Set the source texture dimensions in pixels used when scaling the texture
     * to the component's frame. Width and height are clamped to at least 1, and
     * both default to 256. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var picker = ui.texture("minecraft:textures/block/stone.png").textureSize(16, 16).id("texture");
     *
     *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param width source texture width in pixels (minimum 1)
     * @param height source texture height in pixels (minimum 1)
     * @return this component
     */
    public UITextureComponent textureSize(int width, int height)
    {
        this.change("TextureWidth", "TextureHeight");

        this.textureWidth = Math.max(1, width);
        this.textureHeight = Math.max(1, height);

        return this;
    }

    /**
     * Create the underlying client-side image GUI element for the given
     * Minecraft client and UI context. The created element is configured with
     * this component's texture, tint color, source texture size and layout
     * properties, and clicking it opens Mappet's texture picker. Choosing a new
     * texture in the picker updates the element and, if this component has an
     * ID, writes the new resource location into the UI data and marks the
     * component as dirty so the handler can react to the change.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var picker = ui.texture("minecraft:textures/block/stone.png").id("texture");
     *
     *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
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
        GuiImageElement element = new GuiImageElement(mc)
        {
            @Override
            public boolean mouseClicked(GuiContext guiContext)
            {
                if (super.mouseClicked(guiContext))
                {
                    return true;
                }

                if (this.isEnabled() && this.area.isInside(guiContext) && guiContext.mouseButton == 0)
                {
                    Identifier current = Identifier.tryParse(UITextureComponent.this.texture);

                    MappetTexturePicker.open(mc, current, id ->
                    {
                        if (id == null)
                        {
                            return;
                        }

                        UITextureComponent.this.texture = id.toString();
                        UITextureComponent.this.applyTo(this);

                        if (!UITextureComponent.this.id.isEmpty())
                        {
                            context.data.putString(UITextureComponent.this.id, UITextureComponent.this.texture);
                            context.dirty(UITextureComponent.this.id, UITextureComponent.this.updateDelay);
                        }
                    });

                    return true;
                }

                return false;
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiImageElement element)
    {
        element.texture = this.texture;
        element.color = this.color;
        element.textureWidth = this.textureWidth;
        element.textureHeight = this.textureHeight;
    }

    /**
     * Apply a single changed property to the underlying GUI element when a
     * partial update arrives from the server. Handles the {@code Texture},
     * {@code Color}, {@code TextureWidth} and {@code TextureHeight} properties
     * by copying the corresponding component fields onto the image element, and
     * delegates all other properties to the base component.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var picker = ui.texture("minecraft:textures/block/stone.png").id("texture");
     *
     *     picker.rxy(0.5, 0.5).wh(64, 64).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "texture")
     *     {
     *         uiContext.get("texture").texture("minecraft:textures/block/oak_planks.png");
     *         uiContext.get("texture").color(0xff88ff88);
     *         uiContext.sendToPlayer();
     *     }
     * }
     * }</pre>
     *
     * @param context UI context used to apply the property
     * @param key name of the changed property
     * @param element GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiImageElement image)
        {
            if ("Texture".equals(key))
            {
                image.texture = this.texture;
            }
            else if ("Color".equals(key))
            {
                image.color = this.color;
            }
            else if ("TextureWidth".equals(key))
            {
                image.textureWidth = this.textureWidth;
            }
            else if ("TextureHeight".equals(key))
            {
                image.textureHeight = this.textureHeight;
            }
        }
    }

    /**
     * Write this component's current texture resource location into the given
     * NBT compound under the component's ID. Nothing is written if the
     * component has no ID. This is the value that the handler receives in the
     * UI data after the player picks a texture.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var picker = mappet.createUI(c, "handler").texture("minecraft:textures/block/stone.png").id("texture");
     *     var tag = mappet.createCompound();
     *
     *     picker.populateData(tag.getNbtCompound());
     *     c.send("Selected texture: " + tag.getString("texture"));
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putString(this.id, this.texture);
        }
    }

    /**
     * Serialize this component and its texture settings into the given NBT
     * compound under the keys {@code Texture}, {@code Color},
     * {@code TextureWidth} and {@code TextureHeight}, in addition to the base
     * component fields.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var picker = ui.texture("minecraft:textures/block/stone.png").id("texture");
     *     var tag = mappet.createCompound();
     *
     *     picker.color(0x80ffffff).textureSize(16, 16);
     *     picker.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to serialize this component into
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
     * Load this component's texture resource location, tint color and source
     * texture dimensions from the given NBT compound when the {@code Texture},
     * {@code Color}, {@code TextureWidth} and {@code TextureHeight} keys are
     * present. Missing keys leave the corresponding fields unchanged.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var picker = mappet.createUI(c, "handler").texture("minecraft:textures/block/stone.png").id("texture");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Texture", "minecraft:textures/block/oak_planks.png");
     *     tag.setInt("Color", 0xffffffff);
     *     tag.setInt("TextureWidth", 16);
     *     tag.setInt("TextureHeight", 16);
     *     picker.deserializeNBT(tag.getNbtCompound());
     *     c.send("Texture: " + picker.texture);
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's texture settings from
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
