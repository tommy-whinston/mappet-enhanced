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

    /**
     * Corner radius of the progress bar in pixels. The background, filled part
     * and border are rounded using this radius; {@code 0} draws square corners.
     */
    public int radius = 0;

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

    private static int cornerInset(int distanceFromEdge, int radius)
    {
        if (radius <= 0 || distanceFromEdge >= radius)
        {
            return 0;
        }

        double d = radius - distanceFromEdge - 0.5;
        double inner = Math.max(0.0, (double) radius * radius - d * d);

        return radius - (int) Math.round(Math.sqrt(inner));
    }

    private static int rowInset(int rowFromTop, int height, int radius)
    {
        if (radius <= 0)
        {
            return 0;
        }

        if (rowFromTop < radius)
        {
            return cornerInset(rowFromTop, radius);
        }

        int fromBottom = height - 1 - rowFromTop;

        return fromBottom < radius ? cornerInset(fromBottom, radius) : 0;
    }

    private static void drawRoundedHorizontalGradient(DrawContext draw, int x1, int y1, int x2, int y2, int color1, int color2, int radius)
    {
        int width = x2 - x1;
        int height = y2 - y1;

        if (draw == null || width <= 0 || height <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

        if (r <= 0)
        {
            drawHorizontalGradient(draw, x1, y1, x2, y2, color1, color2);

            return;
        }

        for (int row = 0; row < height; row++)
        {
            int inset = rowInset(row, height, r);

            if (width - inset * 2 > 0)
            {
                drawHorizontalGradient(draw, x1 + inset, y1 + row, x2 - inset, y1 + row + 1, color1, color2);
            }
        }
    }

    private static int lerpColor(int color1, int color2, float t)
    {
        int a1 = (color1 >>> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        int a2 = (color2 >>> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void drawRoundedVerticalGradient(DrawContext draw, int x1, int y1, int x2, int y2, int colorTop, int colorBottom, int radius)
    {
        int width = x2 - x1;
        int height = y2 - y1;

        if (draw == null || width <= 0 || height <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

        if (r <= 0)
        {
            drawVerticalGradient(draw, x1, y1, x2, y2, colorTop, colorBottom);

            return;
        }

        for (int row = 0; row < height; row++)
        {
            int inset = rowInset(row, height, r);

            if (width - inset * 2 > 0)
            {
                float t = height <= 1 ? 0f : row / (float) (height - 1);
                int color = lerpColor(colorTop, colorBottom, t);

                draw.fill(x1 + inset, y1 + row, x2 - inset, y1 + row + 1, color);
            }
        }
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
                    drawRoundedVerticalGradient(draw, this.area.x, top, this.area.ex(), bottom, fillColor, this.fillColor2, this.radius);
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, top, this.area.ex(), bottom, fillColor, this.radius);
                }
            }
            else
            {
                int bottom = this.area.ey();
                int top = Math.max(this.area.y, bottom - fill);

                if (this.fillColor2 != null)
                {
                    drawRoundedVerticalGradient(draw, this.area.x, top, this.area.ex(), bottom, this.fillColor2, fillColor, this.radius);
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, top, this.area.ex(), bottom, fillColor, this.radius);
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
                    drawRoundedHorizontalGradient(draw, left, this.area.y, right, this.area.ey(), this.fillColor2, fillColor, this.radius);
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, left, this.area.y, right, this.area.ey(), fillColor, this.radius);
                }
            }
            else
            {
                int left = this.area.x;
                int right = Math.min(this.area.ex(), this.area.x + fill);

                if (this.fillColor2 != null)
                {
                    drawRoundedHorizontalGradient(draw, left, this.area.y, right, this.area.ey(), fillColor, this.fillColor2, this.radius);
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, left, this.area.y, right, this.area.ey(), fillColor, this.radius);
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

            GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor, this.radius);
            this.drawFill(draw, fillColor);

            if (borderColor != null && this.borderThickness > 0)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), borderColor, this.borderThickness, this.radius);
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
