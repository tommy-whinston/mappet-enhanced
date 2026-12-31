package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Label UI component.
 *
 * <p>This component allows you to input one line of text. You can use MinecraftClient's
 * formatting using "[" symbol instead of section field.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#label(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var label = ui.label("Welcome, [l" + c.getSubject().getName() + "[r!");
 *
 *        label.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
 *        label.color(0x00ee22).background(0x88000000).labelAnchor(0.5);
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 *
 * <p>Labels also support optional hover and disabled text colors and explicit
 * text shadow control inherited from {@link UILabelBaseComponent}:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI().background();
 *     var label = ui.label("Status: Online").id("status");
 *
 *     label.color(0xffffff).hoverColor(0xffff00).disabledColor(0x777777).shadow(false);
 *     label.background(0x88000000).labelAnchor(0.5);
 *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UILabelComponent extends UILabelBaseComponent
{
    public Integer background;
    public float anchorX;
    public float anchorY;

    public UILabelComponent()
    {}

    /**
     * Change background color of this label component by providing hex ARGB.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Add a half transparent black background
     *    uiContext.get("label").background(0x88000000);
     * }</pre>
     */
    public UILabelComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Change text's anchor point which determines where text will be rendered
     * relative to component's frame both vertically and horizontally.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the label's text in the middle of its frame
     *    uiContext.get("label").labelAnchor(0.5);
     * }</pre>
     */
    public UILabelComponent labelAnchor(float anchor)
    {
        return this.labelAnchor(anchor, anchor);
    }

    /**
     * Change text's anchor point which determines where text will be rendered
     * relative to component's frame, with separate vertical and horizontal
     * anchors.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the label's text in the middle only vertically
     *    uiContext.get("label").labelAnchor(0, 0.5);
     * }</pre>
     */
    public UILabelComponent labelAnchor(float anchorX, float anchorY)
    {
        this.change("AnchorX", "AnchorY");

        this.anchorX = anchorX;
        this.anchorY = anchorY;

        return this;
    }

    /**
     * Creates the underlying McLib {@code GuiLabel} element for this component
     * on the client using the given Minecraft client and UI context. Applies
     * the label text, background color, text anchor, hover and disabled colors
     * and base component properties to the created element.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, " + c.getSubject().getName() + "!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).background(0x88000000).labelAnchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, " + c.getPlayer().getName() + "!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).background(0x88000000).labelAnchor(0.5);
     *     c.getClient().openUI(ui);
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
        StyledLabel label = new StyledLabel(mc, IKey.str(this.getLabel()));

        this.applyTo(label);

        return this.apply(label, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        StyledLabel label = (StyledLabel) element;

        if (key.equals("Label") || key.equals("Background")
            || key.equals("AnchorX") || key.equals("AnchorY")
            || key.equals("HoverColor") || key.equals("DisabledColor"))
        {
            this.applyTo(label);
        }
    }

    /**
     * Internal helper that copies this component's label, current nullable
     * background, anchors and hover/disabled text colors onto the given styled
     * label element.
     *
     * @param label styled label element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledLabel label)
    {
        label.label = IKey.str(this.getLabel());
        label.anchorX = this.anchorX;
        label.anchorY = this.anchorY;

        if (this.background != null)
        {
            label.background(this.background);
        }

        label.hoverColor = this.hoverColor;
        label.disabledColor = this.disabledColor;
    }

    /**
     * Serializes this label component's background color and text anchor
     * values into the given NBT compound, along with all base UI component
     * properties. Background is only written when it is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Serialized label");
     *
     *     // Background and anchors are stored in the UI component's NBT data
     *     label.background(0x88000000).labelAnchor(0.5, 0.5);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }

        tag.putFloat("AnchorX", this.anchorX);
        tag.putFloat("AnchorY", this.anchorY);
    }

    /**
     * Reads this label component's background color and text anchor values
     * from the given NBT compound, along with base UI component properties.
     * Missing keys leave the corresponding properties unchanged.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Updated label");
     *
     *     // Deserialized properties update the label when the UI is shown
     *     label.background(0x88000000).labelAnchor(0.25, 0.5);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }

        if (tag.contains("AnchorX"))
        {
            this.anchorX = tag.getFloat("AnchorX");
        }

        if (tag.contains("AnchorY"))
        {
            this.anchorY = tag.getFloat("AnchorY");
        }
    }

    /**
     * Internal label element that temporarily substitutes its text color while
     * drawing when it is disabled or hovered and a corresponding color was
     * configured on the component.
     */
    private class StyledLabel extends GuiLabel
    {
        public Integer hoverColor;
        public Integer disabledColor;

        public StyledLabel(MinecraftClient mc, IKey label)
        {
            super(mc, label);
        }

        @Override
        public void draw(GuiContext context)
        {
            int originalColor = this.color;

            if (!this.isEnabled() && this.disabledColor != null)
            {
                this.color = this.disabledColor;
            }
            else if (this.area.isInside(context) && this.hoverColor != null)
            {
                this.color = this.hoverColor;
            }

            try
            {
                super.draw(context);
            }
            finally
            {
                this.color = originalColor;
            }
        }
    }
}
