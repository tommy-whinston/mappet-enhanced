package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiAlertElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

import java.util.Locale;

/**
 * Alert / callout UI component.
 *
 * <p>This component renders a colored notification block inspired by CSS
 * {@code alert} and {@code callout} widgets. It consists of a tinted
 * background, an optional border, a colored accent stripe on the left, an
 * optional McLib icon, a title and a body text that is automatically wrapped
 * to the available width (explicit line breaks using {@code "\n"} are
 * honored). It is display-only and does not take user input or send any data
 * to the handler script.</p>
 *
 * <p>The look is driven by {@link #variant}, which selects one of five color
 * presets: {@code "info"}, {@code "success"}, {@code "warning"},
 * {@code "danger"} or {@code "neutral"}. Any other value falls back to
 * {@code "info"}. Every color ({@link #background}, {@link #borderColor},
 * {@link #accentColor}, {@link #titleColor}, {@link #textColor} and
 * {@link #iconColor}) can be overridden individually; when left {@code null}
 * the variant preset is used. The optional {@link #shadow} adds a simple dark
 * drop shadow offset two pixels down and to the right, and {@link #radius}
 * rounds the corners between {@code 0} (sharp corners) and {@code 16}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var alert = ui.alert().variant("warning").title("Careful!")
 *         .text("Your inventory will be cleared when you leave the zone.")
 *         .icon("help").radius(4).shadow(true);
 *
 *     alert.rxy(0.5, 0.5).wh(220, 56).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIAlertComponent extends UIComponent
{
    /** Title text displayed at the top of the alert; may be empty to show only the body text. */
    public String title = "";

    /** Body text displayed below the title; supports line breaks and is word-wrapped automatically. */
    public String text = "";

    /** McLib icon ID drawn on the left side of the alert (for example {@code "info"}, {@code "saved"}, {@code "help"} or {@code "favorite"}). */
    public String icon = "info";

    /** Color preset of the alert: {@code "info"}, {@code "success"}, {@code "warning"}, {@code "danger"} or {@code "neutral"}. Invalid values fall back to {@code "info"}. */
    public String variant = "info";

    /** Background color in ARGB format, or {@code null} to use the variant preset. */
    public Integer background;

    /** Border color in ARGB format, or {@code null} to use the variant preset. */
    public Integer borderColor;

    /** Accent stripe and default icon color in ARGB format, or {@code null} to use the variant preset. */
    public Integer accentColor;

    /** Title text color in ARGB format, or {@code null} to use the variant preset. */
    public Integer titleColor;

    /** Body text color in ARGB format, or {@code null} to use the variant preset. */
    public Integer textColor;

    /** Icon color in ARGB format, or {@code null} to use the accent color. */
    public Integer iconColor;

    /** Border thickness in pixels, clamped to {@code 0..16}. Zero hides the border. */
    public int borderThickness = 1;

    /** Width of the left accent stripe in pixels, clamped to {@code 0..16}. Zero hides the stripe. */
    public int accentWidth = 3;

    /** Inner padding between the alert frame and its content in pixels, clamped to {@code 0..64}. */
    public int padding = 10;

    /** Corner radius in pixels, clamped to {@code 0..16}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Whether a simple dark drop shadow offset down and to the right is drawn behind the alert. */
    public boolean shadow = false;

    /** Whether the title and body text are drawn with a drop shadow. */
    public boolean textShadow = false;

    /**
     * Set the alert title text displayed at the top of the block.
     *
     * <pre>{@code ui.alert().title("Heads up!");}</pre>
     *
     * @param title alert title
     * @return this component
     */
    public UIAlertComponent title(String title)
    {
        this.change("Title");
        this.title = title == null ? "" : title;

        return this;
    }

    /**
     * Set the alert body text. Line breaks ({@code "\n"}) are honored and
     * long lines are wrapped automatically to fit the available width.
     *
     * <pre>{@code ui.alert().text("Your changes were saved.");}</pre>
     *
     * @param text alert body text
     * @return this component
     */
    public UIAlertComponent text(String text)
    {
        this.change("Text");
        this.text = text == null ? "" : text;

        return this;
    }

    /**
     * Set the McLib icon ID drawn on the left side of the alert. An empty
     * string or {@code null} removes the icon and lets the text use the full
     * inner width.
     *
     * <pre>{@code ui.alert().icon("saved");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIAlertComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the color variant of the alert. Supported values are
     * {@code "info"}, {@code "success"}, {@code "warning"}, {@code "danger"}
     * and {@code "neutral"}; any other value (including {@code null}) falls
     * back to {@code "info"}. The variant selects the default background,
     * border, accent, title, text and icon colors.
     *
     * <pre>{@code ui.alert().variant("success").title("Done");}</pre>
     *
     * @param variant color variant name
     * @return this component
     */
    public UIAlertComponent variant(String variant)
    {
        this.change("Variant");
        this.variant = normalizeVariant(variant);

        return this;
    }

    /**
     * Set the alert background color in ARGB format.
     *
     * <pre>{@code ui.alert().background(0xcc102a43);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIAlertComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the alert border color in ARGB format.
     *
     * <pre>{@code ui.alert().borderColor(0xff38bdf8);}</pre>
     *
     * @param color ARGB border color
     * @return this component
     */
    public UIAlertComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the accent stripe color in ARGB format. The accent color is also
     * used as the default icon color when {@link #iconColor(int)} is not set.
     *
     * <pre>{@code ui.alert().accentColor(0xff34d399);}</pre>
     *
     * @param color ARGB accent color
     * @return this component
     */
    public UIAlertComponent accentColor(int color)
    {
        this.change("AccentColor");
        this.accentColor = color;

        return this;
    }

    /**
     * Set the title text color in ARGB format.
     *
     * <pre>{@code ui.alert().title("Warning").titleColor(0xfffef3c7);}</pre>
     *
     * @param color ARGB title text color
     * @return this component
     */
    public UIAlertComponent titleColor(int color)
    {
        this.change("TitleColor");
        this.titleColor = color;

        return this;
    }

    /**
     * Set the body text color in ARGB format.
     *
     * <pre>{@code ui.alert().text("Something happened.").textColor(0xffbfdbfe);}</pre>
     *
     * @param color ARGB body text color
     * @return this component
     */
    public UIAlertComponent textColor(int color)
    {
        this.change("TextColor");
        this.textColor = color;

        return this;
    }

    /**
     * Set the icon color in ARGB format. When not set, the accent color of the
     * alert is used for the icon.
     *
     * <pre>{@code ui.alert().icon("favorite").iconColor(0xfff472b6);}</pre>
     *
     * @param color ARGB icon color
     * @return this component
     */
    public UIAlertComponent iconColor(int color)
    {
        this.change("IconColor");
        this.iconColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values are clamped to the
     * {@code 0..16} range; zero hides the border.
     *
     * <pre>{@code ui.alert().borderColor(0xff38bdf8).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIAlertComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(0, Math.min(16, thickness));

        return this;
    }

    /**
     * Set the width of the left accent stripe in pixels. Values are clamped
     * to the {@code 0..16} range; zero hides the accent stripe.
     *
     * <pre>{@code ui.alert().accentColor(0xff38bdf8).accentWidth(4);}</pre>
     *
     * @param width accent stripe width in pixels
     * @return this component
     */
    public UIAlertComponent accentWidth(int width)
    {
        this.change("AccentWidth");
        this.accentWidth = Math.max(0, Math.min(16, width));

        return this;
    }

    /**
     * Set the inner padding in pixels between the alert frame and its content.
     * Values are clamped to the {@code 0..64} range.
     *
     * <pre>{@code ui.alert().padding(12);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UIAlertComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, Math.min(64, padding));

        return this;
    }

    /**
     * Set the corner radius in pixels. Values are clamped to the {@code 0..16}
     * range; zero draws sharp rectangular corners.
     *
     * <pre>{@code ui.alert().radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIAlertComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(16, radius));

        return this;
    }

    /**
     * Enable or disable the simple dark drop shadow drawn behind the alert,
     * offset two pixels down and to the right.
     *
     * <pre>{@code ui.alert().shadow(true);}</pre>
     *
     * @param shadow {@code true} to draw the shadow, {@code false} to hide it
     * @return this component
     */
    public UIAlertComponent shadow(boolean shadow)
    {
        this.change("Shadow");
        this.shadow = shadow;

        return this;
    }

    /**
     * Enable or disable the drop shadow behind the title and body text.
     *
     * <pre>{@code ui.alert().textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component
     */
    public UIAlertComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    @DiscardMethod
    private static String normalizeVariant(String variant)
    {
        if (variant == null)
        {
            return "info";
        }

        String value = variant.trim().toLowerCase(Locale.ROOT);

        if (value.equals("success") || value.equals("warning") || value.equals("danger") || value.equals("neutral"))
        {
            return value;
        }

        return "info";
    }

    /**
     * Create the client-side alert element for the given Minecraft client and
     * UI context, copying all of this component's fields (including the
     * normalized {@code variant}) into the element.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var alert = ui.alert().variant("danger").title("Error")
     *         .text("You do not have permission to do that.").icon("cancel");
     *
     *     alert.rxy(0.5, 0.5).wh(220, 50).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply base properties to the element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiAlertElement element = new GuiAlertElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side alert element.
     * Base properties are delegated to the parent implementation; for every
     * property all alert fields are re-applied from this component to the
     * element.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var alert = ui.alert().id("notice").title("Notice").text("Hello");
     *
     *     alert.rxy(0.5, 0.5).wh(200, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     uiContext.get("notice").variant("success").text("Saved!");
     *     uiContext.sendToPlayer();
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

        if (element instanceof GuiAlertElement alert)
        {
            this.applyTo(alert);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiAlertElement alert)
    {
        alert.title = TextUtils.processColoredText(this.title == null ? "" : this.title);
        alert.text = TextUtils.processColoredText(this.text == null ? "" : this.text);
        alert.icon = this.icon == null ? "" : this.icon;
        alert.variant = normalizeVariant(this.variant);
        alert.background = this.background;
        alert.borderColor = this.borderColor;
        alert.accentColor = this.accentColor;
        alert.titleColor = this.titleColor;
        alert.textColor = this.textColor;
        alert.iconColor = this.iconColor;
        alert.borderThickness = Math.max(0, Math.min(16, this.borderThickness));
        alert.accentWidth = Math.max(0, Math.min(16, this.accentWidth));
        alert.padding = Math.max(0, Math.min(64, this.padding));
        alert.radius = Math.max(0, Math.min(16, this.radius));
        alert.shadow = this.shadow;
        alert.textShadow = this.textShadow;
    }

    /**
     * Serialize this alert component, its texts, icon, variant and all styling
     * properties into the given NBT compound. Optional color keys are written
     * only when their field is not {@code null}, and the variant is stored
     * normalized.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var alert = mappet.createUI(c, "handler").alert()
     *         .variant("warning").title("Careful").text("Low health");
     *     var tag = mappet.createCompound();
     *
     *     alert.serializeNBT(tag.getNbtCompound());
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

        tag.putString("Title", this.title == null ? "" : this.title);
        tag.putString("Text", this.text == null ? "" : this.text);
        tag.putString("Icon", this.icon == null ? "" : this.icon);
        tag.putString("Variant", normalizeVariant(this.variant));

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.accentColor != null)
        {
            tag.putInt("AccentColor", this.accentColor);
        }
        if (this.titleColor != null)
        {
            tag.putInt("TitleColor", this.titleColor);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("AccentWidth", this.accentWidth);
        tag.putInt("Padding", this.padding);
        tag.putInt("Radius", this.radius);
        tag.putBoolean("Shadow", this.shadow);
        tag.putBoolean("TextShadow", this.textShadow);
    }

    /**
     * Restore this alert component's texts, icon, variant and styling from the
     * given NBT compound, only overwriting fields whose keys are present in the
     * compound. The variant is normalized to a valid preset and numeric values
     * are clamped to their allowed ranges.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var alert = mappet.createUI(c, "handler").alert();
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Title", "Saved");
     *     tag.setString("Variant", "success");
     *     tag.setString("Text", "All changes were stored.");
     *     alert.deserializeNBT(tag.getNbtCompound());
     *     c.send("Title: " + alert.title);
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

        if (tag.contains("Title"))
        {
            this.title = tag.getString("Title");
        }
        if (tag.contains("Text"))
        {
            this.text = tag.getString("Text");
        }
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("Variant"))
        {
            this.variant = normalizeVariant(tag.getString("Variant"));
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("AccentColor"))
        {
            this.accentColor = tag.getInt("AccentColor");
        }
        if (tag.contains("TitleColor"))
        {
            this.titleColor = tag.getInt("TitleColor");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, Math.min(16, tag.getInt("BorderThickness")));
        }
        if (tag.contains("AccentWidth"))
        {
            this.accentWidth = Math.max(0, Math.min(16, tag.getInt("AccentWidth")));
        }
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, Math.min(64, tag.getInt("Padding")));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(16, tag.getInt("Radius")));
        }
        if (tag.contains("Shadow"))
        {
            this.shadow = tag.getBoolean("Shadow");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
    }
}
