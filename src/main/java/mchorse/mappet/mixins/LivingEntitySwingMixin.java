package mchorse.mappet.mixins;

import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.CustomItemEvents;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires the custom item "when entity swings item" trigger on the server. */
@Mixin(LivingEntity.class)
public abstract class LivingEntitySwingMixin
{
    @Unique
    private int mappet$lastSwingAge = -1;
    @Unique
    private Hand mappet$lastSwingHand;

    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;Z)V", at = @At("HEAD"))
    private void mappet$onSwingHand(Hand hand, boolean fromServerPlayer, CallbackInfo ci)
    {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!(entity.getWorld() instanceof ServerWorld))
        {
            return;
        }

        if (this.mappet$lastSwingAge == entity.age && this.mappet$lastSwingHand == hand)
        {
            return;
        }

        this.mappet$lastSwingAge = entity.age;
        this.mappet$lastSwingHand = hand;

        ItemStack stack = entity.getStackInHand(hand);

        if (!(stack.getItem() instanceof ItemCustom custom))
        {
            return;
        }

        CustomItemData data = custom.getData();

        if (data == null || data.triggerSwing.isEmpty())
        {
            return;
        }

        DataContext context = CustomItemEvents.context(data, stack, entity.getWorld(), entity, null,
            entity.getBlockPos(), hand, null, null);
        CustomItemEvents.fire(data.triggerSwing, context);
    }
}
