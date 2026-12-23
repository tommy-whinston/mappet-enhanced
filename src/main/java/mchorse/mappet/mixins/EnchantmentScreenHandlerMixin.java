package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(EnchantmentScreenHandler.class)
public abstract class EnchantmentScreenHandlerMixin
{
    @Shadow private Inventory inventory;
    @Shadow private ScreenHandlerContext context;

    @Redirect(method = "method_17411", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/enchantment/EnchantmentHelper;calculateRequiredExperienceLevel(Lnet/minecraft/util/math/random/Random;IILnet/minecraft/item/ItemStack;)I"))
    private int mappet$enchantmentBonus(Random random, int power, int slot, ItemStack stack)
    {
        Optional<Integer> extra = this.context.get(CustomContentHelper::enchantmentBonus);
        int bonus = extra == null ? 0 : extra.orElse(0);

        return EnchantmentHelper.calculateRequiredExperienceLevel(random, power + bonus, slot, stack);
    }

    @Inject(method = "onButtonClick", at = @At("HEAD"), cancellable = true)
    private void mappet$onButtonClick(PlayerEntity player, int button, CallbackInfoReturnable<Boolean> cir)
    {
        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerEnchantItem.isEmpty())
        {
            return;
        }

        ItemStack stack = this.inventory.getStack(0);

        if (stack.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerEnchantItem.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
