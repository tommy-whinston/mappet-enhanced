package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientRenderState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Hand;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin
{
    private static void mappet$push(MatrixStack matrices, int hand)
    {
        NbtCompound arm = ClientRenderState.arm(hand);

        matrices.push();

        if (!arm.getBoolean("render"))
        {
            matrices.scale(0, 0, 0);
            return;
        }

        double x = arm.getDouble("positionX");
        double y = arm.getDouble("positionY");
        double z = arm.getDouble("positionZ");
        double angle = arm.getDouble("angle");
        float rx = (float) arm.getDouble("rotateX");
        float ry = (float) arm.getDouble("rotateY");
        float rz = (float) arm.getDouble("rotateZ");

        matrices.translate(x, y, z);

        if (angle != 0)
        {
            matrices.multiply(new Quaternionf().rotateAxis((float) Math.toRadians(angle), rx, ry, rz));
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void mappet$pushArm(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci)
    {
        mappet$push(matrices, hand == Hand.MAIN_HAND ? 0 : 1);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void mappet$popArm(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci)
    {
        matrices.pop();
    }
}
