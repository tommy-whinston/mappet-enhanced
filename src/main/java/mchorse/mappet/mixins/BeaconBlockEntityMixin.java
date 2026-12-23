package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets configured custom blocks tint a beacon beam like stained glass. */
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin
{
    @Redirect(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;"))
    private static Block mappet$beaconBeamColor(BlockState state)
    {
        Block block = state.getBlock();

        if (block instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data == null || CustomBlockData.resolveBeaconColor(data.beaconColor) == null)
            {
                /* A non-Stainable block stops the beam tinting loop for this block. */
                return Blocks.STONE;
            }
        }

        return block;
    }
}
