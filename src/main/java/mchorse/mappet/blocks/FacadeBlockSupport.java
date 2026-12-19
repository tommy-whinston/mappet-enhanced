package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Behaviour shared by the visible and hidden facade blocks. */
public final class FacadeBlockSupport
{
    private FacadeBlockSupport() {}

    public static ItemStack getPickStack(net.minecraft.block.Block block, BlockView world, BlockPos pos, BlockState state)
    {
        ItemStack stack = new ItemStack(block);

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            BlockItem.setBlockEntityNbt(stack, Mappet.facadeTile, tile.writeFacadeNbt(new NbtCompound()));
        }

        stack.getOrCreateNbt().putString(BlockFacade.FORM_TAG, mchorse.mappet.utils.FacadeForm.of(state).asString());

        return stack;
    }

    public static ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (player.getStackInHand(hand).getItem() != Mappet.facadeTool)
        {
            return ActionResult.PASS;
        }

        if (!world.isClient && ItemFacadeTool.canEdit(player) && world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            Dispatcher.sendTo(new PacketEditFacade(tile, hit == null ? null : hit.getSide(), true), (ServerPlayerEntity) player);
        }

        return ActionResult.SUCCESS;
    }

    public static void dropOnBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        if (!world.isClient && (player == null || !player.isCreative()) && world.getBlockEntity(pos) instanceof TileFacade)
        {
            Block.dropStack(world, pos, getPickStack(Mappet.facadeBlock, world, pos, state));
        }
    }
}
