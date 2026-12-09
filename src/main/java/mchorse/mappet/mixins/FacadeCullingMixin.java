package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the culling face of a facade opaque only when the applied texture on
 * that side is fully opaque. Empty, cutout and translucent faces return an
 * empty culling face, so the neighbouring block keeps its own geometry behind
 * the facade instead of disappearing and leaving a hole.
 */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class FacadeCullingMixin
{
    @Shadow protected abstract BlockState asBlockState();

    @Inject(method = "getCullingFace", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeCullingFace(BlockView world, BlockPos pos, Direction side, CallbackInfoReturnable<VoxelShape> cir)
    {
        BlockState state = this.asBlockState();

        if (!state.isOf(Mappet.facadeBlock))
        {
            return;
        }

        if (world instanceof World serverWorld && !serverWorld.isClient)
        {
            return;
        }

        TileFacade tile;

        try
        {
            if (world.getBlockEntity(pos) instanceof TileFacade found)
            {
                tile = found;
            }
            else
            {
                cir.setReturnValue(VoxelShapes.empty());
                return;
            }
        }
        catch (Exception ignored)
        {
            cir.setReturnValue(VoxelShapes.empty());
            return;
        }

        boolean opaque;

        try
        {
            opaque = FacadeBakedModel.isFaceOpaque(tile.getMaterial(side), tile.getSourceFace(side));
        }
        catch (Exception ignored)
        {
            /* Models may be unavailable during a resource reload; draw the neighbour face. */
            opaque = false;
        }

        cir.setReturnValue(opaque ? VoxelShapes.fullCube() : VoxelShapes.empty());
    }
}
