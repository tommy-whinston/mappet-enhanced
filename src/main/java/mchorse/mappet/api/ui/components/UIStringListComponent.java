package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.utils.ColorUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * String list UI component.
 *
 * <p>This component allows users to pick a string out of a list of strings
 * that you provided.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the selected string that picked in the list.</p>
 *
 * <p>The list can be extensively styled with row backgrounds, text colors for
 * every state (normal, hovered, selected and disabled), borders, padding and
 * a custom scrollbar.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#stringList(List)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var s = c.getSubject();
 *        var ui = mappet.createUI(c, "handler").background();
 *        var strings = ui.stringList(["Apple", "Orange", "Pineapple", "Avocado"]).id("strings").tooltip("Pick a fruit...");
 *        var label = ui.label("...").id("fruit").visible(false);
 *
 *        strings.background(0x88000000).rxy(0.5, 0.5).wh(100, 240).anchor(0.5);
 *        label.rx(0.5).ry(0.5, -160).anchor(0.5, 0.5);
 *        label.background(0x88000000).labelAnchor(0.5, 0.5);
 *        s.openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "strings")
 *        {
 *            uiContext.get("fruit").label(data.getString("strings")).visible(true);
 *        }
 *    }
 * }</pre>
 */
public class UIStringListComponent extends UIComponent
{
    public List<String> values = new ArrayList<String>();
    public Integer selected;
    public Integer background;

    /** Normal row background color in ARGB format. */
    public Integer rowColor;
    /** Hovered row background color in ARGB format. */
    public Integer rowHoverColor;
    /** Selected row background color in ARGB format. */
    public Integer rowSelectedColor;
    /** Disabled row background color in ARGB format. */
    public Integer rowDisabledColor;

    /** Normal row text color in RGB/ARGB format. */
    public Integer textColor;
    /** Hovered row text color in RGB/ARGB format. */
    public Integer textHoverColor;
    /** Selected row text color in RGB/ARGB format. */
    public Integer textSelectedColor;
    /** Disabled row text color in RGB/ARGB format. */
    public Integer textDisabledColor;

    /** Whether row labels are drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Custom row height in pixels, or {@code 0} for the default {@code 20}. */
    public int rowHeight;

    /** Normal border color around the list. */
    public Integer borderColor;
    /** Border color around the list on hover. */
    public Integer hoverBorderColor;
    /** Border color around the list when disabled. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels applied to the list and row backgrounds and borders, {@code 0} draws sharp corners. */
    public int radius = 0;

    /** Horizontal text padding inside each row in pixels. */
    public int padding = 4;

    /** Scrollbar thumb color (track and thumb fall back to McLib defaults when both are unset). */
    public Integer scrollbarColor;
    /** Scrollbar track color. */
    public Integer scrollbarTrackColor;
    /** Custom scrollbar width in pixels, or {@code 0} for McLib's configured width. */
    public int scrollbarWidth;

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Replace values in strings
     *    uiContext.get("strings").values("Tomato", "Cucumber", "Pepper", "Cabbage");
     * }</pre>
     */
    public UIStringListComponent values(String... values)
    {
        List<String> next = Arrays.asList(values);

        if (!this.values.equals(next))
        {
            this.change("Values");
            this.values.clear();
            this.values.addAll(next);
        }

        return this;
    }

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    var vegetables = ["Tomato", "Cucumber", "Pepper", "Cabbage"];
     *
     *    // Replace values in strings
     *    uiContext.get("strings").values(vegetables);
     * }</pre>
     */
    public UIStringListComponent values(List<String> values)
    {
        if (!this.values.equals(values))
        {
            this.change("Values");
            this.values.clear();
            this.values.addAll(values);
        }

        return this;
    }

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    var vegetables = ["Tomato", "Cucumber", "Pepper", "Cabbage"];
     *
     *    // Replace values in strings
     *    uiContext.get("strings").setValues(vegetables);
     * }</pre>
     */
    public UIStringListComponent setValues(List<String> values)
    {
        return this.values(values);
    }

    /**
     * Returns values of this string list.
     *
     * <pre>{@code
     *    var values = uiContext.get("strings").getValues();
     *
     *    for (var i in values)
     *    {
     *        c.send(values[i]);
     *    }
     * }</pre>
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the currently selected element.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set first string in the list to be selected
     *    uiContext.get("strings").selected(0);
     * }</pre>
     */
    public UIStringListComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set component's solid color background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set half transparent black background
     *    uiContext.get("strings").background();
     * }</pre>
     */
    public UIStringListComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set component's solid color background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set half transparent toxic green background
     *    uiContext.get("strings").background(0x8800ff00);
     * }</pre>
     */
    public UIStringListComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Set the normal (unhovered, unselected) row background color in ARGB
     * format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowColor(0x33222222);
     * }</pre>
     *
     * @param color row background color
     * @return this component
     */
    public UIStringListComponent rowColor(int color)
    {
        this.change("RowColor");
        this.rowColor = color;

        return this;
    }

    /**
     * Set the hovered row background color in ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowHoverColor(0x55334455);
     * }</pre>
     *
     * @param color hovered row background color
     * @return this component
     */
    public UIStringListComponent rowHoverColor(int color)
    {
        this.change("RowHoverColor");
        this.rowHoverColor = color;

        return this;
    }

    /**
     * Set the selected row background color in ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowSelectedColor(0xaa3fa34d);
     * }</pre>
     *
     * @param color selected row background color
     * @return this component
     */
    public UIStringListComponent rowSelectedColor(int color)
    {
        this.change("RowSelectedColor");
        this.rowSelectedColor = color;

        return this;
    }

    /**
     * Set the row background color used while this list is disabled.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowDisabledColor(0x33111111).enabled(false);
     * }</pre>
     *
     * @param color disabled row background color
     * @return this component
     */
    public UIStringListComponent rowDisabledColor(int color)
    {
        this.change("RowDisabledColor");
        this.rowDisabledColor = color;

        return this;
    }

    /**
     * Set normal, hover and selected row background colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowColors(0x33222222, 0x55334455, 0xaa3fa34d);
     * }</pre>
     *
     * @param normal normal row background color
     * @param hover hovered row background color
     * @param selected selected row background color
     * @return this component
     */
    public UIStringListComponent rowColors(int normal, int hover, int selected)
    {
        this.change("RowColor", "RowHoverColor", "RowSelectedColor");
        this.rowColor = normal;
        this.rowHoverColor = hover;
        this.rowSelectedColor = selected;

        return this;
    }

    /**
     * Set normal, hover, selected and disabled row background colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowColors(0x33222222, 0x55334455, 0xaa3fa34d, 0x33111111);
     * }</pre>
     *
     * @param normal normal row background color
     * @param hover hovered row background color
     * @param selected selected row background color
     * @param disabled disabled row background color
     * @return this component
     */
    public UIStringListComponent rowColors(int normal, int hover, int selected, int disabled)
    {
        this.rowColors(normal, hover, selected);
        this.change("RowDisabledColor");
        this.rowDisabledColor = disabled;

        return this;
    }

    /**
     * Set the normal row text color in RGB/ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textColor(0xffffff);
     * }</pre>
     *
     * @param color normal text color
     * @return this component
     */
    public UIStringListComponent textColor(int color)
    {
        this.change("TextColor");
        this.textColor = color;

        return this;
    }

    /**
     * Set the hovered row text color in RGB/ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textHoverColor(0xffdd88);
     * }</pre>
     *
     * @param color hovered text color
     * @return this component
     */
    public UIStringListComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");
        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the selected row text color in RGB/ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textSelectedColor(0xffffaa);
     * }</pre>
     *
     * @param color selected text color
     * @return this component
     */
    public UIStringListComponent textSelectedColor(int color)
    {
        this.change("TextSelectedColor");
        this.textSelectedColor = color;

        return this;
    }

    /**
     * Set the row text color used while this list is disabled.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textDisabledColor(0x888888).enabled(false);
     * }</pre>
     *
     * @param color disabled text color
     * @return this component
     */
    public UIStringListComponent textDisabledColor(int color)
    {
        this.change("TextDisabledColor");
        this.textDisabledColor = color;

        return this;
    }

    /**
     * Set normal, hover and selected row text colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textColors(0xffffff, 0xffdd88, 0xffffaa);
     * }</pre>
     *
     * @param normal normal text color
     * @param hover hovered text color
     * @param selected selected text color
     * @return this component
     */
    public UIStringListComponent textColors(int normal, int hover, int selected)
    {
        this.change("TextColor", "TextHoverColor", "TextSelectedColor");
        this.textColor = normal;
        this.textHoverColor = hover;
        this.textSelectedColor = selected;

        return this;
    }

    /**
     * Set normal, hover, selected and disabled row text colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textColors(0xffffff, 0xffdd88, 0xffffaa, 0x888888);
     * }</pre>
     *
     * @param normal normal text color
     * @param hover hovered text color
     * @param selected selected text color
     * @param disabled disabled text color
     * @return this component
     */
    public UIStringListComponent textColors(int normal, int hover, int selected, int disabled)
    {
        this.textColors(normal, hover, selected);
        this.change("TextDisabledColor");
        this.textDisabledColor = disabled;

        return this;
    }

    /**
     * Enable or disable the text shadow behind row labels. Enabled by default.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).textShadow(false);
     * }</pre>
     *
     * @param shadow {@code true} to draw a text shadow
     * @return this component
     */
    public UIStringListComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the height of every row in pixels. Values are clamped to
     * {@code 8..64}; a value of {@code 0} or less restores the default height
     * of {@code 20}.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).rowHeight(24);
     * }</pre>
     *
     * @param height row height in pixels
     * @return this component
     */
    public UIStringListComponent rowHeight(int height)
    {
        this.change("RowHeight");
        this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));

        return this;
    }

    /**
     * Set the normal border color around the list in ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param color normal border color
     * @return this component
     */
    public UIStringListComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color around the list while hovered.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).borderColor(0x555555).hoverBorderColor(0xffffff);
     * }</pre>
     *
     * @param color hover border color
     * @return this component
     */
    public UIStringListComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color around the list while disabled.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).borderColor(0x555555).disabledBorderColor(0x333333);
     * }</pre>
     *
     * @param color disabled border color
     * @return this component
     */
    public UIStringListComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled list border colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).borderColors(0x555555, 0xffffff, 0x333333);
     * }</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIStringListComponent borderColors(int normal, int hover, int disabled)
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
     * ui.stringList(["Apple", "Orange"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIStringListComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels used for the list background, border and
     * row backgrounds. Values are clamped to {@code 0..32}; {@code 0} draws
     * sharp corners.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).background(0x88000000)
     *     .borderColor(0x555555).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIStringListComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the horizontal padding in pixels between the row edge and its label.
     * Default is {@code 4}; values are clamped to {@code 0..64}.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).padding(8);
     * }</pre>
     *
     * @param padding horizontal text padding in pixels
     * @return this component
     */
    public UIStringListComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, Math.min(64, padding));

        return this;
    }

    /**
     * Set the scrollbar thumb color in ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).scrollbarColor(0xffffff);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this component
     */
    public UIStringListComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");
        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the scrollbar track background color in ARGB format.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).scrollbarTrackColor(0x222222);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this component
     */
    public UIStringListComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");
        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).scrollbarColors(0x222222, 0xffffff);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this component
     */
    public UIStringListComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");
        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the scrollbar width in pixels. Values are clamped to {@code 1..16};
     * a value of {@code 0} or less restores McLib's configured scrollbar width.
     *
     * <pre>{@code
     * ui.stringList(["Apple", "Orange"]).scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component
     */
    public UIStringListComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");
        this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (!(element instanceof CustomStringListElement list))
        {
            return;
        }

        if (key.equals("Values"))
        {
            list.clear();
            list.add(this.values);
        }
        else if (key.equals("Selected") && this.selected != null)
        {
            list.setIndex(this.selected);
        }
        else if (key.equals("Background") && this.background != null)
        {
            list.background(this.background);
        }

        if (isCustomProperty(key))
        {
            this.applyTo(list);
        }
    }

    /**
     * Create the underlying client-side string list GUI element for the given Minecraft client and UI context. This is an internal client method called when the UI screen is built, and selection changes are written to the UI context data as the selected string plus its index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.stringList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *     list.rxy(0.5, 0.5).wh(140, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "fruit")
     *     {
     *         c.send("Picked: " + data.getString("fruit"));
     *     }
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        CustomStringListElement element = new CustomStringListElement(mc, null);

        element.callback = (v) ->
        {
            if (!this.id.isEmpty() && !v.isEmpty())
            {
                context.data.putString(this.id, v.get(0));
                context.data.putInt(this.id + ".index", element.getIndex());
                context.dirty(this.id, this.updateDelay);
            }
        };

        element.add(this.values);

        if (this.selected != null)
        {
            element.setIndex(this.selected);
        }

        if (this.background != null)
        {
            element.background(this.background);
        }

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Write the currently selected string and its index into the given NBT compound under the component's ID ({@code id} and {@code id + ".index"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange", "Pineapple"]);
     *     var tag = mappet.createCompound();
     *
     *     list.id("fruit");
     *     list.selected(1);
     *     list.populateData(tag.getNbtCompound());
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
            String value = "";
            int index = 0;

            if (this.selected != null && this.selected >= 0 && this.selected < this.values.size())
            {
                value = this.values.get(this.selected);
                index = this.selected;
            }

            tag.putInt(this.id + ".index", index);
            tag.putString(this.id, value);
        }
    }

    /**
     * Serialize this component's state, including its values, selected index
     * and all row/text/border/scrollbar style properties, into the given NBT
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange"]);
     *     var tag = mappet.createCompound();
     *
     *     list.id("fruit");
     *     list.selected(0);
     *     list.background(0x88000000);
     *     list.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (String value : this.values)
        {
            list.add(NbtString.of(value));
        }

        if (list.size() > 0 || this.changedProperties.contains("Values"))
        {
            tag.put("Values", list);
        }

        if (this.selected != null)
        {
            tag.putInt("Selected", this.selected);
        }

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }

        if (this.rowColor != null)
        {
            tag.putInt("RowColor", this.rowColor);
        }
        if (this.rowHoverColor != null)
        {
            tag.putInt("RowHoverColor", this.rowHoverColor);
        }
        if (this.rowSelectedColor != null)
        {
            tag.putInt("RowSelectedColor", this.rowSelectedColor);
        }
        if (this.rowDisabledColor != null)
        {
            tag.putInt("RowDisabledColor", this.rowDisabledColor);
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

        tag.putBoolean("TextShadow", this.textShadow);
        tag.putInt("RowHeight", this.rowHeight);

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
        tag.putInt("Padding", this.padding);

        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }

        tag.putInt("ScrollbarWidth", this.scrollbarWidth);
    }

    /**
     * Replace this component's values, selected index and all style properties
     * from the given NBT compound when those fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange"]);
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addString("Tomato");
     *     values.addString("Cucumber");
     *     tag.setInt("Selected", 1);
     *     tag.setInt("Background", 0x88000000);
     *
     *     list.id("vegetables");
     *     list.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded values: " + list.getValues());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.values.clear();

        if (tag.contains("Values"))
        {
            NbtList list = tag.getList("Values", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.values.add(list.getString(i));
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = tag.getInt("Selected");
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }

        if (tag.contains("RowColor"))
        {
            this.rowColor = tag.getInt("RowColor");
        }
        if (tag.contains("RowHoverColor"))
        {
            this.rowHoverColor = tag.getInt("RowHoverColor");
        }
        if (tag.contains("RowSelectedColor"))
        {
            this.rowSelectedColor = tag.getInt("RowSelectedColor");
        }
        if (tag.contains("RowDisabledColor"))
        {
            this.rowDisabledColor = tag.getInt("RowDisabledColor");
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
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("RowHeight"))
        {
            int height = tag.getInt("RowHeight");
            this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));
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
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, Math.min(64, tag.getInt("Padding")));
        }
        if (tag.contains("ScrollbarColor"))
        {
            this.scrollbarColor = tag.getInt("ScrollbarColor");
        }
        if (tag.contains("ScrollbarTrackColor"))
        {
            this.scrollbarTrackColor = tag.getInt("ScrollbarTrackColor");
        }
        if (tag.contains("ScrollbarWidth"))
        {
            int width = tag.getInt("ScrollbarWidth");
            this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(CustomStringListElement element)
    {
        int height = getRowHeightValue();

        element.scroll.scrollItemSize = height;
        element.scroll.scrollbarWidth = this.scrollbarWidth > 0 ? this.scrollbarWidth : -1;

        if (this.background != null)
        {
            element.background(this.background);
        }

        element.radius = Math.max(0, Math.min(32, this.radius));

        element.update();
        element.resize();
    }

    @DiscardMethod
    private int getRowHeightValue()
    {
        return this.rowHeight <= 0 ? 20 : Math.max(8, Math.min(64, this.rowHeight));
    }

    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    @DiscardMethod
    private static boolean isCustomProperty(String key)
    {
        switch (key)
        {
            case "Values":
            case "Selected":
            case "Background":
            case "RowColor":
            case "RowHoverColor":
            case "RowSelectedColor":
            case "RowDisabledColor":
            case "TextColor":
            case "TextHoverColor":
            case "TextSelectedColor":
            case "TextDisabledColor":
            case "TextShadow":
            case "RowHeight":
            case "BorderColor":
            case "HoverBorderColor":
            case "DisabledBorderColor":
            case "BorderThickness":
            case "Radius":
            case "Padding":
            case "ScrollbarColor":
            case "ScrollbarTrackColor":
            case "ScrollbarWidth":
                return true;
            default:
                return false;
        }
    }

    @Environment(EnvType.CLIENT)
    private class CustomStringListElement extends GuiStringListElement
    {
        /** Corner radius in pixels applied to the list background, border and row backgrounds. */
        public int radius;
        private GuiContext renderingContext;

        CustomStringListElement(MinecraftClient mc, java.util.function.Consumer<List<String>> callback)
        {
            super(mc, callback);

            StyledScrollArea styled = new StyledScrollArea(20);

            this.scroll = styled;
            this.area = styled;
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;
            boolean roundedBackground = draw != null && this.radius > 0 && this.background;
            boolean savedBackground = this.background;

            if (roundedBackground)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    this.color, this.radius);
                this.background = false;
            }

            this.renderingContext = context;

            try
            {
                super.draw(context);
            }
            finally
            {
                this.background = savedBackground;
                this.renderingContext = null;
            }

            Integer border = GuiUIUtils.stateColor(UIStringListComponent.this.borderColor,
                UIStringListComponent.this.hoverBorderColor, UIStringListComponent.this.disabledBorderColor,
                !this.isEnabled(), this.area.isInside(context));

            if (border != null && draw != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, UIStringListComponent.this.borderThickness), this.radius);
            }
        }

        @Override
        protected String elementToString(String element)
        {
            return element == null ? "" : element;
        }

        @Override
        public void drawListElement(String element, int i, int x, int y, boolean hover, boolean selected)
        {
            boolean customRows = UIStringListComponent.this.rowColor != null
                || UIStringListComponent.this.rowHoverColor != null
                || UIStringListComponent.this.rowSelectedColor != null
                || UIStringListComponent.this.rowDisabledColor != null;
            boolean customText = UIStringListComponent.this.textColor != null
                || UIStringListComponent.this.textHoverColor != null
                || UIStringListComponent.this.textSelectedColor != null
                || UIStringListComponent.this.textDisabledColor != null;
            boolean shadow = UIStringListComponent.this.textShadow;
            int padding = UIStringListComponent.this.padding;

            if (!customRows && !customText && shadow && padding == 4 && this.radius <= 0)
            {
                super.drawListElement(element, i, x, y, hover, selected);
                return;
            }

            boolean disabled = !this.isEnabled();
            int width = this.isHorizontal() ? this.scroll.scrollItemSize : this.scroll.w;
            int height = this.isHorizontal() ? this.scroll.h : this.scroll.scrollItemSize;
            Integer background = this.resolveRowBackground(hover, selected, disabled);

            if (background != null)
            {
                DrawContext draw = this.renderingContext == null ? null : this.renderingContext.drawContext;

                if (this.radius > 0 && draw != null)
                {
                    GuiUIUtils.fillRounded(draw, x, y, x + width, y + height, normalizeColor(background), this.radius);
                }
                else
                {
                    GuiDraw.drawRect(x, y, x + width, y + height, normalizeColor(background));
                }
            }

            String text = this.elementToString(element);
            int color = this.resolveTextColor(hover, selected, disabled);
            int textY = y + this.scroll.scrollItemSize / 2 - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, text, x + padding, textY, normalizeColor(color), shadow);
        }

        private Integer resolveRowBackground(boolean hover, boolean selected, boolean disabled)
        {
            Integer defaultHighlight = selected ? 0x88000000 + McLib.primaryColor.get() : null;

            if (disabled)
            {
                if (UIStringListComponent.this.rowDisabledColor != null)
                {
                    return UIStringListComponent.this.rowDisabledColor;
                }
                if (selected && UIStringListComponent.this.rowSelectedColor != null)
                {
                    return UIStringListComponent.this.rowSelectedColor;
                }
                if (UIStringListComponent.this.rowColor != null)
                {
                    return UIStringListComponent.this.rowColor;
                }

                return defaultHighlight;
            }

            if (selected)
            {
                if (UIStringListComponent.this.rowSelectedColor != null)
                {
                    return UIStringListComponent.this.rowSelectedColor;
                }
                if (UIStringListComponent.this.rowColor != null)
                {
                    return UIStringListComponent.this.rowColor;
                }

                return defaultHighlight;
            }

            if (hover && UIStringListComponent.this.rowHoverColor != null)
            {
                return UIStringListComponent.this.rowHoverColor;
            }

            return UIStringListComponent.this.rowColor;
        }

        private int resolveTextColor(boolean hover, boolean selected, boolean disabled)
        {
            if (disabled && UIStringListComponent.this.textDisabledColor != null)
            {
                return UIStringListComponent.this.textDisabledColor;
            }

            if (selected && UIStringListComponent.this.textSelectedColor != null)
            {
                return UIStringListComponent.this.textSelectedColor;
            }

            if (hover && UIStringListComponent.this.textHoverColor != null)
            {
                return UIStringListComponent.this.textHoverColor;
            }

            if (UIStringListComponent.this.textColor != null)
            {
                return UIStringListComponent.this.textColor;
            }

            return hover ? 0xfffff0 : 0xffffff;
        }
    }

    @Environment(EnvType.CLIENT)
    private class StyledScrollArea extends ScrollArea
    {
        StyledScrollArea(int scrollItemSize)
        {
            super(scrollItemSize);
        }

        @Override
        public void drawScrollbar()
        {
            Integer thumb = UIStringListComponent.this.scrollbarColor;
            Integer track = UIStringListComponent.this.scrollbarTrackColor;

            if (thumb == null && track == null)
            {
                super.drawScrollbar();
                return;
            }

            int side = this.direction.getSide(this);

            if (this.scrollSize <= side)
            {
                return;
            }

            int width = this.getScrollbarWidth();
            int bar = this.getScrollBar(side / 2);
            int x1;
            int y1;
            int x2;
            int y2;

            if (this.direction == ScrollDirection.VERTICAL)
            {
                x1 = this.opposite ? this.x : this.ex() - width;
                x2 = x1 + width;
                y1 = this.y + (int) ((float) this.scroll / (float) (this.scrollSize - this.h) * (float) (this.h - bar));
                y2 = y1 + bar;
            }
            else
            {
                y1 = this.opposite ? this.y : this.ey() - width;
                y2 = y1 + width;
                x1 = this.x + (int) ((float) this.scroll / (float) (this.scrollSize - this.w) * (float) (this.w - bar));
                x2 = x1 + bar;
            }

            if (track != null)
            {
                if (this.direction == ScrollDirection.VERTICAL)
                {
                    GuiDraw.drawRect(x1, this.y, x2, this.ey(), normalizeColor(track));
                }
                else
                {
                    GuiDraw.drawRect(this.x, y1, this.ex(), y2, normalizeColor(track));
                }
            }

            GuiDraw.drawRect(x1, y1, x2, y2, thumb != null ? normalizeColor(thumb) : 0xffa0a0a0);
        }
    }
}
