package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiProgressBarElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Progress bar UI component.
 *
 * <p>Displays a value between {@link #min} and {@link #max} (both default to
 * {@code 0..1}). When an ID is assigned, the current value is written to the
 * UI context data as a number.</p>
 *
 * <p>Create it through {@code ui.progressBar(...)} on a UI builder, configure
 * its range, colors and label, open the UI and read the current value from the
 * handler's UI context data.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var bar = ui.progressBar(30, 0, 100).id("health").min(0).max(100)
 *         .value(75).colors(0xffe74c3c, 0x88000000).label("Health");
 *
 *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getSubject().getUIContext().getData();
 *
 *     c.send("Progress value: " + data.getDouble("health"));
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var bar = ui.progressBar(30, 0, 100).id("health").min(0).max(100)
 *         .value(75).colors(0xffe74c3c, 0x88000000).label("Health");
 *
 *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
 *     c.getClient().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getClient().getUIContext().getData();
 *
 *     c.send("Progress value: " + data.getDouble("health"));
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UIProgressBarComponent extends UIComponent
{
    public double value;
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer textColor;
    public String label = "";
    public boolean showLabel = true;
    public Integer fillColor2;
    public Integer borderColor;
    public int borderThickness = 0;
    public Integer hoverBorderColor;
    public Integer disabledBorderColor;
    public boolean labelShadow = true;
    public Integer labelBackgroundColor;
    public float labelScale = 1f;
    public boolean vertical = false;
    public boolean reverse = false;

    /**
     * Corner radius of the progress bar in pixels. The value is clamped to
     * {@code 0..32}. The background, filled part and border are all rounded
     * using this radius; {@code 0} (the default) draws square corners.
     */
    public int radius = 0;

    /**
     * Set the current value displayed by the progress bar. The value is
     * normally between the configured minimum and maximum; when the component
     * has an ID, this value is written to the UI context data. Returns this
     * component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar().id("progress").value(0.75).label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar().id("progress").value(0.75).label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value current value
     * @return this component
     */
    public UIProgressBarComponent value(double value)
    {
        if (this.value != value)
        {
            this.change("Value");
            this.value = value;
        }

        return this;
    }

    /**
     * Set the lower bound of the progress bar's value range. The default
     * minimum is 0. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(20, 0, 100).id("progress").min(10).max(50).value(30).label("Health");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(20, 0, 100).id("progress").min(10).max(50).value(30).label("Health");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param min lower bound of the value range
     * @return this component
     */
    public UIProgressBarComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of the progress bar's value range. The default
     * maximum is 1. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(75, 0, 100).id("progress").max(100).label("Mana");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(75, 0, 100).id("progress").max(100).label("Mana");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param max upper bound of the value range
     * @return this component
     */
    public UIProgressBarComponent max(double max)
    {
        if (this.max != max)
        {
            this.change("Max");
            this.max = max;
        }

        return this;
    }

    /**
     * Set the fill and background colors of the progress bar in ARGB
     * ({@code 0xAARRGGBB}) format. The defaults are {@code 0xff3fa34d} for the
     * fill and {@code 0x88000000} for the background. Returns this component
     * for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").colors(0xffe74c3c, 0x88000000);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").colors(0xffe74c3c, 0x88000000);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param fillColor ARGB color of the filled part
     * @param backgroundColor ARGB color of the unfilled background
     * @return this component
     */
    public UIProgressBarComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the cursor hovers over
     * the progress bar, in ARGB ({@code 0xAARRGGBB}) format. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).colors(0xff3fa34d, 0x88000000)
     *         .hoverColors(0xff66ff66, 0xaa333333);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled part while hovered
     * @param backgroundColor ARGB color of the unfilled background while hovered
     * @return this component
     */
    public UIProgressBarComponent hoverColors(int fillColor, int backgroundColor)
    {
        this.change("HoverFillColor", "HoverBackgroundColor");

        this.hoverFillColor = fillColor;
        this.hoverBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the progress bar is
     * disabled through {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).colors(0xff3fa34d, 0x88000000)
     *         .disabledColors(0xff555555, 0x88000000).enabled(false);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled part while disabled
     * @param backgroundColor ARGB color of the unfilled background while disabled
     * @return this component
     */
    public UIProgressBarComponent disabledColors(int fillColor, int backgroundColor)
    {
        this.change("DisabledFillColor", "DisabledBackgroundColor");

        this.disabledFillColor = fillColor;
        this.disabledBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the color of the label drawn inside this progress bar in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the label is drawn white.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).label("Loading...").textColor(0xfff1f1f1);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the label text
     * @return this component
     */
    public UIProgressBarComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the text label displayed inside the progress bar. Passing
     * {@code null} clears the label. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UIProgressBarComponent label(String label)
    {
        String value = label == null ? "" : label;

        if (!this.label.equals(value))
        {
            this.change("Label");
            this.label = value;
        }

        return this;
    }

    /**
     * Set whether the label is drawn inside the progress bar. Enabled by
     * default. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...").showLabel(false);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...").showLabel(false);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param show true to draw the label, false to hide it
     * @return this component
     */
    public UIProgressBarComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    /**
     * Set the second fill color used for a gradient across the filled part of
     * the progress bar, in ARGB ({@code 0xAARRGGBB}) format. The gradient
     * starts with the active fill color at the origin of the fill and fades to
     * this color at its far edge (right edge for horizontal bars, top edge for
     * vertical bars unless {@link #reverse(boolean)} is enabled). When not set,
     * the fill is solid. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).colors(0xff3fa34d, 0x88000000)
     *         .fillColor2(0xff1e88e5);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color at the far end of the filled part
     * @return this component
     */
    public UIProgressBarComponent fillColor2(int color)
    {
        this.change("FillColor2");

        this.fillColor2 = color;

        return this;
    }

    /**
     * Set the color of the border drawn around this progress bar in ARGB
     * ({@code 0xAARRGGBB}) format. The border is only visible when a border
     * thickness greater than zero is set with {@link #borderThickness(int)}.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).borderColor(0xff000000).borderThickness(1);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the border
     * @return this component
     */
    public UIProgressBarComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this progress bar in
     * pixels. Negative values are clamped to {@code 0}, which disables the
     * border. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).borderColor(0xff000000).borderThickness(2);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 0
     * @return this component
     */
    public UIProgressBarComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(0, thickness);

        return this;
    }

    /**
     * Set the border color used while the cursor hovers over this progress
     * bar, in ARGB ({@code 0xAARRGGBB}) format. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).borderColor(0xff000000)
     *         .hoverBorderColor(0xffffffff).borderThickness(1);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the hovered border
     * @return this component
     */
    public UIProgressBarComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this progress bar is disabled through
     * {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).borderColor(0xff000000)
     *         .disabledBorderColor(0xff555555).borderThickness(1).enabled(false);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the disabled border
     * @return this component
     */
    public UIProgressBarComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set whether the label drawn inside this progress bar casts a drop
     * shadow. Enabled by default; set to {@code false} for a flat label.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).label("Loading...").labelShadow(false);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param shadow true to draw the label with a shadow, false without
     * @return this component
     */
    public UIProgressBarComponent labelShadow(boolean shadow)
    {
        this.change("LabelShadow");

        this.labelShadow = shadow;

        return this;
    }

    /**
     * Set an optional background color drawn behind the label of this
     * progress bar, in ARGB ({@code 0xAARRGGBB}) format. When not set, no
     * label background is drawn. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).label("Loading...").labelBackground(0x88000000);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the label background
     * @return this component
     */
    public UIProgressBarComponent labelBackground(int color)
    {
        this.change("LabelBackground");

        this.labelBackgroundColor = color;

        return this;
    }

    /**
     * Set the scale factor of the label drawn inside this progress bar. The
     * default scale is {@code 1.0}, and values are clamped to the
     * {@code 0.25..4.0} range. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).label("Loading...").labelScale(1.5);
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param scale label scale factor, clamped to the {@code 0.25..4.0} range
     * @return this component
     */
    public UIProgressBarComponent labelScale(float scale)
    {
        this.change("LabelScale");

        this.labelScale = Math.max(0.25f, Math.min(4f, scale));

        return this;
    }

    /**
     * Set whether the progress bar is drawn vertically instead of
     * horizontally. Vertical bars fill from the bottom edge upward by default;
     * combine with {@link #reverse(boolean)} to fill from the top edge
     * downward. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).vertical(true).label("Fill");
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(30, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param vertical true to draw a vertical bar, false for horizontal
     * @return this component
     */
    public UIProgressBarComponent vertical(boolean vertical)
    {
        this.change("Vertical");

        this.vertical = vertical;

        return this;
    }

    /**
     * Set whether the fill direction of the progress bar is reversed. When
     * disabled (default), horizontal bars fill from left to right and vertical
     * bars from bottom to top. When enabled, horizontal bars fill from right
     * to left and vertical bars from top to bottom. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).reverse(true).label("Drain");
     *
     *     bar.id("progress").rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param reverse true to reverse the fill direction
     * @return this component
     */
    public UIProgressBarComponent reverse(boolean reverse)
    {
        this.change("Reverse");

        this.reverse = reverse;

        return this;
    }

    /**
     * Set the corner radius of the progress bar in pixels. The value is clamped
     * to the {@code 0..32} range; {@code 0} draws square corners. The
     * background, filled part and border are all rounded using this radius.
     * Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).id("progress").label("Loading...").radius(6);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.75).id("progress").label("Loading...").radius(6);
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIProgressBarComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the underlying client-side progress bar GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the progress bar configured with
     * this component's value, range, colors, label and layout properties.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var bar = ui.progressBar(0.5).id("progress").label("Loading...");
     *
     *     bar.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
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
        GuiProgressBarElement element = new GuiProgressBarElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiProgressBarElement element)
    {
        element.value = this.value;
        element.min = this.min;
        element.max = this.max;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.fillColor2 = this.fillColor2;
        element.hoverFillColor = this.hoverFillColor;
        element.hoverBackgroundColor = this.hoverBackgroundColor;
        element.disabledFillColor = this.disabledFillColor;
        element.disabledBackgroundColor = this.disabledBackgroundColor;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(0, this.borderThickness);
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.textColor = this.textColor;
        element.label = this.label;
        element.showLabel = this.showLabel;
        element.labelShadow = this.labelShadow;
        element.labelBackgroundColor = this.labelBackgroundColor;
        element.labelScale = Math.max(0.25f, Math.min(4f, this.labelScale));
        element.vertical = this.vertical;
        element.reverse = this.reverse;
        element.radius = Math.max(0, Math.min(32, this.radius));
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiProgressBarElement bar)
        {
            this.applyTo(bar);
        }
    }

    /**
     * Write the current progress bar value into the given NBT compound under
     * the component's ID as a double, so the UI handler can read it from the UI
     * context data. Also populates the base component data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var bar = ui.progressBar(0.75).id("progress");
     *     var tag = mappet.createCompound();
     *
     *     bar.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putDouble(this.id, this.value);
        }
    }

    /**
     * Serialize this component and its progress bar settings ({@code Value},
     * {@code Min}, {@code Max}, {@code FillColor}, {@code Background},
     * {@code Label}, {@code ShowLabel} and {@code Radius}) into the given NBT
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var bar = ui.progressBar(0.5).id("progress");
     *     var tag = mappet.createCompound();
     *
     *     bar.min(0).max(100).value(75).colors(0xff3fa34d, 0x88000000).label("Health").showLabel(true);
     *     bar.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putDouble("Value", this.value);
        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
        tag.putString("Label", this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
        tag.putBoolean("LabelShadow", this.labelShadow);
        tag.putFloat("LabelScale", this.labelScale);
        tag.putBoolean("Vertical", this.vertical);
        tag.putBoolean("Reverse", this.reverse);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", this.radius);

        if (this.fillColor2 != null)
        {
            tag.putInt("FillColor2", this.fillColor2);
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
        if (this.labelBackgroundColor != null)
        {
            tag.putInt("LabelBackground", this.labelBackgroundColor);
        }
        if (this.hoverFillColor != null)
        {
            tag.putInt("HoverFillColor", this.hoverFillColor);
        }
        if (this.hoverBackgroundColor != null)
        {
            tag.putInt("HoverBackgroundColor", this.hoverBackgroundColor);
        }
        if (this.disabledFillColor != null)
        {
            tag.putInt("DisabledFillColor", this.disabledFillColor);
        }
        if (this.disabledBackgroundColor != null)
        {
            tag.putInt("DisabledBackgroundColor", this.disabledBackgroundColor);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
    }

    /**
     * Load this component's progress bar settings from the given NBT compound
     * when the {@code Value}, {@code Min}, {@code Max}, {@code FillColor},
     * {@code Background}, {@code Label}, {@code ShowLabel} and {@code Radius}
     * fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = mappet.createUI(c, "handler").progressBar().id("progress");
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Value", 75);
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 100);
     *     tag.setInt("FillColor", 0xff3fa34d);
     *     tag.setInt("Background", 0x88000000);
     *     tag.setString("Label", "Health");
     *     tag.setBoolean("ShowLabel", true);
     *     bar.deserializeNBT(tag.getNbtCompound());
     *     c.send("Value: " + bar.value + ", max: " + bar.max);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
        if (tag.contains("FillColor2"))
        {
            this.fillColor2 = tag.getInt("FillColor2");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
        if (tag.contains("LabelShadow"))
        {
            this.labelShadow = tag.getBoolean("LabelShadow");
        }
        if (tag.contains("LabelBackground"))
        {
            this.labelBackgroundColor = tag.getInt("LabelBackground");
        }
        if (tag.contains("LabelScale"))
        {
            this.labelScale = Math.max(0.25f, Math.min(4f, tag.getFloat("LabelScale")));
        }
        if (tag.contains("Vertical"))
        {
            this.vertical = tag.getBoolean("Vertical");
        }
        if (tag.contains("Reverse"))
        {
            this.reverse = tag.getBoolean("Reverse");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("HoverFillColor"))
        {
            this.hoverFillColor = tag.getInt("HoverFillColor");
        }
        if (tag.contains("HoverBackgroundColor"))
        {
            this.hoverBackgroundColor = tag.getInt("HoverBackgroundColor");
        }
        if (tag.contains("DisabledFillColor"))
        {
            this.disabledFillColor = tag.getInt("DisabledFillColor");
        }
        if (tag.contains("DisabledBackgroundColor"))
        {
            this.disabledBackgroundColor = tag.getInt("DisabledBackgroundColor");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
    }
}
