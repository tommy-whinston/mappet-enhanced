package mchorse.mappet.mixins;

import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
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
 * Makes the culling face of a facade opaque only when the texture painted on
 * that side is fully opaque. Empty, cutout and translucent faces return an
 * empty culling face, so the neighbouring block keeps its own geometry behind
 * the facade instead of disappearing and leaving a hole.
 *
 * <p>Slabs, stairs, fences, walls and other partial shapes keep their vanilla
 * culling shape: the mixin only removes the culling face when the applied
 * texture is see-through and lets vanilla answer otherwise. For those shapes
 * an empty face falls back to the dominant material, matching the template
 * renderer.</p>
 */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class FacadeCullingMixin
{
    @Shadow protected abstract BlockState asBlockState();

    @Inject(method = "getCullingFace", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeCullingFace(BlockView world, BlockPos pos, Direction side, CallbackInfoReturnable<VoxelShape> cir)
    {
        BlockState state = this.asBlockState();

        if (!(state.getBlock() instanceof IFacadeBlock))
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

        FacadeForm form = FacadeForm.of(state);
        boolean opaque;

        try
        {
            opaque = FacadeBakedModel.isFaceOpaque(tile, side, form != FacadeForm.FULL);
        }
        catch (Exception ignored)
        {
            /* Models may be unavailable during a resource reload; draw the neighbour face. */
            opaque = false;
        }

        if (!opaque)
        {
            cir.setReturnValue(VoxelShapes.empty());
            return;
        }

        if (form == FacadeForm.FULL)
        {
            cir.setReturnValue(VoxelShapes.fullCube());
        }

        /*
         * Partial states keep their vanilla culling shape, including the
         * precomputed extruded faces of slabs, stairs, fences and walls.
         */
    }
}
