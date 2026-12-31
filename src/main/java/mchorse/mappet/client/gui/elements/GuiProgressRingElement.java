package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Circular progress ring GUI element used by {@code UIProgressRingComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiProgressRingElement extends GuiElement
{
    private static final int SEGMENTS = 80;

    public double value;
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer textColor;
    public int thickness = 4;
    public String label = "";
    public boolean showLabel = true;

    public GuiProgressRingElement(MinecraftClient mc)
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

            int textColor = this.textColor == null ? 0xffffff : this.textColor;
            int thickness = Math.max(1, this.thickness);
            double outer = Math.min(this.area.w, this.area.h) / 2.0 - 1.0;

            if (outer > 0)
            {
                double centerX = this.area.x + this.area.w / 2.0;
                double centerY = this.area.y + this.area.h / 2.0;
                double radius = Math.max(0, outer - thickness / 2.0);
                double half = thickness / 2.0;
                int filled = (int) Math.round(this.progress() * SEGMENTS);

                for (int i = 0; i < SEGMENTS; i++)
                {
                    double angle = Math.toRadians(-90 + (360.0 * i) / SEGMENTS);
                    double px = centerX + Math.cos(angle) * radius;
                    double py = centerY + Math.sin(angle) * radius;
                    int x1 = (int) Math.floor(px - half);
                    int y1 = (int) Math.floor(py - half);
                    int x2 = (int) Math.ceil(px + half);
                    int y2 = (int) Math.ceil(py + half);

                    if (x2 <= x1)
                    {
                        x2 = x1 + 1;
                    }
                    if (y2 <= y1)
                    {
                        y2 = y1 + 1;
                    }

                    draw.fill(x1, y1, x2, y2, i < filled ? fillColor : backgroundColor);
                }
            }

            if (this.showLabel && this.label != null && !this.label.isEmpty() && this.mc.textRenderer != null)
            {
                int width = this.mc.textRenderer.getWidth(this.label);
                int x = this.area.x + (this.area.w - width) / 2;
                int y = this.area.y + (this.area.h - this.mc.textRenderer.fontHeight) / 2;

                draw.drawText(this.mc.textRenderer, this.label, x, y, textColor, true);
            }
        }

        super.draw(context);
    }
}
