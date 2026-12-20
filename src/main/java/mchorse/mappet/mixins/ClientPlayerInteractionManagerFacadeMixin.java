package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerFacadeMixin
{
    @Redirect(
        method = "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getSoundGroup()Lnet/minecraft/sound/BlockSoundGroup;")
    )
    private BlockSoundGroup mappet$facadeHitSound(BlockState state, BlockPos pos, Direction direction)
    {
        if (state.getBlock() instanceof IFacadeBlock)
        {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.world != null && client.world.getBlockEntity(pos) instanceof TileFacade tile)
            {
                BlockSoundGroup selected = tile.getSelectedSoundGroup();

                if (selected != null)
                {
                    return selected;
                }

                BlockState material = tile.getDominantMaterial();

                if (material != null && !material.isAir())
                {
                    return material.getSoundGroup();
                }
            }
        }

        return state.getSoundGroup();
    }
}
