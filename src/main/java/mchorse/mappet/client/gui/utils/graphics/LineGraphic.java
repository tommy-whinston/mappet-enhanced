package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Straight line graphic. The line starts at the graphic's top-left position
 * (base {@code X}/{@code Y} pixel coordinates) and extends by {@link #dx} and
 * {@link #dy} pixels with the given {@link #thickness} and {@link #primary}
 * color.
 */
public class LineGraphic extends Graphic
{
    /** Horizontal delta from the start point to the end point in pixels. */
    public int dx;

    /** Vertical delta from the start point to the end point in pixels. */
    public int dy;

    /** Line thickness in pixels. */
    public int thickness = 1;

    public LineGraphic()
    {}

    public LineGraphic(int x1, int y1, int x2, int y2, int primary, int thickness)
    {
        this.pixels.x = x1;
        this.pixels.y = y1;
        this.dx = x2 - x1;
        this.dy = y2 - y1;
        this.primary = primary;
        this.thickness = Math.max(1, thickness);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        UIShapeDraw.line(area.x, area.y, area.x + this.dx, area.y + this.dy, this.primary, Math.max(1, this.thickness));
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("DX", this.dx);
        tag.putInt("DY", this.dy);
        tag.putInt("Thickness", this.thickness);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.dx = tag.getInt("DX");
        this.dy = tag.getInt("DY");
        this.thickness = Math.max(1, tag.getInt("Thickness"));
    }
}
