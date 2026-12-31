package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.function.Consumer;

/**
 * Trackpad UI component.
 *
 * <p>This component allows users to input numerical values (integer and double),
 * with optionally a limit range between min and max. Users can also use
 * arrow buttons on the side to increment and decrement the value, and
 * type in value manually.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the number displayed in the field, if integer option is enabled, then an
 * integer will be written, or double if it's disabled.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#trackpad()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
 *
 *        trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "number")
 *        {
 *            // If integer wasn't enabled, you would use:
 *            // data.getDouble("number")
 *            if (data.getInt("number") === 19)
 *            {
 *                c.getSubject().send("21");
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UITrackpadComponent extends UIComponent
{
    public Double value;
    public Double min;
    public Double max;
    public boolean integer;

    public Double normal;
    public Double weak;
    public Double strong;
    public Double increment;

    /**
     * Set the value that of trackpad component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad().id("amount").value(42);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad().id("amount").value(42);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    /**
     * Set the minimum that this trackpad component can let the user pick.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").min(0);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").min(0);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the maximum that this trackpad component can let the user pick.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").max(100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").max(100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set this trackpad component to accept only whole numbers.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1).id("count").integer();
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1).id("count").integer();
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent integer()
    {
        return this.integer(true);
    }

    /**
     * Toggle integer option, when passed <code>true</code> then this trackpad
     * component will accept only whole numbers, and when passed <code>false</code>,
     * then both whole and floating point numbers can be accepted by this trackpad.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1.5).id("scale").integer(false);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1.5).id("scale").integer(false);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent integer(boolean integer)
    {
        this.change("Integer");

        this.integer = integer;

        return this;
    }

    /**
     * Convenience method that allows to set minimum and maximum, i.e. value range,
     * that this trackpad field can accept.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(10).id("volume").limit(0, 100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(10).id("volume").limit(0, 100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent limit(double min, double max)
    {
        return this.min(min).max(max);
    }

    /**
     * Convenience method that allows to set minimum, maximum, and integer options
     * that this trackpad field can accept.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(20).id("count").limit(1, 64, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(20).id("count").limit(1, 64, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent limit(double min, double max, boolean integer)
    {
        return this.min(min).max(max).integer(integer);
    }

    /**
     * Changes the amplitudes of this trackpad fields, i.e. how much value changes when
     * moving the cursor horizontally. Weak (<code>Alt</code> amplitude gets set 5 times
     * weaker than input value, and strong (<code>Shift</code>) amplitude gets set 5 times
     * stronger than input value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent amplitudes(double normal)
    {
        return this.amplitudes(normal, normal / 5, normal * 5);
    }

    /**
     * Changes the amplitudes of this trackpad fields, i.e. how much value changes when
     * moving the cursor horizontally.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1, 0.02, 0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1, 0.02, 0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param normal Value change per pixel when no modifiers is held.
     * @param weak Value change per pixel when alt is held.
     * @param strong Value change per pixel when shift is held.
     */
    public UITrackpadComponent amplitudes(double normal, double weak, double strong)
    {
        this.change("Normal", "Weak", "Strong");

        this.normal = normal;
        this.weak = weak;
        this.strong = strong;

        return this;
    }

    /**
     * Changes the incremental value of this trackpad fields, i.e. how much being added
     * or subtracted when user presses &lt; and &gt; buttons on the sides of the
     * trackpad value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("amount").increment(0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("amount").increment(0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param increment Value change per click on increment buttons.
     */
    public UITrackpadComponent increment(double increment)
    {
        this.change("Increment");

        this.increment = increment;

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

        GuiTrackpadElement trackpad = (GuiTrackpadElement) element;

        if (key.equals("Value") && this.value != null)
        {
            trackpad.setValue(this.value);
        }
        else if (key.equals("Min") && this.min != null)
        {
            trackpad.min = this.min;
        }
        else if (key.equals("Max") && this.max != null)
        {
            trackpad.max = this.max;
        }
        else if (key.equals("Integer"))
        {
            trackpad.integer = this.integer;
        }
        else if (key.equals("Normal") && this.normal != null)
        {
            trackpad.normal = this.normal;
        }
        else if (key.equals("Weak") && this.weak != null)
        {
            trackpad.weak = this.weak;
        }
        else if (key.equals("Strong") && this.strong != null)
        {
            trackpad.strong = this.strong;
        }
        else if (key.equals("Increment") && this.increment != null)
        {
            trackpad.increment = this.increment;
        }
    }

    /**
     * Create the client-side GUI widget for this trackpad component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created numeric field uses
     * this component's value, range, integer mode, amplitudes and increment,
     * and writes the resulting number into the UI context's data under this
     * component's ID as an integer when integer mode is enabled, or as a double
     * otherwise. You normally create trackpad components through
     * {@link IMappetUIBuilder#trackpad(double)} instead of calling this
     * method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context that receives the entered number
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiTrackpadElement element = new GuiTrackpadElement(mc, (Consumer<Double>) null);

        element.callback = (v) ->
        {
            if (!this.id.isEmpty())
            {
                if (element.integer)
                {
                    context.data.putInt(this.id, v.intValue());
                }
                else
                {
                    context.data.putDouble(this.id, v);
                }

                context.dirty(this.id, this.updateDelay);
            }
        };

        if (this.value != null)
        {
            element.setValue(this.value);
        }
        if (this.min != null)
        {
            element.min = this.min;
        }
        if (this.max != null)
        {
            element.max = this.max;
        }

        element.integer = this.integer;

        if (this.normal != null)
        {
            element.normal = this.normal;
        }
        if (this.weak != null)
        {
            element.weak = this.weak;
        }
        if (this.strong != null)
        {
            element.strong = this.strong;
        }
        if (this.increment != null)
        {
            element.increment = this.increment;
        }

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If
     * this trackpad has an ID, its current value is written under that ID as
     * an integer when integer mode is enabled, or as a double otherwise (0 when
     * no value is set), so the handler script receives the default value when
     * the UI is opened with default data population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Number: " + data.getInt("number"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getClient().getUIContext().getData();
     *
     *     c.send("Number: " + data.getInt("number"));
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
            if (this.integer)
            {
                tag.putInt(this.id, this.value == null ? 0 : this.value.intValue());
            }
            else
            {
                tag.putDouble(this.id, this.value == null ? 0 : this.value);
            }
        }
    }

    /**
     * Serialize this trackpad component's properties into the given NBT
     * compound, writing its value, range, integer flag, amplitudes and
     * increment under the {@code "Value"}, {@code "Min"}, {@code "Max"},
     * {@code "Integer"}, {@code "Normal"}, {@code "Weak"}, {@code "Strong"}
     * and {@code "Increment"} keys when set. Used internally when the UI is
     * sent between the server and client or stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true).increment(1);
     *
     *     // Value, Min, Max, Integer and Increment are serialized with the component
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true).increment(1);
     *
     *     // Value, Min, Max, Integer and Increment are serialized with the component
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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

        if (this.value != null)
        {
            tag.putDouble("Value", this.value);
        }
        if (this.min != null)
        {
            tag.putDouble("Min", this.min);
        }
        if (this.max != null)
        {
            tag.putDouble("Max", this.max);
        }

        tag.putBoolean("Integer", this.integer);

        if (this.normal != null)
        {
            tag.putDouble("Normal", this.normal);
        }
        if (this.weak != null)
        {
            tag.putDouble("Weak", this.weak);
        }
        if (this.strong != null)
        {
            tag.putDouble("Strong", this.strong);
        }
        if (this.increment != null)
        {
            tag.putDouble("Increment", this.increment);
        }
    }

    /**
     * Deserialize this trackpad component's properties from the given NBT
     * compound, restoring its value, range, integer flag, amplitudes and
     * increment from the {@code "Value"}, {@code "Min"}, {@code "Max"},
     * {@code "Integer"}, {@code "Normal"}, {@code "Weak"}, {@code "Strong"}
     * and {@code "Increment"} keys when present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "number")
     *     {
     *         uiContext.get("number").limit(0, 25, true);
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
     *     if (uiContext !== null && uiContext.getLast() === "number")
     *     {
     *         uiContext.get("number").limit(0, 25, true);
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

        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("Integer"))
        {
            this.integer = tag.getBoolean("Integer");
        }
        if (tag.contains("Normal"))
        {
            this.normal = tag.getDouble("Normal");
        }
        if (tag.contains("Weak"))
        {
            this.weak = tag.getDouble("Weak");
        }
        if (tag.contains("Strong"))
        {
            this.strong = tag.getDouble("Strong");
        }
        if (tag.contains("Increment"))
        {
            this.increment = tag.getDouble("Increment");
        }
    }
}
