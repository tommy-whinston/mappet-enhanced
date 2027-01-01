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

    private static int cornerInset(int distanceFromEdge, int radius)
    {
        if (radius <= 0 || distanceFromEdge >= radius)
        {
            return 0;
        }

        double d = radius - distanceFromEdge - 0.5;
        double inner = Math.max(0.0, (double) radius * radius - d * d);

        return radius - (int) Math.round(Math.sqrt(inner));
    }

    private static int rowInset(int rowFromTop, int height, int radius)
    {
        if (radius <= 0)
        {
            return 0;
        }

        if (rowFromTop < radius)
        {
            return cornerInset(rowFromTop, radius);
        }

        int fromBottom = height - 1 - rowFromTop;

        return fromBottom < radius ? cornerInset(fromBottom, radius) : 0;
    }

    /**
     * Fill a rounded rectangle using the given draw context. Coordinates are
     * half-open: {@code x1/y1} inclusive and {@code x2/y2} exclusive.
     *
     * <pre>{@code
     * GuiUIUtils.fillRounded(context.drawContext, area.x, area.y, area.ex(), area.ey(), color, 4);
     * }</pre>
     *
     * @param draw target draw context
     * @param x1 left coordinate
     * @param y1 top coordinate
     * @param x2 right coordinate (exclusive)
     * @param y2 bottom coordinate (exclusive)
     * @param color ARGB fill color
     * @param radius corner radius in pixels
     */
    @Environment(EnvType.CLIENT)
    public static void fillRounded(DrawContext draw, int x1, int y1, int x2, int y2, int color, int radius)
    {
        if (draw == null || x2 <= x1 || y2 <= y1)
        {
            return;
        }

        int w = x2 - x1;
        int h = y2 - y1;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

        if (r <= 0)
        {
            draw.fill(x1, y1, x2, y2, color);

            return;
        }

        if (h > r * 2)
        {
            draw.fill(x1, y1 + r, x2, y2 - r, color);
        }

        for (int i = 0; i < r; i++)
        {
            int inset = cornerInset(i, r);

            draw.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
            draw.fill(x1 + inset, y2 - 1 - i, x2 - inset, y2 - i, color);
        }
    }

    /**
     * Draw a rounded rectangle outline using the given draw context.
     * Coordinates are half-open: {@code x1/y1} inclusive and {@code x2/y2}
     * exclusive.
     *
     * <pre>{@code
     * GuiUIUtils.drawRoundedOutline(context.drawContext, area.x, area.y, area.ex(), area.ey(), color, 1, 4);
     * }</pre>
     *
     * @param draw target draw context
     * @param x1 left coordinate
     * @param y1 top coordinate
     * @param x2 right coordinate (exclusive)
     * @param y2 bottom coordinate (exclusive)
     * @param color ARGB outline color
     * @param thickness outline thickness in pixels
     * @param radius corner radius in pixels
     */
    @Environment(EnvType.CLIENT)
    public static void drawRoundedOutline(DrawContext draw, int x1, int y1, int x2, int y2, int color, int thickness, int radius)
    {
        if (draw == null || x2 <= x1 || y2 <= y1 || thickness <= 0)
        {
            return;
        }

        int w = x2 - x1;
        int h = y2 - y1;
        int t = thickness;

        if (t * 2 >= w || t * 2 >= h)
        {
            fillRounded(draw, x1, y1, x2, y2, color, radius);

            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

        if (r <= 0)
        {
            draw.fill(x1, y1, x2, y1 + t, color);
            draw.fill(x1, y2 - t, x2, y2, color);
            draw.fill(x1, y1 + t, x1 + t, y2 - t, color);
            draw.fill(x2 - t, y1 + t, x2, y2 - t, color);

            return;
        }

        int innerX = x1 + t;
        int innerY = y1 + t;
        int innerW = w - t * 2;
        int innerH = h - t * 2;
        int innerR = Math.max(0, r - t);

        for (int i = 0; i < r; i++)
        {
            int outerInset = cornerInset(i, r);
            int outerL = x1 + outerInset;
            int outerR = x2 - outerInset;

            if (i < t)
            {
                draw.fill(outerL, y1 + i, outerR, y1 + i + 1, color);
            }
            else
            {
                int innerRowTop = i - t;

                if (innerRowTop >= 0 && innerRowTop < innerH)
                {
                    int innerInset = rowInset(innerRowTop, innerH, innerR);
                    int innerL = innerX + innerInset;
                    int innerRt = innerX + innerW - innerInset;

                    if (innerRt > innerL)
                    {
                        draw.fill(outerL, y1 + i, innerL, y1 + i + 1, color);
                        draw.fill(innerRt, y1 + i, outerR, y1 + i + 1, color);
                    }
                    else
                    {
                        draw.fill(outerL, y1 + i, outerR, y1 + i + 1, color);
                    }
                }
                else
                {
                    draw.fill(outerL, y1 + i, outerR, y1 + i + 1, color);
                }
            }

            int bottomRow = y2 - 1 - i;

            if (i < t)
            {
                draw.fill(outerL, bottomRow, outerR, bottomRow + 1, color);
            }
            else
            {
                int fromInnerBottom = i - t;

                if (fromInnerBottom >= 0 && fromInnerBottom < innerH)
                {
                    int innerRowTop = innerH - 1 - fromInnerBottom;
                    int innerInset = rowInset(innerRowTop, innerH, innerR);
                    int innerL = innerX + innerInset;
                    int innerRt = innerX + innerW - innerInset;

                    if (innerRt > innerL)
                    {
                        draw.fill(outerL, bottomRow, innerL, bottomRow + 1, color);
                        draw.fill(innerRt, bottomRow, outerR, bottomRow + 1, color);
                    }
                    else
                    {
                        draw.fill(outerL, bottomRow, outerR, bottomRow + 1, color);
                    }
                }
                else
                {
                    draw.fill(outerL, bottomRow, outerR, bottomRow + 1, color);
                }
            }
        }

        if (t > r)
        {
            draw.fill(x1, y1 + r, x2, y1 + t, color);
            draw.fill(x1, y2 - t, x2, y2 - r, color);
        }

        int sideMargin = Math.max(r, t);

        if (h > sideMargin * 2)
        {
            draw.fill(x1, y1 + sideMargin, x1 + t, y2 - sideMargin, color);
            draw.fill(x2 - t, y1 + sideMargin, x2, y2 - sideMargin, color);
        }
    }
}
