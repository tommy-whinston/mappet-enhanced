package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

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
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer knobColor;
    public Integer textColor;
    public String label = "";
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

            int knobColor = this.knobColor == null ? 0xffffffff : this.knobColor;
            int textColor = this.textColor == null ? 0xffffff : this.textColor;

            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor);

            double ratioMin = this.valueToRatio(this.valueMin);
            double ratioMax = this.valueToRatio(this.valueMax);
            int left = this.area.x + (int) Math.round(this.area.w * ratioMin);
            int right = this.area.x + (int) Math.round(this.area.w * ratioMax);

            if (right > left)
            {
                draw.fill(left, this.area.y, right, this.area.ey(), fillColor);
            }

            draw.fill(left - 2, this.area.y, left + 2, this.area.ey(), knobColor);
            draw.fill(right - 2, this.area.y, right + 2, this.area.ey(), knobColor);

            String text = this.label == null ? "" : this.label;

            if (this.mc.textRenderer != null && !text.isEmpty())
            {
                int width = this.mc.textRenderer.getWidth(text);
                int x = this.area.x + (this.area.w - width) / 2;
                int y = this.area.y + (this.area.h - this.mc.textRenderer.fontHeight) / 2;

                draw.drawText(this.mc.textRenderer, text, x, y, textColor, true);
            }
        }

        super.draw(context);
    }
}
