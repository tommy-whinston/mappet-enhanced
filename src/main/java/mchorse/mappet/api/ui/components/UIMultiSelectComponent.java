package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.client.gui.utils.resizers.layout.ColumnResizer;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.TextUtils;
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
 * Multi-select list UI component.
 *
 * <p>This component displays a vertically scrollable list of toggleable rows,
 * one for every value in {@link #values}. Players can check any number of rows
 * at the same time. The resulting {@link #selected} list is kept in the order
 * of {@link #values}, and values which are not present in {@link #values} are
 * ignored and never displayed.</p>
 *
 * <p>When this component has a non-empty ID, toggling a row writes an
 * {@link NbtList} of {@link NbtString} entries (the selected values in the
 * order of {@link #values}) under the component's ID into the UI context data,
 * and marks the component as dirty using its update delay. The same list is
 * populated by {@link #populateData(NbtCompound)} so the handler receives the
 * initial selection as well.</p>
 *
 * <p>This component can be created using the {@code ui.multiList(List)} builder
 * method (for example {@code ui.multiList(["PvP", "Quest", "Shop"])}).</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags").selected("Quest");
 *
 *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "tags")
 *     {
 *         var list = context.getData().getList("tags");
 *         var values = [];
 *
 *         for (var i = 0; i < list.size(); i++)
 *         {
 *             values.push(list.getString(i));
 *         }
 *
 *         var data = context.getDataJS();
 *
 *         c.send("Selected: " + values.join(", "));
 *         c.send("From JS: " + data.tags.join(", "));
 *     }
 * }
 * }</pre>
 */
public class UIMultiSelectComponent extends UIComponent
{
    public List<String> values = new ArrayList<String>();
    public List<String> selected = new ArrayList<String>();

    public Integer background;
    public Integer borderColor;
    public int borderThickness = 1;
    /** Corner radius in pixels applied to the list container, rows and checkboxes, {@code 0} draws sharp corners. */
    public int radius = 0;
    public int rowHeight;
    public Integer rowColor;
    public Integer rowHoverColor;
    public Integer rowSelectedColor;
    public Integer rowDisabledColor;
    public Integer boxColor;
    public Integer hoverBoxColor;
    public Integer disabledBoxColor;
    public Integer checkedBoxColor;
    public Integer hoverCheckedBoxColor;
    public Integer disabledCheckedBoxColor;
    public Integer checkColor;
    public Integer hoverCheckColor;
    public Integer disabledCheckColor;
    public int checkboxSize = 11;
    public String checkIcon = "";
    public Integer textColor;
    public Integer textHoverColor;
    public Integer textSelectedColor;
    public Integer textDisabledColor;
    public boolean textShadow = true;
    public Integer padding;
    public Integer spacing;
    public Integer scrollbarColor;
    public Integer scrollbarTrackColor;
    public int scrollbarWidth;

    /**
     * Replace the values displayed by this multi-select list.
     *
     * <p>Any currently selected values which are not present in the new list
     * are removed from {@link #selected}, while existing selected values keep
     * their checked state. The new selection is normalized to the order of the
     * new values list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *
     *     tags.values("PvP", "Quest", "Shop", "Event");
     *     tags.selected("Quest", "Shop");
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values new values to display in the list
     * @return this component for chaining
     */
    public UIMultiSelectComponent values(String... values)
    {
        return this.values(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the values displayed by this multi-select list with the contents
     * of the given list.
     *
     * <p>Any currently selected values which are not present in the new list
     * are removed from {@link #selected}, while existing selected values keep
     * their checked state. The new selection is normalized to the order of the
     * new values list. {@code null} entries in the input are converted into
     * empty strings.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var options = ["PvP", "Quest", "Shop", "Event"];
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags").values(options).selected("Shop");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + values.join(", "));
     *         c.send("From JS: " + data.tags.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values list of strings to display in the list
     * @return this component for chaining
     */
    public UIMultiSelectComponent values(List<String> values)
    {
        this.change("Values");

        List<String> previous = new ArrayList<String>(this.selected);

        this.values.clear();

        if (values != null)
        {
            for (String value : values)
            {
                this.values.add(value == null ? "" : value);
            }
        }

        this.normalizeSelected();

        if (!previous.equals(this.selected))
        {
            this.change("Selected");
        }

        return this;
    }

    /**
     * Get the list of values currently displayed by this multi-select list.
     *
     * <p>The returned list is the live internal list. Prefer
     * {@link #values(String...)} or {@link #values(List)} when modifying the
     * available options so the client UI is rebuilt as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags");
     *
     *     c.send("Available tags: " + tags.getValues().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         c.send("Selected count: " + list.size());
     *     }
     * }
     * }</pre>
     *
     * @return mutable list of strings displayed by this component
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the values that are marked as selected.
     *
     * <p>Only strings that are present in {@link #values} are actually stored
     * in {@link #selected}; unknown values are ignored, duplicates are removed,
     * and the resulting selection is ordered like {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags");
     *
     *     tags.selected("PvP", "Shop");
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values values to mark as selected
     * @return this component for chaining
     */
    public UIMultiSelectComponent selected(String... values)
    {
        return this.selected(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Set the values that are marked as selected using the given list.
     *
     * <p>Only strings that are present in {@link #values} are actually stored
     * in {@link #selected}; unknown values are ignored, duplicates are removed,
     * and the resulting selection is ordered like {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var defaults = ["PvP", "Shop"];
     *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags").selected(defaults);
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + data.tags.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values list of values to mark as selected
     * @return this component for chaining
     */
    public UIMultiSelectComponent selected(List<String> values)
    {
        this.change("Selected");

        this.selected.clear();

        if (values != null)
        {
            for (String value : values)
            {
                if (value != null)
                {
                    this.selected.add(value);
                }
            }
        }

        this.normalizeSelected();

        return this;
    }

    /**
     * Get the list of values currently marked as selected.
     *
     * <p>The returned list is the live internal list and only contains values
     * that are present in {@link #values}, ordered in the same way as
     * {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("Quest", "Shop");
     *
     *     c.send("Preselected: " + tags.getSelected().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @return mutable list of currently selected values
     */
    public List<String> getSelected()
    {
        return this.selected;
    }

    /**
     * Set a translucent dark background behind the list. Equivalent to
     * {@code background(0x88000000)}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).background();
     * }</pre>
     *
     * @return this component for chaining
     */
    public UIMultiSelectComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set the list background color as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).background(0x88000000);
     * }</pre>
     *
     * @param color list background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the list as an ARGB or RGB hex
     * integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param color border color
     * @return this component for chaining
     */
    public UIMultiSelectComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the list border in pixels. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels used for the list container background,
     * border, row backgrounds and checkboxes. Values are clamped to
     * {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).background(0x88000000)
     *     .borderColor(0x555555).rowColor(0x222222).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the height of every row in pixels. Values are clamped to
     * {@code 8..64}; a value of {@code 0} or less restores the default height
     * of {@code 18}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowHeight(22);
     * }</pre>
     *
     * @param height row height in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowHeight(int height)
    {
        this.change("RowHeight");

        this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));

        return this;
    }

    /**
     * Set the normal row background color as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowColor(0x222222);
     * }</pre>
     *
     * @param color normal row background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowColor(int color)
    {
        this.change("RowColor");

        this.rowColor = color;

        return this;
    }

    /**
     * Set the hovered row background color as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowHoverColor(0x334455);
     * }</pre>
     *
     * @param color hovered row background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowHoverColor(int color)
    {
        this.change("RowHoverColor");

        this.rowHoverColor = color;

        return this;
    }

    /**
     * Set the background color of checked rows as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowSelectedColor(0x2f5d3a);
     * }</pre>
     *
     * @param color checked row background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowSelectedColor(int color)
    {
        this.change("RowSelectedColor");

        this.rowSelectedColor = color;

        return this;
    }

    /**
     * Set the background color of rows while the list is disabled.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowDisabledColor(0x1a1a1a);
     * }</pre>
     *
     * @param color disabled row background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowDisabledColor(int color)
    {
        this.change("RowDisabledColor");

        this.rowDisabledColor = color;

        return this;
    }

    /**
     * Set normal, hovered and checked row background colors at once. The third
     * color is used for checked rows.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).rowColors(0x222222, 0x334455, 0x2f5d3a);
     * }</pre>
     *
     * @param normal normal row background color
     * @param hover hovered row background color
     * @param selected checked row background color
     * @return this component for chaining
     */
    public UIMultiSelectComponent rowColors(int normal, int hover, int selected)
    {
        this.change("RowColor", "RowHoverColor", "RowSelectedColor");

        this.rowColor = normal;
        this.rowHoverColor = hover;
        this.rowSelectedColor = selected;

        return this;
    }

    /**
     * Set the inner padding of the list in pixels. Values are clamped to
     * {@code 0..32}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).padding(6);
     * }</pre>
     *
     * @param padding inner padding in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = Math.max(0, Math.min(32, padding));

        return this;
    }

    /**
     * Set the vertical spacing between rows in pixels. Values are clamped to
     * {@code 0..32}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).spacing(4);
     * }</pre>
     *
     * @param spacing gap between rows in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent spacing(int spacing)
    {
        this.change("Spacing");

        this.spacing = Math.max(0, Math.min(32, spacing));

        return this;
    }

    /**
     * Set the normal color of an unchecked checkbox square as an ARGB or RGB
     * hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).boxColor(0x333333);
     * }</pre>
     *
     * @param color unchecked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent boxColor(int color)
    {
        this.change("BoxColor");

        this.boxColor = color;

        return this;
    }

    /**
     * Set the hovered color of an unchecked checkbox square.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).hoverBoxColor(0x555555);
     * }</pre>
     *
     * @param color hovered unchecked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent hoverBoxColor(int color)
    {
        this.change("HoverBoxColor");

        this.hoverBoxColor = color;

        return this;
    }

    /**
     * Set the disabled color of an unchecked checkbox square.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).disabledBoxColor(0x222222);
     * }</pre>
     *
     * @param color disabled unchecked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent disabledBoxColor(int color)
    {
        this.change("DisabledBoxColor");

        this.disabledBoxColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of unchecked checkbox squares.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).boxColors(0x333333, 0x555555, 0x222222);
     * }</pre>
     *
     * @param normal normal unchecked checkbox color
     * @param hover hovered unchecked checkbox color
     * @param disabled disabled unchecked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent boxColors(int normal, int hover, int disabled)
    {
        this.change("BoxColor", "HoverBoxColor", "DisabledBoxColor");

        this.boxColor = normal;
        this.hoverBoxColor = hover;
        this.disabledBoxColor = disabled;

        return this;
    }

    /**
     * Set the normal color of a checked checkbox square.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkedBoxColor(0x3fa34d);
     * }</pre>
     *
     * @param color checked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkedBoxColor(int color)
    {
        this.change("CheckedBoxColor");

        this.checkedBoxColor = color;

        return this;
    }

    /**
     * Set the hovered color of a checked checkbox square.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).hoverCheckedBoxColor(0x55cc66);
     * }</pre>
     *
     * @param color hovered checked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent hoverCheckedBoxColor(int color)
    {
        this.change("HoverCheckedBoxColor");

        this.hoverCheckedBoxColor = color;

        return this;
    }

    /**
     * Set the disabled color of a checked checkbox square.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).disabledCheckedBoxColor(0x2a6a33);
     * }</pre>
     *
     * @param color disabled checked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent disabledCheckedBoxColor(int color)
    {
        this.change("DisabledCheckedBoxColor");

        this.disabledCheckedBoxColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of checked checkbox squares.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkedBoxColors(0x3fa34d, 0x55cc66, 0x2a6a33);
     * }</pre>
     *
     * @param normal normal checked checkbox color
     * @param hover hovered checked checkbox color
     * @param disabled disabled checked checkbox color
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkedBoxColors(int normal, int hover, int disabled)
    {
        this.change("CheckedBoxColor", "HoverCheckedBoxColor", "DisabledCheckedBoxColor");

        this.checkedBoxColor = normal;
        this.hoverCheckedBoxColor = hover;
        this.disabledCheckedBoxColor = disabled;

        return this;
    }

    /**
     * Set the normal color of the check mark or custom check icon.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkColor(0xffffff);
     * }</pre>
     *
     * @param color normal check color
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkColor(int color)
    {
        this.change("CheckColor");

        this.checkColor = color;

        return this;
    }

    /**
     * Set the hovered color of the check mark or custom check icon.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).hoverCheckColor(0xffffaa);
     * }</pre>
     *
     * @param color hovered check color
     * @return this component for chaining
     */
    public UIMultiSelectComponent hoverCheckColor(int color)
    {
        this.change("HoverCheckColor");

        this.hoverCheckColor = color;

        return this;
    }

    /**
     * Set the disabled color of the check mark or custom check icon.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).disabledCheckColor(0x888888);
     * }</pre>
     *
     * @param color disabled check color
     * @return this component for chaining
     */
    public UIMultiSelectComponent disabledCheckColor(int color)
    {
        this.change("DisabledCheckColor");

        this.disabledCheckColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the check mark or custom check
     * icon.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkColors(0xffffff, 0xffffaa, 0x888888);
     * }</pre>
     *
     * @param normal normal check color
     * @param hover hovered check color
     * @param disabled disabled check color
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkColors(int normal, int hover, int disabled)
    {
        this.change("CheckColor", "HoverCheckColor", "DisabledCheckColor");

        this.checkColor = normal;
        this.hoverCheckColor = hover;
        this.disabledCheckColor = disabled;

        return this;
    }

    /**
     * Set the side length of the checkbox square in pixels. Values are clamped
     * to {@code 6..24}.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkboxSize(14);
     * }</pre>
     *
     * @param size checkbox side length in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkboxSize(int size)
    {
        this.change("CheckboxSize");

        this.checkboxSize = Math.max(6, Math.min(24, size));

        return this;
    }

    /**
     * Set an icon ID from McLib's icon registry drawn inside checked
     * checkboxes instead of the default cross mark. An empty string restores
     * the default cross mark.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).checkIcon("saved");
     * }</pre>
     *
     * @param icon icon ID from McLib's icon registry, or empty for default
     * @return this component for chaining
     */
    public UIMultiSelectComponent checkIcon(String icon)
    {
        this.change("CheckIcon");

        this.checkIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the normal row text color as an RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textColor(0xffffff);
     * }</pre>
     *
     * @param color normal row text color
     * @return this component for chaining
     */
    public UIMultiSelectComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the hovered row text color as an RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textHoverColor(0xffdd88);
     * }</pre>
     *
     * @param color hovered row text color
     * @return this component for chaining
     */
    public UIMultiSelectComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");

        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the text color of checked rows as an RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textSelectedColor(0xffffaa);
     * }</pre>
     *
     * @param color checked row text color
     * @return this component for chaining
     */
    public UIMultiSelectComponent textSelectedColor(int color)
    {
        this.change("TextSelectedColor");

        this.textSelectedColor = color;

        return this;
    }

    /**
     * Set the row text color used while the list is disabled.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textDisabledColor(0x888888);
     * }</pre>
     *
     * @param color disabled row text color
     * @return this component for chaining
     */
    public UIMultiSelectComponent textDisabledColor(int color)
    {
        this.change("TextDisabledColor");

        this.textDisabledColor = color;

        return this;
    }

    /**
     * Set normal, hovered and checked row text colors at once.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textColors(0xffffff, 0xffdd88, 0xffffaa);
     * }</pre>
     *
     * @param normal normal row text color
     * @param hover hovered row text color
     * @param selected checked row text color
     * @return this component for chaining
     */
    public UIMultiSelectComponent textColors(int normal, int hover, int selected)
    {
        this.change("TextColor", "TextHoverColor", "TextSelectedColor");

        this.textColor = normal;
        this.textHoverColor = hover;
        this.textSelectedColor = selected;

        return this;
    }

    /**
     * Enable or disable the text shadow behind row labels and check marks.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).textShadow(false);
     * }</pre>
     *
     * @param shadow {@code true} to draw a text shadow
     * @return this component for chaining
     */
    public UIMultiSelectComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the color of the scrollbar thumb as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).scrollbarColor(0xffffff);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this component for chaining
     */
    public UIMultiSelectComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");

        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the background color of the scrollbar track.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).scrollbarTrackColor(0x222222);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this component for chaining
     */
    public UIMultiSelectComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");

        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).scrollbarColors(0x222222, 0xffffff);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this component for chaining
     */
    public UIMultiSelectComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");

        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the width of the scrollbar in pixels. Values are clamped to
     * {@code 1..16}; a value of {@code 0} or less restores McLib's configured
     * scrollbar width.
     *
     * <pre>{@code
     * ui.multiList(["PvP", "Quest"]).scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component for chaining
     */
    public UIMultiSelectComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");

        this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));

        return this;
    }

    /**
     * Create the underlying client-side GUI element for the given Minecraft
     * client and UI context.
     *
     * <p>The element is a vertically scrollable
     * {@link mchorse.mclib.client.gui.framework.elements.GuiScrollElement}
     * containing one {@link GuiToggleElement} row per value in {@link #values}.
     * Each row has a fixed height of 18 pixels, stretches to the full width of
     * the list and uses {@code IKey.str(TextUtils.processColoredText(value))}
     * as its label. Its initial toggled state is taken from {@link #selected}.</p>
     *
     * <p>Whenever a row is toggled, {@link #selected} is rebuilt in the order
     * of {@link #values}. When the component has a non-empty ID, an
     * {@link NbtList} of {@link NbtString} entries with the selected values is
     * written under the component's ID into {@code context.data} and the
     * component is marked dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("PvP");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the selected values
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiMultiSelectList list = new GuiMultiSelectList(mc);

        list.rebuild(context);
        list.applyStyle();

        return this.apply(list, context);
    }

    /**
     * Apply a changed property to the underlying client-side multi-select
     * list element.
     *
     * <p>When {@code "Values"} changes, the toggle rows are rebuilt from the
     * current {@link #values} and {@link #selected} lists. When
     * {@code "Selected"} changes, the existing toggle rows are updated in
     * place to reflect the current selection. All other properties are
     * delegated to the base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         // The client applies the changed "Values" and "Selected" properties
     *         context.get("tags").values("PvP", "Quest", "Shop").selected("Quest");
     *
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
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

        if (!(element instanceof GuiMultiSelectList list))
        {
            return;
        }

        if (key.equals("Values"))
        {
            list.rebuild(context);
            list.applyStyle();
        }
        else if (key.equals("Selected"))
        {
            list.updateToggles();
        }
        else if (isCustomProperty(key))
        {
            list.applyStyle();
        }
    }

    /**
     * Populate the given NBT compound with this component's current data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, an {@link NbtList} of {@link NbtString} entries is written
     * under the component's ID. The list contains the selected values in the
     * order of {@link #values}, and only values that are actually present in
     * {@link #values} are included.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("PvP", "Shop");
     *     var tag = mappet.createCompound();
     *
     *     tags.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         c.send("Selected count: " + list.size() + ", first: " + list.getString(0));
     *     }
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selected values
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.put(this.id, this.createSelectedList());
        }
    }

    /**
     * Serialize this multi-select component's state into the given NBT
     * compound.
     *
     * <p>In addition to the base component properties, the {@code "Values"}
     * key receives an {@link NbtList} of {@link NbtString} entries containing
     * all values in order, and the {@code "Selected"} key receives an
     * {@link NbtList} of {@link NbtString} entries containing the selected
     * values which are present in {@link #values}, ordered like
     * {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("Quest", "Shop");
     *     var tag = mappet.createCompound();
     *
     *     tags.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + data.tags.join(", "));
     *     }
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

        NbtList valuesList = new NbtList();

        for (String value : this.values)
        {
            valuesList.add(NbtString.of(value == null ? "" : value));
        }

        tag.put("Values", valuesList);

        NbtList selectedList = new NbtList();

        for (String value : this.collectSelected())
        {
            selectedList.add(NbtString.of(value));
        }

        tag.put("Selected", selectedList);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.borderThickness != 1)
        {
            tag.putInt("BorderThickness", this.borderThickness);
        }
        tag.putInt("Radius", this.radius);
        if (this.rowHeight > 0)
        {
            tag.putInt("RowHeight", this.rowHeight);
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
        if (this.padding != null)
        {
            tag.putInt("Padding", this.padding);
        }
        if (this.spacing != null)
        {
            tag.putInt("Spacing", this.spacing);
        }
        if (this.boxColor != null)
        {
            tag.putInt("BoxColor", this.boxColor);
        }
        if (this.hoverBoxColor != null)
        {
            tag.putInt("HoverBoxColor", this.hoverBoxColor);
        }
        if (this.disabledBoxColor != null)
        {
            tag.putInt("DisabledBoxColor", this.disabledBoxColor);
        }
        if (this.checkedBoxColor != null)
        {
            tag.putInt("CheckedBoxColor", this.checkedBoxColor);
        }
        if (this.hoverCheckedBoxColor != null)
        {
            tag.putInt("HoverCheckedBoxColor", this.hoverCheckedBoxColor);
        }
        if (this.disabledCheckedBoxColor != null)
        {
            tag.putInt("DisabledCheckedBoxColor", this.disabledCheckedBoxColor);
        }
        if (this.checkColor != null)
        {
            tag.putInt("CheckColor", this.checkColor);
        }
        if (this.hoverCheckColor != null)
        {
            tag.putInt("HoverCheckColor", this.hoverCheckColor);
        }
        if (this.disabledCheckColor != null)
        {
            tag.putInt("DisabledCheckColor", this.disabledCheckColor);
        }
        if (this.checkboxSize != 11)
        {
            tag.putInt("CheckboxSize", this.checkboxSize);
        }
        if (this.checkIcon != null && !this.checkIcon.isEmpty())
        {
            tag.putString("CheckIcon", this.checkIcon);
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
        if (!this.textShadow)
        {
            tag.putBoolean("TextShadow", this.textShadow);
        }
        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }
        if (this.scrollbarWidth > 0)
        {
            tag.putInt("ScrollbarWidth", this.scrollbarWidth);
        }
    }

    /**
     * Deserialize this multi-select component's state from the given NBT
     * compound.
     *
     * <p>Base component properties are restored first. When the compound
     * contains {@code "Values"}, the current values list is replaced with the
     * strings from that list. When it contains {@code "Selected"}, the current
     * selection is replaced with the strings from that list. After reading the
     * present keys, the selection is normalized against the current values so
     * that unknown values are dropped and the order matches {@link #values}.
     * Missing keys leave the corresponding field unchanged, which allows
     * partial UI updates from the server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *     var selected = tag.getOrCreateList("Selected");
     *
     *     values.addString("PvP");
     *     values.addString("Quest");
     *     values.addString("Shop");
     *     selected.addString("Quest");
     *     selected.addString("Shop");
     *
     *     tags.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded values: " + tags.getValues().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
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

        if (tag.contains("Values"))
        {
            this.values.clear();

            NbtList list = tag.getList("Values", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String value = list.getString(i);

                this.values.add(value == null ? "" : value);
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected.clear();

            NbtList list = tag.getList("Selected", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String value = list.getString(i);

                if (value != null)
                {
                    this.selected.add(value);
                }
            }
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("RowHeight"))
        {
            int height = tag.getInt("RowHeight");
            this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));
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
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, Math.min(32, tag.getInt("Padding")));
        }
        if (tag.contains("Spacing"))
        {
            this.spacing = Math.max(0, Math.min(32, tag.getInt("Spacing")));
        }
        if (tag.contains("BoxColor"))
        {
            this.boxColor = tag.getInt("BoxColor");
        }
        if (tag.contains("HoverBoxColor"))
        {
            this.hoverBoxColor = tag.getInt("HoverBoxColor");
        }
        if (tag.contains("DisabledBoxColor"))
        {
            this.disabledBoxColor = tag.getInt("DisabledBoxColor");
        }
        if (tag.contains("CheckedBoxColor"))
        {
            this.checkedBoxColor = tag.getInt("CheckedBoxColor");
        }
        if (tag.contains("HoverCheckedBoxColor"))
        {
            this.hoverCheckedBoxColor = tag.getInt("HoverCheckedBoxColor");
        }
        if (tag.contains("DisabledCheckedBoxColor"))
        {
            this.disabledCheckedBoxColor = tag.getInt("DisabledCheckedBoxColor");
        }
        if (tag.contains("CheckColor"))
        {
            this.checkColor = tag.getInt("CheckColor");
        }
        if (tag.contains("HoverCheckColor"))
        {
            this.hoverCheckColor = tag.getInt("HoverCheckColor");
        }
        if (tag.contains("DisabledCheckColor"))
        {
            this.disabledCheckColor = tag.getInt("DisabledCheckColor");
        }
        if (tag.contains("CheckboxSize"))
        {
            this.checkboxSize = Math.max(6, Math.min(24, tag.getInt("CheckboxSize")));
        }
        if (tag.contains("CheckIcon"))
        {
            this.checkIcon = tag.getString("CheckIcon");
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

        this.normalizeSelected();
    }

    /**
     * Collect selected values which are present in {@link #values}, without
     * duplicates, in the order of {@link #values}.
     *
     * @return ordered list of effective selected values
     */
    @DiscardMethod
    private List<String> collectSelected()
    {
        List<String> result = new ArrayList<String>();

        for (String value : this.values)
        {
            if (this.selected.contains(value) && !result.contains(value))
            {
                result.add(value);
            }
        }

        return result;
    }

    /**
     * Remove unknown values and duplicates from {@link #selected} and reorder
     * it to match {@link #values}.
     */
    @DiscardMethod
    private void normalizeSelected()
    {
        List<String> normalized = this.collectSelected();

        this.selected.clear();
        this.selected.addAll(normalized);
    }

    /**
     * Build a new NBT list containing the currently selected values in the
     * order of {@link #values}.
     *
     * @return NBT list of selected value strings
     */
    @DiscardMethod
    private NbtList createSelectedList()
    {
        NbtList list = new NbtList();

        for (String value : this.collectSelected())
        {
            list.add(NbtString.of(value));
        }

        return list;
    }

    /**
     * Rebuild {@link #selected} from the toggled states of the given rows.
     *
     * @param toggles toggle rows corresponding to {@link #values}
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void updateSelection(List<GuiToggleElement> toggles)
    {
        List<String> result = new ArrayList<String>();
        int count = Math.min(this.values.size(), toggles.size());

        for (int i = 0; i < count; i++)
        {
            String value = this.values.get(i);

            if (toggles.get(i).isToggled() && !result.contains(value))
            {
                result.add(value);
            }
        }

        this.selected.clear();
        this.selected.addAll(result);
    }

    /**
     * Write the current selection into the UI context data under this
     * component's ID and mark the component as dirty. Does nothing when the
     * component has no ID.
     *
     * @param context UI context to write data into
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void writeData(UIContext context)
    {
        if (this.id.isEmpty())
        {
            return;
        }

        context.data.put(this.id, this.createSelectedList());
        context.dirty(this.id, this.updateDelay);
    }

    @DiscardMethod
    private int getRowHeightValue()
    {
        return this.rowHeight <= 0 ? 18 : Math.max(8, Math.min(64, this.rowHeight));
    }

    @DiscardMethod
    private int getPaddingValue()
    {
        return this.padding == null ? 4 : Math.max(0, Math.min(32, this.padding));
    }

    @DiscardMethod
    private int getSpacingValue()
    {
        return this.spacing == null ? 2 : Math.max(0, Math.min(32, this.spacing));
    }

    @DiscardMethod
    private int getCheckboxSizeValue()
    {
        return Math.max(6, Math.min(24, this.checkboxSize <= 0 ? 11 : this.checkboxSize));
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
            case "Background":
            case "BorderColor":
            case "BorderThickness":
            case "Radius":
            case "RowHeight":
            case "RowColor":
            case "RowHoverColor":
            case "RowSelectedColor":
            case "RowDisabledColor":
            case "Padding":
            case "Spacing":
            case "BoxColor":
            case "HoverBoxColor":
            case "DisabledBoxColor":
            case "CheckedBoxColor":
            case "HoverCheckedBoxColor":
            case "DisabledCheckedBoxColor":
            case "CheckColor":
            case "HoverCheckColor":
            case "DisabledCheckColor":
            case "CheckboxSize":
            case "CheckIcon":
            case "TextColor":
            case "TextHoverColor":
            case "TextSelectedColor":
            case "TextDisabledColor":
            case "TextShadow":
            case "ScrollbarColor":
            case "ScrollbarTrackColor":
            case "ScrollbarWidth":
                return true;
            default:
                return false;
        }
    }

    /**
     * Scrollable vertical list of toggle rows used by this component on the
     * client. Keeps direct references to the created toggle elements so their
     * state can be updated without rebuilding when only {@code "Selected"}
     * changes.
     */
    @Environment(EnvType.CLIENT)
    private class GuiMultiSelectList extends GuiScrollElement
    {
        public final List<GuiToggleElement> toggles = new ArrayList<GuiToggleElement>();
        /** Corner radius in pixels applied to the list container background, border and rows. */
        public int radius;
        private final ColumnResizer column;

        public GuiMultiSelectList(MinecraftClient mc)
        {
            super(mc, ScrollDirection.VERTICAL);

            StyledScrollArea styled = new StyledScrollArea(0);

            styled.direction = ScrollDirection.VERTICAL;
            styled.scrollSpeed = 20;
            this.scroll = styled;
            this.area = styled;

            this.column = this.flex().column(2);
            this.column.vertical().stretch().scroll();
            this.column.padding(4);
        }

        @DiscardMethod
        @Environment(EnvType.CLIENT)
        void applyStyle()
        {
            int pad = UIMultiSelectComponent.this.getPaddingValue();
            int gap = UIMultiSelectComponent.this.getSpacingValue();
            int height = UIMultiSelectComponent.this.getRowHeightValue();
            int width = UIMultiSelectComponent.this.scrollbarWidth;
            int radius = Math.max(0, Math.min(32, UIMultiSelectComponent.this.radius));

            this.radius = radius;
            this.column.padding(pad);
            this.column.margin = gap;
            this.scroll.scrollbarWidth = width > 0 ? width : -1;

            for (GuiToggleElement toggle : this.toggles)
            {
                toggle.flex().h(height);

                if (toggle instanceof MultiSelectToggleElement custom)
                {
                    custom.radius = radius;
                }
            }

            this.resize();
        }

        @Override
        public void draw(GuiContext context)
        {
            Integer background = UIMultiSelectComponent.this.background;
            DrawContext draw = context.drawContext;

            if (background != null && draw != null)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(background), this.radius);
            }

            super.draw(context);

            Integer border = UIMultiSelectComponent.this.borderColor;

            if (border != null && draw != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, UIMultiSelectComponent.this.borderThickness), this.radius);
            }
        }

        /**
         * Rebuild all toggle rows from {@link UIMultiSelectComponent#values}
         * and {@link UIMultiSelectComponent#selected}.
         *
         * @param context UI context passed to toggle callbacks
         */
        @DiscardMethod
        public void rebuild(UIContext context)
        {
            this.removeAll();
            this.toggles.clear();

            for (final String value : UIMultiSelectComponent.this.values)
            {
                MultiSelectToggleElement toggle = new MultiSelectToggleElement(
                    this.mc,
                    IKey.str(TextUtils.processColoredText(value)),
                    UIMultiSelectComponent.this.selected.contains(value),
                    button ->
                    {
                        UIMultiSelectComponent.this.updateSelection(this.toggles);
                        UIMultiSelectComponent.this.writeData(context);
                    }
                );

                toggle.flex().h(UIMultiSelectComponent.this.getRowHeightValue());
                toggle.radius = Math.max(0, Math.min(32, UIMultiSelectComponent.this.radius));

                this.toggles.add(toggle);
                this.add(toggle);
            }
        }

        /**
         * Update the toggled state of existing rows from
         * {@link UIMultiSelectComponent#selected}.
         */
        @DiscardMethod
        public void updateToggles()
        {
            int count = Math.min(this.toggles.size(), UIMultiSelectComponent.this.values.size());

            for (int i = 0; i < count; i++)
            {
                this.toggles.get(i).toggled(UIMultiSelectComponent.this.selected.contains(UIMultiSelectComponent.this.values.get(i)));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private class MultiSelectToggleElement extends GuiToggleElement
    {
        /** Corner radius in pixels applied to the row background and checkbox. */
        public int radius;

        MultiSelectToggleElement(MinecraftClient mc, IKey label, boolean state, Consumer<GuiToggleElement> callback)
        {
            super(mc, label, state, callback);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean rowCustom = this.hasCustomRowBackground();
            boolean skinCustom = this.hasCustomCheckboxOrText();
            boolean rounded = this.radius > 0;

            if (!rowCustom && !skinCustom && !rounded)
            {
                super.drawSkin(context);
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            boolean checked = this.isToggled();

            if (rowCustom)
            {
                Integer background = this.resolveRowBackground(hovered, checked, disabled);

                if (background != null && context.drawContext != null)
                {
                    GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), normalizeColor(background), this.radius);
                }
            }

            if (!skinCustom && !rounded)
            {
                super.drawSkin(context);
                return;
            }

            int size = UIMultiSelectComponent.this.getCheckboxSizeValue();
            int boxX = this.area.x + 2;
            int boxY = this.area.y + (this.area.h - size) / 2;
            Integer box = checked
                ? GuiUIUtils.stateColor(UIMultiSelectComponent.this.checkedBoxColor,
                    UIMultiSelectComponent.this.hoverCheckedBoxColor,
                    UIMultiSelectComponent.this.disabledCheckedBoxColor, disabled, hovered)
                : GuiUIUtils.stateColor(UIMultiSelectComponent.this.boxColor,
                    UIMultiSelectComponent.this.hoverBoxColor,
                    UIMultiSelectComponent.this.disabledBoxColor, disabled, hovered);
            int boxColor = normalizeColor(box != null ? box : McLib.primaryColor.get());
            DrawContext draw = context.drawContext;

            if (draw != null)
            {
                GuiUIUtils.fillRounded(draw, boxX, boxY, boxX + size, boxY + size, boxColor, this.radius);
                GuiUIUtils.drawRoundedOutline(draw, boxX, boxY, boxX + size, boxY + size, 0xff000000, 1, this.radius);
            }

            boolean shadow = UIMultiSelectComponent.this.textShadow;

            if (checked)
            {
                Integer checkState = GuiUIUtils.stateColor(UIMultiSelectComponent.this.checkColor,
                    UIMultiSelectComponent.this.hoverCheckColor,
                    UIMultiSelectComponent.this.disabledCheckColor, disabled, hovered);
                int check = normalizeColor(checkState != null ? checkState : 0xffffff);
                String icon = UIMultiSelectComponent.this.checkIcon;

                if (icon != null && !icon.isEmpty())
                {
                    GuiUIUtils.drawIcon(context, icon, boxX + size / 2, boxY + size / 2,
                        Math.max(4, size - 2), check);
                }
                else
                {
                    String mark = "x";
                    int cw = GuiDraw.textWidth(this.font, mark);
                    int ch = GuiDraw.fontHeight(this.font);

                    GuiDraw.drawString(this.font, mark, boxX + (size - cw) / 2,
                        boxY + (size - ch) / 2 + 1, check, shadow);
                }
            }

            int textX = boxX + size + 5;
            String label = this.label == null ? "" : this.label.get();
            int color = this.resolveTextColor(disabled, hovered, checked);
            int textY = this.area.my() - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, label, textX, textY, normalizeColor(color), shadow);
            GuiDraw.drawLockedArea(this);
        }

        private boolean hasCustomRowBackground()
        {
            return UIMultiSelectComponent.this.rowColor != null
                || UIMultiSelectComponent.this.rowHoverColor != null
                || UIMultiSelectComponent.this.rowSelectedColor != null
                || UIMultiSelectComponent.this.rowDisabledColor != null;
        }

        private boolean hasCustomCheckboxOrText()
        {
            return UIMultiSelectComponent.this.boxColor != null
                || UIMultiSelectComponent.this.hoverBoxColor != null
                || UIMultiSelectComponent.this.disabledBoxColor != null
                || UIMultiSelectComponent.this.checkedBoxColor != null
                || UIMultiSelectComponent.this.hoverCheckedBoxColor != null
                || UIMultiSelectComponent.this.disabledCheckedBoxColor != null
                || UIMultiSelectComponent.this.checkColor != null
                || UIMultiSelectComponent.this.hoverCheckColor != null
                || UIMultiSelectComponent.this.disabledCheckColor != null
                || UIMultiSelectComponent.this.checkboxSize != 11
                || (UIMultiSelectComponent.this.checkIcon != null && !UIMultiSelectComponent.this.checkIcon.isEmpty())
                || UIMultiSelectComponent.this.textColor != null
                || UIMultiSelectComponent.this.textHoverColor != null
                || UIMultiSelectComponent.this.textSelectedColor != null
                || UIMultiSelectComponent.this.textDisabledColor != null
                || !UIMultiSelectComponent.this.textShadow;
        }

        private Integer resolveRowBackground(boolean hovered, boolean checked, boolean disabled)
        {
            if (disabled && UIMultiSelectComponent.this.rowDisabledColor != null)
            {
                return UIMultiSelectComponent.this.rowDisabledColor;
            }
            if (checked && UIMultiSelectComponent.this.rowSelectedColor != null)
            {
                return UIMultiSelectComponent.this.rowSelectedColor;
            }
            if (hovered && UIMultiSelectComponent.this.rowHoverColor != null)
            {
                return UIMultiSelectComponent.this.rowHoverColor;
            }

            return UIMultiSelectComponent.this.rowColor;
        }

        private int resolveTextColor(boolean disabled, boolean hovered, boolean checked)
        {
            if (disabled && UIMultiSelectComponent.this.textDisabledColor != null)
            {
                return UIMultiSelectComponent.this.textDisabledColor;
            }
            if (checked && UIMultiSelectComponent.this.textSelectedColor != null)
            {
                return UIMultiSelectComponent.this.textSelectedColor;
            }
            if (hovered && UIMultiSelectComponent.this.textHoverColor != null)
            {
                return UIMultiSelectComponent.this.textHoverColor;
            }
            if (UIMultiSelectComponent.this.textColor != null)
            {
                return UIMultiSelectComponent.this.textColor;
            }

            return 0xffffff;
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
            Integer thumb = UIMultiSelectComponent.this.scrollbarColor;
            Integer track = UIMultiSelectComponent.this.scrollbarTrackColor;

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

            GuiDraw.drawRect(x1, y1, x2, y2,
                thumb != null ? normalizeColor(thumb) : 0xffa0a0a0);
        }
    }
}
