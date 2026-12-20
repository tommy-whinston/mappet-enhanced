package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class LivingEntityFacadeSoundMixin
{
    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeStepSound(BlockPos pos, BlockState state, CallbackInfo ci)
    {
        if (!(state.getBlock() instanceof IFacadeBlock)) return;
        Entity entity = (Entity) (Object) this;

        if (!(entity.getWorld().getBlockEntity(pos) instanceof TileFacade tile)) return;

        BlockState material = tile.getMaterial(Direction.UP);

        if (material == null || material.isAir())
        {
            material = tile.getDominantMaterial();
        }

        if (material == null || material.isAir()) return;

        BlockSoundGroup sounds = material.getSoundGroup();

        /* Same gain and pitch as vanilla Entity.playStepSound(). */
        entity.playSound(sounds.getStepSound(), sounds.getVolume() * 0.15F, sounds.getPitch());
        ci.cancel();
    }
}
