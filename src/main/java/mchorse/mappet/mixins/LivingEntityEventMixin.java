package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.events.legacy.LegacyEvents.*;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityEventMixin
{
    @Unique private ItemStack[] mappet$equipmentSnapshot;
    @Unique private static final EquipmentSlot[] MAPPET_EQUIPMENT = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET,
        EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };
    private LivingEntity mappet$self()
    {
        return (LivingEntity) (Object) this;
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void mappet$attack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir)
    {
        if (mappet$self().getWorld().isClient)
        {
            return;
        }

        LivingAttackEvent event = new LivingAttackEvent(mappet$self(), source, amount);

        CommonProxy.eventHandler.onEntityAttacked(event);
        CommonProxy.scriptedItemEventHandler.onEntityAttackedWithScriptedItem(event);

        if (event.isCanceled())
        {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "applyDamage", at = @At("HEAD"), cancellable = true)
    private void mappet$damage(DamageSource source, float amount, CallbackInfo ci)
    {
        if (mappet$self().getWorld().isClient)
        {
            return;
        }

        LivingDamageEvent event = new LivingDamageEvent(mappet$self(), source, amount);

        CommonProxy.eventHandler.onEntityHurt(event);

        if (event.isCanceled())
        {
            ci.cancel();
        }
    }

    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void mappet$knockback(double strength, double x, double z, CallbackInfo ci)
    {
        if (mappet$self().getWorld().isClient)
        {
            return;
        }

        LivingKnockBackEvent event = new LivingKnockBackEvent(
            mappet$self(),
            (float) strength,
            (float) x,
            (float) z
        );

        CommonProxy.eventHandler.onLivingKnockBack(event);

        if (event.isCanceled())
        {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mappet$equipment(CallbackInfo ci)
    {
        if (mappet$self().getWorld().isClient) return;
        if (this.mappet$equipmentSnapshot == null) this.mappet$equipmentSnapshot = new ItemStack[MAPPET_EQUIPMENT.length];

        for (int i = 0; i < MAPPET_EQUIPMENT.length; i++)
        {
            EquipmentSlot slot = MAPPET_EQUIPMENT[i];
            ItemStack current = mappet$self().getEquippedStack(slot).copy();
            ItemStack previous = this.mappet$equipmentSnapshot[i];

            if (previous != null && !ItemStack.areEqual(previous, current))
            {
                LivingEquipmentChangeEvent event = new LivingEquipmentChangeEvent(mappet$self(), slot, previous, current.copy());
                CommonProxy.eventHandler.onLivingEquipmentChange(event);
                CommonProxy.scriptedItemEventHandler.onLivingEquipmentChange(event);
            }

            this.mappet$equipmentSnapshot[i] = current;
        }
    }

    @Inject(method = "setCurrentHand", at = @At("HEAD"), cancellable = true)
    private void mappet$useStartGlobal(Hand hand, CallbackInfo ci)
    {
        if (!mappet$self().getWorld().isClient && mappet$self() instanceof ServerPlayerEntity)
        {
            LivingEntityUseItemEvent.Start event = new LivingEntityUseItemEvent.Start(
                mappet$self(),
                mappet$self().getStackInHand(hand),
                0
            );

            CommonProxy.eventHandler.onPlayerUseItemStart(event);

            if (event.isCanceled())
            {
                ci.cancel();
            }
        }
    }

    @Inject(method = "setCurrentHand", at = @At("TAIL"))
    private void mappet$useStart(Hand hand, CallbackInfo ci)
    {
        if (!mappet$self().getWorld().isClient)
        {
            LivingEntityUseItemEvent.Start event = new LivingEntityUseItemEvent.Start(
                mappet$self(),
                mappet$self().getActiveItem(),
                mappet$self().getItemUseTimeLeft()
            );

            CommonProxy.scriptedItemEventHandler.onScriptedItemUseStart(event);
        }
    }

    @Inject(method = "stopUsingItem", at = @At("HEAD"), cancellable = true)
    private void mappet$useStop(CallbackInfo ci)
    {
        if (
            !mappet$self().getWorld().isClient &&
            !mappet$self().getActiveItem().isEmpty()
        )
        {
            LivingEntityUseItemEvent.Stop event = new LivingEntityUseItemEvent.Stop(
                mappet$self(),
                mappet$self().getActiveItem(),
                mappet$self().getItemUseTimeLeft()
            );

            CommonProxy.scriptedItemEventHandler.onScriptedItemUseStop(event);
            CommonProxy.eventHandler.onPlayerUseItemStop(event);

            if (event.isCanceled())
            {
                ci.cancel();
            }
        }
    }

    @Inject(method = "tickActiveItemStack", at = @At("HEAD"))
    private void mappet$useTick(CallbackInfo ci)
    {
        if (
            !mappet$self().getWorld().isClient &&
            !mappet$self().getActiveItem().isEmpty()
        )
        {
            CommonProxy.scriptedItemEventHandler.onScriptedItemUseTick(
                new LivingEntityUseItemEvent.Tick(
                    mappet$self(),
                    mappet$self().getActiveItem(),
                    mappet$self().getItemUseTimeLeft()
                )
            );
        }
    }

    @Inject(method = "consumeItem", at = @At("HEAD"), cancellable = true)
    private void mappet$useFinish(CallbackInfo ci)
    {
        if (
            !mappet$self().getWorld().isClient &&
            !mappet$self().getActiveItem().isEmpty()
        )
        {
            LivingEntityUseItemEvent.Finish event = new LivingEntityUseItemEvent.Finish(
                mappet$self(),
                mappet$self().getActiveItem().copy(),
                mappet$self().getItemUseTimeLeft()
            );

            CommonProxy.scriptedItemEventHandler.onScriptedItemUseFinish(event);
            CommonProxy.eventHandler.onPlayerUseItemFinish(event);

            if (event.isCanceled())
            {
                ci.cancel();
            }
        }
    }
}
