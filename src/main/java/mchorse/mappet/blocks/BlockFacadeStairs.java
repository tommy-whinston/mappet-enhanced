package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.StairShape;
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
 * Hidden stairs variant of the texture block. It has no item and is only
 * created by switching the form in the texture block editor.
 */
public class BlockFacadeStairs extends StairsBlock implements BlockEntityProvider, IFacadeBlock
{
    public BlockFacadeStairs(Settings settings)
    {
        super(Mappet.facadeBlock.getDefaultState(), settings);
    }

    /**
     * Recomputes the stair corner shape against neighbouring facade stairs.
     * Vanilla only does this through neighbour updates; rotating a stair with
     * the editor must not leave it stuck as a straight stair in a corner.
     */
    public static BlockState withShape(BlockState state, BlockView world, BlockPos pos)
    {
        if (!state.isOf(Mappet.facadeStairsBlock))
        {
            return state;
        }

        return state.with(StairsBlock.SHAPE, getStairShape(state, world, pos));
    }

    private static StairShape getStairShape(BlockState state, BlockView world, BlockPos pos)
    {
        Direction facing = state.get(FACING);
        BlockState front = world.getBlockState(pos.offset(facing));

        if (isFacadeStairs(front) && front.get(StairsBlock.HALF) == state.get(HALF))
        {
            Direction frontFacing = front.get(FACING);

            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(state, world, pos, frontFacing.getOpposite()))
            {
                return frontFacing == facing.rotateYCounterclockwise()
                    ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT;
            }
        }

        BlockState back = world.getBlockState(pos.offset(facing.getOpposite()));

        if (isFacadeStairs(back) && back.get(StairsBlock.HALF) == state.get(HALF))
        {
            Direction backFacing = back.get(FACING);

            if (backFacing.getAxis() != facing.getAxis() && canTakeShape(state, world, pos, backFacing))
            {
                return backFacing == facing.rotateYCounterclockwise()
                    ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT;
            }
        }

        return StairShape.STRAIGHT;
    }

    private static boolean canTakeShape(BlockState state, BlockView world, BlockPos pos, Direction direction)
    {
        BlockState neighbor = world.getBlockState(pos.offset(direction));

        return !isFacadeStairs(neighbor)
            || neighbor.get(StairsBlock.FACING) != state.get(FACING)
            || neighbor.get(StairsBlock.HALF) != state.get(HALF);
    }

    private static boolean isFacadeStairs(BlockState state)
    {
        return state.getBlock() instanceof StairsBlock;
    }

    /** Recomputes the shape of this stair and its immediate stair neighbours. */
    public static void updateNeighborhood(World world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);

        if (state.isOf(Mappet.facadeStairsBlock))
        {
            BlockState shaped = withShape(state, world, pos);

            if (!shaped.equals(state))
            {
                world.setBlockState(pos, shaped, net.minecraft.block.Block.NOTIFY_ALL
                    | net.minecraft.block.Block.REDRAW_ON_MAIN_THREAD);
            }
        }

        for (Direction direction : Direction.values())
        {
            BlockPos neighborPos = pos.offset(direction);
            BlockState neighbor = world.getBlockState(neighborPos);

            if (neighbor.isOf(Mappet.facadeStairsBlock))
            {
                BlockState shaped = withShape(neighbor, world, neighborPos);

                if (!shaped.equals(neighbor))
                {
                    world.setBlockState(neighborPos, shaped, net.minecraft.block.Block.NOTIFY_ALL
                        | net.minecraft.block.Block.REDRAW_ON_MAIN_THREAD);
                }
            }
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
        net.minecraft.world.WorldAccess world, BlockPos pos, BlockPos neighborPos)
    {
        BlockState updated = super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);

        return withShape(updated, world, pos);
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
