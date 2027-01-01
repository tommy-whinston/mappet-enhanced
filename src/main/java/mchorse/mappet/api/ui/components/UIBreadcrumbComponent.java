package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Breadcrumb navigation UI component.
 *
 * <p>This component displays a horizontal sequence of clickable breadcrumb
 * items separated by a customizable separator (a slash by default). Items are
 * laid out left-to-right starting at {@link #padding} pixels from the left
 * edge and vertically centered inside the component frame. An optional McLib
 * icon can be drawn before each item using {@link #itemIcon} and
 * {@link #activeIcon}.</p>
 *
 * <p>The active item is styled with {@link #activeColor}. By default the last
 * item is active ({@link #selected} is {@code -1}), and clicking an earlier
 * item selects it. Clicking the last item is ignored unless
 * {@link #clickableLast} is enabled. When an item is clicked, the element
 * updates its selection and notifies the handler script; when the component
 * has a non-empty ID, the selected zero-based index is written as an integer
 * under {@code id} and the selected item text as a string under
 * {@code id + ".text"}, and the component is marked dirty using its update
 * delay. The same keys are populated by {@link #populateData(NbtCompound)} so
 * the handler receives the initial selection as well.</p>
 *
 * <p>Content that does not fit the available width is clipped to the padded
 * inner area of the component. The component can have an optional rounded
 * background and border, and switches to disabled colors while disabled.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var crumb = ui.breadcrumb("Home", "Players", "Tommy").id("crumb")
 *         .separator("/").gap(6).activeColor(0xff38bdf8);
 *
 *     crumb.wh(240, 22).rxy(0.5, 0.5).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "crumb")
 *     {
 *         c.send("Selected: " + data.getInt("crumb") + " -> " + data.getString("crumb.text"));
 *     }
 * }
 * }</pre>
 */
public class UIBreadcrumbComponent extends UIComponent
{
    /**
     * Breadcrumb item labels in display order. The list is live; prefer
     * {@link #items(String...)}, {@link #items(List)}, {@link #item(String)}
     * or {@link #clearItems()} when changing it so the client is notified.
     */
    public List<String> items = new ArrayList<String>();

    /**
     * Zero-based index of the active breadcrumb item, or {@code -1} to make
     * the last item active (the default). Negative values keep the "last item
     * is active" behavior; values beyond the last item are clamped to the last
     * item when rendered, populated or serialized.
     */
    public int selected = -1;

    /** Text drawn between adjacent breadcrumb items. Defaults to {@code "/"}. */
    public String separator = "/";

    /**
     * Horizontal gap in pixels between an item, the separator and the next
     * item. Clamped to {@code 0..32}; the default is {@code 6}.
     */
    public int gap = 6;

    /**
     * Inner horizontal padding in pixels between the component edges and the
     * breadcrumb content. Clamped to {@code 0..32}; the default is {@code 4}.
     */
    public int padding = 4;

    /** Optional background color of the breadcrumb bar in ARGB format. */
    public Integer background = null;

    /** Optional background color used while the cursor hovers over the bar. */
    public Integer hoverBackground = null;

    /** Optional border color drawn around the breadcrumb bar in ARGB format. */
    public Integer borderColor = null;

    /**
     * Thickness of the border drawn around the breadcrumb bar in pixels.
     * Values below {@code 1} are clamped to {@code 1}; the default is {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Corner radius of the background and border in pixels. Clamped to
     * {@code 0..32}; the default is {@code 6}.
     */
    public int radius = 6;

    /** Text color of non-active items in ARGB format. */
    public int textColor = 0xff94a3b8;

    /** Text color of a hovered non-active item in ARGB format. */
    public int hoverColor = 0xfff8fafc;

    /** Text color of the active item in ARGB format. */
    public int activeColor = 0xff38bdf8;

    /** Text and separator color used while the component is disabled. */
    public int disabledColor = 0xff64748b;

    /** Optional separator color in ARGB format; falls back to {@link #disabledColor}. */
    public Integer separatorColor = null;

    /**
     * Optional McLib icon ID drawn before the active item. When empty, the
     * active item falls back to {@link #itemIcon}.
     */
    public String activeIcon = "";

    /** Optional McLib icon ID drawn before non-active items. */
    public String itemIcon = "";

    /**
     * Icon size in pixels. Clamped to {@code 4..32}; the default is {@code 10}.
     */
    public int iconSize = 10;

    /** Whether item labels and separators are drawn with a drop shadow. */
    public boolean textShadow = false;

    /**
     * Whether clicking the last breadcrumb item is allowed. Disabled by
     * default, so the last item only acts as the current location.
     */
    public boolean clickableLast = false;

    /**
     * Create a new empty breadcrumb component.
     *
     * <pre>{@code
     * var crumb = ui.breadcrumb().items("Home", "Players", "Tommy");
     * }</pre>
     */
    public UIBreadcrumbComponent()
    {
        super();
    }

    /**
     * Replace the breadcrumb items with the given values and mark the
     * {@code "Items"} property as changed. Passing {@code null} clears the
     * items; null entries are stored as empty strings.
     *
     * <pre>{@code
     * ui.breadcrumb().items("Home", "Players", "Tommy");
     * }</pre>
     *
     * @param values breadcrumb item labels in display order
     * @return this component for chaining
     */
    public UIBreadcrumbComponent items(String... values)
    {
        return this.items(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the breadcrumb items with the contents of the given list and
     * mark the {@code "Items"} property as changed. List elements are converted
     * to strings; null entries become empty strings. Passing {@code null}
     * clears the items.
     *
     * <pre>{@code
     * var trail = ["Home", "Players", "Tommy"];
     * ui.breadcrumb().items(trail).selected(1);
     * }</pre>
     *
     * @param values list of breadcrumb item labels in display order
     * @return this component for chaining
     */
    public UIBreadcrumbComponent items(List<String> values)
    {
        this.change("Items");

        this.items.clear();

        if (values != null)
        {
            for (Object value : values)
            {
                this.items.add(value == null ? "" : value.toString());
            }
        }

        return this;
    }

    /**
     * Append a single breadcrumb item to the end of the trail and mark the
     * {@code "Items"} property as changed. A {@code null} value is appended as
     * an empty string.
     *
     * <pre>{@code
     * ui.breadcrumb().items("Home", "Players").item("Tommy");
     * }</pre>
     *
     * @param value breadcrumb item label to append
     * @return this component for chaining
     */
    public UIBreadcrumbComponent item(String value)
    {
        this.change("Items");
        this.items.add(value == null ? "" : value);

        return this;
    }

    /**
     * Remove all breadcrumb items and mark the {@code "Items"} property as
     * changed when the list was not empty.
     *
     * <pre>{@code
     * ui.breadcrumb().items("Home", "Players").clearItems().item("Home");
     * }</pre>
     *
     * @return this component for chaining
     */
    public UIBreadcrumbComponent clearItems()
    {
        if (!this.items.isEmpty())
        {
            this.change("Items");
            this.items.clear();
        }

        return this;
    }

    /**
     * Set the zero-based index of the active breadcrumb item and mark the
     * {@code "Selected"} property as changed. Negative values mean that the
     * last item is active; values beyond the last item are clamped to the last
     * item when rendered, populated or serialized.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players", "Tommy").id("crumb").selected(1);
     * }</pre>
     *
     * @param selected zero-based active item index, or a negative value for the last item
     * @return this component for chaining
     */
    public UIBreadcrumbComponent selected(int selected)
    {
        int value = Math.max(-1, selected);

        if (this.selected != value)
        {
            this.change("Selected");
            this.selected = value;
        }

        return this;
    }

    /**
     * Set the separator text drawn between breadcrumb items and mark the
     * {@code "Separator"} property as changed. Passing {@code null} clears the
     * separator while keeping the spacing between items.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players", "Tommy").separator(">");
     * }</pre>
     *
     * @param separator separator text, or {@code null} to clear it
     * @return this component for chaining
     */
    public UIBreadcrumbComponent separator(String separator)
    {
        String value = separator == null ? "" : separator;

        if (!value.equals(this.separator))
        {
            this.change("Separator");
            this.separator = value;
        }

        return this;
    }

    /**
     * Set the horizontal gap in pixels between items, separators and the next
     * item, and mark the {@code "Gap"} property as changed. Values are clamped
     * to {@code 0..32}; the default is {@code 6}.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").gap(4);
     * }</pre>
     *
     * @param gap gap in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIBreadcrumbComponent gap(int gap)
    {
        int value = clamp(gap, 0, 32);

        if (this.gap != value)
        {
            this.change("Gap");
            this.gap = value;
        }

        return this;
    }

    /**
     * Set the inner horizontal padding in pixels between the component edges
     * and the breadcrumb content, and mark the {@code "Padding"} property as
     * changed. Values are clamped to {@code 0..32}; the default is {@code 4}.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").padding(6);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIBreadcrumbComponent padding(int padding)
    {
        int value = clamp(padding, 0, 32);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Set the optional background color of the breadcrumb bar in ARGB format
     * and mark the {@code "Background"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").background(0xcc0f172a);
     * }</pre>
     *
     * @param color ARGB background color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color used while the cursor hovers over the component
     * and mark the {@code "HoverBackground"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").background(0xcc0f172a).hoverBackground(0xcc1e293b);
     * }</pre>
     *
     * @param color ARGB hover background color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the optional border color of the breadcrumb bar in ARGB format and
     * mark the {@code "BorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").borderColor(0xff334155).borderThickness(1);
     * }</pre>
     *
     * @param color ARGB border color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the thickness of the border drawn around the breadcrumb bar in
     * pixels and mark the {@code "BorderThickness"} property as changed. Values
     * below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").borderColor(0xff334155).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIBreadcrumbComponent borderThickness(int thickness)
    {
        int value = Math.max(1, thickness);

        if (this.borderThickness != value)
        {
            this.change("BorderThickness");
            this.borderThickness = value;
        }

        return this;
    }

    /**
     * Set the corner radius of the background and border in pixels and mark
     * the {@code "Radius"} property as changed. Values are clamped to
     * {@code 0..32}; the default is {@code 6}.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").background(0xcc0f172a).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIBreadcrumbComponent radius(int radius)
    {
        int value = clamp(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set the text color of non-active breadcrumb items in ARGB format and
     * mark the {@code "TextColor"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").textColor(0xff94a3b8);
     * }</pre>
     *
     * @param color ARGB normal item text color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent textColor(int color)
    {
        if (this.textColor != color)
        {
            this.change("TextColor");
            this.textColor = color;
        }

        return this;
    }

    /**
     * Set the text color of a hovered non-active breadcrumb item in ARGB
     * format and mark the {@code "HoverColor"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").hoverColor(0xffffffff);
     * }</pre>
     *
     * @param color ARGB hovered item text color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent hoverColor(int color)
    {
        if (this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }

        return this;
    }

    /**
     * Set the text color of the active breadcrumb item in ARGB format and mark
     * the {@code "ActiveColor"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").activeColor(0xff38bdf8);
     * }</pre>
     *
     * @param color ARGB active item text color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent activeColor(int color)
    {
        if (this.activeColor != color)
        {
            this.change("ActiveColor");
            this.activeColor = color;
        }

        return this;
    }

    /**
     * Set the text and separator color used while the component is disabled
     * and mark the {@code "DisabledColor"} property as changed.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").disabledColor(0xff64748b).enabled(false);
     * }</pre>
     *
     * @param color ARGB disabled text and separator color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent disabledColor(int color)
    {
        if (this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }

        return this;
    }

    /**
     * Set the separator color in ARGB format and mark the
     * {@code "SeparatorColor"} property as changed. When not set, the disabled
     * color is used for separators.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").separatorColor(0xff64748b);
     * }</pre>
     *
     * @param color ARGB separator color
     * @return this component for chaining
     */
    public UIBreadcrumbComponent separatorColor(int color)
    {
        if (this.separatorColor == null || this.separatorColor != color)
        {
            this.change("SeparatorColor");
            this.separatorColor = color;
        }

        return this;
    }

    /**
     * Set the McLib icon ID drawn before the active item and mark the
     * {@code "ActiveIcon"} property as changed. When empty, the active item
     * falls back to {@link #itemIcon}. Passing {@code null} clears it.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players", "Tommy").itemIcon("folder").activeIcon("player");
     * }</pre>
     *
     * @param icon icon ID from McLib's icon registry, or {@code null} to clear it
     * @return this component for chaining
     */
    public UIBreadcrumbComponent activeIcon(String icon)
    {
        String value = icon == null ? "" : icon;

        if (!this.activeIcon.equals(value))
        {
            this.change("ActiveIcon");
            this.activeIcon = value;
        }

        return this;
    }

    /**
     * Set the McLib icon ID drawn before non-active items and mark the
     * {@code "ItemIcon"} property as changed. Passing {@code null} clears it.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players", "Tommy").itemIcon("folder");
     * }</pre>
     *
     * @param icon icon ID from McLib's icon registry, or {@code null} to clear it
     * @return this component for chaining
     */
    public UIBreadcrumbComponent itemIcon(String icon)
    {
        String value = icon == null ? "" : icon;

        if (!this.itemIcon.equals(value))
        {
            this.change("ItemIcon");
            this.itemIcon = value;
        }

        return this;
    }

    /**
     * Set the icon size in pixels and mark the {@code "IconSize"} property as
     * changed. Values are clamped to {@code 4..32}; the default is {@code 10}.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").itemIcon("folder").iconSize(12);
     * }</pre>
     *
     * @param size icon size in pixels, clamped to {@code 4..32}
     * @return this component for chaining
     */
    public UIBreadcrumbComponent iconSize(int size)
    {
        int value = clamp(size, 4, 32);

        if (this.iconSize != value)
        {
            this.change("IconSize");
            this.iconSize = value;
        }

        return this;
    }

    /**
     * Enable or disable the drop shadow behind item labels and separators and
     * mark the {@code "TextShadow"} property as changed. Disabled by default.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players").textShadow(true);
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component for chaining
     */
    public UIBreadcrumbComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Enable or disable clicking the last breadcrumb item and mark the
     * {@code "ClickableLast"} property as changed. Disabled by default; when
     * enabled, clicking the last item selects it and reports it like any other
     * item.
     *
     * <pre>{@code
     * ui.breadcrumb("Home", "Players", "Tommy").clickableLast(true);
     * }</pre>
     *
     * @param clickableLast true to allow selecting the last item by clicking it
     * @return this component for chaining
     */
    public UIBreadcrumbComponent clickableLast(boolean clickableLast)
    {
        if (this.clickableLast != clickableLast)
        {
            this.change("ClickableLast");
            this.clickableLast = clickableLast;
        }

        return this;
    }

    /**
     * Create the underlying client-side breadcrumb GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's items, selection,
     * separator and style fields. Its click callback updates {@link #selected}
     * on this component and, when the component has a non-empty ID, writes the
     * selected index under {@code id} and the selected item text under
     * {@code id + ".text"} into {@code context.data} before marking the
     * component as dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var crumb = ui.breadcrumb("Home", "Players", "Tommy").id("crumb");
     *
     *     crumb.wh(240, 22).rxy(0.5, 0.5).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the selection
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        BreadcrumbElement element = new BreadcrumbElement(mc);

        this.applyTo(element);

        element.callback = index ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                String value = index >= 0 && index < this.items.size() && this.items.get(index) != null
                    ? this.items.get(index) : "";

                context.data.putInt(this.id, index);
                context.data.putString(this.id + ".text", value);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side breadcrumb
     * element. When the element is a breadcrumb element all fields are
     * re-applied from this component; all other properties are delegated to
     * the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var crumb = ui.breadcrumb("Home", "Players", "Tommy").id("crumb");
     *
     *     crumb.wh(240, 22).rxy(0.5, 0.5).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "crumb")
     *     {
     *         context.get("crumb").items("Home", "World", "Tommy").selected(1);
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

        if (element instanceof BreadcrumbElement breadcrumb)
        {
            this.applyTo(breadcrumb);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial selection
     * data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, the resolved active item index is written as an integer
     * under {@code id} and the active item text as a string under
     * {@code id + ".text"}. When there are no items, {@code -1} and an empty
     * string are written.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var crumb = ui.breadcrumb("Home", "Players", "Tommy").id("crumb");
     *     var tag = mappet.createCompound();
     *
     *     crumb.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selection data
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

        int index = this.resolveSelected();
        String value = "";

        if (index >= 0 && index < this.items.size() && this.items.get(index) != null)
        {
            value = this.items.get(index);
        }

        tag.putInt(this.id, index);
        tag.putString(this.id + ".text", value);
    }

    /**
     * Serialize this breadcrumb component and all of its settings into the
     * given NBT compound.
     *
     * <p>In addition to the base component properties, the following keys are
     * always written: {@code "Items"} (list of strings), {@code "Selected"},
     * {@code "Separator"}, {@code "Gap"}, {@code "Padding"},
     * {@code "BorderThickness"}, {@code "Radius"}, {@code "TextColor"},
     * {@code "HoverColor"}, {@code "ActiveColor"}, {@code "DisabledColor"},
     * {@code "ActiveIcon"}, {@code "ItemIcon"}, {@code "IconSize"},
     * {@code "TextShadow"} and {@code "ClickableLast"}. Optional keys
     * {@code "Background"}, {@code "HoverBackground"}, {@code "BorderColor"}
     * and {@code "SeparatorColor"} are written only when their field is not
     * {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var crumb = ui.breadcrumb("Home", "Players", "Tommy").id("crumb").selected(1);
     *     var tag = mappet.createCompound();
     *
     *     crumb.serializeNBT(tag.getNbtCompound());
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

        NbtList list = new NbtList();

        for (String item : this.items)
        {
            list.add(NbtString.of(item == null ? "" : item));
        }

        tag.put("Items", list);
        tag.putInt("Selected", this.normalizeSelected(this.selected));
        tag.putString("Separator", this.separator == null ? "" : this.separator);
        tag.putInt("Gap", clamp(this.gap, 0, 32));
        tag.putInt("Padding", clamp(this.padding, 0, 32));
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putInt("TextColor", this.textColor);
        tag.putInt("HoverColor", this.hoverColor);
        tag.putInt("ActiveColor", this.activeColor);
        tag.putInt("DisabledColor", this.disabledColor);
        tag.putString("ActiveIcon", this.activeIcon == null ? "" : this.activeIcon);
        tag.putString("ItemIcon", this.itemIcon == null ? "" : this.itemIcon);
        tag.putInt("IconSize", clamp(this.iconSize, 4, 32));
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("ClickableLast", this.clickableLast);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.separatorColor != null)
        {
            tag.putInt("SeparatorColor", this.separatorColor);
        }
    }

    /**
     * Deserialize this breadcrumb component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <p>{@code "Items"} is read as a list of strings and {@code "Selected"}
     * as an integer where negative values mean "last item is active". Numeric
     * style fields are clamped to their valid ranges. Optional color keys are
     * applied only when present. After reading, when {@code "Items"} or
     * {@code "Selected"} was present, the selected index is normalized against
     * the items list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var crumb = mappet.createUI(c, "handler").breadcrumb().id("crumb");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Separator", ">");
     *     tag.setInt("Selected", 1);
     *     tag.setInt("Gap", 8);
     *     crumb.deserializeNBT(tag.getNbtCompound());
     *     c.send("Selected index: " + crumb.selected);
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

        boolean normalize = false;

        if (tag.contains("Items"))
        {
            this.items.clear();

            NbtList list = tag.getList("Items", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String item = list.getString(i);

                this.items.add(item == null ? "" : item);
            }

            normalize = true;
        }
        if (tag.contains("Selected"))
        {
            this.selected = Math.max(-1, tag.getInt("Selected"));
            normalize = true;
        }
        if (tag.contains("Separator"))
        {
            this.separator = tag.getString("Separator");
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("ActiveColor"))
        {
            this.activeColor = tag.getInt("ActiveColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
        if (tag.contains("SeparatorColor"))
        {
            this.separatorColor = tag.getInt("SeparatorColor");
        }
        if (tag.contains("ActiveIcon"))
        {
            this.activeIcon = tag.getString("ActiveIcon");
        }
        if (tag.contains("ItemIcon"))
        {
            this.itemIcon = tag.getString("ItemIcon");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = clamp(tag.getInt("IconSize"), 4, 32);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("ClickableLast"))
        {
            this.clickableLast = tag.getBoolean("ClickableLast");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }

        if (normalize)
        {
            this.selected = this.normalizeSelected(this.selected);
        }
    }

    /**
     * Copy this component's items, selection and style fields onto the given
     * client-side breadcrumb element, clamping numeric values to their valid
     * ranges.
     *
     * @param element breadcrumb element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(BreadcrumbElement element)
    {
        element.items.clear();
        element.items.addAll(this.items);
        element.selected = this.resolveSelected();
        element.separator = this.separator == null ? "" : this.separator;
        element.gap = clamp(this.gap, 0, 32);
        element.padding = clamp(this.padding, 0, 32);
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 32);
        element.textColor = this.textColor;
        element.hoverColor = this.hoverColor;
        element.activeColor = this.activeColor;
        element.disabledColor = this.disabledColor;
        element.separatorColor = this.separatorColor;
        element.activeIcon = this.activeIcon == null ? "" : this.activeIcon;
        element.itemIcon = this.itemIcon == null ? "" : this.itemIcon;
        element.iconSize = clamp(this.iconSize, 4, 32);
        element.textShadow = this.textShadow;
        element.clickableLast = this.clickableLast;
    }

    /**
     * Normalize a selected index against the current items list. Negative
     * values stay {@code -1} and positive values beyond the last item are
     * clamped to the last item.
     *
     * @param index index to normalize
     * @return normalized index, or {@code -1} when no item can be selected
     */
    @DiscardMethod
    private int normalizeSelected(int index)
    {
        int size = this.items.size();

        if (size <= 0 || index < 0)
        {
            return -1;
        }

        return Math.min(index, size - 1);
    }

    /**
     * Resolve the effective active item index, falling back to the last item
     * when {@link #selected} is negative and returning {@code -1} when there
     * are no items.
     *
     * @return resolved active item index, or {@code -1} when there are no items
     */
    @DiscardMethod
    private int resolveSelected()
    {
        int index = this.normalizeSelected(this.selected);

        if (index < 0 && !this.items.isEmpty())
        {
            return this.items.size() - 1;
        }

        return index;
    }

    /**
     * Clamp an integer value into the given inclusive range.
     *
     * @param value value to clamp
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return clamped value
     */
    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Add an opaque alpha channel to RGB colors whose alpha byte is zero.
     *
     * @param color ARGB or RGB color
     * @return normalized ARGB color
     */
    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Hit box and layout information for a single breadcrumb entry.
     */
    private static class Crumb
    {
        /** Zero-based index of the breadcrumb item. */
        int index;
        /** Left edge of the clickable item content in pixels. */
        int x1;
        /** Right edge of the clickable item content in pixels. */
        int x2;
        /** Top edge of the clickable item area in pixels. */
        int y1;
        /** Bottom edge of the clickable item area in pixels. */
        int y2;
        /** X coordinate where the item text starts. */
        int textX;
        /** Y coordinate where the item text starts. */
        int textY;
        /** Center X of the item icon. */
        int iconX;
        /** Center Y of the item icon. */
        int iconY;
        /** Icon size in pixels. */
        int iconSize;
        /** Processed item label text. */
        String text = "";
        /** Icon ID drawn before the item, or an empty string. */
        String icon = "";
        /** Processed separator text drawn after the item, or an empty string. */
        String sepText = "";
        /** X coordinate where the separator starts. */
        int sepX;
        /** Measured separator width in pixels. */
        int sepWidth;
        /** Whether a separator follows this item. */
        boolean hasSeparator;
    }

    /**
     * Computed layout of all breadcrumb entries, including the clipping
     * rectangle.
     */
    private static class Layout
    {
        /** Layed out breadcrumb entries in display order. */
        final List<Crumb> crumbs = new ArrayList<Crumb>();
        /** Left edge of the content clipping area. */
        int clipX1;
        /** Right edge of the content clipping area. */
        int clipX2;
        /** Top edge of the content clipping area. */
        int clipY1;
        /** Bottom edge of the content clipping area. */
        int clipY2;
    }

    /**
     * Client-side breadcrumb GUI element that lays out, draws and handles
     * clicks on breadcrumb items.
     */
    @Environment(EnvType.CLIENT)
    private static class BreadcrumbElement extends GuiElement
    {
        /** Breadcrumb item labels in display order. */
        public List<String> items = new ArrayList<String>();
        /** Zero-based index of the active item, or a negative value for the last item. */
        public int selected = -1;
        /** Text drawn between adjacent items. */
        public String separator = "/";
        /** Horizontal gap between items and separators in pixels. */
        public int gap = 6;
        /** Inner horizontal padding in pixels. */
        public int padding = 4;
        /** Optional background color in ARGB format. */
        public Integer background;
        /** Optional hover background color in ARGB format. */
        public Integer hoverBackground;
        /** Optional border color in ARGB format. */
        public Integer borderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Corner radius of the background and border in pixels. */
        public int radius = 6;
        /** Text color of non-active items in ARGB format. */
        public int textColor = 0xff94a3b8;
        /** Text color of hovered non-active items in ARGB format. */
        public int hoverColor = 0xfff8fafc;
        /** Text color of the active item in ARGB format. */
        public int activeColor = 0xff38bdf8;
        /** Disabled text and separator color in ARGB format. */
        public int disabledColor = 0xff64748b;
        /** Optional separator color in ARGB format. */
        public Integer separatorColor;
        /** Optional icon ID for the active item. */
        public String activeIcon = "";
        /** Optional icon ID for non-active items. */
        public String itemIcon = "";
        /** Icon size in pixels. */
        public int iconSize = 10;
        /** Whether text is drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Whether clicking the last item is allowed. */
        public boolean clickableLast = false;
        /** Callback invoked with the clicked item index. */
        public IntConsumer callback;

        /**
         * Create a new breadcrumb element.
         *
         * <pre>{@code
         * BreadcrumbElement crumb = new BreadcrumbElement(mc);
         * }</pre>
         *
         * @param mc Minecraft client instance
         */
        public BreadcrumbElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Resolve the text renderer used for measuring and drawing breadcrumb
         * text.
         *
         * @return text renderer, or {@code null} when unavailable
         */
        private TextRenderer getFont()
        {
            if (this.font != null)
            {
                return this.font;
            }

            return this.mc != null ? this.mc.textRenderer : null;
        }

        /**
         * Process Minecraft color codes in a breadcrumb label or separator.
         *
         * @param raw raw label or separator text
         * @return processed display text
         */
        private String display(String raw)
        {
            return TextUtils.processColoredText(raw == null ? "" : raw);
        }

        /**
         * Measure the width of a display string in pixels, using a rough
         * fallback when no text renderer is available.
         *
         * @param font text renderer, may be {@code null}
         * @param text display text to measure
         * @return width in pixels
         */
        private int measure(TextRenderer font, String text)
        {
            if (text == null || text.isEmpty())
            {
                return 0;
            }

            if (font == null)
            {
                return text.length() * 6;
            }

            return GuiDraw.textWidth(font, text);
        }

        /**
         * Measure the height of a line of text in pixels.
         *
         * @param font text renderer, may be {@code null}
         * @return line height in pixels
         */
        private int measureHeight(TextRenderer font)
        {
            return font == null ? 9 : GuiDraw.fontHeight(font);
        }

        /**
         * Resolve the active item index, falling back to the last item when
         * {@link #selected} is negative or out of range.
         *
         * @return active item index, or {@code -1} when there are no items
         */
        private int activeIndex()
        {
            int size = this.items.size();

            if (size <= 0)
            {
                return -1;
            }

            if (this.selected < 0 || this.selected >= size)
            {
                return size - 1;
            }

            return this.selected;
        }

        /**
         * Pick the icon ID for an item depending on whether it is active.
         *
         * @param active whether the item is the active breadcrumb item
         * @return icon ID, or an empty string when no icon should be drawn
         */
        private String pickIcon(boolean active)
        {
            String activeValue = this.activeIcon == null ? "" : this.activeIcon;
            String itemValue = this.itemIcon == null ? "" : this.itemIcon;

            if (active)
            {
                return activeValue.isEmpty() ? itemValue : activeValue;
            }

            return itemValue;
        }

        /**
         * Lay out all breadcrumb items from left to right, computing their hit
         * boxes, text positions, icon positions and separators.
         *
         * @param font text renderer used for measuring labels
         * @return computed layout
         */
        private Layout buildLayout(TextRenderer font)
        {
            Layout layout = new Layout();
            int count = this.items.size();
            int pad = clamp(this.padding, 0, 32);
            int gapValue = clamp(this.gap, 0, 32);
            int icon = clamp(this.iconSize, 4, 32);
            int padX = Math.min(pad, Math.max(0, this.area.w / 2));
            int fontHeight = this.measureHeight(font);
            int centerY = this.area.y + this.area.h / 2;
            int active = this.activeIndex();
            int x = this.area.x + padX;

            layout.clipX1 = this.area.x + padX;
            layout.clipX2 = this.area.ex() - padX;
            layout.clipY1 = this.area.y;
            layout.clipY2 = this.area.ey();

            for (int i = 0; i < count; i++)
            {
                boolean isActive = i == active;
                String text = this.display(this.items.get(i));
                String iconId = this.pickIcon(isActive);
                boolean hasIcon = !iconId.isEmpty();
                Crumb crumb = new Crumb();

                crumb.index = i;
                crumb.text = text;
                crumb.icon = hasIcon ? iconId : "";
                crumb.iconSize = icon;
                crumb.x1 = x;
                crumb.y1 = this.area.y;
                crumb.y2 = this.area.ey();

                if (hasIcon)
                {
                    crumb.iconX = x + icon / 2;
                    crumb.iconY = centerY;
                    x += icon;

                    if (!text.isEmpty())
                    {
                        x += 3;
                    }
                }

                crumb.textX = x;
                crumb.textY = centerY - fontHeight / 2;
                x += this.measure(font, text);
                crumb.x2 = x;

                if (i < count - 1)
                {
                    String sep = this.display(this.separator);
                    int sepWidth = this.measure(font, sep);

                    crumb.hasSeparator = true;
                    crumb.sepText = sep;
                    crumb.sepX = x + gapValue;
                    crumb.sepWidth = sepWidth;

                    if (sep.isEmpty())
                    {
                        x += gapValue;
                    }
                    else
                    {
                        x = crumb.sepX + sepWidth + gapValue;
                    }
                }

                layout.crumbs.add(crumb);
            }

            return layout;
        }

        /**
         * Find the breadcrumb item under the given mouse coordinates,
         * respecting the content clipping rectangle.
         *
         * @param layout computed breadcrumb layout
         * @param mouseX mouse X coordinate
         * @param mouseY mouse Y coordinate
         * @return zero-based item index, or {@code -1} when no item is under the pointer
         */
        private int itemAt(Layout layout, int mouseX, int mouseY)
        {
            if (mouseX < layout.clipX1 || mouseX >= layout.clipX2 || mouseY < layout.clipY1 || mouseY >= layout.clipY2)
            {
                return -1;
            }

            for (Crumb crumb : layout.crumbs)
            {
                if (crumb.x2 > crumb.x1 && mouseX >= crumb.x1 && mouseX < crumb.x2
                    && mouseY >= crumb.y1 && mouseY < crumb.y2)
                {
                    return crumb.index;
                }
            }

            return -1;
        }

        /**
         * Draw the optional background, breadcrumb items, separators, icons
         * and optional border.
         *
         * <pre>{@code
         * // Called automatically by the UI screen every frame
         * element.draw(context);
         * }</pre>
         *
         * @param context GUI context for the current frame
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                GuiDraw.bindDrawContext(draw);

                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.area.isInside(context);
                int outlineThickness = Math.max(1, this.borderThickness);
                int plateRadius = clamp(this.radius, 0, 32);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, null, disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), plateRadius);
                }

                TextRenderer font = this.getFont();
                int active = this.activeIndex();
                Layout layout = this.buildLayout(font);
                int clipW = layout.clipX2 - layout.clipX1;
                int clipH = layout.clipY2 - layout.clipY1;

                if (font != null && clipW > 0 && clipH > 0 && !layout.crumbs.isEmpty())
                {
                    int hoverIndex = disabled ? -1 : this.itemAt(layout, context.mouseX, context.mouseY);
                    int baseText = normalizeColor(this.textColor);
                    int hoverText = normalizeColor(this.hoverColor);
                    int activeText = normalizeColor(this.activeColor);
                    int disabledText = normalizeColor(this.disabledColor);
                    int separatorBase = normalizeColor(this.separatorColor != null
                        ? this.separatorColor : this.disabledColor);

                    GuiDraw.scissor(layout.clipX1, layout.clipY1, clipW, clipH, context);

                    try
                    {
                        for (Crumb crumb : layout.crumbs)
                        {
                            boolean isActive = crumb.index == active;
                            int itemColor;

                            if (disabled)
                            {
                                itemColor = disabledText;
                            }
                            else if (isActive)
                            {
                                itemColor = activeText;
                            }
                            else if (crumb.index == hoverIndex)
                            {
                                itemColor = hoverText;
                            }
                            else
                            {
                                itemColor = baseText;
                            }

                            if (!crumb.icon.isEmpty())
                            {
                                GuiUIUtils.drawIcon(context, crumb.icon, crumb.iconX, crumb.iconY,
                                    crumb.iconSize, itemColor);
                            }

                            if (!crumb.text.isEmpty())
                            {
                                GuiDraw.drawString(font, crumb.text, crumb.textX, crumb.textY, itemColor,
                                    this.textShadow);
                            }

                            if (crumb.hasSeparator && !crumb.sepText.isEmpty())
                            {
                                GuiDraw.drawString(font, crumb.sepText, crumb.sepX, crumb.textY,
                                    disabled ? disabledText : separatorBase, this.textShadow);
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }

                if (this.borderColor != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(this.borderColor), outlineThickness, plateRadius);
                }
            }

            super.draw(context);
        }

        /**
         * Handle left clicks on breadcrumb items. Clicking an enabled,
         * clickable item updates {@link #selected} and invokes the callback
         * with its zero-based index. Clicking the last item is ignored unless
         * {@link #clickableLast} is enabled; clicks while disabled, clicks on
         * separators, and clicks outside items are ignored.
         *
         * <pre>{@code
         * // Called automatically by the UI screen on mouse clicks
         * boolean handled = element.mouseClicked(context);
         * }</pre>
         *
         * @param context GUI context containing mouse coordinates and button
         * @return true when the click selected an item, false otherwise
         */
        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (super.mouseClicked(context))
            {
                return true;
            }

            if (!this.isEnabled() || context.mouseButton != 0 || !this.area.isInside(context))
            {
                return false;
            }

            TextRenderer font = this.getFont();
            Layout layout = this.buildLayout(font);
            int index = this.itemAt(layout, context.mouseX, context.mouseY);

            if (index < 0)
            {
                return false;
            }

            if (index == this.items.size() - 1 && !this.clickableLast)
            {
                return false;
            }

            this.selected = index;

            if (this.callback != null)
            {
                this.callback.accept(index);
            }

            return true;
        }
    }
}
