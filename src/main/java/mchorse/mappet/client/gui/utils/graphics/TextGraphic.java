package mchorse.mappet.client.gui.utils.graphics;

import mchorse.mappet.api.ui.utils.UIArea;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class TextGraphic extends Graphic
{
    public String text;
    public float anchorX;
    public float anchorY;
    public boolean shadow = true;

    public TextGraphic()
    {}

    public TextGraphic(String text, int x, int y, int w, int h, int primary, float anchorX, float anchorY)
    {
        this.pixels.set(x, y, w, h);
        this.primary = primary;
        this.text = text;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    public TextGraphic shadow(boolean shadow)
    {
        this.shadow = shadow;
        this.markChanged();

        return this;
    }

    public TextGraphic setText(String text)
    {
        this.text = text;
        this.markChanged();

        return this;
    }

    public TextGraphic setColor(int color)
    {
        this.primary = color;
        this.markChanged();

        return this;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void drawGraphic(UIArea area)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        int w = mc.textRenderer.getWidth(this.text);
        int left = area.x(this.anchorX) - (int) (w * this.anchorX);
        int top = area.y(this.anchorY) - (int) (mc.textRenderer.fontHeight * this.anchorY);

        if (this.shadow)
        {
            mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawStringWithShadow(mc.textRenderer, this.text, left, top, this.primary);
        }
        else
        {
            mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawString(mc.textRenderer, this.text, left, top, this.primary);
        }
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Text", this.text);
        tag.putFloat("AnchorX", this.anchorX);
        tag.putFloat("AnchorY", this.anchorY);
        tag.putBoolean("Shadow", this.shadow);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.text = tag.getString("Text");
        this.anchorX = tag.getFloat("AnchorX");
        this.anchorY = tag.getFloat("AnchorY");

        if (tag.contains("Shadow"))
        {
            this.shadow = tag.getBoolean("Shadow");
        }
    }
}