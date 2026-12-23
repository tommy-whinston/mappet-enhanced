package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Hidden slab variant of the texture block. It has no item and is only created
 * by switching the form in the texture block editor.
 */
public class BlockFacadeSlab extends SlabBlock implements BlockEntityProvider, IFacadeBlock
{
    public BlockFacadeSlab(Settings settings)
    {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileFacade(pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state)
    {
        return BlockRenderType.MODEL;
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state)
    {
        return FacadeBlockSupport.getPickStack(Mappet.facadeBlock, world, pos, state);
    }

    @Override
    public boolean canReplace(BlockState state, net.minecraft.item.ItemPlacementContext context)
    {
        if (state.get(TYPE) != net.minecraft.block.enums.SlabType.DOUBLE
            && context.getStack().isOf(Mappet.facadeBlock.asItem()))
        {
            boolean mergeFace = (state.get(TYPE) == net.minecraft.block.enums.SlabType.BOTTOM && context.getSide() == Direction.UP)
                || (state.get(TYPE) == net.minecraft.block.enums.SlabType.TOP && context.getSide() == Direction.DOWN);
            mchorse.mappet.utils.FacadeForm form = BlockFacade.formOf(context.getStack());
            BlockPos hitBlock = BlockPos.ofFloored(context.getHitPos().x, context.getHitPos().y, context.getHitPos().z);

            if (mergeFace
                && (form.isSlab() || !BlockFacade.hasFormTag(context.getStack()))
                && BlockFacade.sameFacadeTextures(context.getWorld(), hitBlock, context.getStack()))
            {
                return true;
            }
        }

        return super.canReplace(state, context);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        return FacadeBlockSupport.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customOutlineShape(world, pos);

        return shape != null ? shape : super.getOutlineShape(state, world, pos, context);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customCollisionShape(world, pos);

        return shape != null ? shape : super.getCollisionShape(state, world, pos, context);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        FacadeBlockSupport.dropOnBreak(world, pos, state, player);
        super.onBreak(world, pos, state, player);
    }
}
