package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.MinecraftClient;

import java.util.function.Consumer;

/**
 * Small horizontal slider used by client-side config values that need a
 * visible range instead of a numeric text field.
 */
public class GuiSliderElement extends GuiElement
{
    private final double min;
    private final double max;
    private final boolean integer;
    private final Consumer<Double> callback;

    private double value;
    private boolean dragging;

    public GuiSliderElement(MinecraftClient mc, double min, double max, double value, boolean integer, Consumer<Double> callback)
    {
        super(mc);

        this.min = min;
        this.max = max;
        this.integer = integer;
        this.callback = callback;

        this.setValue(value);
    }

    public double getValue()
    {
        return this.value;
    }

    public void setValue(double value)
    {
        this.value = this.clamp(value);
    }

    private double clamp(double value)
    {
        value = Math.max(this.min, Math.min(value, this.max));

        if (this.integer)
        {
            value = Math.round(value);
        }

        return value;
    }

    private void updateFromMouse(int mouseX)
    {
        if (this.area.w <= 0)
        {
            return;
        }

        double ratio = (mouseX - this.area.x) / (double) this.area.w;
        double next = this.clamp(this.min + Math.max(0, Math.min(ratio, 1)) * (this.max - this.min));

        if (next != this.value)
        {
            this.value = next;

            if (this.callback != null)
            {
                this.callback.accept(next);
            }
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (context.mouseButton == 0 && this.area.isInside(context))
        {
            this.dragging = true;
            this.updateFromMouse(context.mouseX);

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

    @Override
    public void draw(GuiContext context)
    {
        if (this.dragging)
        {
            this.updateFromMouse(context.mouseX);
        }

        int trackY = this.area.y + this.area.h - 4;
        int fill = (int) Math.round((this.value - this.min) / (this.max - this.min) * this.area.w);
        int knobX = this.area.x + Math.max(0, Math.min(fill, this.area.w));

        GuiDraw.drawRect(this.area.x, trackY, this.area.ex(), trackY + 2, 0xff444444);
        GuiDraw.drawRect(this.area.x, trackY, this.area.x + fill, trackY + 2, GuiHoverEffects.ACCENT);
        GuiDraw.drawRect(knobX - 2, trackY - 2, knobX + 2, trackY + 4, 0xffffffff);

        String text = this.integer ? String.valueOf((int) this.value) : String.format("%.1f", this.value);
        int width = this.font.getWidth(text);

        GuiDraw.drawStringWithShadow(this.font, text, this.area.x + (this.area.w - width) / 2, this.area.y + 2, 0xffffff);

        super.draw(context);
    }
}
