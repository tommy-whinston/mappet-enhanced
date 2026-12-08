package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.events.legacy.LegacyEvents.BlockEvent;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemEventMixin
{
    @Shadow
    public abstract ItemPlacementContext getPlacementContext(ItemPlacementContext context);

    @Shadow
    protected abstract BlockState getPlacementState(ItemPlacementContext context);

    @Shadow
    protected abstract boolean canPlace(ItemPlacementContext context, BlockState state);

    @Inject(method="place", at=@At("HEAD"), cancellable=true)
    private void mappet$beforePlace(ItemPlacementContext originalContext, CallbackInfoReturnable<ActionResult> cir)
    {
        if (originalContext.getWorld().isClient || originalContext.getPlayer() == null || !originalContext.canPlace()) return;

        ItemPlacementContext context = this.getPlacementContext(originalContext);
        if (context == null) return;

        BlockState state = this.getPlacementState(context);
        if (state == null || !this.canPlace(context, state)) return;

        BlockEvent.PlaceEvent event = new BlockEvent.PlaceEvent(context.getWorld(), context.getBlockPos(), state, context.getPlayer());
        CommonProxy.eventHandler.onPlayerPlaceBlock(event);
        CommonProxy.scriptedItemEventHandler.onPlayerWithScriptedItemPlaceBlock(event);

        if (event.isCanceled())
        {
            /* The client already predicted the placement and decremented its
             * held stack. The server did not place the block, so resync the
             * current screen handler to restore the predicted item count. */
            if (context.getPlayer() instanceof ServerPlayerEntity serverPlayer)
            {
                serverPlayer.currentScreenHandler.syncState();
            }

            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
