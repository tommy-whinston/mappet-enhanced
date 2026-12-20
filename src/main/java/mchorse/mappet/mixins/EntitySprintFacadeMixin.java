package mchorse.mappet.mixins;

import mchorse.mappet.client.renders.block.FacadeParticleContext;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers the landing facade block while sprint particles are spawned. */
@Mixin(Entity.class)
public abstract class EntitySprintFacadeMixin
{
    @Inject(method = "spawnSprintingParticles", at = @At("HEAD"))
    private void mappet$beginSprintParticles(CallbackInfo ci)
    {
        FacadeParticleContext.setSprintLanding(((Entity) (Object) this).getLandingPos());
    }

    @Inject(method = "spawnSprintingParticles", at = @At("RETURN"))
    private void mappet$endSprintParticles(CallbackInfo ci)
    {
        FacadeParticleContext.clearSprintLanding();
    }
}
