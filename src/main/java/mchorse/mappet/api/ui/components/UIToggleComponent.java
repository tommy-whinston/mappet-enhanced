package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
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

    /** Optional icon ID drawn between the checkbox and label. */
    public String icon = "";
    /** Normal icon color. */
    public Integer iconColor;
    /** Icon color on hover. */
    public Integer hoverIconColor;
    /** Icon color when disabled. */
    public Integer disabledIconColor;
    /** Icon size in pixels. */
    public int iconSize = 12;
    /** Normal unchecked box color. */
    public Integer boxColor;
    /** Hover unchecked box color. */
    public Integer hoverBoxColor;
    /** Disabled unchecked box color. */
    public Integer disabledBoxColor;
    /** Normal checked box color. */
    public Integer checkedBoxColor;
    /** Hover checked box color. */
    public Integer hoverCheckedBoxColor;
    /** Disabled checked box color. */
    public Integer disabledCheckedBoxColor;
    /** Normal check mark color. */
    public Integer checkColor;
    /** Hover check mark color. */
    public Integer hoverCheckColor;
    /** Disabled check mark color. */
    public Integer disabledCheckColor;
    /** Checkbox side length in pixels. */
    public int checkboxSize = 11;
    /** Optional check icon ID replacing the default cross. */
    public String checkIcon = "";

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

    /**
     * Set an optional icon ID drawn between the checkbox and the label.
     *
     * <pre>{@code ui.toggle("God mode").icon("favorite");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIToggleComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the optional label icon as RGB
     * hex integers.
     *
     * <pre>{@code ui.toggle("God mode").icon("favorite").iconColors(0xffffff, 0xffdd44, 0x777777);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UIToggleComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");
        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the icon size in pixels for the optional label icon. Values are
     * clamped to {@code 4..48}.
     *
     * <pre>{@code ui.toggle("God mode").icon("favorite").iconSize(16);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIToggleComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(48, size));

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the unchecked checkbox box as
     * RGB hex integers.
     *
     * <pre>{@code ui.toggle("God mode").boxColors(0x444444, 0x666666, 0x222222);}</pre>
     *
     * @param normal normal unchecked box color
     * @param hover hover unchecked box color
     * @param disabled disabled unchecked box color
     * @return this component
     */
    public UIToggleComponent boxColors(int normal, int hover, int disabled)
    {
        this.change("BoxColor", "HoverBoxColor", "DisabledBoxColor");
        this.boxColor = normal;
        this.hoverBoxColor = hover;
        this.disabledBoxColor = disabled;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the checked checkbox box as RGB
     * hex integers.
     *
     * <pre>{@code ui.toggle("God mode", true).checkedBoxColors(0x3fa34d, 0x55cc66, 0x2a6a33);}</pre>
     *
     * @param normal normal checked box color
     * @param hover hover checked box color
     * @param disabled disabled checked box color
     * @return this component
     */
    public UIToggleComponent checkedBoxColors(int normal, int hover, int disabled)
    {
        this.change("CheckedBoxColor", "HoverCheckedBoxColor", "DisabledCheckedBoxColor");
        this.checkedBoxColor = normal;
        this.hoverCheckedBoxColor = hover;
        this.disabledCheckedBoxColor = disabled;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the check mark or custom check
     * icon as RGB hex integers.
     *
     * <pre>{@code ui.toggle("God mode", true).checkColors(0xffffff, 0xffffaa, 0x888888);}</pre>
     *
     * @param normal normal check color
     * @param hover hover check color
     * @param disabled disabled check color
     * @return this component
     */
    public UIToggleComponent checkColors(int normal, int hover, int disabled)
    {
        this.change("CheckColor", "HoverCheckColor", "DisabledCheckColor");
        this.checkColor = normal;
        this.hoverCheckColor = hover;
        this.disabledCheckColor = disabled;

        return this;
    }

    /**
     * Set the size of the checkbox square in pixels. Values are clamped to
     * {@code 6..24}.
     *
     * <pre>{@code ui.toggle("God mode").checkboxSize(14);}</pre>
     *
     * @param size checkbox side length in pixels
     * @return this component
     */
    public UIToggleComponent checkboxSize(int size)
    {
        this.change("CheckboxSize");
        this.checkboxSize = Math.max(6, Math.min(24, size));

        return this;
    }

    /**
     * Set an icon ID drawn inside the checked checkbox instead of the default
     * cross mark. An empty string restores the default cross.
     *
     * <pre>{@code ui.toggle("God mode", true).checkIcon("saved");}</pre>
     *
     * @param icon icon ID from McLib's icon registry, or empty for the default
     * @return this component
     */
    public UIToggleComponent checkIcon(String icon)
    {
        this.change("CheckIcon");
        this.checkIcon = icon == null ? "" : icon;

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

        if (toggle instanceof StyledToggleElement styled)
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
        toggle.icon = this.icon == null ? "" : this.icon;
        toggle.iconColor = this.iconColor;
        toggle.hoverIconColor = this.hoverIconColor;
        toggle.disabledIconColor = this.disabledIconColor;
        toggle.iconSize = Math.max(4, Math.min(48, this.iconSize));
        toggle.boxColor = this.boxColor;
        toggle.hoverBoxColor = this.hoverBoxColor;
        toggle.disabledBoxColor = this.disabledBoxColor;
        toggle.checkedBoxColor = this.checkedBoxColor;
        toggle.hoverCheckedBoxColor = this.hoverCheckedBoxColor;
        toggle.disabledCheckedBoxColor = this.disabledCheckedBoxColor;
        toggle.checkColor = this.checkColor;
        toggle.hoverCheckColor = this.hoverCheckColor;
        toggle.disabledCheckColor = this.disabledCheckColor;
        toggle.checkboxSize = Math.max(6, Math.min(24, this.checkboxSize));
        toggle.checkIcon = this.checkIcon == null ? "" : this.checkIcon;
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

        if (this.icon != null && !this.icon.isEmpty())
        {
            tag.putString("Icon", this.icon);
        }
        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        if (this.hoverIconColor != null)
        {
            tag.putInt("HoverIconColor", this.hoverIconColor);
        }
        if (this.disabledIconColor != null)
        {
            tag.putInt("DisabledIconColor", this.disabledIconColor);
        }
        tag.putInt("IconSize", this.iconSize);
        if (this.boxColor != null)
        {
            tag.putInt("BoxColor", this.boxColor);
        }
        if (this.hoverBoxColor != null)
        {
            tag.putInt("HoverBoxColor", this.hoverBoxColor);
        }
        if (this.disabledBoxColor != null)
        {
            tag.putInt("DisabledBoxColor", this.disabledBoxColor);
        }
        if (this.checkedBoxColor != null)
        {
            tag.putInt("CheckedBoxColor", this.checkedBoxColor);
        }
        if (this.hoverCheckedBoxColor != null)
        {
            tag.putInt("HoverCheckedBoxColor", this.hoverCheckedBoxColor);
        }
        if (this.disabledCheckedBoxColor != null)
        {
            tag.putInt("DisabledCheckedBoxColor", this.disabledCheckedBoxColor);
        }
        if (this.checkColor != null)
        {
            tag.putInt("CheckColor", this.checkColor);
        }
        if (this.hoverCheckColor != null)
        {
            tag.putInt("HoverCheckColor", this.hoverCheckColor);
        }
        if (this.disabledCheckColor != null)
        {
            tag.putInt("DisabledCheckColor", this.disabledCheckColor);
        }
        tag.putInt("CheckboxSize", this.checkboxSize);
        if (this.checkIcon != null && !this.checkIcon.isEmpty())
        {
            tag.putString("CheckIcon", this.checkIcon);
        }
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
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("HoverIconColor"))
        {
            this.hoverIconColor = tag.getInt("HoverIconColor");
        }
        if (tag.contains("DisabledIconColor"))
        {
            this.disabledIconColor = tag.getInt("DisabledIconColor");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(4, Math.min(48, tag.getInt("IconSize")));
        }
        if (tag.contains("BoxColor"))
        {
            this.boxColor = tag.getInt("BoxColor");
        }
        if (tag.contains("HoverBoxColor"))
        {
            this.hoverBoxColor = tag.getInt("HoverBoxColor");
        }
        if (tag.contains("DisabledBoxColor"))
        {
            this.disabledBoxColor = tag.getInt("DisabledBoxColor");
        }
        if (tag.contains("CheckedBoxColor"))
        {
            this.checkedBoxColor = tag.getInt("CheckedBoxColor");
        }
        if (tag.contains("HoverCheckedBoxColor"))
        {
            this.hoverCheckedBoxColor = tag.getInt("HoverCheckedBoxColor");
        }
        if (tag.contains("DisabledCheckedBoxColor"))
        {
            this.disabledCheckedBoxColor = tag.getInt("DisabledCheckedBoxColor");
        }
        if (tag.contains("CheckColor"))
        {
            this.checkColor = tag.getInt("CheckColor");
        }
        if (tag.contains("HoverCheckColor"))
        {
            this.hoverCheckColor = tag.getInt("HoverCheckColor");
        }
        if (tag.contains("DisabledCheckColor"))
        {
            this.disabledCheckColor = tag.getInt("DisabledCheckColor");
        }
        if (tag.contains("CheckboxSize"))
        {
            this.checkboxSize = Math.max(6, Math.min(24, tag.getInt("CheckboxSize")));
        }
        if (tag.contains("CheckIcon"))
        {
            this.checkIcon = tag.getString("CheckIcon");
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
        public String icon = "";
        public Integer iconColor;
        public Integer hoverIconColor;
        public Integer disabledIconColor;
        public int iconSize = 12;
        public Integer boxColor;
        public Integer hoverBoxColor;
        public Integer disabledBoxColor;
        public Integer checkedBoxColor;
        public Integer hoverCheckedBoxColor;
        public Integer disabledCheckedBoxColor;
        public Integer checkColor;
        public Integer hoverCheckColor;
        public Integer disabledCheckColor;
        public int checkboxSize = 11;
        public String checkIcon = "";

        public StyledToggleElement(MinecraftClient mc, IKey label, Consumer<GuiToggleElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            int text = disabled && this.disabledColor != null ? this.disabledColor
                : (hovered && this.hoverColor != null ? this.hoverColor : this.baseColor);
            int size = Math.max(6, Math.min(24, this.checkboxSize));
            int boxX = this.area.x + 2;
            int boxY = this.area.y + (this.area.h - size) / 2;
            Integer box = this.isToggled()
                ? GuiUIUtils.stateColor(this.checkedBoxColor, this.hoverCheckedBoxColor,
                    this.disabledCheckedBoxColor, disabled, hovered)
                : GuiUIUtils.stateColor(this.boxColor, this.hoverBoxColor,
                    this.disabledBoxColor, disabled, hovered);
            int boxArgb = box != null ? GuiUIUtils.solidRgb(box) : GuiUIUtils.solidRgb(mchorse.mclib.McLib.primaryColor.get());

            context.drawContext.fill(boxX, boxY, boxX + size, boxY + size, boxArgb);
            GuiUIUtils.drawOutline(context.drawContext, boxX, boxY, boxX + size, boxY + size,
                0xff000000, 1);

            if (this.isToggled())
            {
                Integer checkState = GuiUIUtils.stateColor(this.checkColor, this.hoverCheckColor,
                    this.disabledCheckColor, disabled, hovered);
                int check = checkState != null ? checkState : 0xffffff;

                if (this.checkIcon != null && !this.checkIcon.isEmpty())
                {
                    GuiUIUtils.drawIcon(context, this.checkIcon, boxX + size / 2, boxY + size / 2,
                        Math.max(4, size - 2), check);
                }
                else
                {
                    String cross = "x";
                    int cw = GuiDraw.textWidth(this.font, cross);
                    int ch = GuiDraw.fontHeight(this.font);

                    GuiDraw.drawString(this.font, cross, boxX + (size - cw) / 2,
                        boxY + (size - ch) / 2 + 1, check, this.baseTextShadow);
                }
            }

            int textX = boxX + size + 5;
            int centerY = this.area.my();

            if (this.icon != null && !this.icon.isEmpty())
            {
                Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                    this.disabledIconColor, disabled, hovered);
                int ic = iconState != null ? iconState : text;
                int is = Math.max(4, Math.min(48, this.iconSize));

                GuiUIUtils.drawIcon(context, this.icon, textX + is / 2, centerY, is, ic);
                textX += is + 4;
            }

            String label = this.label == null ? "" : this.label.get();
            int y = centerY - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, label, textX, y, text, this.baseTextShadow);
            GuiDraw.drawLockedArea(this);
        }
    }
}
