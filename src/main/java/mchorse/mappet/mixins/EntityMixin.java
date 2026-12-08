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

    @Inject(method = "startRiding(Lnet/minecraft/entity/Entity;Z)Z", at = @At("RETURN"))
    private void mappet$onStartRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir)
    {
        if (!cir.getReturnValueZ() || Mappet.settings == null || Mappet.settings.entityMount.isEmpty())
        {
            return;
        }

        Entity entity = (Entity) (Object) this;

        if (entity.getWorld().isClient || entity instanceof ServerPlayerEntity)
        {
            return;
        }

        DataContext context = new DataContext(entity, vehicle)
                .set("entity", vehicle.getUuidAsString())
                .set("entity_name", vehicle.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());

        Mappet.settings.entityMount.trigger(context);
    }

    @Inject(method = "stopRiding", at = @At("HEAD"))
    private void mappet$onStopRiding(CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.entityDismount.isEmpty())
        {
            return;
        }

        Entity entity = (Entity) (Object) this;
        Entity vehicle = entity.getVehicle();

        if (entity.getWorld().isClient || entity instanceof ServerPlayerEntity || vehicle == null)
        {
            return;
        }

        DataContext context = new DataContext(entity, vehicle)
                .set("entity", vehicle.getUuidAsString())
                .set("entity_name", vehicle.getName().getString())
                .set("entity_type", Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());

        Mappet.settings.entityDismount.trigger(context);
    }
}
