package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Client-side shape rasterization helpers used by the advanced graphics
 * primitives ({@link LineGraphic}, {@link EllipseGraphic},
 * {@link RoundedRectGraphic}, {@link VignetteGraphic}).
 *
 * <p>All methods draw pixel-perfect shapes using solid rectangle fills, which
 * keeps them compatible with McLib's {@link GuiDraw} pipeline and the rest of
 * Mappet's graphics component.</p>
 */
@Environment(EnvType.CLIENT)
public final class UIShapeDraw
{
    private UIShapeDraw()
    {}

    private static void fillSpan(int x1, int x2, int y, int color)
    {
        if (x2 > x1)
        {
            GuiDraw.drawRect(x1, y, x2, y + 1, color);
        }
    }

    /**
     * Draw a straight line between two points with the given thickness.
     */
    public static void line(int x1, int y1, int x2, int y2, int color, int thickness)
    {
        int t = Math.max(1, thickness);
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        if (steps == 0)
        {
            GuiDraw.drawRect(x1 - t / 2, y1 - t / 2, x1 - t / 2 + t, y1 - t / 2 + t, color);

            return;
        }

        int half = t / 2;

        for (int i = 0; i <= steps; i++)
        {
            int x = Math.round(x1 + dx * (i / (float) steps));
            int y = Math.round(y1 + dy * (i / (float) steps));

            GuiDraw.drawRect(x - half, y - half, x - half + t, y - half + t, color);
        }
    }

    /**
     * Draw an ellipse (or circle when width equals height) inside the given
     * bounding box. When {@code thickness} is greater than zero only an
     * outline ring of that thickness is drawn.
     */
    public static void ellipse(int x, int y, int w, int h, int color, int thickness)
    {
        if (w <= 0 || h <= 0)
        {
            return;
        }

        int t = Math.max(0, thickness);
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double rx = w / 2.0;
        double ry = h / 2.0;
        double innerRx = rx - t;
        double innerRy = ry - t;

        for (int row = y; row < y + h; row++)
        {
            double py = row + 0.5 - cy;
            double ny = py / ry;

            if (Math.abs(ny) > 1.0)
            {
                continue;
            }

            double outerHalf = rx * Math.sqrt(Math.max(0.0, 1.0 - ny * ny));
            int outerLeft = (int) Math.round(cx - outerHalf);
            int outerRight = (int) Math.round(cx + outerHalf);

            if (t <= 0 || innerRx <= 0 || innerRy <= 0)
            {
                fillSpan(outerLeft, outerRight, row, color);
                continue;
            }

            double innerHalf = 0;

            if (Math.abs(py) < innerRy)
            {
                double innerNy = py / innerRy;

                innerHalf = innerRx * Math.sqrt(Math.max(0.0, 1.0 - innerNy * innerNy));
            }

            int innerLeft = (int) Math.round(cx - innerHalf);
            int innerRight = (int) Math.round(cx + innerHalf);

            if (innerLeft >= innerRight)
            {
                fillSpan(outerLeft, outerRight, row, color);
            }
            else
            {
                fillSpan(outerLeft, innerLeft, row, color);
                fillSpan(innerRight, outerRight, row, color);
            }
        }
    }

    private static int[] roundedSpan(int row, int x, int y, int w, int h, int radius)
    {
        if (row < y || row >= y + h)
        {
            return null;
        }

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        int dy = 0;

        if (row < y + r)
        {
            dy = y + r - row;
        }
        else if (row >= y + h - r)
        {
            dy = row - (y + h - r - 1);
        }

        int inset = 0;

        if (r > 0 && dy > 0)
        {
            /* Distance from the corner circle center along Y; 0 at the
               outermost corner row and r at the straight section. */
            double d = dy - 0.5;
            double inner = Math.max(0.0, r * r - d * d);

            inset = r - (int) Math.round(Math.sqrt(inner));
        }

        int left = x + inset;
        int right = x + w - inset;

        return right > left ? new int[] {left, right} : null;
    }

    /**
     * Draw a rounded rectangle inside the given box with the given corner
     * radius. When {@code thickness} is greater than zero only an outline of
     * that thickness is drawn.
     */
    public static void roundedRect(int x, int y, int w, int h, int radius, int color, int thickness)
    {
        if (w <= 0 || h <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        int t = Math.max(0, thickness);

        for (int row = y; row < y + h; row++)
        {
            int[] outer = roundedSpan(row, x, y, w, h, r);

            if (outer == null)
            {
                continue;
            }

            if (t <= 0 || w - t * 2 <= 0 || h - t * 2 <= 0)
            {
                fillSpan(outer[0], outer[1], row, color);
                continue;
            }

            int innerRadius = Math.max(0, r - t);
            int[] inner = roundedSpan(row, x + t, y + t, w - t * 2, h - t * 2, innerRadius);

            if (inner == null)
            {
                fillSpan(outer[0], outer[1], row, color);
            }
            else
            {
                fillSpan(outer[0], inner[0], row, color);
                fillSpan(inner[1], outer[1], row, color);
            }
        }
    }

    /**
     * Draw an edge vignette that fades from {@code color} at the outer border
     * to fully transparent towards the center.
     */
    public static void vignette(int x, int y, int w, int h, int color, int size)
    {
        if (w <= 0 || h <= 0 || size <= 0)
        {
            return;
        }

        int s = Math.min(size, Math.min(w, h) / 2);
        int transparent = color & 0x00ffffff;

        if (s <= 0)
        {
            return;
        }

        int x2 = x + w;
        int y2 = y + h;

        /* Top and bottom bands */
        GuiDraw.drawVerticalGradientRect(x, y, x2, y + s, color, transparent);
        GuiDraw.drawVerticalGradientRect(x, y2 - s, x2, y2, transparent, color);

        /* Left and right bands */
        GuiDraw.drawHorizontalGradientRect(x, y, x + s, y2, color, transparent);
        GuiDraw.drawHorizontalGradientRect(x2 - s, y, x2, y2, transparent, color);
    }
}
