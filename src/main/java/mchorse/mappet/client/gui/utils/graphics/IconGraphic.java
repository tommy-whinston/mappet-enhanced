package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class IconGraphic extends Graphic
{
    public String id;
    public float anchorX;
    public float anchorY;

    public IconGraphic()
    {}

    public IconGraphic(String id, int x, int y, int primary, float anchorX, float anchorY)
    {
        this.pixels.set(x - 8, y - 8, 16, 16);

        this.primary = primary;
        this.id = id;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.bindColor(this.primary);

        Icon icon = IconRegistry.icons.get(this.id);

        icon = icon == null ? Icons.NONE : icon;

        int left = area.x(this.anchorX);
        int top = area.y(this.anchorY);

        icon.render(left, top, this.anchorX, this.anchorY);
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Icon", this.id);
        tag.putFloat("AnchorX", this.anchorX);
        tag.putFloat("AnchorY", this.anchorY);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.id = tag.getString("Icon");
        this.anchorX = tag.getFloat("AnchorX");
        this.anchorY = tag.getFloat("AnchorY");
    }
}
