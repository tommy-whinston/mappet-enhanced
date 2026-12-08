package mchorse.mappet.mixins;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootTable.class)
public abstract class LootTableMixin
{
    @Inject(method = "generateLoot(Lnet/minecraft/loot/context/LootContextParameterSet;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", at = @At("RETURN"))
    private void mappet$fishingLoot(LootContextParameterSet parameters, CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir)
    {
        if (Mappet.settings == null || Mappet.settings.playerFish.isEmpty())
        {
            return;
        }

        LootTable table = (LootTable) (Object) this;

        if (table.getType() != LootContextTypes.FISHING)
        {
            return;
        }

        Entity entity = parameters.getOptional(LootContextParameters.THIS_ENTITY);

        if (!(entity instanceof FishingBobberEntity bobber))
        {
            return;
        }

        PlayerEntity owner = bobber.getPlayerOwner();

        if (!(owner instanceof ServerPlayerEntity player))
        {
            return;
        }

        ObjectArrayList<ItemStack> loot = cir.getReturnValue();

        if (loot == null || loot.isEmpty())
        {
            return;
        }

        ItemStack stack = loot.get(0);
        DataContext context = new DataContext(player)
                .set("item", Registries.ITEM.getId(stack.getItem()).toString())
                .set("count", stack.getCount());

        Mappet.settings.playerFish.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(new ObjectArrayList<>());
        }
    }
}
