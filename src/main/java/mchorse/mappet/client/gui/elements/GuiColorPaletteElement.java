package mchorse.mappet.client.gui.elements;

import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Grid of color swatches used by {@code UIColorPaletteComponent}.
 *
 * <p>Colors are drawn in order from left to right and top to bottom, the
 * selected cell is outlined with the McLib primary (theme) color and clicking
 * a cell reports its exact index through the callback.</p>
 */
@Environment(EnvType.CLIENT)
public class GuiColorPaletteElement extends GuiElement
{
    public List<Integer> colors = new ArrayList<Integer>();
    public int cellSize = 12;
    public int selected = -1;
    public IntConsumer callback;

    public GuiColorPaletteElement(MinecraftClient mc, IntConsumer callback)
    {
        super(mc);

        this.callback = callback;
    }

    public void setColors(List<Integer> colors)
    {
        this.colors.clear();

        if (colors != null)
        {
            for (Integer color : colors)
            {
                if (color != null)
                {
                    this.colors.add(color);
                }
            }
        }
    }

    public int getIndexAt(int mouseX, int mouseY)
    {
        int cellSize = Math.max(1, this.cellSize);

        if (this.colors.isEmpty() || !this.area.isInside(mouseX, mouseY))
        {
            return -1;
        }

        int columns = Math.max(1, this.area.w / cellSize);
        int column = (mouseX - this.area.x) / cellSize;
        int row = (mouseY - this.area.y) / cellSize;

        if (column < 0 || column >= columns || row < 0)
        {
            return -1;
        }

        int index = row * columns + column;

        return index < this.colors.size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        boolean handled = super.mouseClicked(context);

        if (handled || !this.isEnabled())
        {
            return handled;
        }

        if (context.mouseButton != 0 || !this.area.isInside(context))
        {
            return false;
        }

        int index = this.getIndexAt(context.mouseX, context.mouseY);

        if (index < 0)
        {
            return false;
        }

        this.selected = index;

        if (this.callback != null)
        {
            this.callback.accept(index);
        }

        return true;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (context.drawContext != null && this.area.w > 0 && this.area.h > 0 && !this.colors.isEmpty())
        {
            int cellSize = Math.max(1, this.cellSize);
            int columns = Math.max(1, this.area.w / cellSize);
            int gap = cellSize >= 8 ? 1 : 0;
            int hovered = this.isEnabled() ? this.getIndexAt(context.mouseX, context.mouseY) : -1;

            for (int i = 0; i < this.colors.size(); i++)
            {
                int column = i % columns;
                int row = i / columns;
                int x = this.area.x + column * cellSize;
                int y = this.area.y + row * cellSize;

                if (y >= this.area.ey())
                {
                    break;
                }

                this.drawCell(context.drawContext, this.colors.get(i), x, y, gap);
            }

            if (hovered >= 0 && hovered != this.selected)
            {
                this.drawCellFrame(context.drawContext, hovered, columns, 0xccffffff, 1, gap);
            }

            if (this.selected >= 0 && this.selected < this.colors.size())
            {
                int primary = McLib.primaryColor.get() | 0xff000000;

                this.drawCellFrame(context.drawContext, this.selected, columns, primary, 2, gap);
            }
        }

        super.draw(context);
    }

    private void drawCell(DrawContext draw, int color, int x, int y, int gap)
    {
        int x1 = x + gap;
        int y1 = y + gap;
        int x2 = Math.min(x + this.cellSize - gap, this.area.ex());
        int y2 = Math.min(y + this.cellSize - gap, this.area.ey());

        if (x2 <= x1 || y2 <= y1)
        {
            return;
        }

        int alpha = (color >>> 24) & 0xff;

        if (alpha < 0xff)
        {
            this.drawChecker(draw, x1, y1, x2, y2);
        }

        draw.fill(x1, y1, x2, y2, color);
    }

    private void drawChecker(DrawContext draw, int x1, int y1, int x2, int y2)
    {
        int step = this.cellSize >= 16 ? 4 : 2;

        for (int y = y1; y < y2; y += step)
        {
            for (int x = x1; x < x2; x += step)
            {
                boolean light = ((x - x1) / step + (y - y1) / step) % 2 == 0;

                draw.fill(x, y, Math.min(x + step, x2), Math.min(y + step, y2),
                    light ? 0xffc6c6c6 : 0xff8b8b8b);
            }
        }
    }

    private void drawCellFrame(DrawContext draw, int index, int columns, int color, int thickness, int gap)
    {
        int x = this.area.x + (index % columns) * this.cellSize;
        int y = this.area.y + (index / columns) * this.cellSize;
        int size = Math.min(this.cellSize, this.area.ey() - y);
        int left = x + Math.max(0, gap - 1);
        int top = y + Math.max(0, gap - 1);
        int right = Math.min(x + size - Math.max(0, gap - 1), this.area.ex());
        int bottom = y + size;

        for (int i = 0; i < thickness; i++)
        {
            if (right - i <= left + i || bottom - i <= top + i)
            {
                break;
            }

            draw.fill(left + i, top + i, right - i, top + i + 1, color);
            draw.fill(left + i, bottom - i - 1, right - i, bottom - i, color);
            draw.fill(left + i, top + i, left + i + 1, bottom - i, color);
            draw.fill(right - i - 1, top + i, right - i, bottom - i, color);
        }
    }
}
