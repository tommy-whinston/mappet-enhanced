package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Dropdown list UI component.
 *
 * <p>This component displays a button built on McLib's
 * {@link GuiButtonElement} that shows the currently selected option from a
 * list of strings. Clicking the button opens an McLib
 * {@link GuiSimpleContextMenu} containing every available option; the
 * currently selected option is marked with the {@link Icons#SAVED} icon while
 * the remaining options are displayed as plain text. Choosing an option
 * updates the button label, stores the new selection and notifies the handler
 * script.</p>
 *
 * <p>When the component has a non-empty ID, selecting an option writes the
 * chosen string into the UI context data under the component's ID and writes
 * the zero-based selected index under {@code id + ".index"}. Both values are
 * also provided as default data through {@link #populateData(NbtCompound)}.
 * The selected index is always sanitized before being applied on the client,
 * so a {@code null}, negative, or out-of-range index safely falls back to the
 * first available option.</p>
 *
 * <p>This component is normally created with the {@code dropdown} builder
 * method on a UI builder obtained from {@code mappet.createUI(...)}. Values may
 * contain Minecraft text formatting codes using the {@code §} character, which
 * are processed before the label or menu entry is displayed.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var dropdown = ui.dropdown(["Peaceful", "Normal", "Hard"]).id("difficulty");
 *
 *     dropdown.selected(1);
 *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
public class UIDropdownComponent extends UIComponent
{
    /**
     * The list of string values available in the dropdown menu.
     */
    public List<String> values = new ArrayList<String>();

    /**
     * The zero-based index of the initially selected value, or {@code null} to
     * let the component fall back to the first available option.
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
     * The button label text color in the normal state as an RGB integer, or
     * {@code null} to use McLib's default text color.
     */
    public Integer color;

    /**
     * The button label text color while the cursor hovers over the button as an
     * RGB integer, or {@code null} to keep using the normal text color.
     */
    public Integer hoverColor;

    /**
     * The button label text color while the component is disabled through
     * {@code enabled(false)} as an RGB integer, or {@code null} to keep using
     * the normal text color.
     */
    public Integer disabledColor;

    /**
     * Whether the button label is drawn with a text shadow, or {@code null} to
     * keep McLib's default (shadow enabled).
     */
    public Boolean textShadow;

    /**
     * Replace the available options of this dropdown component with the given
     * varargs values and mark the {@code "Values"} property as changed.
     *
     * <p>The previously selected index is preserved on the client when it is
     * still within the bounds of the new list; otherwise the first option is
     * displayed. Null entries are stored as empty strings so the widget never
     * fails while rendering.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
     * @param values the new string values to display in the dropdown
     * @return this component for chaining
     */
    public UIDropdownComponent values(String... values)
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
     * Replace the available options of this dropdown component with the given
     * list and mark the {@code "Values"} property as changed.
     *
     * <p>The list is copied into this component, so later modifications to the
     * passed list do not affect the component. The selected index is kept when
     * it is still within the bounds of the new list and otherwise falls back
     * to the first option on the client.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
     * @param values the list of new string values to display in the dropdown
     * @return this component for chaining
     */
    public UIDropdownComponent values(List<String> values)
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
     * Get the current list of options available in this dropdown component.
     *
     * <p>The returned list is the live internal list, so it can be inspected
     * from a script to display the available options. Prefer
     * {@link #values(String...)} or {@link #values(List)} when modifying the
     * options so that the client UI is updated as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.send("Available options: " + dropdown.getValues());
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
     * Set the currently selected option index and mark the {@code "Selected"}
     * property as changed.
     *
     * <p>The index is zero-based. When the property is applied on the client
     * (or when the component is created), the index is validated against the
     * current values list and falls back to the first option when it is
     * negative, {@code null}, or beyond the last option.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Peaceful", "Normal", "Hard"]).id("difficulty");
     *
     *     // Select the second option ("Normal")
     *     dropdown.selected(1);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
     *         // Reset the dropdown to the first option after a change
     *         uiContext.get("difficulty").selected(0);
     *     }
     * }
     * }</pre>
     *
     * @param selected the zero-based index of the option to select
     * @return this component for chaining
     */
    public UIDropdownComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set the dropdown button's background color in its normal, non-hovered
     * state. The color is provided as an RGB hex integer. Calling this method
     * from a handler updates the button after the changes are synced to the
     * client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
    public UIDropdownComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the dropdown button's background color while the mouse cursor hovers
     * over it. The color is provided as an RGB hex integer. When not set, the
     * button keeps using its normal background with McLib's hover shading.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a).hoverBackground(0x4f6378);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
    public UIDropdownComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the dropdown button's background color while the component is
     * disabled through {@link #enabled(boolean)} with {@code false}. The color
     * is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a).disabledBackground(0x2a2a2a).enabled(false);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
    public UIDropdownComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the dropdown button's label text color in its normal state. The color
     * is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a).color(0xffffff);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the text color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").color(0xffdd88);
     * }</pre>
     *
     * @param color label text color as an RGB hex integer
     * @return this component
     */
    public UIDropdownComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Set the dropdown button's label text color while the mouse cursor hovers
     * over it. The color is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a).color(0xffffff).hoverColor(0xffdd88);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
    public UIDropdownComponent hoverColor(int color)
    {
        this.change("HoverColor");

        this.hoverColor = color;

        return this;
    }

    /**
     * Set the dropdown button's label text color while the component is
     * disabled through {@link #enabled(boolean)} with {@code false}. The color
     * is provided as an RGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.background(0x3a4a5a).color(0xffffff).disabledColor(0x888888).enabled(false);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
    public UIDropdownComponent disabledColor(int color)
    {
        this.change("DisabledColor");

        this.disabledColor = color;

        return this;
    }

    /**
     * Enable or disable the drop shadow behind the dropdown button's label.
     * Passing {@code false} renders the text without a shadow; McLib draws a
     * shadow by default.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.color(0xffffff).shadow(false);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the text shadow from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("quality").shadow(false);
     * }</pre>
     *
     * @param shadow whether the button label should be drawn with a shadow
     * @return this component
     */
    public UIDropdownComponent shadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Create the underlying client-side McLib {@link GuiButtonElement} for
     * the given Minecraft client and UI context.
     *
     * <p>The button initially displays the option matching
     * {@link #selected}, or the first available option (or an em dash when the
     * list is empty). Clicking the button builds a shadowed
     * {@link GuiSimpleContextMenu} with one action per value. The currently
     * selected option receives the {@link Icons#SAVED} icon and other options
     * are rendered as plain text. Picking an option updates the button label
     * and, when the component has an ID, writes the selected string and its
     * index under {@code id} and {@code id + ".index"} in the UI context data
     * before marking the component dirty according to its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Sunny", "Rainy", "Stormy"]).id("weather");
     *
     *     dropdown.selected(0);
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
        StyledButtonElement button = new StyledButtonElement(mc, IKey.str(this.currentLabel()), b ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc).shadow();
            int currentIndex = this.safeIndex(this.selected, this.values.size());

            for (int i = 0, c = this.values.size(); i < c; i++)
            {
                int index = i;
                String value = this.values.get(i);
                String text = value == null ? "" : value;
                IKey label = IKey.str(TextUtils.processColoredText(text));
                Runnable action = () ->
                {
                    this.selected = index;
                    b.label = IKey.str(TextUtils.processColoredText(text));

                    if (!this.id.isEmpty())
                    {
                        context.data.putString(this.id, text);
                        context.data.putInt(this.id + ".index", index);
                        context.dirty(this.id, this.updateDelay);
                    }
                };

                if (index == currentIndex)
                {
                    menu.action(Icons.SAVED, label, action);
                }
                else
                {
                    menu.action(label, action);
                }
            }

            GuiContext guiContext = GuiBase.getCurrent();

            if (guiContext != null && !guiContext.hasContextMenu())
            {
                guiContext.setContextMenu(menu);
            }
        });

        button.backgroundColor = this.background;
        button.hoverBackgroundColor = this.hoverBackground;
        button.disabledBackgroundColor = this.disabledBackground;
        button.normalTextColor = this.color;
        button.hoverTextColor = this.hoverColor;
        button.disabledTextColor = this.disabledColor;

        if (this.textShadow != null)
        {
            button.textShadow = this.textShadow;
        }

        return this.apply(button, context);
    }

    /**
     * Apply a changed property to the underlying client-side
     * {@link GuiButtonElement}.
     *
     * <p>When either {@code "Values"} or {@code "Selected"} changes, the button
     * label is refreshed from the current selection, falling back to the first
     * option or an em dash when appropriate. When a style property such as
     * {@code "Background"}, {@code "HoverBackground"}, {@code "DisabledBackground"},
     * {@code "Color"}, {@code "HoverColor"}, {@code "DisabledColor"} or
     * {@code "TextShadow"} changes, the corresponding style field on the widget
     * is updated for the next repaint. All other properties are delegated to
     * the base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *
     *     dropdown.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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

        if (!(element instanceof StyledButtonElement button))
        {
            return;
        }

        if (key.equals("Values") || key.equals("Selected"))
        {
            button.label = IKey.str(this.currentLabel());
        }
        else if (key.equals("Background"))
        {
            button.backgroundColor = this.background;
        }
        else if (key.equals("HoverBackground"))
        {
            button.hoverBackgroundColor = this.hoverBackground;
        }
        else if (key.equals("DisabledBackground"))
        {
            button.disabledBackgroundColor = this.disabledBackground;
        }
        else if (key.equals("Color"))
        {
            button.normalTextColor = this.color;
        }
        else if (key.equals("HoverColor"))
        {
            button.hoverTextColor = this.hoverColor;
        }
        else if (key.equals("DisabledColor"))
        {
            button.disabledTextColor = this.disabledColor;
        }
        else if (key.equals("TextShadow"))
        {
            if (this.textShadow != null)
            {
                button.textShadow = this.textShadow;
            }
        }
    }

    /**
     * Populate the given NBT compound with this dropdown component's current
     * selection under its ID.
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
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *     var tag = mappet.createCompound();
     *
     *     dropdown.selected(1);
     *     dropdown.populateData(tag.getNbtCompound());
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
     * Serialize this dropdown component's state into the given NBT compound.
     *
     * <p>In addition to the base component properties, the {@code "Values"}
     * key always receives an {@link NbtList} of {@link NbtString} entries and
     * the {@code "Selected"} key receives the selected index as an integer when
     * it is not {@code null}. Optional style properties ({@code "Background"},
     * {@code "HoverBackground"}, {@code "DisabledBackground"}, {@code "Color"},
     * {@code "HoverColor"}, {@code "DisabledColor"} and {@code "TextShadow"})
     * are written only when their corresponding fields are not {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Low", "Medium", "High"]).id("quality");
     *     var tag = mappet.createCompound();
     *
     *     dropdown.selected(1);
     *     dropdown.serializeNBT(tag.getNbtCompound());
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

        if (this.color != null)
        {
            tag.putInt("Color", this.color);
        }

        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }

        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }

        if (this.textShadow != null)
        {
            tag.putBoolean("TextShadow", this.textShadow);
        }
    }

    /**
     * Deserialize this dropdown component's state from the given NBT compound.
     *
     * <p>Base component properties are restored first. When the compound
     * contains {@code "Values"}, the current values list is replaced with the
     * strings from that list. When it contains {@code "Selected"}, the selected
     * index is restored as an integer. Optional style properties are restored
     * when their corresponding keys are present. Missing keys leave the
     * corresponding field unchanged, which allows partial UI updates from the
     * server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Default"]).id("quality");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addString("Fast");
     *     values.addString("Balanced");
     *     values.addString("Fancy");
     *     tag.setInt("Selected", 2);
     *
     *     dropdown.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded options: " + dropdown.getValues());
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

        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }

        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }

        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }

        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
    }

    /**
     * Client-side {@link GuiButtonElement} subclass that temporarily swaps the
     * button's text and background colors in {@link #draw(GuiContext)} based on
     * whether the button is disabled or hovered, restoring the original fields
     * after rendering so click handling and the context menu are unaffected.
     */
    private static class StyledButtonElement extends GuiButtonElement
    {
        public Integer backgroundColor;
        public Integer hoverBackgroundColor;
        public Integer disabledBackgroundColor;
        public Integer normalTextColor;
        public Integer hoverTextColor;
        public Integer disabledTextColor;

        StyledButtonElement(MinecraftClient mc, IKey label, Consumer<GuiButtonElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);

            int oldTextColor = this.textColor;
            boolean oldCustom = this.custom;
            int oldCustomColor = this.customColor;

            Integer background = disabled ? this.disabledBackgroundColor : (hovered ? this.hoverBackgroundColor : this.backgroundColor);

            if (background == null)
            {
                background = this.backgroundColor;
            }

            if (background != null)
            {
                this.custom = true;
                this.customColor = background & 0xFFFFFF;
            }

            if (disabled && this.disabledTextColor != null)
            {
                this.textColor = this.disabledTextColor;
            }
            else if (hovered && this.hoverTextColor != null)
            {
                this.textColor = this.hoverTextColor;
            }
            else if (this.normalTextColor != null)
            {
                this.textColor = this.normalTextColor;
            }

            try
            {
                super.draw(context);
            }
            finally
            {
                this.textColor = oldTextColor;
                this.custom = oldCustom;
                this.customColor = oldCustomColor;
            }
        }
    }

    /**
     * Get the display label for the currently selected dropdown option,
     * processing any Minecraft color formatting codes.
     *
     * <p>Returns an em dash when the values list is empty, the first option
     * when the selected index is {@code null} or out of range, and otherwise
     * the option at the selected index.</p>
     *
     * @return processed label text for the current selection
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected String currentLabel()
    {
        if (this.values.isEmpty())
        {
            return "—";
        }

        String value = this.values.get(this.safeIndex(this.selected, this.values.size()));

        return TextUtils.processColoredText(value == null ? "" : value);
    }

    /**
     * Sanitize a possibly {@code null} or out-of-range option index against
     * the given list size, returning {@code 0} when the index is invalid.
     *
     * @param index the index to validate
     * @param size the number of available options
     * @return a valid zero-based index, or {@code 0} when invalid
     */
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
