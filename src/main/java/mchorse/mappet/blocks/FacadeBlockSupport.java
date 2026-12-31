package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.Map;

/** Behaviour shared by the visible and hidden facade blocks. */
public final class FacadeBlockSupport
{
    private FacadeBlockSupport() {}

    public static ItemStack getPickStack(net.minecraft.block.Block block, BlockView world, BlockPos pos, BlockState state)
    {
        ItemStack stack = new ItemStack(block);

        if (world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            NbtCompound tag = tile.writeFacadeNbt(new NbtCompound());

            if (state.getBlock() == Mappet.facadeDoorBlock)
            {
                boolean upperClicked = state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
                BlockPos lowerPos = upperClicked ? pos.down() : pos;
                BlockPos upperPos = lowerPos.up();
                TileFacade lower = world.getBlockEntity(lowerPos) instanceof TileFacade found
                    ? found : (upperClicked ? null : tile);
                TileFacade upper = world.getBlockEntity(upperPos) instanceof TileFacade found
                    ? found : (upperClicked ? tile : null);
                NbtCompound lowerTag = lower != null ? lower.writeFacadeNbt(new NbtCompound()) : tag;
                NbtCompound upperTag = upper != null ? upper.writeFacadeNbt(new NbtCompound()) : lowerTag.copy();

                BlockItem.setBlockEntityNbt(stack, Mappet.facadeTile, lowerTag);
                stack.getOrCreateNbt().put(BlockFacade.DOOR_PARTNER_TAG, upperTag);
            }
            else
            {
                BlockItem.setBlockEntityNbt(stack, Mappet.facadeTile, tag);
            }
        }

        stack.getOrCreateNbt().putString(BlockFacade.FORM_TAG, mchorse.mappet.utils.FacadeForm.of(state).asString());

        return stack;
    }

    public static ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        if (!world.isClient && hand == Hand.MAIN_HAND && world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            fireEvent(tile.triggerInteract, world, pos, player, hand, hit == null ? null : hit.getSide(), state);
        }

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

    public static boolean isLocked(World world, BlockPos pos)
    {
        return world != null && world.getBlockEntity(pos) instanceof TileFacade tile && tile.isLocked();
    }

    /** Custom outline shape when the block has a custom hitbox, or null to use its form. */
    public static VoxelShape customOutlineShape(BlockView world, BlockPos pos)
    {
        if (world != null && pos != null && world.getBlockEntity(pos) instanceof TileFacade tile && tile.hasCustomHitbox())
        {
            return tile.getHitboxShape();
        }

        return null;
    }

    /** Custom collision shape, or null when the form's own collision shape should be used. */
    public static VoxelShape customCollisionShape(BlockView world, BlockPos pos)
    {
        if (world != null && pos != null && world.getBlockEntity(pos) instanceof TileFacade tile)
        {
            if (!tile.isCollidable())
            {
                return VoxelShapes.empty();
            }

            if (tile.hasCustomHitbox())
            {
                return tile.getHitboxShape();
            }
        }

        return null;
    }

    public static DataContext createEventContext(World world, BlockPos pos, PlayerEntity player, Hand hand, Direction face, BlockState state)
    {
        DataContext context = player == null ? new DataContext(world) : new DataContext(player);

        context.world = world;
        context.pos = pos;
        context.set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ());

        if (state != null)
        {
            context.set("block", Registries.BLOCK.getId(state.getBlock()).toString());

            if (state.getBlock() instanceof BlockCustom custom && custom.getDefinition() != null)
            {
                context.set("form", custom.getDefinition().form == null ? "full" : custom.getDefinition().form);
            }
            else
            {
                context.set("form", FacadeForm.of(state).asString());
            }

            if (state.getBlock() instanceof BlockCustom custom)
            {
                mchorse.mappet.api.blocks.CustomBlockData data = custom.getDefinition();

                if (data != null && data.getId() != null)
                {
                    context.set("custom_id", data.getId());
                }

                for (Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet())
                {
                    Object value = entry.getValue();
                    String key = "state_" + entry.getKey().getName();

                    if (value instanceof Boolean bool)
                    {
                        context.set(key, bool ? 1D : 0D);
                    }
                    else if (value instanceof Number number)
                    {
                        context.set(key, number.doubleValue());
                    }
                    else
                    {
                        context.set(key, String.valueOf(value));
                    }
                }
            }
        }

        if (hand != null)
        {
            context.set("hand", hand == Hand.MAIN_HAND ? "main" : "off");
        }

        if (face != null)
        {
            context.set("face", face.getName());
        }

        return context;
    }

    public static DataContext fireEvent(Trigger trigger, World world, BlockPos pos, PlayerEntity player, Hand hand, Direction face, BlockState state)
    {
        return fireEvent(trigger, world, pos, player, null, hand, face, state, null);
    }

    public static DataContext fireEvent(Trigger trigger, World world, BlockPos pos, PlayerEntity player, Entity entity, Hand hand,
        Direction face, BlockState state)
    {
        return fireEvent(trigger, world, pos, player, entity, hand, face, state, null);
    }

    /**
     * Fires a trigger for an action that has not been applied yet (door toggle,
     * block placement, interaction) while keeping {@code getBlockState()}
     * reporting the state this event is about.
     */
    public static DataContext fireEventWithState(Trigger trigger, World world, BlockPos pos, PlayerEntity player,
        Entity entity, Hand hand, Direction face, BlockState state)
    {
        if (trigger == null || trigger.isEmpty() || world == null || world.isClient || pos == null || state == null)
        {
            return null;
        }

        DataContext context = createEventContext(world, pos, player, hand, face, state);

        context.eventState = state;

        if (entity != null && entity != player && context.object == null)
        {
            context.object = entity;
        }

        mchorse.mappet.api.scripts.code.ScriptWorld.pushPendingState(pos, state);

        try
        {
            trigger.trigger(context);
        }
        finally
        {
            mchorse.mappet.api.scripts.code.ScriptWorld.popPendingState();
        }

        return context;
    }

    /** Fires a projectile hit trigger, exposing the projectile via getProjectile(). */
    public static DataContext fireProjectileEvent(Trigger trigger, World world, BlockPos pos, PlayerEntity player,
        Entity projectile, Direction face, BlockState state)
    {
        if (trigger == null || trigger.isEmpty() || world == null || world.isClient || pos == null)
        {
            return null;
        }

        DataContext context = createEventContext(world, pos, player, null, face, state);

        context.projectile = projectile;

        if (projectile != null && projectile != player && context.object == null)
        {
            context.object = projectile;
        }

        trigger.trigger(context);

        return context;
    }

    /** Fires a trigger with the changed neighbor block and its coordinates. */
    public static DataContext fireNeighborEvent(Trigger trigger, World world, BlockPos pos, BlockPos neighborPos,
        Block neighborBlock, BlockState state)
    {
        if (trigger == null || trigger.isEmpty() || world == null || world.isClient || pos == null)
        {
            return null;
        }

        Map<String, Object> extra = new java.util.HashMap<String, Object>();

        if (neighborPos != null)
        {
            extra.put("neighbor_x", neighborPos.getX());
            extra.put("neighbor_y", neighborPos.getY());
            extra.put("neighbor_z", neighborPos.getZ());
        }

        if (neighborBlock != null)
        {
            extra.put("neighbor_block", Registries.BLOCK.getId(neighborBlock).toString());
        }

        return fireEvent(trigger, world, pos, null, null, null, null, state, extra);
    }

    public static DataContext fireEvent(Trigger trigger, World world, BlockPos pos, PlayerEntity player, Entity entity, Hand hand,
        Direction face, BlockState state, java.util.Map<String, Object> extra)
    {
        if (trigger == null || trigger.isEmpty() || world == null || world.isClient || pos == null)
        {
            return null;
        }

        DataContext context = createEventContext(world, pos, player, hand, face, state);

        if (entity != null && entity != player && context.object == null)
        {
            context.object = entity;
        }

        if (extra != null)
        {
            for (java.util.Map.Entry<String, Object> entry : extra.entrySet())
            {
                Object value = entry.getValue();

                if (value instanceof Number number)
                {
                    context.set(entry.getKey(), number.doubleValue());
                }
                else if (value != null)
                {
                    context.set(entry.getKey(), String.valueOf(value));
                }
            }
        }

        trigger.trigger(context);

        return context;
    }

    /** Closes a locked trapdoor, gate or door if it was left open. */
    public static void closeLocked(World world, BlockPos pos)
    {
        if (world == null)
        {
            return;
        }

        BlockState state = world.getBlockState(pos);

        if (state.getBlock() == Mappet.facadeDoorBlock)
        {
            closeOpenState(world, doorPartner(state, pos));
        }

        closeOpenState(world, pos);
    }

    private static void closeOpenState(World world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);

        if (!state.contains(Properties.OPEN) || !state.get(Properties.OPEN))
        {
            return;
        }

        BlockState closed = state.with(Properties.OPEN, false);

        if (closed.contains(Properties.POWERED))
        {
            closed = closed.with(Properties.POWERED, false);
        }

        world.setBlockState(pos, closed, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
    }

    /** Position of the other half of a facade door. */
    public static BlockPos doorPartner(BlockState state, BlockPos pos)
    {
        return pos.offset(state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? Direction.DOWN : Direction.UP);
    }

    /** Whether a two-block facade door fits with its lower half at pos. */
    public static boolean canPlaceDoor(World world, BlockPos pos)
    {
        return world != null && pos != null && pos.getY() < world.getTopY() - 1
            && world.getBlockState(pos.up()).isReplaceable();
    }

    /**
     * Applies a shape change from the editor on client or server, keeping the
     * two halves of a facade door in sync with the edited block.
     */
    public static boolean applyEditorForm(World world, BlockPos pos, FacadeForm form, Direction facing, BlockHalf half)
    {
        if (world == null || pos == null)
        {
            return false;
        }

        FacadeForm targetForm = form == null ? FacadeForm.FULL : form;
        BlockState current = world.getBlockState(pos);
        FacadeForm currentForm = FacadeForm.of(current);

        if (currentForm == FacadeForm.DOOR && targetForm != FacadeForm.DOOR)
        {
            removeDoorPartner(world, pos, current);
        }

        if (targetForm == FacadeForm.DOOR && currentForm != FacadeForm.DOOR)
        {
            if (!canPlaceDoor(world, pos))
            {
                return false;
            }

            Direction doorFacing = facing != null && facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
            BlockState lower = Mappet.facadeDoorBlock.getDefaultState()
                .with(DoorBlock.FACING, doorFacing)
                .with(DoorBlock.OPEN, false)
                .with(DoorBlock.HINGE, DoorHinge.LEFT)
                .with(DoorBlock.POWERED, false)
                .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            BlockState upper = lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER);

            world.setBlockState(pos, lower, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            world.setBlockState(pos.up(), upper, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            world.updateNeighbors(pos, lower.getBlock());
            world.updateNeighbors(pos.up(), upper.getBlock());

            return true;
        }

        BlockState target = BlockFacade.buildTargetState(current, targetForm, facing, half, world, pos);

        if (!target.equals(current))
        {
            world.setBlockState(pos, target, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            world.updateNeighbors(pos, target.getBlock());

            if (target.getBlock() == Mappet.facadeStairsBlock)
            {
                BlockFacadeStairs.updateNeighborhood(world, pos);
            }

            if (currentForm == FacadeForm.DOOR && targetForm == FacadeForm.DOOR
                && current.get(DoorBlock.FACING) != target.get(DoorBlock.FACING))
            {
                BlockPos partnerPos = doorPartner(current, pos);
                BlockState partner = world.getBlockState(partnerPos);

                if (partner.getBlock() == Mappet.facadeDoorBlock)
                {
                    BlockState rotatedPartner = partner.with(DoorBlock.FACING, target.get(DoorBlock.FACING));

                    world.setBlockState(partnerPos, rotatedPartner, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
                    world.updateNeighbors(partnerPos, rotatedPartner.getBlock());
                }
            }
        }

        return true;
    }

    private static void removeDoorPartner(World world, BlockPos pos, BlockState state)
    {
        BlockPos partnerPos = doorPartner(state, pos);
        BlockState partner = world.getBlockState(partnerPos);

        if (partner.getBlock() == Mappet.facadeDoorBlock)
        {
            world.setBlockState(partnerPos, Blocks.AIR.getDefaultState(),
                Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            world.updateNeighbors(partnerPos, partner.getBlock());
        }
    }

    /** Copies initial facade data onto the other half when a door pair is created. */
    public static void copyFacadeDataToPartner(World world, BlockPos pos, NbtCompound tag)
    {
        if (world == null || pos == null || tag == null)
        {
            return;
        }

        BlockState state = world.getBlockState(pos);

        if (state.getBlock() != Mappet.facadeDoorBlock)
        {
            return;
        }

        BlockPos partnerPos = doorPartner(state, pos);

        if (world.getBlockState(partnerPos).getBlock() == Mappet.facadeDoorBlock
            && world.getBlockEntity(partnerPos) instanceof TileFacade partner)
        {
            partner.apply(tag);
        }
    }
}
