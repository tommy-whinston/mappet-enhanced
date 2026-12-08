package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mappet.api.ui.utils.UIArea;
import net.minecraft.nbt.NbtCompound;

public class ShadowGraphic extends Graphic
{
    public int secondary;
    public int offset;

    public ShadowGraphic()
    {}

    public ShadowGraphic(int x, int y, int w, int h, int primary, int secondary, int offset)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.secondary = secondary;
        this.offset = offset;
    }

    @Override
    protected void drawGraphic(UIArea area)
    {
        GuiDraw.drawDropShadow(area.x, area.y, area.ex(), area.ey(), this.offset, this.primary, this.secondary);
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Secondary", this.secondary);
        tag.putInt("Offset", this.offset);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.secondary = tag.getInt("Secondary");
        this.offset = tag.getInt("Offset");
    }
}