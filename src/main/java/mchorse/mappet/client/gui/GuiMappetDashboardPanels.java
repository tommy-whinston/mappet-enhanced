package mchorse.mappet.client.gui;

import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanels;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;

/**
 * Dashboard panels with a transparent background for the HUD editor, so the
 * world and the edited HUD remain visible behind the controls.
 */
public class GuiMappetDashboardPanels extends GuiDashboardPanels
{
    public GuiMappetDashboardPanels(MinecraftClient mc)
    {
        super(mc);
    }

    /** Pins a global (not world/server-bound) panel button to the bottom of the left icon strip. */
    public void pinGlobalPanel(GuiIconElement button, int slotFromBottom)
    {
        if (button == null)
        {
            return;
        }

        button.flex().relative(this).xy(2, 0).y(1F, -18 - slotFromBottom * 20).wh(16, 16);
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
        if (this.view.delegate instanceof GuiHUDScenePanel)
        {
            if (this.buttons.isVisible())
            {
                int size = 20;

                if (this.direction == Direction.LEFT)
                {
                    GuiDraw.drawRect(this.area.x, this.area.y, this.area.x + size, this.area.ey(), 0xFF111111);
                }
                else if (this.direction == Direction.RIGHT)
                {
                    GuiDraw.drawRect(this.area.ex() - size, this.area.y, this.area.ex(), this.area.ey(), 0xFF111111);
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

            this.drawGlobalSeparator(x);

            return;
        }

        super.drawBackground(context, x, y, w, h);
        this.drawGlobalSeparator(x);
    }

    private void drawGlobalSeparator(int x)
    {
        if (this.direction != Direction.LEFT || !this.buttons.isVisible() || this.area.h < 254)
        {
            return;
        }

        int lineY = this.area.ey() - 44;

        GuiDraw.drawRect(x + 4, lineY, x + 16, lineY + 1, 0x66FFFFFF);
    }
}
