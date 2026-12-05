package mchorse.mappet.items;

import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Block item that redraws only after vanilla has copied BlockEntityTag into TileFacade. */
public class ItemFacadeBlock extends BlockItem
{
    private final ThreadLocal<ItemStack> placementStack = new ThreadLocal<>();

    public ItemFacadeBlock(Block block, Settings settings)
    {
        super(block, settings);
    }

    @Override
    public ActionResult place(ItemPlacementContext context)
    {
        this.placementStack.set(context.getStack());
        try
        {
            return super.place(context);
        }
        finally
        {
            this.placementStack.remove();
        }
    }

    @Override
    protected SoundEvent getPlaceSound(BlockState state)
    {
        ItemStack stack = this.placementStack.get();
        NbtCompound tag = stack == null ? null : BlockItem.getBlockEntityNbt(stack);
        if (tag != null)
        {
            BlockState material = TileFacade.getDominantMaterial(tag);
            if (!material.isAir()) return material.getSoundGroup().getPlaceSound();
        }

        return super.getPlaceSound(state);
    }

    @Override
    protected boolean postPlacement(BlockPos pos, World world, net.minecraft.entity.player.PlayerEntity player,
        ItemStack stack, BlockState state)
    {
        boolean copied = super.postPlacement(pos, world, player, stack, state);

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            /*
             * BlockItem copies BlockEntityTag during postPlacement. Re-read the
             * stack here as the authoritative source and notify the world after
             * the copy, so the client receives fresh render data immediately.
             */
            NbtCompound tag = BlockItem.getBlockEntityNbt(stack);
            if (tag != null)
            {
                tile.apply(tag);
                world.updateListeners(pos, state, state,
                    Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            }
        }

        return copied;
    }
}
