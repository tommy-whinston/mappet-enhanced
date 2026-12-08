package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.events.legacy.LegacyEvents.LivingDeathEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@code player_death} before the player death is processed, so that
 * {@code c.cancel()} can keep the player alive.
 */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityDeathMixin
{
    @Inject(method = "onDeath", at = @At("HEAD"), cancellable = true)
    private void mappet$onDeath(DamageSource source, CallbackInfo ci)
    {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

        if (player.isRemoved() || player.getWorld().isClient || Mappet.settings == null || Mappet.settings.playerDeath.isEmpty())
        {
            return;
        }

        Entity attacker = source.getAttacker();
        DataContext context = new DataContext(player, attacker)
                .set("damageType", source.getName());

        if (attacker != null)
        {
            context.getValues().put("killer", ScriptEntity.create(attacker));
        }

        if (attacker instanceof ProjectileEntity projectile && projectile.getOwner() != null)
        {
            context.getValues().put("thrower", ScriptEntity.create(projectile.getOwner()));
        }

        CommonProxy.eventHandler.trigger(new LivingDeathEvent(player, source), Mappet.settings.playerDeath, context);

        if (context.isCanceled())
        {
            if (player.getHealth() <= 0)
            {
                player.setHealth(1.0F);
            }

            ci.cancel();
        }
    }
}
