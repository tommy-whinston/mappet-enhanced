package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;

/** Hidden button variant of the texture block. */
public class BlockFacadeButton extends ButtonBlock implements net.minecraft.block.BlockEntityProvider, IFacadeBlock
{
    public BlockFacadeButton(Settings settings)
    {
        super(settings, BlockSetType.STONE, 20, false);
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
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customCollisionShape(world, pos);

        return shape != null ? shape : VoxelShapes.empty();
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customOutlineShape(world, pos);

        return shape != null ? shape : super.getOutlineShape(state, world, pos, context);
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

        return result != ActionResult.PASS ? result : super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void powerOn(BlockState state, World world, BlockPos pos)
    {
        world.setBlockState(pos, state.with(POWERED, true), 3);
        world.updateNeighborsAlways(pos, this);
        world.updateNeighborsAlways(pos.offset(getDirection(state).getOpposite()), this);
        world.scheduleBlockTick(pos, this, 20);
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random)
    {
        if (!state.get(POWERED))
        {
            return;
        }

        world.setBlockState(pos, state.with(POWERED, false), 3);
        world.updateNeighborsAlways(pos, this);
        world.updateNeighborsAlways(pos.offset(getDirection(state).getOpposite()), this);
        this.playClickSound(null, world, pos, false);
        world.emitGameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        FacadeBlockSupport.dropOnBreak(world, pos, state, player);
        super.onBreak(world, pos, state, player);
    }
}
