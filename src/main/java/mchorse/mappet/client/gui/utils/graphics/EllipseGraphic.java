package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Filled or outlined ellipse graphic. The ellipse is inscribed into the
 * graphic's bounding box, which makes it a circle when the width equals the
 * height. A {@link #thickness} of zero draws a solid ellipse, while a positive
 * value draws an outline ring of that thickness.
 */
public class EllipseGraphic extends Graphic
{
    /** Outline thickness in pixels, or {@code 0} for a filled shape. */
    public int thickness;

    public EllipseGraphic()
    {}

    public EllipseGraphic(int x, int y, int w, int h, int primary, int thickness)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.thickness = Math.max(0, thickness);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        UIShapeDraw.ellipse(area.x, area.y, area.w, area.h, this.primary, this.thickness);
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Thickness", this.thickness);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.thickness = Math.max(0, tag.getInt("Thickness"));
    }
}
