package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Hollow rectangle (frame) graphic. Draws a border of {@link #thickness}
 * pixels inside the graphic's bounding box using {@link #primary} as color.
 */
public class OutlineGraphic extends Graphic
{
    /** Border thickness in pixels. */
    public int thickness = 1;

    public OutlineGraphic()
    {}

    public OutlineGraphic(int x, int y, int w, int h, int primary, int thickness)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.thickness = Math.max(1, thickness);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        GuiDraw.drawOutline(area.x, area.y, area.ex(), area.ey(), this.primary, Math.max(1, this.thickness));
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

        this.thickness = Math.max(1, tag.getInt("Thickness"));
    }
}
