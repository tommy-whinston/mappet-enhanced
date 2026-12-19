package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Hidden single-block door variant of the texture block. */
public class BlockFacadeDoor extends DoorBlock implements net.minecraft.block.BlockEntityProvider, IFacadeBlock
{
    public BlockFacadeDoor(Settings settings)
    {
        super(settings, BlockSetType.OAK);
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
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos)
    {
        return true;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context)
    {
        boolean powered = context.getWorld().isReceivingRedstonePower(context.getBlockPos());

        return this.getDefaultState()
            .with(FACING, context.getHorizontalPlayerFacing())
            .with(HINGE, DoorHinge.LEFT)
            .with(POWERED, powered)
            .with(OPEN, powered)
            .with(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, net.minecraft.entity.LivingEntity placer, ItemStack itemStack)
    {
        /* Single-block door shape: never place a vanilla upper half. */
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, net.minecraft.util.math.Direction direction,
        BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos)
    {
        /* Skip vanilla two-block door partner cleanup. */
        return state;
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state)
    {
        return FacadeBlockSupport.getPickStack(Mappet.facadeBlock, world, pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        ActionResult result = FacadeBlockSupport.onUse(state, world, pos, player, hand, hit);

        if (result != ActionResult.PASS)
        {
            return result;
        }

        if (FacadeBlockSupport.isLocked(world, pos))
        {
            return ActionResult.SUCCESS;
        }

        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos, boolean notify)
    {
        if (FacadeBlockSupport.isLocked(world, pos))
        {
            if (!world.isClient)
            {
                FacadeBlockSupport.closeLocked(world, pos);
            }

            return;
        }

        super.neighborUpdate(state, world, pos, block, fromPos, notify);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        FacadeBlockSupport.dropOnBreak(world, pos, state, player);
        super.onBreak(world, pos, state, player);
    }
}
