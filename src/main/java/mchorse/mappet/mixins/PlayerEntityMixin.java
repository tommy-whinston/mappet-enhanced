package mchorse.mappet.mixins;

import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.CharacterHolder;
import mchorse.mappet.api.states.States;
import mchorse.mappet.compat.ClientStatesHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements CharacterHolder, ClientStatesHolder
{
    @Unique private final Character mappet$character = new Character();
    @Unique private final States mappet$clientStates = new States();

    @Override public Character mappet$getCharacter() { return this.mappet$character; }
    @Override public States mappet$getClientStates() { return this.mappet$clientStates; }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void mappet$writeCharacter(NbtCompound nbt, CallbackInfo ci)
    {
        nbt.put("MappetCharacter", this.mappet$character.serializeNBT());
        nbt.put("clientstates", this.mappet$clientStates.serializeNBT());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void mappet$readCharacter(NbtCompound nbt, CallbackInfo ci)
    {
        if (nbt.contains("MappetCharacter")) this.mappet$character.deserializeNBT(nbt.getCompound("MappetCharacter"));
        if (nbt.contains("clientstates")) this.mappet$clientStates.deserializeNBT(nbt.getCompound("clientstates"));
    }
}
