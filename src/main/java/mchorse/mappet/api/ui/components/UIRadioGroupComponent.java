package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiRadioGroupElement;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.utils.ColorUtils;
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
 * Radio group UI component.
 *
 * <p>This component displays a single-choice group of radio buttons. Every
 * entry of {@link #options} becomes one option consisting of a circular radio
 * button and its label. Clicking an option selects it and deselects the
 * previous one. The group can be laid out vertically (one option per row,
 * vertically scrollable when it does not fit) or horizontally (options flow
 * left to right and wrap onto new rows when necessary).</p>
 *
 * <p>Options may contain Minecraft formatting codes using the {@code §}
 * character; labels are processed before rendering. The radio circles are
 * drawn as pixel circles with a ring, a fill and an inner dot for the selected
 * option, and every visual state (normal, hovered, selected, disabled) can be
 * styled independently through the color setters of this class.</p>
 *
 * <p>When this component has a non-empty ID, selecting an option writes the
 * selected option string under {@code id} and its zero-based index under
 * {@code id + ".index"} into the UI context data, and marks the component as
 * dirty using its update delay. The same values are populated by
 * {@link #populateData(NbtCompound)} so the handler receives the initial
 * selection as well. A negative {@link #selected} index means "no option is
 * selected", in which case an empty string and index {@code -1} are written.
 * Positive out-of-range indices are clamped to the last option.</p>
 *
 * <p>By default the first option is selected ({@link #selected} is {@code 0})
 * and the group has no outer background. Subtle translucent row highlights
 * and a blue accent are used for the hovered and selected states so the
 * default look stays readable on any screen background.</p>
 *
 * <p>This component is intended to be created through the
 * {@code ui.radioGroup(...)} builder method on a UI builder obtained with
 * {@code mappet.createUI(...)}. The example below shows a three-option
 * quality selector that reports the picked value to the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
 *
 *     quality.horizontal(false).gap(4).padding(8).radioSize(12)
 *         .background(0xCC101820).optionSelectedBackground(0x262E7DD1)
 *         .tooltip("Pick a quality preset");
 *     quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "quality")
 *     {
 *         c.send("Quality: " + data.getString("quality") + " (#" + data.getInt("quality.index") + ")");
 *     }
 * }
 * }</pre>
 */
public class UIRadioGroupComponent extends UIComponent
{
    /**
     * Option labels displayed by this radio group, in display order. The list
     * is live; prefer {@link #options(String...)} or {@link #options(List)}
     * when changing it so the client is notified.
     */
    public List<String> options = new ArrayList<String>();

    /**
     * Zero-based index of the selected option, or {@code -1} when nothing is
     * selected. The default is {@code 0} (the first option). Negative values
     * are kept as "no selection"; values beyond the last option are clamped
     * to the last option when the component is rendered, populated or
     * serialized.
     */
    public int selected = 0;

    /**
     * Whether options flow left to right and wrap onto new rows instead of
     * being stacked vertically. Defaults to {@code false} (vertical list).
     */
    public boolean horizontal = false;

    /** Gap between options in pixels (also between wrapped rows in horizontal mode). Clamped to {@code 0..32}; default is 2. */
    public int gap = 2;

    /** Inner padding between the group edges and the options in pixels. Clamped to {@code 0..32}; default is 4. */
    public int padding = 4;

    /**
     * Corner radius in pixels used for the group background, border and option
     * rows. Clamped to {@code 0..32}; {@code 0} keeps the default rounded
     * corners of the rows and background. Radio circles always stay round.
     */
    public int radius = 0;

    /** Diameter of the radio circle in pixels. Clamped to {@code 8..24}; default is 12. */
    public int radioSize = 12;

    /** Optional background color of the whole group, or {@code null} for no outer background. */
    public Integer background;

    /** Background color of the option row under the pointer. Default is a subtle translucent white tint. */
    public Integer hoverBackground = 0x22FFFFFF;

    /** Optional background color of the whole group while disabled, or {@code null} to fall back to {@link #background}. */
    public Integer disabledBackground;

    /** Optional background color of a normal option row, or {@code null} for none. */
    public Integer optionBackground;

    /** Optional background color of the selected option row. Default is a subtle translucent blue tint. */
    public Integer optionSelectedBackground = 0x262E7DD1;

    /** Optional background color of option rows while the group is disabled, or {@code null} to fall back to {@link #optionBackground}. */
    public Integer optionDisabledBackground;

    /** Fill color of a normal radio circle. Default is dark slate. */
    public Integer radioColor = 0xFF131C26;

    /** Fill color of a hovered radio circle. Default is a slightly lighter slate. */
    public Integer radioHoverColor = 0xFF1D2C3C;

    /** Fill color of radio circles while the group is disabled. Default is very dark slate. */
    public Integer radioDisabledColor = 0xFF12161B;

    /** Fill color of a selected radio circle. Default is a mid blue accent. */
    public Integer radioSelectedColor = 0xFF1F5FA8;

    /** Ring (outline) color of normal and hovered radio circles. Default is neutral blue-gray. */
    public Integer circleColor = 0xFF6B7C8F;

    /** Ring (outline) color of a selected radio circle. Default is a bright sky blue accent. */
    public Integer selectedColor = 0xFF6CC0FF;

    /** Color of the inner dot drawn inside a selected radio circle. Default is white. */
    public Integer checkColor = 0xFFFFFFFF;

    /** Text color of a normal option. Default is soft white. */
    public Integer textColor = 0xFFE6EDF3;

    /** Text color of a hovered option. Default is white. */
    public Integer textHoverColor = 0xFFFFFFFF;

    /** Text color of the selected option. Default is light sky blue. */
    public Integer textSelectedColor = 0xFF8CCBFF;

    /** Text color of options while the group is disabled. Default is muted gray. */
    public Integer textDisabledColor = 0xFF7A8694;

    /** Whether option labels are drawn with a drop shadow. Enabled by default. */
    public boolean textShadow = true;

    /** Optional border color around the whole group, or {@code null} for no border. */
    public Integer borderColor;

    /** Border thickness of the group in pixels. Clamped to {@code 0..16}; default is 1. */
    public int borderThickness = 1;

    /** Color of the scrollbar thumb. Default is a soft blue-gray. */
    public Integer scrollbarColor = 0xCC8FA6BF;

    /** Color of the scrollbar track. Default is a translucent dark slate. */
    public Integer scrollbarTrackColor = 0x44101820;

    /** Width of the scrollbar in pixels. Clamped to {@code 1..16}; default is 4. */
    public int scrollbarWidth = 4;

    /**
     * Create a new empty radio group component with the default selection
     * index {@code 0}. Usually created through the {@code ui.radioGroup(...)}
     * builder method rather than directly.
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
     * }</pre>
     */
    public UIRadioGroupComponent()
    {
        super();
    }

    /**
     * Replace the options displayed by this radio group with the given values
     * and mark the {@code "Options"} property as changed.
     *
     * <p>Passing {@code null} instead of the array clears the options. Null
     * entries are stored as empty strings. The selected index is not modified
     * by this method; it is clamped when the component is rendered, populated
     * or serialized, so the previously selected option stays selected when it
     * still exists.</p>
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low").id("quality");
     *
     * quality.options("Low", "Medium", "High");
     * quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
     * }</pre>
     *
     * @param values option labels in display order
     * @return this component for chaining
     */
    public UIRadioGroupComponent options(String... values)
    {
        return this.options(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the options displayed by this radio group with the contents of
     * the given list and mark the {@code "Options"} property as changed.
     *
     * <p>List elements are converted to strings; {@code null} entries become
     * empty strings. Passing {@code null} clears the options. The selected
     * index is not modified by this method; it is clamped when the component
     * is rendered, populated or serialized.</p>
     *
     * <pre>{@code
     * var values = ["Low", "Medium", "High"];
     * var quality = ui.radioGroup("Low").id("quality");
     *
     * quality.options(values).selected("Medium");
     * quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
     * }</pre>
     *
     * @param values list of option labels in display order
     * @return this component for chaining
     */
    public UIRadioGroupComponent options(List<String> values)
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
     * Get the live list of option labels displayed by this radio group.
     * Modifying the returned list directly does not notify the client;
     * prefer {@link #options(String...)} or {@link #options(List)} when
     * updating the group through the UI context.
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality");
     *
     * c.send("Options: " + quality.getOptions().join(", "));
     * }</pre>
     *
     * @return mutable list of option labels
     */
    public List<String> getOptions()
    {
        return this.options;
    }

    /**
     * Set the zero-based index of the selected option and mark the
     * {@code "Selected"} property as changed.
     *
     * <p>Negative values mean "no selection" and are kept as {@code -1}.
     * Values beyond the last option are clamped to the last option while
     * rendering, populating data and serializing. Clicking an option on the
     * client updates the selection and calls the handler script.</p>
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality");
     *
     * quality.selected(2);
     * quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
     * }</pre>
     *
     * @param selected zero-based selected index, or a negative value for none
     * @return this component for chaining
     */
    public UIRadioGroupComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = Math.max(-1, selected);

        return this;
    }

    /**
     * Select the option whose label matches the given string exactly and mark
     * the {@code "Selected"} property as changed.
     *
     * <p>The comparison uses the raw option labels in {@link #options},
     * including any formatting codes, and matches the first occurrence. When
     * no option matches (or when the value is {@code null} and there is no
     * empty option), the selection is cleared ({@link #selected} becomes
     * {@code -1}).</p>
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality");
     *
     * quality.selected("High");
     * quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
     * }</pre>
     *
     * @param value option label to select
     * @return this component for chaining
     */
    public UIRadioGroupComponent selected(String value)
    {
        this.change("Selected");

        int index = this.options.indexOf(value == null ? "" : value);

        this.selected = index < 0 ? -1 : index;

        return this;
    }

    /**
     * Get the effective zero-based index of the selected option, or
     * {@code -1} when no option is selected or the options list is empty.
     * Out-of-range positive indices are clamped to the last option.
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected("Medium");
     *
     * c.send("Selected index: " + quality.getSelected());
     * }</pre>
     *
     * @return effective selected index, or {@code -1} when nothing is selected
     */
    public int getSelected()
    {
        return this.normalizeSelected(this.selected);
    }

    /**
     * Get the label of the currently selected option, or an empty string when
     * no option is selected or the options list is empty.
     *
     * <pre>{@code
     * var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
     *
     * c.send("Selected option: " + quality.getSelectedOption());
     * }</pre>
     *
     * @return selected option label, or an empty string
     */
    public String getSelectedOption()
    {
        int index = this.normalizeSelected(this.selected);

        if (index < 0)
        {
            return "";
        }

        String option = this.options.get(index);

        return option == null ? "" : option;
    }

    /**
     * Set whether options flow left to right (wrapping onto new rows when they
     * do not fit the group's width) instead of stacking vertically, and mark
     * the {@code "Horizontal"} property as changed.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").horizontal(true);
     * }</pre>
     *
     * @param horizontal true for horizontal flowing options, false for a vertical list
     * @return this component for chaining
     */
    public UIRadioGroupComponent horizontal(boolean horizontal)
    {
        this.change("Horizontal");

        this.horizontal = horizontal;

        return this;
    }

    /**
     * Set the gap between options in pixels and mark the {@code "Gap"}
     * property as changed. In horizontal mode the same gap is used between
     * wrapped rows. Values are clamped to {@code 0..32}; the default is
     * 2 pixels.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").gap(4);
     * }</pre>
     *
     * @param gap gap between options in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIRadioGroupComponent gap(int gap)
    {
        this.change("Gap");

        this.gap = clamp(gap, 0, 32);

        return this;
    }

    /**
     * Set the inner padding of the group in pixels and mark the
     * {@code "Padding"} property as changed. Padding is applied on every side
     * between the element edge and the options. Values are clamped to
     * {@code 0..32}; the default is 4 pixels.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").padding(8);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIRadioGroupComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = clamp(padding, 0, 32);

        return this;
    }

    /**
     * Set the corner radius used for the group background, border and option
     * rows in pixels and mark the {@code "Radius"} property as changed. Values
     * are clamped to {@code 0..32}. When set to {@code 0} (the default) the
     * option rows use their default small rounded corners and the outer border
     * stays square. Radio circles always stay round.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").background(0xCC101820).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIRadioGroupComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the diameter of the radio circle in pixels and mark the
     * {@code "RadioSize"} property as changed. The option row height adapts
     * to the circle size. Values are clamped to {@code 8..24}; the default is
     * 12 pixels.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioSize(16);
     * }</pre>
     *
     * @param size radio circle diameter in pixels, clamped to {@code 8..24}
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioSize(int size)
    {
        this.change("RadioSize");

        this.radioSize = clamp(size, 8, 24);

        return this;
    }

    /**
     * Set a translucent dark background behind the whole group. Equivalent to
     * {@code background(0x88000000)} (see {@link ColorUtils#HALF_BLACK}).
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").background();
     * }</pre>
     *
     * @return this component for chaining
     */
    public UIRadioGroupComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set the background color of the whole group as an ARGB or RGB hex
     * integer. The color is only painted when set; by default the group has
     * no outer background.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").background(0xCC101820);
     * }</pre>
     *
     * @param color group background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color of the option row under the pointer and mark
     * the {@code "HoverBackground"} property as changed. The default is a
     * subtle translucent white tint ({@code 0x22FFFFFF}).
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").hoverBackground(0x334455);
     * }</pre>
     *
     * @param color hovered option row background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color of the whole group while the component is
     * disabled through {@code enabled(false)} and mark the
     * {@code "DisabledBackground"} property as changed. When not set, the
     * regular background is used.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").background(0xCC101820).disabledBackground(0x88101820);
     * }</pre>
     *
     * @param color group background color while disabled
     * @return this component for chaining
     */
    public UIRadioGroupComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the background color of a normal option row as an ARGB or RGB hex
     * integer and mark the {@code "OptionBackground"} property as changed.
     * Not painted by default.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").optionBackground(0x33101820);
     * }</pre>
     *
     * @param color normal option row background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent optionBackground(int color)
    {
        this.change("OptionBackground");

        this.optionBackground = color;

        return this;
    }

    /**
     * Set the background color of the selected option row. The default is a
     * subtle translucent blue tint ({@code 0x262E7DD1}).
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").optionSelectedBackground(0x333A7DD1);
     * }</pre>
     *
     * @param color selected option row background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent optionSelectedBackground(int color)
    {
        this.change("OptionSelectedBackground");

        this.optionSelectedBackground = color;

        return this;
    }

    /**
     * Set the background color of option rows while the group is disabled.
     * When not set, {@link #optionBackground} is used instead.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").optionDisabledBackground(0x22101820);
     * }</pre>
     *
     * @param color disabled option row background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent optionDisabledBackground(int color)
    {
        this.change("OptionDisabledBackground");

        this.optionDisabledBackground = color;

        return this;
    }

    /**
     * Set the normal, hovered, selected and disabled option row background
     * colors at once.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High")
     *     .optionColors(0x33101820, 0x33FFFFFF, 0x262E7DD1, 0x22101820);
     * }</pre>
     *
     * @param normal normal option row background color
     * @param hover hovered option row background color
     * @param selected selected option row background color
     * @param disabled disabled option row background color
     * @return this component for chaining
     */
    public UIRadioGroupComponent optionColors(int normal, int hover, int selected, int disabled)
    {
        this.change("OptionBackground", "HoverBackground", "OptionSelectedBackground", "OptionDisabledBackground");

        this.optionBackground = normal;
        this.hoverBackground = hover;
        this.optionSelectedBackground = selected;
        this.optionDisabledBackground = disabled;

        return this;
    }

    /**
     * Set the fill colors of the radio circles for all four states at once and
     * mark the corresponding properties as changed.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioColors(0xFF131C26, 0xFF1D2C3C, 0xFF12161B, 0xFF1F5FA8);
     * }</pre>
     *
     * @param normal fill color of a normal radio circle
     * @param hover fill color of a hovered radio circle
     * @param disabled fill color of a radio circle while disabled
     * @param selected fill color of a selected radio circle
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioColors(int normal, int hover, int disabled, int selected)
    {
        this.change("RadioColor", "RadioHoverColor", "RadioDisabledColor", "RadioSelectedColor");

        this.radioColor = normal;
        this.radioHoverColor = hover;
        this.radioDisabledColor = disabled;
        this.radioSelectedColor = selected;

        return this;
    }

    /**
     * Set the fill color of a normal radio circle and mark the
     * {@code "RadioColor"} property as changed. The default is
     * {@code 0xFF131C26}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioColor(0xFF131C26);
     * }</pre>
     *
     * @param color normal radio circle fill color
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioColor(int color)
    {
        this.change("RadioColor");

        this.radioColor = color;

        return this;
    }

    /**
     * Set the fill color of a hovered radio circle and mark the
     * {@code "RadioHoverColor"} property as changed. The default is
     * {@code 0xFF1D2C3C}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioHoverColor(0xFF1D2C3C);
     * }</pre>
     *
     * @param color hovered radio circle fill color
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioHoverColor(int color)
    {
        this.change("RadioHoverColor");

        this.radioHoverColor = color;

        return this;
    }

    /**
     * Set the fill color of radio circles while the group is disabled and mark
     * the {@code "RadioDisabledColor"} property as changed. The default is
     * {@code 0xFF12161B}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioDisabledColor(0xFF12161B);
     * }</pre>
     *
     * @param color disabled radio circle fill color
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioDisabledColor(int color)
    {
        this.change("RadioDisabledColor");

        this.radioDisabledColor = color;

        return this;
    }

    /**
     * Set the fill color of a selected radio circle and mark the
     * {@code "RadioSelectedColor"} property as changed. The default is
     * {@code 0xFF1F5FA8}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").radioSelectedColor(0xFF1F5FA8);
     * }</pre>
     *
     * @param color selected radio circle fill color
     * @return this component for chaining
     */
    public UIRadioGroupComponent radioSelectedColor(int color)
    {
        this.change("RadioSelectedColor");

        this.radioSelectedColor = color;

        return this;
    }

    /**
     * Set the color of the circular ring around normal and hovered radio
     * circles and mark the {@code "CircleColor"} property as changed. Disabled
     * radio circles also use this ring color. The default is
     * {@code 0xFF6B7C8F}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").circleColor(0xFF6B7C8F);
     * }</pre>
     *
     * @param color radio circle ring color
     * @return this component for chaining
     */
    public UIRadioGroupComponent circleColor(int color)
    {
        this.change("CircleColor");

        this.circleColor = color;

        return this;
    }

    /**
     * Set the accent color of a selected radio button and mark the
     * {@code "SelectedColor"} property as changed. This color is used for the
     * ring of the selected radio circle. The default is {@code 0xFF6CC0FF}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").selectedColor(0xFF6CC0FF);
     * }</pre>
     *
     * @param color selected radio circle ring color
     * @return this component for chaining
     */
    public UIRadioGroupComponent selectedColor(int color)
    {
        this.change("SelectedColor");

        this.selectedColor = color;

        return this;
    }

    /**
     * Set the color of the inner dot drawn inside a selected radio circle and
     * mark the {@code "CheckColor"} property as changed. The default is white
     * ({@code 0xFFFFFFFF}).
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").checkColor(0xFFFFFFFF);
     * }</pre>
     *
     * @param color selected radio inner dot color
     * @return this component for chaining
     */
    public UIRadioGroupComponent checkColor(int color)
    {
        this.change("CheckColor");

        this.checkColor = color;

        return this;
    }

    /**
     * Set the text color of a normal option and mark the {@code "TextColor"}
     * property as changed. The default is {@code 0xFFE6EDF3}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").textColor(0xFFE6EDF3);
     * }</pre>
     *
     * @param color normal option text color
     * @return this component for chaining
     */
    public UIRadioGroupComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the text color of a hovered option and mark the
     * {@code "TextHoverColor"} property as changed. The default is white
     * ({@code 0xFFFFFFFF}).
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").textHoverColor(0xFFFFFFFF);
     * }</pre>
     *
     * @param color hovered option text color
     * @return this component for chaining
     */
    public UIRadioGroupComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");

        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the text color of the selected option and mark the
     * {@code "TextSelectedColor"} property as changed. The default is
     * {@code 0xFF8CCBFF}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").textSelectedColor(0xFF8CCBFF);
     * }</pre>
     *
     * @param color selected option text color
     * @return this component for chaining
     */
    public UIRadioGroupComponent textSelectedColor(int color)
    {
        this.change("TextSelectedColor");

        this.textSelectedColor = color;

        return this;
    }

    /**
     * Set the text color of options while the group is disabled and mark the
     * {@code "TextDisabledColor"} property as changed. The default is
     * {@code 0xFF7A8694}.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").textDisabledColor(0xFF7A8694);
     * }</pre>
     *
     * @param color disabled option text color
     * @return this component for chaining
     */
    public UIRadioGroupComponent textDisabledColor(int color)
    {
        this.change("TextDisabledColor");

        this.textDisabledColor = color;

        return this;
    }

    /**
     * Set the normal, hovered, selected and disabled option text colors at
     * once and mark the corresponding properties as changed.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High")
     *     .textColors(0xFFE6EDF3, 0xFFFFFFFF, 0xFF8CCBFF, 0xFF7A8694);
     * }</pre>
     *
     * @param normal normal option text color
     * @param hover hovered option text color
     * @param selected selected option text color
     * @param disabled disabled option text color
     * @return this component for chaining
     */
    public UIRadioGroupComponent textColors(int normal, int hover, int selected, int disabled)
    {
        this.change("TextColor", "TextHoverColor", "TextSelectedColor", "TextDisabledColor");

        this.textColor = normal;
        this.textHoverColor = hover;
        this.textSelectedColor = selected;
        this.textDisabledColor = disabled;

        return this;
    }

    /**
     * Enable or disable the drop shadow behind option labels and mark the
     * {@code "TextShadow"} property as changed. Enabled by default; set to
     * {@code false} for flat text.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").textShadow(false);
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component for chaining
     */
    public UIRadioGroupComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the color of the border drawn around the whole radio group as an
     * ARGB or RGB hex integer. No outer border is drawn unless this color is
     * set and {@link #borderThickness(int)} is greater than zero.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").borderColor(0xFF3A4A5C).borderThickness(1);
     * }</pre>
     *
     * @param color border color of the group
     * @return this component for chaining
     */
    public UIRadioGroupComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the border around the whole radio group in pixels
     * and mark the {@code "BorderThickness"} property as changed. Values are
     * clamped to {@code 0..16}; {@code 0} disables the border even when a
     * border color is set. The default is 1 pixel.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").borderColor(0xFF3A4A5C).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to {@code 0..16}
     * @return this component for chaining
     */
    public UIRadioGroupComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = clamp(thickness, 0, 16);

        return this;
    }

    /**
     * Set the color of the scrollbar thumb. The scrollbar is only shown when
     * the laid out options overflow the component's height.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").scrollbarColor(0xCC8FA6BF);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this component for chaining
     */
    public UIRadioGroupComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");

        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the color of the scrollbar track. The track is only shown when the
     * laid out options overflow the component's height.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").scrollbarTrackColor(0x44101820);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this component for chaining
     */
    public UIRadioGroupComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");

        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both the scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").scrollbarColors(0x44101820, 0xCC8FA6BF);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this component for chaining
     */
    public UIRadioGroupComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");

        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the width of the scrollbar in pixels and mark the
     * {@code "ScrollbarWidth"} property as changed. Values are clamped to
     * {@code 1..16}; values below one fall back to the default width of 4
     * pixels.
     *
     * <pre>{@code
     * ui.radioGroup("Low", "Medium", "High").scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component for chaining
     */
    public UIRadioGroupComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");

        this.scrollbarWidth = width <= 0 ? 0 : clamp(width, 1, 16);

        return this;
    }

    /**
     * Create the underlying client-side radio group GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's options, selection,
     * layout and style fields. Its click callback updates {@link #selected}
     * on this component and, when the component has a non-empty ID, writes
     * the selected option string under {@code id} and the selected index under
     * {@code id + ".index"} into {@code context.data} before marking the
     * component as dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
     *
     *     quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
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
        GuiRadioGroupElement element = new GuiRadioGroupElement(mc);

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
     * Apply a changed property to the underlying client-side radio group
     * element.
     *
     * <p>When the changed key is one of this component's properties
     * ({@code "Options"}, {@code "Selected"}, {@code "Horizontal"},
     * {@code "Gap"}, {@code "Padding"}, {@code "Radius"},
     * {@code "RadioSize"}, {@code "Background"}, {@code "HoverBackground"},
     * {@code "DisabledBackground"}, {@code "OptionBackground"},
     * {@code "OptionSelectedBackground"}, {@code "OptionDisabledBackground"},
     * {@code "RadioColor"}, {@code "RadioHoverColor"},
     * {@code "RadioDisabledColor"}, {@code "RadioSelectedColor"},
     * {@code "CircleColor"}, {@code "SelectedColor"}, {@code "CheckColor"},
     * {@code "TextColor"}, {@code "TextHoverColor"},
     * {@code "TextSelectedColor"}, {@code "TextDisabledColor"},
     * {@code "TextShadow"}, {@code "BorderColor"}, {@code "BorderThickness"},
     * {@code "ScrollbarColor"}, {@code "ScrollbarTrackColor"} or
     * {@code "ScrollbarWidth"}) all style and data fields are re-applied from
     * this component to the element. All other properties are delegated to
     * the base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var quality = ui.radioGroup("Low", "Medium", "High").id("quality");
     *
     *     quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "quality")
     *     {
     *         context.get("quality").options("Fast", "Balanced", "Fancy").selected(1);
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

        if (element instanceof GuiRadioGroupElement radio && isCustomProperty(key))
        {
            this.applyTo(radio);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial selection
     * data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, the selected option string is written under {@code id} and
     * its zero-based index under {@code id + ".index"}. When no option is
     * selected (or the options list is empty), an empty string and
     * {@code -1} are written instead.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var quality = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
     *     var tag = mappet.createCompound();
     *
     *     quality.populateData(tag.getNbtCompound());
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
     * Serialize this radio group component and all of its settings into the
     * given NBT compound.
     *
     * <p>In addition to the base component properties, the following keys are
     * written: {@code "Options"} (list of strings), {@code "Selected"},
     * {@code "Horizontal"}, {@code "Gap"}, {@code "Padding"},
     * {@code "Radius"}, {@code "RadioSize"}, {@code "TextShadow"},
     * {@code "BorderThickness"} and {@code "ScrollbarWidth"}. Optional keys {@code "Background"},
     * {@code "HoverBackground"}, {@code "DisabledBackground"},
     * {@code "OptionBackground"}, {@code "OptionSelectedBackground"},
     * {@code "OptionDisabledBackground"}, {@code "RadioColor"},
     * {@code "RadioHoverColor"}, {@code "RadioDisabledColor"},
     * {@code "RadioSelectedColor"}, {@code "CircleColor"},
     * {@code "SelectedColor"}, {@code "CheckColor"}, {@code "TextColor"},
     * {@code "TextHoverColor"}, {@code "TextSelectedColor"},
     * {@code "TextDisabledColor"}, {@code "BorderColor"},
     * {@code "ScrollbarColor"} and {@code "ScrollbarTrackColor"} are written
     * only when their field is not {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var quality = ui.radioGroup("Low", "Medium", "High").id("quality")
     *         .selected(1).horizontal(true).gap(6).padding(8).radioSize(14);
     *     var tag = mappet.createCompound();
     *
     *     quality.serializeNBT(tag.getNbtCompound());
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
        tag.putBoolean("Horizontal", this.horizontal);
        tag.putInt("Gap", this.gap);
        tag.putInt("Padding", this.padding);
        tag.putInt("Radius", this.radius);
        tag.putInt("RadioSize", this.radioSize);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("ScrollbarWidth", this.scrollbarWidth);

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
        if (this.optionBackground != null)
        {
            tag.putInt("OptionBackground", this.optionBackground);
        }
        if (this.optionSelectedBackground != null)
        {
            tag.putInt("OptionSelectedBackground", this.optionSelectedBackground);
        }
        if (this.optionDisabledBackground != null)
        {
            tag.putInt("OptionDisabledBackground", this.optionDisabledBackground);
        }
        if (this.radioColor != null)
        {
            tag.putInt("RadioColor", this.radioColor);
        }
        if (this.radioHoverColor != null)
        {
            tag.putInt("RadioHoverColor", this.radioHoverColor);
        }
        if (this.radioDisabledColor != null)
        {
            tag.putInt("RadioDisabledColor", this.radioDisabledColor);
        }
        if (this.radioSelectedColor != null)
        {
            tag.putInt("RadioSelectedColor", this.radioSelectedColor);
        }
        if (this.circleColor != null)
        {
            tag.putInt("CircleColor", this.circleColor);
        }
        if (this.selectedColor != null)
        {
            tag.putInt("SelectedColor", this.selectedColor);
        }
        if (this.checkColor != null)
        {
            tag.putInt("CheckColor", this.checkColor);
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
        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }
    }

    /**
     * Deserialize this radio group component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <p>{@code "Options"} is read as a list of strings, {@code "Selected"} as
     * an integer (negative values mean no selection). Numeric style fields are
     * clamped to their valid ranges. Optional color keys are applied only when
     * present. After reading, the selected index is normalized against the
     * options list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var quality = ui.radioGroup().id("quality");
     *     var tag = mappet.createCompound();
     *     var options = tag.getOrCreateList("Options");
     *
     *     options.addString("Low");
     *     options.addString("Medium");
     *     options.addString("High");
     *     tag.setInt("Selected", 2);
     *     tag.setBoolean("Horizontal", true);
     *
     *     quality.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded options: " + quality.getOptions().join(", "));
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
        if (tag.contains("Horizontal"))
        {
            this.horizontal = tag.getBoolean("Horizontal");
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
        if (tag.contains("RadioSize"))
        {
            this.radioSize = clamp(tag.getInt("RadioSize"), 8, 24);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = clamp(tag.getInt("BorderThickness"), 0, 16);
        }
        if (tag.contains("ScrollbarWidth"))
        {
            int width = tag.getInt("ScrollbarWidth");

            this.scrollbarWidth = width <= 0 ? 0 : clamp(width, 1, 16);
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
        if (tag.contains("OptionBackground"))
        {
            this.optionBackground = tag.getInt("OptionBackground");
        }
        if (tag.contains("OptionSelectedBackground"))
        {
            this.optionSelectedBackground = tag.getInt("OptionSelectedBackground");
        }
        if (tag.contains("OptionDisabledBackground"))
        {
            this.optionDisabledBackground = tag.getInt("OptionDisabledBackground");
        }
        if (tag.contains("RadioColor"))
        {
            this.radioColor = tag.getInt("RadioColor");
        }
        if (tag.contains("RadioHoverColor"))
        {
            this.radioHoverColor = tag.getInt("RadioHoverColor");
        }
        if (tag.contains("RadioDisabledColor"))
        {
            this.radioDisabledColor = tag.getInt("RadioDisabledColor");
        }
        if (tag.contains("RadioSelectedColor"))
        {
            this.radioSelectedColor = tag.getInt("RadioSelectedColor");
        }
        if (tag.contains("CircleColor"))
        {
            this.circleColor = tag.getInt("CircleColor");
        }
        if (tag.contains("SelectedColor"))
        {
            this.selectedColor = tag.getInt("SelectedColor");
        }
        if (tag.contains("CheckColor"))
        {
            this.checkColor = tag.getInt("CheckColor");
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
        if (tag.contains("ScrollbarColor"))
        {
            this.scrollbarColor = tag.getInt("ScrollbarColor");
        }
        if (tag.contains("ScrollbarTrackColor"))
        {
            this.scrollbarTrackColor = tag.getInt("ScrollbarTrackColor");
        }

        if (tag.contains("Options") || tag.contains("Selected"))
        {
            this.selected = this.normalizeSelected(this.selected);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiRadioGroupElement radio)
    {
        radio.options.clear();
        radio.options.addAll(this.options);
        radio.selected = this.normalizeSelected(this.selected);
        radio.horizontal = this.horizontal;
        radio.gap = clamp(this.gap, 0, 32);
        radio.padding = clamp(this.padding, 0, 32);
        radio.radius = clamp(this.radius, 0, 32);
        radio.radioSize = clamp(this.radioSize, 8, 24);
        radio.background = this.background;
        radio.hoverBackground = this.hoverBackground;
        radio.disabledBackground = this.disabledBackground;
        radio.optionBackground = this.optionBackground;
        radio.optionSelectedBackground = this.optionSelectedBackground;
        radio.optionDisabledBackground = this.optionDisabledBackground;
        radio.radioColor = this.radioColor;
        radio.radioHoverColor = this.radioHoverColor;
        radio.radioDisabledColor = this.radioDisabledColor;
        radio.radioSelectedColor = this.radioSelectedColor;
        radio.circleColor = this.circleColor;
        radio.selectedColor = this.selectedColor;
        radio.checkColor = this.checkColor;
        radio.textColor = this.textColor;
        radio.textHoverColor = this.textHoverColor;
        radio.textSelectedColor = this.textSelectedColor;
        radio.textDisabledColor = this.textDisabledColor;
        radio.textShadow = this.textShadow;
        radio.borderColor = this.borderColor;
        radio.borderThickness = clamp(this.borderThickness, 0, 16);
        radio.scrollbarColor = this.scrollbarColor;
        radio.scrollbarTrackColor = this.scrollbarTrackColor;
        radio.scrollbarWidth = this.scrollbarWidth <= 0 ? 0 : clamp(this.scrollbarWidth, 1, 16);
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
            case "Horizontal":
            case "Gap":
            case "Padding":
            case "Radius":
            case "RadioSize":
            case "Background":
            case "HoverBackground":
            case "DisabledBackground":
            case "OptionBackground":
            case "OptionSelectedBackground":
            case "OptionDisabledBackground":
            case "RadioColor":
            case "RadioHoverColor":
            case "RadioDisabledColor":
            case "RadioSelectedColor":
            case "CircleColor":
            case "SelectedColor":
            case "CheckColor":
            case "TextColor":
            case "TextHoverColor":
            case "TextSelectedColor":
            case "TextDisabledColor":
            case "TextShadow":
            case "BorderColor":
            case "BorderThickness":
            case "ScrollbarColor":
            case "ScrollbarTrackColor":
            case "ScrollbarWidth":
                return true;
            default:
                return false;
        }
    }
}
