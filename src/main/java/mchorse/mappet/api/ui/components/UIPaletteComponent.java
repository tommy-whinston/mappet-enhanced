package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Color palette / swatch grid UI component.
 *
 * <p>This component displays a grid of clickable color swatches built from
 * {@link #colors}. Each entry is a hex color string written as
 * {@code "RRGGBB"}, {@code "AARRGGBB"}, {@code "#RRGGBB"} or
 * {@code "#AARRGGBB"}; six digit values are treated as opaque and invalid
 * entries fall back to opaque gray ({@code 0xff808080}). Swatches are drawn
 * as rounded squares of {@link #swatchSize} pixels separated by {@link #gap}
 * pixels, filling rows from the top-left corner of the component area. When
 * {@link #columns} is {@code 0}, the amount of columns is calculated
 * automatically from the available width of the component area.</p>
 *
 * <p>Every swatch has a rounded border whose color depends on its state:
 * normal ({@link #borderColor}), hovered ({@link #hoverBorderColor}),
 * selected ({@link #selectedBorderColor}) and disabled
 * ({@link #disabledBorderColor}, falling back to the selected or normal
 * border color). When {@link #showCheck} is enabled the selected swatch is
 * additionally marked with a small inner ring in {@link #checkColor}. The
 * optional {@link #background}, {@link #hoverBackground} and
 * {@link #disabledBackground} colors are painted behind each swatch, which
 * is useful for previewing translucent colors.</p>
 *
 * <p>Clicking a swatch selects it and, when this component has a non-empty
 * ID, writes the parsed ARGB color integer under {@code id} and the
 * zero-based swatch index under {@code id + ".index"} into the UI context
 * data, then marks the component as dirty using its update delay.
 * {@link #populateData(NbtCompound)} writes the same initial values so the
 * handler script receives the current selection immediately.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var palette = ui.palette("#38bdf8", "#22c55e", "#f43f5e", "#f59e0b")
 *         .id("accent").columns(4).swatchSize(18).gap(3).radius(4);
 *
 *     palette.rxy(0.5, 0.5).wh(100, 24).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "accent")
 *     {
 *         c.send("Color: " + data.getInt("accent") + " (#" + data.getInt("accent.index") + ")");
 *     }
 * }
 * }</pre>
 */
public class UIPaletteComponent extends UIComponent
{
    /**
     * Hex color strings displayed by this palette, in display order. Prefer
     * {@link #colors(String...)}, {@link #colors(List)}, {@link #color(String)}
     * or {@link #clearColors()} when changing this list so the client is
     * notified about the change.
     */
    public List<String> colors = new ArrayList<String>();

    /**
     * Amount of swatch columns. {@code 0} (the default) calculates the amount
     * of columns automatically from the available width of the component
     * area. Values below {@code 0} are clamped to {@code 0}.
     */
    public int columns = 0;

    /**
     * Zero-based index of the selected swatch. Values below {@code 0} are
     * clamped to {@code 0}; values beyond the last swatch are clamped to the
     * last swatch when rendering, populating data and serializing.
     */
    public int selected = 0;

    /**
     * Side length of each square swatch in pixels. Clamped to
     * {@code 4..128}; the default is {@code 18}.
     */
    public double swatchSize = 18;

    /**
     * Gap between adjacent swatches in pixels. Clamped to {@code 0..32}; the
     * default is {@code 3}.
     */
    public double gap = 3;

    /**
     * Corner radius of the swatches and their borders in pixels. Clamped to
     * {@code 0..32}; {@code 0} draws sharp corners. The default is {@code 4}.
     */
    public int radius = 4;

    /**
     * Border color of unselected swatches in ARGB format. Defaults to
     * {@code 0xff334155}.
     */
    public Integer borderColor = 0xff334155;

    /**
     * Border color of a swatch under the pointer in ARGB format. Defaults to
     * {@code 0xff94a3b8}.
     */
    public Integer hoverBorderColor = 0xff94a3b8;

    /**
     * Border color of the selected swatch in ARGB format. Defaults to
     * {@code 0xff38bdf8}.
     */
    public Integer selectedBorderColor = 0xff38bdf8;

    /**
     * Border color used while the component is disabled through
     * {@code enabled(false)}, in ARGB format, or {@code null} (the default)
     * to fall back to {@link #selectedBorderColor} for the selected swatch
     * and {@link #borderColor} otherwise.
     */
    public Integer disabledBorderColor = null;

    /**
     * Border thickness in pixels. Values below {@code 1} are clamped to
     * {@code 1}. The default is {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Optional background color painted behind each swatch in ARGB format,
     * or {@code null} (the default) to draw no backdrop. Useful for
     * previewing translucent swatch colors.
     */
    public Integer background = null;

    /**
     * Optional background color painted behind the hovered swatch in ARGB
     * format, or {@code null} to fall back to {@link #background}.
     */
    public Integer hoverBackground = null;

    /**
     * Optional background color painted behind all swatches while the
     * component is disabled, in ARGB format, or {@code null} to fall back to
     * {@link #background}.
     */
    public Integer disabledBackground = null;

    /**
     * Color of the inner ring drawn on the selected swatch when
     * {@link #showCheck} is enabled, in ARGB format. Defaults to
     * {@code 0xffffffff}.
     */
    public Integer checkColor = 0xffffffff;

    /**
     * Whether the selected swatch is marked with a small inner ring drawn in
     * {@link #checkColor}. Enabled by default.
     */
    public boolean showCheck = true;

    /**
     * Replace the colors displayed by this palette with the given hex color
     * strings and mark the {@code "Colors"} property as changed.
     *
     * <p>Passing {@code null} instead of the array clears the palette. Null
     * entries are stored as empty strings (which parse to the fallback gray
     * color). The selected index is not reset by this method; it is clamped
     * against the new list when rendering, populating data and serializing.</p>
     *
     * <pre>{@code
     * ui.palette().colors("#38bdf8", "#22c55e", "#f43f5e");
     * }</pre>
     *
     * @param values hex color strings in display order
     * @return this component for chaining
     */
    public UIPaletteComponent colors(String... values)
    {
        return this.colors(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the colors displayed by this palette with the contents of the
     * given list and mark the {@code "Colors"} property as changed.
     *
     * <p>List elements are converted to strings; {@code null} entries become
     * empty strings. Passing {@code null} clears the palette. The selected
     * index is not reset by this method; it is clamped against the new list
     * when rendering, populating data and serializing.</p>
     *
     * <pre>{@code
     * var palette = ui.palette().colors(["#38bdf8", "#22c55e", "#f43f5e"]);
     * palette.columns(3).swatchSize(16);
     * }</pre>
     *
     * @param values list of hex color strings in display order
     * @return this component for chaining
     */
    public UIPaletteComponent colors(List<String> values)
    {
        List<String> normalized = new ArrayList<String>();

        if (values != null)
        {
            for (Object value : values)
            {
                normalized.add(value == null ? "" : value.toString());
            }
        }

        if (!this.colors.equals(normalized))
        {
            this.change("Colors");
            this.colors.clear();
            this.colors.addAll(normalized);
        }

        return this;
    }

    /**
     * Append a single hex color string to this palette and mark the
     * {@code "Colors"} property as changed.
     *
     * <pre>{@code
     * ui.palette().color("#38bdf8").color("#22c55e");
     * }</pre>
     *
     * @param hex hex color string such as {@code "#38bdf8"} or {@code "ff38bdf8"}
     * @return this component for chaining
     */
    public UIPaletteComponent color(String hex)
    {
        this.change("Colors");
        this.colors.add(hex == null ? "" : hex);

        return this;
    }

    /**
     * Remove every color from this palette and reset the selected index to
     * {@code 0}. Marks the {@code "Colors"} and {@code "Selected"} properties
     * as changed when they actually change.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e").clearColors();
     * }</pre>
     *
     * @return this component for chaining
     */
    public UIPaletteComponent clearColors()
    {
        if (!this.colors.isEmpty())
        {
            this.change("Colors");
            this.colors.clear();
        }

        if (this.selected != 0)
        {
            this.change("Selected");
            this.selected = 0;
        }

        return this;
    }

    /**
     * Set the amount of swatch columns and mark the {@code "Columns"}
     * property as changed. {@code 0} (the default) fits as many columns as
     * possible into the available width of the component area; negative
     * values are clamped to {@code 0}.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e", "#f43f5e").columns(3);
     * }</pre>
     *
     * @param columns amount of columns, or {@code 0} to auto-fit by width
     * @return this component for chaining
     */
    public UIPaletteComponent columns(int columns)
    {
        int value = Math.max(0, columns);

        if (this.columns != value)
        {
            this.change("Columns");
            this.columns = value;
        }

        return this;
    }

    /**
     * Set the zero-based index of the selected swatch and mark the
     * {@code "Selected"} property as changed. Negative values are clamped to
     * {@code 0}; values beyond the last color are clamped against the colors
     * list when rendering, populating data and serializing.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e", "#f43f5e").selected(1);
     * }</pre>
     *
     * @param selected zero-based selected swatch index
     * @return this component for chaining
     */
    public UIPaletteComponent selected(int selected)
    {
        int value = Math.max(0, selected);

        if (this.selected != value)
        {
            this.change("Selected");
            this.selected = value;
        }

        return this;
    }

    /**
     * Set the side length of each square swatch in pixels and mark the
     * {@code "SwatchSize"} property as changed. Values are clamped to
     * {@code 4..128}; the default is {@code 18}.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e").swatchSize(16);
     * }</pre>
     *
     * @param size swatch side length in pixels, clamped to {@code 4..128}
     * @return this component for chaining
     */
    public UIPaletteComponent swatchSize(double size)
    {
        double value = Math.max(4, Math.min(128, size));

        if (this.swatchSize != value)
        {
            this.change("SwatchSize");
            this.swatchSize = value;
        }

        return this;
    }

    /**
     * Set the gap between adjacent swatches in pixels and mark the
     * {@code "Gap"} property as changed. Values are clamped to {@code 0..32};
     * the default is {@code 3}.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e").gap(4);
     * }</pre>
     *
     * @param gap gap between swatches in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIPaletteComponent gap(double gap)
    {
        double value = Math.max(0, Math.min(32, gap));

        if (this.gap != value)
        {
            this.change("Gap");
            this.gap = value;
        }

        return this;
    }

    /**
     * Set the corner radius of the swatches and their borders in pixels and
     * mark the {@code "Radius"} property as changed. Values are clamped to
     * {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e").radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIPaletteComponent radius(int radius)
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
     * Set the border color of unselected swatches in ARGB format and mark
     * the {@code "BorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").borderColor(0xff334155);
     * }</pre>
     *
     * @param color normal swatch border ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color of the swatch under the pointer in ARGB format
     * and mark the {@code "HoverBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").borderColor(0xff334155).hoverBorderColor(0xff94a3b8);
     * }</pre>
     *
     * @param color hovered swatch border ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color of the selected swatch in ARGB format and mark
     * the {@code "SelectedBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").selectedBorderColor(0xff38bdf8);
     * }</pre>
     *
     * @param color selected swatch border ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent selectedBorderColor(int color)
    {
        if (this.selectedBorderColor == null || this.selectedBorderColor != color)
        {
            this.change("SelectedBorderColor");
            this.selectedBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while this component is disabled and mark
     * the {@code "DisabledBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").disabledBorderColor(0xff475569).enabled(false);
     * }</pre>
     *
     * @param color disabled swatch border ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered, selected and disabled border colors of the
     * swatches at once in ARGB format, marking the corresponding properties
     * as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8", "#22c55e")
     *     .borderColors(0xff334155, 0xff94a3b8, 0xff38bdf8, 0xff475569);
     * }</pre>
     *
     * @param normal normal swatch border ARGB color
     * @param hover hovered swatch border ARGB color
     * @param selected selected swatch border ARGB color
     * @param disabled disabled swatch border ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent borderColors(int normal, int hover, int selected, int disabled)
    {
        boolean changed = this.borderColor == null || this.borderColor != normal
            || this.hoverBorderColor == null || this.hoverBorderColor != hover
            || this.selectedBorderColor == null || this.selectedBorderColor != selected
            || this.disabledBorderColor == null || this.disabledBorderColor != disabled;

        if (changed)
        {
            this.change("BorderColor", "HoverBorderColor", "SelectedBorderColor", "DisabledBorderColor");
            this.borderColor = normal;
            this.hoverBorderColor = hover;
            this.selectedBorderColor = selected;
            this.disabledBorderColor = disabled;
        }

        return this;
    }

    /**
     * Set the swatch border thickness in pixels and mark the
     * {@code "BorderThickness"} property as changed. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").borderColor(0xff334155).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIPaletteComponent borderThickness(int thickness)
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
     * Set the background color painted behind each swatch in ARGB format and
     * mark the {@code "Background"} property as changed. When not set, no
     * backdrop is drawn behind the swatches.
     *
     * <pre>{@code
     * ui.palette("8038bdf8", "ff22c55e").background(0xff0f172a);
     * }</pre>
     *
     * @param color backdrop ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color painted behind the hovered swatch in ARGB
     * format and mark the {@code "HoverBackground"} property as changed.
     *
     * <pre>{@code
     * ui.palette("8038bdf8").hoverBackground(0xff1e293b);
     * }</pre>
     *
     * @param color hovered swatch backdrop ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background color painted behind all swatches while this
     * component is disabled and mark the {@code "DisabledBackground"}
     * property as changed.
     *
     * <pre>{@code
     * ui.palette("8038bdf8").disabledBackground(0xff111827).enabled(false);
     * }</pre>
     *
     * @param color disabled swatch backdrop ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled backdrop colors painted behind
     * the swatches at once in ARGB format, marking the corresponding
     * properties as changed.
     *
     * <pre>{@code
     * ui.palette("8038bdf8").backgrounds(0xff0f172a, 0xff1e293b, 0xff111827);
     * }</pre>
     *
     * @param normal normal backdrop ARGB color
     * @param hover hovered backdrop ARGB color
     * @param disabled disabled backdrop ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent backgrounds(int normal, int hover, int disabled)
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
     * Set the color of the inner ring drawn on the selected swatch in ARGB
     * format and mark the {@code "CheckColor"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").checkColor(0xffffffff);
     * }</pre>
     *
     * @param color selected swatch ring ARGB color
     * @return this component for chaining
     */
    public UIPaletteComponent checkColor(int color)
    {
        if (this.checkColor == null || this.checkColor != color)
        {
            this.change("CheckColor");
            this.checkColor = color;
        }

        return this;
    }

    /**
     * Set whether the selected swatch is marked with a small inner ring.
     * Marks the {@code "ShowCheck"} property as changed.
     *
     * <pre>{@code
     * ui.palette("#38bdf8").showCheck(false);
     * }</pre>
     *
     * @param show {@code true} to draw the selected ring, {@code false} to hide it
     * @return this component for chaining
     */
    public UIPaletteComponent showCheck(boolean show)
    {
        if (this.showCheck != show)
        {
            this.change("ShowCheck");
            this.showCheck = show;
        }

        return this;
    }

    /**
     * Create the underlying client-side palette GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's colors, layout and
     * style fields. Its click callback updates {@link #selected} and, when
     * the component has a non-empty ID, writes the parsed selected color
     * under {@code id} and the swatch index under {@code id + ".index"} into
     * {@code context.data} before marking the component as dirty with its
     * update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.palette("#38bdf8", "#22c55e", "#f43f5e").id("accent");
     *
     *     palette.rxy(0.5, 0.5).wh(100, 24).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the selection
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        PaletteElement element = new PaletteElement(mc);

        this.applyTo(element);

        element.callback = index ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, this.selectedColor());
                context.data.putInt(this.id + ".index", index);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side palette
     * element by copying all of this component's fields onto it. All other
     * properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "accent")
     *     {
     *         context.get("accent").selected(2);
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

        if (element instanceof PaletteElement palette)
        {
            this.applyTo(palette);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial
     * selection data. After populating the base component data, when the
     * component has a non-empty ID the parsed selected color is written as
     * an ARGB integer under {@code id} and the zero-based index under
     * {@code id + ".index"}. When the palette has no colors, the color
     * defaults to {@code 0xff000000} and the index to {@code 0}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var palette = mappet.createUI(c, "handler").palette("#38bdf8").id("accent");
     *     var tag = mappet.createCompound();
     *
     *     palette.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selection data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, this.selectedColor());
            tag.putInt(this.id + ".index", this.normalizeSelected(this.selected));
        }
    }

    /**
     * Serialize this palette component and all of its settings into the
     * given NBT compound. Besides the base component properties, the
     * following keys are written: {@code "Colors"} (list of strings),
     * {@code "Columns"}, {@code "Selected"}, {@code "SwatchSize"},
     * {@code "Gap"}, {@code "Radius"}, {@code "BorderThickness"} and
     * {@code "ShowCheck"}. Optional {@code "BorderColor"},
     * {@code "HoverBorderColor"}, {@code "SelectedBorderColor"},
     * {@code "DisabledBorderColor"}, {@code "Background"},
     * {@code "HoverBackground"}, {@code "DisabledBackground"} and
     * {@code "CheckColor"} keys are written only when their field is not
     * {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var palette = mappet.createUI(c, "handler").palette("#38bdf8", "#22c55e").id("accent");
     *     var tag = mappet.createCompound();
     *
     *     palette.selected(1).columns(2).swatchSize(16);
     *     palette.serializeNBT(tag.getNbtCompound());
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

        NbtList list = new NbtList();

        for (String color : this.colors)
        {
            list.add(NbtString.of(color == null ? "" : color));
        }

        tag.put("Colors", list);
        tag.putInt("Columns", this.columns);
        tag.putInt("Selected", this.selected);
        tag.putDouble("SwatchSize", this.swatchSize);
        tag.putDouble("Gap", this.gap);
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putBoolean("ShowCheck", this.showCheck);

        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }
        if (this.selectedBorderColor != null)
        {
            tag.putInt("SelectedBorderColor", this.selectedBorderColor);
        }
        if (this.disabledBorderColor != null)
        {
            tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        }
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
        if (this.checkColor != null)
        {
            tag.putInt("CheckColor", this.checkColor);
        }
    }

    /**
     * Deserialize this palette component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     * {@code "Colors"} is read as a list of strings, numeric fields are
     * clamped to their valid ranges and the selected index is normalized
     * against the colors list afterwards.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var palette = mappet.createUI(c, "handler").palette().id("accent");
     *     var tag = mappet.createCompound();
     *     var colors = tag.getOrCreateList("Colors");
     *
     *     colors.addString("#38bdf8");
     *     colors.addString("#22c55e");
     *     tag.setInt("Selected", 1);
     *     tag.setInt("Columns", 2);
     *
     *     palette.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded colors: " + palette.colors.size());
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

        if (tag.contains("Colors"))
        {
            this.colors.clear();

            NbtList list = tag.getList("Colors", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String color = list.getString(i);

                this.colors.add(color == null ? "" : color);
            }
        }
        if (tag.contains("Columns"))
        {
            this.columns = Math.max(0, tag.getInt("Columns"));
        }
        if (tag.contains("Selected"))
        {
            this.selected = Math.max(0, tag.getInt("Selected"));
        }
        if (tag.contains("SwatchSize"))
        {
            this.swatchSize = Math.max(4, Math.min(128, tag.getDouble("SwatchSize")));
        }
        if (tag.contains("Gap"))
        {
            this.gap = Math.max(0, Math.min(32, tag.getDouble("Gap")));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("ShowCheck"))
        {
            this.showCheck = tag.getBoolean("ShowCheck");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("SelectedBorderColor"))
        {
            this.selectedBorderColor = tag.getInt("SelectedBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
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
        if (tag.contains("CheckColor"))
        {
            this.checkColor = tag.getInt("CheckColor");
        }

        this.selected = this.normalizeSelected(this.selected);
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(PaletteElement palette)
    {
        palette.colors.clear();
        palette.colors.addAll(this.colors);
        palette.columns = Math.max(0, this.columns);
        palette.selected = this.normalizeSelected(this.selected);
        palette.swatchSize = Math.max(4, Math.min(128, this.swatchSize));
        palette.gap = Math.max(0, Math.min(32, this.gap));
        palette.radius = clamp(this.radius, 0, 32);
        palette.borderColor = this.borderColor;
        palette.hoverBorderColor = this.hoverBorderColor;
        palette.selectedBorderColor = this.selectedBorderColor;
        palette.disabledBorderColor = this.disabledBorderColor;
        palette.borderThickness = Math.max(1, this.borderThickness);
        palette.background = this.background;
        palette.hoverBackground = this.hoverBackground;
        palette.disabledBackground = this.disabledBackground;
        palette.checkColor = this.checkColor;
        palette.showCheck = this.showCheck;
    }

    @DiscardMethod
    private int normalizeSelected(int index)
    {
        if (this.colors.isEmpty())
        {
            return 0;
        }

        return clamp(index, 0, this.colors.size() - 1);
    }

    @DiscardMethod
    private int selectedColor()
    {
        if (this.colors.isEmpty())
        {
            return 0xff000000;
        }

        return parseColor(this.colors.get(this.normalizeSelected(this.selected)));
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

    @DiscardMethod
    private static int parseColor(String value)
    {
        if (value == null)
        {
            return 0xff808080;
        }

        String hex = value.trim();

        if (hex.startsWith("#"))
        {
            hex = hex.substring(1);
        }

        if (hex.length() == 6 || hex.length() == 8)
        {
            try
            {
                long parsed = Long.parseLong(hex, 16);
                int color = (int) parsed;

                if (hex.length() == 6)
                {
                    color |= 0xff000000;
                }

                return normalizeColor(color);
            }
            catch (NumberFormatException ignored)
            {}
        }

        return 0xff808080;
    }

    /**
     * Client-side palette grid element that draws the clickable color
     * swatches and reports the clicked swatch index.
     */
    @Environment(EnvType.CLIENT)
    private static class PaletteElement extends GuiElement
    {
        /** Hex color strings displayed by the palette. */
        public List<String> colors = new ArrayList<String>();
        /** Amount of columns, or {@code 0} to auto-fit by available width. */
        public int columns = 0;
        /** Zero-based index of the selected swatch. */
        public int selected = 0;
        /** Side length of each square swatch in pixels. */
        public double swatchSize = 18;
        /** Gap between adjacent swatches in pixels. */
        public double gap = 3;
        /** Corner radius of the swatches and their borders in pixels. */
        public int radius = 4;
        /** Border color of unselected swatches, or {@code null} for none. */
        public Integer borderColor = 0xff334155;
        /** Border color of the hovered swatch, or {@code null} to fall back. */
        public Integer hoverBorderColor = 0xff94a3b8;
        /** Border color of the selected swatch, or {@code null} to fall back. */
        public Integer selectedBorderColor = 0xff38bdf8;
        /** Border color used while disabled, or {@code null} to fall back. */
        public Integer disabledBorderColor;
        /** Swatch border thickness in pixels. */
        public int borderThickness = 1;
        /** Backdrop color painted behind each swatch, or {@code null} for none. */
        public Integer background;
        /** Backdrop color painted behind the hovered swatch, or {@code null} to fall back. */
        public Integer hoverBackground;
        /** Backdrop color painted behind swatches while disabled, or {@code null} to fall back. */
        public Integer disabledBackground;
        /** Color of the inner ring drawn on the selected swatch. */
        public Integer checkColor = 0xffffffff;
        /** Whether the selected swatch is marked with an inner ring. */
        public boolean showCheck = true;
        /** Callback invoked with the clicked swatch index. */
        public Consumer<Integer> callback;

        /**
         * Create a new empty palette element.
         *
         * @param mc Minecraft client instance
         */
        public PaletteElement(MinecraftClient mc)
        {
            super(mc);
        }

        private int swatchSizeValue()
        {
            return (int) Math.round(Math.max(4, Math.min(128, this.swatchSize)));
        }

        private int gapValue()
        {
            return (int) Math.round(Math.max(0, Math.min(32, this.gap)));
        }

        private int columnsValue(int cell)
        {
            if (this.columns > 0)
            {
                return this.columns;
            }

            return Math.max(1, (this.area.w + this.gapValue()) / Math.max(1, cell));
        }

        private int selectedValue()
        {
            if (this.colors.isEmpty())
            {
                return -1;
            }

            return clamp(this.selected, 0, this.colors.size() - 1);
        }

        private int swatchAt(int mouseX, int mouseY)
        {
            if (this.colors.isEmpty())
            {
                return -1;
            }

            int size = this.swatchSizeValue();
            int gap = this.gapValue();
            int cell = size + gap;
            int cols = this.columnsValue(cell);

            if (mouseX < this.area.x || mouseY < this.area.y)
            {
                return -1;
            }

            int relX = mouseX - this.area.x;
            int relY = mouseY - this.area.y;
            int col = relX / cell;
            int row = relY / cell;

            if (col < 0 || col >= cols)
            {
                return -1;
            }
            if (relX % cell >= size || relY % cell >= size)
            {
                return -1;
            }

            int index = row * cols + col;

            return index >= 0 && index < this.colors.size() ? index : -1;
        }

        /**
         * Render the swatch grid with state-dependent backdrops, borders and
         * the optional selected ring.
         *
         * @param context GUI context for the current frame
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0 || this.colors.isEmpty())
            {
                super.draw(context);
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            int size = this.swatchSizeValue();
            int gap = this.gapValue();
            int cell = size + gap;
            int cols = this.columnsValue(cell);
            int radius = clamp(this.radius, 0, 32);
            int thickness = Math.max(1, this.borderThickness);
            int selected = this.selectedValue();
            int hoverIndex = hovered ? this.swatchAt(context.mouseX, context.mouseY) : -1;

            for (int i = 0; i < this.colors.size(); i++)
            {
                int col = i % cols;
                int row = i / cols;
                int x = this.area.x + col * cell;
                int y = this.area.y + row * cell;
                boolean isSelected = i == selected;
                boolean isHovered = i == hoverIndex;
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground, disabled, isHovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, x, y, x + size, y + size, normalizeColor(bg), radius);
                }

                GuiUIUtils.fillRounded(draw, x, y, x + size, y + size, parseColor(this.colors.get(i)), radius);

                Integer border;

                if (disabled)
                {
                    border = this.disabledBorderColor != null ? this.disabledBorderColor
                        : (isSelected && this.selectedBorderColor != null ? this.selectedBorderColor : this.borderColor);
                }
                else if (isSelected && this.selectedBorderColor != null)
                {
                    border = this.selectedBorderColor;
                }
                else if (isHovered && this.hoverBorderColor != null)
                {
                    border = this.hoverBorderColor;
                }
                else
                {
                    border = this.borderColor;
                }

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, x, y, x + size, y + size, normalizeColor(border), thickness, radius);
                }

                if (this.showCheck && isSelected && size >= 8)
                {
                    int inset = Math.max(2, size / 5);

                    if (size - inset * 2 > 4)
                    {
                        int check = this.checkColor != null ? normalizeColor(this.checkColor) : 0xffffffff;
                        int ringThickness = size >= 20 ? 2 : 1;

                        GuiUIUtils.drawRoundedOutline(draw, x + inset, y + inset, x + size - inset, y + size - inset,
                            check, ringThickness, Math.max(0, radius - inset / 2));
                    }
                }
            }

            super.draw(context);
        }

        /**
         * Handle left clicks on swatches. Clicking a swatch selects it and
         * invokes {@link #callback} with its index. Clicks are ignored while
         * disabled, outside the element area, when no swatch is under the
         * pointer or when another mouse button is used.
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

            int index = this.swatchAt(context.mouseX, context.mouseY);

            if (index >= 0)
            {
                this.selected = index;

                if (this.callback != null)
                {
                    this.callback.accept(index);
                }

                return true;
            }

            return false;
        }
    }
}
