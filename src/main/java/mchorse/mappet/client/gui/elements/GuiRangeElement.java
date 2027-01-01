package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * Horizontal range slider GUI element with two handles (minimum and maximum)
 * used by {@code UIRangeComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiRangeElement extends GuiElement
{
    public double min = 0;
    public double max = 1;
    public double valueMin = 0;
    public double valueMax = 1;
    public double step = 0;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer fillColor2;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer knobColor;
    public Integer knobHoverColor;
    public Integer knobDisabledColor;
    public int knobSize = 4;
    public Integer borderColor;
    public int borderThickness = 0;
    public Integer hoverBorderColor;
    public Integer disabledBorderColor;
    public Integer textColor;
    public Integer valueColor;
    public String label = "";
    public boolean showLabel = true;
    public boolean showValues = false;
    public boolean labelShadow = true;

    /**
     * Corner radius of the range slider track in pixels. The track background,
     * selected segment and border are rounded using this radius; {@code 0}
     * draws square corners.
     */
    public int radius = 0;

    public BiConsumer<Double, Double> callback;

    /**
     * Currently dragged handle: {@code -1} for none, {@code 0} for the minimum
     * value and {@code 1} for the maximum value.
     */
    private int dragging = -1;

    public GuiRangeElement(MinecraftClient mc)
    {
        super(mc);
    }

    /**
     * Clamp the range bounds, snap the current values to the step grid (when
     * {@code step > 0}) and ensure that {@code valueMin} never exceeds
     * {@code valueMax}.
     */
    public void normalize()
    {
        if (this.max < this.min)
        {
            double temp = this.min;

            this.min = this.max;
            this.max = temp;
        }

        this.valueMin = this.snap(this.valueMin);
        this.valueMax = this.snap(this.valueMax);

        if (this.valueMin > this.valueMax)
        {
            double temp = this.valueMin;

            this.valueMin = this.valueMax;
            this.valueMax = temp;
        }
    }

    /**
     * Set both range values at once, clamping and snapping them to the current
     * bounds and step, and keeping {@code valueMin <= valueMax}.
     */
    public void setValuesInternal(double minValue, double maxValue)
    {
        this.ensureBounds();

        double low = this.snap(minValue);
        double high = this.snap(maxValue);

        if (low > high)
        {
            double temp = low;

            low = high;
            high = temp;
        }

        this.valueMin = low;
        this.valueMax = high;
    }

    private void ensureBounds()
    {
        if (this.max < this.min)
        {
            double temp = this.min;

            this.min = this.max;
            this.max = temp;
        }
    }

    private double snap(double value)
    {
        double clamped = Math.max(this.min, Math.min(this.max, value));

        if (this.step > 0)
        {
            clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
            clamped = Math.max(this.min, Math.min(this.max, clamped));
        }

        return clamped;
    }

    private double valueToRatio(double value)
    {
        double range = this.max - this.min;

        if (range <= 0)
        {
            return 0;
        }

        double ratio = (value - this.min) / range;

        return Math.max(0, Math.min(1, ratio));
    }

    private double valueAtMouse(GuiContext context)
    {
        double ratio = (context.mouseX - this.area.x) / (double) this.area.w;

        ratio = Math.max(0, Math.min(1, ratio));

        return this.min + ratio * (this.max - this.min);
    }

    /**
     * Determine which handle is the closest to the current mouse position.
     * When both handles overlap, the handle matching the side of the cursor is
     * preferred. Returns {@code 0} for the minimum handle and {@code 1} for the
     * maximum handle.
     */
    private int nearestHandle(GuiContext context)
    {
        double xMin = this.area.x + this.valueToRatio(this.valueMin) * this.area.w;
        double xMax = this.area.x + this.valueToRatio(this.valueMax) * this.area.w;
        double dMin = Math.abs(context.mouseX - xMin);
        double dMax = Math.abs(context.mouseX - xMax);

        if (dMin < dMax)
        {
            return 0;
        }

        if (dMax < dMin)
        {
            return 1;
        }

        return context.mouseX < (xMin + xMax) / 2.0 ? 0 : 1;
    }

    /**
     * Update the currently dragged handle from the mouse position, keeping the
     * values ordered, and invoke the callback when either value changed.
     */
    public void updateFromMouse(GuiContext context)
    {
        if (this.dragging < 0 || this.area.w <= 0)
        {
            return;
        }

        double value = this.snap(this.valueAtMouse(context));
        double oldMin = this.valueMin;
        double oldMax = this.valueMax;

        if (this.dragging == 0)
        {
            if (value > this.valueMax)
            {
                value = this.valueMax;
            }

            this.valueMin = value;
        }
        else
        {
            if (value < this.valueMin)
            {
                value = this.valueMin;
            }

            this.valueMax = value;
        }

        this.normalize();

        if (this.valueMin != oldMin || this.valueMax != oldMax)
        {
            this.notifyCallback();
        }
    }

    private void notifyCallback()
    {
        if (this.callback != null)
        {
            this.callback.accept(this.valueMin, this.valueMax);
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (this.isEnabled() && this.area.isInside(context) && context.mouseButton == 0)
        {
            this.dragging = this.nearestHandle(context);
            this.updateFromMouse(context);

            return true;
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (super.mouseScrolled(context))
        {
            return true;
        }

        if (this.isEnabled() && this.area.isInside(context) && context.mouseWheel != 0)
        {
            double delta = this.step > 0 ? this.step : (this.max - this.min) / 20.0;

            delta = context.mouseWheel > 0 ? Math.abs(delta) : -Math.abs(delta);

            double oldMin = this.valueMin;
            double oldMax = this.valueMax;

            if (this.nearestHandle(context) == 0)
            {
                double value = this.snap(this.valueMin + delta);

                if (value > this.valueMax)
                {
                    value = this.valueMax;
                }

                this.valueMin = value;
            }
            else
            {
                double value = this.snap(this.valueMax + delta);

                if (value < this.valueMin)
                {
                    value = this.valueMin;
                }

                this.valueMax = value;
            }

            this.normalize();

            if (this.valueMin != oldMin || this.valueMax != oldMax)
            {
                this.notifyCallback();
            }

            return true;
        }

        return false;
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        this.dragging = -1;
        super.mouseReleased(context);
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

    private static String formatValue(double value)
    {
        if (Double.isNaN(value) || Double.isInfinite(value))
        {
            return Double.toString(value);
        }

        if (value == Math.rint(value) && Math.abs(value) < 1e15)
        {
            return Long.toString((long) value);
        }

        String text = String.format(Locale.ROOT, "%.2f", value);
        int end = text.length();

        while (end > 0 && text.charAt(end - 1) == '0')
        {
            end--;
        }

        if (end > 0 && text.charAt(end - 1) == '.')
        {
            end--;
        }

        text = text.substring(0, end);

        return "-0".equals(text) ? "0" : text;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.dragging >= 0 && (this.area.isInside(context) || context.mouseX >= this.area.x && context.mouseX <= this.area.ex()))
        {
            this.updateFromMouse(context);
        }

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
            int knobBase = this.knobColor == null ? 0xffffffff : this.knobColor;
            int knobColor = GuiUIUtils.stateColor(knobBase, this.knobHoverColor, this.knobDisabledColor, disabled, hovered);
            Integer borderColor = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor, disabled, hovered);
            int textColor = this.textColor == null ? 0xffffff : this.textColor;
            int valueTextColor = this.valueColor == null ? textColor : this.valueColor;

            GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor, this.radius);

            double ratioMin = this.valueToRatio(this.valueMin);
            double ratioMax = this.valueToRatio(this.valueMax);
            int left = this.area.x + (int) Math.round(this.area.w * ratioMin);
            int right = this.area.x + (int) Math.round(this.area.w * ratioMax);

            if (right > left)
            {
                if (this.fillColor2 != null)
                {
                    drawRoundedHorizontalGradient(draw, left, this.area.y, right, this.area.ey(), fillColor, this.fillColor2, this.radius);
                }
                else
                {
                    GuiUIUtils.fillRounded(draw, left, this.area.y, right, this.area.ey(), fillColor, this.radius);
                }
            }

            int knobSize = Math.max(1, this.knobSize);
            int half = knobSize / 2;

            draw.fill(left - half, this.area.y, left - half + knobSize, this.area.ey(), knobColor);
            draw.fill(right - half, this.area.y, right - half + knobSize, this.area.ey(), knobColor);

            if (borderColor != null && this.borderThickness > 0)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), borderColor, this.borderThickness, this.radius);
            }

            String text = this.label == null ? "" : this.label;

            if (this.mc.textRenderer != null)
            {
                int y = this.area.y + (this.area.h - this.mc.textRenderer.fontHeight) / 2;

                if (this.showLabel && !text.isEmpty())
                {
                    int width = this.mc.textRenderer.getWidth(text);
                    int x = this.area.x + (this.area.w - width) / 2;

                    draw.drawText(this.mc.textRenderer, text, x, y, textColor, this.labelShadow);
                }

                if (this.showValues)
                {
                    String minText = formatValue(this.valueMin);
                    String maxText = formatValue(this.valueMax);
                    int minWidth = this.mc.textRenderer.getWidth(minText);
                    int maxWidth = this.mc.textRenderer.getWidth(maxText);
                    int minX = this.area.x + 3;
                    int maxX = this.area.ex() - maxWidth - 3;

                    draw.drawText(this.mc.textRenderer, minText, minX, y, valueTextColor, this.labelShadow);
                    draw.drawText(this.mc.textRenderer, maxText, maxX, y, valueTextColor, this.labelShadow);
                }
            }
        }

        super.draw(context);
    }
}
