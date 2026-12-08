package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mappet.api.ui.utils.UIArea;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.client.MinecraftClient;
import mchorse.mappet.compat.client.LegacyGlStateManager;
import net.minecraft.nbt.NbtCompound;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ImageGraphic extends Graphic
{
    public ResourceLocation picture;
    public int width;
    public int height;

    public ImageGraphic()
    {}

    public ImageGraphic(ResourceLocation picture, int x, int y, int w, int h, int width, int height, int primary)
    {
        this.picture = picture;
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.width = width;
        this.height = height;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        if (this.picture != null)
        {
            GuiDraw.bindColor(this.primary);

            int left = area.x;
            int top = area.y;

            MinecraftClient.getInstance().getTextureManager().bindTexture(this.picture.toIdentifier());

            LegacyGlStateManager.enableTexture2D();
            LegacyGlStateManager.enableAlpha();
            LegacyGlStateManager.enableBlend();

            GuiDraw.drawBillboard(left, top, 0, 0, area.w, area.h, this.width, this.height);
        }
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.picture != null)
        {
            tag.put("Image", RLUtils.writeNbt(this.picture));
        }

        tag.putInt("Width", this.width);
        tag.putInt("Height", this.height);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Image"))
        {
            this.picture = RLUtils.create(tag.get("Image"));
        }

        this.width = tag.getInt("Width");
        this.height = tag.getInt("Height");
    }
}
