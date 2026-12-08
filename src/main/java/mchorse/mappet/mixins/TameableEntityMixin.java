package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TameableEntity.class)
public abstract class TameableEntityMixin
{
    @Inject(method = "setOwner", at = @At("HEAD"), cancellable = true)
    private void mappet$setOwner(PlayerEntity player, CallbackInfo ci)
    {
        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerTameEntity.isEmpty())
        {
            return;
        }

        TameableEntity entity = (TameableEntity) (Object) this;
        DataContext context = new DataContext(player)
                .set("entity", entity.getUuidAsString())
                .set("entity_name", entity.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(entity.getType()).toString());

        Mappet.settings.playerTameEntity.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }
}
