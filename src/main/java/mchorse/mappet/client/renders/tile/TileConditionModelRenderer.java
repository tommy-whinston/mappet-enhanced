package mchorse.mappet.client.renders.tile;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.tileentity.TileEntityModelSettings;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

public class TileConditionModelRenderer implements BlockEntityRenderer<TileConditionModel>
{
    @Override
    public void render(TileConditionModel tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        if (!Blockbuster.modelBlockDisableRendering.get()) this.renderModel(tile, tickDelta, matrices, consumers, light);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.debugEnabled && (!client.options.hudHidden || Blockbuster.modelBlockRenderDebuginf1.get()))
        {
            float r = tile.entity != null && !tile.entity.morph.isEmpty() && tile.entity.morph.get().errorRendering ? 1F : 0F;
            float g = r == 1F ? 0F : 1F;
            WorldRenderer.drawBox(matrices, consumers.getBuffer(RenderLayer.getLines()), .25, .25, .25, .75, .75, .75, r, g, .5F, .8F);
        }
    }

    private void renderModel(TileConditionModel tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        if (tile.entity == null) tile.createEntity(client.world);

        LivingEntity entity = tile.entity;
        AbstractMorph morph = EntityUtils.getMorph(entity);
        if (morph == null) return;
        TileEntityModelSettings settings = tile.getSettings();

        entity.setYaw(0F); entity.prevYaw = 0F;
        entity.setPitch(0F); entity.prevPitch = 0F;
        entity.setHeadYaw(0F); entity.prevHeadYaw = 0F;
        entity.bodyYaw = 0F; entity.prevBodyYaw = 0F;
        entity.setVelocity(0, 0, 0);

        matrices.push();
        matrices.translate(.5F + settings.getX(), settings.getY(), .5F + settings.getZ());
        if (settings.getOrder() == mchorse.mclib.utils.MatrixUtils.RotationOrder.ZYX)
        {
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(settings.getRx()));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(settings.getRy()));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(settings.getRz()));
        }
        else
        {
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(settings.getRz()));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(settings.getRy()));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(settings.getRx()));
        }
        matrices.scale(settings.getSx(), settings.isUniform() ? settings.getSx() : settings.getSy(), settings.isUniform() ? settings.getSx() : settings.getSz());
        MorphRenderPipeline.drawEntity(morph, entity, matrices, consumers, light == 0 ? LightmapTextureManager.MAX_LIGHT_COORDINATE : light, tickDelta);
        matrices.pop();
    }

    @Override public boolean rendersOutsideBoundingBox(TileConditionModel tile) { return tile.isGlobal; }
}
