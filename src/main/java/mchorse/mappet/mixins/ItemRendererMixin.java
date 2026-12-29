package mchorse.mappet.mixins;

import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Picks a custom item model from the first matching item state definition. */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin
{
    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void mappet$customItemModel(ItemStack stack, World world, LivingEntity entity, int seed,
        CallbackInfoReturnable<BakedModel> cir)
    {
        if (stack == null || !(stack.getItem() instanceof ItemCustom item))
        {
            return;
        }

        CustomItemData data = item.getData();

        if (data == null || data.stateDefinitions.isEmpty())
        {
            return;
        }

        int index = item.resolveStateIndex(stack, world, entity);

        if (index < 0)
        {
            return;
        }

        ModelIdentifier modelId = new ModelIdentifier(
            mchorse.mappet.api.blocks.CustomContentHelper.customItemStateIdentifier(item.getRegistryId(), index),
            "inventory");
        BakedModel model = MinecraftClient.getInstance().getItemRenderer().getModels().getModelManager().getModel(modelId);

        if (model != null)
        {
            cir.setReturnValue(model);
        }
    }
}
