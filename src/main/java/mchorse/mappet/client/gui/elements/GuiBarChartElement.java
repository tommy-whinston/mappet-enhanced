package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Bar chart GUI element used by {@code UIBarChartComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiBarChartElement extends GuiElement
{
    public List<Double> values = new ArrayList<Double>();
    public List<Integer> barColors = new ArrayList<Integer>();
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public int spacing = 2;
    public boolean horizontal = false;
    public String label = "";
    public boolean showLabel = true;
    public Integer labelColor;
    public boolean labelShadow = true;
    public boolean showValues = false;
    public Integer valueColor;
    public Integer borderColor;
    public int borderThickness = 0;
    public Integer gridColor;
    public int gridLines = 0;
    public Integer baselineColor;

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

    private int getBarColor(int index)
    {
        if (this.barColors != null && !this.barColors.isEmpty())
        {
            Integer color = this.barColors.get(index % this.barColors.size());

            if (color != null)
            {
                return color;
            }
        }

        return this.fillColor;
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

    private void drawGrid(DrawContext draw, int x, int y, int w, int h)
    {
        if (this.gridColor != null && this.gridLines > 0)
        {
            for (int i = 1; i <= this.gridLines; i++)
            {
                double ratio = i / (double) this.gridLines;

                if (this.horizontal)
                {
                    int gx = x + (int) Math.round(w * ratio);

                    gx = Math.max(x, Math.min(x + w - 1, gx));
                    draw.fill(gx, y, gx + 1, y + h, this.gridColor);
                }
                else
                {
                    int gy = y + h - (int) Math.round(h * ratio);

                    gy = Math.max(y, Math.min(y + h - 1, gy));
                    draw.fill(x, gy, x + w, gy + 1, this.gridColor);
                }
            }
        }

        if (this.baselineColor != null)
        {
            if (this.horizontal)
            {
                draw.fill(x, y, x + 1, y + h, this.baselineColor);
            }
            else
            {
                draw.fill(x, y + h - 1, x + w, y + h, this.baselineColor);
            }
        }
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
            int titleColor = this.labelColor == null ? 0xffffff : this.labelColor;
            int valueTextColor = this.valueColor == null ? 0xffffff : this.valueColor;

            if (this.showLabel && this.label != null && !this.label.isEmpty() && this.mc.textRenderer != null)
            {
                int labelHeight = this.mc.textRenderer.fontHeight + 2;
                int labelWidth = this.mc.textRenderer.getWidth(this.label);
                int labelX = this.area.x + (this.area.w - labelWidth) / 2;

                draw.drawText(this.mc.textRenderer, this.label, labelX, this.area.y + 1, titleColor, this.labelShadow);

                y += labelHeight;
                h -= labelHeight;
            }

            int count = this.values.size();
            int spacing = Math.max(0, this.spacing);
            int gap = spacing * (count - 1);

            if (count > 0 && w > 0 && h > 0)
            {
                this.drawGrid(draw, x, y, w, h);

                if (this.horizontal)
                {
                    double barHeight = (h - gap) / (double) count;

                    if (barHeight > 0)
                    {
                        for (int i = 0; i < count; i++)
                        {
                            int barTop = y + (int) Math.round(i * (barHeight + spacing));
                            int barBottom = y + (int) Math.round(i * (barHeight + spacing) + barHeight);

                            if (barBottom <= barTop)
                            {
                                continue;
                            }

                            int barWidth = (int) Math.round(this.normalize(this.values.get(i)) * w);

                            if (barWidth > 0)
                            {
                                draw.fill(x, barTop, x + barWidth, barBottom, this.getBarColor(i));
                            }

                            if (this.showValues && this.mc.textRenderer != null && this.values.get(i) != null)
                            {
                                String text = formatValue(this.values.get(i));
                                int textWidth = this.mc.textRenderer.getWidth(text);
                                int textX = x + barWidth + 3;

                                if (textX + textWidth > x + w - 1)
                                {
                                    textX = x + w - textWidth - 2;
                                }
                                if (textX < x)
                                {
                                    textX = x;
                                }

                                int textY = barTop + (barBottom - barTop - this.mc.textRenderer.fontHeight) / 2;

                                if (textY < y)
                                {
                                    textY = y;
                                }

                                draw.drawText(this.mc.textRenderer, text, textX, textY, valueTextColor, this.labelShadow);
                            }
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

                            if (barRight <= barLeft)
                            {
                                continue;
                            }

                            int barHeight = (int) Math.round(this.normalize(this.values.get(i)) * h);

                            if (barHeight > 0)
                            {
                                draw.fill(barLeft, y + h - barHeight, barRight, y + h, this.getBarColor(i));
                            }

                            if (this.showValues && this.mc.textRenderer != null && this.values.get(i) != null)
                            {
                                String text = formatValue(this.values.get(i));
                                int textWidth = this.mc.textRenderer.getWidth(text);
                                int textX = (barLeft + barRight - textWidth) / 2;

                                if (textX + textWidth > x + w)
                                {
                                    textX = x + w - textWidth;
                                }
                                if (textX < x)
                                {
                                    textX = x;
                                }

                                int textY = y + h - barHeight - this.mc.textRenderer.fontHeight - 1;

                                if (textY < y)
                                {
                                    textY = y;
                                }

                                draw.drawText(this.mc.textRenderer, text, textX, textY, valueTextColor, this.labelShadow);
                            }
                        }
                    }
                }
            }

            if (this.borderColor != null && this.borderThickness > 0)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), this.borderColor, this.borderThickness);
            }
        }

        super.draw(context);
    }
}
