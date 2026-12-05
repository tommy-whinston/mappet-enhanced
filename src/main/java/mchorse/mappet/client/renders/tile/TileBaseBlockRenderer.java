package mchorse.mappet.client.renders.tile;

import mchorse.mclib.utils.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public abstract class TileBaseBlockRenderer<T extends BlockEntity> implements BlockEntityRenderer<T>
{
    protected final Color color;

    protected TileBaseBlockRenderer(Color color) { this.color = color; }

    @Override
    public void render(T tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!this.canRender(client, tile)) return;

        Color color = this.getBoxColor(tile);
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        WorldRenderer.drawBox(matrices, lines, .25, .25, .25, .75, .75, .75, color.r, color.g, color.b, color.a);
        this.renderMoreDebug(tile, tickDelta, matrices, consumers, light, overlay);
    }

    protected Color getBoxColor(T tile) { return this.color; }

    protected boolean canRender(MinecraftClient client, T tile)
    {
        return client.options.debugEnabled && !client.options.hudHidden && client.player != null && client.player.isCreative();
    }

    protected void renderMoreDebug(T tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {}
}
