package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Supplier;

/** Section with a translucent red header bar, chevron icon and dark body. */
public class GuiFacadeSectionElement extends GuiElement
{
    private static final float HEADER_HEIGHT = 26F;

    private final Supplier<String> title;
    private float baseTitleScale = 1.25F;
    private float uiScale = 1F;

    public GuiFacadeSectionElement(MinecraftClient mc, Supplier<String> title)
    {
        super(mc);

        this.title = title;
    }

    public int headerHeight()
    {
        return Math.max(16, Math.round(HEADER_HEIGHT * this.uiScale));
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;
        int header = this.headerHeight();
        int edge = Math.max(1, Math.round(1F * this.uiScale));

        draw.fill(this.area.x, this.area.y, this.area.x + this.area.w, this.area.y + this.area.h, 0xff08090b);
        draw.fill(this.area.x, this.area.y + header, this.area.x + this.area.w, this.area.y + this.area.h, 0xff0b0c0f);
        GuiFacadeUi.border(draw, this.area.x, this.area.y + header, this.area.w, this.area.h - header,
            edge, 0xff191c22);
        draw.fill(this.area.x, this.area.y, this.area.x + this.area.w, this.area.y + header, 0x87cc0000);

        String value = this.title == null ? null : this.title.get();

        if (value != null && !value.isEmpty())
        {
            float scale = this.baseTitleScale * this.uiScale;
            int textX = Math.round(this.area.x + 10F * this.uiScale);
            int maxWidth = Math.max(8, this.area.x + this.area.w - textX - Math.round(6F * this.uiScale));

            value = GuiFacadeUi.trim(this.font, value, maxWidth, scale);
            float textY = this.area.y + header * 0.5F - 4F * scale;

            GuiFacadeUi.drawText(context, this.font, value, textX, textY, 0xffffffff, true, scale);
        }

        super.draw(context);
    }
}
