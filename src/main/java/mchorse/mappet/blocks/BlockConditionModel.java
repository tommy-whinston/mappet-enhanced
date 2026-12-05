package mchorse.mappet.blocks;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.tile.TileConditionModel;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class BlockConditionModel extends Block implements BlockEntityProvider
{
    public BlockConditionModel() { super(Settings.create().strength(-1.0F, 3_600_000.0F).nonOpaque().noCollision()); }
    @Override public void appendTooltip(ItemStack stack, @Nullable BlockView world, List<Text> tooltip, TooltipContext options) { tooltip.add(Text.translatable("tile.mappet.condition_model.tooltip")); }
    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (!world.isClient && player.isCreative() && world.getBlockEntity(pos) instanceof TileConditionModel tile)
        {
            NbtCompound tag = new NbtCompound();
            Dispatcher.sendTo(new PacketEditConditionModel(tile.getPos(), tile.toNBT(tag)), (ServerPlayerEntity) player);
        }
        return ActionResult.SUCCESS;
    }
    @Override public BlockRenderType getRenderType(BlockState state) { return BlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new TileConditionModel(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type)
    {
        return type == Mappet.conditionModelTile ? (w, p, s, tile) -> ((TileConditionModel) tile).tick() : null;
    }
}
