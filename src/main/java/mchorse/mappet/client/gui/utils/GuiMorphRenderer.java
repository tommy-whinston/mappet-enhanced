package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;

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

        MorphRenderPipeline.drawEntity(this.morph.get(), this.entity, context.drawContext.getMatrices(), consumers, net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE, context.partialTicks);
        consumers.draw();
    }

    /**
     * Don't draw the grid
     */
    @Override
    protected void drawGround()
    {}
}
