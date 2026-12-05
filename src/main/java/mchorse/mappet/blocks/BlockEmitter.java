package mchorse.mappet.blocks;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import mchorse.mappet.tile.TileEmitter;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BlockEmitter extends Block implements BlockEntityProvider
{
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public BlockEmitter()
    {
        super(Settings.create().strength(-1.0F, 3_600_000.0F));
        this.setDefaultState(this.stateManager.getDefaultState().with(POWERED, false));
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable BlockView world, List<Text> tooltip, TooltipContext options)
    {
        tooltip.add(Text.translatable("tile.mappet.emitter.tooltip"));
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (!world.isClient && player.isCreative() && world.getBlockEntity(pos) instanceof TileEmitter tile)
        {
            Dispatcher.sendTo(new PacketEditEmitter(tile), (ServerPlayerEntity) player);
        }
        return ActionResult.SUCCESS;
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(POWERED); }
    @Override public boolean emitsRedstonePower(BlockState state) { return true; }
    @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return state.get(POWERED) ? 15 : 0; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new TileEmitter(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type)
    {
        return type == Mappet.emitterTile ? (w, p, s, tile) -> ((TileEmitter) tile).tick() : null;
    }
}
