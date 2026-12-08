package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SheepEntity.class)
public abstract class SheepEntityMixin
{
    @Inject(method = "interactMob", at = @At("HEAD"), cancellable = true)
    private void mappet$beforeInteract(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir)
    {
        SheepEntity entity = (SheepEntity) (Object) this;

        if (!(player instanceof ServerPlayerEntity) || entity.isSheared() || !player.getStackInHand(hand).isOf(Items.SHEARS) || Mappet.settings == null || Mappet.settings.playerShearEntity.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("entity", entity.getUuidAsString())
                .set("entity_name", entity.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(entity.getType()).toString())
                .set("color", entity.getColor().getName());

        Mappet.settings.playerShearEntity.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(ActionResult.FAIL);
            cir.cancel();
        }
    }
}

