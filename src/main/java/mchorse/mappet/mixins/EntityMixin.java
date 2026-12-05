package mchorse.mappet.mixins;

import mchorse.mappet.compat.EntityDataHolder;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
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
}
