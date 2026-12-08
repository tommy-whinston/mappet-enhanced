package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentScreenHandler.class)
public abstract class EnchantmentScreenHandlerMixin
{
    @Shadow private Inventory inventory;

    @Inject(method = "onButtonClick", at = @At("HEAD"), cancellable = true)
    private void mappet$onButtonClick(PlayerEntity player, int button, CallbackInfoReturnable<Boolean> cir)
    {
        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerEnchantItem.isEmpty())
        {
            return;
        }

        ItemStack stack = this.inventory.getStack(0);

        if (stack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerEnchantItem.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
