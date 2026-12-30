package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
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

    @org.spongepowered.asm.mixin.Unique
    private static long mappet$lastDoorBreakTime;
    @org.spongepowered.asm.mixin.Unique
    private static BlockPos mappet$lastDoorBreakPos;
    @org.spongepowered.asm.mixin.Unique
    private static Block mappet$lastDoorBreakBlock;

    @Inject(method = "processWorldEvent", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeBreakEffects(int event, BlockPos pos, int data, CallbackInfo ci)
    {
        if (event != 2001 || this.world == null) return;

        BlockState broken = Block.getStateFromRawId(data);

        /*
         * Breaking one half of a two-block door can queue a break event for
         * each half (creative prediction + neighbour sync). Both halves are
         * one block to the player, so swallow the partner event that arrives
         * in the same burst and play the break sound only once.
         */
        if (mappet$isDoorState(broken))
        {
            long now = System.nanoTime();

            if (mappet$lastDoorBreakBlock == broken.getBlock()
                && mappet$lastDoorBreakPos != null
                && mappet$lastDoorBreakPos.getX() == pos.getX()
                && mappet$lastDoorBreakPos.getZ() == pos.getZ()
                && Math.abs(mappet$lastDoorBreakPos.getY() - pos.getY()) == 1
                && now - mappet$lastDoorBreakTime < 200_000_000L)
            {
                mappet$lastDoorBreakTime = 0L;
                mappet$lastDoorBreakPos = null;
                mappet$lastDoorBreakBlock = null;
                ci.cancel();
                return;
            }

            mappet$lastDoorBreakTime = now;
            mappet$lastDoorBreakPos = pos.toImmutable();
            mappet$lastDoorBreakBlock = broken.getBlock();

            /* Play the configured door break sound explicitly; on local
               prediction the block state is still present, which gives the
               freshest custom sound group. */
            BlockState soundState = broken;

            if (broken.getBlock() instanceof BlockCustom)
            {
                BlockState current = this.world.getBlockState(pos);

                if (current != null && current.getBlock() == broken.getBlock())
                {
                    soundState = current;
                }
            }

            BlockSoundGroup group = soundState.getSoundGroup();

            if (group != null)
            {
                this.world.playSoundAtBlockCenter(pos, group.getBreakSound(),
                    net.minecraft.sound.SoundCategory.BLOCKS,
                    (group.getVolume() + 1F) / 2F, group.getPitch() * 0.8F, false);
            }

            this.world.addBlockBreakParticles(pos, soundState);
            ci.cancel();
            return;
        }

        if (!(this.world.getBlockEntity(pos) instanceof TileFacade tile))
        {
            /*
             * Creative clients predict the break locally: Block.onBreak has
             * already spawned the material particles and sound while the tile
             * still existed. The server repeats the 2001 event afterwards with
             * the tile already gone, and letting vanilla handle it would play
             * the default facade sound and spawn particles with the fallback
             * (missing) facade texture.
             */
            if (broken.getBlock() instanceof IFacadeBlock)
            {
                ci.cancel();
            }

            return;
        }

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

    @org.spongepowered.asm.mixin.Unique
    private static boolean mappet$isDoorState(BlockState state)
    {
        if (state == null)
        {
            return false;
        }

        if (state.getBlock() instanceof DoorBlock)
        {
            return true;
        }

        if (state.getBlock() instanceof BlockCustom custom)
        {
            return custom.getDefinition() != null && CustomBlockForm.byName(custom.getDefinition().form).isDoor();
        }

        return false;
    }
}
