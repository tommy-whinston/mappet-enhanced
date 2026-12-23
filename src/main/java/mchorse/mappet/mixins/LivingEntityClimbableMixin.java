package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Makes custom blocks with the climbable option behave like ladders. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityClimbableMixin
{
    @Shadow
    private Optional<BlockPos> climbingPos;

    @Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
    private void mappet$customClimbable(CallbackInfoReturnable<Boolean> cir)
    {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.isSpectator() || self.getWorld() == null)
        {
            return;
        }

        BlockPos pos = self.getBlockPos();
        BlockState state = self.getWorld().getBlockState(pos);

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null && data.climbable)
            {
                this.climbingPos = Optional.of(pos);
                cir.setReturnValue(true);
            }
        }
    }
}
