package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockFacade extends Block implements BlockEntityProvider
{
    public BlockFacade()
    {
        super(Settings.create().mapColor(MapColor.STONE_GRAY).strength(1.5F, 6.0F));
    }

    @Override
    public net.minecraft.util.shape.VoxelShape getCullingShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos)
    {
        return net.minecraft.util.shape.VoxelShapes.fullCube();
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
    public ItemStack getPickStack(net.minecraft.world.BlockView world, BlockPos pos, BlockState state)
    {
        ItemStack stack = new ItemStack(this);

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            BlockItem.setBlockEntityNbt(stack, Mappet.facadeTile, tile.writeFacadeNbt(new net.minecraft.nbt.NbtCompound()));
        }

        return stack;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (player.getStackInHand(hand).getItem() != Mappet.facadeTool)
        {
            return ActionResult.PASS;
        }

        if (!world.isClient && ItemFacadeTool.canEdit(player) && world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            Dispatcher.sendTo(new PacketEditFacade(tile, true), (ServerPlayerEntity) player);
        }

        return ActionResult.SUCCESS;
    }
}
