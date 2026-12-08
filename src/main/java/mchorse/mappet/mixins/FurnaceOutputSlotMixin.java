package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.FurnaceOutputSlot;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FurnaceOutputSlot.class)
public abstract class FurnaceOutputSlotMixin
{
    @Inject(method = "onTakeItem", at = @At("TAIL"))
    private void mappet$onTakeItem(PlayerEntity player, ItemStack stack, CallbackInfo ci)
    {
        if (!(player instanceof ServerPlayerEntity) || stack.isEmpty() || Mappet.settings == null || Mappet.settings.playerSmeltItem.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerSmeltItem.trigger(context);
    }
}
