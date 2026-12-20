package mchorse.mappet.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Block item that redraws only after vanilla has copied BlockEntityTag into TileFacade. */
public class ItemFacadeBlock extends BlockItem
{
    private final ThreadLocal<ItemStack> placementStack = new ThreadLocal<>();
    private final ThreadLocal<ItemPlacementContext> placementContext = new ThreadLocal<>();

    public ItemFacadeBlock(Block block, Settings settings)
    {
        super(block, settings);
    }

    @Override
    protected BlockState getPlacementState(ItemPlacementContext context)
    {
        FacadeForm form = BlockFacade.formOf(context.getStack());
        BlockState existing = context.getWorld().getBlockState(context.getBlockPos());

        /* Vanilla merging, including while sneaking. */
        if (existing.getBlock() == Mappet.facadeSlabBlock)
        {
            net.minecraft.block.enums.SlabType type = existing.get(net.minecraft.block.SlabBlock.TYPE);
            Direction side = context.getSide();
            boolean mergeFace = (type == net.minecraft.block.enums.SlabType.BOTTOM && side == Direction.UP)
                || (type == net.minecraft.block.enums.SlabType.TOP && side == Direction.DOWN);

            if (mergeFace && type != net.minecraft.block.enums.SlabType.DOUBLE
                && (form.isSlab() || !BlockFacade.hasFormTag(context.getStack()))
                && BlockFacade.sameFacadeTextures(context.getWorld(), context.getBlockPos(), context.getStack()))
            {
                return existing.with(net.minecraft.block.SlabBlock.TYPE, net.minecraft.block.enums.SlabType.DOUBLE);
            }
        }

        if (form != FacadeForm.FULL)
        {
            /* Place the hidden slab/stairs block immediately instead of first
             * placing a full block and converting it a moment later. */
            return this.targetState(form, context, context.getBlockPos());
        }

        return super.getPlacementState(context);
    }

    @Override
    public ActionResult place(ItemPlacementContext context)
    {
        this.placementStack.set(context.getStack());
        this.placementContext.set(context);

        try
        {
            return super.place(context);
        }
        finally
        {
            this.placementStack.remove();
            this.placementContext.remove();
        }
    }

    @Override
    protected SoundEvent getPlaceSound(BlockState state)
    {
        ItemStack stack = this.placementStack.get();
        NbtCompound tag = stack == null ? null : BlockItem.getBlockEntityNbt(stack);
        if (tag != null)
        {
            String sound = tag.getString("Sound");

            if (!sound.isEmpty())
            {
                Identifier id = Identifier.tryParse(sound);

                if (id != null)
                {
                    return SoundEvent.of(id);
                }
            }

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

        NbtCompound tag = BlockItem.getBlockEntityNbt(stack);

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            /*
             * BlockItem copies BlockEntityTag during postPlacement. Re-read the
             * stack here as the authoritative source and notify the world after
             * the copy, so the client receives fresh render data immediately.
             */
            if (tag != null)
            {
                if (state.getBlock() == Mappet.facadeDoorBlock)
                {
                    NbtCompound stackNbt = stack.getNbt();
                    NbtCompound partnerTag = stackNbt != null && stackNbt.contains(BlockFacade.DOOR_PARTNER_TAG)
                        ? stackNbt.getCompound(BlockFacade.DOOR_PARTNER_TAG) : null;
                    BlockPos lowerPos = state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.down() : pos;
                    BlockPos upperPos = lowerPos.up();
                    TileFacade lower = world.getBlockEntity(lowerPos) instanceof TileFacade found ? found : null;
                    TileFacade upper = world.getBlockEntity(upperPos) instanceof TileFacade found ? found : null;

                    if (lower != null)
                    {
                        lower.apply(tag);
                    }

                    if (upper != null)
                    {
                        upper.apply(partnerTag != null ? partnerTag : tag);
                    }

                    if (lower == null && upper == null)
                    {
                        tile.apply(tag);
                    }
                }
                else
                {
                    tile.apply(tag);
                }

                world.updateListeners(pos, state, state,
                    Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            }
        }

        if (state.getBlock() instanceof mchorse.mappet.blocks.IFacadeBlock && state.getBlock() != Mappet.facadeBlock)
        {
            world.updateNeighbors(pos, state.getBlock());

            if (state.getBlock() == Mappet.facadeStairsBlock)
            {
                mchorse.mappet.blocks.BlockFacadeStairs.updateNeighborhood(world, pos);
            }
        }

        FacadeForm form = BlockFacade.formOf(stack);

        if (!world.isClient && form != FacadeForm.FULL)
        {
            BlockState current = world.getBlockState(pos);

            if (current.getBlock() == Mappet.facadeBlock)
            {
                BlockState target = this.targetState(form, this.placementContext.get(), pos);

                if (target != null && (target.getBlock() != current.getBlock() || !target.equals(current)))
                {
                    world.setBlockState(pos, target, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
                    world.updateNeighbors(pos, target.getBlock());

                    if (target.getBlock() == Mappet.facadeStairsBlock)
                    {
                        mchorse.mappet.blocks.BlockFacadeStairs.updateNeighborhood(world, pos);
                    }

                    if (tag != null && world.getBlockEntity(pos) instanceof TileFacade refreshed)
                    {
                        refreshed.apply(tag);
                    }
                }
            }
        }

        return copied;
    }

    /** Vanilla-like orientation for hidden slabs, stairs and shaped forms. */
    private BlockState targetState(FacadeForm form, ItemPlacementContext context, BlockPos pos)
    {
        if (form.isStairs() && context != null)
        {
            BlockState stairs = Blocks.STONE_STAIRS.getPlacementState(context);

            if (stairs != null)
            {
                BlockState target = BlockFacade.buildState(form, stairs.get(StairsBlock.FACING), stairs.get(StairsBlock.HALF));

                return mchorse.mappet.blocks.BlockFacadeStairs.withShape(target, context.getWorld(), context.getBlockPos());
            }
        }

        if (form.isSlab() && form != FacadeForm.SLAB_DOUBLE && context != null)
        {
            Direction side = context.getSide();
            double hitY = context.getHitPos().y - pos.getY();
            boolean top = side == Direction.DOWN || (side != Direction.UP && hitY > 0.5D);

            return BlockFacade.buildState(top ? FacadeForm.SLAB_TOP : FacadeForm.SLAB,
                Direction.NORTH, BlockHalf.BOTTOM);
        }

        if (context != null)
        {
            BlockState placed = this.placementState(form, context);

            if (placed != null)
            {
                return placed;
            }

            if (form == FacadeForm.DOOR)
            {
                return null;
            }
        }

        return BlockFacade.buildState(form, Direction.NORTH, BlockHalf.BOTTOM);
    }

    private BlockState placementState(FacadeForm form, ItemPlacementContext context)
    {
        return switch (form)
        {
            case FENCE -> Mappet.facadeFenceBlock.getPlacementState(context);
            case FENCE_GATE -> Mappet.facadeFenceGateBlock.getPlacementState(context);
            case WALL -> Mappet.facadeWallBlock.getPlacementState(context);
            case CHAIN -> Mappet.facadeChainBlock.getPlacementState(context);
            case BARS -> Mappet.facadeBarsBlock.getPlacementState(context);
            case TRAPDOOR -> Mappet.facadeTrapdoorBlock.getPlacementState(context);
            case PRESSURE_PLATE -> Mappet.facadePressurePlateBlock.getPlacementState(context);
            case BUTTON -> Mappet.facadeButtonBlock.getPlacementState(context);
            case DOOR -> Mappet.facadeDoorBlock.getPlacementState(context);
            default -> null;
        };
    }
}
