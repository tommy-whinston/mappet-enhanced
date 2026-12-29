package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.events.legacy.LegacyEvents.ItemTossEvent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerDropEventMixin
{
    @Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;", at = @At("RETURN"))
    private void mappet$toss(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir)
    {
        PlayerEntity player = (PlayerEntity) (Object) this;
        ItemEntity item = cir.getReturnValue();

        if (!player.getWorld().isClient && item != null)
        {
            ItemTossEvent event = new ItemTossEvent(player, item);

            CommonProxy.eventHandler.onPlayerToss(event);
            CommonProxy.scriptedItemEventHandler.onPlayerTossScriptedItem(event);

            if (event.isCanceled())
            {
                ItemStack dropped = item.getStack().copy();

                item.discard();
                player.getInventory().offerOrDrop(dropped);
            }
            else if (item.getStack().getItem() instanceof mchorse.mappet.items.ItemCustom custom)
            {
                mchorse.mappet.api.items.CustomItemData data = custom.getData();

                if (data != null && !data.triggerDropped.isEmpty())
                {
                    ItemStack dropped = item.getStack();
                    mchorse.mappet.api.utils.DataContext context =
                        mchorse.mappet.api.items.CustomItemEvents.context(data, dropped, player.getWorld(),
                            player, null, item.getBlockPos(), null, null, null);
                    context.set("count", dropped.getCount());
                    mchorse.mappet.api.items.CustomItemEvents.fire(data.triggerDropped, context);
                }
            }
        }
    }
}
