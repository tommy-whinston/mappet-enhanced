package mchorse.mappet.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.api.scripts.client.user.IScriptHud;
import mchorse.mappet.api.scripts.client.user.IScriptHudBar;
import mchorse.mappet.api.scripts.client.user.IScriptHudElement;
import mchorse.mappet.api.scripts.client.user.IScriptHudIcon;
import mchorse.mappet.api.scripts.client.user.IScriptHudImage;
import mchorse.mappet.api.scripts.client.user.IScriptHudItem;
import mchorse.mappet.api.scripts.client.user.IScriptHudText;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Runtime implementation of {@link IScriptHud}.
 */
@Environment(EnvType.CLIENT)
public class ClientHudOverlay implements IScriptHud
{
    private final String id;
    public boolean visible = true;
    public double x;
    public double y;
    public double scale = 1;
    public float anchorX;
    public float anchorY;
    public final List<Element> elements = new ArrayList<Element>();

    public ClientHudOverlay(String id)
    {
        this.id = id;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public void setVisible(boolean visible)
    {
        this.visible = visible;
    }

    @Override
    public boolean isVisible()
    {
        return this.visible;
    }

    @Override
    public void setPosition(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    @Override
    public void setScale(double scale)
    {
        this.scale = scale;
    }

    @Override
    public void setAnchor(float anchorX, float anchorY)
    {
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    @Override
    public void clear()
    {
        this.elements.clear();
    }

    @Override
    public void remove()
    {
        ClientHudManager.remove(this.id);
    }

    private <T extends Element> T add(T element)
    {
        this.elements.add(element);

        return element;
    }

    @Override
    public IScriptHudText text(String text, double x, double y, int color, float scale)
    {
        HudText element = new HudText();

        element.x = x;
        element.y = y;
        element.scale = scale;
        element.text = text == null ? "" : text;
        element.color = color;

        return this.add(element);
    }

    @Override
    public IScriptHudBar bar(double x, double y, double width, double height, double progress, int fillColor, int backgroundColor)
    {
        HudBar element = new HudBar();

        element.x = x;
        element.y = y;
        element.width = width;
        element.height = height;
        element.progress = progress;
        element.fillColor = fillColor;
        element.backgroundColor = backgroundColor;

        return this.add(element);
    }

    @Override
    public IScriptHudImage image(String texture, double x, double y, double width, double height, int color)
    {
        HudImage element = new HudImage();

        element.x = x;
        element.y = y;
        element.width = width;
        element.height = height;
        element.texture = texture;
        element.color = color;

        return this.add(element);
    }

    @Override
    public IScriptHudIcon icon(String icon, double x, double y, int color)
    {
        HudIcon element = new HudIcon();

        element.x = x;
        element.y = y;
        element.icon = icon;
        element.color = color;

        return this.add(element);
    }

    @Override
    public IScriptHudItem item(IScriptItemStack stack, double x, double y, double size)
    {
        HudItem element = new HudItem();

        element.x = x;
        element.y = y;
        element.size = size;
        element.stack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack();

        return this.add(element);
    }

    public void render(DrawContext context, float tickDelta)
    {
        if (!this.visible || this.elements.isEmpty())
        {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        double[] bounds = this.computeBounds(mc, context);

        context.getMatrices().push();
        context.getMatrices().translate(this.x - bounds[0] * this.anchorX, this.y - bounds[1] * this.anchorY, 0);
        context.getMatrices().scale((float) this.scale, (float) this.scale, 1);

        GuiDraw.bindDrawContext(context);

        for (Element element : this.elements)
        {
            if (element.visible)
            {
                element.render(context, mc);
            }
        }

        context.getMatrices().pop();
    }

    private double[] computeBounds(MinecraftClient mc, DrawContext context)
    {
        double maxX = 0;
        double maxY = 0;

        for (Element element : this.elements)
        {
            if (!element.visible)
            {
                continue;
            }

            double[] size = element.size(mc);

            maxX = Math.max(maxX, element.x + size[0] * element.scale);
            maxY = Math.max(maxY, element.y + size[1] * element.scale);
        }

        return new double[] {maxX, maxY};
    }

    public abstract static class Element implements IScriptHudElement
    {
        public double x;
        public double y;
        public boolean visible = true;
        public float scale = 1;

        @Override
        public void setPosition(double x, double y)
        {
            this.x = x;
            this.y = y;
        }

        @Override
        public void setVisible(boolean visible)
        {
            this.visible = visible;
        }

        @Override
        public void setScale(float scale)
        {
            this.scale = scale;
        }

        @Override
        public void remove()
        {
            ClientHudManager.removeElement(this);
        }

        public abstract double[] size(MinecraftClient mc);

        public void render(DrawContext context, MinecraftClient mc)
        {
            context.getMatrices().push();
            context.getMatrices().translate(this.x, this.y, 0);
            context.getMatrices().scale(this.scale, this.scale, 1);
            this.renderElement(context, mc);
            context.getMatrices().pop();
        }

        protected abstract void renderElement(DrawContext context, MinecraftClient mc);
    }

    public static class HudText extends Element implements IScriptHudText
    {
        public String text = "";
        public int color = 0xffffffff;
        public boolean shadow = true;
        public float alignX;
        public float alignY;

        @Override
        public void setText(String text)
        {
            this.text = text == null ? "" : text;
        }

        @Override
        public void setColor(int color)
        {
            this.color = color;
        }

        @Override
        public void setShadow(boolean shadow)
        {
            this.shadow = shadow;
        }

        @Override
        public void setAlign(float anchorX, float anchorY)
        {
            this.alignX = anchorX;
            this.alignY = anchorY;
        }

        @Override
        public double[] size(MinecraftClient mc)
        {
            TextRenderer font = mc.textRenderer;
            int width = font.getWidth(this.text);

            return new double[] {width, font.fontHeight};
        }

        @Override
        protected void renderElement(DrawContext context, MinecraftClient mc)
        {
            TextRenderer font = mc.textRenderer;
            int width = font.getWidth(this.text);
            int left = -(int) (width * this.alignX);
            int top = -(int) (font.fontHeight * this.alignY);

            context.drawText(font, this.text, left, top, this.color, this.shadow);
        }
    }

    public static class HudBar extends Element implements IScriptHudBar
    {
        public double width = 100;
        public double height = 8;
        public double progress;
        public int fillColor = 0xff3fa34d;
        public int backgroundColor = 0x88000000;
        public String label = "";

        @Override
        public void setProgress(double progress)
        {
            this.progress = Math.max(0, Math.min(1, progress));
        }

        @Override
        public void setColors(int fillColor, int backgroundColor)
        {
            this.fillColor = fillColor;
            this.backgroundColor = backgroundColor;
        }

        @Override
        public void setLabel(String label)
        {
            this.label = label == null ? "" : label;
        }

        @Override
        public double[] size(MinecraftClient mc)
        {
            return new double[] {this.width, this.height};
        }

        @Override
        protected void renderElement(DrawContext context, MinecraftClient mc)
        {
            int w = (int) Math.round(this.width);
            int h = (int) Math.round(this.height);

            if (w <= 0 || h <= 0)
            {
                return;
            }

            context.fill(0, 0, w, h, this.backgroundColor);

            int fill = (int) Math.round(w * Math.max(0, Math.min(1, this.progress)));

            if (fill > 0)
            {
                context.fill(0, 0, fill, h, this.fillColor);
            }

            if (!this.label.isEmpty())
            {
                TextRenderer font = mc.textRenderer;
                int tw = font.getWidth(this.label);
                int lx = (w - tw) / 2;
                int ly = (h - font.fontHeight) / 2;

                context.drawText(font, this.label, lx, ly, 0xffffffff, true);
            }
        }
    }

    public static class HudImage extends Element implements IScriptHudImage
    {
        public String texture = "";
        public int color = 0xffffffff;
        public double width = 16;
        public double height = 16;

        @Override
        public void setTexture(String texture)
        {
            this.texture = texture;
        }

        @Override
        public void setColor(int color)
        {
            this.color = color;
        }

        @Override
        public void setSize(double width, double height)
        {
            this.width = width;
            this.height = height;
        }

        @Override
        public double[] size(MinecraftClient mc)
        {
            return new double[] {this.width, this.height};
        }

        @Override
        protected void renderElement(DrawContext context, MinecraftClient mc)
        {
            Identifier id = Identifier.tryParse(this.texture);
            int w = (int) Math.round(this.width);
            int h = (int) Math.round(this.height);

            if (id == null || w <= 0 || h <= 0)
            {
                return;
            }

            float a = ((this.color >> 24) & 0xff) / 255f;
            float r = ((this.color >> 16) & 0xff) / 255f;
            float g = ((this.color >> 8) & 0xff) / 255f;
            float b = (this.color & 0xff) / 255f;

            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(r, g, b, a);
            context.drawTexture(id, 0, 0, w, h, 0f, 0f, w, h, w, h);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    }

    public static class HudIcon extends Element implements IScriptHudIcon
    {
        public String icon = "";
        public int color = 0xffffffff;

        @Override
        public void setIcon(String icon)
        {
            this.icon = icon;
        }

        @Override
        public void setColor(int color)
        {
            this.color = color;
        }

        @Override
        public double[] size(MinecraftClient mc)
        {
            return new double[] {16, 16};
        }

        @Override
        protected void renderElement(DrawContext context, MinecraftClient mc)
        {
            Icon icon = IconRegistry.icons.get(this.icon);

            if (icon == null)
            {
                icon = Icons.NONE;
            }

            GuiDraw.bindColor(this.color);
            icon.render(0, 0, 0, 0);
            GuiDraw.resetColor();
        }
    }

    public static class HudItem extends Element implements IScriptHudItem
    {
        public ItemStack stack = ItemStack.EMPTY;
        public double size = 16;

        @Override
        public void setItem(IScriptItemStack stack)
        {
            this.stack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack();
        }

        @Override
        public double[] size(MinecraftClient mc)
        {
            return new double[] {this.size, this.size};
        }

        @Override
        protected void renderElement(DrawContext context, MinecraftClient mc)
        {
            if (this.stack == null || this.stack.isEmpty())
            {
                return;
            }

            float factor = (float) (this.size / 16D);

            if (factor != 1f)
            {
                context.getMatrices().scale(factor, factor, 1);
            }

            context.drawItem(this.stack, 0, 0);
        }
    }
}
