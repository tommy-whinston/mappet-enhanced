package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class GuiMorphRenderer extends GuiModelRenderer
{
    public Morph morph = new Morph();

    public GuiMorphRenderer(MinecraftClient mc)
    {
        super(mc);
    }

    @Override
    protected void update()
    {
        super.update();

        if (!this.morph.isEmpty())
        {
            this.morph.get().update(this.entity);
        }
    }

    @Override
    protected void drawUserModel(GuiContext context)
    {
        if (this.morph.isEmpty())
        {
            return;
        }

        GuiModelRenderer.disableRenderingFlag();

        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        MatrixStack matrices = context.drawContext.getMatrices();

        /* The viewport is positioned using global screen coordinates, so the
           matrix must not also contain the scroll viewport's own translation. */
        int shiftX = -context.globalX(0);
        int shiftY = -context.globalY(0);

        matrices.push();

        if (shiftX != 0 || shiftY != 0)
        {
            matrices.translate((float) shiftX, (float) shiftY, 0F);
        }

        try
        {
            MorphRenderPipeline.drawEntity(this.morph.get(), this.entity, matrices, consumers, net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE, context.partialTicks);
            consumers.draw();
        }
        finally
        {
            matrices.pop();
        }
    }

    /**
     * Don't draw the grid
     */
    @Override
    protected void drawGround()
    {}
}
