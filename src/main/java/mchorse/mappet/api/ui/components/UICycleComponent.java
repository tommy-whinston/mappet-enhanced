package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiCirculateElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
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
import java.util.List;
import java.util.function.Consumer;

/**
 * Cyclic value switcher UI component.
 *
 * <p>This component displays a button built on McLib's
 * {@link GuiCirculateElement} that cycles through a list of string values each
 * time the player clicks it. It is useful for compact option pickers such as
 * difficulty, quality presets, game modes, or any other small set of choices
 * where a dropdown or a full list would take too much space.</p>
 *
 * <p>When the component has a non-empty ID, clicking it writes the selected
 * string into the UI context data under the component's ID and writes the
 * zero-based selected index under {@code id + ".index"}. Both values are also
 * provided as default data via {@link #populateData(NbtCompound)}. The
 * selected index is always sanitized before being applied to the underlying
 * widget, so a {@code null}, negative, or out-of-range index safely falls back
 * to the first available option.</p>
 *
 * <p>This component is normally created with the {@code cycle} builder method
 * on a UI builder obtained from {@code mappet.createUI(...)}. Values may
 * contain Minecraft text formatting codes using the {@code §} character, which
 * are processed before the label is displayed.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var cycle = ui.cycle("Peaceful", "Normal", "Hard").id("difficulty");
 *
 *     cycle.selected(1);
 *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *     var data = uiContext.getData();
 *
 *     if (uiContext.getLast() === "difficulty")
 *     {
 *         c.send("Difficulty: " + data.getString("difficulty"));
 *         c.send("Selected index: " + data.getInt("difficulty.index"));
 *     }
 * }
 * }</pre>
 */
public class UICycleComponent extends UIComponent
{
    /**
     * The list of string values the component cycles through.
     */
    public List<String> values = new ArrayList<String>();

    /**
     * The zero-based index of the initially selected value, or {@code null} to
     * let the component fall back to the first option.
     */
    public Integer selected;

    /**
     * The normal-state button background color as an RGB integer, or
     * {@code null} to use McLib's default button color.
     */
    public Integer background;

    /**
     * The button background color while the cursor hovers over it as an RGB
     * integer, or {@code null} to keep using the normal background.
     */
    public Integer hoverBackground;

    /**
     * The button background color while the component is disabled through
     * {@code enabled(false)} as an RGB integer, or {@code null} to keep using
     * the normal background.
     */
    public Integer disabledBackground;

    /**
     * The label text color in the normal state as an RGB integer, or
     * {@code null} to use McLib's default text color.
     */
    public Integer textColor;

    /**
     * The label text color while the cursor hovers over the button as an RGB
     * integer, or {@code null} to keep using the normal text color.
     */
    public Integer hoverColor;

    /**
     * The label text color while the component is disabled through
     * {@code enabled(false)} as an RGB integer, or {@code null} to keep using
     * the normal text color.
     */
    public Integer disabledColor;

    /** Optional icon ID drawn on the left side of the cycle button. */
    public String icon = "";
    /** Normal icon color. */
    public Integer iconColor;
    /** Icon color on hover. */
    public Integer hoverIconColor;
    /** Icon color when disabled. */
    public Integer disabledIconColor;
    /** Normal border color. */
    public Integer borderColor;
    /** Border color on hover. */
    public Integer hoverBorderColor;
    /** Border color when disabled. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;
    /** Corner radius in pixels of the button background and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;
    /** Icon size in pixels. */
    public int iconSize = 12;

    /**
     * Replace the available values of this cycle component with the given
     * varargs values and mark the {@code "Values"} property as changed.
     *
     * <p>The previously selected index is preserved on the client when it is
     * still within the bounds of the new list; otherwise the first option is
     * selected. If an empty list is supplied, the underlying widget receives
     * a single empty label so it never fails while rendering.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "quality")
     *     {
     *         // Replace the available options from the handler script
     *         uiContext.get("quality").values("Fast", "Balanced", "Fancy");
     *     }
     * }
     * }</pre>
     *
     * @param values the new string values to cycle through
     * @return this component for chaining
     */
    public UICycleComponent values(String... values)
    {
        this.change("Values");

        this.values.clear();

        if (values != null)
        {
            for (String value : values)
            {
                this.values.add(value == null ? "" : value);
            }
        }

        return this;
    }

    /**
     * Replace the available values of this cycle component with the given
     * list and mark the {@code "Values"} property as changed.
     *
     * <p>The list is copied into this component, so later modifications to the
     * passed list do not affect the component. The selected index is kept when
     * possible and falls back to the first option on the client when it is out
     * of range.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle(["Low", "Medium", "High"]).id("quality");
     *
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var options = ["Fast", "Balanced", "Fancy"];
     *
     *     if (uiContext.getLast() === "quality")
     *     {
     *         uiContext.get("quality").values(options);
     *     }
     * }
     * }</pre>
     *
     * @param values the list of new string values to cycle through
     * @return this component for chaining
     */
    public UICycleComponent values(List<String> values)
    {
        this.change("Values");

        this.values.clear();

        if (values != null)
        {
            for (String value : values)
            {
                this.values.add(value == null ? "" : value);
            }
        }

        return this;
    }

    /**
     * Get the current list of values that this cycle component cycles through.
     *
     * <p>The returned list is the live internal list, so it can be inspected
     * from a script to display the available options or the currently selected
     * value. Prefer {@link #values(String...)} or {@link #values(List)} when
     * modifying the options so that the client UI is updated as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.send("Available options: " + cycle.getValues());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return the mutable list of current string values
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the currently selected value index and mark the {@code "Selected"}
     * property as changed.
     *
     * <p>The index is zero-based. When the property is applied on the client
     * (or when the component is created), the index is validated against the
     * current values list and falls back to {@code 0} when it is negative,
     * {@code null}, or beyond the last option.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Peaceful", "Normal", "Hard").id("difficulty");
     *
     *     // Select the second option ("Normal")
     *     cycle.selected(1);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "difficulty")
     *     {
     *         var index = uiContext.getData().getInt("difficulty.index");
     *
     *         // Reset the cycle to the first option after a change
     *         uiContext.get("difficulty").selected(0);
     *     }
     * }
     * }</pre>
     *
     * @param selected the zero-based index of the option to select
     * @return this component for chaining
     */
    public UICycleComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set the cycle button's background color in its normal, non-hovered
     * state. The color is provided as an RGB hex integer. Calling this method
     * from a handler updates the button after the changes are synced to the
     * client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").background(0x4a5a6a);
     * }</pre>
     *
     * @param color button background color as an RGB hex integer
     * @return this component
     */
    public UICycleComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the cycle button's background color while the mouse cursor hovers
     * over it. The color is provided as an RGB hex integer. When not set, the
     * button keeps using its normal background with McLib's hover shading.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a).hoverBackground(0x4f6378);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").hoverBackground(0x5f7590);
     * }</pre>
     *
     * @param color button background color on hover as an RGB hex integer
     * @return this component
     */
    public UICycleComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the cycle button's background color while the component is disabled
     * through {@link #enabled(boolean)} with {@code false}. The color is
     * provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a).disabledBackground(0x2a2a2a).enabled(false);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").disabledBackground(0x2a2a2a).enabled(false);
     * }</pre>
     *
     * @param color button background color when disabled as an RGB hex integer
     * @return this component
     */
    public UICycleComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the cycle button's label text color in its normal state. The color
     * is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a).textColor(0xffffff);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the text color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").textColor(0xffdd88);
     * }</pre>
     *
     * @param color label text color as an RGB hex integer
     * @return this component
     */
    public UICycleComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the cycle button's label text color while the mouse cursor hovers
     * over it. The color is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a).textColor(0xffffff).hoverColor(0xffdd88);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover text color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").hoverColor(0xffeeaa);
     * }</pre>
     *
     * @param color label text color on hover as an RGB hex integer
     * @return this component
     */
    public UICycleComponent hoverColor(int color)
    {
        this.change("HoverColor");

        this.hoverColor = color;

        return this;
    }

    /**
     * Set the cycle button's label text color while the component is disabled
     * through {@link #enabled(boolean)} with {@code false}. The color is
     * provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.background(0x3a4a5a).textColor(0xffffff).disabledColor(0x888888).enabled(false);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled text color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").disabledColor(0x888888).enabled(false);
     * }</pre>
     *
     * @param color label text color when disabled as an RGB hex integer
     * @return this component
     */
    public UICycleComponent disabledColor(int color)
    {
        this.change("DisabledColor");

        this.disabledColor = color;

        return this;
    }

    /**
     * Set an icon ID drawn on the left side of the cycle button from McLib's
     * icon registry. An empty string removes the icon.
     *
     * <pre>{@code ui.cycle("Low", "High").icon("gear");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UICycleComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the cycle button icon as RGB
     * hex integers.
     *
     * <pre>{@code ui.cycle("Low", "High").icon("gear").iconColors(0xffffff, 0xffaa00, 0x777777);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UICycleComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");
        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors of the cycle button as RGB
     * hex integers.
     *
     * <pre>{@code ui.cycle("Low", "High").borderColors(0x555555, 0xffffff, 0x333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UICycleComponent borderColors(int normal, int hover, int disabled)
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
     * <pre>{@code ui.cycle("Low", "High").borderColors(0x555555, 0xffffff, 0x333333).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UICycleComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the cycle button background and
     * border. Values are clamped to the range from {@code 0} to {@code 32};
     * {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.cycle("Low", "High").background(0x3a4a5a).borderColor(0x555555).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UICycleComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the icon size in pixels. Values are clamped to {@code 4..48}.
     *
     * <pre>{@code ui.cycle("Low", "High").icon("gear").iconSize(16);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UICycleComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(48, size));

        return this;
    }

    /**
     * Create the underlying client-side McLib {@link GuiCirculateElement} for
     * the given Minecraft client and UI context.
     *
     * <p>Every value is converted into a colored text label using
     * {@link TextUtils#processColoredText(String)}. If the values list is
     * empty, a single empty label is added so the widget stays valid. Whenever
     * the player cycles the element, the selected string and its index are
     * written into the UI context data under {@code id} and
     * {@code id + ".index"} (when the ID is not empty), and the component is
     * marked dirty according to its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Sunny", "Rainy", "Stormy").id("weather");
     *
     *     cycle.selected(0);
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "weather")
     *     {
     *         c.send("Weather set to " + data.getString("weather") + " (index " + data.getInt("weather.index") + ")");
     *     }
     * }
     * }</pre>
     *
     * @param client the Minecraft client instance used to construct the widget
     * @param context the UI context used to apply base properties and register the element
     * @return the created and configured GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledCycleElement button = new StyledCycleElement(mc, b ->
        {
            int index = b.getValue();

            if (!this.id.isEmpty())
            {
                String value = index >= 0 && index < this.values.size() ? this.values.get(index) : "";

                if (value == null)
                {
                    value = "";
                }

                context.data.putString(this.id, value);
                context.data.putInt(this.id + ".index", index);
                context.dirty(this.id, this.updateDelay);
            }
        });

        button.background = this.background;
        button.hoverBackground = this.hoverBackground;
        button.disabledBackground = this.disabledBackground;
        button.textColor = this.textColor;
        button.hoverColor = this.hoverColor;
        button.disabledColor = this.disabledColor;
        this.applyStyle(button);

        if (this.background != null)
        {
            button.color(this.background);
        }

        this.addLabels(button);
        button.setValue(this.safeIndex(this.selected, button.getLabels().size()));

        return this.apply(button, context);
    }

    /**
     * Apply a changed property to the underlying client-side
     * {@link GuiCirculateElement}.
     *
     * <p>When {@code "Values"} changes, the label list is rebuilt from the
     * current values while preserving the currently displayed index whenever
     * it remains valid. When {@code "Selected"} changes, the widget selection
     * is set to the sanitized index. When a style property such as
     * {@code "Background"}, {@code "HoverBackground"}, {@code "DisabledBackground"},
     * {@code "TextColor"}, {@code "HoverColor"} or {@code "DisabledColor"}
     * changes, the corresponding color field on the widget is updated for the
     * next repaint. All other properties are delegated to the base component
     * implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *
     *     cycle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "quality")
     *     {
     *         // The client applies the changed "Values" and "Selected" properties
     *         uiContext.get("quality").values("Fast", "Balanced").selected(1);
     *         uiContext.sendToPlayer();
     *     }
     * }
     * }</pre>
     *
     * @param context the UI context used to apply the property
     * @param key the name of the changed property
     * @param element the GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (!(element instanceof StyledCycleElement button))
        {
            return;
        }

        if (key.equals("Values"))
        {
            int index = button.getValue();

            button.getLabels().clear();
            this.addLabels(button);
            button.setValue(this.safeIndex(index, button.getLabels().size()));
        }
        else if (key.equals("Selected"))
        {
            button.setValue(this.safeIndex(this.selected, button.getLabels().size()));
        }
        else if (key.equals("Background"))
        {
            button.background = this.background;

            if (this.background != null)
            {
                button.color(this.background);
            }
        }
        else if (key.equals("HoverBackground"))
        {
            button.hoverBackground = this.hoverBackground;
        }
        else if (key.equals("DisabledBackground"))
        {
            button.disabledBackground = this.disabledBackground;
        }
        else if (key.equals("TextColor"))
        {
            button.textColor = this.textColor;
        }
        else if (key.equals("HoverColor"))
        {
            button.hoverColor = this.hoverColor;
        }
        else if (key.equals("DisabledColor"))
        {
            button.disabledColor = this.disabledColor;
        }
        else
        {
            this.applyStyle(button);
        }
    }

    /**
     * Copy additional icon and border style fields onto the styled cycle
     * element.
     *
     * @param button styled cycle button element
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyStyle(StyledCycleElement button)
    {
        button.icon = this.icon == null ? "" : this.icon;
        button.iconColor = this.iconColor;
        button.hoverIconColor = this.hoverIconColor;
        button.disabledIconColor = this.disabledIconColor;
        button.borderColor = this.borderColor;
        button.hoverBorderColor = this.hoverBorderColor;
        button.disabledBorderColor = this.disabledBorderColor;
        button.borderThickness = Math.max(1, this.borderThickness);
        button.radius = Math.max(0, Math.min(32, this.radius));
        button.iconSize = Math.max(4, Math.min(48, this.iconSize));
    }

    /**
     * Populate the given NBT compound with this component's current data under
     * its ID.
     *
     * <p>After populating base component data, when the component has a
     * non-empty ID, the selected string value is written under {@code id} and
     * the selected zero-based index is written under {@code id + ".index"}.
     * If the selected index is {@code null} or out of range, an empty string
     * and index {@code 0} are written instead.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *     var tag = mappet.createCompound();
     *
     *     cycle.selected(1);
     *     cycle.populateData(tag.getNbtCompound());
     *     c.send("Value: " + tag.getString("quality") + ", index: " + tag.getInt("quality.index"));
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag the NBT compound to populate with component data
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
                String selectedValue = this.values.get(this.selected);

                value = selectedValue == null ? "" : selectedValue;
                index = this.selected;
            }

            tag.putString(this.id, value);
            tag.putInt(this.id + ".index", index);
        }
    }

    /**
     * Serialize this cycle component's state into the given NBT compound.
     *
     * <p>In addition to the base component properties, the {@code "Values"}
     * key always receives an {@link NbtList} of {@link NbtString} entries and
     * the {@code "Selected"} key receives the selected index as an integer when
     * it is not {@code null}. Optional style properties
     * ({@code "Background"}, {@code "HoverBackground"},
     * {@code "DisabledBackground"}, {@code "TextColor"}, {@code "HoverColor"}
     * and {@code "DisabledColor"}) are written only when their corresponding
     * color fields are not {@code null}; the corner radius is always written
     * under the {@code "Radius"} key.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *     var tag = mappet.createCompound();
     *
     *     cycle.selected(1);
     *     cycle.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag the NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        NbtList list = new NbtList();

        for (String value : this.values)
        {
            list.add(NbtString.of(value == null ? "" : value));
        }

        tag.put("Values", list);

        if (this.selected != null)
        {
            tag.putInt("Selected", this.selected);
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

        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }

        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }

        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }
        if (this.icon != null && !this.icon.isEmpty())
        {
            tag.putString("Icon", this.icon);
        }
        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        if (this.hoverIconColor != null)
        {
            tag.putInt("HoverIconColor", this.hoverIconColor);
        }
        if (this.disabledIconColor != null)
        {
            tag.putInt("DisabledIconColor", this.disabledIconColor);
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
        tag.putInt("IconSize", this.iconSize);
    }

    /**
     * Deserialize this cycle component's state from the given NBT compound.
     *
     * <p>Base component properties are restored first. When the compound
     * contains {@code "Values"}, the current values list is replaced with the
     * strings from that list. When it contains {@code "Selected"}, the selected
     * index is restored as an integer. Optional style colors, including the
     * {@code "Radius"} corner radius, are restored when their corresponding
     * keys are present. Missing keys leave the corresponding field unchanged,
     * which allows partial UI updates from the server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var cycle = ui.cycle("Low", "Medium", "High").id("quality");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addString("Fast");
     *     values.addString("Balanced");
     *     values.addString("Fancy");
     *     tag.setInt("Selected", 2);
     *
     *     cycle.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded options: " + cycle.getValues());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag the NBT compound to read this component's data from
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

        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }

        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }

        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }

        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }

        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("HoverIconColor"))
        {
            this.hoverIconColor = tag.getInt("HoverIconColor");
        }
        if (tag.contains("DisabledIconColor"))
        {
            this.disabledIconColor = tag.getInt("DisabledIconColor");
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
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(4, Math.min(48, tag.getInt("IconSize")));
        }
    }

    /**
     * Client-side {@link GuiCirculateElement} subclass that applies optional
     * normal, hover and disabled styling while preserving McLib's default
     * rendering when no colors are configured.
     */
    private static class StyledCycleElement extends GuiCirculateElement
    {
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer textColor;
        public Integer hoverColor;
        public Integer disabledColor;
        public String icon = "";
        public Integer iconColor;
        public Integer hoverIconColor;
        public Integer disabledIconColor;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 0;
        public int iconSize = 12;

        private Integer paintBackground;
        private Integer paintTextColor;

        StyledCycleElement(MinecraftClient mc, Consumer<GuiCirculateElement> callback)
        {
            super(mc, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            Integer exactBackground = null;
            Integer exactTextColor = null;

            if (disabled)
            {
                exactBackground = this.disabledBackground != null ? this.disabledBackground : this.background;
                exactTextColor = this.disabledColor != null ? this.disabledColor : this.textColor;
            }
            else if (hovered)
            {
                exactBackground = this.hoverBackground;
                exactTextColor = this.hoverColor != null ? this.hoverColor : this.textColor;
            }
            else
            {
                exactBackground = this.background;
                exactTextColor = this.textColor;
            }

            boolean oldCustom = this.custom;
            int oldCustomColor = this.customColor;
            Integer oldPaintBackground = this.paintBackground;
            Integer oldPaintTextColor = this.paintTextColor;

            if (exactBackground != null)
            {
                this.custom = true;
                this.customColor = exactBackground & 0xFFFFFF;
            }
            else if (this.background != null)
            {
                this.custom = true;
                this.customColor = this.background & 0xFFFFFF;
            }

            this.paintBackground = exactBackground;
            this.paintTextColor = exactTextColor;

            try
            {
                super.draw(context);
            }
            finally
            {
                this.custom = oldCustom;
                this.customColor = oldCustomColor;
                this.paintBackground = oldPaintBackground;
                this.paintTextColor = oldPaintTextColor;
            }
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, disabled, hovered);
            DrawContext draw = context.drawContext;

            if (border != null)
            {
                int fill = this.paintBackground != null ? GuiUIUtils.solidRgb(this.paintBackground) : 0xff000000;

                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), fill, this.radius);
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    GuiUIUtils.solidRgb(border), Math.max(1, this.borderThickness), this.radius);
            }
            else
            {
                int background;

                if (this.paintBackground != null)
                {
                    background = 0xFF000000 | (this.paintBackground & 0xFFFFFF);
                }
                else
                {
                    background = -16777216 + (this.custom ? this.customColor : McLib.primaryColor.get().intValue());

                    if (this.hover)
                    {
                        background = ColorUtils.multiplyColor(background, 0.85F);
                    }
                }

                if (McLib.enableBorders.get())
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        0xff000000, this.radius);
                    GuiUIUtils.fillRounded(draw, this.area.x + 1, this.area.y + 1, this.area.ex() - 1,
                        this.area.ey() - 1, background, Math.max(0, this.radius - 1));
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        background, this.radius);
                }
            }

            String label = this.getLabel();
            int text = this.paintTextColor != null ? this.paintTextColor : (this.hover ? 16777120 : 16777215);
            int left = this.area.x + 4;
            int right = this.area.ex() - 4;
            int centerY = this.area.my();

            if (this.icon != null && !this.icon.isEmpty())
            {
                Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                    this.disabledIconColor, disabled, hovered);
                int iconColor = iconState != null ? iconState : text;
                int size = Math.max(4, Math.min(48, this.iconSize));

                GuiUIUtils.drawIcon(context, this.icon, left + size / 2, centerY, size, iconColor);
                left += size + 4;
            }

            int width = GuiDraw.textWidth(this.font, label);
            int x = left + Math.max(0, (right - left - width) / 2);
            int y = centerY - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, label, x, y, text, true);
            GuiDraw.drawLockedArea(this);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void addLabels(GuiCirculateElement button)
    {
        if (this.values.isEmpty())
        {
            button.addLabel(IKey.str(""));

            return;
        }

        for (String value : this.values)
        {
            String text = value == null ? "" : value;

            button.addLabel(IKey.str(TextUtils.processColoredText(text)));
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private int safeIndex(Integer index, int size)
    {
        if (index == null || size <= 0 || index < 0 || index >= size)
        {
            return 0;
        }

        return index;
    }
}
