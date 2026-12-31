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
 * <p>Provides shared label text, optional text color and text shadow settings,
 * and background toggling for input and button components.</p>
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
 */
public abstract class UILabelBaseComponent extends UIComponent
{
    public String label = "";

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
        this.change("Color", "TextShadow");

        this.color = color;
        this.textShadow = shadow;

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
        this.change("Label");

        this.label = label;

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
        if (element instanceof ITextColoring && this.color != null)
        {
            ((ITextColoring) element).setColor(this.color, this.textShadow);
        }

        return super.apply(element, context);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (key.equals("Color") && element instanceof ITextColoring)
        {
            ((ITextColoring) element).setColor(this.color, this.textShadow);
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
     * Serialize this component's label text, optional color, text shadow and
     * background flag into the given NBT compound, along with all base UI
     * component properties.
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

        tag.putBoolean("TextShadow", this.textShadow);

        tag.putBoolean("HasBackground", this.hasBackground);
    }

    /**
     * Read this component's label text, color, text shadow and background flag
     * from the given NBT compound, along with base UI component properties,
     * when those keys are present.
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