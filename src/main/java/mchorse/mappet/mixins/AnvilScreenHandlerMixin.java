package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin
{
    @Unique private int mappet$lastEventTick = -1;

    @Inject(method = "canTakeOutput", at = @At("HEAD"), cancellable = true)
    private void mappet$canTakeOutput(PlayerEntity player, boolean present, CallbackInfoReturnable<Boolean> cir)
    {
        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerAnvilItem.isEmpty())
        {
            return;
        }

        if (this.mappet$lastEventTick == player.age)
        {
            return;
        }

        this.mappet$lastEventTick = player.age;

        ItemStack stack = ((AnvilScreenHandler) (Object) this).getSlot(AnvilScreenHandler.OUTPUT_ID).getStack();

        if (stack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerAnvilItem.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
