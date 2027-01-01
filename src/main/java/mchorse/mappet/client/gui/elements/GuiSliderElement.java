package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/**
 * Horizontal slider GUI element used by {@code UISliderComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiSliderElement extends GuiElement
{
    public double min = 0;
    public double max = 1;
    public double value = 0;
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
    public String label = "";
    public boolean showLabel = true;
    public boolean labelShadow = true;
    public Consumer<Double> callback;
    private boolean dragging;

    public GuiSliderElement(MinecraftClient mc)
    {
        super(mc);
    }

    public void setValueInternal(double value)
    {
        double clamped = Math.max(this.min, Math.min(this.max, value));

        if (this.step > 0)
        {
            clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
            clamped = Math.max(this.min, Math.min(this.max, clamped));
        }

        this.value = clamped;
    }

    private void updateFromMouse(GuiContext context)
    {
        if (this.area.w <= 0)
        {
            return;
        }

        double ratio = (context.mouseX - this.area.x) / (double) this.area.w;
        ratio = Math.max(0, Math.min(1, ratio));

        this.setValueInternal(this.min + ratio * (this.max - this.min));

        if (this.callback != null)
        {
            this.callback.accept(this.value);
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
            this.dragging = true;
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

        if (this.isEnabled() && this.area.isInside(context))
        {
            double delta = this.step > 0 ? this.step : (this.max - this.min) / 20.0;

            if (context.mouseWheel > 0)
            {
                this.setValueInternal(this.value + delta);
            }
            else if (context.mouseWheel < 0)
            {
                this.setValueInternal(this.value - delta);
            }

            if (this.callback != null)
            {
                this.callback.accept(this.value);
            }

            return true;
        }

        return false;
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        this.dragging = false;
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

    @Override
    public void draw(GuiContext context)
    {
        if (this.dragging)
        {
            if (this.area.isInside(context) || context.mouseX >= this.area.x && context.mouseX <= this.area.ex())
            {
                this.updateFromMouse(context);
            }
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

            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor);

            double range = this.max - this.min;
            double ratio = range == 0 ? 0 : (this.value - this.min) / range;
            ratio = Math.max(0, Math.min(1, ratio));

            int fill = (int) (this.area.w * ratio);

            if (fill > 0)
            {
                if (this.fillColor2 != null)
                {
                    drawHorizontalGradient(draw, this.area.x, this.area.y, this.area.x + fill, this.area.ey(), fillColor, this.fillColor2);
                }
                else
                {
                    draw.fill(this.area.x, this.area.y, this.area.x + fill, this.area.ey(), fillColor);
                }
            }

            int knobX = this.area.x + fill;
            int knobSize = Math.max(1, this.knobSize);
            int knobLeft = knobX - knobSize / 2;

            draw.fill(knobLeft, this.area.y, knobLeft + knobSize, this.area.ey(), knobColor);

            if (borderColor != null && this.borderThickness > 0)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), borderColor, this.borderThickness);
            }

            String text = this.label == null ? "" : this.label;

            if (this.showLabel && this.mc.textRenderer != null && !text.isEmpty())
            {
                int width = this.mc.textRenderer.getWidth(text);
                int x = this.area.x + (this.area.w - width) / 2;
                int y = this.area.y + (this.area.h - this.mc.textRenderer.fontHeight) / 2;

                draw.drawText(this.mc.textRenderer, text, x, y, textColor, this.labelShadow);
            }
        }

        super.draw(context);
    }
}
