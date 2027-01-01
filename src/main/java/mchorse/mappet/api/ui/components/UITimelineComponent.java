package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertical timeline / event list UI component.
 *
 * <p>This component is a display-only vertical list of events. Each item is a
 * string where the first line is drawn as the item title and any following
 * lines (separated by {@code "\n"}) are drawn as description text below it.
 * Both titles and descriptions are wrapped to the available width, and each
 * item has a circular marker on the left. When {@link #drawLine} is enabled,
 * markers of consecutive items are connected by a vertical line along their
 * center.</p>
 *
 * <p>A single item can be highlighted with {@link #activeIndex(int)} to use
 * the optional active marker and title colors. Items are drawn starting at
 * the padded inner area and drawing stops when the next item no longer fits
 * vertically (the component does not scroll). The optional rounded background
 * and border support normal, hover and disabled colors. All colors accept RGB
 * or ARGB hex integers; colors without an alpha channel are treated as fully
 * opaque. Item text supports {@code "["} color formatting like other
 * labels.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var timeline = ui.timeline()
 *         .items("Order placed\n12:30", "Payment received\n12:31", "Shipped\n12:45")
 *         .activeIndex(1).background(0xff0b1220).borderColor(0xff1e293b).radius(6);
 *
 *     timeline.rxy(0.5, 0.5).wh(240, 140).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UITimelineComponent extends UIComponent
{
    /**
     * Timeline items in order. The first line of each item is its title and
     * subsequent lines are its description.
     */
    public List<String> items = new ArrayList<String>();

    /** Normal marker color in ARGB format. */
    public int markerColor = 0xff38bdf8;

    /** Optional marker color for the active item, or {@code null} to use {@link #markerColor}. */
    public Integer activeMarkerColor = null;

    /** Vertical connector line color in ARGB format. */
    public int lineColor = 0xff1e293b;

    /** Zero-based index of the highlighted item; negative values disable highlighting. */
    public int activeIndex = -1;

    /** Diameter of item marker circles in pixels, clamped to {@code 2..24}. */
    public int markerSize = 8;

    /** Thickness of the vertical connector line in pixels, clamped to {@code 1..8}. */
    public int lineThickness = 2;

    /** Horizontal gap in pixels between markers and text, clamped to {@code 0..64}. */
    public int textGap = 8;

    /** Vertical gap in pixels between consecutive items, clamped to {@code 0..64}. */
    public int itemGap = 6;

    /** Inner padding in pixels between the frame and the timeline content, clamped to {@code 0..64}. */
    public int padding = 6;

    /** Title text color in ARGB format. */
    public int titleColor = 0xffe2e8f0;

    /** Description text color in ARGB format. */
    public int descriptionColor = 0xff94a3b8;

    /** Optional title color for the active item, or {@code null} to use {@link #titleColor}. */
    public Integer activeTitleColor = null;

    /** Scale factor applied to item titles, clamped to {@code 0.5..3.0}. */
    public double titleScale = 1.0;

    /** Scale factor applied to item descriptions, clamped to {@code 0.5..3.0}. */
    public double descriptionScale = 1.0;

    /** Whether timeline text is drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Whether a vertical line connects the markers of consecutive items. */
    public boolean drawLine = true;

    /** Optional normal background color in ARGB format, or {@code null} for a transparent frame. */
    public Integer background = null;

    /** Optional background color while hovered, or {@code null}. */
    public Integer hoverBackground = null;

    /** Optional background color while disabled, or {@code null}. */
    public Integer disabledBackground = null;

    /** Optional normal border color in ARGB format, or {@code null} for no border. */
    public Integer borderColor = null;

    /** Optional border color while hovered, or {@code null}. */
    public Integer hoverBorderColor = null;

    /** Optional border color while disabled, or {@code null}. */
    public Integer disabledBorderColor = null;

    /** Border thickness in pixels, at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the background and border in pixels, clamped to {@code 0..32}. */
    public int radius = 6;

    /**
     * Replace all timeline items with the given strings. The first line of
     * each item is its title and subsequent lines are its description.
     *
     * <pre>{@code ui.timeline().items("Order placed\n12:30", "Shipped\n12:45");}</pre>
     *
     * @param items timeline item strings in order
     * @return this component
     */
    public UITimelineComponent items(String... items)
    {
        this.change("Items");
        this.items.clear();

        if (items != null)
        {
            for (String item : items)
            {
                this.items.add(item == null ? "" : item);
            }
        }

        return this;
    }

    /**
     * Replace all timeline items from the given list. The first line of each
     * item is its title and subsequent lines are its description.
     *
     * <pre>{@code ui.timeline().items(["Order placed\n12:30", "Shipped\n12:45"]);}</pre>
     *
     * @param items list of timeline item strings in order
     * @return this component
     */
    public UITimelineComponent items(List<String> items)
    {
        this.change("Items");
        this.items.clear();

        if (items != null)
        {
            for (Object item : items)
            {
                this.items.add(item == null ? "" : String.valueOf(item));
            }
        }

        return this;
    }

    /**
     * Append a single timeline item to the end of the list. The first line of
     * the item is its title and subsequent lines are its description.
     *
     * <pre>{@code ui.timeline().item("Order placed\n12:30").item("Shipped\n12:45");}</pre>
     *
     * @param item timeline item string to append
     * @return this component
     */
    public UITimelineComponent item(String item)
    {
        this.change("Items");
        this.items.add(item == null ? "" : item);

        return this;
    }

    /**
     * Remove all timeline items from the list.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").clearItems();}</pre>
     *
     * @return this component
     */
    public UITimelineComponent clearItems()
    {
        this.change("Items");
        this.items.clear();

        return this;
    }

    /**
     * Set the normal marker color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed").markerColor(0xff38bdf8);}</pre>
     *
     * @param color normal marker color
     * @return this component
     */
    public UITimelineComponent markerColor(int color)
    {
        if (this.markerColor != color)
        {
            this.change("MarkerColor");
            this.markerColor = color;
        }

        return this;
    }

    /**
     * Set the marker color used for the item at {@link #activeIndex}. When not
     * set, the normal marker color is used for all items.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").activeIndex(1).activeMarkerColor(0xff22c55e);}</pre>
     *
     * @param color active marker color
     * @return this component
     */
    public UITimelineComponent activeMarkerColor(int color)
    {
        if (this.activeMarkerColor == null || this.activeMarkerColor != color)
        {
            this.change("ActiveMarkerColor");
            this.activeMarkerColor = color;
        }

        return this;
    }

    /**
     * Set the vertical connector line color in RGB or ARGB hex format. Colors
     * without an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").lineColor(0xff334155);}</pre>
     *
     * @param color connector line color
     * @return this component
     */
    public UITimelineComponent lineColor(int color)
    {
        if (this.lineColor != color)
        {
            this.change("LineColor");
            this.lineColor = color;
        }

        return this;
    }

    /**
     * Set the zero-based index of the highlighted item. Negative values
     * disable highlighting and are normalized to {@code -1}.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").activeIndex(1);}</pre>
     *
     * @param index zero-based active item index, or a negative value to disable
     * @return this component
     */
    public UITimelineComponent activeIndex(int index)
    {
        int value = Math.max(-1, index);

        if (this.activeIndex != value)
        {
            this.change("ActiveIndex");
            this.activeIndex = value;
        }

        return this;
    }

    /**
     * Set the diameter of item marker circles in pixels. Values are clamped to
     * {@code 2..24}.
     *
     * <pre>{@code ui.timeline().items("Order placed").markerSize(10);}</pre>
     *
     * @param size marker diameter in pixels
     * @return this component
     */
    public UITimelineComponent markerSize(int size)
    {
        int value = clampInt(size, 2, 24);

        if (this.markerSize != value)
        {
            this.change("MarkerSize");
            this.markerSize = value;
        }

        return this;
    }

    /**
     * Set the thickness of the vertical connector line in pixels. Values are
     * clamped to {@code 1..8}.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").lineThickness(2);}</pre>
     *
     * @param thickness connector line thickness in pixels
     * @return this component
     */
    public UITimelineComponent lineThickness(int thickness)
    {
        int value = clampInt(thickness, 1, 8);

        if (this.lineThickness != value)
        {
            this.change("LineThickness");
            this.lineThickness = value;
        }

        return this;
    }

    /**
     * Set the horizontal gap in pixels between markers and item text. Values
     * are clamped to {@code 0..64}.
     *
     * <pre>{@code ui.timeline().items("Order placed").textGap(8);}</pre>
     *
     * @param gap gap between markers and text in pixels
     * @return this component
     */
    public UITimelineComponent textGap(int gap)
    {
        int value = clampInt(gap, 0, 64);

        if (this.textGap != value)
        {
            this.change("TextGap");
            this.textGap = value;
        }

        return this;
    }

    /**
     * Set the vertical gap in pixels between consecutive items. Values are
     * clamped to {@code 0..64}.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").itemGap(8);}</pre>
     *
     * @param gap gap between items in pixels
     * @return this component
     */
    public UITimelineComponent itemGap(int gap)
    {
        int value = clampInt(gap, 0, 64);

        if (this.itemGap != value)
        {
            this.change("ItemGap");
            this.itemGap = value;
        }

        return this;
    }

    /**
     * Set the inner padding in pixels between the frame and the timeline
     * content. Values are clamped to {@code 0..64}.
     *
     * <pre>{@code ui.timeline().items("Order placed").padding(8);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UITimelineComponent padding(int padding)
    {
        int value = clampInt(padding, 0, 64);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Set the title text color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed").titleColor(0xffe2e8f0);}</pre>
     *
     * @param color title text color
     * @return this component
     */
    public UITimelineComponent titleColor(int color)
    {
        if (this.titleColor != color)
        {
            this.change("TitleColor");
            this.titleColor = color;
        }

        return this;
    }

    /**
     * Set the description text color in RGB or ARGB hex format. Colors without
     * an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed\n12:30").descriptionColor(0xff94a3b8);}</pre>
     *
     * @param color description text color
     * @return this component
     */
    public UITimelineComponent descriptionColor(int color)
    {
        if (this.descriptionColor != color)
        {
            this.change("DescriptionColor");
            this.descriptionColor = color;
        }

        return this;
    }

    /**
     * Set the title text color used for the item at {@link #activeIndex}. When
     * not set, the normal title color is used.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").activeIndex(1).activeTitleColor(0xffffffff);}</pre>
     *
     * @param color active title text color
     * @return this component
     */
    public UITimelineComponent activeTitleColor(int color)
    {
        if (this.activeTitleColor == null || this.activeTitleColor != color)
        {
            this.change("ActiveTitleColor");
            this.activeTitleColor = color;
        }

        return this;
    }

    /**
     * Set the scale factor applied to item titles. Values are clamped to
     * {@code 0.5..3.0}; {@code NaN} falls back to {@code 1.0}.
     *
     * <pre>{@code ui.timeline().items("Order placed").titleScale(1.2);}</pre>
     *
     * @param scale title text scale factor
     * @return this component
     */
    public UITimelineComponent titleScale(double scale)
    {
        double value = clampScale(scale);

        if (this.titleScale != value)
        {
            this.change("TitleScale");
            this.titleScale = value;
        }

        return this;
    }

    /**
     * Set the scale factor applied to item descriptions. Values are clamped to
     * {@code 0.5..3.0}; {@code NaN} falls back to {@code 1.0}.
     *
     * <pre>{@code ui.timeline().items("Order placed\n12:30").descriptionScale(0.9);}</pre>
     *
     * @param scale description text scale factor
     * @return this component
     */
    public UITimelineComponent descriptionScale(double scale)
    {
        double value = clampScale(scale);

        if (this.descriptionScale != value)
        {
            this.change("DescriptionScale");
            this.descriptionScale = value;
        }

        return this;
    }

    /**
     * Set whether timeline text is drawn with a drop shadow.
     *
     * <pre>{@code ui.timeline().items("Order placed").textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component
     */
    public UITimelineComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set whether a vertical connector line is drawn between the markers of
     * consecutive items.
     *
     * <pre>{@code ui.timeline().items("Order placed", "Shipped").drawLine(false);}</pre>
     *
     * @param drawLine {@code true} to draw the connector line, {@code false} to hide it
     * @return this component
     */
    public UITimelineComponent drawLine(boolean drawLine)
    {
        if (this.drawLine != drawLine)
        {
            this.change("DrawLine");
            this.drawLine = drawLine;
        }

        return this;
    }

    /**
     * Set the normal background color in RGB or ARGB hex format. Colors
     * without an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed").background(0xff0b1220);}</pre>
     *
     * @param color background color
     * @return this component
     */
    public UITimelineComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over the
     * timeline. When not set, the normal background is used.
     *
     * <pre>{@code ui.timeline().items("Order placed").background(0xff0b1220).hoverBackground(0xff111c30);}</pre>
     *
     * @param color hover background color
     * @return this component
     */
    public UITimelineComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background color used while the timeline is disabled. When not
     * set, the normal background is used.
     *
     * <pre>{@code ui.timeline().items("Order placed").enabled(false).disabledBackground(0xff1e293b);}</pre>
     *
     * @param color disabled background color
     * @return this component
     */
    public UITimelineComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled background colors at once.
     *
     * <pre>{@code ui.timeline().items("Order placed").backgrounds(0xff0b1220, 0xff111c30, 0xff1e293b);}</pre>
     *
     * @param normal normal background color
     * @param hover hover background color
     * @param disabled disabled background color
     * @return this component
     */
    public UITimelineComponent backgrounds(int normal, int hover, int disabled)
    {
        this.change("Background", "HoverBackground", "DisabledBackground");
        this.background = normal;
        this.hoverBackground = hover;
        this.disabledBackground = disabled;

        return this;
    }

    /**
     * Set the normal border color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.timeline().items("Order placed").borderColor(0xff1e293b);}</pre>
     *
     * @param color border color
     * @return this component
     */
    public UITimelineComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over the
     * timeline. When not set, the normal border color is used.
     *
     * <pre>{@code ui.timeline().items("Order placed").borderColor(0xff1e293b).hoverBorderColor(0xff38bdf8);}</pre>
     *
     * @param color hover border color
     * @return this component
     */
    public UITimelineComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the timeline is disabled. When not set,
     * the normal border color is used.
     *
     * <pre>{@code ui.timeline().items("Order placed").enabled(false).borderColor(0xff1e293b).disabledBorderColor(0xff334155);}</pre>
     *
     * @param color disabled border color
     * @return this component
     */
    public UITimelineComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code ui.timeline().items("Order placed").borderColors(0xff1e293b, 0xff38bdf8, 0xff334155);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITimelineComponent borderColors(int normal, int hover, int disabled)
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
     * <pre>{@code ui.timeline().items("Order placed").borderColor(0xff1e293b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITimelineComponent borderThickness(int thickness)
    {
        int value = Math.max(1, thickness);

        if (this.borderThickness != value)
        {
            this.change("BorderThickness");
            this.borderThickness = value;
        }

        return this;
    }

    /**
     * Set the corner radius of the background and border in pixels. Values are
     * clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.timeline().items("Order placed").background(0xff0b1220).radius(8);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITimelineComponent radius(int radius)
    {
        int value = clampInt(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    @DiscardMethod
    private static int clampInt(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static double clampScale(double scale)
    {
        return Double.isNaN(scale) ? 1.0 : Math.max(0.5, Math.min(3.0, scale));
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Create the client-side timeline element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var timeline = ui.timeline().items("Order placed\n12:30", "Shipped\n12:45");
     *
     *     timeline.rxy(0.5, 0.5).wh(240, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply base properties to the element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        TimelineElement element = new TimelineElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof TimelineElement timeline)
        {
            this.applyTo(timeline);
        }
    }

    /**
     * Internal helper that copies this component's items and styling
     * properties onto the given timeline element.
     *
     * @param element timeline element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(TimelineElement element)
    {
        element.items.clear();

        for (String item : this.items)
        {
            element.items.add(TextUtils.processColoredText(item == null ? "" : item));
        }

        element.markerColor = this.markerColor;
        element.activeMarkerColor = this.activeMarkerColor;
        element.lineColor = this.lineColor;
        element.activeIndex = Math.max(-1, this.activeIndex);
        element.markerSize = clampInt(this.markerSize, 2, 24);
        element.lineThickness = clampInt(this.lineThickness, 1, 8);
        element.textGap = clampInt(this.textGap, 0, 64);
        element.itemGap = clampInt(this.itemGap, 0, 64);
        element.padding = clampInt(this.padding, 0, 64);
        element.titleColor = this.titleColor;
        element.descriptionColor = this.descriptionColor;
        element.activeTitleColor = this.activeTitleColor;
        element.titleScale = clampScale(this.titleScale);
        element.descriptionScale = clampScale(this.descriptionScale);
        element.textShadow = this.textShadow;
        element.drawLine = this.drawLine;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clampInt(this.radius, 0, 32);
    }

    /**
     * Serialize this timeline component's items and styling properties into the
     * given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var timeline = mappet.createUI(c, "handler").timeline().items("Order placed\n12:30", "Shipped\n12:45");
     *     var tag = mappet.createCompound();
     *
     *     timeline.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (String item : this.items)
        {
            list.add(NbtString.of(item == null ? "" : item));
        }

        tag.put("Items", list);
        tag.putInt("MarkerColor", this.markerColor);

        if (this.activeMarkerColor != null)
        {
            tag.putInt("ActiveMarkerColor", this.activeMarkerColor);
        }

        tag.putInt("LineColor", this.lineColor);
        tag.putInt("ActiveIndex", this.activeIndex);
        tag.putInt("MarkerSize", this.markerSize);
        tag.putInt("LineThickness", this.lineThickness);
        tag.putInt("TextGap", this.textGap);
        tag.putInt("ItemGap", this.itemGap);
        tag.putInt("Padding", this.padding);
        tag.putInt("TitleColor", this.titleColor);
        tag.putInt("DescriptionColor", this.descriptionColor);

        if (this.activeTitleColor != null)
        {
            tag.putInt("ActiveTitleColor", this.activeTitleColor);
        }

        tag.putDouble("TitleScale", this.titleScale);
        tag.putDouble("DescriptionScale", this.descriptionScale);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("DrawLine", this.drawLine);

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
        tag.putInt("Radius", this.radius);
    }

    /**
     * Restore this timeline component's items and styling properties from the
     * given NBT compound, only overwriting fields present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var timeline = mappet.createUI(c, "handler").timeline();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("ActiveIndex", 1);
     *     tag.setBoolean("DrawLine", false);
     *     timeline.deserializeNBT(tag.getNbtCompound());
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Items"))
        {
            this.items.clear();

            NbtList list = tag.getList("Items", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String item = list.getString(i);

                this.items.add(item == null ? "" : item);
            }
        }
        if (tag.contains("MarkerColor"))
        {
            this.markerColor = tag.getInt("MarkerColor");
        }
        if (tag.contains("ActiveMarkerColor"))
        {
            this.activeMarkerColor = tag.getInt("ActiveMarkerColor");
        }
        if (tag.contains("LineColor"))
        {
            this.lineColor = tag.getInt("LineColor");
        }
        if (tag.contains("ActiveIndex"))
        {
            this.activeIndex = Math.max(-1, tag.getInt("ActiveIndex"));
        }
        if (tag.contains("MarkerSize"))
        {
            this.markerSize = clampInt(tag.getInt("MarkerSize"), 2, 24);
        }
        if (tag.contains("LineThickness"))
        {
            this.lineThickness = clampInt(tag.getInt("LineThickness"), 1, 8);
        }
        if (tag.contains("TextGap"))
        {
            this.textGap = clampInt(tag.getInt("TextGap"), 0, 64);
        }
        if (tag.contains("ItemGap"))
        {
            this.itemGap = clampInt(tag.getInt("ItemGap"), 0, 64);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clampInt(tag.getInt("Padding"), 0, 64);
        }
        if (tag.contains("TitleColor"))
        {
            this.titleColor = tag.getInt("TitleColor");
        }
        if (tag.contains("DescriptionColor"))
        {
            this.descriptionColor = tag.getInt("DescriptionColor");
        }
        if (tag.contains("ActiveTitleColor"))
        {
            this.activeTitleColor = tag.getInt("ActiveTitleColor");
        }
        if (tag.contains("TitleScale"))
        {
            this.titleScale = clampScale(tag.getDouble("TitleScale"));
        }
        if (tag.contains("DescriptionScale"))
        {
            this.descriptionScale = clampScale(tag.getDouble("DescriptionScale"));
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("DrawLine"))
        {
            this.drawLine = tag.getBoolean("DrawLine");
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
            this.radius = clampInt(tag.getInt("Radius"), 0, 32);
        }
    }

    /**
     * Client-side timeline GUI element that draws the rounded frame, wrapped
     * item titles and descriptions, circular markers and connector lines.
     */
    @Environment(EnvType.CLIENT)
    private static class TimelineElement extends GuiElement
    {
        private static class ItemLayout
        {
            private final List<String> titleLines;
            private final List<String> descriptionLines;
            private final int contentHeight;

            private ItemLayout(List<String> titleLines, List<String> descriptionLines, int contentHeight)
            {
                this.titleLines = titleLines;
                this.descriptionLines = descriptionLines;
                this.contentHeight = contentHeight;
            }
        }

        public List<String> items = new ArrayList<String>();
        public int markerColor = 0xff38bdf8;
        public Integer activeMarkerColor;
        public int lineColor = 0xff1e293b;
        public int activeIndex = -1;
        public int markerSize = 8;
        public int lineThickness = 2;
        public int textGap = 8;
        public int itemGap = 6;
        public int padding = 6;
        public int titleColor = 0xffe2e8f0;
        public int descriptionColor = 0xff94a3b8;
        public Integer activeTitleColor;
        public double titleScale = 1.0;
        public double descriptionScale = 1.0;
        public boolean textShadow;
        public boolean drawLine = true;
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 6;

        public TimelineElement(MinecraftClient mc)
        {
            super(mc);
        }

        private static void drawCircle(DrawContext draw, int cx, int cy, int diameter, int color)
        {
            if (diameter <= 0)
            {
                return;
            }

            int half = diameter / 2;
            int top = cy - half;
            double radius = diameter / 2.0;

            if (radius <= 0)
            {
                return;
            }

            for (int j = 0; j < diameter; j++)
            {
                double ny = (j + 0.5 - radius) / radius;
                double span = Math.sqrt(Math.max(0.0, 1.0 - ny * ny)) * radius;
                int x1 = (int) Math.round(cx - span);
                int x2 = (int) Math.round(cx + span);

                if (x2 > x1)
                {
                    draw.fill(x1, top + j, x2, top + j + 1, color);
                }
            }
        }

        private List<String> wrapText(String text, int maxWidth, double scale)
        {
            List<String> lines = new ArrayList<String>();

            if (text == null)
            {
                return lines;
            }

            int width = maxWidth <= 0 ? 0 : (int) Math.floor(maxWidth / scale);
            String[] paragraphs = text.split("\n", -1);

            for (String paragraph : paragraphs)
            {
                if (width <= 0)
                {
                    lines.add(paragraph);
                    continue;
                }

                List<String> wrapped = GuiDraw.listFormattedStringToWidth(paragraph, width, this.font::getWidth);

                if (wrapped == null || wrapped.isEmpty())
                {
                    lines.add("");
                }
                else
                {
                    lines.addAll(wrapped);
                }
            }

            return lines;
        }

        private ItemLayout layoutItem(String raw, int textWidth, int titleLineHeight, int descriptionLineHeight,
            double titleScale, double descriptionScale)
        {
            String value = raw == null ? "" : raw;
            String[] parts = value.split("\n", -1);
            String title = parts.length > 0 ? parts[0] : "";
            List<String> titleLines = this.wrapText(title, textWidth, titleScale);
            List<String> descriptionLines = new ArrayList<String>();

            if (parts.length > 1)
            {
                StringBuilder builder = new StringBuilder();

                for (int i = 1; i < parts.length; i++)
                {
                    if (i > 1)
                    {
                        builder.append('\n');
                    }

                    builder.append(parts[i]);
                }

                String description = builder.toString();

                if (!description.isEmpty())
                {
                    descriptionLines = this.wrapText(description, textWidth, descriptionScale);
                }
            }

            if (titleLines.isEmpty())
            {
                titleLines.add("");
            }

            int contentHeight = titleLines.size() * titleLineHeight
                + descriptionLines.size() * descriptionLineHeight;

            return new ItemLayout(titleLines, descriptionLines, contentHeight);
        }

        private void drawScaledText(DrawContext draw, String text, float x, float y, double scale, int color,
            boolean shadow)
        {
            if (text == null || text.isEmpty() || this.font == null)
            {
                return;
            }

            if (Math.abs(scale - 1.0) < 0.0001)
            {
                GuiDraw.drawString(this.font, text, Math.round(x), Math.round(y), color, shadow);
            }
            else
            {
                MatrixStack matrices = draw.getMatrices();

                matrices.push();
                matrices.translate(x, y, 0f);
                matrices.scale((float) scale, (float) scale, 1f);
                draw.drawText(this.font, text, 0, 0, color, shadow);
                matrices.pop();
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = this.area.isInside(context);
                int radius = clampInt(this.radius, 0, 32);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                    disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), radius);
                }

                int bt = Math.max(1, this.borderThickness);
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), bt, radius);
                }

                int pad = clampInt(this.padding, 0, 64);
                int innerX = this.area.x + pad;
                int innerY = this.area.y + pad;
                int innerW = this.area.w - pad * 2;
                int innerH = this.area.h - pad * 2;

                if (innerW > 0 && innerH > 0 && this.font != null && !this.items.isEmpty())
                {
                    int markerSize = clampInt(this.markerSize, 2, 24);
                    int lineThickness = clampInt(this.lineThickness, 1, 8);
                    int textGap = clampInt(this.textGap, 0, 64);
                    int itemGap = clampInt(this.itemGap, 0, 64);
                    double titleScale = clampScale(this.titleScale);
                    double descriptionScale = clampScale(this.descriptionScale);
                    int fontHeight = Math.max(1, GuiDraw.fontHeight(this.font));
                    int titleLineHeight = Math.max(1, (int) Math.ceil(fontHeight * titleScale) + 1);
                    int descriptionLineHeight = Math.max(1, (int) Math.ceil(fontHeight * descriptionScale) + 1);
                    int textX = innerX + markerSize + textGap;
                    int textWidth = Math.max(0, innerW - markerSize - textGap);
                    int markerCenterX = innerX + markerSize / 2;
                    int bottom = innerY + innerH;
                    List<ItemLayout> layouts = new ArrayList<ItemLayout>();

                    for (String item : this.items)
                    {
                        layouts.add(this.layoutItem(item, textWidth, titleLineHeight, descriptionLineHeight,
                            titleScale, descriptionScale));
                    }

                    GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

                    try
                    {
                        int y = innerY;

                        for (int i = 0; i < layouts.size(); i++)
                        {
                            ItemLayout layout = layouts.get(i);

                            if (y + layout.contentHeight > bottom)
                            {
                                break;
                            }

                            int markerCenterY = y + titleLineHeight / 2;
                            boolean active = i == this.activeIndex;

                            if (this.drawLine && i + 1 < layouts.size())
                            {
                                ItemLayout next = layouts.get(i + 1);
                                int nextY = y + layout.contentHeight + itemGap;

                                if (nextY + next.contentHeight <= bottom)
                                {
                                    int nextMarkerCenterY = nextY + titleLineHeight / 2;
                                    int lineX = markerCenterX - lineThickness / 2;

                                    draw.fill(lineX, markerCenterY, lineX + lineThickness, nextMarkerCenterY,
                                        normalizeColor(this.lineColor));
                                }
                            }

                            int marker = this.markerColor;

                            if (active && this.activeMarkerColor != null)
                            {
                                marker = this.activeMarkerColor;
                            }

                            drawCircle(draw, markerCenterX, markerCenterY, markerSize, normalizeColor(marker));

                            int title = this.titleColor;

                            if (active && this.activeTitleColor != null)
                            {
                                title = this.activeTitleColor;
                            }

                            int titleArgb = normalizeColor(title);
                            int descriptionArgb = normalizeColor(this.descriptionColor);
                            int currentY = y;

                            for (String line : layout.titleLines)
                            {
                                this.drawScaledText(draw, line, textX, currentY, titleScale, titleArgb,
                                    this.textShadow);
                                currentY += titleLineHeight;
                            }

                            for (String line : layout.descriptionLines)
                            {
                                this.drawScaledText(draw, line, textX, currentY, descriptionScale, descriptionArgb,
                                    this.textShadow);
                                currentY += descriptionLineHeight;
                            }

                            y += layout.contentHeight + itemGap;
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }
            }

            super.draw(context);
        }
    }
}
