package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.TextUtils;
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
 *
 * <p>Toggles can also switch their label depending on the current state with
 * {@link #labelOn(String)} and {@link #labelOff(String)}, customize the
 * checkbox border with {@link #boxBorderColors(int, int, int)} and
 * {@link #boxBorderThickness(int)}, and draw optional icons inside the checked
 * or unchecked box:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var toggle = ui.toggle("Theme").labelOn("Theme: dark").labelOff("Theme: light")
 *         .checkedBoxColors(0xff4c8dff, 0xff6aa1ff, 0xff2f5cad)
 *         .boxBorderColors(0xff4a5264, 0xff5d687c, 0xff2c323d).checkIcon("saved");
 *
 *     toggle.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIToggleComponent extends UILabelBaseComponent
{
    public boolean state;
    /** Forced appearance: {@code true} checkbox, {@code false} toggle switch, {@code null} client default. */
    public Boolean checkbox;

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
    /** Optional icon ID drawn inside the checkbox while it is unchecked. */
    public String uncheckedIcon = "";
    /** Label text shown while the toggle is on; empty falls back to the base label. */
    public String labelOn = "";
    /** Label text shown while the toggle is off; empty falls back to the base label. */
    public String labelOff = "";
    /** Normal checkbox border color (RGB hex). */
    public Integer boxBorderColor;
    /** Hover checkbox border color (RGB hex). */
    public Integer hoverBoxBorderColor;
    /** Disabled checkbox border color (RGB hex). */
    public Integer disabledBoxBorderColor;
    /** Checkbox border thickness in pixels. Zero disables the checkbox border. */
    public int boxBorderThickness = 1;
    /** Vertical offset in pixels applied to the label text. */
    public int textOffset = 0;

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
     * Force the visual style of this toggle regardless of the client setting:
     * {@code true} draws a checkbox, {@code false} draws a toggle switch.
     * By default (when the {@code checkbox} field is {@code null}) the style
     * follows the McLib checkbox rendering setting.
     *
     * <pre>{@code
     * var ui = mappet.createUI(c, "handler").background();
     * var box = ui.toggle("God mode", true).checkbox(true);
     * var sw = ui.toggle("Night mode", false).checkbox(false);
     * box.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     * sw.rxy(0.5, 0.5, 26).wh(140, 20).anchor(0.5);
     * c.getSubject().openUI(ui);
     * }</pre>
     *
     * @param checkbox {@code true} for checkbox appearance, {@code false} for switch appearance
     * @return this component
     */
    public UIToggleComponent checkbox(boolean checkbox)
    {
        this.change("Checkbox");

        this.checkbox = checkbox;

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

    /**
     * Set an icon ID drawn inside the checkbox while it is unchecked. An empty
     * string removes the icon. The icon uses the same colors as the optional
     * label icon ({@link #iconColors(int, int, int)}).
     *
     * <pre>{@code ui.toggle("God mode").uncheckedIcon("close");}</pre>
     *
     * @param icon icon ID from McLib's icon registry, or empty for none
     * @return this component
     */
    public UIToggleComponent uncheckedIcon(String icon)
    {
        this.change("UncheckedIcon");
        this.uncheckedIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the label text shown while the toggle is on (checked). When empty,
     * the base label set through {@link #label(String)} is used. The text is
     * rendered on the client and supports Minecraft color codes.
     *
     * <pre>{@code ui.toggle("Dark theme").labelOn("Dark theme: ON").labelOff("Dark theme: OFF");}</pre>
     *
     * @param label label text shown while checked, or null/empty for the base label
     * @return this component
     */
    public UIToggleComponent labelOn(String label)
    {
        this.change("LabelOn");
        this.labelOn = label == null ? "" : label;

        return this;
    }

    /**
     * Set the label text shown while the toggle is off (unchecked). When empty,
     * the base label set through {@link #label(String)} is used. The text is
     * rendered on the client and supports Minecraft color codes.
     *
     * <pre>{@code ui.toggle("Dark theme").labelOn("Dark theme: ON").labelOff("Dark theme: OFF");}</pre>
     *
     * @param label label text shown while unchecked, or null/empty for the base label
     * @return this component
     */
    public UIToggleComponent labelOff(String label)
    {
        this.change("LabelOff");
        this.labelOff = label == null ? "" : label;

        return this;
    }

    /**
     * Set the normal checkbox border color as an RGB hex integer. When not set,
     * a dark slate border is drawn.
     *
     * <pre>{@code ui.toggle("God mode").boxBorderColor(0xff4a5264);}</pre>
     *
     * @param color normal checkbox border RGB color
     * @return this component
     */
    public UIToggleComponent boxBorderColor(int color)
    {
        this.change("BoxBorderColor");
        this.boxBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled checkbox border colors at once as RGB hex
     * integers.
     *
     * <pre>{@code ui.toggle("God mode").boxBorderColors(0xff4a5264, 0xff5d687c, 0xff2c323d);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIToggleComponent boxBorderColors(int normal, int hover, int disabled)
    {
        this.change("BoxBorderColor", "HoverBoxBorderColor", "DisabledBoxBorderColor");
        this.boxBorderColor = normal;
        this.hoverBoxBorderColor = hover;
        this.disabledBoxBorderColor = disabled;

        return this;
    }

    /**
     * Set the checkbox border thickness in pixels. Values are clamped to
     * {@code 0..4}; zero disables the checkbox border.
     *
     * <pre>{@code ui.toggle("God mode").boxBorderThickness(2);}</pre>
     *
     * @param thickness checkbox border thickness in pixels
     * @return this component
     */
    public UIToggleComponent boxBorderThickness(int thickness)
    {
        this.change("BoxBorderThickness");
        this.boxBorderThickness = Math.max(0, Math.min(4, thickness));

        return this;
    }

    /**
     * Shift the label text vertically by the given number of pixels (positive
     * values move it down, negative values move it up).
     *
     * <pre>{@code ui.toggle("God mode").textOffset(1);}</pre>
     *
     * @param offset vertical label offset in pixels
     * @return this component
     */
    public UIToggleComponent textOffset(int offset)
    {
        this.change("TextOffset");
        this.textOffset = offset;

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
     * Internal helper that copies this component's state, label, colors and
     * checkbox styling onto the given styled toggle element.
     *
     * @param toggle styled toggle element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledToggleElement toggle)
    {
        toggle.toggled(this.state);
        toggle.checkbox = this.checkbox;
        toggle.hoverColor = this.hoverColor;
        toggle.disabledColor = this.disabledColor;
        toggle.baseColor = this.getTextColorValue();
        toggle.baseTextShadow = this.getTextShadowValue();
        toggle.color(toggle.baseColor, toggle.baseTextShadow);
        toggle.labelOn = TextUtils.processColoredText(this.labelOn == null ? "" : this.labelOn);
        toggle.labelOff = TextUtils.processColoredText(this.labelOff == null ? "" : this.labelOff);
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
        toggle.uncheckedIcon = this.uncheckedIcon == null ? "" : this.uncheckedIcon;
        toggle.boxBorderColor = this.boxBorderColor;
        toggle.hoverBoxBorderColor = this.hoverBoxBorderColor;
        toggle.disabledBoxBorderColor = this.disabledBoxBorderColor;
        toggle.boxBorderThickness = Math.max(0, Math.min(4, this.boxBorderThickness));
        toggle.textOffset = this.textOffset;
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
        StyledToggleElement toggle = new StyledToggleElement(mc, IKey.str(this.getLabel()), this.state, (b) ->
        {
            boolean toggled = b.isToggled();

            this.state = toggled;

            if (!this.id.isEmpty())
            {
                context.data.putBoolean(this.id, toggled);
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

        if (this.checkbox != null)
        {
            tag.putBoolean("Checkbox", this.checkbox);
        }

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
        if (this.uncheckedIcon != null && !this.uncheckedIcon.isEmpty())
        {
            tag.putString("UncheckedIcon", this.uncheckedIcon);
        }
        if (this.labelOn != null && !this.labelOn.isEmpty())
        {
            tag.putString("LabelOn", this.labelOn);
        }
        if (this.labelOff != null && !this.labelOff.isEmpty())
        {
            tag.putString("LabelOff", this.labelOff);
        }
        if (this.boxBorderColor != null)
        {
            tag.putInt("BoxBorderColor", this.boxBorderColor);
        }
        if (this.hoverBoxBorderColor != null)
        {
            tag.putInt("HoverBoxBorderColor", this.hoverBoxBorderColor);
        }
        if (this.disabledBoxBorderColor != null)
        {
            tag.putInt("DisabledBoxBorderColor", this.disabledBoxBorderColor);
        }
        tag.putInt("BoxBorderThickness", this.boxBorderThickness);
        tag.putInt("TextOffset", this.textOffset);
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
        if (tag.contains("Checkbox"))
        {
            this.checkbox = tag.getBoolean("Checkbox");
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
        if (tag.contains("UncheckedIcon"))
        {
            this.uncheckedIcon = tag.getString("UncheckedIcon");
        }
        if (tag.contains("LabelOn"))
        {
            this.labelOn = tag.getString("LabelOn");
        }
        if (tag.contains("LabelOff"))
        {
            this.labelOff = tag.getString("LabelOff");
        }
        if (tag.contains("BoxBorderColor"))
        {
            this.boxBorderColor = tag.getInt("BoxBorderColor");
        }
        if (tag.contains("HoverBoxBorderColor"))
        {
            this.hoverBoxBorderColor = tag.getInt("HoverBoxBorderColor");
        }
        if (tag.contains("DisabledBoxBorderColor"))
        {
            this.disabledBoxBorderColor = tag.getInt("DisabledBoxBorderColor");
        }
        if (tag.contains("BoxBorderThickness"))
        {
            this.boxBorderThickness = Math.max(0, Math.min(4, tag.getInt("BoxBorderThickness")));
        }
        if (tag.contains("TextOffset"))
        {
            this.textOffset = tag.getInt("TextOffset");
        }
    }

    /**
     * Internal toggle element that draws the custom dark checkbox, optional
     * checkbox icons, optional label icon and label text with state-dependent
     * colors, borders and label texts. Its checked state always comes from
     * {@link GuiToggleElement#isToggled()}, which is kept in sync through
     * {@link GuiToggleElement#toggled(boolean)} on creation and on every
     * property update.
     */
    private class StyledToggleElement extends GuiToggleElement
    {
        public Boolean checkbox;
        public Integer hoverColor;
        public Integer disabledColor;
        public int baseColor = 0xffffff;
        public boolean baseTextShadow = true;
        public String labelOn = "";
        public String labelOff = "";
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
        public Integer boxBorderColor;
        public Integer hoverBoxBorderColor;
        public Integer disabledBoxBorderColor;
        public int boxBorderThickness = 1;
        public Integer checkColor;
        public Integer hoverCheckColor;
        public Integer disabledCheckColor;
        public int checkboxSize = 11;
        public String checkIcon = "";
        public String uncheckedIcon = "";
        public int textOffset = 0;

        public StyledToggleElement(MinecraftClient mc, IKey label, boolean state, Consumer<GuiToggleElement> callback)
        {
            super(mc, label, state, callback);
        }

        private int resolveBoxColor(boolean checked, boolean disabled, boolean hovered)
        {
            int normal;
            int hover;
            int disabledColor;

            if (checked)
            {
                normal = this.checkedBoxColor != null ? this.checkedBoxColor : McLib.primaryColor.get();
                hover = this.hoverCheckedBoxColor != null ? this.hoverCheckedBoxColor : normal;
                disabledColor = this.disabledCheckedBoxColor != null ? this.disabledCheckedBoxColor : normal;
            }
            else
            {
                normal = this.boxColor != null ? this.boxColor : 0xff242a35;
                hover = this.hoverBoxColor != null ? this.hoverBoxColor : (this.boxColor != null ? normal : 0xff313a4a);
                disabledColor = this.disabledBoxColor != null ? this.disabledBoxColor : (this.boxColor != null ? normal : 0xff1a1f27);
            }

            return disabled ? disabledColor : (hovered ? hover : normal);
        }

        private int resolveBoxBorderColor(boolean disabled, boolean hovered)
        {
            int normal = this.boxBorderColor != null ? this.boxBorderColor : 0xff4a5264;
            int hover = this.hoverBoxBorderColor != null ? this.hoverBoxBorderColor : (this.boxBorderColor != null ? normal : 0xff5d687c);
            int disabledColor = this.disabledBoxBorderColor != null ? this.disabledBoxBorderColor : (this.boxBorderColor != null ? normal : 0xff2c323d);

            return disabled ? disabledColor : (hovered ? hover : normal);
        }

        private int resolveCheckColor(boolean disabled, boolean hovered)
        {
            int normal = this.checkColor != null ? this.checkColor : 0xffffffff;
            int hover = this.hoverCheckColor != null ? this.hoverCheckColor : normal;
            int disabledColor = this.disabledCheckColor != null ? this.disabledCheckColor : normal;

            return disabled ? disabledColor : (hovered ? hover : normal);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            if (context.drawContext == null)
            {
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            boolean checked = this.isToggled();
            int text = disabled && this.disabledColor != null ? this.disabledColor
                : (hovered && this.hoverColor != null ? this.hoverColor : this.baseColor);
            String label = this.resolveLabel(checked);

            /* Explicit checkbox(true)/checkbox(false) overrides the client
             * setting; otherwise preserve McLib's classic toggle switch look
             * unless checkbox rendering is enabled. */
            boolean checkboxStyle = this.checkbox != null
                ? this.checkbox
                : Boolean.TRUE.equals(McLib.enableCheckboxRendering.get());

            if (!checkboxStyle)
            {
                IKey originalLabel = this.label;
                int originalColor = this.color;
                boolean originalShadow = this.textShadow;

                try
                {
                    this.label = IKey.str(label);
                    this.color = text;
                    this.textShadow = this.baseTextShadow;
                    super.drawSkin(context);
                }
                finally
                {
                    this.label = originalLabel;
                    this.color = originalColor;
                    this.textShadow = originalShadow;
                }

                return;
            }

            int size = Math.max(6, Math.min(24, this.checkboxSize));
            int boxX = this.area.x + 2;
            int boxY = this.area.y + (this.area.h - size) / 2;
            int boxArgb = GuiUIUtils.solidRgb(this.resolveBoxColor(checked, disabled, hovered));
            int borderThickness = Math.max(0, Math.min(4, this.boxBorderThickness));

            context.drawContext.fill(boxX, boxY, boxX + size, boxY + size, boxArgb);

            if (borderThickness > 0)
            {
                GuiUIUtils.drawOutline(context.drawContext, boxX, boxY, boxX + size, boxY + size,
                    GuiUIUtils.solidRgb(this.resolveBoxBorderColor(disabled, hovered)), borderThickness);
            }

            Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                this.disabledIconColor, disabled, hovered);
            int accentIconColor = iconState != null ? iconState : text;

            if (checked)
            {
                int check = this.resolveCheckColor(disabled, hovered);
                mchorse.mclib.client.gui.utils.Icon checkIcon = GuiUIUtils.icon(this.checkIcon);

                if (checkIcon.location != null)
                {
                    GuiUIUtils.drawIcon(context, checkIcon, boxX + size / 2, boxY + size / 2,
                        Math.max(4, size - 2), check);
                }
                else
                {
                    String cross = "x";
                    int cw = GuiDraw.textWidth(this.font, cross);
                    int ch = GuiDraw.fontHeight(this.font);

                    GuiDraw.drawString(this.font, cross, boxX + (size - cw + 1) / 2,
                        boxY + (size - ch) / 2 + 1, check, this.baseTextShadow);
                }
            }
            else if (this.uncheckedIcon != null && !this.uncheckedIcon.isEmpty())
            {
                GuiUIUtils.drawIcon(context, this.uncheckedIcon, boxX + size / 2, boxY + size / 2,
                    Math.max(4, size - 2), accentIconColor);
            }

            int textX = boxX + size + 5;
            int centerY = this.area.my();

            if (this.icon != null && !this.icon.isEmpty())
            {
                int is = Math.max(4, Math.min(48, this.iconSize));

                GuiUIUtils.drawIcon(context, this.icon, textX + is / 2, centerY, is, accentIconColor);
                textX += is + 4;
            }

            int y = centerY - GuiDraw.fontHeight(this.font) / 2 + this.textOffset;

            GuiDraw.drawString(this.font, label, textX, y, text, this.baseTextShadow);
            GuiDraw.drawLockedArea(this);
        }

        private String resolveLabel(boolean checked)
        {
            String label = this.label == null ? "" : this.label.get();

            if (checked)
            {
                if (this.labelOn != null && !this.labelOn.isEmpty())
                {
                    label = this.labelOn;
                }
            }
            else if (this.labelOff != null && !this.labelOff.isEmpty())
            {
                label = this.labelOff;
            }

            return label;
        }
    }
}
