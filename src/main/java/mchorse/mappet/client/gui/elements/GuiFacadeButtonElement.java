package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.buttons.GuiClickElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/** Studio style button: flat fill, crisp border, optional icon and scalable label. */
public class GuiFacadeButtonElement extends GuiClickElement<GuiFacadeButtonElement>
{
    public enum Style
    {
        ACCENT, GRAY, SELECTED, ICON
    }

    public IKey label;
    public Icon icon;
    public Style style = Style.ACCENT;
    public int iconColor = 0xffffffff;
    public int iconHoverColor = 0xffffffff;

    private float baseScale = 1.2F;
    private float iconScale = 1.25F;
    private float uiScale = 1F;

    public GuiFacadeButtonElement(MinecraftClient mc, IKey label, Consumer<GuiFacadeButtonElement> callback)
    {
        super(mc, callback);

        this.label = label == null ? IKey.EMPTY : label;
    }

    public GuiFacadeButtonElement style(Style style)
    {
        this.style = style;
        return this;
    }

    public GuiFacadeButtonElement textScale(float scale)
    {
        this.baseScale = scale;
        return this;
    }

    public GuiFacadeButtonElement icon(Icon icon)
    {
        this.icon = icon;
        return this;
    }

    public GuiFacadeButtonElement iconScale(float scale)
    {
        this.iconScale = scale;
        return this;
    }

    public GuiFacadeButtonElement iconColors(int normal, int hover)
    {
        this.iconColor = normal;
        this.iconHoverColor = hover;
        return this;
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    @Override
    protected GuiFacadeButtonElement get()
    {
        return this;
    }

    @Override
    protected void drawSkin(GuiContext context)
    {
        DrawContext draw = context.drawContext;
        boolean enabled = this.isEnabled();
        boolean hover = this.hover && enabled;
        float scale = this.uiScale;
        int thickness = Math.max(1, Math.round(2F * scale));
        int borderColor = 0;
        int fillColor = 0;
        int textColor = 0xffffffff;

        if (this.style == Style.ACCENT)
        {
            borderColor = enabled ? (hover ? 0xffe04444 : 0xffcc0000) : 0xff444444;
            fillColor = enabled ? (this.pressed ? 0x40cc0000 : hover ? 0x22cc0000 : 0x00000000) : 0;
            textColor = enabled ? 0xffffffff : 0xff777777;
        }
        else if (this.style == Style.GRAY)
        {
            borderColor = enabled ? (hover ? 0xff888888 : 0xff555555) : 0xff3a3a3a;
            fillColor = enabled ? (this.pressed ? 0x30ffffff : hover ? 0x18ffffff : 0x00000000) : 0;
            textColor = enabled ? (hover ? 0xffffffff : 0xffcccccc) : 0xff666666;
        }
        else if (this.style == Style.SELECTED)
        {
            borderColor = this.pressed ? 0xffcc0000 : 0xffe04444;
            fillColor = 0x87cc0000;
            textColor = 0xffffffff;
        }

        if (fillColor != 0)
        {
            draw.fill(this.area.x, this.area.y, this.area.x + this.area.w, this.area.y + this.area.h, fillColor);
        }

        if (borderColor != 0)
        {
            GuiFacadeUi.border(draw, this.area.x, this.area.y, this.area.w, this.area.h, thickness, borderColor);
        }

        if (this.style == Style.ICON)
        {
            if (this.icon != null)
            {
                int color = enabled ? (hover ? this.iconHoverColor : this.iconColor) : 0xff444444;
                GuiFacadeUi.drawIcon(context, this.icon,
                    this.area.x + this.area.w * 0.5F, this.area.y + this.area.h * 0.5F,
                    this.iconScale * scale, color);
            }

            return;
        }

        String text = this.label == null ? "" : this.label.get();
        float textScale = this.baseScale * scale;

        if ((text == null || text.isEmpty()) && this.icon == null)
        {
            return;
        }

        if (text == null)
        {
            text = "";
        }

        if (!text.isEmpty())
        {
            text = GuiFacadeUi.trim(this.font, text, Math.max(8, this.area.w - Math.round(10F * scale)), textScale);
        }

        float textWidth = text.isEmpty() ? 0F : this.font.getWidth(text) * textScale;
        float iconSize = this.icon == null ? 0F : 16F * this.iconScale * scale;
        float gap = this.icon != null && !text.isEmpty() ? 4F * scale : 0F;
        float totalWidth = textWidth + iconSize + gap;
        float startX = this.area.x + (this.area.w - totalWidth) * 0.5F;
        float centerY = this.area.y + this.area.h * 0.5F;

        if (this.icon != null)
        {
            GuiFacadeUi.drawIcon(context, this.icon, startX + iconSize * 0.5F, centerY,
                this.iconScale * scale, textColor);
            startX += iconSize + gap;
        }

        if (!text.isEmpty())
        {
            GuiFacadeUi.drawText(context, this.font, text, startX, centerY - 4F * textScale,
                textColor, true, textScale);
        }
    }
}
