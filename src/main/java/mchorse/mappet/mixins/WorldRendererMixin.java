package mchorse.mappet.mixins;

import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.WorldRenderer;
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
        if (event != 2001) return;

        if (this.world == null || !(this.world.getBlockEntity(pos) instanceof TileFacade tile)) return;

        BlockState material = tile.getDominantMaterial();
        if (material.isAir()) return;

        this.world.playSoundAtBlockCenter(pos, material.getSoundGroup().getBreakSound(),
            net.minecraft.sound.SoundCategory.BLOCKS,
            (material.getSoundGroup().getVolume() + 1F) / 2F,
            material.getSoundGroup().getPitch() * 0.8F, false);
        this.world.addBlockBreakParticles(pos, material);
        ci.cancel();
    }
}
