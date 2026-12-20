package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin
{
    @org.spongepowered.asm.mixin.Shadow
    private net.minecraft.client.world.ClientWorld world;

    @Inject(method = "processWorldEvent", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeBreakEffects(int event, BlockPos pos, int data, CallbackInfo ci)
    {
        if (event != 2001 || this.world == null) return;
        if (!(this.world.getBlockEntity(pos) instanceof TileFacade tile)) return;

        BlockState broken = Block.getStateFromRawId(data);
        BlockState facadeState = broken.getBlock() instanceof IFacadeBlock ? broken : this.world.getBlockState(pos);

        if (!(facadeState.getBlock() instanceof IFacadeBlock)) return;

        BlockState material = tile.getDominantMaterial();
        BlockSoundGroup sounds = tile.getSelectedSoundGroup();

        if (sounds == null)
        {
            sounds = material != null && !material.isAir()
                ? material.getSoundGroup() : facadeState.getSoundGroup();
        }

        if (sounds != null)
        {
            this.world.playSoundAtBlockCenter(pos, sounds.getBreakSound(),
                net.minecraft.sound.SoundCategory.BLOCKS,
                (sounds.getVolume() + 1F) / 2F,
                sounds.getPitch() * 0.8F, false);
        }

        /* Let vanilla spawn particles inside the actual hidden block shape. */
        this.world.addBlockBreakParticles(pos, facadeState);
        ci.cancel();
    }
}
