package mchorse.mappet.client.renders.entity;

import mchorse.mappet.entities.EntityNpc;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Renders an NPC entirely through Metamorph's 1.20 render pipeline. */
public class RenderNpc extends EntityRenderer<EntityNpc>
{
    private static final Identifier EMPTY = new Identifier("mappet", "textures/entity/npc.png");

    public RenderNpc(EntityRendererFactory.Context context)
    {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(EntityNpc entity, float yaw, float tickDelta, MatrixStack matrices,
        VertexConsumerProvider consumers, int light)
    {
        this.shadowRadius = entity.getState().shadowSize.get();

        float headYaw = entity.getHeadYaw();
        float previousHeadYaw = entity.prevHeadYaw;
        float bodyYaw = entity.bodyYaw;
        float previousBodyYaw = entity.prevBodyYaw;

        entity.setHeadYaw(entity.smoothYawHead);
        entity.prevHeadYaw = entity.prevSmoothYawHead;
        entity.bodyYaw = entity.smoothBodyYawHead;
        entity.prevBodyYaw = entity.prevSmoothBodyYawHead;

        MorphRenderPipeline.drawEntity(entity.getMorph(), entity, matrices, consumers, light, tickDelta);

        entity.setHeadYaw(headYaw);
        entity.prevHeadYaw = previousHeadYaw;
        entity.bodyYaw = bodyYaw;
        entity.prevBodyYaw = previousBodyYaw;
        super.render(entity, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(EntityNpc entity)
    {
        return EMPTY;
    }
}
