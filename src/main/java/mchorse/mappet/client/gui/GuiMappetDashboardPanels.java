package mchorse.mappet.client.gui;

import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanels;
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

    @Override
    protected void drawBackground(GuiContext context, int x, int y, int w, int h)
    {
        if (this.view.delegate instanceof GuiHUDScenePanel)
        {
            if (this.buttons.isVisible() && !this.buttons.elements.isEmpty())
            {
                int x1 = Integer.MAX_VALUE;
                int x2 = Integer.MIN_VALUE;

                for (GuiIconElement button : this.buttons.elements)
                {
                    x1 = Math.min(x1, button.area.x);
                    x2 = Math.max(x2, button.area.ex());
                }

                if (x1 < x2)
                {
                    GuiDraw.drawRect(x1, this.area.y, x2, this.area.ey(), 0xFF111111);
                }
            }

            return;
        }

        super.drawBackground(context, x, y, w, h);
    }
}
