package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.function.Consumer;

/**
 * Toggle UI component.
 *
 * <p>This component allows users to input boolean value (yes/no, true/false,
 * <code>1</code>/<code>0</code>). The value that gets written to UI context's data
 * (if ID is present) is boolean.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#toggle(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var trackpad = ui.toggle("Show", false).id("toggle");
 *        var label = ui.label("You can see this label").id("label");
 *
 *        trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        label.rx(0.5).ry(0.5, 25).wh(160, 20).anchor(0.5).labelAnchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "toggle")
 *        {
 *            uiContext.get("label").visible(uiContext.getData().getBoolean("toggle"));
 *        }
 *    }
 * }</pre>
 *
 * <p>Toggles support the same text styling as other label-based components:
 * normal, hover and disabled colors plus shadow control inherited from
 * {@link UILabelBaseComponent}. The hover color is used while the cursor is
 * over the toggle, and the disabled color takes precedence when the toggle is
 * disabled:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var toggle = ui.toggle("God mode").id("god");
 *
 *     toggle.color(0xffffff).hoverColor(0xffffcc).disabledColor(0x888888).shadow(false);
 *     toggle.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIToggleComponent extends UILabelBaseComponent
{
    public boolean state;

    /**
     * Change component's toggled state.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("toggle").state(true);
     * }</pre>
     */
    public UIToggleComponent state(boolean state)
    {
        this.change("State");

        this.state = state;

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        GuiToggleElement toggle = (GuiToggleElement) element;

        if (key.equals("Label"))
        {
            toggle.label = IKey.str(this.getLabel());
        }
        else if (key.equals("State"))
        {
            toggle.toggled(this.state);
        }
        else if (toggle instanceof StyledToggleElement styled
            && (key.equals("Color") || key.equals("TextShadow")
            || key.equals("HoverColor") || key.equals("DisabledColor")))
        {
            this.applyTo(styled);
        }
    }

    /**
     * Internal helper that copies this component's normal, hover and disabled
     * color settings and text shadow flag onto the given styled toggle element.
     *
     * @param toggle styled toggle element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledToggleElement toggle)
    {
        toggle.hoverColor = this.hoverColor;
        toggle.disabledColor = this.disabledColor;
        toggle.baseColor = this.getTextColorValue();
        toggle.baseTextShadow = this.getTextShadowValue();
        toggle.color(toggle.baseColor, toggle.baseTextShadow);
    }

    /**
     * Creates the underlying McLib {@code GuiToggleElement} for this toggle
     * component on the client using the given Minecraft client and UI context.
     * Applies the label and toggled state, writes the boolean value into the UI
     * context data when the component has an ID, and applies all base component
     * properties to the created element.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.toggle("Show label", false).id("toggle");
     *
     *     toggle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.toggle("Show label", false).id("toggle");
     *
     *     toggle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to register and apply the component
     * @return created GUI toggle element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledToggleElement toggle = new StyledToggleElement(mc, IKey.str(this.getLabel()), (b) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putBoolean(this.id, b.isToggled());
                context.dirty(this.id, this.updateDelay);
            }
        });

        toggle.toggled(this.state);
        this.applyTo(toggle);

        return this.apply(toggle, context);
    }

    /**
     * Populates the given NBT compound with this toggle component's current
     * boolean state under its component ID (when the ID is non-empty), after
     * populating the base label and component data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.toggle("Enabled", true).id("enabled");
     *     var tag = mappet.createCompound();
     *
     *     toggle.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with component data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putBoolean(this.id, this.state);
        }
    }

    /**
     * Serialize this toggle component's toggled state into the given NBT
     * compound under the {@code "State"} key, along with all base component and
     * label properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var toggle = mappet.createUI(c, "handler").toggle("Enabled", true).id("enabled");
     *     var tag = mappet.createCompound();
     *
     *     toggle.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putBoolean("State", this.state);
    }

    /**
     * Deserialize this toggle component from the given NBT compound, restoring
     * its toggled state from the {@code "State"} key when present along with
     * base component and label properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = mappet.createUI(c, "handler").toggle("Enabled", true).id("enabled");
     *     var tag = mappet.createCompound();
     *
     *     source.serializeNBT(tag.getNbtCompound());
     *
     *     var copy = mappet.createUI(c, "handler").toggle("Copy", false).id("enabled");
     *
     *     copy.deserializeNBT(tag.getNbtCompound());
     *
     *     var check = mappet.createCompound();
     *
     *     copy.populateData(check.getNbtCompound());
     *     c.send(check.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("State"))
        {
            this.state = tag.getBoolean("State");
        }
    }

    /**
     * Internal toggle element that temporarily substitutes its text and
     * checkbox color and text shadow while drawing when it is disabled or
     * hovered and a corresponding color was configured on the component, and
     * restores the original values afterwards.
     */
    private class StyledToggleElement extends GuiToggleElement
    {
        public Integer hoverColor;
        public Integer disabledColor;
        public int baseColor = 0xffffff;
        public boolean baseTextShadow = true;

        public StyledToggleElement(MinecraftClient mc, IKey label, Consumer<GuiToggleElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            int originalColor = this.color;
            boolean originalTextShadow = this.textShadow;

            try
            {
                if (!this.isEnabled() && this.disabledColor != null)
                {
                    this.color = this.disabledColor;
                }
                else if (this.area.isInside(context) && this.hoverColor != null)
                {
                    this.color = this.hoverColor;
                }
                else
                {
                    this.color = this.baseColor;
                }

                this.textShadow = this.baseTextShadow;

                super.draw(context);
            }
            finally
            {
                this.color = originalColor;
                this.textShadow = originalTextShadow;
            }
        }
    }
}
