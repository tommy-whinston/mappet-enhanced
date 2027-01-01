package mchorse.mappet.client.gui.utils.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;

/**
 * Client-side shape rasterization helpers used by the advanced graphics
 * primitives ({@link LineGraphic}, {@link EllipseGraphic},
 * {@link RoundedRectGraphic}, {@link VignetteGraphic}).
 *
 * <p>All methods draw pixel-perfect shapes using solid rectangle fills. Spans
 * of a single shape are batched into one vertex buffer and submitted in a
 * single draw call, which keeps complex interface backgrounds and rounded
 * cards cheap to render.</p>
 */
@Environment(EnvType.CLIENT)
public final class UIShapeDraw
{
    private UIShapeDraw()
    {}

    private static final class Batch
    {
        final BufferBuilder builder;
        final Matrix4f matrix;
        final float red;
        final float green;
        final float blue;
        final float alpha;

        Batch(BufferBuilder builder, Matrix4f matrix, int color)
        {
            this.builder = builder;
            this.matrix = matrix;
            this.alpha = ((color >>> 24) & 0xFF) / 255F;
            this.red = ((color >>> 16) & 0xFF) / 255F;
            this.green = ((color >>> 8) & 0xFF) / 255F;
            this.blue = (color & 0xFF) / 255F;
        }

        void rect(int x1, int y1, int x2, int y2)
        {
            if (x2 <= x1 || y2 <= y1)
            {
                return;
            }

            this.builder.vertex(this.matrix, (float) x1, (float) y2, 0F).color(this.red, this.green, this.blue, this.alpha).next();
            this.builder.vertex(this.matrix, (float) x2, (float) y2, 0F).color(this.red, this.green, this.blue, this.alpha).next();
            this.builder.vertex(this.matrix, (float) x2, (float) y1, 0F).color(this.red, this.green, this.blue, this.alpha).next();
            this.builder.vertex(this.matrix, (float) x1, (float) y1, 0F).color(this.red, this.green, this.blue, this.alpha).next();
        }
    }

    private static Batch begin(int color)
    {
        DrawContext context = GuiDraw.getDrawContext();

        if (context == null || (color >>> 24) == 0)
        {
            return null;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder builder = Tessellator.getInstance().getBuffer();

        builder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        return new Batch(builder, context.getMatrices().peek().getPositionMatrix(), color);
    }

    private static void flush(Batch batch)
    {
        if (batch == null)
        {
            return;
        }

        BufferRenderer.drawWithGlobalProgram(batch.builder.end());
        RenderSystem.disableBlend();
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

        if (fromBottom < radius)
        {
            return cornerInset(fromBottom, radius);
        }

        return 0;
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
            Batch batch = begin(color);

            if (batch != null)
            {
                batch.rect(x1 - t / 2, y1 - t / 2, x1 - t / 2 + t, y1 - t / 2 + t);
                flush(batch);
            }

            return;
        }

        Batch batch = begin(color);

        if (batch == null)
        {
            return;
        }

        int half = t / 2;

        for (int i = 0; i <= steps; i++)
        {
            int x = Math.round(x1 + dx * (i / (float) steps));
            int y = Math.round(y1 + dy * (i / (float) steps));

            batch.rect(x - half, y - half, x - half + t, y - half + t);
        }

        flush(batch);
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

        Batch batch = begin(color);

        if (batch == null)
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
                batch.rect(outerLeft, row, outerRight, row + 1);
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
                batch.rect(outerLeft, row, outerRight, row + 1);
            }
            else
            {
                batch.rect(outerLeft, row, innerLeft, row + 1);
                batch.rect(innerRight, row, outerRight, row + 1);
            }
        }

        flush(batch);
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

        Batch batch = begin(color);

        if (batch == null)
        {
            return;
        }

        roundedRect(batch, x, y, w, h, radius, thickness);
        flush(batch);
    }

    private static void roundedRect(Batch batch, int x, int y, int w, int h, int radius, int thickness)
    {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        int t = Math.max(0, thickness);

        if (t <= 0)
        {
            if (r <= 0)
            {
                batch.rect(x, y, x + w, y + h);

                return;
            }

            if (h > r * 2)
            {
                batch.rect(x, y + r, x + w, y + h - r);
            }

            for (int i = 0; i < r; i++)
            {
                int inset = cornerInset(i, r);

                batch.rect(x + inset, y + i, x + w - inset, y + i + 1);
                batch.rect(x + inset, y + h - 1 - i, x + w - inset, y + h - i);
            }

            return;
        }

        if (t * 2 >= w || t * 2 >= h)
        {
            batch.rect(x, y, x + w, y + h);

            return;
        }

        if (r <= 0)
        {
            batch.rect(x, y, x + w, y + t);
            batch.rect(x, y + h - t, x + w, y + h);
            batch.rect(x, y + t, x + t, y + h - t);
            batch.rect(x + w - t, y + t, x + w, y + h - t);

            return;
        }

        int innerX = x + t;
        int innerY = y + t;
        int innerW = w - t * 2;
        int innerH = h - t * 2;
        int innerR = Math.max(0, r - t);

        for (int i = 0; i < r; i++)
        {
            int outerInset = cornerInset(i, r);
            int outerL = x + outerInset;
            int outerR = x + w - outerInset;

            if (i < t)
            {
                batch.rect(outerL, y + i, outerR, y + i + 1);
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
                        batch.rect(outerL, y + i, innerL, y + i + 1);
                        batch.rect(innerRt, y + i, outerR, y + i + 1);
                    }
                    else
                    {
                        batch.rect(outerL, y + i, outerR, y + i + 1);
                    }
                }
                else
                {
                    batch.rect(outerL, y + i, outerR, y + i + 1);
                }
            }

            int bottomRow = y + h - 1 - i;

            if (i < t)
            {
                batch.rect(outerL, bottomRow, outerR, bottomRow + 1);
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
                        batch.rect(outerL, bottomRow, innerL, bottomRow + 1);
                        batch.rect(innerRt, bottomRow, outerR, bottomRow + 1);
                    }
                    else
                    {
                        batch.rect(outerL, bottomRow, outerR, bottomRow + 1);
                    }
                }
                else
                {
                    batch.rect(outerL, bottomRow, outerR, bottomRow + 1);
                }
            }
        }

        if (t > r)
        {
            batch.rect(x, y + r, x + w, y + t);
            batch.rect(x, y + h - t, x + w, y + h - r);
        }

        int sideMargin = Math.max(r, t);

        if (h > sideMargin * 2)
        {
            batch.rect(x, y + sideMargin, x + t, y + h - sideMargin);
            batch.rect(x + w - t, y + sideMargin, x + w, y + h - sideMargin);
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
