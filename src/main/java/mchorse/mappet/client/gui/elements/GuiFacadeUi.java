package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icon;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/** Small drawing helpers shared by the texture block editor widgets. */
public final class GuiFacadeUi
{
    private GuiFacadeUi() {}

    public static String trim(TextRenderer font, String text, int maxWidth, float scale)
    {
        if (text == null || text.isEmpty() || maxWidth <= 0)
        {
            return "";
        }

        if (font.getWidth(text) * scale <= maxWidth)
        {
            return text;
        }

        String ellipsis = "…";
        float ellipsisWidth = font.getWidth(ellipsis) * scale;

        if (ellipsisWidth > maxWidth)
        {
            return "";
        }

        int end = text.length();

        while (end > 0 && font.getWidth(text.substring(0, end)) * scale + ellipsisWidth > maxWidth)
        {
            end--;
        }

        return text.substring(0, end) + ellipsis;
    }

    public static void drawText(GuiContext context, TextRenderer font, String text, float x, float y,
        int color, boolean shadow, float scale)
    {
        if (text == null || text.isEmpty())
        {
            return;
        }

        MatrixStack matrices = context.drawContext.getMatrices();

        matrices.push();
        matrices.translate(x, y, 0F);
        matrices.scale(scale, scale, 1F);
        context.drawContext.drawText(font, text, 0, 0, color, shadow);
        matrices.pop();
    }

    public static void drawIcon(GuiContext context, Icon icon, float centerX, float centerY, float scale, int color)
    {
        if (icon == null)
        {
            return;
        }

        MatrixStack matrices = context.drawContext.getMatrices();

        matrices.push();
        matrices.translate(centerX, centerY, 0F);
        matrices.scale(scale, scale, 1F);
        GuiDraw.bindColor(color);
        icon.render(0, 0, 0.5F, 0.5F);
        GuiDraw.resetColor();
        matrices.pop();
    }

    public static void border(DrawContext context, int x, int y, int width, int height, int thickness, int color)
    {
        if (width <= 0 || height <= 0 || thickness <= 0 || (color >>> 24) == 0)
        {
            return;
        }

        context.fill(x, y, x + width, y + thickness, color);
        context.fill(x, y + height - thickness, x + width, y + height, color);
        context.fill(x, y, x + thickness, y + height, color);
        context.fill(x + width - thickness, y, x + width, y + height, color);
    }

    /** Draws a filled quad from four screen-space points (top-left, top-right, bottom-right, bottom-left). */
    public static void colorQuad(GuiContext context, float[] points, int argb)
    {
        if ((argb >>> 24) == 0 || points == null || points.length < 8)
        {
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);


        Matrix4f matrix = context.drawContext.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();

        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float alpha = ((argb >>> 24) & 0xFF) / 255F;
        float red = ((argb >> 16) & 0xFF) / 255F;
        float green = ((argb >> 8) & 0xFF) / 255F;
        float blue = (argb & 0xFF) / 255F;

        for (int i = 0; i < 4; i++)
        {
            buffer.vertex(matrix, points[i * 2], points[i * 2 + 1], 0F)
                .color(red, green, blue, alpha).next();
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
    }

    /** Draws a textured quad from four screen-space points and their UV coordinates. */
    public static void texturedQuad(GuiContext context, float[] points, float[] uvs, net.minecraft.util.Identifier texture,
        float red, float green, float blue, float alpha)
    {
        if (texture == null || points == null || points.length < 8)
        {
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorTexProgram);
        RenderSystem.setShaderTexture(0, texture);

        Matrix4f matrix = context.drawContext.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();

        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE);

        for (int i = 0; i < 4; i++)
        {
            buffer.vertex(matrix, points[i * 2], points[i * 2 + 1], 0F)
                .color(red, green, blue, alpha)
                .texture(uvs[i * 2], uvs[i * 2 + 1])
                .next();
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
    }

    public static void line(GuiContext context, float x1, float y1, float x2, float y2, float thickness, int argb)
    {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        if (length < 1.0E-4F)
        {
            return;
        }

        float nx = -dy / length * thickness * 0.5F;
        float ny = dx / length * thickness * 0.5F;

        colorQuad(context, new float[] {
            x1 + nx, y1 + ny,
            x2 + nx, y2 + ny,
            x2 - nx, y2 - ny,
            x1 - nx, y1 - ny
        }, argb);
    }
}
