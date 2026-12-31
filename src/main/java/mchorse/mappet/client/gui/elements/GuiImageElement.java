package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Simple textured image GUI element used by {@code UIImageComponent}.
 */
@Environment(EnvType.CLIENT)
public class GuiImageElement extends GuiElement
{
    public String texture = "";
    public int textureWidth = 256;
    public int textureHeight = 256;
    public int color = 0xffffffff;

    public GuiImageElement(MinecraftClient mc)
    {
        super(mc);
    }

    @Override
    public void draw(GuiContext context)
    {
        Identifier id = Identifier.tryParse(this.texture);
        DrawContext draw = context.drawContext;

        if (id != null && draw != null && this.area.w > 0 && this.area.h > 0 && this.textureWidth > 0 && this.textureHeight > 0)
        {
            float a = ((this.color >> 24) & 0xff) / 255f;
            float r = ((this.color >> 16) & 0xff) / 255f;
            float g = ((this.color >> 8) & 0xff) / 255f;
            float b = (this.color & 0xff) / 255f;

            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(r, g, b, a);
            draw.drawTexture(id, this.area.x, this.area.y, this.area.w, this.area.h, 0f, 0f,
                this.textureWidth, this.textureHeight, this.textureWidth, this.textureHeight);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }

        super.draw(context);
    }
}
