package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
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

    public int regionX;
    public int regionY;
    public int regionWidth;
    public int regionHeight;
    public boolean keepAspect;
    public boolean tile;

    public Integer background;
    public Integer hoverBackground;
    public Integer disabledBackground;
    public Integer borderColor;
    public Integer hoverBorderColor;
    public Integer disabledBorderColor;
    public int borderThickness = 1;

    public GuiImageElement(MinecraftClient mc)
    {
        super(mc);
    }

    /**
     * Set the texture region (sprite) drawn from the source texture.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).region(0, 0, 16, 16);
     * }</pre>
     *
     * @param x horizontal offset in texture pixels
     * @param y vertical offset in texture pixels
     * @param width region width, or 0 to use the whole texture
     * @param height region height, or 0 to use the whole texture
     * @return this element
     */
    public GuiImageElement region(int x, int y, int width, int height)
    {
        this.regionX = Math.max(0, x);
        this.regionY = Math.max(0, y);
        this.regionWidth = Math.max(0, width);
        this.regionHeight = Math.max(0, height);

        return this;
    }

    /**
     * Enable or disable preserving the texture aspect ratio when fitting the
     * image into the element frame.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).keepAspect(true);
     * }</pre>
     *
     * @param keepAspect {@code true} to preserve aspect ratio
     * @return this element
     */
    public GuiImageElement keepAspect(boolean keepAspect)
    {
        this.keepAspect = keepAspect;

        return this;
    }

    /**
     * Enable or disable tiling of the texture across the element frame.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).tile(true);
     * }</pre>
     *
     * @param tile {@code true} to tile the texture
     * @return this element
     */
    public GuiImageElement tile(boolean tile)
    {
        this.tile = tile;

        return this;
    }

    /**
     * Set the ARGB background color drawn behind the image.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).background(0xff202020);
     * }</pre>
     *
     * @param color ARGB background color
     * @return this element
     */
    public GuiImageElement background(int color)
    {
        this.background = color;

        return this;
    }

    /**
     * Set the border color drawn around the element frame.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).borderColor(0xffffffff);
     * }</pre>
     *
     * @param color RGB or ARGB border color
     * @return this element
     */
    public GuiImageElement borderColor(int color)
    {
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels.
     *
     * <pre>{@code
     * GuiImageElement element = new GuiImageElement(mc).borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this element
     */
    public GuiImageElement borderThickness(int thickness)
    {
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;
        boolean disabled = !this.isEnabled();
        boolean hovered = this.area.isInside(context);

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                disabled, hovered);

            if (bg != null)
            {
                draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), normalizeColor(bg));
            }
        }

        Identifier id = Identifier.tryParse(this.texture);

        if (id != null && draw != null && this.area.w > 0 && this.area.h > 0 && this.textureWidth > 0 && this.textureHeight > 0)
        {
            boolean hasRegion = this.regionWidth > 0 && this.regionHeight > 0;
            int srcX = hasRegion ? this.regionX : 0;
            int srcY = hasRegion ? this.regionY : 0;
            int srcW = hasRegion ? this.regionWidth : this.textureWidth;
            int srcH = hasRegion ? this.regionHeight : this.textureHeight;

            float a = ((this.color >> 24) & 0xff) / 255f;
            float r = ((this.color >> 16) & 0xff) / 255f;
            float g = ((this.color >> 8) & 0xff) / 255f;
            float b = (this.color & 0xff) / 255f;

            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(r, g, b, a);

            try
            {
                if (this.tile)
                {
                    GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);

                    try
                    {
                        for (int tileY = this.area.y; tileY < this.area.ey(); tileY += srcH)
                        {
                            for (int tileX = this.area.x; tileX < this.area.ex(); tileX += srcW)
                            {
                                draw.drawTexture(id, tileX, tileY, srcW, srcH, (float) srcX, (float) srcY,
                                    srcW, srcH, this.textureWidth, this.textureHeight);
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }
                else
                {
                    int dstX = this.area.x;
                    int dstY = this.area.y;
                    int dstW = this.area.w;
                    int dstH = this.area.h;

                    if (this.keepAspect)
                    {
                        float srcAspect = (float) srcW / (float) srcH;
                        float dstAspect = (float) this.area.w / (float) this.area.h;

                        if (dstAspect > srcAspect)
                        {
                            dstH = this.area.h;
                            dstW = Math.max(1, Math.round(this.area.h * srcAspect));
                        }
                        else
                        {
                            dstW = this.area.w;
                            dstH = Math.max(1, Math.round(this.area.w / srcAspect));
                        }

                        dstX = this.area.x + (this.area.w - dstW) / 2;
                        dstY = this.area.y + (this.area.h - dstH) / 2;
                    }

                    draw.drawTexture(id, dstX, dstY, dstW, dstH, (float) srcX, (float) srcY,
                        srcW, srcH, this.textureWidth, this.textureHeight);
                }
            }
            finally
            {
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            }
        }

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor,
                disabled, hovered);

            if (border != null)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, this.borderThickness));
            }
        }

        super.draw(context);
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
