package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.client.gui.utils.MappetTexturePicker;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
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

    /** Optional tint color (ARGB) used while hovered. */
    public Integer hoverColor;
    /** Optional tint color (ARGB) used while disabled. */
    public Integer disabledColor;

    /** Optional background color drawn behind the texture. */
    public Integer background;
    /** Optional background color while hovered. */
    public Integer hoverBackground;
    /** Optional background color while disabled. */
    public Integer disabledBackground;

    /** Optional normal border color. */
    public Integer borderColor;
    /** Optional border color while hovered. */
    public Integer hoverBorderColor;
    /** Optional border color while disabled. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /**
     * Corner radius of the background and border in pixels, clamped to
     * {@code 0..32}. Zero draws sharp rectangular corners. The texture itself
     * is not clipped to the rounded shape.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/block/stone.png").radius(6);
     * }</pre>
     */
    public int radius = 0;

    /** Horizontal offset of the texture region in source texture pixels. */
    public int regionX;
    /** Vertical offset of the texture region in source texture pixels. */
    public int regionY;
    /** Width of the texture region in pixels, or {@code 0} for the whole texture. */
    public int regionWidth;
    /** Height of the texture region in pixels, or {@code 0} for the whole texture. */
    public int regionHeight;

    /** Whether the texture aspect ratio is preserved when fitted into the frame. */
    public boolean keepAspect;
    /** Whether the texture is tiled across the element frame. */
    public boolean tile;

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
     * Set the tint color applied to the texture while hovered as an ARGB
     * integer ({@code 0xAARRGGBB}).
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/block/stone.png").hoverColor(0xffffffff);
     * }</pre>
     *
     * @param color hover tint color
     * @return this component
     */
    public UITextureComponent hoverColor(int color)
    {
        this.change("HoverColor");
        this.hoverColor = color;

        return this;
    }

    /**
     * Set the tint color applied to the texture while disabled as an ARGB
     * integer ({@code 0xAARRGGBB}).
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/block/stone.png").disabledColor(0x88888888).enabled(false);
     * }</pre>
     *
     * @param color disabled tint color
     * @return this component
     */
    public UITextureComponent disabledColor(int color)
    {
        this.change("DisabledColor");
        this.disabledColor = color;

        return this;
    }

    /**
     * Set the texture region (sprite) drawn from the source texture, in source
     * texture pixels. Passing zero width or height uses the whole texture.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/gui/container/inventory.png").textureSize(256, 256).region(0, 0, 176, 166);
     * }</pre>
     *
     * @param x horizontal offset in texture pixels
     * @param y vertical offset in texture pixels
     * @param width region width in pixels, or {@code 0} for the whole texture
     * @param height region height in pixels, or {@code 0} for the whole texture
     * @return this component
     */
    public UITextureComponent region(int x, int y, int width, int height)
    {
        this.change("RegionX", "RegionY", "RegionWidth", "RegionHeight");
        this.regionX = Math.max(0, x);
        this.regionY = Math.max(0, y);
        this.regionWidth = Math.max(0, width);
        this.regionHeight = Math.max(0, height);

        return this;
    }

    /**
     * Enable or disable preserving the texture aspect ratio when fitting the
     * image into the component frame.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").textureSize(16, 16).keepAspect(true);
     * }</pre>
     *
     * @param keepAspect {@code true} to preserve aspect ratio
     * @return this component
     */
    public UITextureComponent keepAspect(boolean keepAspect)
    {
        this.change("KeepAspect");
        this.keepAspect = keepAspect;

        return this;
    }

    /**
     * Enable or disable tiling of the texture across the component frame.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/block/stone.png").textureSize(16, 16).tile(true);
     * }</pre>
     *
     * @param tile {@code true} to tile the texture
     * @return this component
     */
    public UITextureComponent tile(boolean tile)
    {
        this.change("Tile");
        this.tile = tile;

        return this;
    }

    /**
     * Alias for {@link #tile(boolean)}.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/block/stone.png").textureSize(16, 16).repeat(true);
     * }</pre>
     *
     * @param repeat {@code true} to repeat the texture
     * @return this component
     */
    public UITextureComponent repeat(boolean repeat)
    {
        return this.tile(repeat);
    }

    /**
     * Set the background color drawn behind the texture in ARGB format.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").background(0xff202020);
     * }</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextureComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the background color drawn behind the texture while hovered.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").background(0xff202020).hoverBackground(0xff334455);
     * }</pre>
     *
     * @param color ARGB hover background color
     * @return this component
     */
    public UITextureComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color drawn behind the texture while disabled.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").background(0xff202020).disabledBackground(0xff111111).enabled(false);
     * }</pre>
     *
     * @param color ARGB disabled background color
     * @return this component
     */
    public UITextureComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the normal border color drawn around the texture component.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UITextureComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color drawn around the texture component while hovered.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").hoverBorderColor(0xffffff88);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UITextureComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color drawn around the texture component while disabled.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").disabledBorderColor(0xff555555).enabled(false);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UITextureComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").borderColors(0xffffffff, 0xffffff88, 0xff555555);
     * }</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITextureComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code
     * ui.texture("minecraft:textures/item/diamond.png").borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITextureComponent borderThickness(int thickness)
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
     * ui.texture("minecraft:textures/block/stone.png")
     *     .background(0xff202020).borderColor(0xffffffff).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UITextureComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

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
        StyledTextureElement element = new StyledTextureElement(mc, context);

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

        if (element instanceof StyledTextureElement styled)
        {
            styled.hoverColor = this.hoverColor;
            styled.disabledColor = this.disabledColor;
            styled.radius = Math.max(0, Math.min(32, this.radius));
        }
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
            this.applyTo(image);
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
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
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

    @Environment(EnvType.CLIENT)
    private class StyledTextureElement extends GuiImageElement
    {
        public Integer hoverColor;
        public Integer disabledColor;
        public int radius = 0;

        private final UIContext context;

        StyledTextureElement(MinecraftClient mc, UIContext context)
        {
            super(mc);
            this.context = context;
        }

        private int normalizeColor(int color)
        {
            return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        }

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

                MappetTexturePicker.open(this.mc, current, id ->
                {
                    if (id == null)
                    {
                        return;
                    }

                    UITextureComponent.this.texture = id.toString();
                    UITextureComponent.this.applyTo(this);

                    if (!UITextureComponent.this.id.isEmpty())
                    {
                        this.context.data.putString(UITextureComponent.this.id, UITextureComponent.this.texture);
                        this.context.dirty(UITextureComponent.this.id, UITextureComponent.this.updateDelay);
                    }
                });

                return true;
            }

            return false;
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
                        this.normalizeColor(background), radius);
                }

                super.draw(context);

                if (draw != null && this.area.w > 0 && this.area.h > 0 && border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.normalizeColor(border), thickness, radius);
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
