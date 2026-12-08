package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnimalEntity.class)
public abstract class AnimalEntityMixin
{
    @Inject(method = "breed(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/passive/AnimalEntity;Lnet/minecraft/entity/passive/PassiveEntity;)V", at = @At("HEAD"), cancellable = true)
    private void mappet$breed(ServerWorld world, AnimalEntity other, PassiveEntity child, CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.playerBreedEntity.isEmpty())
        {
            return;
        }

        AnimalEntity self = (AnimalEntity) (Object) this;
        ServerPlayerEntity player = self.getLovingPlayer();

        if (player == null)
        {
            player = other.getLovingPlayer();
        }

        if (player == null)
        {
            return;
        }

        DataContext context = new DataContext(player, other);

        context.getValues().put("baby", ScriptEntity.create(child));

        Mappet.settings.playerBreedEntity.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }
}
