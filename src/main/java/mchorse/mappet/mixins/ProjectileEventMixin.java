package mchorse.mappet.mixins;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.compat.events.legacy.LegacyEvents.ProjectileImpactEvent;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ProjectileEntity.class)
public class ProjectileEventMixin
{
    @Inject(method="onCollision", at=@At("HEAD"), cancellable=true)
    private void mappet$impact(HitResult result, CallbackInfo ci)
    {
        ProjectileEntity projectile=(ProjectileEntity)(Object)this;
        if(projectile.getWorld().isClient) return;
        ProjectileImpactEvent event=new ProjectileImpactEvent(projectile,result);
        CommonProxy.eventHandler.onProjectileImpact(event);
        if(event.isCanceled()) ci.cancel();
    }
}
