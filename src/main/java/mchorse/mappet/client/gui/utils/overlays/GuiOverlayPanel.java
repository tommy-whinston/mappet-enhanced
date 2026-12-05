package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mappet.compat.client.LegacyGlStateManager;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class GuiOverlayPanel extends GuiElement
{
    public GuiLabel title;
    public GuiElement icons;
    public GuiIconElement close;
    public GuiElement content;

    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int lastDragX = Integer.MIN_VALUE;
    private int lastDragY = Integer.MIN_VALUE;

    public GuiOverlayPanel(MinecraftClient mc, IKey title)
    {
        super(mc);

        this.title = Elements.label(title);
        this.close = new GuiIconElement(mc, Icons.CLOSE, (b) -> this.close());
        this.content = new GuiElement(mc);
        this.icons = new GuiElement(mc);

        this.title.flex().relative(this).xy(10, 10).w(0.5F);
        this.close.flex().wh(16, 16);
        this.icons.flex().relative(this).x(1F, -7).y(6).anchorX(1F).row(0).reverse().resize().width(16).height(16);
        this.content.flex().relative(this).xy(10, 28).w(1F, -20).h(1F, -28);

        this.icons.add(this.close);

        this.add(this.title, this.icons, this.content);
    }

    public void close()
    {
        GuiElement parent = this.getParent();

        if (parent instanceof GuiOverlay)
        {
            ((GuiOverlay) parent).closeItself();
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        boolean header = context.mouseButton == 0 && this.area.isInside(context) && context.mouseY < this.area.y + 24;

        if (header && !this.icons.area.isInside(context))
        {
            /* Let buttons and other header widgets consume the click
             * before starting a drag. */
            if (super.mouseClicked(context))
            {
                return true;
            }

            this.dragging = true;
            this.dragOffsetX = context.mouseX - this.area.x;
            this.dragOffsetY = context.mouseY - this.area.y;
            this.lastDragX = Integer.MIN_VALUE;
            this.lastDragY = Integer.MIN_VALUE;

            return true;
        }

        return super.mouseClicked(context) || this.area.isInside(context);
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        this.dragging = false;

        super.mouseReleased(context);
    }

    private void applyDrag(GuiContext context)
    {
        if (this.dragging && GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS)
        {
            this.dragging = false;
        }

        if (!this.dragging)
        {
            return;
        }

        GuiElement parent = this.getParent();

        if (parent == null)
        {
            return;
        }

        int x = context.mouseX - this.dragOffsetX;
        int y = context.mouseY - this.dragOffsetY;

        x = Math.max(parent.area.x, Math.min(x, parent.area.ex() - this.area.w));
        y = Math.max(parent.area.y, Math.min(y, parent.area.ey() - this.area.h));

        if (x == this.lastDragX && y == this.lastDragY)
        {
            return;
        }

        this.lastDragX = x;
        this.lastDragY = y;

        int baseX = parent.area.x + Math.round((parent.area.w - this.area.w) * 0.5F);
        int baseY = parent.area.y + Math.round((parent.area.h - this.area.h) * 0.5F);

        this.flex().x(0.5F, x - baseX).y(0.5F, y - baseY);
        this.resize();
    }

    @Override
    public void draw(GuiContext context)
    {
        this.applyDrag(context);

        this.drawBackground(context);

        super.draw(context);

        boolean hover = this.area.isInside(context) && context.mouseY < this.area.y + 24 && !this.icons.area.isInside(context);

        LegacyGlStateManager.color(1F, 1F, 1F, hover ? 1F : 0.45F);
        Icons.ALL_DIRECTIONS.render(this.area.x + (this.area.w - 16) / 2, this.area.y + 4);
        LegacyGlStateManager.color(1F, 1F, 1F, 1F);
    }

    protected void drawBackground(GuiContext context)
    {
        int color = McLib.primaryColor.get();

        GuiDraw.drawDropShadow(this.area.x, this.area.y, this.area.ex(), this.area.ey(), 10, 0x44000000 + color, color);
        this.area.draw(0xff000000);
    }

    public void onClose()
    {}
}