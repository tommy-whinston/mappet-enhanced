package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFacadeFallSoundMixin
{
    @Inject(method = "playBlockFallSound", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeFallSound(CallbackInfo ci)
    {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.isSilent()) return;

        BlockPos pos = new BlockPos(MathHelper.floor(entity.getX()),
            MathHelper.floor(entity.getY() - 0.2D), MathHelper.floor(entity.getZ()));
        BlockState state = entity.getWorld().getBlockState(pos);

        if (!(state.getBlock() instanceof IFacadeBlock)) return;
        if (!(entity.getWorld().getBlockEntity(pos) instanceof TileFacade tile)) return;

        BlockSoundGroup sounds = tile.getSelectedSoundGroup();

        if (sounds == null)
        {
            BlockState material = tile.getSoundMaterial(Direction.UP);

            if (material == null) return;

            sounds = material.getSoundGroup();
        }

        entity.playSound(sounds.getFallSound(), sounds.getVolume() * 0.5F, sounds.getPitch() * 0.75F);
        ci.cancel();
    }
}
