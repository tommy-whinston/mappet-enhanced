package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.function.Consumer;

/**
 * Star rating UI component.
 *
 * <p>This component displays a row of {@link #max} clickable rating icons
 * (five by default) using the McLib icon identified by {@link #icon}. Icons
 * with an index below {@link #value} are drawn in {@link #filledColor}, the
 * remaining icons in {@link #emptyColor}; while the pointer hovers an icon
 * the stars up to the hovered one are highlighted with {@link #hoverColor}
 * to preview the resulting rating. When the component is disabled all icons
 * use {@link #disabledColor} and clicks are ignored.</p>
 *
 * <p>The row is inset by {@link #padding}, icons are separated by
 * {@link #gap} pixels and optionally followed by the numeric rating value
 * when {@link #showValue} is enabled. An optional rounded background and
 * border with separate normal, hovered and disabled colors can be drawn
 * around the whole component. When {@link #icon} is empty, only the optional
 * value text and background are rendered.</p>
 *
 * <p>Clicking the icon at zero-based index {@code i} sets {@link #value} to
 * {@code i + 1}. When {@link #allowClear} is enabled (the default), clicking
 * the icon that corresponds to the current value resets the rating to
 * {@code 0}. When this component has a non-empty ID, the new value is
 * written as an integer under {@code id} into the UI context data and the
 * component is marked dirty using its update delay. The same key is written
 * by {@link #populateData(NbtCompound)} so the handler receives the initial
 * rating as well.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var rating = ui.starRating(3).max(5).id("rating").showValue(true);
 *
 *     rating.filledColor(0xfffbbf24).emptyColor(0xff475569);
 *     rating.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "rating")
 *     {
 *         c.send("Rating: " + context.getData().getInt("rating"));
 *     }
 * }
 * }</pre>
 */
public class UIStarRatingComponent extends UIComponent
{
    /**
     * Current rating value. Clamped to {@code 0..max} when set through
     * {@link #value(int)}, populated, serialized and rendered. The default is
     * {@code 0}.
     */
    public int value = 0;

    /**
     * Maximum number of stars (and maximum possible rating value). Clamped to
     * {@code 1..20}; the default is {@code 5}. Lowering the maximum also
     * lowers {@link #value} when it exceeds the new maximum.
     */
    public int max = 5;

    /**
     * McLib icon ID drawn for every star. Defaults to {@code "favorite"}.
     * When empty, no star icons are drawn.
     */
    public String icon = "favorite";

    /**
     * Color of stars whose index is below {@link #value}, in ARGB format.
     * Defaults to {@code 0xfffbbf24} (amber).
     */
    public int filledColor = 0xfffbbf24;

    /**
     * Color of stars whose index is at or above {@link #value}, in ARGB
     * format. Defaults to {@code 0xff475569}.
     */
    public int emptyColor = 0xff475569;

    /**
     * Color of the hover preview stars (all stars up to the hovered star), in
     * ARGB format. Defaults to {@code 0xfffde68a}.
     */
    public int hoverColor = 0xfffde68a;

    /**
     * Color of all stars while the component is disabled through
     * {@code enabled(false)}, in ARGB format. Defaults to
     * {@code 0xff64748b}.
     */
    public int disabledColor = 0xff64748b;

    /**
     * Size of each star icon in pixels. Clamped to {@code 4..32}; the default
     * is {@code 12}.
     */
    public int iconSize = 12;

    /**
     * Gap between adjacent star icons in pixels. Clamped to {@code 0..32};
     * the default is {@code 2}.
     */
    public int gap = 2;

    /**
     * Optional background color drawn behind the component in ARGB format,
     * or {@code null} (the default) to draw no background.
     */
    public Integer background = null;

    /**
     * Optional background color drawn while the pointer hovers over the
     * component, in ARGB format, or {@code null} to fall back to
     * {@link #background}.
     */
    public Integer hoverBackground = null;

    /**
     * Optional background color drawn while the component is disabled, in
     * ARGB format, or {@code null} to fall back to {@link #background}.
     */
    public Integer disabledBackground = null;

    /**
     * Optional border color around the component in ARGB format, or
     * {@code null} (the default) to draw no border.
     */
    public Integer borderColor = null;

    /**
     * Optional border color while the pointer hovers over the component, in
     * ARGB format, or {@code null} to fall back to {@link #borderColor}.
     */
    public Integer hoverBorderColor = null;

    /**
     * Optional border color while the component is disabled, in ARGB format,
     * or {@code null} to fall back to {@link #borderColor}.
     */
    public Integer disabledBorderColor = null;

    /**
     * Border thickness in pixels. Values below {@code 1} are clamped to
     * {@code 1}. The default is {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Corner radius of the component background and border in pixels.
     * Clamped to {@code 0..32}; {@code 0} (the default) draws sharp corners.
     */
    public int radius = 0;

    /**
     * Inner padding between the component edges and the star icons in pixels.
     * Clamped to {@code 0..32}; the default is {@code 2}.
     */
    public int padding = 2;

    /**
     * Whether the current numeric {@link #value} is drawn after the star
     * icons. Disabled by default.
     */
    public boolean showValue = false;

    /**
     * Color of the optional numeric value text in ARGB format. Defaults to
     * {@code 0xffe2e8f0}.
     */
    public int valueColor = 0xffe2e8f0;

    /**
     * Whether the optional numeric value text is drawn with a drop shadow.
     * Disabled by default.
     */
    public boolean textShadow = false;

    /**
     * Whether clicking the currently selected star clears the rating back to
     * {@code 0}. Enabled by default; when disabled, clicking the selected
     * star with the same value keeps the rating unchanged.
     */
    public boolean allowClear = true;

    /**
     * Set the current rating value and mark the {@code "Value"} property as
     * changed. Values are clamped to {@code 0..max}.
     *
     * <pre>{@code
     * ui.starRating().value(4);
     * }</pre>
     *
     * @param value rating value, clamped to {@code 0..max}
     * @return this component for chaining
     */
    public UIStarRatingComponent value(int value)
    {
        int clamped = clamp(value, 0, this.maxValue());

        if (this.value != clamped)
        {
            this.change("Value");
            this.value = clamped;
        }

        return this;
    }

    /**
     * Set the maximum number of stars and mark the {@code "Max"} property as
     * changed. Values are clamped to {@code 1..20}; the default is {@code 5}.
     * When {@link #value} exceeds the new maximum it is lowered to the new
     * maximum and the {@code "Value"} property is marked as changed too.
     *
     * <pre>{@code
     * ui.starRating(2, 10).max(5);
     * }</pre>
     *
     * @param max maximum number of stars, clamped to {@code 1..20}
     * @return this component for chaining
     */
    public UIStarRatingComponent max(int max)
    {
        int clamped = clamp(max, 1, 20);

        if (this.max != clamped)
        {
            this.change("Max");
            this.max = clamped;
        }

        if (this.value > clamped)
        {
            this.change("Value");
            this.value = clamped;
        }
        else if (this.value < 0)
        {
            this.change("Value");
            this.value = 0;
        }

        return this;
    }

    /**
     * Set the McLib icon ID used for every star and mark the {@code "Icon"}
     * property as changed. {@code null} is converted to an empty string,
     * which disables drawing star icons.
     *
     * <pre>{@code
     * ui.starRating(3).icon("favorite");
     * }</pre>
     *
     * @param icon McLib icon ID, or empty for no icons
     * @return this component for chaining
     */
    public UIStarRatingComponent icon(String icon)
    {
        String value = icon == null ? "" : icon;

        if (!this.icon.equals(value))
        {
            this.change("Icon");
            this.icon = value;
        }

        return this;
    }

    /**
     * Set the color of filled stars (index below {@link #value}) in ARGB
     * format and mark the {@code "FilledColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).filledColor(0xfffbbf24);
     * }</pre>
     *
     * @param color filled star ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent filledColor(int color)
    {
        if (this.filledColor != color)
        {
            this.change("FilledColor");
            this.filledColor = color;
        }

        return this;
    }

    /**
     * Set the color of empty stars (index at or above {@link #value}) in
     * ARGB format and mark the {@code "EmptyColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).emptyColor(0xff475569);
     * }</pre>
     *
     * @param color empty star ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent emptyColor(int color)
    {
        if (this.emptyColor != color)
        {
            this.change("EmptyColor");
            this.emptyColor = color;
        }

        return this;
    }

    /**
     * Set the color of stars in the hover preview in ARGB format and mark
     * the {@code "HoverColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).hoverColor(0xfffde68a);
     * }</pre>
     *
     * @param color hover preview star ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent hoverColor(int color)
    {
        if (this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }

        return this;
    }

    /**
     * Set the color of all stars while the component is disabled in ARGB
     * format and mark the {@code "DisabledColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).disabledColor(0xff64748b).enabled(false);
     * }</pre>
     *
     * @param color disabled star ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent disabledColor(int color)
    {
        if (this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }

        return this;
    }

    /**
     * Set the filled and empty star colors at once in ARGB format and mark
     * the {@code "FilledColor"} and {@code "EmptyColor"} properties as
     * changed when they differ.
     *
     * <pre>{@code
     * ui.starRating(3).colors(0xfffbbf24, 0xff475569);
     * }</pre>
     *
     * @param filledColor filled star ARGB color
     * @param emptyColor empty star ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent colors(int filledColor, int emptyColor)
    {
        if (this.filledColor != filledColor || this.emptyColor != emptyColor)
        {
            this.change("FilledColor", "EmptyColor");
            this.filledColor = filledColor;
            this.emptyColor = emptyColor;
        }

        return this;
    }

    /**
     * Set the star icon size in pixels and mark the {@code "IconSize"}
     * property as changed. Values are clamped to {@code 4..32}; the default
     * is {@code 12}.
     *
     * <pre>{@code
     * ui.starRating(3).iconSize(16);
     * }</pre>
     *
     * @param size icon size in pixels, clamped to {@code 4..32}
     * @return this component for chaining
     */
    public UIStarRatingComponent iconSize(int size)
    {
        int value = clamp(size, 4, 32);

        if (this.iconSize != value)
        {
            this.change("IconSize");
            this.iconSize = value;
        }

        return this;
    }

    /**
     * Set the gap between adjacent star icons in pixels and mark the
     * {@code "Gap"} property as changed. Values are clamped to {@code 0..32};
     * the default is {@code 2}.
     *
     * <pre>{@code
     * ui.starRating(3).gap(4);
     * }</pre>
     *
     * @param gap gap in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIStarRatingComponent gap(int gap)
    {
        int value = clamp(gap, 0, 32);

        if (this.gap != value)
        {
            this.change("Gap");
            this.gap = value;
        }

        return this;
    }

    /**
     * Set the background color drawn behind the component in ARGB format and
     * mark the {@code "Background"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).background(0xff1e293b);
     * }</pre>
     *
     * @param color background ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color drawn while hovering over the component in
     * ARGB format and mark the {@code "HoverBackground"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).background(0xff1e293b).hoverBackground(0xff334155);
     * }</pre>
     *
     * @param color hover background ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background color drawn while the component is disabled in ARGB
     * format and mark the {@code "DisabledBackground"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).background(0xff1e293b).disabledBackground(0xff0f172a).enabled(false);
     * }</pre>
     *
     * @param color disabled background ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled background colors at once in ARGB
     * format and mark the corresponding properties as changed when they
     * differ.
     *
     * <pre>{@code
     * ui.starRating(3).backgrounds(0xff1e293b, 0xff334155, 0xff0f172a);
     * }</pre>
     *
     * @param normal normal background ARGB color
     * @param hover hover background ARGB color
     * @param disabled disabled background ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent backgrounds(int normal, int hover, int disabled)
    {
        boolean changed = this.background == null || this.background != normal
            || this.hoverBackground == null || this.hoverBackground != hover
            || this.disabledBackground == null || this.disabledBackground != disabled;

        if (changed)
        {
            this.change("Background", "HoverBackground", "DisabledBackground");
            this.background = normal;
            this.hoverBackground = hover;
            this.disabledBackground = disabled;
        }

        return this;
    }

    /**
     * Set the border color drawn around the component in ARGB format and mark
     * the {@code "BorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).borderColor(0xff334155).borderThickness(1);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color drawn around the component while hovered in ARGB
     * format and mark the {@code "HoverBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).borderColor(0xff334155).hoverBorderColor(0xff94a3b8);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color drawn around the component while disabled in ARGB
     * format and mark the {@code "DisabledBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).borderColor(0xff334155).disabledBorderColor(0xff1e293b).enabled(false);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled border colors at once in ARGB
     * format and mark the corresponding properties as changed when they
     * differ.
     *
     * <pre>{@code
     * ui.starRating(3).borderColors(0xff334155, 0xff94a3b8, 0xff1e293b);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent borderColors(int normal, int hover, int disabled)
    {
        boolean changed = this.borderColor == null || this.borderColor != normal
            || this.hoverBorderColor == null || this.hoverBorderColor != hover
            || this.disabledBorderColor == null || this.disabledBorderColor != disabled;

        if (changed)
        {
            this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
            this.borderColor = normal;
            this.hoverBorderColor = hover;
            this.disabledBorderColor = disabled;
        }

        return this;
    }

    /**
     * Set the border thickness in pixels and mark the
     * {@code "BorderThickness"} property as changed. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.starRating(3).borderColor(0xff334155).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIStarRatingComponent borderThickness(int thickness)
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
     * Set the corner radius of the component background and border in pixels
     * and mark the {@code "Radius"} property as changed. Values are clamped
     * to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code
     * ui.starRating(3).background(0xff1e293b).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIStarRatingComponent radius(int radius)
    {
        int value = clamp(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set the inner padding between the component edges and the star icons
     * in pixels and mark the {@code "Padding"} property as changed. Values are
     * clamped to {@code 0..32}; the default is {@code 2}.
     *
     * <pre>{@code
     * ui.starRating(3).padding(4);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIStarRatingComponent padding(int padding)
    {
        int value = clamp(padding, 0, 32);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Set whether the numeric rating value is drawn after the star icons and
     * mark the {@code "ShowValue"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).showValue(true);
     * }</pre>
     *
     * @param show {@code true} to draw the value text, {@code false} to hide it
     * @return this component for chaining
     */
    public UIStarRatingComponent showValue(boolean show)
    {
        if (this.showValue != show)
        {
            this.change("ShowValue");
            this.showValue = show;
        }

        return this;
    }

    /**
     * Set the color of the optional numeric value text in ARGB format and
     * mark the {@code "ValueColor"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).showValue(true).valueColor(0xffe2e8f0);
     * }</pre>
     *
     * @param color value text ARGB color
     * @return this component for chaining
     */
    public UIStarRatingComponent valueColor(int color)
    {
        if (this.valueColor != color)
        {
            this.change("ValueColor");
            this.valueColor = color;
        }

        return this;
    }

    /**
     * Set whether the optional numeric value text is drawn with a drop shadow
     * and mark the {@code "TextShadow"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).showValue(true).textShadow(true);
     * }</pre>
     *
     * @param shadow {@code true} to draw a shadow, {@code false} for flat text
     * @return this component for chaining
     */
    public UIStarRatingComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set whether clicking the currently selected star clears the rating back
     * to {@code 0} and mark the {@code "AllowClear"} property as changed.
     *
     * <pre>{@code
     * ui.starRating(3).allowClear(false);
     * }</pre>
     *
     * @param allowClear {@code true} to allow clearing, {@code false} to keep the rating
     * @return this component for chaining
     */
    public UIStarRatingComponent allowClear(boolean allowClear)
    {
        if (this.allowClear != allowClear)
        {
            this.change("AllowClear");
            this.allowClear = allowClear;
        }

        return this;
    }

    /**
     * Create the underlying client-side star rating element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's value, maximum,
     * icon and style fields. Its click callback updates {@link #value} and,
     * when the component has a non-empty ID, writes the new value under
     * {@code id} into {@code context.data} before marking the component as
     * dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var rating = ui.starRating(3).max(5).id("rating");
     *
     *     rating.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the rating
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StarRatingElement element = new StarRatingElement(mc);

        this.applyTo(element);

        element.callback = value ->
        {
            this.value = value;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, value);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side star rating
     * element by copying all of this component's fields onto it. All other
     * properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "rating")
     *     {
     *         context.get("rating").value(5);
     *         context.sendToPlayer();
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

        if (element instanceof StarRatingElement star)
        {
            this.applyTo(star);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial rating
     * value. After populating the base component data, when the component
     * has a non-empty ID the clamped rating value is written as an integer
     * under {@code id}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rating = mappet.createUI(c, "handler").starRating(4).id("rating");
     *     var tag = mappet.createCompound();
     *
     *     rating.populateData(tag.getNbtCompound());
     *     c.send("Initial rating: " + tag.getInt("rating"));
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the rating data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, clamp(this.value, 0, this.maxValue()));
        }
    }

    /**
     * Serialize this star rating component and all of its settings into the
     * given NBT compound. Besides the base component properties, the
     * following keys are written: {@code "Value"}, {@code "Max"},
     * {@code "Icon"}, {@code "FilledColor"}, {@code "EmptyColor"},
     * {@code "HoverColor"}, {@code "DisabledColor"}, {@code "IconSize"},
     * {@code "Gap"}, {@code "BorderThickness"}, {@code "Radius"},
     * {@code "Padding"}, {@code "ShowValue"}, {@code "ValueColor"},
     * {@code "TextShadow"} and {@code "AllowClear"}. Optional
     * {@code "Background"}, {@code "HoverBackground"},
     * {@code "DisabledBackground"}, {@code "BorderColor"},
     * {@code "HoverBorderColor"} and {@code "DisabledBorderColor"} keys are
     * written only when their field is not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rating = mappet.createUI(c, "handler").starRating(3).id("rating");
     *     var tag = mappet.createCompound();
     *
     *     rating.max(5).showValue(true).iconSize(14);
     *     rating.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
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

        int max = this.maxValue();

        tag.putInt("Value", clamp(this.value, 0, max));
        tag.putInt("Max", max);
        tag.putString("Icon", this.icon == null ? "" : this.icon);
        tag.putInt("FilledColor", this.filledColor);
        tag.putInt("EmptyColor", this.emptyColor);
        tag.putInt("HoverColor", this.hoverColor);
        tag.putInt("DisabledColor", this.disabledColor);
        tag.putInt("IconSize", clamp(this.iconSize, 4, 32));
        tag.putInt("Gap", clamp(this.gap, 0, 32));
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putInt("Padding", clamp(this.padding, 0, 32));
        tag.putBoolean("ShowValue", this.showValue);
        tag.putInt("ValueColor", this.valueColor);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("AllowClear", this.allowClear);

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
    }

    /**
     * Deserialize this star rating component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     * Numeric fields are clamped to their valid ranges and the value is
     * clamped to {@code 0..max} after reading.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rating = mappet.createUI(c, "handler").starRating().id("rating");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Value", 4);
     *     tag.setInt("Max", 5);
     *     tag.setBoolean("ShowValue", true);
     *     rating.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded rating: " + rating.value);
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

        if (tag.contains("Max"))
        {
            this.max = clamp(tag.getInt("Max"), 1, 20);
        }
        if (tag.contains("Value"))
        {
            this.value = tag.getInt("Value");
        }
        if (tag.contains("Icon"))
        {
            String icon = tag.getString("Icon");

            this.icon = icon == null ? "" : icon;
        }
        if (tag.contains("FilledColor"))
        {
            this.filledColor = tag.getInt("FilledColor");
        }
        if (tag.contains("EmptyColor"))
        {
            this.emptyColor = tag.getInt("EmptyColor");
        }
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = clamp(tag.getInt("IconSize"), 4, 32);
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 32);
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("ShowValue"))
        {
            this.showValue = tag.getBoolean("ShowValue");
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("AllowClear"))
        {
            this.allowClear = tag.getBoolean("AllowClear");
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

        this.max = clamp(this.max, 1, 20);
        this.value = clamp(this.value, 0, this.max);
    }

    @DiscardMethod
    private int maxValue()
    {
        return clamp(this.max, 1, 20);
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StarRatingElement star)
    {
        int max = this.maxValue();

        star.value = clamp(this.value, 0, max);
        star.max = max;
        star.icon = this.icon == null ? "" : this.icon;
        star.filledColor = this.filledColor;
        star.emptyColor = this.emptyColor;
        star.hoverColor = this.hoverColor;
        star.disabledColor = this.disabledColor;
        star.iconSize = clamp(this.iconSize, 4, 32);
        star.gap = clamp(this.gap, 0, 32);
        star.background = this.background;
        star.hoverBackground = this.hoverBackground;
        star.disabledBackground = this.disabledBackground;
        star.borderColor = this.borderColor;
        star.hoverBorderColor = this.hoverBorderColor;
        star.disabledBorderColor = this.disabledBorderColor;
        star.borderThickness = Math.max(1, this.borderThickness);
        star.radius = clamp(this.radius, 0, 32);
        star.padding = clamp(this.padding, 0, 32);
        star.showValue = this.showValue;
        star.valueColor = this.valueColor;
        star.textShadow = this.textShadow;
        star.allowClear = this.allowClear;
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Client-side star rating element that draws the star icons and optional
     * value text and reports clicked rating values.
     */
    @Environment(EnvType.CLIENT)
    private static class StarRatingElement extends GuiElement
    {
        /** Current rating value. */
        public int value = 0;
        /** Maximum number of stars. */
        public int max = 5;
        /** McLib icon ID drawn for each star. */
        public String icon = "favorite";
        /** Color of filled stars in ARGB format. */
        public int filledColor = 0xfffbbf24;
        /** Color of empty stars in ARGB format. */
        public int emptyColor = 0xff475569;
        /** Color of hover preview stars in ARGB format. */
        public int hoverColor = 0xfffde68a;
        /** Color of all stars while disabled in ARGB format. */
        public int disabledColor = 0xff64748b;
        /** Star icon size in pixels. */
        public int iconSize = 12;
        /** Gap between star icons in pixels. */
        public int gap = 2;
        /** Background color, or {@code null} for none. */
        public Integer background;
        /** Hover background color, or {@code null} to fall back. */
        public Integer hoverBackground;
        /** Disabled background color, or {@code null} to fall back. */
        public Integer disabledBackground;
        /** Border color, or {@code null} for none. */
        public Integer borderColor;
        /** Hover border color, or {@code null} to fall back. */
        public Integer hoverBorderColor;
        /** Disabled border color, or {@code null} to fall back. */
        public Integer disabledBorderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Corner radius of the background and border in pixels. */
        public int radius = 0;
        /** Inner padding between the edges and the icons in pixels. */
        public int padding = 2;
        /** Whether the numeric rating value is drawn after the icons. */
        public boolean showValue = false;
        /** Color of the numeric value text in ARGB format. */
        public int valueColor = 0xffe2e8f0;
        /** Whether the numeric value text is drawn with a shadow. */
        public boolean textShadow = false;
        /** Whether clicking the current value clears the rating to zero. */
        public boolean allowClear = true;
        /** Callback invoked with the new rating value on click. */
        public Consumer<Integer> callback;

        /**
         * Create a new star rating element.
         *
         * @param mc Minecraft client instance
         */
        public StarRatingElement(MinecraftClient mc)
        {
            super(mc);
        }

        private int iconCount()
        {
            return clamp(this.max, 1, 20);
        }

        private int iconSizeValue()
        {
            return clamp(this.iconSize, 4, 32);
        }

        private int gapValue()
        {
            return clamp(this.gap, 0, 32);
        }

        private int paddingValue()
        {
            return clamp(this.padding, 0, 32);
        }

        private int starAt(int mouseX, int mouseY)
        {
            int count = this.iconCount();
            int size = this.iconSizeValue();
            int cell = size + this.gapValue();
            int startX = this.area.x + this.paddingValue();
            int centerY = this.area.my();
            int top = centerY - size / 2;

            if (count <= 0 || cell <= 0 || mouseX < startX || mouseY < top || mouseY >= top + size)
            {
                return -1;
            }

            int relX = mouseX - startX;
            int index = relX / cell;

            if (index < 0 || index >= count || relX % cell >= size)
            {
                return -1;
            }

            return index;
        }

        /**
         * Render the optional rounded background and border, the row of star
         * icons with hover preview colors and the optional value text.
         *
         * @param context GUI context for the current frame
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0)
            {
                super.draw(context);
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            int radius = clamp(this.radius, 0, 32);
            Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground, disabled, hovered);

            if (bg != null)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), normalizeColor(bg), radius);
            }

            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor, disabled, hovered);

            if (border != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, this.borderThickness), radius);
            }

            int count = this.iconCount();
            int size = this.iconSizeValue();
            int gap = this.gapValue();
            int startX = this.area.x + this.paddingValue();
            int centerY = this.area.my();
            int value = clamp(this.value, 0, count);
            int hoverIndex = hovered ? this.starAt(context.mouseX, context.mouseY) : -1;

            if (this.icon != null && !this.icon.isEmpty())
            {
                for (int i = 0; i < count; i++)
                {
                    int color;

                    if (disabled)
                    {
                        color = this.disabledColor;
                    }
                    else if (hoverIndex >= 0 && i <= hoverIndex)
                    {
                        color = this.hoverColor;
                    }
                    else if (i < value)
                    {
                        color = this.filledColor;
                    }
                    else
                    {
                        color = this.emptyColor;
                    }

                    int centerX = startX + i * (size + gap) + size / 2;

                    GuiUIUtils.drawIcon(context, this.icon, centerX, centerY, size, normalizeColor(color));
                }
            }

            if (this.showValue && this.font != null)
            {
                String text = String.valueOf(value);
                int textX = startX + count * (size + gap) + (gap == 0 ? 3 : 0);
                int textY = centerY - GuiDraw.fontHeight(this.font) / 2;

                GuiDraw.drawString(this.font, text, textX, textY, normalizeColor(this.valueColor), this.textShadow);
            }

            super.draw(context);
        }

        /**
         * Handle left clicks on stars. Clicking star {@code i} sets the value
         * to {@code i + 1}, or resets it to {@code 0} when clicking the star
         * matching the current value while {@link #allowClear} is enabled,
         * then invokes {@link #callback} with the new value. Clicks are
         * ignored while disabled, outside the element area or when another
         * mouse button is used.
         *
         * @param context GUI context containing mouse coordinates and button
         * @return true when the click was consumed by this element
         */
        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (super.mouseClicked(context))
            {
                return true;
            }

            if (!this.isEnabled() || context.mouseButton != 0 || !this.area.isInside(context))
            {
                return false;
            }

            int index = this.starAt(context.mouseX, context.mouseY);

            if (index < 0)
            {
                return false;
            }

            int newValue = this.allowClear && index + 1 == this.value ? 0 : index + 1;

            this.value = newValue;

            if (this.callback != null)
            {
                this.callback.accept(newValue);
            }

            return true;
        }
    }
}
