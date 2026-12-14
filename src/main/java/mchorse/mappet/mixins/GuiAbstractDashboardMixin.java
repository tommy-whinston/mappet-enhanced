package mchorse.mappet.mixins;

import mchorse.mappet.client.gui.panels.GuiHUDScenePanel;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiAbstractDashboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Keeps the HUD scene editor fully transparent so the world behind the
 * edited HUD stays visible.
 */
@Mixin(GuiAbstractDashboard.class)
public class GuiAbstractDashboardMixin
{
    @Redirect(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At(value = "INVOKE", target = "Lmchorse/mclib/client/gui/framework/elements/utils/GuiDraw;drawVerticalGradientRect(IIIIII)V"))
    private void mappet$skipHudGradient(int x1, int y1, int x2, int y2, int color1, int color2)
    {
        GuiAbstractDashboard dashboard = (GuiAbstractDashboard) (Object) this;

        if (dashboard.panels != null && dashboard.panels.view.delegate instanceof GuiHUDScenePanel)
        {
            return;
        }

        GuiDraw.drawVerticalGradientRect(x1, y1, x2, y2, color1, color2);
    }
}
