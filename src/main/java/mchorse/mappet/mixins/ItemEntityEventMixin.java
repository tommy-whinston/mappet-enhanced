package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.EntityData;
import mchorse.mappet.compat.events.legacy.LegacyEvents.ItemEntityPickupEvent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public class ItemEntityEventMixin
{
    /** Preserve Forge ItemEntity's configurable lifespan used by the script API. */
    @ModifyConstant(
        method = "tick",
        constant = @Constant(intValue = 6000),
        require = 0
    )
    private int mappet$customLifespan(int vanillaLifespan)
    {
        ItemEntity self = (ItemEntity) (Object) this;

        return EntityData.get(self).contains("Lifespan")
            ? Math.max(0, EntityData.get(self).getInt("Lifespan"))
            : vanillaLifespan;
    }

    @Inject(
        method = "onPlayerCollision",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mappet$pickup(PlayerEntity player, CallbackInfo ci)
    {
        if (player.getWorld().isClient)
        {
            return;
        }

        ItemEntity self = (ItemEntity) (Object) this;
        if (self.getStack().isEmpty() || mappet$pickupDelay(self) > 0 ||
            (player.getInventory().getEmptySlot() < 0 &&
             player.getInventory().getOccupiedSlotWithRoomForStack(self.getStack()) < 0))
        {
            return;
        }

        ItemEntityPickupEvent event =
            new ItemEntityPickupEvent(player, self);

        CommonProxy.eventHandler.onPlayerPickUp(event);
        CommonProxy.scriptedItemEventHandler.onFirstItemPickup(event);
        CommonProxy.scriptedItemEventHandler.onPlayerPickUpScriptedItem(event);

        if (event.isCanceled())
        {
            ci.cancel();
        }
    }

    @Unique
    private static int mappet$pickupDelay(ItemEntity entity)
    {
        net.minecraft.nbt.NbtCompound tag = new net.minecraft.nbt.NbtCompound();
        entity.writeNbt(tag);
        return tag.getShort("PickupDelay");
    }
}
