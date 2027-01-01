package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.api.ui.utils.LayoutType;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.client.gui.utils.resizers.layout.ColumnResizer;
import mchorse.mclib.client.gui.utils.resizers.layout.GridResizer;
import mchorse.mclib.client.gui.utils.resizers.layout.RowResizer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Layout UI component.
 *
 * <p>This UI component does nothing, beside managing placement of other
 * components. Layout UI component have three different modes upon which
 * child components can be placed: column, row, and grid.</p>
 *
 * <p>Additionally, column mode supports scrolling when there are too many
 * components within its frame.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#layout()},
 * {@link IMappetUIBuilder#column(int)}, {@link IMappetUIBuilder#row(int)}, and
 * {@link IMappetUIBuilder#grid(int)} methods.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var column = ui.column(4, 10);
 *
 *        column.getCurrent().scroll().rxy(0.5, 0.5).w(240).rh(0.8).anchor(0.5);
 *
 *        var row = column.row(5);
 *        var name = row.column(4);
 *
 *        name.label("Name").h(8);
 *        name.textbox().id("name").h(20);
 *
 *        var lastname = row.column(4);
 *
 *        lastname.label("Last name").h(8);
 *        lastname.textbox().id("lastname").h(20);
 *
 *        column.toggle("I agree to ToS").id("toggle").h(14);
 *        column.text("The terms of service are following: you agree that your data will be used by an AI to generate funny cat and dog videos based entirely on your name and lastname.\n\nYou also agree to give us your time to view those videos, because we said so.").color(0xaaaaaa, false).marginTop(8);
 *        column.button("Oh... a button?").h(20).marginTop(12);
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 */
public class UILayoutComponent extends UIParentComponent
{
    public boolean scroll;
    public Integer scrollSize;
    public boolean horizontal;

    public LayoutType layoutType;
    public int margin;
    public int padding;

    public Integer width;
    public Integer items;

    /** Optional layout background color in ARGB format. */
    public Integer background;
    /** Optional layout background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional layout background color when disabled in ARGB format. */
    public Integer disabledBackground;

    /** Optional normal border color in ARGB format. */
    public Integer borderColor;
    /** Optional border color on hover in ARGB format. */
    public Integer hoverBorderColor;
    /** Optional border color when disabled in ARGB format. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /**
     * Corner radius of the layout background, shadow and border in pixels,
     * clamped to {@code 0..32}. Zero draws sharp rectangular corners. It does
     * not affect scrolling or the scrollbar.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().radius(6);
     * }</pre>
     */
    public int radius = 0;

    /** Optional drop shadow color in ARGB format. */
    public Integer shadowColor;
    /** Drop shadow offset in pixels. */
    public int shadowOffset = 2;

    /** Optional scrollbar thumb color in ARGB format. */
    public Integer scrollbarColor;
    /** Optional scrollbar track color in ARGB format. */
    public Integer scrollbarTrackColor;
    /** Scrollbar width in pixels, or {@code 0} for McLib's configured width. */
    public int scrollbarWidth;

    /**
     * Enables scrolling. This option works only with {@link IMappetUIBuilder#column(int)}
     * layout component.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var column = ui.column(4, 10);
     *
     *        column.getCurrent().scroll().rxy(0.5, 0.5).wh(200, 200).anchor(0.5);
     *
     *        column.label("Name").h(8);
     *        column.textbox().id("name").h(20);
     *        column.label("Last name").h(8);
     *        column.textbox().id("lastname").h(20);
     *
     *        column.toggle("I agree to ToS").id("toggle").h(14);
     *        column.text("The terms of service are following: you agree that your data will be used by an AI to generate funny cat and dog videos based entirely on your name and lastname.\n\nYou also agree to give us your time to view those videos, because we said so.").color(0xaaaaaa, false).marginTop(8);
     *
     *        for (var i = 0; i < 10; i++)
     *        {
     *            column.button("Button " + (i + 1)).h(20);
     *        }
     *
     *        column.text("These 10 buttons above demonstrate the ability of this layout element to scroll down.").marginTop(12);
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     */
    public UILayoutComponent scroll()
    {
        this.change("Scroll");

        this.scroll = true;

        return this;
    }

    /**
     * Set manually scroll size of the layout element. This works only with
     * basic {@link IMappetUIBuilder#layout()} component.
     *
     * <p>If {@link UILayoutComponent#horizontal()} was enabled earlier,
     * then this value will change the max scrollable to width, rather than
     * height.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var size = 400;
     *
     *        var ui = mappet.createUI().background();
     *
     *        // Demonstration of manual vertical scroll area
     *        var vertical = ui.layout();
     *
     *        vertical.getCurrent().scroll().scrollSize(size).rxy(0.25, 0.5).wh(150, 200).anchor(0.5);
     *        vertical.button("Top left").xy(10, 10).wh(100, 20);
     *        vertical.button("Middle").rx(0.5, -50).y(size / 2 - 10).wh(100, 20);
     *        vertical.button("Bottom right").rx(1, -110).y(size - 30).wh(100, 20);
     *
     *        ui.label("Vertical scroll").background(0x88000000).rx(0.25).ry(0.5, -120).wh(100, 20).anchorX(0.5).labelAnchor(0.5, 0);
     *
     *        // Demonstration of manual horizontal scroll area
     *        var horizontal = ui.layout();
     *
     *        horizontal.getCurrent().scroll().horizontal().scrollSize(size).rxy(0.75, 0.5).wh(150, 200).anchor(0.5);
     *        horizontal.button("Top left").xy(10, 10).wh(100, 20);
     *        horizontal.button("Middle").x(size / 2 - 50).ry(0.5, -10).wh(100, 20);
     *        horizontal.button("Bottom right").x(size - 110).ry(1, -30).wh(100, 20);
     *
     *        ui.label("Horizontal scroll").background(0x88000000).rx(0.75).ry(0.5, -120).wh(100, 20).anchorX(0.5).labelAnchor(0.5, 0);
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     */
    public UILayoutComponent scrollSize(int scrollSize)
    {
        this.change("ScrollSize");

        this.scrollSize = scrollSize;

        return this;
    }

    /**
     * Enables horizontal mode. This usable when {@link UILayoutComponent#scroll()}
     * is enabled.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var column = ui.column(4, 10);
     *
     *        column.getCurrent().scroll().horizontal().rxy(0.5, 0.5).wh(200, 80).anchor(0.5);
     *
     *        for (var i = 0; i < 5; i++)
     *        {
     *            column.button("Button " + (i + 1)).wh(80, 20);
     *        }
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @return this layout component for chaining
     */
    public UILayoutComponent horizontal()
    {
        this.change("Horizontal");

        this.horizontal = true;

        return this;
    }

    /**
     * Per component width (in pixels) that should be sustained within
     * {@link IMappetUIBuilder#grid(int)} layout type. This doesn't work with any other
     * component than grid.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var grid = ui.grid(4, 8);
     *
     *        grid.getCurrent().width(80).items(2).rxy(0.5, 0.5).wh(180, 120).anchor(0.5);
     *
     *        for (var i = 0; i < 6; i++)
     *        {
     *            grid.button("Item " + (i + 1)).h(20);
     *        }
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param width width of each grid cell in pixels
     * @return this layout component for chaining
     */
    public UILayoutComponent width(int width)
    {
        this.change("Width");

        this.width = width;

        return this;
    }

    /**
     * How many components per row that should be placed within
     * {@link IMappetUIBuilder#grid(int)} layout type. This option doesn't work with
     * any other component than grid.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var grid = ui.grid(4, 8);
     *
     *        grid.getCurrent().width(80).items(3).rxy(0.5, 0.5).wh(280, 120).anchor(0.5);
     *
     *        for (var i = 0; i < 6; i++)
     *        {
     *            grid.button("Item " + (i + 1)).h(20);
     *        }
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param items number of components per grid row
     * @return this layout component for chaining
     */
    public UILayoutComponent items(int items)
    {
        this.change("Items");

        this.items = items;

        return this;
    }

    /**
     * Set the layout background color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0x88000000).rxy(0.5, 0.5).wh(200, 240).anchor(0.5);
     * }</pre>
     *
     * @param color background ARGB color
     * @return this layout component
     */
    public UILayoutComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the layout background color while the mouse cursor hovers over it.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0x88000000).hoverBackground(0xaa223344);
     * }</pre>
     *
     * @param color hover background ARGB color
     * @return this layout component
     */
    public UILayoutComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the layout background color while the layout is disabled.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0x88000000).disabledBackground(0x55111111).enabled(false);
     * }</pre>
     *
     * @param color disabled background ARGB color
     * @return this layout component
     */
    public UILayoutComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the normal border color around the layout in ARGB format.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this layout component
     */
    public UILayoutComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color around the layout while hovered.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().borderColor(0xff3a4150).hoverBorderColor(0xff5a6578);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this layout component
     */
    public UILayoutComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color around the layout while disabled.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().borderColor(0xff3a4150).disabledBorderColor(0xff22252b);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this layout component
     */
    public UILayoutComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().borderColors(0xff3a4150, 0xff5a6578, 0xff22252b).borderThickness(1);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this layout component
     */
    public UILayoutComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().borderColor(0xff3a4150).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this layout component
     */
    public UILayoutComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the layout background, shadow and border in
     * pixels and mark the {@code "Radius"} property as changed. Values are
     * clamped to the {@code 0..32} range; {@code 0} draws sharp rectangular
     * corners. It does not affect scrolling or the scrollbar.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0x88000000).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this layout component
     */
    public UILayoutComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the drop shadow color with the default offset of {@code 2} pixels.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0xcc15181d).shadow(0x66000000);
     * }</pre>
     *
     * @param color shadow ARGB color
     * @return this layout component
     */
    public UILayoutComponent shadow(int color)
    {
        return this.shadow(color, 2);
    }

    /**
     * Set the drop shadow color and offset in pixels.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().background(0xcc15181d).shadow(0x66000000, 4);
     * }</pre>
     *
     * @param color shadow ARGB color
     * @param offset shadow offset in pixels
     * @return this layout component
     */
    public UILayoutComponent shadow(int color, int offset)
    {
        this.change("ShadowColor", "ShadowOffset");
        this.shadowColor = color;
        this.shadowOffset = offset;

        return this;
    }

    /**
     * Set the scrollbar thumb color in ARGB format. Only visible when
     * {@link #scroll()} is enabled and the content overflows.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().scroll().scrollbarColor(0xffffff);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this layout component
     */
    public UILayoutComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");
        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the scrollbar track background color in ARGB format.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().scroll().scrollbarTrackColor(0x22000000);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this layout component
     */
    public UILayoutComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");
        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().scroll().scrollbarColors(0x22000000, 0xffffff);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this layout component
     */
    public UILayoutComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");
        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the scrollbar width in pixels. Values are clamped to {@code 1..16};
     * a value of {@code 0} or less restores McLib's configured width.
     *
     * <pre>{@code
     * ui.column(4, 10).getCurrent().scroll().scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this layout component
     */
    public UILayoutComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");
        this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));

        return this;
    }

    /**
     * Creates the Minecraft GUI element for this layout component using the given
     * client instance and UI context. Child components are created recursively and
     * arranged according to the configured layout type (column, row or grid).
     *
     * <p>This is an internal client-side rendering method invoked automatically when
     * a Mappet UI containing this component is opened.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var column = ui.column(4, 10);
     *
     *        column.getCurrent().scroll().rxy(0.5, 0.5).w(200).rh(0.8).anchor(0.5);
     *        column.label("Name").h(8);
     *        column.textbox().id("name").h(20);
     *        column.button("Submit").id("submit").h(20);
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to build the components
     * @return root GUI element of this layout component
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiElement element;

        if (this.scroll)
        {
            StyledLayoutScrollElement scroll = new StyledLayoutScrollElement(mc,
                this.horizontal ? ScrollDirection.HORIZONTAL : ScrollDirection.VERTICAL);

            if (this.scrollSize != null)
            {
                scroll.scroll.scrollSize = this.scrollSize;
            }

            element = scroll;
        }
        else
        {
            element = new StyledLayoutElement(mc);
        }

        this.applyStyle(element);

        for (UIComponent component : this.getChildComponents())
        {
            GuiElement created = (GuiElement) component.create(mc, context);

            if (this.layoutType == null)
            {
                created.flex().relative(element);
            }

            element.add(created);
        }

        if (this.layoutType != null)
        {
            this.applyLayout(element, this.layoutType);
        }

        return this.apply(element, context);
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyLayout(GuiElement element, LayoutType type)
    {
        if (type == LayoutType.COLUMN)
        {
            ColumnResizer column = element.flex().column(this.margin);

            if (this.scroll)
            {
                column.scroll();
            }

            if (!this.horizontal)
            {
                column.vertical();
            }

            if (this.width != null)
            {
                column.width(this.width);
            }
            else
            {
                column.stretch();
            }

            column.padding(this.padding);
        }
        else if (type == LayoutType.ROW)
        {
            RowResizer row = element.flex().row(this.margin);

            if (this.width != null)
            {
                row.width(this.width);
            }

            row.padding(this.padding);
        }
        else if (type == LayoutType.GRID)
        {
            GridResizer grid = element.flex().grid(this.margin);

            if (this.width != null)
            {
                grid.width(this.width);
            }

            if (this.items != null)
            {
                grid.items(this.items);
            }

            grid.padding(this.padding);
        }
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        this.applyStyle(element);

        if (key.equals("ScrollSize") && element instanceof GuiScrollElement && this.scrollSize != null)
        {
            ((GuiScrollElement) element).scroll.scrollSize = this.scrollSize;
        }
        else if ((key.equals("Scroll") || key.equals("Horizontal") || key.equals("Width") || key.equals("Items")
            || key.equals("Margin") || key.equals("Padding")) && this.layoutType != null)
        {
            this.applyLayout(element, this.layoutType);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyStyle(GuiElement element)
    {
        if (element instanceof StyledLayoutElement custom)
        {
            custom.style.applyFrom(this);
        }
        else if (element instanceof StyledLayoutScrollElement custom)
        {
            custom.style.applyFrom(this);
            custom.scroll.scrollbarWidth = this.scrollbarWidth > 0 ? this.scrollbarWidth : -1;
        }
    }

    /**
     * Serializes this layout component's scrolling, layout type, padding, width
     * and items per row settings into the given NBT compound. Child components are
     * serialized as well.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var grid = ui.grid(4, 8);
     *
     *        grid.getCurrent().width(80).items(2);
     *
     *        var tag = mappet.createCompound().getNbtCompound();
     *
     *        grid.getCurrent().serializeNBT(tag);
     *        c.send("Serialized layout: " + tag);
     *    }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putBoolean("Scroll", this.scroll);

        if (this.scrollSize != null)
        {
            tag.putInt("ScrollSize", this.scrollSize);
        }

        tag.putBoolean("Horizontal", this.horizontal);

        if (this.layoutType != null)
        {
            tag.putInt("LayoutType", this.layoutType.ordinal());
        }

        tag.putInt("Margin", this.margin);
        tag.putInt("Padding", this.padding);

        if (this.width != null)
        {
            tag.putInt("Width", this.width);
        }

        if (this.items != null)
        {
            tag.putInt("Items", this.items);
        }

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
        tag.putInt("Radius", Math.max(0, Math.min(32, this.radius)));

        if (this.shadowColor != null)
        {
            tag.putInt("ShadowColor", this.shadowColor);
        }

        tag.putInt("ShadowOffset", this.shadowOffset);

        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }

        tag.putInt("ScrollbarWidth", this.scrollbarWidth);
    }

    /**
     * Loads this layout component's scrolling, layout type, padding, width and items
     * per row settings from the given NBT compound, replacing its current layout
     * configuration and child components.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var grid = ui.grid(4, 8);
     *        var tag = mappet.createCompound('{Scroll:1b,Horizontal:0b,LayoutType:2,Width:80,Items:2,Margin:4,Padding:8}').getNbtCompound();
     *
     *        grid.getCurrent().deserializeNBT(tag);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param tag NBT compound containing serialized layout component data
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Scroll"))
        {
            this.scroll = tag.getBoolean("Scroll");
        }
        if (tag.contains("ScrollSize"))
        {
            this.scrollSize = tag.getInt("ScrollSize");
        }
        if (tag.contains("Horizontal"))
        {
            this.horizontal = tag.getBoolean("Horizontal");
        }

        if (tag.contains("LayoutType"))
        {
            int layoutType = tag.getInt("LayoutType");

            if (layoutType >= 0 && layoutType < LayoutType.values().length)
            {
                this.layoutType = LayoutType.values()[layoutType];
            }
        }

        if (tag.contains("Margin"))
        {
            this.margin = tag.getInt("Margin");
        }
        if (tag.contains("Padding"))
        {
            this.padding = tag.getInt("Padding");
        }
        if (tag.contains("Width"))
        {
            this.width = tag.getInt("Width");
        }
        if (tag.contains("Items"))
        {
            this.items = tag.getInt("Items");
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
        if (tag.contains("ShadowColor"))
        {
            this.shadowColor = tag.getInt("ShadowColor");
        }
        if (tag.contains("ShadowOffset"))
        {
            this.shadowOffset = tag.getInt("ShadowOffset");
        }
        if (tag.contains("ScrollbarColor"))
        {
            this.scrollbarColor = tag.getInt("ScrollbarColor");
        }
        if (tag.contains("ScrollbarTrackColor"))
        {
            this.scrollbarTrackColor = tag.getInt("ScrollbarTrackColor");
        }
        if (tag.contains("ScrollbarWidth"))
        {
            int width = tag.getInt("ScrollbarWidth");
            this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));
        }
    }

    @Environment(EnvType.CLIENT)
    private static class LayoutStyle
    {
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius;
        public Integer shadowColor;
        public int shadowOffset = 2;
        public Integer scrollbarColor;
        public Integer scrollbarTrackColor;

        void applyFrom(UILayoutComponent component)
        {
            this.background = component.background;
            this.hoverBackground = component.hoverBackground;
            this.disabledBackground = component.disabledBackground;
            this.borderColor = component.borderColor;
            this.hoverBorderColor = component.hoverBorderColor;
            this.disabledBorderColor = component.disabledBorderColor;
            this.borderThickness = Math.max(1, component.borderThickness);
            this.radius = Math.max(0, Math.min(32, component.radius));
            this.shadowColor = component.shadowColor;
            this.shadowOffset = component.shadowOffset;
            this.scrollbarColor = component.scrollbarColor;
            this.scrollbarTrackColor = component.scrollbarTrackColor;
        }

        void drawBack(GuiContext context, Area area, boolean disabled, boolean hovered)
        {
            if (context.drawContext == null || area.w <= 0 || area.h <= 0)
            {
                return;
            }

            Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                this.disabledBackground, disabled, hovered);

            if (this.shadowColor != null)
            {
                GuiUIUtils.fillRounded(context.drawContext, area.x + this.shadowOffset, area.y + this.shadowOffset,
                    area.ex() + this.shadowOffset, area.ey() + this.shadowOffset, normalize(this.shadowColor),
                    this.radius);
            }

            if (bg != null)
            {
                GuiUIUtils.fillRounded(context.drawContext, area.x, area.y, area.ex(), area.ey(),
                    normalize(bg), this.radius);
            }
        }

        void drawBorder(GuiContext context, Area area, boolean disabled, boolean hovered)
        {
            if (context.drawContext == null || area.w <= 0 || area.h <= 0)
            {
                return;
            }

            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, disabled, hovered);

            if (border != null)
            {
                GuiUIUtils.drawRoundedOutline(context.drawContext, area.x, area.y, area.ex(), area.ey(),
                    normalize(border), Math.max(1, this.borderThickness), this.radius);
            }
        }

        static int normalize(int color)
        {
            return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class StyledLayoutElement extends GuiElement
    {
        final LayoutStyle style = new LayoutStyle();

        StyledLayoutElement(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);

            this.style.drawBack(context, this.area, disabled, hovered);
            super.draw(context);
            this.style.drawBorder(context, this.area, disabled, hovered);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class StyledLayoutScrollElement extends GuiScrollElement
    {
        final LayoutStyle style = new LayoutStyle();

        StyledLayoutScrollElement(MinecraftClient mc, ScrollDirection direction)
        {
            super(mc, direction);

            StyledLayoutScrollArea styled = new StyledLayoutScrollArea(0, this.style);

            styled.direction = direction;
            styled.scrollSpeed = 20;
            this.scroll = styled;
            this.area = styled;
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);

            this.style.drawBack(context, this.area, disabled, hovered);
            super.draw(context);
            this.style.drawBorder(context, this.area, disabled, hovered);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class StyledLayoutScrollArea extends ScrollArea
    {
        final LayoutStyle style;

        StyledLayoutScrollArea(int scrollItemSize, LayoutStyle style)
        {
            super(scrollItemSize);

            this.style = style;
        }

        @Override
        public void drawScrollbar()
        {
            Integer thumb = this.style.scrollbarColor;
            Integer track = this.style.scrollbarTrackColor;

            if (thumb == null && track == null)
            {
                super.drawScrollbar();
                return;
            }

            int side = this.direction.getSide(this);

            if (this.scrollSize <= side)
            {
                return;
            }

            int width = this.getScrollbarWidth();
            int bar = this.getScrollBar(side / 2);
            int x1;
            int y1;
            int x2;
            int y2;

            if (this.direction == ScrollDirection.VERTICAL)
            {
                x1 = this.opposite ? this.x : this.ex() - width;
                x2 = x1 + width;
                y1 = this.y + (int) ((float) this.scroll / (float) (this.scrollSize - this.h) * (float) (this.h - bar));
                y2 = y1 + bar;
            }
            else
            {
                y1 = this.opposite ? this.y : this.ey() - width;
                y2 = y1 + width;
                x1 = this.x + (int) ((float) this.scroll / (float) (this.scrollSize - this.w) * (float) (this.w - bar));
                x2 = x1 + bar;
            }

            if (track != null)
            {
                if (this.direction == ScrollDirection.VERTICAL)
                {
                    GuiDraw.drawRect(x1, this.y, x2, this.ey(), LayoutStyle.normalize(track));
                }
                else
                {
                    GuiDraw.drawRect(this.x, y1, this.ex(), y2, LayoutStyle.normalize(track));
                }
            }

            GuiDraw.drawRect(x1, y1, x2, y2,
                thumb != null ? LayoutStyle.normalize(thumb) : 0xffa0a0a0);
        }
    }
}
