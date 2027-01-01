package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.ITextColoring;
import mchorse.mclib.utils.TextUtils;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Base class for UI components that display a label, such as labels, toggles,
 * buttons, text boxes and text areas.
 *
 * <p>Provides shared label text, optional text color, hover and disabled text
 * colors, text shadow settings, and background toggling for input and button
 * components. Hover and disabled colors are nullable and only override the
 * normal text color when they are explicitly set.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var title = ui.label("Settings");
 *     var toggle = ui.toggle("God mode");
 *
 *     title.color(0xffffcc00).label("Player settings");
 *     title.rxy(0.5, 0.25).wh(160, 20).anchor(0.5);
 *
 *     toggle.id("god");
 *     toggle.color(0xffffff);
 *     toggle.rxy(0.5, 0.4).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getSubject().getUIContext().getData();
 *
 *     c.send("God mode: " + data.getBoolean("god"));
 * }
 * }</pre>
 *
 * <p>Hover, disabled and shadow styling can be combined on any label-based
 * component:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var button = ui.button("Start").id("button");
 *
 *     button.color(0xffffff).hoverColor(0xffffcc).disabledColor(0x888888).shadow(false);
 *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public abstract class UILabelBaseComponent extends UIComponent
{
    public String label = "";

    /**
     * Optional text color (RGB hex) used while the mouse cursor hovers over
     * this component. When {@code null}, the normal text color is used.
     */
    public Integer hoverColor;

    /**
     * Optional text color (RGB hex) used while this component is disabled.
     * When {@code null}, the normal text color is used.
     */
    public Integer disabledColor;

    private Integer color;
    private boolean textShadow = true;

    protected boolean hasBackground = true;

    /**
     * Change text color of this component by providing hex RGB.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set label's text color to toxic green
     *    uiContext.get("component").color(0x00ff00);
     * }</pre>
     */
    public UILabelBaseComponent color(int color)
    {
        return this.color(color, true);
    }

    /**
     * Change text color of this component by providing hex RGB.
     * Optionally enable text shadow.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set label's text color to black (and without text shadow)
     *    uiContext.get("component").color(0x000000, false);
     * }</pre>
     */
    public UILabelBaseComponent color(int color, boolean shadow)
    {
        boolean sameColor = this.color != null && this.color == color;
        boolean sameShadow = this.textShadow == shadow;

        if (!sameColor && !sameShadow)
        {
            this.change("Color", "TextShadow");
            this.color = color;
            this.textShadow = shadow;
        }
        else if (!sameColor)
        {
            this.change("Color");
            this.color = color;
        }
        else if (!sameShadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Enable or disable the drop shadow behind this component's text.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.color(0xffffff).shadow(false);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param shadow {@code true} to draw a text shadow, {@code false} to draw flat text
     * @return this component
     */
    public UILabelBaseComponent shadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set the text color (RGB hex) used while the mouse cursor hovers over
     * this component. When no hover color is set, the component keeps its
     * normal text color while hovered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.hoverColor(0xffffff).disabledColor(0x888888).shadow(false);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").hoverColor(0xffff00);
     * }</pre>
     *
     * @param color hover text color as an RGB hex integer
     * @return this component
     */
    public UILabelBaseComponent hoverColor(int color)
    {
        if (this.hoverColor == null || this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }

        return this;
    }

    /**
     * Set the text color (RGB hex) used while this component is disabled
     * through {@link #enabled(boolean)} with {@code false}. When no disabled
     * color is set, the component keeps its normal text color when disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.hoverColor(0xffffff).disabledColor(0x888888).shadow(false);
     *     button.enabled(false);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").disabledColor(0x555555);
     * }</pre>
     *
     * @param color disabled text color as an RGB hex integer
     * @return this component
     */
    public UILabelBaseComponent disabledColor(int color)
    {
        if (this.disabledColor == null || this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }

        return this;
    }

    /**
     * Set label for label, toggle and text UI components, or change
     * the input value for textbox and textarea components.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Assuming that title is a label UI component
     *    uiContext.get("title").label("Application form");
     *
     *    // Assuming that prerequisites is a text UI component
     *    uiContext.get("prerequisites").label("This is an application form for enrolling into H.P. Lovecraft's book club.\n\n* - are required fields");
     *
     *    // Assuming that fullname is a textbox UI component
     *    uiContext.get("fullname").label("John Smith");
     *
     *    // Assuming that description is a textarea UI component
     *    uiContext.get("description").label("I'm John Smith, I'm from Alaska, and I like fishing.");
     *
     *    // Assuming that adult is a toggle UI component
     *    uiContext.get("adult").label("Adult");
     * }</pre>
     */
    public UILabelBaseComponent label(String label)
    {
        if (this.label == null ? label != null : !this.label.equals(label))
        {
            this.change("Label");
            this.label = label;
        }

        return this;
    }

    @DiscardMethod
    protected String getLabel()
    {
        return TextUtils.processColoredText(this.label);
    }

    /**
     * Apply this component's text color and text shadow settings to the given
     * GUI element when it supports text coloring, then apply all base UI
     * component properties and return the element.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello, " + c.getSubject().getName() + "!");
     *
     *     label.color(0x00ff00, true);
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello, " + c.getPlayer().getName() + "!");
     *
     *     label.color(0x00ff00, true);
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param element GUI element to configure
     * @param context UI context used to apply the component
     * @return the configured GUI element
     */
    @Override
    @Environment(EnvType.CLIENT)
    public GuiElement apply(GuiElement element, UIContext context)
    {
        if (element instanceof ITextColoring && (this.color != null || !this.textShadow))
        {
            ((ITextColoring) element).setColor(this.getTextColorValue(), this.textShadow);
        }

        return super.apply(element, context);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if ((key.equals("Color") || key.equals("TextShadow")) && element instanceof ITextColoring)
        {
            ((ITextColoring) element).setColor(this.getTextColorValue(), this.textShadow);
        }
        else if (key.equals("HasBackground"))
        {
            if (element instanceof mchorse.mclib.client.gui.framework.elements.input.GuiTextElement textbox)
            {
                textbox.background(this.hasBackground);
            }
            else if (element instanceof mchorse.mappet.client.gui.utils.text.GuiMultiTextElement<?> textarea)
            {
                textarea.background(this.hasBackground);
            }
            else if (element instanceof mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement button)
            {
                button.background(this.hasBackground);
            }
        }
    }

    /**
     * Internal helper that returns the configured normal text color, or white
     * when no color was set on this component.
     *
     * @return normal text color as an RGB hex integer
     */
    @DiscardMethod
    protected int getTextColorValue()
    {
        return this.color != null ? this.color : 0xffffff;
    }

    /**
     * Internal helper that returns whether text shadow is enabled.
     *
     * @return {@code true} if text shadow is enabled
     */
    @DiscardMethod
    protected boolean getTextShadowValue()
    {
        return this.textShadow;
    }

    /**
     * Internal helper that resolves the text color for the given interaction
     * state, preferring the disabled color when disabled and the hover color
     * while hovered, falling back to the normal text color.
     *
     * @param enabled whether the element is enabled
     * @param hover whether the mouse cursor is hovering over the element
     * @return resolved text color as an RGB hex integer
     */
    @DiscardMethod
    protected int resolveTextColor(boolean enabled, boolean hover)
    {
        if (!enabled && this.disabledColor != null)
        {
            return this.disabledColor;
        }

        if (hover && this.hoverColor != null)
        {
            return this.hoverColor;
        }

        return this.getTextColorValue();
    }

    /**
     * Serialize this component's label text, optional color, hover color,
     * disabled color, text shadow and background flag into the given NBT
     * compound, along with all base UI component properties.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Serialized label").color(0x00ff00, false);
     *     var tag = mappet.createCompound();
     *
     *     label.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Serialized label").color(0x00ff00, false);
     *     var tag = mappet.createCompound();
     *
     *     label.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Label", this.label);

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

        tag.putBoolean("TextShadow", this.textShadow);

        tag.putBoolean("HasBackground", this.hasBackground);
    }

    /**
     * Read this component's label text, color, hover color, disabled color,
     * text shadow and background flag from the given NBT compound, along with
     * base UI component properties, when those keys are present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Label", "Restored label");
     *     tag.setInt("Color", 0x00ff00);
     *     tag.setBoolean("TextShadow", false);
     *     label.deserializeNBT(tag.getNbtCompound());
     *     c.send("Restored label: " + label.label);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Label", "Restored label");
     *     tag.setInt("Color", 0x00ff00);
     *     tag.setBoolean("TextShadow", false);
     *     label.deserializeNBT(tag.getNbtCompound());
     *     c.send("Restored label: " + label.label);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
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

        if (tag.contains("HasBackground"))
        {
            this.hasBackground = tag.getBoolean("HasBackground");
        }
    }
}