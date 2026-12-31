package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

/**
 * Separator UI component.
 *
 * <p>Draws a line that separates other components. By default it is a
 * horizontal, one-pixel thick line colored {@code 0xffaaaaaa}. A horizontal
 * separator spans the full width of its frame and is centered vertically,
 * while a vertical separator spans the full height of its frame and is
 * centered horizontally.</p>
 *
 * <p>Create it through {@code ui.separator()} or {@code ui.separator(color)}
 * on a UI builder obtained with {@code mappet.createUI(...)}, configure its
 * color, thickness and orientation, position it with layout methods and open
 * the UI on the player.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var separator = ui.separator(0xffffffff).thickness(2).id("divider");
 *
 *     separator.rxy(0.5, 0.5).wh(200, 2).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var separator = ui.separator(0xffffffff).thickness(2).id("divider");
 *
 *     separator.rxy(0.5, 0.5).wh(200, 2).anchor(0.5);
 *     c.getClient().openUI(ui);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UISeparatorComponent extends UIComponent
{
    public int color = 0xffaaaaaa;
    public int thickness = 1;
    public boolean vertical = false;

    /**
     * Set the color of the separator line in ARGB ({@code 0xAARRGGBB})
     * format. The default color is {@code 0xffaaaaaa}. Returns this component
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator().color(0xffffffff).id("divider");
     *
     *     separator.rxy(0.5, 0.5).wh(200, 2).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the separator line
     * @return this component
     */
    public UISeparatorComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Set the thickness of the separator line in pixels. Values below
     * {@code 1} are clamped to {@code 1} so the line is always visible. The
     * default thickness is {@code 1}. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator().thickness(3).id("divider");
     *
     *     separator.rxy(0.5, 0.5).wh(200, 3).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param thickness line thickness in pixels, clamped to at least 1
     * @return this component
     */
    public UISeparatorComponent thickness(int thickness)
    {
        this.change("Thickness");

        this.thickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set whether the separator is drawn vertically. A horizontal separator
     * spans the full width of the component and is centered vertically, while
     * a vertical separator spans the full height and is centered horizontally.
     * Defaults to {@code false}. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator().vertical(true).id("divider");
     *
     *     separator.rxy(0.5, 0.5).wh(2, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param vertical {@code true} for a vertical separator, {@code false} for a horizontal one
     * @return this component
     */
    public UISeparatorComponent vertical(boolean vertical)
    {
        this.change("Vertical");

        this.vertical = vertical;

        return this;
    }

    /**
     * Create the underlying client-side separator GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the element configured with this
     * component's color, thickness, orientation and layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator(0xffaaaaaa).id("divider");
     *
     *     separator.rxy(0.5, 0.5).wh(200, 2).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiSeparatorElement element = new GuiSeparatorElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiSeparatorElement element)
    {
        element.color = this.color;
        element.thickness = Math.max(1, this.thickness);
        element.vertical = this.vertical;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiSeparatorElement separator)
        {
            if (key.equals("Color"))
            {
                separator.color = this.color;
            }
            else if (key.equals("Thickness"))
            {
                separator.thickness = Math.max(1, this.thickness);
            }
            else if (key.equals("Vertical"))
            {
                separator.vertical = this.vertical;
            }
        }
    }

    /**
     * Serialize this component and its separator settings ({@code Color},
     * {@code Thickness} and {@code Vertical}) into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator(0xffffffff).thickness(2).vertical(true);
     *     var tag = mappet.createCompound();
     *
     *     separator.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Color", this.color);
        tag.putInt("Thickness", this.thickness);
        tag.putBoolean("Vertical", this.vertical);
    }

    /**
     * Load this component's separator settings from the given NBT compound
     * when the {@code Color}, {@code Thickness} and {@code Vertical} fields
     * are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Color", 0xffffffff);
     *     tag.setInt("Thickness", 2);
     *     tag.setBoolean("Vertical", true);
     *     separator.deserializeNBT(tag.getNbtCompound());
     *     c.send("Thickness: " + separator.thickness);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("Thickness"))
        {
            this.thickness = tag.getInt("Thickness");
        }
        if (tag.contains("Vertical"))
        {
            this.vertical = tag.getBoolean("Vertical");
        }
    }

    /**
     * Simple separator line GUI element used by {@link UISeparatorComponent}.
     */
    @Environment(EnvType.CLIENT)
    private static class GuiSeparatorElement extends GuiElement
    {
        public int color = 0xffaaaaaa;
        public int thickness = 1;
        public boolean vertical = false;

        public GuiSeparatorElement(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                int line = Math.max(1, this.thickness);

                if (this.vertical)
                {
                    int x = this.area.x + (this.area.w - line) / 2;

                    draw.fill(x, this.area.y, x + line, this.area.ey(), this.color);
                }
                else
                {
                    int y = this.area.y + (this.area.h - line) / 2;

                    draw.fill(this.area.x, y, this.area.ex(), y + line, this.color);
                }
            }

            super.draw(context);
        }
    }
}
