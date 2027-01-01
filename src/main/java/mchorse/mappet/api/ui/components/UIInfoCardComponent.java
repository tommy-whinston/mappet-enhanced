package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.List;

/**
 * Information / stat card UI component.
 *
 * <p>Displays a compact card with a title, a value, an optional subtitle
 * (which may contain line breaks and is word-wrapped automatically), an
 * optional McLib icon, an accent strip, background, border and drop shadow.
 * The card is display-only and does not take user input or send data to the
 * handler script.</p>
 *
 * <p>The default styling uses a modern dark theme with muted title and
 * subtitle colors and a bright value, but every color, icon, spacing, border
 * and shadow can be customized. Content is clipped to the card's padded area
 * and aligned using the configured text alignment and icon position.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var card = ui.infoCard().title("Balance").value("$1,250").subtitle("Updated just now");
 *
 *     card.icon("server").iconColor(0xff60a5fa).accentColor(0xff22c55e);
 *     card.rxy(0.5, 0.5).wh(180, 70).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIInfoCardComponent extends UIComponent
{
    /** Card title text displayed at the top. */
    public String title = "";

    /** Card subtitle text displayed below the title; supports line breaks and wrapping. */
    public String subtitle = "";

    /** Main value text displayed below the title and subtitle. */
    public String value = "";

    /** Optional McLib icon ID displayed inside the card. */
    public String icon = "";

    /** Icon size in pixels. */
    public int iconSize = 20;

    /** Icon placement: {@code "left"}, {@code "right"} or {@code "top"}. */
    public String iconPosition = "left";

    /** Optional icon color in ARGB format. */
    public Integer iconColor = 0xff60a5fa;

    /** Optional square background color behind the icon in ARGB format. */
    public Integer iconBackground;

    /** Title text color in ARGB format. */
    public int titleColor = 0xff94a3b8;

    /** Subtitle text color in ARGB format. */
    public int subtitleColor = 0xff64748b;

    /** Value text color in ARGB format. */
    public int valueColor = 0xfff8fafc;

    /** Optional accent strip color in ARGB format. */
    public Integer accentColor = 0xff3b82f6;

    /** Accent strip width in pixels. */
    public int accentWidth = 3;

    /** Card background color in ARGB format. */
    public Integer background = 0xcc141a24;

    /** Optional card background color on hover in ARGB format. */
    public Integer hoverBackground;

    /** Optional card border color in ARGB format. */
    public Integer borderColor = 0x66303a4a;

    /** Optional card border color on hover in ARGB format. */
    public Integer hoverBorderColor;

    /** Card border thickness in pixels. */
    public int borderThickness = 1;

    /** Inner padding between the card frame and its content in pixels. */
    public int padding = 10;

    /** Whether the drop shadow is drawn behind the card. */
    public boolean shadow = true;

    /** Drop shadow color in ARGB format. */
    public Integer shadowColor = 0x55000000;

    /** Drop shadow offset in pixels. */
    public int shadowOffset = 2;

    /** Text alignment inside the card: {@code "left"}, {@code "center"} or {@code "right"}. */
    public String textAlign = "left";

    /** Whether card text is drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Scale factor applied to the value text. */
    public float valueScale = 1.25f;

    /**
     * Corner radius of the card background, border and drop shadow in pixels.
     * Clamped to {@code 0..32}; {@code 0} (the default) draws square corners.
     */
    public int radius = 0;

    /**
     * Set the card title text.
     *
     * <pre>{@code ui.infoCard().title("Balance");}</pre>
     *
     * @param title card title
     * @return this component
     */
    public UIInfoCardComponent title(String title)
    {
        this.change("Title");
        this.title = title == null ? "" : title;

        return this;
    }

    /**
     * Set the card subtitle text. Line breaks ({@code "\n"}) are honored and
     * long lines are wrapped automatically to fit the text area.
     *
     * <pre>{@code ui.infoCard().subtitle("Updated just now");}</pre>
     *
     * @param subtitle card subtitle
     * @return this component
     */
    public UIInfoCardComponent subtitle(String subtitle)
    {
        this.change("Subtitle");
        this.subtitle = subtitle == null ? "" : subtitle;

        return this;
    }

    /**
     * Set the main value text of the card.
     *
     * <pre>{@code ui.infoCard().value("$1,250");}</pre>
     *
     * @param value card value text
     * @return this component
     */
    public UIInfoCardComponent value(String value)
    {
        this.change("Value");
        this.value = value == null ? "" : value;

        return this;
    }

    /**
     * Set the McLib icon ID drawn inside the card. An empty string or
     * {@code null} removes the icon.
     *
     * <pre>{@code ui.infoCard().icon("server");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIInfoCardComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the icon size in pixels. Values are clamped to the {@code 8..64}
     * range.
     *
     * <pre>{@code ui.infoCard().icon("server").iconSize(20);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIInfoCardComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(8, Math.min(64, size));

        return this;
    }

    /**
     * Set the icon placement inside the card. Supported values are
     * {@code "left"}, {@code "right"} and {@code "top"}; any other value
     * falls back to {@code "left"}.
     *
     * <pre>{@code ui.infoCard().icon("server").iconPosition("right");}</pre>
     *
     * @param position icon placement, {@code "left"}, {@code "right"} or {@code "top"}
     * @return this component
     */
    public UIInfoCardComponent iconPosition(String position)
    {
        this.change("IconPosition");
        this.iconPosition = normalizeIconPosition(position);

        return this;
    }

    /**
     * Set the icon color in ARGB format.
     *
     * <pre>{@code ui.infoCard().icon("server").iconColor(0xff60a5fa);}</pre>
     *
     * @param color ARGB icon color
     * @return this component
     */
    public UIInfoCardComponent iconColor(int color)
    {
        this.change("IconColor");
        this.iconColor = color;

        return this;
    }

    /**
     * Set an optional square background color drawn behind the icon in ARGB
     * format.
     *
     * <pre>{@code ui.infoCard().icon("server").iconBackground(0x333b82f6);}</pre>
     *
     * @param color ARGB icon background color
     * @return this component
     */
    public UIInfoCardComponent iconBackground(int color)
    {
        this.change("IconBackground");
        this.iconBackground = color;

        return this;
    }

    /**
     * Set the title text color in ARGB format.
     *
     * <pre>{@code ui.infoCard().title("Balance").titleColor(0xff94a3b8);}</pre>
     *
     * @param color ARGB title text color
     * @return this component
     */
    public UIInfoCardComponent titleColor(int color)
    {
        this.change("TitleColor");
        this.titleColor = color;

        return this;
    }

    /**
     * Set the subtitle text color in ARGB format.
     *
     * <pre>{@code ui.infoCard().subtitle("Updated just now").subtitleColor(0xff64748b);}</pre>
     *
     * @param color ARGB subtitle text color
     * @return this component
     */
    public UIInfoCardComponent subtitleColor(int color)
    {
        this.change("SubtitleColor");
        this.subtitleColor = color;

        return this;
    }

    /**
     * Set the value text color in ARGB format.
     *
     * <pre>{@code ui.infoCard().value("$1,250").valueColor(0xfff8fafc);}</pre>
     *
     * @param color ARGB value text color
     * @return this component
     */
    public UIInfoCardComponent valueColor(int color)
    {
        this.change("ValueColor");
        this.valueColor = color;

        return this;
    }

    /**
     * Set the accent strip color in ARGB format. The accent strip is drawn
     * along the left inner edge of the card.
     *
     * <pre>{@code ui.infoCard().accentColor(0xff3b82f6);}</pre>
     *
     * @param color ARGB accent color
     * @return this component
     */
    public UIInfoCardComponent accentColor(int color)
    {
        this.change("AccentColor");
        this.accentColor = color;

        return this;
    }

    /**
     * Set the accent strip width in pixels. Values are clamped to the
     * {@code 0..16} range; zero hides the accent strip.
     *
     * <pre>{@code ui.infoCard().accentColor(0xff3b82f6).accentWidth(4);}</pre>
     *
     * @param width accent strip width in pixels
     * @return this component
     */
    public UIInfoCardComponent accentWidth(int width)
    {
        this.change("AccentWidth");
        this.accentWidth = Math.max(0, Math.min(16, width));

        return this;
    }

    /**
     * Set the card background color in ARGB format.
     *
     * <pre>{@code ui.infoCard().background(0xcc141a24);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIInfoCardComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the card background color while the mouse cursor hovers over it, in
     * ARGB format.
     *
     * <pre>{@code ui.infoCard().background(0xcc141a24).hoverBackground(0xcc1b2330);}</pre>
     *
     * @param color ARGB hover background color
     * @return this component
     */
    public UIInfoCardComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the card border color in ARGB format.
     *
     * <pre>{@code ui.infoCard().borderColor(0x66303a4a);}</pre>
     *
     * @param color ARGB border color
     * @return this component
     */
    public UIInfoCardComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the card border color while the mouse cursor hovers over the card,
     * in ARGB format.
     *
     * <pre>{@code ui.infoCard().borderColor(0x66303a4a).hoverBorderColor(0xff3b82f6);}</pre>
     *
     * @param color ARGB hover border color
     * @return this component
     */
    public UIInfoCardComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the card border thickness in pixels. Values are clamped to the
     * {@code 0..8} range; zero hides the border.
     *
     * <pre>{@code ui.infoCard().borderColor(0x66303a4a).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIInfoCardComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(0, Math.min(8, thickness));

        return this;
    }

    /**
     * Set the inner padding in pixels between the card frame and its content.
     * Values are clamped to the {@code 0..64} range.
     *
     * <pre>{@code ui.infoCard().padding(12);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UIInfoCardComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, Math.min(64, padding));

        return this;
    }

    /**
     * Enable or disable the drop shadow drawn behind the card.
     *
     * <pre>{@code ui.infoCard().shadow(false);}</pre>
     *
     * @param shadow {@code true} to draw the shadow, {@code false} to hide it
     * @return this component
     */
    public UIInfoCardComponent shadow(boolean shadow)
    {
        this.change("Shadow");
        this.shadow = shadow;

        return this;
    }

    /**
     * Set the drop shadow color in ARGB format. The shadow is drawn with the
     * configured {@link #shadowOffset(int)} behind the card.
     *
     * <pre>{@code ui.infoCard().shadow(0x66000000);}</pre>
     *
     * @param color ARGB shadow color
     * @return this component
     */
    public UIInfoCardComponent shadow(int color)
    {
        this.change("ShadowColor", "Shadow");
        this.shadowColor = color;
        this.shadow = true;

        return this;
    }

    /**
     * Set the drop shadow color in ARGB format and its offset in pixels.
     *
     * <pre>{@code ui.infoCard().shadow(0x66000000, 3);}</pre>
     *
     * @param color ARGB shadow color
     * @param offset shadow offset in pixels
     * @return this component
     */
    public UIInfoCardComponent shadow(int color, int offset)
    {
        this.change("ShadowColor", "ShadowOffset", "Shadow");
        this.shadowColor = color;
        this.shadowOffset = offset;
        this.shadow = true;

        return this;
    }

    /**
     * Set the drop shadow offset in pixels. Values are clamped to the
     * {@code 0..16} range.
     *
     * <pre>{@code ui.infoCard().shadowOffset(3);}</pre>
     *
     * @param offset shadow offset in pixels
     * @return this component
     */
    public UIInfoCardComponent shadowOffset(int offset)
    {
        this.change("ShadowOffset");
        this.shadowOffset = Math.max(0, Math.min(16, offset));

        return this;
    }

    /**
     * Set text alignment inside the card. Supported values are {@code "left"},
     * {@code "center"} and {@code "right"}; any other value falls back to
     * {@code "left"}.
     *
     * <pre>{@code ui.infoCard().textAlign("center");}</pre>
     *
     * @param align text alignment inside the card
     * @return this component
     */
    public UIInfoCardComponent textAlign(String align)
    {
        this.change("TextAlign");
        this.textAlign = normalizeTextAlign(align);

        return this;
    }

    /**
     * Set whether card text is drawn with a drop shadow.
     *
     * <pre>{@code ui.infoCard().textShadow(false);}</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component
     */
    public UIInfoCardComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the scale factor applied to the value text. Values are clamped to
     * the {@code 0.5..3.0} range.
     *
     * <pre>{@code ui.infoCard().value("$1,250").valueScale(1.5);}</pre>
     *
     * @param scale value text scale factor
     * @return this component
     */
    public UIInfoCardComponent valueScale(float scale)
    {
        this.change("ValueScale");
        this.valueScale = Float.isNaN(scale) ? 1f : Math.max(0.5f, Math.min(3f, scale));

        return this;
    }

    /**
     * Set the corner radius of the card background, border and drop shadow in
     * pixels. Values are clamped to {@code 0..32}; zero draws square corners.
     *
     * <pre>{@code ui.infoCard().background(0xcc141a24).radius(8);}</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIInfoCardComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    @DiscardMethod
    private static String normalizeIconPosition(String position)
    {
        if (position == null)
        {
            return "left";
        }

        String value = position.toLowerCase();

        if (value.equals("right") || value.equals("top"))
        {
            return value;
        }

        return "left";
    }

    @DiscardMethod
    private static String normalizeTextAlign(String align)
    {
        if (align == null)
        {
            return "left";
        }

        String value = align.toLowerCase();

        if (value.equals("center") || value.equals("right"))
        {
            return value;
        }

        return "left";
    }

    /**
     * Create the client-side info card element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var card = ui.infoCard().title("Balance").value("$1,250")
     *         .subtitle("Updated just now").icon("server");
     *
     *     card.rxy(0.5, 0.5).wh(180, 70).anchor(0.5);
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
        InfoCardElement card = new InfoCardElement(mc);

        this.applyTo(card);

        return this.apply(card, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof InfoCardElement card)
        {
            this.applyTo(card);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(InfoCardElement card)
    {
        card.title = TextUtils.processColoredText(this.title == null ? "" : this.title);
        card.subtitle = TextUtils.processColoredText(this.subtitle == null ? "" : this.subtitle);
        card.value = TextUtils.processColoredText(this.value == null ? "" : this.value);
        card.icon = this.icon == null ? "" : this.icon;
        card.iconSize = Math.max(8, Math.min(64, this.iconSize));
        card.iconPosition = normalizeIconPosition(this.iconPosition);
        card.iconColor = this.iconColor;
        card.iconBackground = this.iconBackground;
        card.titleColor = this.titleColor;
        card.subtitleColor = this.subtitleColor;
        card.valueColor = this.valueColor;
        card.accentColor = this.accentColor;
        card.accentWidth = Math.max(0, Math.min(16, this.accentWidth));
        card.background = this.background;
        card.hoverBackground = this.hoverBackground;
        card.borderColor = this.borderColor;
        card.hoverBorderColor = this.hoverBorderColor;
        card.borderThickness = Math.max(0, Math.min(8, this.borderThickness));
        card.padding = Math.max(0, Math.min(64, this.padding));
        card.shadow = this.shadow;
        card.shadowColor = this.shadowColor;
        card.shadowOffset = Math.max(0, Math.min(16, this.shadowOffset));
        card.textAlign = normalizeTextAlign(this.textAlign);
        card.textShadow = this.textShadow;
        card.valueScale = Float.isNaN(this.valueScale) ? 1f : Math.max(0.5f, Math.min(3f, this.valueScale));
        card.radius = Math.max(0, Math.min(32, this.radius));
    }

    /**
     * Serialize this info card component, its texts, icon and all styling
     * properties into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var card = mappet.createUI(c, "handler").infoCard()
     *         .title("Balance").value("$1,250").icon("server");
     *     var tag = mappet.createCompound();
     *
     *     card.serializeNBT(tag.getNbtCompound());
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
        tag.putString("Subtitle", this.subtitle == null ? "" : this.subtitle);
        tag.putString("Value", this.value == null ? "" : this.value);
        tag.putString("Icon", this.icon == null ? "" : this.icon);
        tag.putInt("IconSize", this.iconSize);
        tag.putString("IconPosition", normalizeIconPosition(this.iconPosition));

        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        if (this.iconBackground != null)
        {
            tag.putInt("IconBackground", this.iconBackground);
        }

        tag.putInt("TitleColor", this.titleColor);
        tag.putInt("SubtitleColor", this.subtitleColor);
        tag.putInt("ValueColor", this.valueColor);

        if (this.accentColor != null)
        {
            tag.putInt("AccentColor", this.accentColor);
        }

        tag.putInt("AccentWidth", this.accentWidth);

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
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Padding", this.padding);
        tag.putBoolean("Shadow", this.shadow);

        if (this.shadowColor != null)
        {
            tag.putInt("ShadowColor", this.shadowColor);
        }

        tag.putInt("ShadowOffset", this.shadowOffset);
        tag.putString("TextAlign", normalizeTextAlign(this.textAlign));
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putFloat("ValueScale", this.valueScale);
        tag.putInt("Radius", this.radius);
    }

    /**
     * Restore this info card component's texts, icon and styling from the
     * given NBT compound, only overwriting fields present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var card = mappet.createUI(c, "handler").infoCard();
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Title", "Balance");
     *     tag.setString("Value", "$1,250");
     *     card.deserializeNBT(tag.getNbtCompound());
     *     c.send("Title: " + card.title);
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
        if (tag.contains("Subtitle"))
        {
            this.subtitle = tag.getString("Subtitle");
        }
        if (tag.contains("Value"))
        {
            this.value = tag.getString("Value");
        }
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(8, Math.min(64, tag.getInt("IconSize")));
        }
        if (tag.contains("IconPosition"))
        {
            this.iconPosition = normalizeIconPosition(tag.getString("IconPosition"));
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("IconBackground"))
        {
            this.iconBackground = tag.getInt("IconBackground");
        }
        if (tag.contains("TitleColor"))
        {
            this.titleColor = tag.getInt("TitleColor");
        }
        if (tag.contains("SubtitleColor"))
        {
            this.subtitleColor = tag.getInt("SubtitleColor");
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("AccentColor"))
        {
            this.accentColor = tag.getInt("AccentColor");
        }
        if (tag.contains("AccentWidth"))
        {
            this.accentWidth = Math.max(0, Math.min(16, tag.getInt("AccentWidth")));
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
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, Math.min(8, tag.getInt("BorderThickness")));
        }
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, Math.min(64, tag.getInt("Padding")));
        }
        if (tag.contains("Shadow"))
        {
            this.shadow = tag.getBoolean("Shadow");
        }
        if (tag.contains("ShadowColor"))
        {
            this.shadowColor = tag.getInt("ShadowColor");
        }
        if (tag.contains("ShadowOffset"))
        {
            this.shadowOffset = Math.max(0, Math.min(16, tag.getInt("ShadowOffset")));
        }
        if (tag.contains("TextAlign"))
        {
            this.textAlign = normalizeTextAlign(tag.getString("TextAlign"));
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("ValueScale"))
        {
            float scale = tag.getFloat("ValueScale");

            this.valueScale = Float.isNaN(scale) ? 1f : Math.max(0.5f, Math.min(3f, scale));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }

    /**
     * Client-side info card GUI element that renders the card background,
     * shadow, accent strip, border, icon and text block.
     */
    @Environment(EnvType.CLIENT)
    private static class InfoCardElement extends GuiElement
    {
        public String title = "";
        public String subtitle = "";
        public String value = "";
        public String icon = "";
        public int iconSize = 20;
        public String iconPosition = "left";
        public Integer iconColor;
        public Integer iconBackground;
        public int titleColor = 0xff94a3b8;
        public int subtitleColor = 0xff64748b;
        public int valueColor = 0xfff8fafc;
        public Integer accentColor;
        public int accentWidth = 3;
        public Integer background;
        public Integer hoverBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public int borderThickness = 1;
        public int padding = 10;
        public boolean shadow = true;
        public Integer shadowColor;
        public int shadowOffset = 2;
        public String textAlign = "left";
        public boolean textShadow = true;
        public float valueScale = 1.25f;

        /**
         * Corner radius in pixels used for the card background, border and drop
         * shadow; {@code 0} draws square corners.
         */
        public int radius = 0;

        public InfoCardElement(MinecraftClient mc)
        {
            super(mc);
        }

        private static String fitText(TextRenderer font, String text, int width)
        {
            if (text == null || text.isEmpty() || width <= 0)
            {
                return "";
            }

            if (GuiDraw.textWidth(font, text) <= width)
            {
                return text;
            }

            String ellipsis = "...";
            int ellipsisWidth = GuiDraw.textWidth(font, ellipsis);

            if (ellipsisWidth >= width)
            {
                return "";
            }

            int limit = width - ellipsisWidth;
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < text.length(); i++)
            {
                char ch = text.charAt(i);

                if (ch == '\u00a7' && i + 1 < text.length())
                {
                    builder.append(ch).append(text.charAt(i + 1));
                    i++;
                    continue;
                }

                builder.append(ch);

                if (GuiDraw.textWidth(font, builder.toString()) > limit)
                {
                    builder.setLength(builder.length() - 1);
                    break;
                }
            }

            return builder.toString() + ellipsis;
        }

        private List<String> wrapLines(String text, int maxWidth)
        {
            List<String> lines = new ArrayList<String>();

            if (text == null || text.isEmpty() || maxWidth <= 0 || this.font == null)
            {
                return lines;
            }

            String[] paragraphs = text.split("\n", -1);

            for (String paragraph : paragraphs)
            {
                if (paragraph.isEmpty())
                {
                    lines.add("");
                    continue;
                }

                if (GuiDraw.textWidth(this.font, paragraph) <= maxWidth)
                {
                    lines.add(paragraph);
                    continue;
                }

                StringBuilder current = new StringBuilder();
                int index = 0;

                while (index < paragraph.length())
                {
                    StringBuilder word = new StringBuilder();

                    while (index < paragraph.length())
                    {
                        char ch = paragraph.charAt(index);

                        if (ch == ' ')
                        {
                            break;
                        }

                        if (ch == '\u00a7' && index + 1 < paragraph.length())
                        {
                            word.append(ch).append(paragraph.charAt(index + 1));
                            index += 2;
                            continue;
                        }

                        word.append(ch);
                        index++;
                    }

                    while (index < paragraph.length() && paragraph.charAt(index) == ' ')
                    {
                        index++;
                    }

                    if (word.length() == 0)
                    {
                        continue;
                    }

                    String candidate = current.length() == 0 ? word.toString() : current + " " + word;

                    if (GuiDraw.textWidth(this.font, candidate) <= maxWidth)
                    {
                        current.setLength(0);
                        current.append(candidate);
                        continue;
                    }

                    if (current.length() > 0)
                    {
                        lines.add(current.toString());
                        current.setLength(0);
                    }

                    String remaining = word.toString();

                    if (GuiDraw.textWidth(this.font, remaining) <= maxWidth)
                    {
                        current.append(remaining);
                        continue;
                    }

                    while (remaining.length() > 0)
                    {
                        if (GuiDraw.textWidth(this.font, remaining) <= maxWidth)
                        {
                            current.append(remaining);
                            break;
                        }

                        StringBuilder prefix = new StringBuilder();
                        int cut = 0;

                        for (int i = 0; i < remaining.length(); i++)
                        {
                            char ch = remaining.charAt(i);

                            if (ch == '\u00a7' && i + 1 < remaining.length())
                            {
                                prefix.append(ch).append(remaining.charAt(i + 1));
                                i++;
                                cut = i + 1;
                                continue;
                            }

                            prefix.append(ch);

                            if (GuiDraw.textWidth(this.font, prefix.toString()) > maxWidth)
                            {
                                prefix.setLength(prefix.length() - 1);
                                cut = i;
                                break;
                            }

                            cut = i + 1;
                        }

                        if (cut <= 0)
                        {
                            break;
                        }

                        lines.add(prefix.toString());
                        remaining = remaining.substring(cut);
                    }
                }

                if (current.length() > 0)
                {
                    lines.add(current.toString());
                }
            }

            return lines;
        }

        private void drawAligned(DrawContext draw, String text, int x, int width, int y, int color, String align)
        {
            if (text == null || text.isEmpty() || this.font == null)
            {
                return;
            }

            int textWidth = GuiDraw.textWidth(this.font, text);
            int drawX = x;

            if ("center".equals(align))
            {
                drawX = x + (width - textWidth) / 2;
            }
            else if ("right".equals(align))
            {
                drawX = x + width - textWidth;
            }

            GuiDraw.drawString(this.font, text, drawX, y, color, this.textShadow);
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                int bt = Math.max(0, Math.min(8, this.borderThickness));
                int pad = Math.max(0, Math.min(64, this.padding));
                boolean hovered = this.isEnabled() && this.area.isInside(context);

                if (this.shadow && this.shadowColor != null)
                {
                    int off = Math.max(0, Math.min(16, this.shadowOffset));

                    GuiUIUtils.fillRounded(draw, this.area.x + off, this.area.y + off,
                        this.area.ex() + off, this.area.ey() + off, this.shadowColor, this.radius);
                }

                Integer bg = hovered && this.hoverBackground != null ? this.hoverBackground : this.background;

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        bg, this.radius);
                }

                int accentW = this.accentColor != null ? Math.max(0, Math.min(16, this.accentWidth)) : 0;

                if (accentW > 0 && this.accentColor != null)
                {
                    draw.fill(this.area.x + bt, this.area.y + bt,
                        this.area.x + bt + accentW, this.area.ey() - bt, this.accentColor);
                }

                Integer border = hovered && this.hoverBorderColor != null ? this.hoverBorderColor : this.borderColor;

                if (border != null && bt > 0)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        border, bt, this.radius);
                }

                int innerX = this.area.x + bt + accentW + pad;
                int innerY = this.area.y + bt + pad;
                int innerW = this.area.w - bt * 2 - accentW - pad * 2;
                int innerH = this.area.h - bt * 2 - pad * 2;

                if (innerW <= 0 || innerH <= 0)
                {
                    super.draw(context);
                    return;
                }

                int iconSize = Math.max(8, Math.min(64, this.iconSize));
                boolean hasIcon = this.icon != null && !this.icon.isEmpty();
                boolean iconTop = hasIcon && "top".equals(this.iconPosition);
                boolean iconRight = hasIcon && "right".equals(this.iconPosition);
                int gap = hasIcon ? 6 : 0;

                int textX;
                int textW;

                if (!hasIcon || iconTop)
                {
                    textX = innerX;
                    textW = innerW;
                }
                else if (iconRight)
                {
                    textX = innerX;
                    textW = innerW - iconSize - gap;
                }
                else
                {
                    textX = innerX + iconSize + gap;
                    textW = innerW - iconSize - gap;
                }

                textW = Math.max(1, textW);

                float scale = Float.isNaN(this.valueScale) ? 1f : Math.max(0.5f, Math.min(3f, this.valueScale));
                int fontHeight = GuiDraw.fontHeight(this.font);
                String titleText = fitText(this.font, this.title, textW);
                String valueText = fitText(this.font, this.value, Math.max(1, (int) (textW / scale)));
                List<String> subtitleLines = this.wrapLines(this.subtitle, textW);

                int titleH = titleText.isEmpty() ? 0 : fontHeight;
                int lineH = fontHeight + 1;
                int subtitleH = subtitleLines.isEmpty() ? 0 : subtitleLines.size() * lineH - 1;
                int valueH = valueText.isEmpty() ? 0 : Math.round(fontHeight * scale);

                int titleToSubGap = titleH > 0 && subtitleH > 0 ? 2 : 0;
                int titleToValueGap = titleH > 0 && subtitleH == 0 && valueH > 0 ? 3 : 0;
                int subToValueGap = subtitleH > 0 && valueH > 0 ? 3 : 0;
                int textH = titleH + titleToSubGap + subtitleH + titleToValueGap + subToValueGap + valueH;

                int iconSectionH = 0;

                if (iconTop)
                {
                    iconSectionH = iconSize + (textH > 0 ? 6 : 0);
                }

                int blockH = iconTop ? iconSectionH + textH : textH;
                int blockTop = innerY + Math.max(0, (innerH - blockH) / 2);

                GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

                try
                {
                    if (hasIcon)
                    {
                        int iconCX;
                        int iconCY;

                        if (iconTop)
                        {
                            iconCX = innerX + innerW / 2;
                            iconCY = blockTop + iconSize / 2;
                        }
                        else if (iconRight)
                        {
                            iconCX = innerX + innerW - iconSize / 2;
                            iconCY = innerY + innerH / 2;
                        }
                        else
                        {
                            iconCX = innerX + iconSize / 2;
                            iconCY = innerY + innerH / 2;
                        }

                        if (this.iconBackground != null)
                        {
                            int chip = iconSize + 8;

                            draw.fill(iconCX - chip / 2, iconCY - chip / 2,
                                iconCX - chip / 2 + chip, iconCY - chip / 2 + chip, this.iconBackground);
                        }

                        int iconArgb = this.iconColor != null
                            ? this.iconColor : (this.accentColor != null ? this.accentColor : 0xffffffff);

                        GuiUIUtils.drawIcon(context, this.icon, iconCX, iconCY, iconSize,
                            GuiUIUtils.solidRgb(iconArgb));
                    }

                    if (this.font != null)
                    {
                        int textTop = iconTop ? blockTop + iconSize + (textH > 0 ? 6 : 0) : blockTop;
                        int y = textTop;

                        if (titleH > 0)
                        {
                            this.drawAligned(draw, titleText, textX, textW, y, this.titleColor, this.textAlign);
                            y += titleH + titleToSubGap + titleToValueGap;
                        }

                        if (subtitleH > 0)
                        {
                            for (String line : subtitleLines)
                            {
                                this.drawAligned(draw, line, textX, textW, y, this.subtitleColor, this.textAlign);
                                y += lineH;
                            }

                            y -= 1;
                            y += subToValueGap;
                        }

                        if (valueH > 0)
                        {
                            int valueWidth = GuiDraw.textWidth(this.font, valueText);
                            int scaledWidth = Math.round(valueWidth * scale);
                            int valueX = textX;

                            if ("center".equals(this.textAlign))
                            {
                                valueX = textX + (textW - scaledWidth) / 2;
                            }
                            else if ("right".equals(this.textAlign))
                            {
                                valueX = textX + textW - scaledWidth;
                            }

                            if (scale == 1f)
                            {
                                GuiDraw.drawString(this.font, valueText, valueX, y, this.valueColor, this.textShadow);
                            }
                            else
                            {
                                MatrixStack matrices = draw.getMatrices();

                                matrices.push();
                                matrices.translate(valueX, y, 0);
                                matrices.scale(scale, scale, 1f);
                                draw.drawText(this.font, valueText, 0, 0, this.valueColor, this.textShadow);
                                matrices.pop();
                            }
                        }
                    }
                }
                finally
                {
                    GuiDraw.unscissor(context);
                }
            }

            super.draw(context);
        }
    }
}
