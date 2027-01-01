package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Simple progress bar GUI element used by {@code UIProgressBarComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiProgressBarElement extends GuiElement
{
    public double value;
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer fillColor2;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer borderColor;
    public int borderThickness = 0;
    public Integer hoverBorderColor;
    public Integer disabledBorderColor;
    public Integer textColor;
    public Integer labelBackgroundColor;
    public float labelScale = 1f;
    public String label = "";
    public boolean showLabel = true;
    public boolean labelShadow = true;
    public boolean vertical = false;
    public boolean reverse = false;

    public GuiProgressBarElement(MinecraftClient mc)
    {
        super(mc);
    }

    public float progress()
    {
        double range = this.max - this.min;

        if (range == 0)
        {
            return 0;
        }

        double progress = (this.value - this.min) / range;

        return (float) Math.max(0, Math.min(1, progress));
    }

    private static void drawHorizontalGradient(DrawContext draw, int x1, int y1, int x2, int y2, int color1, int color2)
    {
        if (x2 <= x1 || y2 <= y1)
        {
            return;
        }

        DrawContext previous = GuiDraw.getDrawContext();

        GuiDraw.bindDrawContext(draw);
        GuiDraw.drawHorizontalGradientRect(x1, y1, x2, y2, color1, color2);
        GuiDraw.bindDrawContext(previous);
    }

    private static void drawVerticalGradient(DrawContext draw, int x1, int y1, int x2, int y2, int colorTop, int colorBottom)
    {
        if (x2 <= x1 || y2 <= y1)
        {
            return;
        }

        draw.fillGradient(x1, y1, x2, y2, colorTop, colorBottom);
    }

    private void drawFill(DrawContext draw, int fillColor)
    {
        int fill;

        if (this.vertical)
        {
            fill = (int) (this.area.h * this.progress());

            if (fill <= 0)
            {
                return;
            }

            if (this.reverse)
            {
                int top = this.area.y;
                int bottom = Math.min(this.area.ey(), this.area.y + fill);

                if (this.fillColor2 != null)
                {
                    drawVerticalGradient(draw, this.area.x, top, this.area.ex(), bottom, fillColor, this.fillColor2);
                }
                else
                {
                    draw.fill(this.area.x, top, this.area.ex(), bottom, fillColor);
                }
            }
            else
            {
                int bottom = this.area.ey();
                int top = Math.max(this.area.y, bottom - fill);

                if (this.fillColor2 != null)
                {
                    drawVerticalGradient(draw, this.area.x, top, this.area.ex(), bottom, this.fillColor2, fillColor);
                }
                else
                {
                    draw.fill(this.area.x, top, this.area.ex(), bottom, fillColor);
                }
            }
        }
        else
        {
            fill = (int) (this.area.w * this.progress());

            if (fill <= 0)
            {
                return;
            }

            if (this.reverse)
            {
                int left = Math.max(this.area.x, this.area.ex() - fill);
                int right = this.area.ex();

                if (this.fillColor2 != null)
                {
                    drawHorizontalGradient(draw, left, this.area.y, right, this.area.ey(), this.fillColor2, fillColor);
                }
                else
                {
                    draw.fill(left, this.area.y, right, this.area.ey(), fillColor);
                }
            }
            else
            {
                int left = this.area.x;
                int right = Math.min(this.area.ex(), this.area.x + fill);

                if (this.fillColor2 != null)
                {
                    drawHorizontalGradient(draw, left, this.area.y, right, this.area.ey(), fillColor, this.fillColor2);
                }
                else
                {
                    draw.fill(left, this.area.y, right, this.area.ey(), fillColor);
                }
            }
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            int fillColor = this.fillColor;
            int backgroundColor = this.backgroundColor;

            if (!this.isEnabled() && (this.disabledFillColor != null || this.disabledBackgroundColor != null))
            {
                if (this.disabledFillColor != null)
                {
                    fillColor = this.disabledFillColor;
                }
                if (this.disabledBackgroundColor != null)
                {
                    backgroundColor = this.disabledBackgroundColor;
                }
            }
            else if (this.area.isInside(context) && (this.hoverFillColor != null || this.hoverBackgroundColor != null))
            {
                if (this.hoverFillColor != null)
                {
                    fillColor = this.hoverFillColor;
                }
                if (this.hoverBackgroundColor != null)
                {
                    backgroundColor = this.hoverBackgroundColor;
                }
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            Integer borderColor = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor, disabled, hovered);
            int textColor = this.textColor == null ? 0xffffff : this.textColor;

            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor);
            this.drawFill(draw, fillColor);

            if (borderColor != null && this.borderThickness > 0)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), borderColor, this.borderThickness);
            }

            if (this.showLabel && this.label != null && !this.label.isEmpty() && this.mc.textRenderer != null)
            {
                float scale = Float.isNaN(this.labelScale) ? 1f : Math.max(0.25f, Math.min(4f, this.labelScale));

                this.drawLabel(draw, this.label, textColor, scale);
            }
        }

        super.draw(context);
    }

    /**
     * Draws the label centered inside the bar, taking the label scale and the
     * extra pixel added by the drop shadow into account so the visible text
     * stays centered even on short progress bars.
     */
    private void drawLabel(DrawContext draw, String label, int textColor, float scale)
    {
        int width = this.mc.textRenderer.getWidth(label);
        int fontHeight = this.mc.textRenderer.fontHeight;
        float shadow = this.labelShadow ? scale : 0f;
        float scaledWidth = width * scale;
        float scaledHeight = fontHeight * scale;
        float visualWidth = scaledWidth + shadow;
        float visualHeight = scaledHeight + shadow;
        int x = Math.round(this.area.x + (this.area.w - visualWidth) / 2f);
        int y = Math.round(this.area.y + (this.area.h - visualHeight) / 2f);

        if (this.labelBackgroundColor != null)
        {
            this.drawLabelBackground(draw, x, y, Math.max(1, Math.round(scaledWidth + shadow)),
                Math.max(1, Math.round(scaledHeight + shadow)));
        }

        if (scale == 1f)
        {
            draw.drawText(this.mc.textRenderer, label, x, y, textColor, this.labelShadow);
        }
        else
        {
            MatrixStack matrices = draw.getMatrices();

            matrices.push();
            matrices.translate(x, y, 0);
            matrices.scale(scale, scale, 1f);
            draw.drawText(this.mc.textRenderer, label, 0, 0, textColor, this.labelShadow);
            matrices.pop();
        }
    }

    private void drawLabelBackground(DrawContext draw, int x, int y, int width, int height)
    {
        int left = Math.max(this.area.x, x - 2);
        int top = Math.max(this.area.y, y - 1);
        int right = Math.min(this.area.ex(), x + width + 2);
        int bottom = Math.min(this.area.ey(), y + height + 1);

        if (right > left && bottom > top)
        {
            draw.fill(left, top, right, bottom, this.labelBackgroundColor);
        }
    }
}
