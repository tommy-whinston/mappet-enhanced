package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.renders.tile.FacadeItemRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds custom-texture faces to facade item icons. */
@Mixin(ItemRenderer.class)
public class FacadeItemRendererMixin
{
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void mappet$renderFacadeCustomTextures(ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
        MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay, BakedModel model, CallbackInfo ci)
    {
        if (stack.isOf(Mappet.facadeBlock.asItem()))
        {
            FacadeItemRenderer.render(stack, mode, leftHanded, matrices, consumers, light, overlay, model);
        }
    }
}
