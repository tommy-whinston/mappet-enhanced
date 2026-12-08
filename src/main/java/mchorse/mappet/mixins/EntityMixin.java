package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.EntityDataHolder;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityDataHolder
{
    @Unique private final NbtCompound mappet$persistentData = new NbtCompound();
    @Override public NbtCompound mappet$getPersistentData() { return this.mappet$persistentData; }

    @Inject(method = "writeNbt", at = @At("RETURN"))
    private void mappet$writePersistentData(NbtCompound nbt, CallbackInfoReturnable<NbtCompound> cir)
    {
        if (!this.mappet$persistentData.isEmpty()) nbt.put("MappetEntityData", this.mappet$persistentData.copy());
    }

    @Inject(method = "readNbt", at = @At("TAIL"))
    private void mappet$readPersistentData(NbtCompound nbt, CallbackInfo ci)
    {
        if (nbt.contains("MappetEntityData")) this.mappet$persistentData.copyFrom(nbt.getCompound("MappetEntityData"));
    }

    @Inject(method = "startRiding(Lnet/minecraft/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
    private void mappet$onStartRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir)
    {
        Entity entity = (Entity) (Object) this;

        if (entity.getWorld().isClient || Mappet.settings == null)
        {
            return;
        }

        DataContext context = new DataContext(entity, vehicle)
                .set("entity", vehicle.getUuidAsString())
                .set("entity_name", vehicle.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());

        if (entity instanceof ServerPlayerEntity)
        {
            if (Mappet.settings.playerRideEntity.isEmpty())
            {
                return;
            }

            context.set("riding", 1);
            Mappet.settings.playerRideEntity.trigger(context);

            if (context.isCanceled())
            {
                cir.setReturnValue(false);
                cir.cancel();
            }
        }
        else if (!Mappet.settings.entityMount.isEmpty())
        {
            Mappet.settings.entityMount.trigger(context);

            if (context.isCanceled())
            {
                cir.setReturnValue(false);
                cir.cancel();
            }
        }
    }

    @Inject(method = "stopRiding", at = @At("HEAD"), cancellable = true)
    private void mappet$onStopRiding(CallbackInfo ci)
    {
        Entity entity = (Entity) (Object) this;
        Entity vehicle = entity.getVehicle();

        if (entity.getWorld().isClient || vehicle == null || Mappet.settings == null)
        {
            return;
        }

        DataContext context = new DataContext(entity, vehicle)
                .set("entity", vehicle.getUuidAsString())
                .set("entity_name", vehicle.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());

        if (entity instanceof ServerPlayerEntity)
        {
            if (Mappet.settings.playerRideEntity.isEmpty())
            {
                return;
            }

            context.set("riding", 0);
            Mappet.settings.playerRideEntity.trigger(context);

            if (context.isCanceled())
            {
                ci.cancel();
            }
        }
        else if (!Mappet.settings.entityDismount.isEmpty())
        {
            Mappet.settings.entityDismount.trigger(context);

            if (context.isCanceled())
            {
                ci.cancel();
            }
        }
    }
}
