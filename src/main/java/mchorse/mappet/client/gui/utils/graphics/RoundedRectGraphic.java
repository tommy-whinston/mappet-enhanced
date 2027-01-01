package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Rounded rectangle graphic with configurable corner {@link #radius}. A
 * {@link #thickness} of zero draws a solid rounded rectangle, while a positive
 * value draws a rounded outline of that thickness.
 */
public class RoundedRectGraphic extends Graphic
{
    /** Corner radius in pixels. Clamped to half of the smallest side when drawn. */
    public int radius;

    /** Outline thickness in pixels, or {@code 0} for a filled shape. */
    public int thickness;

    public RoundedRectGraphic()
    {}

    public RoundedRectGraphic(int x, int y, int w, int h, int radius, int primary, int thickness)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.radius = Math.max(0, radius);
        this.thickness = Math.max(0, thickness);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        UIShapeDraw.roundedRect(area.x, area.y, area.w, area.h, this.radius, this.primary, this.thickness);
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Radius", this.radius);
        tag.putInt("Thickness", this.thickness);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.radius = Math.max(0, tag.getInt("Radius"));
        this.thickness = Math.max(0, tag.getInt("Thickness"));
    }
}
