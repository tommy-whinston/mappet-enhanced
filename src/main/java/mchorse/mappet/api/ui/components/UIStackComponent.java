package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Item stack (slot) UI component.
 *
 * <p>This component allows users to input an item stack. The value that gets written
 * to UI context's data (if ID is present) is an NBT compound tag.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#item()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var stack = ui.item().id("stack").tooltip("To dupe an item, please pick that item.");
 *
 *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "stack")
 *        {
 *            var item = mappet.createItem(data.getCompound("stack"));
 *            var pos = c.getSubject().getPosition();
 *
 *            c.getWorld().dropItemStack(item, pos.x, pos.y + 2, pos.z);
 *
 *            // Item stack UI component also includes the slot from which
 *            // item was picked from player's inventory. -1 means it was
 *            // picked from elsewhere (from search or pasted into the
 *            // field)
 *            var slot = data.getInt("stack.slot");
 *
 *            if (slot >= 0)
 *            {
 *                // When slot isn't -1, you can access it from player's inventory
 *                var corresponding = c.getSubject().getInventory().getStack(slot);
 *
 *                c.send("Item " + corresponding.getMinecraftItemStack() + " was taken from slot " + slot);
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UIStackComponent extends UIComponent
{
    public ItemStack stack = ItemStack.EMPTY;

    /** Optional slot background color in ARGB format. */
    public Integer background;
    /** Optional slot background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional slot background color when disabled in ARGB format. */
    public Integer disabledBackground;
    /** Optional slot background color while pressed in ARGB format. */
    public Integer pressedBackground;
    /** Optional normal slot border color in ARGB format. */
    public Integer borderColor;
    /** Optional slot border color on hover in ARGB format. */
    public Integer hoverBorderColor;
    /** Optional slot border color when disabled in ARGB format. */
    public Integer disabledBorderColor;
    /** Slot border thickness in pixels. */
    public int borderThickness = 1;
    /**
     * Corner radius of the slot background and border in pixels, clamped to
     * {@code 0..32}. Zero draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.item().radius(6);
     * }</pre>
     */
    public int radius = 0;
    /** Whether the item count is drawn on top of the item icon. */
    public boolean showCount = true;

    /**
     * Set the slot background color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code
     * ui.item().background(0xcc15181d).borderColors(0xff3a4150, 0xffffffff, 0xff22252b);
     * }</pre>
     *
     * @param color slot background ARGB color
     * @return this component
     */
    public UIStackComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the slot background color while the mouse cursor hovers over it.
     *
     * <pre>{@code
     * ui.item().background(0xcc15181d).hoverBackground(0xcc223344);
     * }</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIStackComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the slot background color while the component is disabled.
     *
     * <pre>{@code
     * ui.item().background(0xcc15181d).disabledBackground(0xcc101010).enabled(false);
     * }</pre>
     *
     * @param color disabled background ARGB color
     * @return this component
     */
    public UIStackComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the slot background color while the slot is pressed down.
     *
     * <pre>{@code
     * ui.item().background(0xcc15181d).pressedBackground(0xcc3355aa);
     * }</pre>
     *
     * @param color pressed background ARGB color
     * @return this component
     */
    public UIStackComponent pressedBackground(int color)
    {
        this.change("PressedBackground");
        this.pressedBackground = color;

        return this;
    }

    /**
     * Set the normal slot border color in ARGB format.
     *
     * <pre>{@code
     * ui.item().borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UIStackComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the slot border color while hovered.
     *
     * <pre>{@code
     * ui.item().borderColor(0xff3a4150).hoverBorderColor(0xffffffff);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UIStackComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the slot border color while the component is disabled.
     *
     * <pre>{@code
     * ui.item().borderColor(0xff3a4150).disabledBorderColor(0xff22252b);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UIStackComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled slot border colors at once.
     *
     * <pre>{@code
     * ui.item().borderColors(0xff3a4150, 0xffffffff, 0xff22252b);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component
     */
    public UIStackComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the slot border thickness in pixels. Values below {@code 1} are
     * clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.item().borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIStackComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the slot background and border in pixels and
     * mark the {@code "Radius"} property as changed. Values are clamped to the
     * {@code 0..32} range; {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.item().background(0xcc15181d).borderColor(0xff3a4150).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIStackComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Enable or disable drawing the item count on top of the item icon.
     * Enabled by default.
     *
     * <pre>{@code
     * ui.item().showCount(false);
     * }</pre>
     *
     * @param showCount {@code true} to show the item count
     * @return this component
     */
    public UIStackComponent showCount(boolean showCount)
    {
        this.change("ShowCount");
        this.showCount = showCount;

        return this;
    }

    /**
     * Set the item displayed in this slot component from a script item stack.
     * Passing {@code null} clears the slot. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var stack = ui.item().id("stack").tooltip("An exhibit D.", 1);
     *
     *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *        stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var stack = ui.item().id("stack").tooltip("An exhibit D.", 1);
     *
     *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *        stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *        c.getClient().openUI(ui);
     *    }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack item stack to display, or {@code null} to clear the slot
     * @return this component
     */
    public UIStackComponent stack(IScriptItemStack stack)
    {
        return this.stack(stack == null ? null : stack.getMinecraftItemStack());
    }

    /**
     * Client-script overload accepting a client-side item stack wrapper.
     * Displays the given local item stack in this slot component. Passing
     * {@code null} clears the slot. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("slot");
     *
     *     stack.stack(c.getPlayer().getMainItem());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var stack = ui.item().id("slot");
     *
     *     stack.stack(c.getPlayer().getMainItem());
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack item stack to display, or {@code null} to clear the slot
     * @return this component
     */
    public UIStackComponent stack(mchorse.mappet.api.scripts.client.user.IScriptItemStack stack)
    {
        return this.stack(stack == null ? null : stack.getMinecraftItemStack());
    }

    /**
     * Set the item displayed in this slot component from a raw Minecraft item
     * stack. The stack is copied; passing {@code null} clears the slot. See
     * also {@link #stack(IScriptItemStack)}. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond").getMinecraftItemStack());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond").getMinecraftItemStack());
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack Minecraft item stack to display, or {@code null} to clear
     * @return this component
     */
    public UIStackComponent stack(ItemStack stack)
    {
        this.change("Stack");

        this.stack = stack == null ? ItemStack.EMPTY : stack.copy();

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

        if (key.equals("Stack"))
        {
            ((GuiSlotElement) element).setStack(this.stack);
        }
        /* Background, border, radius and showCount changes are read directly
           from this component by StyledSlotElement#drawSkin on every frame. */
    }

    /**
     * Create the client-side item slot GUI element for the given Minecraft
     * client and UI context. When the component has an ID, selecting an item
     * writes its NBT under the component's ID and the source inventory slot
     * index under {@code id + ".slot"} in the context data. You normally create
     * stack components through {@link IMappetUIBuilder#item()}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond_sword"));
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
        final StyledSlotElement element = new StyledSlotElement(mc);

        element.callback = this.id.isEmpty() ? null : (stack) ->
        {
            context.data.put(this.id, mchorse.mappet.compat.NbtCompat.write(stack));
            context.data.putInt(this.id + ".slot", element.lastSlot);
            context.dirty(this.id, this.updateDelay);
        };
        element.setStack(this.stack);
        element.drawDisabled = false;

        return this.apply(element, context);
    }

    /**
     * Write this component's current item stack into the given NBT compound
     * under the component's ID when the ID is not empty. Used to populate the
     * initial UI context data before the screen is opened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.id("stack");
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write component data into
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.put(this.id, mchorse.mappet.compat.NbtCompat.write(this.stack));
        }
    }

    /**
     * Serialize this stack component and its current item stack into the given
     * NBT compound. The item stack is stored under the {@code "Stack"} key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.id("stack");
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.serializeNBT(tag.getNbtCompound());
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

        tag.put("Stack", mchorse.mappet.compat.NbtCompat.write(this.stack));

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
        if (this.pressedBackground != null)
        {
            tag.putInt("PressedBackground", this.pressedBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }
        if (this.disabledBorderColor != null)
        {
            tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", Math.max(0, Math.min(32, this.radius)));
        tag.putBoolean("ShowCount", this.showCount);
    }

    /**
     * Load this stack component's item stack from the {@code "Stack"} compound
     * in the given NBT data when that key is present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.serializeNBT(tag.getNbtCompound());
     *
     *     var copy = ui.item();
     *
     *     copy.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded item count: " + copy.stack.getCount());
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

        if (tag.contains("Stack"))
        {
            this.stack = ItemStack.fromNbt(tag.getCompound("Stack"));
        }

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
        if (tag.contains("PressedBackground"))
        {
            this.pressedBackground = tag.getInt("PressedBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("ShowCount"))
        {
            this.showCount = tag.getBoolean("ShowCount");
        }
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    @Environment(EnvType.CLIENT)
    private class StyledSlotElement extends GuiSlotElement
    {
        StyledSlotElement(MinecraftClient mc)
        {
            super(mc, 0, null);
        }

        private int radiusValue()
        {
            return Math.max(0, Math.min(32, UIStackComponent.this.radius));
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            int radius = this.radiusValue();
            boolean customBg = UIStackComponent.this.background != null
                || UIStackComponent.this.hoverBackground != null
                || UIStackComponent.this.disabledBackground != null
                || UIStackComponent.this.pressedBackground != null
                || !UIStackComponent.this.showCount
                || radius > 0;
            boolean customBorder = UIStackComponent.this.borderColor != null
                || UIStackComponent.this.hoverBorderColor != null
                || UIStackComponent.this.disabledBorderColor != null;

            if (!customBg)
            {
                super.drawSkin(context);

                if (customBorder)
                {
                    this.drawSlotBorder(context);
                }

                return;
            }

            DrawContext draw = context.drawContext;
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            boolean pressed = this.pressed && !disabled;
            Integer bg;

            if (disabled && UIStackComponent.this.disabledBackground != null)
            {
                bg = UIStackComponent.this.disabledBackground;
            }
            else if (pressed && UIStackComponent.this.pressedBackground != null)
            {
                bg = UIStackComponent.this.pressedBackground;
            }
            else
            {
                bg = GuiUIUtils.stateColor(UIStackComponent.this.background,
                    UIStackComponent.this.hoverBackground, UIStackComponent.this.disabledBackground,
                    disabled, hovered);
            }

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                int fill = bg != null ? normalizeColor(bg) : 0xffc6c6c6;

                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    fill, radius);

                ItemStack stack = this.getStack();
                int itemX = this.area.mx() - 8;
                int itemY = this.area.my() - 8;

                if (!stack.isEmpty())
                {
                    if (UIStackComponent.this.showCount)
                    {
                        GuiInventoryElement.drawItemStack(stack, itemX, itemY, null);
                    }
                    else
                    {
                        draw.drawItem(stack, itemX, itemY);
                    }
                }

                if (this.area.isInside(context))
                {
                    context.tooltip.set(context, this);
                }
            }

            if (this.drawDisabled && McLib.enableBorders.get())
            {
                GuiDraw.drawLockedArea(this);
            }

            if (customBorder)
            {
                this.drawSlotBorder(context);
            }
        }

        private void drawSlotBorder(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            Integer border = GuiUIUtils.stateColor(UIStackComponent.this.borderColor,
                UIStackComponent.this.hoverBorderColor, UIStackComponent.this.disabledBorderColor,
                disabled, hovered);

            if (border != null && context.drawContext != null)
            {
                GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y,
                    this.area.ex(), this.area.ey(), normalizeColor(border),
                    Math.max(1, UIStackComponent.this.borderThickness), this.radiusValue());
            }
        }
    }
}
