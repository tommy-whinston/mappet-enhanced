package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

/**
 * Edge vignette graphic. Draws a gradient fading from {@link #primary} at the
 * outer border of the graphic's box to transparent towards the center. The
 * {@link #size} field controls how many pixels wide each fading edge band is.
 */
public class VignetteGraphic extends Graphic
{
    /** Width of each fading edge band in pixels. */
    public int size = 24;

    public VignetteGraphic()
    {}

    public VignetteGraphic(int x, int y, int w, int h, int primary, int size)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.size = Math.max(1, size);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        UIShapeDraw.vignette(area.x, area.y, area.w, area.h, this.primary, Math.max(1, this.size));
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Size", this.size);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.size = Math.max(1, tag.getInt("Size"));
    }
}
