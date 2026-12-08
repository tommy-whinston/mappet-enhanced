package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class RectGraphic extends Graphic
{
    public RectGraphic()
    {}

    public RectGraphic(int x, int y, int w, int h, int primary)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        GuiDraw.drawRect(area.x, area.y, area.ex(), area.ey(), this.primary);
    }
}