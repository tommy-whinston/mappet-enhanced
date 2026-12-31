package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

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
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer textColor;
    public String label = "";
    public boolean showLabel = true;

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

            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), backgroundColor);

            int fill = (int) (this.area.w * this.progress());

            if (fill > 0)
            {
                draw.fill(this.area.x, this.area.y, this.area.x + fill, this.area.ey(), fillColor);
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
