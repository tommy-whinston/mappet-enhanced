package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.text.GuiMultiTextElement;
import mchorse.mappet.client.gui.utils.text.TextLine;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Text area UI component.
 *
 * <p>This component allows users to input multiple lines of text (for single-line
 * input use {@link UITextboxComponent} component). This could be used to let players
 * input a multi-line description about themselves.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the multi-line string that user typed into the component.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#textarea(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var s = c.getSubject();
 *        var story = s.getStates().getString("story");
 *        var ui = mappet.createUI(c, "handler").background();
 *        var textarea = ui.textarea(story).id("textarea").tooltip("Tell us your story...");
 *
 *        // Don't send updates too often, only half a second after the player
 *        // stopped typing into a text area
 *        textarea.updateDelay(500);
 *        textarea.rxy(0.5, 0.5).wh(300, 200).anchor(0.5);
 *        s.openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "textarea")
 *        {
 *            // Write down the input
 *            c.getSubject().getStates().putString("story", data.getString("textarea"));
 *        }
 *    }
 * }</pre>
 */
public class UITextareaComponent extends UILabelBaseComponent
{
    /**
     * Disable textarea's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textarea").noBackground();
     * }</pre>
     */
    public UITextareaComponent noBackground()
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
            ((GuiMultiTextElement) element).setText(this.label);
        }
    }

    /**
     * Create the client-side GUI widget for this text area component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created multi-line text editor
     * writes its contents into the UI context's data under this component's ID
     * when the player edits it. You normally create text areas through
     * {@link IMappetUIBuilder#textarea(String)} instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Type your notes here...").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Type your notes here...").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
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
        GuiMultiTextElement<TextLine> element = new GuiMultiTextElement<TextLine>(mc, (t) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putString(this.id, t);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.wrap().setText(this.label);
        element.background(this.hasBackground);

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If this
     * text area has an ID, its initial text is written under that ID so the handler
     * script receives the default value when the UI is opened with default data
     * population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Default notes").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     c.send("Notes: " + uiContext.getData().getString("notes"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Default notes").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     c.send("Notes: " + uiContext.getData().getString("notes"));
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
}
