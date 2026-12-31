package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Clickable button component.
 *
 * <p>This component displays a flat colored box with a label on top, which
 * allows users to trigger the handler script. The value that gets written
 * to UI context's data (if ID is present) is how many times the button
 * was pressed.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#button(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var button = ui.button("Start...").id("button");
 *
 *        button.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *
 *        if (uiContext.getLast() === "button")
 *        {
 *            var data = uiContext.getData();
 *            var pressed = data.getInt("button");
 *
 *            if (pressed >= 100)
 *            {
 *                c.send("We have a winner!");
 *            }
 *
 *            uiContext.get("button").label("You pressed: " + pressed);
 *        }
 *    }
 * }</pre>
 */
public class UIButtonComponent extends UILabelBaseComponent
{
    public Integer background;

    public UIButtonComponent()
    {}

    /**
     * Change button's background color by providing hex RGB.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").background(0x00ff00);
     * }</pre>
     */
    public UIButtonComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Disable button's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").noBackground();
     * }</pre>
     */
    public UIButtonComponent noBackground()
    {
        this.change("HasBackground");

        this.hasBackground = false;

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected boolean isDataReserved()
    {
        return true;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        GuiButtonElement button = (GuiButtonElement) element;

        if (key.equals("Label"))
        {
            button.label = IKey.str(this.getLabel());
        }
        else if (key.equals("Background"))
        {
            if (this.background != null && this.background >= 0)
            {
                button.color(this.background);
            }
            else
            {
                button.custom = false;
            }
        }
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiButtonElement button = new GuiButtonElement(mc, IKey.str(this.getLabel()), (b) ->
        {
            if (!this.id.isEmpty())
            {
                this.populateData(context.data);
                context.dirty(this.id, this.updateDelay);
            }
        });

        if (this.background != null && this.background >= 0)
        {
            button.color(this.background);
        }

        button.background(this.hasBackground);

        return this.apply(button, context);
    }

    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, tag.getInt(this.id) + 1);
        }
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
    }
}
