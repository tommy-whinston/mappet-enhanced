package mchorse.mappet.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditTrigger;
import mchorse.mappet.tile.TileTrigger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BlockTrigger extends Block implements BlockEntityProvider
{
    public static final BooleanProperty COLLIDABLE = BooleanProperty.of("collidable");

    public BlockTrigger()
    {
        super(Settings.create().strength(-1.0F, 3_600_000.0F).nonOpaque());
        this.setDefaultState(this.stateManager.getDefaultState().with(COLLIDABLE, false));
    }

    @Override public void appendTooltip(ItemStack stack, @Nullable BlockView world, List<Text> tooltip, TooltipContext options) { tooltip.add(Text.translatable("tile.mappet.trigger.tooltip")); }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player)
    {
        if (!world.isClient && !player.isCreative() && world.getBlockEntity(pos) instanceof TileTrigger tile)
        {
            tile.leftClick.trigger(new DataContext(player).set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ()));
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (!world.isClient && world.getBlockEntity(pos) instanceof TileTrigger tile)
        {
            if (player.isCreative() && !player.isSneaking()) Dispatcher.sendTo(new PacketEditTrigger(tile), (ServerPlayerEntity) player);
            else tile.rightClick.trigger(new DataContext(player).set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ()));
        }
        return ActionResult.SUCCESS;
    }

    private VoxelShape shape(BlockView world, BlockPos pos)
    {
        if (!(world.getBlockEntity(pos) instanceof TileTrigger tile)) return VoxelShapes.fullCube();
        Vec3d a = tile.boundingBoxPos1;
        Vec3d b = tile.boundingBoxPos2;
        return a.equals(b) ? VoxelShapes.fullCube() : VoxelShapes.cuboid(a.x, a.y, a.z, b.x, b.y, b.z);
    }

    @Override public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) { return state.get(COLLIDABLE) ? shape(world, pos) : VoxelShapes.empty(); }
    @Override public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) { return shape(world, pos); }
    @Override public BlockRenderType getRenderType(BlockState state) { return BlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(COLLIDABLE); }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new TileTrigger(pos, state); }
}
