package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.api.ui.utils.GuiClick;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Click area component.
 *
 * <p>This component doesn't display anything but rather acts as a special
 * user input field. When an ID is assigned and users clicks on the component's
 * bounds, this component will be sending a NBT list containing 5 floats:</p>
 *
 * <ul>
 *     <li>Index <code>0</code> = X coordinate relative to click area's frame.</li>
 *     <li>Index <code>1</code> = Y coordinate relative to click area's frame.</li>
 *     <li>Index <code>2</code> = X factor (0..1) how far into the click area's width (<code>0</code> being left edge, <code>1</code> being the right edge).</li>
 *     <li>Index <code>3</code> = Y factor (0..1) how far into the click area's height (<code>0</code> being top edge, <code>1</code> being the bottom edge).</li>
 *     <li>Index <code>4</code> = Mouse button (<code>0</code> is left button, <code>1</code> is right button, <code>2</code> is middle button, etc.).</li>
 * </ul>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#click()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var click = ui.click().id("click");
 *        var backdrop = ui.graphics().id("backdrop");
 *
 *        backdrop.rxy(0.5, 0.5).wh(300, 150).anchor(0.5);
 *        backdrop.rect(0, 0, 300, 150, 0x88000000);
 *        click.rxy(0.5, 0.5).wh(300, 150).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "click")
 *        {
 *            // Math.floor just in case there are precision issues
 *            var list = data.getList("click");
 *            var x = Math.floor(list.getFloat(0));
 *            var y = Math.floor(list.getFloat(1));
 *            var fx = list.getFloat(2);
 *            var fy = list.getFloat(3);
 *            var button = Math.floor(list.getFloat(4));
 *
 *            // Draw random rectangle on the back drop
 *            if (button === 0)
 *            {
 *                var backdrop = uiContext.get("backdrop");
 *
 *                backdrop.rect(x - 10, y - 10, 20, 20, 0xff000000 + Math.floor(Math.random() * 0xffffff));
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UIClickComponent extends UIComponent
{
    /**
     * Create the underlying client-side click area GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the click area configured with
     * this component's layout and bounds.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var click = ui.click().id("click");
     *
     *     click.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "click")
     *     {
     *         var list = data.getList("click");
     *
     *         c.send("Clicked at " + Math.floor(list.getFloat(0)) + ", " + Math.floor(list.getFloat(1)));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var click = ui.click().id("click");
     *
     *     click.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "click")
     *     {
     *         var list = data.getList("click");
     *
     *         c.send("Clicked at " + Math.floor(list.getFloat(0)) + ", " + Math.floor(list.getFloat(1)));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        return this.apply(new GuiClick(mc, this, context), context);
    }

    /**
     * Write this click component's default placeholder data into the given NBT
     * compound under the component's ID. When the component has an ID, a list
     * of five zero floats is stored so the UI handler receives click
     * coordinates and the mouse button fields.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var click = ui.click().id("click");
     *     var tag = mappet.createCompound();
     *
     *     click.populateData(tag.getNbtCompound());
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
            NbtList list = new NbtList();

            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));

            tag.put(this.id, list);
        }
    }
}
