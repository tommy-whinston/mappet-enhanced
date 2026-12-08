package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingResultSlot.class)
public abstract class CraftingResultSlotMixin
{
    @Shadow private PlayerEntity player;

    @Inject(method = "takeStack", at = @At("HEAD"), cancellable = true)
    private void mappet$takeStack(int amount, CallbackInfoReturnable<ItemStack> cir)
    {
        if (!(this.player instanceof ServerPlayerEntity) || this.player.getWorld().isClient || Mappet.settings == null || Mappet.settings.playerCraftItem.isEmpty())
        {
            return;
        }

        ItemStack stack = ((CraftingResultSlot) (Object) this).getStack();

        if (stack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(this.player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerCraftItem.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(ItemStack.EMPTY);
            cir.cancel();
        }
    }
}
