package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin
{
    @Unique private ItemStack mappet$breakingStack;

    @Inject(method = "damage(ILnet/minecraft/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("HEAD"))
    private void mappet$beforeDamage(int amount, LivingEntity entity, Consumer<LivingEntity> breakCallback, CallbackInfo ci)
    {
        this.mappet$breakingStack = null;

        if (!(entity instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerItemBreak.isEmpty())
        {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;

        if (stack.isDamageable() && stack.getDamage() + amount >= stack.getMaxDamage())
        {
            this.mappet$breakingStack = stack.copy();
        }
    }

    @Inject(method = "damage(ILnet/minecraft/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("TAIL"))
    private void mappet$afterDamage(int amount, LivingEntity entity, Consumer<LivingEntity> breakCallback, CallbackInfo ci)
    {
        ItemStack broken = this.mappet$breakingStack;

        this.mappet$breakingStack = null;

        if (broken == null || !(entity instanceof PlayerEntity) || Mappet.settings == null || Mappet.settings.playerItemBreak.isEmpty())
        {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;

        if (stack.getCount() > 0)
        {
            return;
        }

        DataContext context = new DataContext(entity)
                .set("item", Registries.ITEM.getId(broken.getItem()).toString())
                .set("count", broken.getCount());

        Mappet.settings.playerItemBreak.trigger(context);
    }
}
