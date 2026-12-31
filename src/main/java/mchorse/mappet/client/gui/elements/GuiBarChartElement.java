package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Bar chart GUI element used by {@code UIBarChartComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiBarChartElement extends GuiElement
{
    public List<Double> values = new ArrayList<Double>();
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public int spacing = 2;
    public boolean horizontal = false;
    public String label = "";
    public boolean showLabel = true;

    public GuiBarChartElement(MinecraftClient mc)
    {
        super(mc);
    }

    /**
     * Normalize a value into the {@code 0..1} range using {@link #min} and
     * {@link #max}, clamping values outside the range and treating missing
     * values or an empty range as zero.
     */
    private float normalize(Double value)
    {
        if (value == null)
        {
            return 0;
        }

        double range = this.max - this.min;

        if (range <= 0 || Double.isNaN(range))
        {
            return 0;
        }

        double normalized = (value - this.min) / range;

        if (Double.isNaN(normalized))
        {
            return 0;
        }

        return (float) Math.max(0, Math.min(1, normalized));
    }

    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), this.backgroundColor);

            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (this.showLabel && this.label != null && !this.label.isEmpty() && this.mc.textRenderer != null)
            {
                int labelHeight = this.mc.textRenderer.fontHeight + 2;
                int labelWidth = this.mc.textRenderer.getWidth(this.label);
                int labelX = this.area.x + (this.area.w - labelWidth) / 2;

                draw.drawText(this.mc.textRenderer, this.label, labelX, this.area.y + 1, 0xffffff, true);

                y += labelHeight;
                h -= labelHeight;
            }

            int count = this.values.size();
            int spacing = Math.max(0, this.spacing);
            int gap = spacing * (count - 1);

            if (count > 0 && w > 0 && h > 0)
            {
                if (this.horizontal)
                {
                    double barHeight = (h - gap) / (double) count;

                    if (barHeight > 0)
                    {
                        for (int i = 0; i < count; i++)
                        {
                            int barTop = y + (int) Math.round(i * (barHeight + spacing));
                            int barBottom = y + (int) Math.round(i * (barHeight + spacing) + barHeight);
                            int barWidth = (int) Math.round(this.normalize(this.values.get(i)) * w);

                            if (barWidth <= 0 || barBottom <= barTop)
                            {
                                continue;
                            }

                            draw.fill(x, barTop, x + barWidth, barBottom, this.fillColor);
                        }
                    }
                }
                else
                {
                    double barWidth = (w - gap) / (double) count;

                    if (barWidth > 0)
                    {
                        for (int i = 0; i < count; i++)
                        {
                            int barLeft = x + (int) Math.round(i * (barWidth + spacing));
                            int barRight = x + (int) Math.round(i * (barWidth + spacing) + barWidth);
                            int barHeight = (int) Math.round(this.normalize(this.values.get(i)) * h);

                            if (barHeight <= 0 || barRight <= barLeft)
                            {
                                continue;
                            }

                            draw.fill(barLeft, y + h - barHeight, barRight, y + h, this.fillColor);
                        }
                    }
                }
            }
        }

        super.draw(context);
    }
}
