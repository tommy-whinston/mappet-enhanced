package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin
{
    @Inject(method = "onTakeOutput", at = @At("TAIL"))
    private void mappet$onTakeOutput(PlayerEntity player, ItemStack stack, CallbackInfo ci)
    {
        if (!(player instanceof ServerPlayerEntity) || stack.isEmpty() || Mappet.settings == null || Mappet.settings.playerAnvilItem.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerAnvilItem.trigger(context);
    }
}
