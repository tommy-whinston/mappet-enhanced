package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.buttons.GuiClickElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/** Row with a label on the left and a pixel switch on the right. */
public class GuiFacadeSwitchElement extends GuiClickElement<GuiFacadeSwitchElement>
{
    public IKey label;
    private boolean state;
    private float baseScale = 1.2F;
    private float uiScale = 1F;

    public GuiFacadeSwitchElement(MinecraftClient mc, IKey label, boolean state, Consumer<GuiFacadeSwitchElement> callback)
    {
        super(mc, callback);

        this.label = label;
        this.state = state;
    }

    public GuiFacadeSwitchElement toggled(boolean state)
    {
        this.state = state;
        return this;
    }

    public boolean isToggled()
    {
        return this.state;
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    @Override
    protected GuiFacadeSwitchElement get()
    {
        return this;
    }

    @Override
    protected void click(int mouseButton)
    {
        this.state = !this.state;
        super.click(mouseButton);
    }

    @Override
    protected void drawSkin(GuiContext context)
    {
        DrawContext draw = context.drawContext;
        boolean enabled = this.isEnabled();
        boolean hover = this.hover && enabled;
        float s = this.uiScale;
        float textScale = this.baseScale * s;
        int trackWidth = Math.max(18, Math.round(30F * s));
        int trackHeight = Math.max(10, Math.round(16F * s));
        int trackX = this.area.x + this.area.w - trackWidth;
        int trackY = this.area.y + (this.area.h - trackHeight) / 2;

        String text = this.label == null ? "" : this.label.get();

        if (text != null && !text.isEmpty())
        {
            int maxWidth = Math.max(8, trackX - this.area.x - Math.round(8F * s));
            text = GuiFacadeUi.trim(this.font, text, maxWidth, textScale);
            float textY = this.area.y + this.area.h * 0.5F - 4F * textScale;

            GuiFacadeUi.drawText(context, this.font, text, this.area.x + 1F,
                textY, enabled ? (hover ? 0xffffffff : 0xffe0e0e0) : 0xff777777, true, textScale);
        }

        draw.fill(trackX, trackY, trackX + trackWidth, trackY + trackHeight,
            this.state ? 0xffcc0000 : 0xff444444);

        if (this.state)
        {
            int highlight = Math.max(1, Math.round(2F * s));
            draw.fill(trackX + highlight, trackY + highlight,
                trackX + trackWidth - highlight, trackY + highlight + Math.max(1, Math.round(3F * s)),
                0x55ffffff);
        }

        int knobWidth = Math.max(8, Math.round(13F * s));
        int knobHeight = Math.max(10, Math.round(18F * s));
        int knobX = this.state ? trackX + trackWidth - knobWidth : trackX;
        int knobY = this.area.y + (this.area.h - knobHeight) / 2;
        int outline = Math.max(1, Math.round(1F * s));
        int knobBorder = Math.max(1, Math.round(2F * s));

        draw.fill(knobX - outline, knobY - outline, knobX + knobWidth + outline, knobY + knobHeight + outline,
            0xff000000);
        draw.fill(knobX, knobY, knobX + knobWidth, knobY + knobHeight, 0xffffffff);
        draw.fill(knobX + knobBorder, knobY + knobBorder, knobX + knobWidth - knobBorder,
            knobY + knobHeight - knobBorder, 0xffbbbbbb);
    }
}
