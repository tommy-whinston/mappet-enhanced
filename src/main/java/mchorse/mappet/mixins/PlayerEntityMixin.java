package mchorse.mappet.mixins;

import com.mojang.datafixers.util.Either;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.CharacterHolder;
import mchorse.mappet.api.states.States;
import mchorse.mappet.compat.ClientStatesHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Unit;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "trySleep", at = @At("HEAD"), cancellable = true)
    private void mappet$trySleep(BlockPos pos, CallbackInfoReturnable<Either<PlayerEntity.SleepFailureReason, Unit>> cir)
    {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerSleep.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player)
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ());

        Mappet.settings.playerSleep.trigger(context);

        if (context.isCanceled())
        {
            cir.setReturnValue(Either.left(PlayerEntity.SleepFailureReason.OTHER_PROBLEM));
            cir.cancel();
        }
    }

    @Inject(method = "wakeUp(ZZ)V", at = @At("HEAD"), cancellable = true)
    private void mappet$wakeUp(boolean skipSleepTimer, boolean updateSleepingPlayers, CallbackInfo ci)
    {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (!(player instanceof ServerPlayerEntity) || Mappet.settings == null || Mappet.settings.playerWakeUp.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player);

        Mappet.settings.playerWakeUp.trigger(context);

        if (context.isCanceled())
        {
            ci.cancel();
        }
    }
}
