package mchorse.mappet.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.FacadeBlockSupport;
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
    private final ThreadLocal<BlockPos> placementPos = new ThreadLocal<>();

    public ItemFacadeBlock(Block block, Settings settings)
    {
        super(block, settings);
    }

    @Override
    protected BlockState getPlacementState(ItemPlacementContext context)
    {
        this.placementPos.set(context.getBlockPos());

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
        this.placementPos.remove();

        try
        {
            ActionResult result = super.place(context);

            if (result.isAccepted())
            {
                this.finishDoorPlacement(context);
                this.finishViewPlacement(context);
                this.firePlaceEvent(context);
            }

            return result;
        }
        finally
        {
            this.placementStack.remove();
            this.placementContext.remove();
            this.placementPos.remove();
        }
    }

    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    private void firePlaceEvent(ItemPlacementContext context)
    {
        World world = context.getWorld();

        if (world.isClient)
        {
            return;
        }

        BlockPos pos = this.placementPos.get();

        if (pos == null)
        {
            return;
        }

        BlockState state = world.getBlockState(pos);

        if (state.getBlock() == Mappet.facadeDoorBlock && state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
        {
            pos = pos.down();
            state = world.getBlockState(pos);
        }

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            FacadeBlockSupport.fireEvent(tile.triggerPlace, world, pos, context.getPlayer(), context.getHand(),
                context.getSide(), state);
        }
    }

    /** Rotates face materials of forms without a facing state to match the player's view on placement. */
    private void finishViewPlacement(ItemPlacementContext context)
    {
        FacadeForm form = BlockFacade.formOf(context.getStack());

        if (form.usesFacing())
        {
            return;
        }

        BlockPos pos = this.placementPos.get();
        World world = context.getWorld();

        if (pos == null || !(world.getBlockEntity(pos) instanceof TileFacade tile))
        {
            return;
        }

        NbtCompound tag = tile.writeFacadeNbt(new NbtCompound());

        if (!tag.getBoolean("RotateByView"))
        {
            return;
        }

        NbtCompound rotated = tag.copy();
        boolean changed = false;
        Direction look = context.getHorizontalPlayerFacing();

        if (look != null && look.getAxis().isHorizontal())
        {
            Direction target = look.getOpposite();
            Direction stored = this.horizontalByName(tag.getString("Facing"));
            int from = 0;
            int to = 0;

            if (stored == null)
            {
                stored = Direction.NORTH;
            }

            for (int i = 0; i < HORIZONTAL.length; i++)
            {
                if (HORIZONTAL[i] == stored)
                {
                    from = i;
                }

                if (HORIZONTAL[i] == target)
                {
                    to = i;
                }
            }

            int steps = (to - from + HORIZONTAL.length) % HORIZONTAL.length;

            if (steps != 0)
            {
                for (int i = 0; i < HORIZONTAL.length; i++)
                {
                    Direction fromSide = HORIZONTAL[i];
                    Direction toSide = HORIZONTAL[(i + steps) % HORIZONTAL.length];

                    if (tag.contains(fromSide.getName()))
                    {
                        rotated.put(toSide.getName(), tag.getCompound(fromSide.getName()).copy());
                    }
                }

                changed = true;
            }

            rotated.putString("Facing", target.getName());
        }

        /*
         * A full cube placed against a vertical side tips over by 90 degrees
         * like a vanilla log pillar: its top face moves onto the outward side
         * and its bottom face onto the side touching the clicked block.
         */
        if (form == FacadeForm.FULL)
        {
            Direction placementSide = context.getSide();

            if (placementSide != null && placementSide.getAxis().isHorizontal())
            {
                rotated = this.tipFaces(rotated, placementSide);
                changed = true;
            }
        }

        if (!changed)
        {
            return;
        }

        tile.apply(rotated);
        world.updateListeners(pos, world.getBlockState(pos), world.getBlockState(pos),
            Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
    }

    private NbtCompound tipFaces(NbtCompound tag, Direction outward)
    {
        Direction opposite = outward.getOpposite();
        NbtCompound tipped = tag.copy();

        this.copyFace(tag, tipped, Direction.UP, outward);
        this.copyFace(tag, tipped, Direction.DOWN, opposite);
        this.copyFace(tag, tipped, opposite, Direction.UP);
        this.copyFace(tag, tipped, outward, Direction.DOWN);

        return tipped;
    }

    private void copyFace(NbtCompound source, NbtCompound target, Direction from, Direction to)
    {
        if (source.contains(from.getName()))
        {
            target.put(to.getName(), source.getCompound(from.getName()).copy());
        }
        else
        {
            target.remove(to.getName());
        }
    }

    private Direction horizontalByName(String name)
    {
        if (name != null && !name.isEmpty())
        {
            for (Direction direction : HORIZONTAL)
            {
                if (direction.getName().equals(name))
                {
                    return direction;
                }
            }
        }

        return null;
    }

    /**
     * Vanilla places the upper door half in DoorBlock.onPlaced(), after
     * postPlacement() has already run. Re-apply both halves' face data once
     * the pair exists so the upper half doesn't keep the default skin.
     */
    private void finishDoorPlacement(ItemPlacementContext context)
    {
        if (BlockFacade.formOf(context.getStack()) != FacadeForm.DOOR)
        {
            return;
        }

        BlockPos pos = this.placementPos.get();
        World world = context.getWorld();
        NbtCompound tag = BlockItem.getBlockEntityNbt(context.getStack());

        if (pos == null || tag == null)
        {
            return;
        }

        BlockState state = world.getBlockState(pos);

        if (state.getBlock() != Mappet.facadeDoorBlock)
        {
            return;
        }

        NbtCompound stackNbt = context.getStack().getNbt();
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
            upper.apply(partnerTag != null ? partnerTag : tag.copy());
        }

        BlockState lowerState = world.getBlockState(lowerPos);
        BlockState upperState = world.getBlockState(upperPos);

        if (lower != null)
        {
            world.updateListeners(lowerPos, lowerState, lowerState,
                Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
        }

        if (upper != null)
        {
            world.updateListeners(upperPos, upperState, upperState,
                Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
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
