package mchorse.mappet.client.gui;

import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mappet.client.gui.panels.GuiUIBuilderPanel;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanels;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;

/**
 * Dashboard panels with a transparent background for the HUD editor, so the
 * world and the edited HUD remain visible behind the controls. Global content
 * panels (blocks, items, creative tabs) live in a horizontal bottom bar.
 */
public class GuiMappetDashboardPanels extends GuiDashboardPanels
{
    public static final int BOTTOM_BAR_HEIGHT = 22;

    public GuiMappetDashboardPanels(MinecraftClient mc)
    {
        super(mc);

        this.view.flex().relative(this).xy(20, 0).w(1F, -20).h(1F, -BOTTOM_BAR_HEIGHT);
    }

    /** Places a global panel button in the horizontal bottom bar, left to right. */
    public void pinGlobalPanel(GuiIconElement button, int slotFromLeft)
    {
        if (button == null)
        {
            return;
        }

        button.flex().relative(this).xy(4 + slotFromLeft * 20, 0).y(1F, -19).wh(16, 16);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.area.w > 0 && this.area.h > 0)
        {
            int top = this.area.ey() - BOTTOM_BAR_HEIGHT;

            GuiDraw.drawRect(this.area.x, top, this.area.ex(), this.area.ey(), 0xFF111317);
            GuiDraw.drawRect(this.area.x, top, this.area.ex(), top + 1, 0xFF2A2E35);
        }

        super.draw(context);
    }

    @Override
    protected void drawOverlay(GuiContext context)
    {
        if (this.view.delegate instanceof GuiHUDScenePanel && ((GuiHUDScenePanel) this.view.delegate).isEditing())
        {
            return;
        }

        super.drawOverlay(context);
    }

    @Override
    protected void drawBackground(GuiContext context, int x, int y, int w, int h)
    {
        int visibleH = Math.max(0, h - BOTTOM_BAR_HEIGHT);

        /* The UI builder keeps the preview transparent over the game world,
         * but the dashboard section strip on the left stays opaque. */
        if (this.view.delegate instanceof GuiUIBuilderPanel)
        {
            GuiDraw.drawRect(this.area.x, this.area.y, this.area.x + 20, this.area.y + visibleH, 0xFF111317);
            GuiDraw.drawRect(this.area.x + 20, this.area.y, this.area.x + 21, this.area.y + visibleH, 0xFF2A2E35);

            return;
        }

        if (this.view.delegate instanceof GuiHUDScenePanel)
        {
            if (this.buttons.isVisible())
            {
                int size = 20;

                if (this.direction == Direction.LEFT)
                {
                    GuiDraw.drawRect(this.area.x, this.area.y, this.area.x + size, this.area.y + visibleH, 0xFF111111);
                }
                else if (this.direction == Direction.RIGHT)
                {
                    GuiDraw.drawRect(this.area.ex() - size, this.area.y, this.area.ex(), this.area.y + visibleH, 0xFF111111);
                }
                else if (this.direction == Direction.TOP)
                {
                    GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.y + size, 0xFF111111);
                }
                else
                {
                    GuiDraw.drawRect(this.area.x, this.area.ey() - size, this.area.ex(), this.area.ey(), 0xFF111111);
                }
            }

            return;
        }

        super.drawBackground(context, x, y, w, visibleH);
    }
}
