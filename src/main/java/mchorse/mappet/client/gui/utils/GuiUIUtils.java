package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;

/**
 * Shared client-side helpers used by scripted UI components for drawing
 * custom icons, borders and state colors.
 */
@Environment(EnvType.CLIENT)
public final class GuiUIUtils
{
    private GuiUIUtils()
    {}

    public static Icon icon(String id)
    {
        if (id == null || id.isEmpty())
        {
            return Icons.NONE;
        }

        Icon icon = IconRegistry.icons.get(id);

        return icon == null ? Icons.NONE : icon;
    }

    public static void drawIcon(GuiContext context, Icon icon, int centerX, int centerY, int size, int color)
    {
        DrawContext draw = context.drawContext;

        if (draw == null || icon == null || icon.location == null || size <= 0)
        {
            return;
        }

        int half = size / 2;

        GuiDraw.bindColor(color);
        draw.drawTexture(icon.location.toIdentifier(), centerX - half, centerY - half, size, size,
            icon.x, icon.y, icon.w, icon.h, icon.textureW, icon.textureH);
        GuiDraw.resetColor();
    }

    public static void drawIcon(GuiContext context, String id, int centerX, int centerY, int size, int color)
    {
        drawIcon(context, icon(id), centerX, centerY, size, color);
    }

    public static void drawOutline(DrawContext draw, int x1, int y1, int x2, int y2, int color, int thickness)
    {
        if (draw == null || thickness <= 0)
        {
            return;
        }

        for (int i = 0; i < thickness; i++)
        {
            if (x2 - i <= x1 + i || y2 - i <= y1 + i)
            {
                break;
            }

            draw.fill(x1 + i, y1 + i, x2 - i, y1 + i + 1, color);
            draw.fill(x1 + i, y2 - i - 1, x2 - i, y2 - i, color);
            draw.fill(x1 + i, y1 + i, x1 + i + 1, y2 - i, color);
            draw.fill(x2 - i - 1, y1 + i, x2 - i, y2 - i, color);
        }
    }

    public static Integer stateColor(Integer normal, Integer hover, Integer disabled, boolean disabledState, boolean hoveredState)
    {
        if (disabledState)
        {
            return disabled != null ? disabled : normal;
        }

        if (hoveredState)
        {
            return hover != null ? hover : normal;
        }

        return normal;
    }

    public static int solidRgb(int color)
    {
        return 0xff000000 | (color & 0xffffff);
    }
}
