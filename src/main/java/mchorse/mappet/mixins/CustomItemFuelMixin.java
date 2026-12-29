package mchorse.mappet.mixins;

import mchorse.mappet.items.ItemCustom;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Live fuel time and fuel condition for custom items. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class CustomItemFuelMixin
{
    @Inject(method = "getFuelTime", at = @At("HEAD"), cancellable = true)
    private void mappet$customFuelTime(ItemStack stack, CallbackInfoReturnable<Integer> cir)
    {
        if (stack != null && stack.getItem() instanceof ItemCustom item)
        {
            cir.setReturnValue(item.getFuelBurnTime(stack));
        }
    }

    @Inject(method = "canUseAsFuel", at = @At("HEAD"), cancellable = true)
    private static void mappet$customCanUseAsFuel(ItemStack stack, CallbackInfoReturnable<Boolean> cir)
    {
        if (stack != null && stack.getItem() instanceof ItemCustom item)
        {
            cir.setReturnValue(item.getFuelBurnTime(stack) > 0);
        }
    }
}
