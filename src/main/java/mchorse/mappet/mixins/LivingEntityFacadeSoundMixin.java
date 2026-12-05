package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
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
        if (!state.isOf(Mappet.facadeBlock)) return;
        Entity entity = (Entity) (Object) this;

        if (!(entity.getWorld().getBlockEntity(pos) instanceof TileFacade tile)) return;
        BlockState material = tile.getDominantMaterial();
        if (material.isAir()) return;

        BlockSoundGroup sounds = material.getSoundGroup();
        entity.getWorld().playSound(null, pos, sounds.getStepSound(), SoundCategory.BLOCKS,
            (sounds.getVolume() + 1F) / 2F, sounds.getPitch() * 0.8F);
        ci.cancel();
    }
}
