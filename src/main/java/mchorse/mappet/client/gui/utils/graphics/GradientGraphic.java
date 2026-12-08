package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mappet.api.ui.utils.UIArea;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class GradientGraphic extends Graphic
{
    public int secondary;
    public boolean horizontal;

    public GradientGraphic()
    {}

    public GradientGraphic(int x, int y, int w, int h, int primary, int secondary, boolean horizontal)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.secondary = secondary;
        this.horizontal = horizontal;
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void drawGraphic(UIArea area)
    {
        if (this.horizontal)
        {
            GuiDraw.drawHorizontalGradientRect(area.x, area.y, area.ex(), area.ey(), this.primary, this.secondary);
        }
        else
        {
            GuiDraw.drawVerticalGradientRect(area.x, area.y, area.ex(), area.ey(), this.primary, this.secondary);
        }
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Secondary", this.secondary);
        tag.putBoolean("Horizontal", this.horizontal);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.secondary = tag.getInt("Secondary");
        this.horizontal = tag.getBoolean("Horizontal");
    }
}