package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Text UI component.
 *
 * <p>This component allows you to input lots of text. This text can have multiple lines
 * and MinecraftClient's formatting using "[" symbol instead of section field. Beside that
 * this text component is resizable inside of column and row elements so it should
 * work perfectly with layouts.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#text(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var scroll = ui.column(5, 10);
 *
 *        scroll.getCurrent().scroll().rxy(0.5, 0.5).w(200).rh(0.8).anchor(0.5);
 *
 *        var text = scroll.text("Lorem ipsum dolor sit amet,\n\n" +
 *            "consectetur adipiscing elit. Nullam sit amet luctus tellus. Sed posuere, orci quis vehicula mattis, orci nulla malesuada nunc, in mattis mi urna a quam. Mauris malesuada tempus molestie. Pellentesque in est quam. Sed iaculis dictum bibendum. Cras eleifend varius ligula, id luctus arcu ultricies a. Nam tincidunt mauris eu ligula sodales faucibus sed ut eros. Phasellus consectetur nec magna quis fermentum. Donec quis mauris tristique neque suscipit placerat. Etiam id laoreet ante. Maecenas finibus nec augue vitae convallis.\n\n" +
 *            "Donec at tortor nibh. Nunc quis nulla justo. Vestibulum lacinia quis sapien at euismod. Curabitur sed maximus sapien. Fusce sed dui at lectus venenatis volutpat ac ac sapien. Cras at tortor pellentesque, finibus nulla vitae, tristique ligula. Etiam porta elementum justo. Cras facilisis rutrum mauris ac consectetur. Aliquam ipsum dolor, accumsan et lacus malesuada, volutpat pretium odio. Donec sed purus vulputate, auctor nulla in, sagittis ipsum. Nam dolor tortor, consequat sit amet eleifend at, imperdiet at ligula. Aenean blandit sem sit amet ex vehicula consequat. Etiam feugiat condimentum sem, eget imperdiet augue mattis quis.");
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 */
public class UITextComponent extends UILabelBaseComponent
{
    public float textAnchor;

    /**
     * Change text's anchor point which determines where text will
     * be rendered relative to component's frame horizontally.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the text's content in the center of its frame
     *    uiContext.get("text").textAnchor(0.5);
     * }</pre>
     */
    public UITextComponent textAnchor(float anchor)
    {
        this.change("TextAnchor");

        this.textAnchor = anchor;

        return this;
    }

    /**
     * Create the client-side GUI widget for this text component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created text widget uses this
     * component's label and horizontal anchor and then receives the remaining
     * component properties. You normally create text components through
     * {@link IMappetUIBuilder#text(String)} instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Hello, world!").id("message");
     *
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Hello, world!").id("message");
     *
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply this component's properties
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        return this.apply(new GuiText(mc).text(this.getLabel()).anchorX(this.textAnchor), context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (key.equals("Label"))
        {
            ((GuiText) element).text(this.getLabel());
        }
        else if (key.equals("TextAnchor"))
        {
            ((GuiText) element).anchorX(this.textAnchor);
        }
    }

    /**
     * Serialize this text component's properties into the given NBT compound,
     * writing its horizontal text anchor under the {@code "TextAnchor"} key. Used
     * internally when the UI is sent between the server and client or stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Centered text").id("message");
     *
     *     // TextAnchor is serialized with the component's other properties
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Centered text").id("message");
     *
     *     // TextAnchor is serialized with the component's other properties
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putFloat("TextAnchor", this.textAnchor);
    }

    /**
     * Deserialize this text component's properties from the given NBT compound,
     * restoring its horizontal text anchor from the {@code "TextAnchor"} key when
     * present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext != null && uiContext.getLast() === "center")
     *     {
     *         uiContext.get("message").textAnchor(0.5);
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
     *     if (uiContext != null && uiContext.getLast() === "center")
     *     {
     *         uiContext.get("message").textAnchor(0.5);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("TextAnchor"))
        {
            this.textAnchor = tag.getFloat("TextAnchor");
        }
    }
}
