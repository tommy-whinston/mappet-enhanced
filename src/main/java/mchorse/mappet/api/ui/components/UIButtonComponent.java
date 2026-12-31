package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.function.Consumer;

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
 *
 * <p>Buttons can be styled further with hover and disabled background colors
 * using {@link #hoverBackground(int)} and {@link #disabledBackground(int)}, as
 * well as hover and disabled text colors and shadow control inherited from
 * {@link UILabelBaseComponent}:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var button = ui.button("Buy").id("buy");
 *
 *     button.background(0x3355aa).hoverBackground(0x4466cc).disabledBackground(0x333333);
 *     button.color(0xffffff).hoverColor(0xffff88).disabledColor(0x999999).shadow(false);
 *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIButtonComponent extends UILabelBaseComponent
{
    public Integer background;

    /**
     * Optional background color (RGB hex) used while the mouse cursor hovers
     * over the button. When {@code null}, the normal background is used.
     */
    public Integer hoverBackground;

    /**
     * Optional background color (RGB hex) used while the button is disabled.
     * When {@code null}, the normal background is used.
     */
    public Integer disabledBackground;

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
     * Change the button's background color (hex RGB) used while the mouse
     * cursor hovers over it. When no hover background is set, hovering uses the
     * normal background color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.background(0x3366cc).hoverBackground(0x4488ee);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").hoverBackground(0x00aa00);
     * }</pre>
     *
     * @param background hover background color as an RGB hex integer
     * @return this component
     */
    public UIButtonComponent hoverBackground(int background)
    {
        this.change("HoverBackground");

        this.hoverBackground = background;

        return this;
    }

    /**
     * Change the button's background color (hex RGB) used while the button is
     * disabled through {@link #enabled(boolean)} with {@code false}. When no
     * disabled background is set, the button keeps its normal background when
     * disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.background(0x3366cc).disabledBackground(0x333333);
     *     button.enabled(false);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").disabledBackground(0x444444);
     * }</pre>
     *
     * @param background disabled background color as an RGB hex integer
     * @return this component
     */
    public UIButtonComponent disabledBackground(int background)
    {
        this.change("DisabledBackground");

        this.disabledBackground = background;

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

        StyledButtonElement button = (StyledButtonElement) element;

        if (key.equals("Label") || key.equals("Background") || key.equals("HasBackground")
            || key.equals("HoverBackground") || key.equals("DisabledBackground")
            || key.equals("HoverColor") || key.equals("DisabledColor")
            || key.equals("Color") || key.equals("TextShadow"))
        {
            this.applyTo(button);
        }
    }

    /**
     * Internal helper that copies this component's label, background, hover and
     * disabled styling fields onto the given styled button element.
     *
     * @param button styled button element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledButtonElement button)
    {
        button.label = IKey.str(this.getLabel());
        button.background(this.hasBackground);
        button.textShadow = this.getTextShadowValue();

        if (this.background != null && this.background >= 0)
        {
            button.color(this.background);
        }
        else
        {
            button.custom = false;
        }

        button.hoverBackground = this.hoverBackground;
        button.disabledBackground = this.disabledBackground;
        button.hoverTextColor = this.hoverColor;
        button.disabledTextColor = this.disabledColor;
    }

    /**
     * Create the underlying client-side button GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built, and it returns the button configured with
     * this component's label, background and layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start...").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Button pressed " + data.getInt("button") + " times");
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledButtonElement button = new StyledButtonElement(mc, IKey.str(this.getLabel()), (b) ->
        {
            if (!this.id.isEmpty())
            {
                this.populateData(context.data);
                context.dirty(this.id, this.updateDelay);
            }
        });

        this.applyTo(button);

        return this.apply(button, context);
    }

    /**
     * Write this button's current press count into the given NBT compound under
     * the component's ID. Each call increments the stored counter, matching the
     * value that is sent to the UI handler when the button is clicked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var button = ui.button("Press me").id("button");
     *     var tag = mappet.createCompound();
     *
     *     button.populateData(tag.getNbtCompound());
     *     button.populateData(tag.getNbtCompound());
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
            tag.putInt(this.id, tag.getInt(this.id) + 1);
        }
    }

    /**
     * Serialize this component and its background colors into the given NBT
     * compound. Normal, hover and disabled backgrounds are written under the
     * {@code "Background"}, {@code "HoverBackground"} and
     * {@code "DisabledBackground"} keys when set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var button = ui.button("Start...").background(0x00ff00).id("button");
     *     var tag = mappet.createCompound();
     *
     *     button.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }

        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }

        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
        }
    }

    /**
     * Load this component's background colors from the given NBT compound when
     * the {@code "Background"}, {@code "HoverBackground"} or
     * {@code "DisabledBackground"} fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Restored button").id("button");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Background", 0x00ff00);
     *     tag.setInt("HoverBackground", 0x00aa00);
     *     tag.setInt("DisabledBackground", 0x333333);
     *     button.deserializeNBT(tag.getNbtCompound());
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }

        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }

        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }
    }

    /**
     * Internal button element that temporarily substitutes text and background
     * colors while drawing, based on the button's enabled and hover state.
     */
    private class StyledButtonElement extends GuiButtonElement
    {
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer hoverTextColor;
        public Integer disabledTextColor;

        public StyledButtonElement(MinecraftClient mc, IKey label, Consumer<GuiButtonElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            int originalTextColor = this.textColor;
            boolean originalTextShadow = this.textShadow;
            boolean originalCustom = this.custom;
            int originalCustomColor = this.customColor;

            boolean enabled = this.isEnabled();
            boolean hovered = this.area.isInside(context);

            try
            {
                if (!enabled && this.disabledTextColor != null)
                {
                    this.textColor = this.disabledTextColor;
                }
                else if (hovered && this.hoverTextColor != null)
                {
                    this.textColor = this.hoverTextColor;
                }

                if (!enabled && this.disabledBackground != null)
                {
                    this.custom = true;
                    this.customColor = this.disabledBackground & 0xffffff;
                }
                else if (hovered && this.hoverBackground != null)
                {
                    this.custom = true;
                    this.customColor = this.hoverBackground & 0xffffff;
                }

                super.draw(context);
            }
            finally
            {
                this.textColor = originalTextColor;
                this.textShadow = originalTextShadow;
                this.custom = originalCustom;
                this.customColor = originalCustomColor;
            }
        }
    }
}
