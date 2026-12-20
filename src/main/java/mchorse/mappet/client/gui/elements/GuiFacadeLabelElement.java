package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;

import java.util.function.Supplier;

/** Single-line label with scalable text, clipping and alignment for the studio editor. */
public class GuiFacadeLabelElement extends GuiElement
{
    private final Supplier<String> text;
    private final int color;
    private final float baseScale;
    private final boolean shadow;
    private float align;
    private float uiScale = 1F;

    public GuiFacadeLabelElement(MinecraftClient mc, Supplier<String> text, int color, float baseScale, boolean shadow)
    {
        super(mc);

        this.text = text;
        this.color = color;
        this.baseScale = baseScale;
        this.shadow = shadow;
    }

    public GuiFacadeLabelElement align(float align)
    {
        this.align = align;
        return this;
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    @Override
    public void draw(GuiContext context)
    {
        String value = this.text.get();

        if (value == null || value.isEmpty())
        {
            return;
        }

        float scale = this.baseScale * this.uiScale;
        value = GuiFacadeUi.trim(this.font, value, this.area.w, scale);

        if (value.isEmpty())
        {
            return;
        }

        float textWidth = this.font.getWidth(value) * scale;
        float x = this.area.x + (this.area.w - textWidth) * this.align;
        float y = this.area.y + (this.area.h - 8F * scale) * 0.5F;

        GuiFacadeUi.drawText(context, this.font, value, x, y, this.color, this.shadow, scale);
    }
}
