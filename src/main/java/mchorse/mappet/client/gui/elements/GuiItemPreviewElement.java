package mchorse.mappet.client.gui.elements;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

import java.util.function.Supplier;

/** Large preview of an item stack rendered with its actual model. */
public class GuiItemPreviewElement extends GuiElement
{
    private final Supplier<ItemStack> stack;

    public GuiItemPreviewElement(MinecraftClient mc, Supplier<ItemStack> stack)
    {
        super(mc);

        this.stack = stack;
    }

    @Override
    public void draw(GuiContext context)
    {
        int x = this.area.x;
        int y = this.area.y;
        int w = this.area.w;
        int h = this.area.h;

        if (w <= 0 || h <= 0)
        {
            return;
        }

        GuiDraw.drawRect(x, y, x + w, y + h, 0xFF0B0F14);
        GuiDraw.drawRect(x, y, x + w, y + 1, 0xFF262C34);
        GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF262C34);
        GuiDraw.drawRect(x, y, x + 1, y + h, 0xFF262C34);
        GuiDraw.drawRect(x + w - 1, y, x + w, y + h, 0xFF262C34);

        ItemStack stack = this.stack.get();

        if (stack == null || stack.isEmpty())
        {
            String empty = "Нет предмета";
            context.drawContext.drawTextWithShadow(this.font, empty,
                x + (w - this.font.getWidth(empty)) / 2, y + h / 2 - 4, 0xFF777777);
            return;
        }

        float scale = Math.min((w - 28) / 16F, (h - 28) / 16F);

        if (scale <= 0F)
        {
            return;
        }

        scale = Math.min(scale, 5.0F);

        MatrixStack matrices = context.drawContext.getMatrices();
        float cx = x + w / 2F;
        float cy = y + h / 2F;

        matrices.push();
        matrices.translate(cx, cy, 0F);
        matrices.scale(scale, scale, 1F);
        context.drawContext.drawItem(stack, -8, -8);
        matrices.pop();

        /* The item render layer enables depth testing and writes z=150 depth,
           which would punch through all later McLib GuiDraw rectangles
           (overlays, backgrounds). Flush the item and clear the depth buffer
           so the preview stays under every following GUI element. */
        context.drawContext.draw();
        GuiDraw.clearDepth();
    }
}
