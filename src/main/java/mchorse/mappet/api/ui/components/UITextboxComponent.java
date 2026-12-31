package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Textbox UI component.
 *
 * <p>This component allows users to input a text line (for multi-line input
 * use {@link UITextareaComponent} component). This could be used to request
 * the player to input names.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the string that user typed into the component.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#textbox()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var textbox = ui.textbox().id("textbox").tooltip("Enter your name:");
 *
 *        textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "textbox")
 *        {
 *            c.getSubject().send("Your name is: " + data.getString("textbox"));
 *        }
 *    }
 * }</pre>
 */
public class UITextboxComponent extends UILabelBaseComponent
{
    public int maxLength = 32;

    /**
     * Change component's max length (how many character max can be inputted).
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textbox").maxLength(68);
     * }</pre>
     */
    public UITextboxComponent maxLength(int maxLength)
    {
        this.change("MaxLength");

        this.maxLength = maxLength;

        return this;
    }

    /**
     * Disable textbox's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textbox").noBackground();
     * }</pre>
     */
    public UITextboxComponent noBackground()
    {
        this.change("HasBackground");

        this.hasBackground = false;

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (key.equals("Label"))
        {
            ((GuiTextElement) element).setText(this.label);
        }
        else if (key.equals("MaxLength"))
        {
            ((GuiTextElement) element).field.setMaxStringLength(this.maxLength);
        }
    }

    /**
     * Create the client-side GUI widget for this textbox component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created text field uses this
     * component's max length, label and background, and writes the typed text
     * into the UI context's data under this component's ID. You normally create
     * textbox components through {@link IMappetUIBuilder#textbox(String, int)}
     * instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var textbox = ui.textbox("", 32).id("name").tooltip("Enter your name");
     *
     *     textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var textbox = ui.textbox("", 32).id("name").tooltip("Enter your name");
     *
     *     textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context that receives the typed text
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiTextElement element = new GuiTextElement(mc, this.maxLength, (t) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putString(this.id, t);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.setText(this.label);
        element.background(this.hasBackground);

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If
     * this textbox has an ID, its current text is written under that ID so the
     * handler script receives the default value when the UI is opened with
     * default data population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("Steve", 32).id("name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Name: " + data.getString("name"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("Steve", 32).id("name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getClient().getUIContext().getData();
     *
     *     c.send("Name: " + data.getString("name"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound representing the UI data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putString(this.id, this.label);
        }
    }

    /**
     * Serialize this textbox component's properties into the given NBT
     * compound, writing its maximum length under the {@code "MaxLength"} key.
     * Used internally when the UI is sent between the server and client or
     * stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("", 32).id("name");
     *
     *     // MaxLength is serialized with the component's other properties
     *     name.maxLength(68).rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("", 32).id("name");
     *
     *     // MaxLength is serialized with the component's other properties
     *     name.maxLength(68).rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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

        tag.putInt("MaxLength", this.maxLength);
    }

    /**
     * Deserialize this textbox component's properties from the given NBT
     * compound, restoring its maximum length from the {@code "MaxLength"} key
     * when present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "name")
     *     {
     *         uiContext.get("name").maxLength(68);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "name")
     *     {
     *         uiContext.get("name").maxLength(68);
     *     }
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

        if (tag.contains("MaxLength"))
        {
            this.maxLength = tag.getInt("MaxLength");
        }
    }
}
