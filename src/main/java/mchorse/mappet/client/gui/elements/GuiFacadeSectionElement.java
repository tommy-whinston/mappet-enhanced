package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Supplier;

/** Section with a translucent red header bar, chevron icon and dark body. */
public class GuiFacadeSectionElement extends GuiElement
{
    private static final float HEADER_HEIGHT = 28F;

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
        int thickness = Math.max(1, Math.round(2F * this.uiScale));

        draw.fill(this.area.x, this.area.y, this.area.x + this.area.w, this.area.y + this.area.h, 0x66000000);
        draw.fill(this.area.x, this.area.y, this.area.x + this.area.w, this.area.y + header, 0x87cc0000);

        int cx = Math.round(this.area.x + 12F * this.uiScale);
        int cy = this.area.y + header / 2;
        int arm = Math.max(2, Math.round(4F * this.uiScale));

        GuiFacadeUi.line(context, cx - arm, cy - arm * 0.5F, cx, cy + arm * 0.5F, thickness, 0xccffffff);
        GuiFacadeUi.line(context, cx, cy + arm * 0.5F, cx + arm, cy - arm * 0.5F, thickness, 0xccffffff);

        String value = this.title == null ? null : this.title.get();

        if (value != null && !value.isEmpty())
        {
            float scale = this.baseTitleScale * this.uiScale;
            int textX = Math.round(this.area.x + 24F * this.uiScale);
            int maxWidth = Math.max(8, this.area.x + this.area.w - textX - Math.round(6F * this.uiScale));

            value = GuiFacadeUi.trim(this.font, value, maxWidth, scale);
            float textY = this.area.y + header * 0.5F - 4F * scale;

            GuiFacadeUi.drawText(context, this.font, value, textX, textY, 0xffffffff, true, scale);
        }

        super.draw(context);
    }
}
