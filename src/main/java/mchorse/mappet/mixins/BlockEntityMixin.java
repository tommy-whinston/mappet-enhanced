package mchorse.mappet.mixins;

import mchorse.mappet.compat.BlockEntityData;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin
{
    @Inject(method = "writeNbt", at = @At("RETURN"))
    private void mappet$writeData(NbtCompound nbt, CallbackInfo ci)
    {
        NbtCompound data = BlockEntityData.get((BlockEntity) (Object) this);
        if (!data.isEmpty()) nbt.put("MappetData", data.copy());
    }

    @Inject(method = "readNbt", at = @At("RETURN"))
    private void mappet$readData(NbtCompound nbt, CallbackInfo ci)
    {
        NbtCompound data = BlockEntityData.get((BlockEntity) (Object) this);
        for (String key : new java.util.HashSet<>(data.getKeys()))
        {
            data.remove(key);
        }
        if (nbt.contains("MappetData")) data.copyFrom(nbt.getCompound("MappetData"));
    }
}
