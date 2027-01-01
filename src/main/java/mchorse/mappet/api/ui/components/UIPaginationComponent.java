package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiPaginationElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Pagination bar UI component.
 *
 * <p>This component displays an HTML/CSS-style pagination bar consisting of a
 * previous page button, page number buttons, optional ellipsis separators and
 * a next page button. It is useful for splitting long lists, tables or step
 * sequences into pages. {@link #pages} sets the total number of pages,
 * {@link #current} selects the active zero-based page, and
 * {@link #prevLabel} / {@link #nextLabel} customize the edge button labels.</p>
 *
 * <p>When there are up to seven pages every page number is shown. With more
 * pages and {@link #showEdges} enabled (the default), the bar keeps the first
 * and last pages visible, shows the current page with its immediate
 * neighbors, and inserts non-clickable ellipsis separators for skipped
 * ranges, which produces the familiar {@code 1 … 4 5 6 … 12} pattern. When
 * {@link #showEdges} is disabled, a plain window of five pages around the
 * current page is shown instead. Clicking an ellipsis, the current page or an
 * unavailable previous/next button does nothing.</p>
 *
 * <p>Every visual state (normal, hovered, active/selected page, hovered
 * active page, disabled page and disabled/unavailable previous/next button)
 * has its own optional color field. All color fields are nullable: when a
 * field is {@code null}, the client element falls back to a readable dark
 * theme with a bright sky blue active page, dark text on the active page and
 * muted gray text for disabled controls. Backgrounds, borders, text shadow,
 * border thickness, gap between buttons and inner padding are all
 * customizable.</p>
 *
 * <p>When this component has a non-empty ID, clicking a button that changes
 * the page writes the zero-based page index as an integer under {@code id}
 * and the one-based page number as a string under {@code id + ".page"} into
 * the UI context data, then marks the component as dirty using its update
 * delay. The same keys are populated by {@link #populateData(NbtCompound)}
 * so the handler receives the initial page as well.</p>
 *
 * <p>This component is intended to be created through the
 * {@code ui.pagination(...)} builder method on a UI builder obtained with
 * {@code mappet.createUI(...)}. The example below shows a twelve-page bar
 * that reports the selected page to the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var pages = ui.pagination(12).id("pages").current(0);
 *
 *     pages.showEdges(true).gap(2).padding(2)
 *         .background(0xff0e1623).activeBackground(0xff38bdf8);
 *     pages.rxy(0.5, 0.5).wh(240, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "pages")
 *     {
 *         c.send("Page " + data.getString("pages.page") + " (#" + data.getInt("pages") + ")");
 *     }
 * }
 * }</pre>
 */
public class UIPaginationComponent extends UIComponent
{
    /**
     * Total number of pages. Values below one are clamped to one when set
     * through {@link #pages(int)} and in client rendering, data population
     * and serialization. The default is {@code 1}.
     */
    public int pages = 1;

    /**
     * Zero-based index of the current page. Values are clamped to
     * {@code 0..pages-1} when set through {@link #current(int)}, populated,
     * serialized and rendered. The default is {@code 0}.
     */
    public int current = 0;

    /**
     * Whether the first and last page buttons (separated by ellipsis
     * separators) stay visible when there are more than seven pages. When
     * disabled, only a five-page window around the current page is shown.
     * Defaults to {@code true}.
     */
    public boolean showEdges = true;

    /**
     * Label of the previous page button. Defaults to {@code "<"}.
     */
    public String prevLabel = "<";

    /**
     * Label of the next page button. Defaults to {@code ">"}.
     */
    public String nextLabel = ">";

    /**
     * Optional background color of normal buttons, or {@code null} to use the
     * client default dark slate.
     */
    public Integer background;

    /**
     * Optional background color of hovered clickable buttons, or {@code null}
     * to use the client default.
     */
    public Integer hoverBackground;

    /**
     * Optional background color of unavailable previous/next buttons and all
     * buttons while the component is disabled, or {@code null} to use the
     * client default.
     */
    public Integer disabledBackground;

    /**
     * Optional background color of the active (current) page button, or
     * {@code null} to use the client default sky blue accent.
     */
    public Integer activeBackground;

    /**
     * Optional background color of the hovered active page button, or
     * {@code null} to use the client default light sky blue.
     */
    public Integer activeHoverBackground;

    /**
     * Optional text color of normal buttons, or {@code null} to use the
     * client default soft white.
     */
    public Integer textColor;

    /**
     * Optional text color of hovered clickable buttons, or {@code null} to use
     * the client default white.
     */
    public Integer textHoverColor;

    /**
     * Optional text color of the active page button, or {@code null} to use
     * the client default dark text.
     */
    public Integer textActiveColor;

    /**
     * Optional text color of unavailable or disabled buttons, or {@code null}
     * to use the client default muted gray.
     */
    public Integer textDisabledColor;

    /**
     * Optional border color of normal buttons, or {@code null} to use the
     * client default dark blue-gray.
     */
    public Integer borderColor;

    /**
     * Optional border color of hovered clickable buttons, or {@code null} to
     * use the client default lighter blue-gray.
     */
    public Integer hoverBorderColor;

    /**
     * Optional border color of unavailable or disabled buttons, or
     * {@code null} to use the client default dark blue-gray.
     */
    public Integer disabledBorderColor;

    /**
     * Optional border color of the active page button, or {@code null} to use
     * the client default sky blue accent.
     */
    public Integer activeBorderColor;

    /**
     * Border thickness of buttons in pixels. Clamped to {@code 0..16};
     * {@code 0} disables borders. Default is 1.
     */
    public int borderThickness = 1;

    /**
     * Horizontal gap between buttons in pixels. Clamped to {@code 0..32};
     * default is 2.
     */
    public int gap = 2;

    /**
     * Inner padding between the component edges and the buttons in pixels.
     * Clamped to {@code 0..32}; default is 2.
     */
    public int padding = 2;

    /**
     * Corner radius of the buttons and their borders in pixels. Clamped to
     * {@code 0..32}; the default is {@code 0} (sharp rectangular corners).
     *
     * <pre>{@code
     * ui.pagination(10).radius(4);
     * }</pre>
     */
    public int radius = 0;

    /**
     * Whether button labels are drawn with a drop shadow. Enabled by default.
     */
    public boolean textShadow = true;

    /**
     * Create a new pagination component with a single page and the first page
     * selected. Usually created through the {@code ui.pagination(...)} builder
     * method rather than directly.
     *
     * <pre>{@code
     * var pages = ui.pagination(12).id("pages").current(0);
     * }</pre>
     */
    public UIPaginationComponent()
    {
        super();
    }

    /**
     * Set the total number of pages displayed by this pagination bar and mark
     * the {@code "Pages"} property as changed. Values below one are clamped to
     * one. When the current page lies outside the new range it is clamped to
     * the last page. The default is one page.
     *
     * <pre>{@code
     * ui.pagination(10).pages(20);
     * }</pre>
     *
     * @param pages total number of pages, clamped to at least 1
     * @return this component for chaining
     */
    public UIPaginationComponent pages(int pages)
    {
        int value = Math.max(1, pages);
        int next = clamp(this.current, 0, value - 1);

        if (this.pages != value)
        {
            this.change("Pages");
            this.pages = value;
        }

        if (this.current != next)
        {
            this.change("Current");
            this.current = next;
        }

        return this;
    }

    /**
     * Set the zero-based index of the current page and mark the
     * {@code "Current"} property as changed. Values are clamped to
     * {@code 0..pages-1} using the current total number of pages. Clicking a
     * page button on the client updates this index and reports it to the
     * handler. The default is {@code 0}.
     *
     * <pre>{@code
     * ui.pagination(10).id("pages").current(2);
     * }</pre>
     *
     * @param current zero-based current page index, clamped to the valid range
     * @return this component for chaining
     */
    public UIPaginationComponent current(int current)
    {
        int value = clamp(current, 0, Math.max(1, this.pages) - 1);

        if (this.current != value)
        {
            this.change("Current");
            this.current = value;
        }

        return this;
    }

    /**
     * Alias for {@link #current(int)}. Set the zero-based index of the current
     * page and mark the {@code "Current"} property as changed. Values are
     * clamped to {@code 0..pages-1} using the current total number of pages.
     *
     * <pre>{@code
     * ui.pagination(10).id("pages").selected(2);
     * }</pre>
     *
     * @param selected zero-based current page index, clamped to the valid range
     * @return this component for chaining
     */
    public UIPaginationComponent selected(int selected)
    {
        return this.current(selected);
    }

    /**
     * Set whether the first and last page buttons (separated by ellipsis
     * separators) stay visible when there are more than seven pages, and mark
     * the {@code "ShowEdges"} property as changed.
     *
     * <p>When enabled, the bar shows the first page, the current page with its
     * neighbors, the last page and ellipsis separators for skipped ranges.
     * When disabled, a plain window of five pages around the current page is
     * shown instead. Defaults to {@code true}.</p>
     *
     * <pre>{@code
     * ui.pagination(20).showEdges(false);
     * }</pre>
     *
     * @param showEdges true to keep first/last pages visible, false for a plain window
     * @return this component for chaining
     */
    public UIPaginationComponent showEdges(boolean showEdges)
    {
        this.change("ShowEdges");

        this.showEdges = showEdges;

        return this;
    }

    /**
     * Set the label of the previous page button and mark the
     * {@code "PrevLabel"} property as changed. Passing {@code null} clears the
     * label. The default is {@code "<"}.
     *
     * <pre>{@code
     * ui.pagination(10).prevLabel("Prev");
     * }</pre>
     *
     * @param prevLabel previous button label, or null to clear it
     * @return this component for chaining
     */
    public UIPaginationComponent prevLabel(String prevLabel)
    {
        this.change("PrevLabel");

        this.prevLabel = prevLabel == null ? "" : prevLabel;

        return this;
    }

    /**
     * Set the label of the next page button and mark the {@code "NextLabel"}
     * property as changed. Passing {@code null} clears the label. The default
     * is {@code ">"}.
     *
     * <pre>{@code
     * ui.pagination(10).nextLabel("Next");
     * }</pre>
     *
     * @param nextLabel next button label, or null to clear it
     * @return this component for chaining
     */
    public UIPaginationComponent nextLabel(String nextLabel)
    {
        this.change("NextLabel");

        this.nextLabel = nextLabel == null ? "" : nextLabel;

        return this;
    }

    /**
     * Set the background color of normal buttons in ARGB ({@code 0xAARRGGBB})
     * format and mark the {@code "Background"} property as changed. When not
     * set, the client uses its default dark slate color.
     *
     * <pre>{@code
     * ui.pagination(10).background(0xff0e1623);
     * }</pre>
     *
     * @param color normal button background color
     * @return this component for chaining
     */
    public UIPaginationComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color of hovered clickable buttons in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "HoverBackground"}
     * property as changed. When not set, the client uses its default hover
     * color.
     *
     * <pre>{@code
     * ui.pagination(10).hoverBackground(0xff18263b);
     * }</pre>
     *
     * @param color hovered button background color
     * @return this component for chaining
     */
    public UIPaginationComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color of unavailable previous/next buttons and of
     * all buttons while the component is disabled, in ARGB
     * ({@code 0xAARRGGBB}) format, and mark the {@code "DisabledBackground"}
     * property as changed. When not set, the client uses its default disabled
     * color.
     *
     * <pre>{@code
     * ui.pagination(10).disabledBackground(0xff080e17).enabled(false);
     * }</pre>
     *
     * @param color disabled button background color
     * @return this component for chaining
     */
    public UIPaginationComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the background color of the active (current) page button in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "ActiveBackground"}
     * property as changed. When not set, the client uses its default sky blue
     * accent.
     *
     * <pre>{@code
     * ui.pagination(10).activeBackground(0xff38bdf8);
     * }</pre>
     *
     * @param color active page button background color
     * @return this component for chaining
     */
    public UIPaginationComponent activeBackground(int color)
    {
        this.change("ActiveBackground");

        this.activeBackground = color;

        return this;
    }

    /**
     * Set the background color of the active (current) page button while the
     * pointer hovers over it, in ARGB ({@code 0xAARRGGBB}) format, and mark
     * the {@code "ActiveHoverBackground"} property as changed. When not set,
     * the client uses its default light sky blue color.
     *
     * <pre>{@code
     * ui.pagination(10).activeHoverBackground(0xff7dd3fc);
     * }</pre>
     *
     * @param color hovered active page button background color
     * @return this component for chaining
     */
    public UIPaginationComponent activeHoverBackground(int color)
    {
        this.change("ActiveHoverBackground");

        this.activeHoverBackground = color;

        return this;
    }

    /**
     * Set the text color of normal buttons in ARGB ({@code 0xAARRGGBB})
     * format and mark the {@code "TextColor"} property as changed. When not
     * set, the client uses its default soft white color.
     *
     * <pre>{@code
     * ui.pagination(10).textColor(0xffe6edf6);
     * }</pre>
     *
     * @param color normal button text color
     * @return this component for chaining
     */
    public UIPaginationComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the text color of hovered clickable buttons in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "TextHoverColor"}
     * property as changed. When not set, the client uses its default white
     * color.
     *
     * <pre>{@code
     * ui.pagination(10).textHoverColor(0xffffffff);
     * }</pre>
     *
     * @param color hovered button text color
     * @return this component for chaining
     */
    public UIPaginationComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");

        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the text color of the active page button in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "TextActiveColor"}
     * property as changed. When not set, the client uses its default dark text
     * color, which stays readable on the bright active background.
     *
     * <pre>{@code
     * ui.pagination(10).textActiveColor(0xff06121c);
     * }</pre>
     *
     * @param color active page button text color
     * @return this component for chaining
     */
    public UIPaginationComponent textActiveColor(int color)
    {
        this.change("TextActiveColor");

        this.textActiveColor = color;

        return this;
    }

    /**
     * Set the text color of unavailable previous/next buttons and of all
     * buttons while the component is disabled, in ARGB
     * ({@code 0xAARRGGBB}) format, and mark the {@code "TextDisabledColor"}
     * property as changed. When not set, the client uses its default muted
     * gray color.
     *
     * <pre>{@code
     * ui.pagination(10).textDisabledColor(0xff64748b).enabled(false);
     * }</pre>
     *
     * @param color disabled button text color
     * @return this component for chaining
     */
    public UIPaginationComponent textDisabledColor(int color)
    {
        this.change("TextDisabledColor");

        this.textDisabledColor = color;

        return this;
    }

    /**
     * Set the border color of normal buttons in ARGB ({@code 0xAARRGGBB})
     * format and mark the {@code "BorderColor"} property as changed. When not
     * set, the client uses its default dark blue-gray color.
     *
     * <pre>{@code
     * ui.pagination(10).borderColor(0xff25384f).borderThickness(1);
     * }</pre>
     *
     * @param color normal button border color
     * @return this component for chaining
     */
    public UIPaginationComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color of hovered clickable buttons in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "HoverBorderColor"}
     * property as changed. When not set, the client uses its default lighter
     * blue-gray color.
     *
     * <pre>{@code
     * ui.pagination(10).hoverBorderColor(0xff4b7196);
     * }</pre>
     *
     * @param color hovered button border color
     * @return this component for chaining
     */
    public UIPaginationComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color of unavailable previous/next buttons and of all
     * buttons while the component is disabled, in ARGB
     * ({@code 0xAARRGGBB}) format, and mark the {@code "DisabledBorderColor"}
     * property as changed. When not set, the client uses its default dark
     * blue-gray color.
     *
     * <pre>{@code
     * ui.pagination(10).disabledBorderColor(0xff25384f).enabled(false);
     * }</pre>
     *
     * @param color disabled button border color
     * @return this component for chaining
     */
    public UIPaginationComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set the border color of the active page button in ARGB
     * ({@code 0xAARRGGBB}) format and mark the {@code "ActiveBorderColor"}
     * property as changed. When not set, the client uses its default sky blue
     * accent.
     *
     * <pre>{@code
     * ui.pagination(10).activeBorderColor(0xff38bdf8);
     * }</pre>
     *
     * @param color active page button border color
     * @return this component for chaining
     */
    public UIPaginationComponent activeBorderColor(int color)
    {
        this.change("ActiveBorderColor");

        this.activeBorderColor = color;

        return this;
    }

    /**
     * Set the border thickness of buttons in pixels and mark the
     * {@code "BorderThickness"} property as changed. Values are clamped to
     * {@code 0..16}; {@code 0} disables borders. The default is 1 pixel.
     *
     * <pre>{@code
     * ui.pagination(10).borderColor(0xff25384f).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to {@code 0..16}
     * @return this component for chaining
     */
    public UIPaginationComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = clamp(thickness, 0, 16);

        return this;
    }

    /**
     * Set the horizontal gap between buttons in pixels and mark the
     * {@code "Gap"} property as changed. Values are clamped to {@code 0..32};
     * the default is 2 pixels.
     *
     * <pre>{@code
     * ui.pagination(10).gap(4);
     * }</pre>
     *
     * @param gap gap between buttons in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIPaginationComponent gap(int gap)
    {
        this.change("Gap");

        this.gap = clamp(gap, 0, 32);

        return this;
    }

    /**
     * Set the inner padding between the component edges and the buttons in
     * pixels and mark the {@code "Padding"} property as changed. Values are
     * clamped to {@code 0..32}; the default is 2 pixels.
     *
     * <pre>{@code
     * ui.pagination(10).padding(4);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIPaginationComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = clamp(padding, 0, 32);

        return this;
    }

    /**
     * Set the corner radius of the buttons and their borders in pixels and
     * mark the {@code "Radius"} property as changed. Values are clamped to
     * {@code 0..32}; {@code 0} draws sharp rectangular corners. The default
     * is {@code 0}.
     *
     * <pre>{@code
     * ui.pagination(10).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIPaginationComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = clamp(radius, 0, 32);

        return this;
    }

    /**
     * Enable or disable the drop shadow behind button labels and mark the
     * {@code "TextShadow"} property as changed. Enabled by default; set to
     * {@code false} for flat text.
     *
     * <pre>{@code
     * ui.pagination(10).textShadow(false);
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component for chaining
     */
    public UIPaginationComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Create the underlying client-side pagination GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's total pages, current
     * page, labels, spacing and style fields. Its click callback updates
     * {@link #current} on this component and, when the component has a
     * non-empty ID, writes the zero-based page index under {@code id} and the
     * one-based page number string under {@code id + ".page"} into
     * {@code context.data} before marking the component as dirty with its
     * update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pages = ui.pagination(12).id("pages").current(0);
     *
     *     pages.rxy(0.5, 0.5).wh(240, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the page
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiPaginationElement element = new GuiPaginationElement(mc);

        this.applyTo(element);

        element.callback = currentPage ->
        {
            this.current = currentPage;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, currentPage);
                context.data.putString(this.id + ".page", String.valueOf(currentPage + 1));
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side pagination
     * element.
     *
     * <p>When the changed key belongs to this component (for example
     * {@code "Pages"}, {@code "Current"}, {@code "ShowEdges"},
     * {@code "PrevLabel"}, {@code "NextLabel"}, any color property,
     * {@code "BorderThickness"}, {@code "Gap"}, {@code "Padding"},
     * {@code "Radius"} or {@code "TextShadow"}) all page and style fields are re-applied from this
     * component to the element. All other properties are delegated to the base
     * component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pages = ui.pagination(12).id("pages").current(0);
     *
     *     pages.rxy(0.5, 0.5).wh(240, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "pages")
     *     {
     *         context.get("pages").current(3);
     *         context.sendToPlayer();
     *     }
     * }
     * }</pre>
     *
     * @param context UI context used to apply the property
     * @param key name of the changed property
     * @param element GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiPaginationElement pagination)
        {
            this.applyTo(pagination);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial page data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, the clamped zero-based current page index is written as an
     * integer under {@code id} and the one-based page number is written as a
     * string under {@code id + ".page"}. For example, a component with ID
     * {@code "pages"} on page index {@code 2} writes {@code pages = 2} and
     * {@code pages.page = "3"}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pages = ui.pagination(12).id("pages").current(2);
     *     var tag = mappet.createCompound();
     *
     *     pages.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the page data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (this.id.isEmpty())
        {
            return;
        }

        int pages = Math.max(1, this.pages);
        int current = clamp(this.current, 0, pages - 1);

        tag.putInt(this.id, current);
        tag.putString(this.id + ".page", String.valueOf(current + 1));
    }

    /**
     * Serialize this pagination component and all of its settings into the
     * given NBT compound.
     *
     * <p>In addition to the base component properties, the following keys are
     * always written: {@code "Pages"}, {@code "Current"}, {@code "ShowEdges"},
     * {@code "PrevLabel"}, {@code "NextLabel"}, {@code "BorderThickness"},
     * {@code "Gap"}, {@code "Padding"}, {@code "Radius"} and
     * {@code "TextShadow"}. Optional keys
     * {@code "Background"}, {@code "HoverBackground"},
     * {@code "DisabledBackground"}, {@code "ActiveBackground"},
     * {@code "ActiveHoverBackground"}, {@code "TextColor"},
     * {@code "TextHoverColor"}, {@code "TextActiveColor"},
     * {@code "TextDisabledColor"}, {@code "BorderColor"},
     * {@code "HoverBorderColor"}, {@code "DisabledBorderColor"} and
     * {@code "ActiveBorderColor"} are written only when their field is not
     * {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pages = ui.pagination(12).id("pages").current(2).gap(4).padding(3);
     *     var tag = mappet.createCompound();
     *
     *     pages.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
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

        int pages = Math.max(1, this.pages);
        int current = clamp(this.current, 0, pages - 1);

        tag.putInt("Pages", pages);
        tag.putInt("Current", current);
        tag.putBoolean("ShowEdges", this.showEdges);
        tag.putString("PrevLabel", this.prevLabel == null ? "" : this.prevLabel);
        tag.putString("NextLabel", this.nextLabel == null ? "" : this.nextLabel);
        tag.putInt("BorderThickness", clamp(this.borderThickness, 0, 16));
        tag.putInt("Gap", clamp(this.gap, 0, 32));
        tag.putInt("Padding", clamp(this.padding, 0, 32));
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putBoolean("TextShadow", this.textShadow);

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
        if (this.activeBackground != null)
        {
            tag.putInt("ActiveBackground", this.activeBackground);
        }
        if (this.activeHoverBackground != null)
        {
            tag.putInt("ActiveHoverBackground", this.activeHoverBackground);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.textHoverColor != null)
        {
            tag.putInt("TextHoverColor", this.textHoverColor);
        }
        if (this.textActiveColor != null)
        {
            tag.putInt("TextActiveColor", this.textActiveColor);
        }
        if (this.textDisabledColor != null)
        {
            tag.putInt("TextDisabledColor", this.textDisabledColor);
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
        if (this.activeBorderColor != null)
        {
            tag.putInt("ActiveBorderColor", this.activeBorderColor);
        }
    }

    /**
     * Deserialize this pagination component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <p>{@code "Pages"} is clamped to at least one and {@code "Current"} is
     * read as an integer and clamped to {@code 0..pages-1}. Numeric spacing
     * and border fields are clamped to their valid ranges. Optional color keys
     * are applied only when present.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pages = ui.pagination().id("pages");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Pages", 15);
     *     tag.setInt("Current", 4);
     *     tag.setBoolean("ShowEdges", true);
     *     tag.setString("PrevLabel", "Prev");
     *     tag.setString("NextLabel", "Next");
     *
     *     pages.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded page " + pages.current + " of " + pages.pages);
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

        if (tag.contains("Pages"))
        {
            this.pages = Math.max(1, tag.getInt("Pages"));
        }
        if (tag.contains("Current"))
        {
            this.current = tag.getInt("Current");
        }
        if (tag.contains("ShowEdges"))
        {
            this.showEdges = tag.getBoolean("ShowEdges");
        }
        if (tag.contains("PrevLabel"))
        {
            this.prevLabel = tag.getString("PrevLabel");
        }
        if (tag.contains("NextLabel"))
        {
            this.nextLabel = tag.getString("NextLabel");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = clamp(tag.getInt("BorderThickness"), 0, 16);
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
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
        if (tag.contains("ActiveBackground"))
        {
            this.activeBackground = tag.getInt("ActiveBackground");
        }
        if (tag.contains("ActiveHoverBackground"))
        {
            this.activeHoverBackground = tag.getInt("ActiveHoverBackground");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("TextHoverColor"))
        {
            this.textHoverColor = tag.getInt("TextHoverColor");
        }
        if (tag.contains("TextActiveColor"))
        {
            this.textActiveColor = tag.getInt("TextActiveColor");
        }
        if (tag.contains("TextDisabledColor"))
        {
            this.textDisabledColor = tag.getInt("TextDisabledColor");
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
        if (tag.contains("ActiveBorderColor"))
        {
            this.activeBorderColor = tag.getInt("ActiveBorderColor");
        }

        if (tag.contains("Pages") || tag.contains("Current"))
        {
            this.current = clamp(this.current, 0, Math.max(1, this.pages) - 1);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiPaginationElement pagination)
    {
        int pages = Math.max(1, this.pages);
        int current = clamp(this.current, 0, pages - 1);

        pagination.pages = pages;
        pagination.current = current;
        pagination.showEdges = this.showEdges;
        pagination.prevLabel = this.prevLabel == null ? "<" : this.prevLabel;
        pagination.nextLabel = this.nextLabel == null ? ">" : this.nextLabel;
        pagination.background = this.background;
        pagination.hoverBackground = this.hoverBackground;
        pagination.disabledBackground = this.disabledBackground;
        pagination.activeBackground = this.activeBackground;
        pagination.activeHoverBackground = this.activeHoverBackground;
        pagination.textColor = this.textColor;
        pagination.textHoverColor = this.textHoverColor;
        pagination.textActiveColor = this.textActiveColor;
        pagination.textDisabledColor = this.textDisabledColor;
        pagination.borderColor = this.borderColor;
        pagination.hoverBorderColor = this.hoverBorderColor;
        pagination.disabledBorderColor = this.disabledBorderColor;
        pagination.activeBorderColor = this.activeBorderColor;
        pagination.borderThickness = clamp(this.borderThickness, 0, 16);
        pagination.gap = clamp(this.gap, 0, 32);
        pagination.padding = clamp(this.padding, 0, 32);
        pagination.radius = clamp(this.radius, 0, 32);
        pagination.textShadow = this.textShadow;
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }
}
