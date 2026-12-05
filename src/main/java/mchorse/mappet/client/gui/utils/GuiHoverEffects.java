package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;

/**
 * Shared hover feedback for list rows in Mappet's dashboard.
 */
public final class GuiHoverEffects
{
    public static final int BACKGROUND = 0x22FFFFFF;
    public static final int ACCENT = 0xFFFFC94D;

    private GuiHoverEffects() {}

    public static void drawRow(int x, int y, int width, int height)
    {
        if (width <= 0 || height <= 0)
        {
            return;
        }

        GuiDraw.drawRect(x, y, x + width, y + height, BACKGROUND);
        GuiDraw.drawRect(x, y, x + 2, y + height, ACCENT);
    }
}
