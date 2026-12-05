package mchorse.mappet.blocks;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.blocks.PacketEditRegion;
import mchorse.mappet.tile.TileRegion;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class BlockRegion extends Block implements BlockEntityProvider
{
    public BlockRegion() { super(Settings.create().strength(-1.0F, 3_600_000.0F).nonOpaque().noCollision()); }
    @Override public void appendTooltip(ItemStack stack, @Nullable BlockView world, List<Text> tooltip, TooltipContext options) { tooltip.add(Text.translatable("tile.mappet.region.tooltip")); }
    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (!world.isClient && player.isCreative() && world.getBlockEntity(pos) instanceof TileRegion tile) Dispatcher.sendTo(new PacketEditRegion(tile).open(), (ServerPlayerEntity) player);
        return ActionResult.SUCCESS;
    }
    @Override public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) { return VoxelShapes.fullCube(); }
    @Override public BlockRenderType getRenderType(BlockState state) { return BlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new TileRegion(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type)
    {
        return type == Mappet.regionTile ? (w, p, s, tile) -> ((TileRegion) tile).tick() : null;
    }
}
