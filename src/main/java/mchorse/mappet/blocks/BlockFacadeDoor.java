package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/** Hidden two-block door variant of the texture block. */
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
