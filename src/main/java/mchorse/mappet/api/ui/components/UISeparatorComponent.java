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

    /** Whether the line color fades out towards both ends. */
    public boolean fade;

    /** Whether the separator is drawn as a dashed line. */
    public boolean dashed;

    /** Length of each dash in pixels when dashed mode is enabled. */
    public int dashSize = 4;

    /** Length of the gap between dashes in pixels when dashed mode is enabled. */
    public int gapSize = 4;

    /** Number of pixels trimmed from both ends of the separator line. */
    public int inset;

    /**
     * Enable or disable fading of the line color towards both ends of the
     * separator (a gradient that becomes transparent at the ends).
     *
     * <pre>{@code
     * ui.separator(0xffffffff).fade(true);}</pre>
     *
     * @param fade {@code true} to fade the ends, {@code false} for a solid line
     * @return this component
     */
    public UISeparatorComponent fade(boolean fade)
    {
        this.change("Fade");

        this.fade = fade;

        return this;
    }

    /**
     * Enable or disable dashed drawing of the separator line.
     *
     * <pre>{@code
     * ui.separator(0xffffffff).dashed(true).dashSize(6).gapSize(3);}</pre>
     *
     * @param dashed {@code true} for a dashed line, {@code false} for a solid one
     * @return this component
     */
    public UISeparatorComponent dashed(boolean dashed)
    {
        this.change("Dashed");

        this.dashed = dashed;

        return this;
    }

    /**
     * Set the length of dashes in pixels when {@link #dashed(boolean)} is
     * enabled. Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.separator(0xffffffff).dashed(true).dashSize(6);}</pre>
     *
     * @param dashSize dash length in pixels
     * @return this component
     */
    public UISeparatorComponent dashSize(int dashSize)
    {
        this.change("DashSize");

        this.dashSize = Math.max(1, dashSize);

        return this;
    }

    /**
     * Set the length of gaps between dashes in pixels when
     * {@link #dashed(boolean)} is enabled. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code
     * ui.separator(0xffffffff).dashed(true).gapSize(3);}</pre>
     *
     * @param gapSize gap length in pixels
     * @return this component
     */
    public UISeparatorComponent gapSize(int gapSize)
    {
        this.change("GapSize");

        this.gapSize = Math.max(1, gapSize);

        return this;
    }

    /**
     * Set visual inset in pixels trimmed from both ends of the separator line.
     * Useful to leave a small gap between the divider and surrounding content.
     *
     * <pre>{@code
     * ui.separator(0xffffffff).inset(8);}</pre>
     *
     * @param inset inset in pixels, clamped to at least 0
     * @return this component
     */
    public UISeparatorComponent inset(int inset)
    {
        this.change("Inset");

        this.inset = Math.max(0, inset);

        return this;
    }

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
        element.fade = this.fade;
        element.dashed = this.dashed;
        element.dashSize = Math.max(1, this.dashSize);
        element.gapSize = Math.max(1, this.gapSize);
        element.inset = Math.max(0, this.inset);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiSeparatorElement separator)
        {
            this.applyTo(separator);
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
        tag.putBoolean("Fade", this.fade);
        tag.putBoolean("Dashed", this.dashed);
        tag.putInt("DashSize", this.dashSize);
        tag.putInt("GapSize", this.gapSize);
        tag.putInt("Inset", this.inset);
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
        if (tag.contains("Fade"))
        {
            this.fade = tag.getBoolean("Fade");
        }
        if (tag.contains("Dashed"))
        {
            this.dashed = tag.getBoolean("Dashed");
        }
        if (tag.contains("DashSize"))
        {
            this.dashSize = Math.max(1, tag.getInt("DashSize"));
        }
        if (tag.contains("GapSize"))
        {
            this.gapSize = Math.max(1, tag.getInt("GapSize"));
        }
        if (tag.contains("Inset"))
        {
            this.inset = Math.max(0, tag.getInt("Inset"));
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
        public boolean fade;
        public boolean dashed;
        public int dashSize = 4;
        public int gapSize = 4;
        public int inset;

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
                    int start = this.area.y + Math.max(0, this.inset);
                    int end = this.area.ey() - Math.max(0, this.inset);

                    this.drawLine(draw, x, start, x + line, end, true);
                }
                else
                {
                    int y = this.area.y + (this.area.h - line) / 2;
                    int start = this.area.x + Math.max(0, this.inset);
                    int end = this.area.ex() - Math.max(0, this.inset);

                    this.drawLine(draw, start, y, end, y + line, false);
                }
            }

            super.draw(context);
        }

        private void drawLine(DrawContext draw, int x1, int y1, int x2, int y2, boolean isVertical)
        {
            int length = isVertical ? y2 - y1 : x2 - x1;

            if (length <= 0)
            {
                return;
            }

            if (!this.fade && !this.dashed)
            {
                draw.fill(x1, y1, x2, y2, this.color);

                return;
            }

            int dash = Math.max(1, this.dashSize);
            int gap = Math.max(1, this.gapSize);
            int period = dash + gap;
            int baseAlpha = (this.color >>> 24) & 0xff;
            int rgb = this.color & 0x00ffffff;

            for (int i = 0; i < length; i++)
            {
                if (this.dashed && (i % period) >= dash)
                {
                    continue;
                }

                int alpha = baseAlpha;

                if (this.fade)
                {
                    double t = (i + 0.5) / (double) length;
                    double factor = Math.sin(Math.PI * t);

                    alpha = (int) Math.round(baseAlpha * factor);
                }

                int argb = (alpha << 24) | rgb;

                if (isVertical)
                {
                    draw.fill(x1, y1 + i, x2, y1 + i + 1, argb);
                }
                else
                {
                    draw.fill(x1 + i, y1, x1 + i + 1, y2, argb);
                }
            }
        }
    }
}
