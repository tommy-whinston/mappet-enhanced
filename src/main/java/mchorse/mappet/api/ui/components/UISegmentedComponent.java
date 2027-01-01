package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiSegmentedElement;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Segmented control UI component.
 *
 * <p>This component displays a single row of equal-width, mutually exclusive
 * segments inspired by the CSS segmented control pattern. Every entry of
 * {@link #options} becomes one clickable segment; clicking a segment selects
 * it (deselecting the previous one) and reports the chosen value to the
 * handler script. Unlike a radio group, all segments share the full width of
 * the component equally, separated by {@link #gap} and inset by
 * {@link #padding}, which makes it ideal for compact mode switchers such as
 * {@code "Day | Week | Month"} or {@code "Low | Medium | High"}.</p>
 *
 * <p>Options may contain Minecraft formatting codes using the {@code §}
 * character and are processed before rendering. Long labels are trimmed with
 * an ellipsis to fit their segment. Every visual state (normal, hovered,
 * selected, selected while hovered and disabled) has its own optional color
 * field. All color fields are nullable: when a field is {@code null}, the
 * client element falls back to a readable default (dark slate segments, a
 * bright sky blue selected segment and soft white text). The selected segment
 * is also outlined with {@link #selectedBorderColor}, which defaults to
 * {@code 0xff38bdf8}.</p>
 *
 * <p>When this component has a non-empty ID, selecting a segment writes the
 * selected option string under {@code id} and its zero-based index under
 * {@code id + ".index"} into the UI context data, and marks the component as
 * dirty using its update delay. The same values are populated by
 * {@link #populateData(NbtCompound)} so the handler receives the initial
 * selection as well. A negative {@link #selected} index means "no segment is
 * selected", in which case an empty string and index {@code -1} are written.
 * Positive out-of-range indices are clamped to the last option.</p>
 *
 * <p>By default the first segment is selected ({@link #selected} is {@code 0}).
 * This component is intended to be created through the
 * {@code ui.segmented(...)} builder method on a UI builder obtained with
 * {@code mappet.createUI(...)}. The example below shows a three-option mode
 * switcher that reports the picked value to the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(0);
 *
 *     mode.gap(2).padding(2).borderThickness(1)
 *         .background(0xFF1E293B).selectedBackground(0xFF38BDF8)
 *         .selectedBorderColor(0xFF7DD3FC).tooltip("Pick a view mode");
 *     mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "mode")
 *     {
 *         c.send("Mode: " + data.getString("mode") + " (#" + data.getInt("mode.index") + ")");
 *     }
 * }
 * }</pre>
 */
public class UISegmentedComponent extends UIComponent
{
    /**
     * Segment labels displayed by this segmented control, in display order.
     * The list is live; prefer {@link #options(String...)} or
     * {@link #options(List)} when changing it so the client is notified.
     */
    public List<String> options = new ArrayList<String>();

    /**
     * Zero-based index of the selected segment, or {@code -1} when nothing is
     * selected. The default is {@code 0} (the first segment). Negative values
     * are kept as "no selection"; values beyond the last segment are clamped
     * to the last segment when the component is rendered, populated or
     * serialized.
     */
    public int selected = 0;

    /**
     * Optional background color of unselected segments, or {@code null} to
     * use the client default (dark slate). The client element paints the
     * hovered variant when the pointer is over a segment.
     */
    public Integer background;

    /**
     * Optional background color of an unselected segment under the pointer,
     * or {@code null} to fall back to {@link #background} and then to the
     * client default.
     */
    public Integer hoverBackground;

    /**
     * Optional background color of all segments while the component is
     * disabled, or {@code null} to fall back to {@link #background} and then
     * to the client default.
     */
    public Integer disabledBackground;

    /**
     * Optional background color of the selected segment, or {@code null} to
     * use the client default (bright sky blue accent).
     */
    public Integer selectedBackground;

    /**
     * Optional background color of the selected segment while the pointer is
     * over it, or {@code null} to fall back to {@link #selectedBackground}.
     */
    public Integer selectedHoverBackground;

    /**
     * Optional text color of unselected segments, or {@code null} to use the
     * client default ({@code 0xFFE6EDF6}).
     */
    public Integer textColor;

    /**
     * Optional text color of an unselected segment under the pointer, or
     * {@code null} to use the client default (white).
     */
    public Integer textHoverColor;

    /**
     * Optional text color of the selected segment, or {@code null} to use the
     * client default (white).
     */
    public Integer textSelectedColor;

    /**
     * Optional text color of segments while the component is disabled, or
     * {@code null} to use the client default ({@code 0xFF64748B}).
     */
    public Integer textDisabledColor;

    /**
     * Optional color of the outer frame around the whole control, or
     * {@code null} to use the client default (dark slate).
     */
    public Integer borderColor;

    /**
     * Optional color of the outer frame while the pointer is over the
     * component, or {@code null} to fall back to {@link #borderColor}.
     */
    public Integer hoverBorderColor;

    /**
     * Optional color of the outer frame while the component is disabled, or
     * {@code null} to fall back to {@link #borderColor}.
     */
    public Integer disabledBorderColor;

    /**
     * Optional color of the outline drawn around the selected segment.
     * Defaults to {@code 0xff38bdf8}; the outline is only drawn when
     * {@link #borderThickness} is greater than zero.
     */
    public Integer selectedBorderColor = 0xff38bdf8;

    /**
     * Thickness of the outer frame and the selected segment outline in
     * pixels. Clamped to {@code 0..16}; {@code 0} disables both borders. The
     * default is 1 pixel.
     */
    public int borderThickness = 1;

    /**
     * Gap between adjacent segments in pixels. Clamped to {@code 0..32}; the
     * default is 2 pixels.
     */
    public int gap = 2;

    /**
     * Inner padding between the component edges and the segments in pixels.
     * Clamped to {@code 0..32}; the default is 2 pixels.
     */
    public int padding = 2;

    /**
     * Corner radius of the segments, the outer frame and the selected segment
     * outline in pixels. Clamped to {@code 0..32}; the default is {@code 0}
     * (sharp rectangular corners).
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").radius(6);
     * }</pre>
     */
    public int radius = 0;

    /**
     * Whether segment labels are drawn with a drop shadow. Enabled by
     * default.
     */
    public boolean textShadow = true;

    /**
     * Create a new empty segmented control component with the default
     * selection index {@code 0}. Usually created through the
     * {@code ui.segmented(...)} builder method rather than directly.
     *
     * <pre>{@code
     * var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(0);
     * }</pre>
     */
    public UISegmentedComponent()
    {
        super();
    }

    /**
     * Replace the segment labels displayed by this control with the given
     * values and mark the {@code "Options"} property as changed.
     *
     * <p>Passing {@code null} instead of the array clears the options. Null
     * entries are stored as empty strings. The selected index is not modified
     * by this method; it is clamped when the component is rendered, populated
     * or serialized, so the previously selected segment stays selected when
     * it still exists.</p>
     *
     * <pre>{@code
     * var mode = ui.segmented("Day").id("mode");
     *
     * mode.options("Day", "Week", "Month");
     * mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     * }</pre>
     *
     * @param values segment labels in display order
     * @return this component for chaining
     */
    public UISegmentedComponent options(String... values)
    {
        return this.options(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the segment labels displayed by this control with the contents
     * of the given list and mark the {@code "Options"} property as changed.
     *
     * <p>List elements are converted to strings; {@code null} entries become
     * empty strings. Passing {@code null} clears the options. The selected
     * index is not modified by this method; it is clamped when the component
     * is rendered, populated or serialized.</p>
     *
     * <pre>{@code
     * var labels = ["Day", "Week", "Month"];
     * var mode = ui.segmented("Day").id("mode");
     *
     * mode.options(labels).selected(2);
     * mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     * }</pre>
     *
     * @param values list of segment labels in display order
     * @return this component for chaining
     */
    public UISegmentedComponent options(List<String> values)
    {
        this.change("Options");

        this.options.clear();

        if (values != null)
        {
            for (Object value : values)
            {
                this.options.add(value == null ? "" : value.toString());
            }
        }

        return this;
    }

    /**
     * Set the zero-based index of the selected segment and mark the
     * {@code "Selected"} property as changed.
     *
     * <p>Negative values mean "no selection" and are kept as {@code -1}.
     * Values beyond the last segment are clamped to the last segment while
     * rendering, populating data and serializing. Clicking a segment on the
     * client updates the selection and calls the handler script.</p>
     *
     * <pre>{@code
     * var mode = ui.segmented("Day", "Week", "Month").id("mode");
     *
     * mode.selected(1);
     * mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     * }</pre>
     *
     * @param selected zero-based selected index, or a negative value for none
     * @return this component for chaining
     */
    public UISegmentedComponent selected(int selected)
    {
        int value = Math.max(-1, selected);

        if (this.selected != value)
        {
            this.change("Selected");
            this.selected = value;
        }

        return this;
    }

    /**
     * Set the background color of unselected segments as an ARGB or RGB hex
     * integer and mark the {@code "Background"} property as changed. When not
     * set, the client uses its default dark slate color.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").background(0xFF1E293B);
     * }</pre>
     *
     * @param color unselected segment background color
     * @return this component for chaining
     */
    public UISegmentedComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color of an unselected segment under the pointer and
     * mark the {@code "HoverBackground"} property as changed. When not set,
     * {@link #background} is used instead.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").hoverBackground(0xFF334155);
     * }</pre>
     *
     * @param color hovered unselected segment background color
     * @return this component for chaining
     */
    public UISegmentedComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color of all segments while the component is
     * disabled through {@code enabled(false)} and mark the
     * {@code "DisabledBackground"} property as changed. When not set,
     * {@link #background} is used instead.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").background(0xFF1E293B).disabledBackground(0xFF151E2A);
     * }</pre>
     *
     * @param color segment background color while disabled
     * @return this component for chaining
     */
    public UISegmentedComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the background color of the selected segment and mark the
     * {@code "SelectedBackground"} property as changed. When not set, the
     * client uses a bright sky blue accent by default.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").selectedBackground(0xFF38BDF8);
     * }</pre>
     *
     * @param color selected segment background color
     * @return this component for chaining
     */
    public UISegmentedComponent selectedBackground(int color)
    {
        this.change("SelectedBackground");

        this.selectedBackground = color;

        return this;
    }

    /**
     * Set the background color of the selected segment while the pointer is
     * over it and mark the {@code "SelectedHoverBackground"} property as
     * changed. When not set, {@link #selectedBackground} is used instead.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").selectedBackground(0xFF38BDF8).selectedHoverBackground(0xFF7DD3FC);
     * }</pre>
     *
     * @param color hovered selected segment background color
     * @return this component for chaining
     */
    public UISegmentedComponent selectedHoverBackground(int color)
    {
        this.change("SelectedHoverBackground");

        this.selectedHoverBackground = color;

        return this;
    }

    /**
     * Set the text color of unselected segments and mark the
     * {@code "TextColor"} property as changed. When not set, the client
     * uses {@code 0xFFE6EDF6}.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").textColor(0xFFE6EDF6);
     * }</pre>
     *
     * @param color normal segment text color
     * @return this component for chaining
     */
    public UISegmentedComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the text color of an unselected segment under the pointer and mark
     * the {@code "TextHoverColor"} property as changed. When not set, the
     * client uses white.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").textHoverColor(0xFFFFFFFF);
     * }</pre>
     *
     * @param color hovered unselected segment text color
     * @return this component for chaining
     */
    public UISegmentedComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");

        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the text color of the selected segment and mark the
     * {@code "TextSelectedColor"} property as changed. When not set, the
     * client uses white.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").textSelectedColor(0xFFFFFFFF);
     * }</pre>
     *
     * @param color selected segment text color
     * @return this component for chaining
     */
    public UISegmentedComponent textSelectedColor(int color)
    {
        this.change("TextSelectedColor");

        this.textSelectedColor = color;

        return this;
    }

    /**
     * Set the text color of segments while the component is disabled and mark
     * the {@code "TextDisabledColor"} property as changed. When not set, the
     * client uses {@code 0xFF64748B}.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").textDisabledColor(0xFF64748B);
     * }</pre>
     *
     * @param color disabled segment text color
     * @return this component for chaining
     */
    public UISegmentedComponent textDisabledColor(int color)
    {
        this.change("TextDisabledColor");

        this.textDisabledColor = color;

        return this;
    }

    /**
     * Set the color of the outer frame drawn around the whole control and
     * mark the {@code "BorderColor"} property as changed. When not set, the
     * client uses a dark slate frame by default.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").borderColor(0xFF334155).borderThickness(1);
     * }</pre>
     *
     * @param color outer frame color
     * @return this component for chaining
     */
    public UISegmentedComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the color of the outer frame while the pointer is over the whole
     * control and mark the {@code "HoverBorderColor"} property as changed.
     * When not set, {@link #borderColor} is used instead.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").borderColor(0xFF334155).hoverBorderColor(0xFF475569);
     * }</pre>
     *
     * @param color outer frame color while hovered
     * @return this component for chaining
     */
    public UISegmentedComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the color of the outer frame while the component is disabled and
     * mark the {@code "DisabledBorderColor"} property as changed. When not
     * set, {@link #borderColor} is used instead.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").borderColor(0xFF334155).disabledBorderColor(0xFF1E293B);
     * }</pre>
     *
     * @param color outer frame color while disabled
     * @return this component for chaining
     */
    public UISegmentedComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set the outline color of the selected segment and mark the
     * {@code "SelectedBorderColor"} property as changed. The outline is drawn
     * with {@link #borderThickness} pixels and defaults to
     * {@code 0xff38bdf8}.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").selectedBorderColor(0xFF7DD3FC);
     * }</pre>
     *
     * @param color selected segment outline color
     * @return this component for chaining
     */
    public UISegmentedComponent selectedBorderColor(int color)
    {
        this.change("SelectedBorderColor");

        this.selectedBorderColor = color;

        return this;
    }

    /**
     * Set the thickness of the outer frame and the selected segment outline
     * in pixels and mark the {@code "BorderThickness"} property as changed.
     * Values are clamped to {@code 0..16}; {@code 0} disables both borders.
     * The default is 1 pixel.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to {@code 0..16}
     * @return this component for chaining
     */
    public UISegmentedComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = clamp(thickness, 0, 16);

        return this;
    }

    /**
     * Set the gap between adjacent segments in pixels and mark the
     * {@code "Gap"} property as changed. Values are clamped to {@code 0..32};
     * the default is 2 pixels.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").gap(4);
     * }</pre>
     *
     * @param gap gap between segments in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UISegmentedComponent gap(int gap)
    {
        this.change("Gap");

        this.gap = clamp(gap, 0, 32);

        return this;
    }

    /**
     * Set the inner padding of the control in pixels and mark the
     * {@code "Padding"} property as changed. Padding is applied on every side
     * between the component edge and the row of segments. Values are clamped
     * to {@code 0..32}; the default is 2 pixels.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").padding(4);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UISegmentedComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = clamp(padding, 0, 32);

        return this;
    }

    /**
     * Set the corner radius of the segments, the outer frame and the selected
     * segment outline in pixels and mark the {@code "Radius"} property as
     * changed. Values are clamped to {@code 0..32}; {@code 0} draws sharp
     * rectangular corners. The default is {@code 0}.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UISegmentedComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = clamp(radius, 0, 32);

        return this;
    }

    /**
     * Enable or disable the drop shadow behind segment labels and mark the
     * {@code "TextShadow"} property as changed. Enabled by default; set to
     * {@code false} for flat text.
     *
     * <pre>{@code
     * ui.segmented("Day", "Week", "Month").textShadow(false);
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component for chaining
     */
    public UISegmentedComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Create the underlying client-side segmented control GUI element for the
     * given Minecraft client and UI context.
     *
     * <p>The element is configured from this component's options, selection
     * and style fields. Its click callback updates {@link #selected} on this
     * component and, when the component has a non-empty ID, writes the
     * selected option string under {@code id} and the selected index under
     * {@code id + ".index"} into {@code context.data} before marking the
     * component as dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(0);
     *
     *     mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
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
        GuiSegmentedElement element = new GuiSegmentedElement(mc);

        this.applyTo(element);

        element.callback = index ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                String value = index >= 0 && index < this.options.size() && this.options.get(index) != null ? this.options.get(index) : "";

                context.data.putString(this.id, value);
                context.data.putInt(this.id + ".index", index);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side segmented
     * control element.
     *
     * <p>When the changed key is one of this component's properties
     * ({@code "Options"}, {@code "Selected"}, {@code "Background"},
     * {@code "HoverBackground"}, {@code "DisabledBackground"},
     * {@code "SelectedBackground"}, {@code "SelectedHoverBackground"},
     * {@code "TextColor"}, {@code "TextHoverColor"},
     * {@code "TextSelectedColor"}, {@code "TextDisabledColor"},
     * {@code "BorderColor"}, {@code "HoverBorderColor"},
     * {@code "DisabledBorderColor"}, {@code "SelectedBorderColor"},
     * {@code "BorderThickness"}, {@code "Gap"}, {@code "Padding"},
     * {@code "Radius"} or {@code "TextShadow"}) all style and data fields are re-applied from
     * this component to the element. All other properties are delegated to
     * the base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented("Day", "Week", "Month").id("mode");
     *
     *     mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "mode")
     *     {
     *         context.get("mode").options("Hour", "Day", "Week").selected(1);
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

        if (element instanceof GuiSegmentedElement segmented && isCustomProperty(key))
        {
            this.applyTo(segmented);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial selection
     * data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, the selected option string is written under {@code id} and
     * its zero-based index under {@code id + ".index"}. When no segment is
     * selected (or the options list is empty), an empty string and {@code -1}
     * are written instead.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(1);
     *     var tag = mappet.createCompound();
     *
     *     mode.populateData(tag.getNbtCompound());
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

        if (this.id.isEmpty())
        {
            return;
        }

        int index = this.normalizeSelected(this.selected);
        String value = "";

        if (index >= 0)
        {
            String option = this.options.get(index);

            value = option == null ? "" : option;
        }

        tag.putString(this.id, value);
        tag.putInt(this.id + ".index", index);
    }

    /**
     * Serialize this segmented control component and all of its settings into
     * the given NBT compound.
     *
     * <p>In addition to the base component properties, the following keys are
     * written: {@code "Options"} (list of strings), {@code "Selected"},
     * {@code "Gap"}, {@code "Padding"}, {@code "Radius"},
     * {@code "TextShadow"} and {@code "BorderThickness"}. Optional keys {@code "Background"},
     * {@code "HoverBackground"}, {@code "DisabledBackground"},
     * {@code "SelectedBackground"}, {@code "SelectedHoverBackground"},
     * {@code "TextColor"}, {@code "TextHoverColor"},
     * {@code "TextSelectedColor"}, {@code "TextDisabledColor"},
     * {@code "BorderColor"}, {@code "HoverBorderColor"},
     * {@code "DisabledBorderColor"} and {@code "SelectedBorderColor"} are
     * written only when their field is not {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented("Day", "Week", "Month").id("mode")
     *         .selected(1).gap(4).padding(3).borderThickness(1);
     *     var tag = mappet.createCompound();
     *
     *     mode.serializeNBT(tag.getNbtCompound());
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

        for (String option : this.options)
        {
            list.add(NbtString.of(option == null ? "" : option));
        }

        tag.put("Options", list);
        tag.putInt("Selected", this.selected);
        tag.putInt("Gap", this.gap);
        tag.putInt("Padding", this.padding);
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putInt("BorderThickness", this.borderThickness);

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
        if (this.selectedBackground != null)
        {
            tag.putInt("SelectedBackground", this.selectedBackground);
        }
        if (this.selectedHoverBackground != null)
        {
            tag.putInt("SelectedHoverBackground", this.selectedHoverBackground);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.textHoverColor != null)
        {
            tag.putInt("TextHoverColor", this.textHoverColor);
        }
        if (this.textSelectedColor != null)
        {
            tag.putInt("TextSelectedColor", this.textSelectedColor);
        }
        if (this.textDisabledColor != null)
        {
            tag.putInt("TextDisabledColor", this.textDisabledColor);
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
        if (this.selectedBorderColor != null)
        {
            tag.putInt("SelectedBorderColor", this.selectedBorderColor);
        }
    }

    /**
     * Deserialize this segmented control component's settings from the given
     * NBT compound. Only keys present in the compound are applied, which
     * allows partial updates from the server to leave other fields untouched.
     *
     * <p>{@code "Options"} is read as a list of strings, {@code "Selected"} as
     * an integer (negative values mean no selection). Numeric style fields are
     * clamped to their valid ranges. Optional color keys are applied only when
     * present. After reading, when {@code "Options"} or {@code "Selected"} was
     * present, the selected index is normalized against the options list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented().id("mode");
     *     var tag = mappet.createCompound();
     *     var options = tag.getOrCreateList("Options");
     *
     *     options.addString("Day");
     *     options.addString("Week");
     *     options.addString("Month");
     *     tag.setInt("Selected", 2);
     *     tag.setInt("Gap", 4);
     *
     *     mode.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded mode index: " + mode.selected);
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

        if (tag.contains("Options"))
        {
            this.options.clear();

            NbtList list = tag.getList("Options", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String option = list.getString(i);

                this.options.add(option == null ? "" : option);
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = Math.max(-1, tag.getInt("Selected"));
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = clamp(tag.getInt("BorderThickness"), 0, 16);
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
        if (tag.contains("SelectedBackground"))
        {
            this.selectedBackground = tag.getInt("SelectedBackground");
        }
        if (tag.contains("SelectedHoverBackground"))
        {
            this.selectedHoverBackground = tag.getInt("SelectedHoverBackground");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("TextHoverColor"))
        {
            this.textHoverColor = tag.getInt("TextHoverColor");
        }
        if (tag.contains("TextSelectedColor"))
        {
            this.textSelectedColor = tag.getInt("TextSelectedColor");
        }
        if (tag.contains("TextDisabledColor"))
        {
            this.textDisabledColor = tag.getInt("TextDisabledColor");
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
        if (tag.contains("SelectedBorderColor"))
        {
            this.selectedBorderColor = tag.getInt("SelectedBorderColor");
        }

        if (tag.contains("Options") || tag.contains("Selected"))
        {
            this.selected = this.normalizeSelected(this.selected);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiSegmentedElement segmented)
    {
        segmented.options.clear();
        segmented.options.addAll(this.options);
        segmented.selected = this.normalizeSelected(this.selected);
        segmented.gap = clamp(this.gap, 0, 32);
        segmented.padding = clamp(this.padding, 0, 32);
        segmented.radius = clamp(this.radius, 0, 32);
        segmented.textShadow = this.textShadow;
        segmented.background = this.background;
        segmented.hoverBackground = this.hoverBackground;
        segmented.disabledBackground = this.disabledBackground;
        segmented.selectedBackground = this.selectedBackground;
        segmented.selectedHoverBackground = this.selectedHoverBackground;
        segmented.textColor = this.textColor;
        segmented.textHoverColor = this.textHoverColor;
        segmented.textSelectedColor = this.textSelectedColor;
        segmented.textDisabledColor = this.textDisabledColor;
        segmented.borderColor = this.borderColor;
        segmented.hoverBorderColor = this.hoverBorderColor;
        segmented.disabledBorderColor = this.disabledBorderColor;
        segmented.selectedBorderColor = this.selectedBorderColor;
        segmented.borderThickness = clamp(this.borderThickness, 0, 16);
    }

    @DiscardMethod
    private int normalizeSelected(int index)
    {
        int size = this.options.size();

        if (size <= 0 || index < 0)
        {
            return -1;
        }

        return Math.min(index, size - 1);
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static boolean isCustomProperty(String key)
    {
        switch (key)
        {
            case "Options":
            case "Selected":
            case "Background":
            case "HoverBackground":
            case "DisabledBackground":
            case "SelectedBackground":
            case "SelectedHoverBackground":
            case "TextColor":
            case "TextHoverColor":
            case "TextSelectedColor":
            case "TextDisabledColor":
            case "BorderColor":
            case "HoverBorderColor":
            case "DisabledBorderColor":
            case "SelectedBorderColor":
            case "BorderThickness":
            case "Gap":
            case "Padding":
            case "Radius":
            case "TextShadow":
                return true;
            default:
                return false;
        }
    }
}
