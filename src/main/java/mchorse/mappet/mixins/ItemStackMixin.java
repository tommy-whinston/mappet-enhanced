package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin
{
    @Inject(method = "isIn(Lnet/minecraft/registry/tag/TagKey;)Z", at = @At("HEAD"), cancellable = true)
    private void mappet$customItemTags(TagKey<Item> tag, CallbackInfoReturnable<Boolean> cir)
    {
        ItemStack stack = (ItemStack) (Object) this;

        if (mchorse.mappet.api.blocks.CustomContentTags.itemHasTag(stack, tag))
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "damage(ILnet/minecraft/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private void mappet$beforeDamage(int amount, LivingEntity entity, Consumer<LivingEntity> breakCallback, CallbackInfo ci)
    {
        if (!(entity instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerItemBreak.isEmpty())
        {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;

        if (!stack.isDamageable() || stack.getDamage() + amount < stack.getMaxDamage())
        {
            return;
        }

        DataContext context = new DataContext(entity)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerItemBreak.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }
}
