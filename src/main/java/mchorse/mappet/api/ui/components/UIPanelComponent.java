package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Styled container panel UI component.
 *
 * <p>This component is a parent container that draws a customizable background,
 * border and optional drop shadow behind its child components. Unlike layout
 * containers, children are positioned relative to the panel's padded content
 * area using the usual positioning methods ({@code xy}, {@code rxy},
 * {@code wh}, {@code anchor} and so on). A column, row or grid layout can be
 * placed inside the panel when stacked children are needed.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var panel = ui.panel(0xcc15181d);
 *
 *     panel.getCurrent().padding(10).borderColors(0x3a4150, 0x3a4150, 0x22252b)
 *         .borderThickness(1).rxy(0.5, 0.5).wh(220, 140).anchor(0.5);
 *     panel.label("Profile").xy(0, 0).wh(200, 12);
 *     panel.textbox("Steve").id("name").xy(0, 18).wh(200, 20);
 *     panel.button("Save").id("save").xy(0, 46).wh(200, 20);
 *     panel.end();
 *
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIPanelComponent extends UIParentComponent
{
    /** Optional panel background color in ARGB format. */
    public Integer background;
    /** Optional panel background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional panel background color when disabled in ARGB format. */
    public Integer disabledBackground;

    /** Normal border color in ARGB format. */
    public Integer borderColor;
    /** Hover border color in ARGB format. */
    public Integer hoverBorderColor;
    /** Disabled border color in ARGB format. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Inner padding between the panel border and its children in pixels. */
    public int padding = 0;

    /** Optional drop shadow color in ARGB format. */
    public Integer shadowColor;

    /** Drop shadow offset in pixels. */
    public int shadowOffset = 2;

    /** Corner radius of the panel background, border and shadow in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /**
     * Set the panel background color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.panel().background(0xcc15181d);}</pre>
     *
     * @param color background ARGB color
     * @return this component
     */
    public UIPanelComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the panel background color while the mouse cursor hovers over it.
     *
     * <pre>{@code ui.panel().background(0xcc15181d).hoverBackground(0xcc1d222b);}</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIPanelComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the panel background color while the component is disabled.
     *
     * <pre>{@code ui.panel().background(0xcc15181d).disabledBackground(0xaa101216).enabled(false);}</pre>
     *
     * @param color disabled background ARGB color
     * @return this component
     */
    public UIPanelComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors as ARGB hex integers.
     *
     * <pre>{@code ui.panel().borderColors(0x3a4150, 0x5a6578, 0x22252b);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIPanelComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the panel border thickness in pixels. Values below {@code 1} are
     * clamped to {@code 1}.
     *
     * <pre>{@code ui.panel().borderColors(0x3a4150, 0x5a6578, 0x22252b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIPanelComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the inner padding in pixels between the panel frame and its child
     * components. Negative values are clamped to {@code 0}.
     *
     * <pre>{@code ui.panel().padding(8);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UIPanelComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, padding);

        return this;
    }

    /**
     * Set the drop shadow color in ARGB ({@code 0xAARRGGBB}) format. The shadow
     * is drawn behind the panel with a small offset to give it depth.
     *
     * <pre>{@code ui.panel().background(0xcc15181d).shadow(0x66000000);}</pre>
     *
     * @param color shadow ARGB color
     * @return this component
     */
    public UIPanelComponent shadow(int color)
    {
        this.change("ShadowColor");
        this.shadowColor = color;

        return this;
    }

    /**
     * Set the drop shadow color and offset in pixels.
     *
     * <pre>{@code ui.panel().background(0xcc15181d).shadow(0x66000000, 4);}</pre>
     *
     * @param color shadow ARGB color
     * @param offset shadow offset in pixels
     * @return this component
     */
    public UIPanelComponent shadow(int color, int offset)
    {
        this.change("ShadowColor", "ShadowOffset");
        this.shadowColor = color;
        this.shadowOffset = offset;

        return this;
    }

    /**
     * Set the corner radius of the panel background, border and drop shadow
     * in pixels. Values are clamped to {@code 0..32}; {@code 0} draws sharp
     * corners.
     *
     * <pre>{@code ui.panel(0xcc15181d).radius(8);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIPanelComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the client-side panel element with its styled background and
     * child components for the given Minecraft client and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var panel = ui.panel(0xcc15181d);
     *
     *     panel.getCurrent().padding(8).rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     panel.label("Inside panel").xy(0, 0).wh(184, 12);
     *     panel.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        PanelElement panel = new PanelElement(mc, Math.max(0, this.padding));

        this.applyTo(panel);

        for (UIComponent component : this.getChildComponents())
        {
            GuiElement created = (GuiElement) component.create(mc, context);

            created.flex().relative(panel.content);
            panel.content.add(created);
        }

        return this.apply(panel, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof PanelElement panel)
        {
            this.applyTo(panel);

            if ("Padding".equals(key))
            {
                panel.setPadding(Math.max(0, this.padding));

                if (panel.getRoot() != null)
                {
                    panel.getRoot().resize();
                }
                else
                {
                    panel.resize();
                }
            }
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(PanelElement panel)
    {
        panel.background = this.background;
        panel.hoverBackground = this.hoverBackground;
        panel.disabledBackground = this.disabledBackground;
        panel.borderColor = this.borderColor;
        panel.hoverBorderColor = this.hoverBorderColor;
        panel.disabledBorderColor = this.disabledBorderColor;
        panel.borderThickness = Math.max(1, this.borderThickness);
        panel.shadowColor = this.shadowColor;
        panel.shadowOffset = this.shadowOffset;
        panel.radius = Math.max(0, Math.min(32, this.radius));
    }

    /**
     * Serialize this panel component, its style properties and all child
     * components into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var panel = ui.panel(0xcc15181d);
     *     var tag = mappet.createCompound();
     *
     *     panel.getCurrent().padding(8);
     *     panel.label("Inside").xy(0, 0).wh(100, 12);
     *     panel.getCurrent().serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *     panel.end();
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
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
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
        tag.putInt("Padding", this.padding);
        if (this.shadowColor != null)
        {
            tag.putInt("ShadowColor", this.shadowColor);
        }
        tag.putInt("ShadowOffset", this.shadowOffset);
        tag.putInt("Radius", this.radius);
    }

    /**
     * Restore this panel component, its style properties and child components
     * from the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var panel = ui.panel();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Background", 0xcc15181d);
     *     tag.setInt("Padding", 8);
     *     panel.getCurrent().deserializeNBT(tag.getNbtCompound());
     *     panel.end();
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
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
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
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, tag.getInt("Padding"));
        }
        if (tag.contains("ShadowColor"))
        {
            this.shadowColor = tag.getInt("ShadowColor");
        }
        if (tag.contains("ShadowOffset"))
        {
            this.shadowOffset = tag.getInt("ShadowOffset");
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }

    @Environment(EnvType.CLIENT)
    private static class PanelElement extends GuiElement
    {
        public final GuiElement content;
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public Integer shadowColor;
        public int shadowOffset = 2;
        /** Corner radius of the panel background, border and shadow in pixels. */
        public int radius;

        public PanelElement(MinecraftClient mc, int padding)
        {
            super(mc);

            this.content = new GuiElement(mc);
            this.add(this.content);
            this.setPadding(padding);
        }

        public void setPadding(int padding)
        {
            this.content.flex().relative(this).xy(padding, padding).w(1F, -padding * 2).h(1F, -padding * 2);
        }

        @Override
        public void draw(GuiContext context)
        {
            if (context.drawContext != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.area.isInside(context);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                    this.disabledBackground, disabled, hovered);
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (this.shadowColor != null)
                {
                    GuiUIUtils.fillRounded(context.drawContext, this.area.x + this.shadowOffset,
                        this.area.y + this.shadowOffset, this.area.ex() + this.shadowOffset,
                        this.area.ey() + this.shadowOffset, this.shadowColor, this.radius);
                }

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), bg, this.radius);
                }

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y,
                        this.area.ex(), this.area.ey(), border, Math.max(1, this.borderThickness), this.radius);
                }
            }

            super.draw(context);
        }
    }
}
