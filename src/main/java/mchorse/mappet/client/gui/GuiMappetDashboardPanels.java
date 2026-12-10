package mchorse.mappet.client.gui;

import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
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
            return;
        }

        super.drawBackground(context, x, y, w, h);
    }
}
