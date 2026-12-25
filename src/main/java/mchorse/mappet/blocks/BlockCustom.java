package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.blocks.StringStateProperty;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.tile.TileCustomBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

/** A configured block whose behavior is read from its definition at runtime. */
public class BlockCustom extends Block implements BlockEntityProvider, Fertilizable, Waterloggable
{
    /**
     * Block states are selected while the block is constructed (inside the
     * superclass constructor), before instance fields are assigned. The
     * registration code puts the property list here for that constructor call.
     */
    public static final ThreadLocal<List<Property<?>>> PENDING_STATE_PROPERTIES = new ThreadLocal<List<Property<?>>>();
    public static final ThreadLocal<String> PENDING_ROTATION_MODE = new ThreadLocal<String>();
    public static final ThreadLocal<Boolean> PENDING_CAN_TILT = new ThreadLocal<Boolean>();
    public static final ThreadLocal<String> PENDING_FORM = new ThreadLocal<String>();
    private static final Map<World, Map<BlockPos, Boolean>> POWERED = Collections.synchronizedMap(new WeakHashMap<World, Map<BlockPos, Boolean>>());

    private final String registryId;
    private final Map<String, Property<?>> stateProperties = new LinkedHashMap<String, Property<?>>();

    public BlockCustom(String registryId, Settings settings)
    {
        super(settings);
        this.registryId = registryId;

        List<Property<?>> pending = PENDING_STATE_PROPERTIES.get();

        if (pending != null)
        {
            for (Property<?> property : pending)
            {
                this.stateProperties.put(property.getName(), property);
            }
        }
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder)
    {
        for (Property<?> property : collectProperties(PENDING_ROTATION_MODE.get(), PENDING_CAN_TILT.get(),
            PENDING_FORM.get(), PENDING_STATE_PROPERTIES.get()).values())
        {
            builder.add(property);
        }
    }

    private static java.util.LinkedHashMap<String, Property<?>> collectProperties(String mode, Boolean canTilt,
        String formName, List<Property<?>> pending)
    {
        java.util.LinkedHashMap<String, Property<?>> properties = new java.util.LinkedHashMap<String, Property<?>>();

        addProperty(properties, Properties.WATERLOGGED);

        CustomBlockForm form = CustomBlockForm.byName(formName);

        /* Free rotation is only a property of the basic full block. */
        if (form == CustomBlockForm.FULL)
        {
            if ("y_player".equals(mode) || "y_face".equals(mode))
            {
                addProperty(properties, Boolean.TRUE.equals(canTilt) ? Properties.FACING : Properties.HORIZONTAL_FACING);
            }
            else if ("du_player".equals(mode) || "du_face".equals(mode))
            {
                addProperty(properties, Properties.FACING);
            }
            else if ("log".equals(mode))
            {
                addProperty(properties, Properties.AXIS);
            }
        }

        if (form.usesHorizontalFacing())
        {
            addProperty(properties, Properties.HORIZONTAL_FACING);
        }

        if (form == CustomBlockForm.STAIRS)
        {
            addProperty(properties, Properties.BLOCK_HALF);
            addProperty(properties, Properties.STAIR_SHAPE);
        }
        else if (form == CustomBlockForm.DOOR)
        {
            addProperty(properties, Properties.DOUBLE_BLOCK_HALF);
            addProperty(properties, Properties.OPEN);
            addProperty(properties, Properties.DOOR_HINGE);
            addProperty(properties, Properties.POWERED);
        }
        else if (form.usesConnections())
        {
            addProperty(properties, Properties.NORTH);
            addProperty(properties, Properties.EAST);
            addProperty(properties, Properties.SOUTH);
            addProperty(properties, Properties.WEST);
        }

        if (pending != null)
        {
            for (Property<?> property : pending)
            {
                addProperty(properties, property);
            }
        }

        return properties;
    }

    /** Signature of the Minecraft properties a definition would create. */
    public static String schemaSignature(CustomBlockData data)
    {
        List<Property<?>> custom = createStateProperties(data);

        return signatureOf(collectProperties(data == null ? null : data.rotationMode,
            data != null && data.canTilt, data == null ? null : data.form, custom).values());
    }

    /** Signature of the properties currently registered on this block. */
    public String currentSchemaSignature()
    {
        return signatureOf(this.stateManager.getProperties());
    }

    private static String signatureOf(java.util.Collection<Property<?>> properties)
    {
        List<Property<?>> sorted = new ArrayList<Property<?>>(properties);
        sorted.sort((a, b) -> a.getName().compareTo(b.getName()));
        StringBuilder builder = new StringBuilder();

        for (Property<?> property : sorted)
        {
            if (builder.length() > 0)
            {
                builder.append('|');
            }

            builder.append(propertySignature(property));
        }

        return builder.toString();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static String propertySignature(Property<?> property)
    {
        List<String> values = new ArrayList<String>();

        for (Object value : property.getValues())
        {
            values.add(((Property) property).name((Comparable) value));
        }

        values.sort(String::compareTo);
        String combined = String.join(",", values);

        return property.getName() + "=" + combined;
    }

    /**
     * Rebuilds this block's state manager in place for a changed form,
     * rotation mode or custom state list. Old states stay valid for blocks
     * already present in the world; new states are appended to Block.STATE_IDS.
     */
    public void rebuildStateManager(CustomBlockData data)
    {
        List<Property<?>> custom = createStateProperties(data);
        java.util.Map<String, Property<?>> all = collectProperties(data.rotationMode, data.canTilt, data.form, custom);
        StateManager.Builder<Block, BlockState> builder = new StateManager.Builder<Block, BlockState>(this);

        for (Property<?> property : all.values())
        {
            builder.add(property);
        }

        StateManager<Block, BlockState> manager = builder.build(Block::getDefaultState, BlockState::new);

        ((mchorse.mappet.mixins.BlockStateManagerAccessor) this).mappet$setStateManager(manager);

        this.stateProperties.clear();

        for (Property<?> property : custom)
        {
            this.stateProperties.put(property.getName(), property);
        }

        this.setDefaultState(manager.getDefaultState());
        this.applyStateDefaults(data);

        for (BlockState state : manager.getStates())
        {
            if (Block.STATE_IDS.getRawId(state) < 0)
            {
                Block.STATE_IDS.add(state);
            }
        }
    }

    private static void addProperty(java.util.Map<String, Property<?>> properties, Property<?> property)
    {
        if (property != null)
        {
            properties.putIfAbsent(property.getName(), property);
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context)
    {
        BlockState state = super.getPlacementState(context);

        if (state == null)
        {
            state = this.getDefaultState();
        }

        CustomBlockData data = this.getDefinition();
        CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
        FluidState fluid = context.getWorld().getFluidState(context.getBlockPos());
        boolean water = canWaterlog(form, data) && fluid.isIn(FluidTags.WATER) && fluid.getLevel() == 8;

        state = state.with(Properties.WATERLOGGED, water);

        if (data != null)
        {
            if (form.isDoor())
            {
                World world = context.getWorld();
                BlockPos pos = context.getBlockPos();

                if (pos.getY() >= world.getTopY() - 1 || !world.getBlockState(pos.up()).canReplace(context))
                {
                    return null;
                }

                boolean powered = world.isReceivingRedstonePower(pos) || world.isReceivingRedstonePower(pos.up());
                Direction facing = context.getHorizontalPlayerFacing();

                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    state = state.with(Properties.HORIZONTAL_FACING, facing);
                }

                if (state.contains(Properties.DOUBLE_BLOCK_HALF))
                {
                    state = state.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
                }

                if (state.contains(Properties.OPEN))
                {
                    state = state.with(Properties.OPEN, powered);
                }

                if (state.contains(Properties.DOOR_HINGE))
                {
                    state = state.with(Properties.DOOR_HINGE, this.getDoorHinge(context));
                }

                if (state.contains(Properties.POWERED))
                {
                    state = state.with(Properties.POWERED, powered);
                }
            }
            else
            {
                if (form == CustomBlockForm.FULL)
                {
                    if (state.contains(Properties.FACING) && data.canTilt
                        && ("y_player".equals(data.rotationMode) || "y_face".equals(data.rotationMode)))
                    {
                        Direction facing;

                        if ("y_face".equals(data.rotationMode))
                        {
                            facing = context.getSide();
                        }
                        else
                        {
                            facing = context.getHorizontalPlayerFacing().getOpposite();

                            if (context.getPlayer() != null)
                            {
                                if (context.getPlayer().getPitch() < -45F) facing = Direction.UP;
                                else if (context.getPlayer().getPitch() > 45F) facing = Direction.DOWN;
                            }
                        }

                        state = state.with(Properties.FACING, facing);
                    }
                    else if (state.contains(Properties.HORIZONTAL_FACING)
                        && ("y_player".equals(data.rotationMode) || "y_face".equals(data.rotationMode)))
                    {
                        Direction facing = "y_face".equals(data.rotationMode) && context.getSide().getAxis().isHorizontal()
                            ? context.getSide() : context.getHorizontalPlayerFacing().getOpposite();

                        state = state.with(Properties.HORIZONTAL_FACING, facing);
                    }
                    else if (state.contains(Properties.FACING)
                        && ("du_player".equals(data.rotationMode) || "du_face".equals(data.rotationMode)))
                    {
                        state = state.with(Properties.FACING, context.getSide());
                    }
                    else if (state.contains(Properties.AXIS) && "log".equals(data.rotationMode))
                    {
                        state = state.with(Properties.AXIS, context.getSide().getAxis());
                    }
                }

                if (form.isStairs())
                {
                    if (state.contains(Properties.HORIZONTAL_FACING))
                    {
                        state = state.with(Properties.HORIZONTAL_FACING, context.getHorizontalPlayerFacing());
                    }

                    if (state.contains(Properties.BLOCK_HALF))
                    {
                        Direction side = context.getSide();
                        double hitY = context.getHitPos().y - context.getBlockPos().getY();
                        BlockHalf half = side == Direction.DOWN || side != Direction.UP && hitY > 0.5D
                            ? BlockHalf.TOP : BlockHalf.BOTTOM;

                        state = state.with(Properties.BLOCK_HALF, half);
                    }

                    if (state.contains(Properties.STAIR_SHAPE))
                    {
                        state = state.with(Properties.STAIR_SHAPE,
                            getStairsShape(state, context.getWorld(), context.getBlockPos()));
                    }
                }

                if (form.usesConnections())
                {
                    state = this.withConnections(state, context.getWorld(), context.getBlockPos(), form);
                }
            }

            if (!data.placeCondition.blocks.isEmpty() && !context.getWorld().isClient)
            {
                DataContext condition = CustomContentHelper.createContext(context.getWorld(), context.getBlockPos(),
                    context.getPlayer(), state, data);

                if (!data.placeCondition.execute(condition))
                {
                    return null;
                }
            }
        }

        return state;
    }

    /** Mirrors vanilla door hinge picking so double doors meet correctly. */
    private DoorHinge getDoorHinge(ItemPlacementContext context)
    {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        Direction facing = context.getHorizontalPlayerFacing();
        BlockPos upperPos = pos.up();
        Direction left = facing.rotateYCounterclockwise();
        BlockPos leftPos = pos.offset(left);
        BlockState leftState = world.getBlockState(leftPos);
        BlockPos upperLeftPos = upperPos.offset(left);
        BlockState upperLeftState = world.getBlockState(upperLeftPos);
        Direction right = facing.rotateYClockwise();
        BlockPos rightPos = pos.offset(right);
        BlockState rightState = world.getBlockState(rightPos);
        BlockPos upperRightPos = upperPos.offset(right);
        BlockState upperRightState = world.getBlockState(upperRightPos);
        int solid = (leftState.isFullCube(world, leftPos) ? -1 : 0)
            + (upperLeftState.isFullCube(world, upperLeftPos) ? -1 : 0)
            + (rightState.isFullCube(world, rightPos) ? 1 : 0)
            + (upperRightState.isFullCube(world, upperRightPos) ? 1 : 0);
        boolean leftDoor = leftState.isOf(this) && leftState.contains(Properties.DOUBLE_BLOCK_HALF)
            && leftState.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
        boolean rightDoor = rightState.isOf(this) && rightState.contains(Properties.DOUBLE_BLOCK_HALF)
            && rightState.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;

        if (leftDoor && !rightDoor)
        {
            return DoorHinge.RIGHT;
        }

        if (rightDoor && !leftDoor)
        {
            return DoorHinge.LEFT;
        }

        if (solid > 0)
        {
            return DoorHinge.RIGHT;
        }

        if (solid < 0)
        {
            return DoorHinge.LEFT;
        }

        int dx = facing.getOffsetX();
        int dz = facing.getOffsetZ();
        Vec3d hit = context.getHitPos();
        double localX = hit.x - pos.getX();
        double localZ = hit.z - pos.getZ();
        boolean rightHit = (dx < 0 && localZ < 0.5D) || (dx > 0 && localZ > 0.5D)
            || (dz < 0 && localX > 0.5D) || (dz > 0 && localX < 0.5D);

        return rightHit ? DoorHinge.RIGHT : DoorHinge.LEFT;
    }

    @Override
    public FluidState getFluidState(BlockState state)
    {
        return state.get(Properties.WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && CustomBlockForm.byName(data.form).isDoor()
            && state.contains(Properties.DOUBLE_BLOCK_HALF))
        {
            BlockPos downPos = pos.down();
            BlockState below = world.getBlockState(downPos);

            if (state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER)
            {
                return below.isSideSolidFullSquare(world, downPos, Direction.UP);
            }

            return below.isOf(this);
        }

        return super.canPlaceAt(state, world, pos);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
        WorldAccess world, BlockPos pos, BlockPos neighborPos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED))
            {
                world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
            }

            if (form.isStairs())
            {
                if (state.contains(Properties.STAIR_SHAPE) && direction.getAxis().isHorizontal())
                {
                    state = state.with(Properties.STAIR_SHAPE, getStairsShape(state, world, pos));
                }
            }
            else if (form.usesConnections())
            {
                BooleanProperty property = connectionProperty(direction);

                if (property != null && state.contains(property))
                {
                    state = state.with(property, canConnect(form, neighborState, direction, world, neighborPos));
                }
            }
            else if (form.isDoor() && state.contains(Properties.DOUBLE_BLOCK_HALF))
            {
                DoubleBlockHalf half = state.get(Properties.DOUBLE_BLOCK_HALF);

                if (direction.getAxis() == Direction.Axis.Y
                    && (half == DoubleBlockHalf.LOWER && direction == Direction.UP
                        || half == DoubleBlockHalf.UPPER && direction == Direction.DOWN))
                {
                    if (neighborState.isOf(this) && neighborState.contains(Properties.DOUBLE_BLOCK_HALF)
                        && neighborState.get(Properties.DOUBLE_BLOCK_HALF) != half)
                    {
                        if (state.contains(Properties.HORIZONTAL_FACING)
                            && neighborState.contains(Properties.HORIZONTAL_FACING))
                        {
                            state = state.with(Properties.HORIZONTAL_FACING,
                                neighborState.get(Properties.HORIZONTAL_FACING));
                        }

                        if (neighborState.contains(Properties.OPEN))
                        {
                            state = state.with(Properties.OPEN, neighborState.get(Properties.OPEN));
                        }

                        if (neighborState.contains(Properties.DOOR_HINGE))
                        {
                            state = state.with(Properties.DOOR_HINGE, neighborState.get(Properties.DOOR_HINGE));
                        }

                        if (neighborState.contains(Properties.POWERED))
                        {
                            state = state.with(Properties.POWERED, neighborState.get(Properties.POWERED));
                        }

                        return state;
                    }

                    return Blocks.AIR.getDefaultState();
                }

                if (half == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canPlaceAt(world, pos))
                {
                    return Blocks.AIR.getDefaultState();
                }
            }
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    /** Updates neighbour-dependent state after a live schema migration. */
    public BlockState updateMigratedState(BlockState state, WorldAccess world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return state;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isStairs() && state.contains(Properties.STAIR_SHAPE))
        {
            state = state.with(Properties.STAIR_SHAPE, getStairsShape(state, world, pos));
        }
        else if (form.usesConnections())
        {
            state = this.withConnections(state, world, pos, form);
        }

        return state;
    }

    /** True when this block is configured as vanilla-compatible stairs. */
    public boolean isStairsDefinition()
    {
        CustomBlockData data = this.getDefinition();

        return data != null && CustomBlockForm.byName(data.form).isStairs();
    }

    private static boolean canWaterlog(CustomBlockForm form, CustomBlockData data)
    {
        return form != CustomBlockForm.FULL || (data != null && data.waterlogged);
    }

    private static BooleanProperty connectionProperty(Direction direction)
    {
        return switch (direction)
        {
            case NORTH -> Properties.NORTH;
            case EAST -> Properties.EAST;
            case SOUTH -> Properties.SOUTH;
            case WEST -> Properties.WEST;
            default -> null;
        };
    }

    private BlockState withConnections(BlockState state, WorldAccess world, BlockPos pos, CustomBlockForm form)
    {
        for (Direction direction : Direction.values())
        {
            if (!direction.getAxis().isHorizontal())
            {
                continue;
            }

            BooleanProperty property = connectionProperty(direction);

            if (property != null && state.contains(property))
            {
                BlockPos neighborPos = pos.offset(direction);

                state = state.with(property,
                    canConnect(form, world.getBlockState(neighborPos), direction, world, neighborPos));
            }
        }

        return state;
    }

    private boolean canConnect(CustomBlockForm form, BlockState neighbor, Direction direction, WorldAccess world,
        BlockPos neighborPos)
    {
        if (neighbor == null || neighbor.isAir())
        {
            return false;
        }

        Block block = neighbor.getBlock();
        boolean solid = neighbor.isSideSolidFullSquare(world, neighborPos, direction.getOpposite());

        if (form == CustomBlockForm.FENCE)
        {
            if (block instanceof BlockCustom custom)
            {
                CustomBlockData otherData = custom.getDefinition();

                if (otherData != null && CustomBlockForm.byName(otherData.form) == CustomBlockForm.FENCE)
                {
                    return true;
                }
            }

            if (block instanceof FenceBlock)
            {
                return true;
            }

            if (block instanceof FenceGateBlock && FenceGateBlock.canWallConnect(neighbor, direction))
            {
                return true;
            }

            return !Block.cannotConnect(neighbor) && solid;
        }

        if (form == CustomBlockForm.WALL)
        {
            if (block instanceof BlockCustom custom)
            {
                CustomBlockData otherData = custom.getDefinition();

                if (otherData != null && CustomBlockForm.byName(otherData.form) == CustomBlockForm.WALL)
                {
                    return true;
                }
            }

            if (block instanceof FenceGateBlock && FenceGateBlock.canWallConnect(neighbor, direction))
            {
                return true;
            }

            if (block instanceof WallBlock || block instanceof net.minecraft.block.PaneBlock)
            {
                return true;
            }

            return !Block.cannotConnect(neighbor) && solid;
        }

        return solid;
    }

    @Override
    public boolean canFillWithFluid(BlockView world, BlockPos pos, BlockState state, Fluid fluid)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && canWaterlog(CustomBlockForm.byName(data.form), data)
            && !state.get(Properties.WATERLOGGED) && fluid.isIn(FluidTags.WATER);
    }

    /** Builds Minecraft state properties from the definition, safely ignoring invalid entries. */
    public static List<Property<?>> createStateProperties(CustomBlockData data)
    {
        List<Property<?>> result = new ArrayList<Property<?>>();

        if (data == null)
        {
            return result;
        }

        Set<String> names = new HashSet<String>();
        int combinations = 1;

        for (StatePropertyData state : data.states)
        {
            state.normalize();

            if (result.size() >= StatePropertyData.MAX_PROPERTIES || "waterlogged".equals(state.name)
                || !names.add(state.name))
            {
                continue;
            }

            int count = state.getValueCount();

            if (combinations * count > StatePropertyData.MAX_COMBINATIONS)
            {
                continue;
            }

            Property<?> property = null;

            if ("logic".equals(state.type))
            {
                property = BooleanProperty.of(state.name);
            }
            else if ("integer".equals(state.type))
            {
                property = IntProperty.of(state.name, state.min, state.max);
            }
            else
            {
                List<String> values = state.getEnumValues();

                if (!values.isEmpty())
                {
                    property = new StringStateProperty(state.name, values);
                }
            }

            if (property != null)
            {
                result.add(property);
                combinations *= count;
            }
        }

        return result;
    }

    /** Applies configured default values to the block's default state. */
    public void applyStateDefaults(CustomBlockData data)
    {
        if (data == null)
        {
            return;
        }

        BlockState state = this.getDefaultState();

        /* Keep the fallback state sane when old chunks miss a property. */
        if (state.contains(Properties.WATERLOGGED))
        {
            state = state.with(Properties.WATERLOGGED, false);
        }

        if (state.contains(Properties.FACING) && state.get(Properties.FACING) != Direction.NORTH)
        {
            state = state.with(Properties.FACING, Direction.NORTH);
        }

        if (state.contains(Properties.AXIS))
        {
            state = state.with(Properties.AXIS, Direction.Axis.Y);
        }

        if (state.contains(Properties.BLOCK_HALF))
        {
            state = state.with(Properties.BLOCK_HALF, BlockHalf.BOTTOM);
        }

        if (state.contains(Properties.STAIR_SHAPE))
        {
            state = state.with(Properties.STAIR_SHAPE, StairShape.STRAIGHT);
        }

        if (state.contains(Properties.DOUBLE_BLOCK_HALF))
        {
            state = state.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        }

        if (state.contains(Properties.OPEN))
        {
            state = state.with(Properties.OPEN, false);
        }

        if (state.contains(Properties.DOOR_HINGE))
        {
            state = state.with(Properties.DOOR_HINGE, DoorHinge.LEFT);
        }

        if (state.contains(Properties.POWERED))
        {
            state = state.with(Properties.POWERED, false);
        }

        if (state.contains(Properties.NORTH))
        {
            state = state.with(Properties.NORTH, false);
        }

        if (state.contains(Properties.EAST))
        {
            state = state.with(Properties.EAST, false);
        }

        if (state.contains(Properties.SOUTH))
        {
            state = state.with(Properties.SOUTH, false);
        }

        if (state.contains(Properties.WEST))
        {
            state = state.with(Properties.WEST, false);
        }

        for (StatePropertyData configured : data.states)
        {
            Property<?> property = this.stateManager.getProperty(configured.name);

            if (property == null)
            {
                continue;
            }

            state = applyValue(state, property, configured.defaultValue);
        }

        this.setDefaultState(state);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState applyValue(BlockState state, Property property, String rawValue)
    {
        try
        {
            Optional parsed = property.parse(rawValue);

            if (parsed.isPresent())
            {
                return state.with(property, (Comparable) parsed.get());
            }
        }
        catch (Exception ignored)
        {
        }

        return state;
    }

    public String getRegistryId()
    {
        return this.registryId;
    }

    public CustomBlockData getDefinition()
    {
        return CustomContentHelper.getBlockByRegistryId(this.registryId);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.blockEntity || Mappet.customBlockTile == null)
        {
            return null;
        }

        return new TileCustomBlock(pos, state);
    }

    @Override
    public boolean hasComparatorOutput(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.blockEntity && data.entityInventory && data.entityComparator;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.blockEntity || !data.entityComparator)
        {
            return 0;
        }

        if (world == null || !(world.getBlockEntity(pos) instanceof TileCustomBlock tile))
        {
            return 0;
        }

        return data.entityInventory
            ? ScreenHandler.calculateComparatorOutput((net.minecraft.inventory.Inventory) tile) : 0;
    }

    /** Map color preset selected in the advanced properties tab. */
    public static net.minecraft.block.MapColor resolveMapColor(String key)
    {
        if ("stone_gray".equals(key))
        {
            return net.minecraft.block.MapColor.STONE_GRAY;
        }

        if ("grass_green".equals(key))
        {
            return net.minecraft.block.MapColor.GREEN;
        }

        if ("wood_brown".equals(key))
        {
            return net.minecraft.block.MapColor.OAK_TAN;
        }

        if ("sand_yellow".equals(key))
        {
            return net.minecraft.block.MapColor.PALE_YELLOW;
        }

        if ("metal_blue".equals(key))
        {
            return net.minecraft.block.MapColor.LIGHT_BLUE_GRAY;
        }

        if ("red".equals(key))
        {
            return net.minecraft.block.MapColor.RED;
        }

        if ("black".equals(key))
        {
            return net.minecraft.block.MapColor.BLACK;
        }

        return net.minecraft.block.MapColor.STONE_GRAY;
    }

    @Override
    public boolean canReplace(BlockState state, ItemPlacementContext context)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.replaceable ? true : super.canReplace(state, context);
    }

    @Override
    public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state, boolean isClient)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.boneMeal)
        {
            return false;
        }

        if (!isClient && world instanceof World actual && !data.boneMealCondition.blocks.isEmpty())
        {
            return data.boneMealCondition.execute(CustomContentHelper.createContext(actual, pos, null, state, data));
        }

        return true;
    }

    @Override
    public boolean canGrow(World world, Random random, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.boneMeal)
        {
            return false;
        }

        if (!world.isClient && !data.boneMealCondition.blocks.isEmpty())
        {
            DataContext context = CustomContentHelper.createContext(world, pos, null, state, data);

            return data.boneMealCondition.execute(context);
        }

        return true;
    }

    @Override
    public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.boneMeal)
        {
            if (!data.boneMealCondition.blocks.isEmpty())
            {
                DataContext context = CustomContentHelper.createContext(world, pos, null, state, data);

                if (!data.boneMealCondition.execute(context))
                {
                    return;
                }
            }

            FacadeBlockSupport.fireEvent(data.triggerBonemeal, world, pos, null, null, null, state);
        }
    }

    @Override
    public boolean hasRandomTicks(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.randomTick;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.randomTick)
        {
            FacadeBlockSupport.fireEvent(data.triggerRandomTick, world, pos, null, null, null, state);
        }
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify)
    {
        super.onBlockAdded(state, world, pos, oldState, notify);

        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null)
            {
                this.scheduleNext(world, pos, data);
            }
        }
    }

    private void scheduleNext(World world, BlockPos pos, CustomBlockData data)
    {
        if (data.tickRate <= 0 && !data.gravity)
        {
            return;
        }

        int delay = data.tickRate > 0 ? data.tickRate : 2;

        if (data.gravity)
        {
            delay = Math.min(delay, 2);
        }

        world.scheduleBlockTick(pos, this, Math.max(1, delay));
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos neighborPos,
        boolean moved)
    {
        super.neighborUpdate(state, world, pos, neighborBlock, neighborPos, moved);

        if (world.isClient)
        {
            return;
        }

        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return;
        }

        FacadeBlockSupport.fireEvent(data.triggerNeighborChanged, world, pos, null, null, null, state);
        this.scheduleNext(world, pos, data);

        boolean powered = world.isReceivingRedstonePower(pos);
        Map<BlockPos, Boolean> positions = POWERED.get(world);

        if (positions == null)
        {
            positions = new HashMap<BlockPos, Boolean>();
            POWERED.put(world, positions);
        }

        boolean previous = Boolean.TRUE.equals(positions.get(pos));

        if (powered != previous)
        {
            positions.put(pos, powered);
            FacadeBlockSupport.fireEvent(powered ? data.triggerRedstoneOn : data.triggerRedstoneOff,
                world, pos, null, null, null, state);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isDoor() && state.contains(Properties.POWERED) && state.contains(Properties.DOUBLE_BLOCK_HALF))
        {
            DoubleBlockHalf half = state.get(Properties.DOUBLE_BLOCK_HALF);
            BlockPos partnerPos = half == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
            boolean doorPowered = powered || world.isReceivingRedstonePower(partnerPos);
            boolean wasPowered = state.get(Properties.POWERED);

            if (neighborBlock != this && doorPowered != wasPowered)
            {
                world.setBlockState(pos,
                    state.with(Properties.POWERED, doorPowered).with(Properties.OPEN, doorPowered),
                    Block.NOTIFY_ALL);
            }
        }
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || world.getBlockState(pos).getBlock() != this)
        {
            return;
        }

        if (data.gravity && world.getBlockState(pos.down()).isAir())
        {
            if (data.blockEntity && data.entityInventory && data.entityDropInventory
                && world.getBlockEntity(pos) instanceof TileCustomBlock tile)
            {
                tile.dropInventory(world, pos);
            }

            FallingBlockEntity.spawnFromBlock(world, pos, state);
            return;
        }

        if (data.tickRate > 0)
        {
            FacadeBlockSupport.fireEvent(data.triggerTickUpdate, world, pos, null, null, null, state);
        }

        this.scheduleNext(world, pos, data);
    }

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity)
    {
        super.onSteppedOn(world, pos, state, entity);

        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null)
            {
                PlayerEntity player = entity instanceof PlayerEntity found ? found : null;

                FacadeBlockSupport.fireEvent(data.triggerEntityWalk, world, pos, player, null, null, state);
            }
        }
    }

    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity)
    {
        super.onEntityCollision(state, world, pos, entity);

        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null)
            {
                PlayerEntity player = entity instanceof PlayerEntity found ? found : null;

                FacadeBlockSupport.fireEvent(data.triggerEntityCollision, world, pos, player, null, null, state);
            }
        }
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockHitResult hit, ProjectileEntity projectile)
    {
        if (!world.isClient && hit != null)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null)
            {
                PlayerEntity player = projectile != null && projectile.getOwner() instanceof PlayerEntity found
                    ? found : null;

                FacadeBlockSupport.fireEvent(data.triggerProjectileHit, world, hit.getBlockPos(), player,
                    null, hit.getSide(), state);
            }
        }
    }

    @Override
    public void onDestroyedByExplosion(World world, BlockPos pos, Explosion explosion)
    {
        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null)
            {
                if (data.entityDropInventory && world.getBlockEntity(pos) instanceof TileCustomBlock tile)
                {
                    tile.dropInventory(world, pos);
                }

                FacadeBlockSupport.fireEvent(data.triggerExplosion, world, pos, null, null, null,
                    world.getBlockState(pos));
            }
        }
    }

    @Override
    public MutableText getName()
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.name != null && !data.name.isEmpty() ? Text.literal(data.name) : super.getName();
    }

    @Override
    public float getHardness()
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.getHardness();
        }

        return data.unbreakable ? -1F : (float) data.hardness;
    }

    @Override
    public float getBlastResistance()
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.getBlastResistance();
        }

        return data.unbreakable ? 3600000F : (float) data.resistance;
    }

    @Override
    public BlockSoundGroup getSoundGroup(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            BlockSoundGroup fallback = super.getSoundGroup(state);
            BlockSoundGroup base = fallback;

            if (data.sound != null && !data.sound.isEmpty())
            {
                base = CustomContentHelper.soundGroup(data.sound);
            }

            boolean custom = data.sound != null && !data.sound.isEmpty()
                || hasSound(data.soundBreak) || hasSound(data.soundStep) || hasSound(data.soundPlace)
                || hasSound(data.soundHit) || hasSound(data.soundFall);

            if (custom)
            {
                return new BlockSoundGroup(1F, 1F,
                    resolveSound(data.soundBreak, base.getBreakSound()),
                    resolveSound(data.soundStep, base.getStepSound()),
                    resolveSound(data.soundPlace, base.getPlaceSound()),
                    resolveSound(data.soundHit, base.getHitSound()),
                    resolveSound(data.soundFall, base.getFallSound()));
            }
        }

        return super.getSoundGroup(state);
    }

    private static boolean hasSound(String id)
    {
        return id != null && !id.isEmpty();
    }

    private static net.minecraft.sound.SoundEvent resolveSound(String id, net.minecraft.sound.SoundEvent fallback)
    {
        if (id == null || id.isEmpty())
        {
            return fallback;
        }

        Identifier identifier = Identifier.tryParse(id);

        return identifier == null ? fallback : net.minecraft.sound.SoundEvent.of(identifier);
    }

    @Override
    public float getSlipperiness()
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? (float) data.slipperiness : super.getSlipperiness();
    }

    @Override
    public float getVelocityMultiplier()
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? (float) data.speedFactor : super.getVelocityMultiplier();
    }

    @Override
    public float getJumpVelocityMultiplier()
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? (float) data.jumpFactor : super.getJumpVelocityMultiplier();
    }

    @Override
    public int getOpacity(BlockState state, BlockView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? Math.max(0, Math.min(15, data.lightOpacity)) : super.getOpacity(state, world, pos);
    }

    @Override
    public boolean emitsRedstonePower(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.emitsRedstone;
    }

    @Override
    public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.emitsRedstone ? Math.max(0, Math.min(15, data.redstonePower)) : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.emitsRedstone ? Math.max(0, Math.min(15, data.redstonePower)) : 0;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.getOutlineShape(state, world, pos, context);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form == CustomBlockForm.FULL && data.customHitbox)
        {
            return CustomContentHelper.hitboxShape(data);
        }

        return this.formShape(state, data, false);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.getCollisionShape(state, world, pos, context);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form == CustomBlockForm.FULL)
        {
            if (!data.collidable)
            {
                return VoxelShapes.empty();
            }

            if (data.customHitbox)
            {
                return CustomContentHelper.hitboxShape(data);
            }
        }

        return this.formShape(state, data, true);
    }

    private VoxelShape formShape(BlockState state, CustomBlockData data, boolean collision)
    {
        CustomBlockForm form = CustomBlockForm.byName(data.form);

        switch (form)
        {
            case SLAB:
                return VoxelShapes.cuboid(0D, 0D, 0D, 1D, 0.5D, 1D);
            case SLAB_TOP:
                return VoxelShapes.cuboid(0D, 0.5D, 0D, 1D, 1D, 1D);
            case STAIRS:
                return this.stairsShape(state);
            case FENCE:
                return this.fenceShape(state, collision);
            case WALL:
                return this.wallShape(state);
            case DOOR:
                return this.doorShape(state);
            default:
                return VoxelShapes.fullCube();
        }
    }

    private static Direction horizontalFacing(BlockState state)
    {
        Direction facing = null;

        if (state.contains(Properties.HORIZONTAL_FACING))
        {
            facing = state.get(Properties.HORIZONTAL_FACING);
        }
        else if (state.contains(Properties.FACING))
        {
            facing = state.get(Properties.FACING);
        }

        return facing == null || !facing.getAxis().isHorizontal() ? Direction.NORTH : facing;
    }

    private static boolean isStairsState(BlockState state)
    {
        if (state == null)
        {
            return false;
        }

        if (state.getBlock() instanceof StairsBlock)
        {
            return true;
        }

        return state.getBlock() instanceof BlockCustom custom && custom.isStairsDefinition();
    }

    private static StairShape getStairsShape(BlockState state, BlockView world, BlockPos pos)
    {
        Direction facing = horizontalFacing(state);
        BlockState front = world.getBlockState(pos.offset(facing));

        if (isStairsState(front) && front.get(Properties.BLOCK_HALF) == state.get(Properties.BLOCK_HALF))
        {
            Direction frontFacing = horizontalFacing(front);

            if (frontFacing.getAxis() != facing.getAxis()
                && isDifferentStairsOrientation(state, world, pos, frontFacing.getOpposite()))
            {
                return frontFacing == facing.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT;
            }
        }

        BlockState back = world.getBlockState(pos.offset(facing.getOpposite()));

        if (isStairsState(back) && back.get(Properties.BLOCK_HALF) == state.get(Properties.BLOCK_HALF))
        {
            Direction backFacing = horizontalFacing(back);

            if (backFacing.getAxis() != facing.getAxis()
                && isDifferentStairsOrientation(state, world, pos, backFacing))
            {
                return backFacing == facing.rotateYCounterclockwise() ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT;
            }
        }

        return StairShape.STRAIGHT;
    }

    private static boolean isDifferentStairsOrientation(BlockState state, BlockView world, BlockPos pos, Direction direction)
    {
        BlockState neighbor = world.getBlockState(pos.offset(direction));

        if (!isStairsState(neighbor))
        {
            return true;
        }

        return horizontalFacing(neighbor) != horizontalFacing(state)
            || neighbor.get(Properties.BLOCK_HALF) != state.get(Properties.BLOCK_HALF);
    }

    private static VoxelShape directionHalf(Direction direction, double y1, double y2)
    {
        return switch (direction)
        {
            case EAST -> VoxelShapes.cuboid(0.5D, y1, 0D, 1D, y2, 1D);
            case WEST -> VoxelShapes.cuboid(0D, y1, 0D, 0.5D, y2, 1D);
            case SOUTH -> VoxelShapes.cuboid(0D, y1, 0.5D, 1D, y2, 1D);
            default -> VoxelShapes.cuboid(0D, y1, 0D, 1D, y2, 0.5D);
        };
    }

    private static VoxelShape cornerShape(Direction a, Direction b, double y1, double y2)
    {
        double x1 = 0D, x2 = 1D, z1 = 0D, z2 = 1D;

        for (Direction direction : new Direction[] {a, b})
        {
            switch (direction)
            {
                case EAST -> x1 = 0.5D;
                case WEST -> x2 = 0.5D;
                case SOUTH -> z1 = 0.5D;
                case NORTH -> z2 = 0.5D;
                default -> {}
            }
        }

        return VoxelShapes.cuboid(x1, y1, z1, x2, y2, z2);
    }

    private VoxelShape stairsShape(BlockState state)
    {
        Direction facing = horizontalFacing(state);
        boolean top = state.contains(Properties.BLOCK_HALF) && state.get(Properties.BLOCK_HALF) == BlockHalf.TOP;
        double baseMin = top ? 0.5D : 0D;
        double baseMax = top ? 1D : 0.5D;
        double stepMin = top ? 0D : 0.5D;
        double stepMax = top ? 0.5D : 1D;
        StairShape shape = state.contains(Properties.STAIR_SHAPE)
            ? state.get(Properties.STAIR_SHAPE) : StairShape.STRAIGHT;
        Direction left = facing.rotateYCounterclockwise();
        Direction right = facing.rotateYClockwise();
        VoxelShape result = VoxelShapes.cuboid(0D, baseMin, 0D, 1D, baseMax, 1D);

        switch (shape)
        {
            case INNER_LEFT -> result = VoxelShapes.union(result,
                VoxelShapes.union(directionHalf(facing, stepMin, stepMax), directionHalf(left, stepMin, stepMax)));
            case INNER_RIGHT -> result = VoxelShapes.union(result,
                VoxelShapes.union(directionHalf(facing, stepMin, stepMax), directionHalf(right, stepMin, stepMax)));
            case OUTER_LEFT -> result = VoxelShapes.union(result,
                cornerShape(facing, left, stepMin, stepMax));
            case OUTER_RIGHT -> result = VoxelShapes.union(result,
                cornerShape(facing, right, stepMin, stepMax));
            default -> result = VoxelShapes.union(result, directionHalf(facing, stepMin, stepMax));
        }

        return result;
    }

    private VoxelShape fenceShape(BlockState state, boolean collision)
    {
        double height = collision ? 1.5D : 1D;
        double thickness1 = 6D / 16D;
        double thickness2 = 10D / 16D;
        VoxelShape shape = VoxelShapes.cuboid(thickness1, 0D, thickness1, thickness2, height, thickness2);

        for (Direction direction : Direction.values())
        {
            if (!direction.getAxis().isHorizontal())
            {
                continue;
            }

            BooleanProperty property = connectionProperty(direction);

            if (property == null || !state.contains(property) || !state.get(property))
            {
                continue;
            }

            VoxelShape arm = switch (direction)
            {
                case NORTH -> VoxelShapes.cuboid(thickness1, 0D, 0D, thickness2, height, thickness1);
                case SOUTH -> VoxelShapes.cuboid(thickness1, 0D, thickness2, thickness2, height, 1D);
                case WEST -> VoxelShapes.cuboid(0D, 0D, thickness1, thickness1, height, thickness2);
                default -> VoxelShapes.cuboid(thickness2, 0D, thickness1, 1D, height, thickness2);
            };

            shape = VoxelShapes.union(shape, arm);
        }

        return shape;
    }

    private VoxelShape wallShape(BlockState state)
    {
        VoxelShape shape = VoxelShapes.cuboid(4D / 16D, 0D, 4D / 16D, 12D / 16D, 1D, 12D / 16D);

        for (Direction direction : Direction.values())
        {
            if (!direction.getAxis().isHorizontal())
            {
                continue;
            }

            BooleanProperty property = connectionProperty(direction);

            if (property == null || !state.contains(property) || !state.get(property))
            {
                continue;
            }

            if (direction == Direction.NORTH)
            {
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(5D / 16D, 0D, 0D, 11D / 16D, 14D / 16D, 8D / 16D));
            }
            else if (direction == Direction.SOUTH)
            {
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(5D / 16D, 0D, 8D / 16D, 11D / 16D, 14D / 16D, 1D));
            }
            else if (direction == Direction.WEST)
            {
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(0D, 0D, 5D / 16D, 8D / 16D, 14D / 16D, 11D / 16D));
            }
            else
            {
                shape = VoxelShapes.union(shape, VoxelShapes.cuboid(8D / 16D, 0D, 5D / 16D, 1D, 14D / 16D, 11D / 16D));
            }
        }

        return shape;
    }

    private VoxelShape doorShape(BlockState state)
    {
        Direction edge = horizontalFacing(state).getOpposite();
        boolean open = state.contains(Properties.OPEN) && state.get(Properties.OPEN);
        DoorHinge hinge = state.contains(Properties.DOOR_HINGE) ? state.get(Properties.DOOR_HINGE) : DoorHinge.LEFT;

        if (open)
        {
            edge = hinge == DoorHinge.RIGHT ? edge.rotateYCounterclockwise() : edge.rotateYClockwise();
        }

        switch (edge)
        {
            case NORTH:
                return VoxelShapes.cuboid(0D, 0D, 0D, 1D, 1D, 3D / 16D);
            case WEST:
                return VoxelShapes.cuboid(0D, 0D, 0D, 3D / 16D, 1D, 1D);
            case EAST:
                return VoxelShapes.cuboid(13D / 16D, 0D, 0D, 1D, 1D, 1D);
            default:
                return VoxelShapes.cuboid(0D, 0D, 13D / 16D, 1D, 1D, 1D);
        }
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.creativePickItem != null && !data.creativePickItem.isEmpty())
        {
            Identifier id = Identifier.tryParse(data.creativePickItem);

            if (id != null)
            {
                Item item = Registries.ITEM.get(id);

                if (item != null && item != Items.AIR)
                {
                    return new ItemStack(item);
                }
            }
        }

        return new ItemStack(CustomContentHelper.itemFor(this.registryId));
    }

    private static boolean canHarvest(PlayerEntity player, CustomBlockData data)
    {
        if (player == null)
        {
            return false;
        }

        ItemStack held = player.getMainHandStack();

        if (held.isEmpty())
        {
            return false;
        }

        Item item = held.getItem();
        String tool = data.tool == null ? "Not specified" : data.tool;

        if ("pickaxe".equals(tool) && !(item instanceof PickaxeItem))
        {
            return false;
        }

        if ("axe".equals(tool) && !(item instanceof AxeItem))
        {
            return false;
        }

        if ("shovel".equals(tool) && !(item instanceof ShovelItem))
        {
            return false;
        }

        if ("hoe".equals(tool) && !(item instanceof HoeItem))
        {
            return false;
        }

        int required = 0;

        if ("STONE".equals(data.toolTier))
        {
            required = 1;
        }
        else if ("IRON".equals(data.toolTier))
        {
            required = 2;
        }
        else if ("DIAMOND".equals(data.toolTier))
        {
            required = 3;
        }

        if (required > 0)
        {
            String path = Registries.ITEM.getId(item).getPath();
            int level = path.contains("netherite") ? 4 : path.contains("diamond") ? 3
                : path.contains("iron") ? 2 : path.contains("stone") ? 1 : 0;

            return level >= required;
        }

        return true;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        super.onPlaced(world, pos, state, placer, stack);

        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();
            PlayerEntity player = placer instanceof PlayerEntity found ? found : null;

            if (data != null && CustomBlockForm.byName(data.form).isDoor()
                && state.contains(Properties.DOUBLE_BLOCK_HALF)
                && state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER)
            {
                BlockPos upperPos = pos.up();
                BlockState upperState = state.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);

                if (world.getBlockState(upperPos).isReplaceable())
                {
                    world.setBlockState(upperPos, upperState, Block.NOTIFY_ALL);
                }
            }

            CustomContentHelper.fireEvent(data, true, false, false, false, world, pos, player, null, null, state);

            if (data != null)
            {
                FacadeBlockSupport.fireEvent(data.triggerPlacedByEntity, world, pos, player, null, null, state);
            }
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved)
    {
        if (!world.isClient && !state.isOf(newState.getBlock()))
        {
            if (world.getBlockEntity(pos) instanceof TileCustomBlock tile)
            {
                CustomBlockData data = this.getDefinition();

                if (data == null || data.entityDropInventory)
                {
                    tile.dropInventory(world, pos);
                }
            }

            synchronized (POWERED)
            {
                Map<BlockPos, Boolean> positions = POWERED.get(world);

                if (positions != null)
                {
                    positions.remove(pos);
                }
            }
        }

        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();
            CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
            BlockPos partnerPos = null;

            if (form.isDoor() && state.contains(Properties.DOUBLE_BLOCK_HALF))
            {
                DoubleBlockHalf half = state.get(Properties.DOUBLE_BLOCK_HALF);
                BlockPos candidate = half == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
                BlockState partner = world.getBlockState(candidate);

                if (partner.getBlock() == this && partner.contains(Properties.DOUBLE_BLOCK_HALF)
                    && partner.get(Properties.DOUBLE_BLOCK_HALF) != half)
                {
                    partnerPos = candidate;
                }
            }

            if (data != null && data.entityDropInventory)
            {
                if (world.getBlockEntity(pos) instanceof TileCustomBlock tile)
                {
                    tile.dropInventory(world, pos);
                }

                if (partnerPos != null && world.getBlockEntity(partnerPos) instanceof TileCustomBlock tile)
                {
                    tile.dropInventory(world, partnerPos);
                }
            }

            if (partnerPos != null)
            {
                world.removeBlock(partnerPos, false);
            }

            if (data != null && (player == null || !player.isCreative())
                && (!data.requiresTool || canHarvest(player, data)))
            {
                boolean dropAllowed = data.dropCondition.blocks.isEmpty()
                    || data.dropCondition.execute(CustomContentHelper.createContext(world, pos, player, state, data));

                if (dropAllowed)
                {
                    boolean dropped = false;

                    if (data.dropItem != null && !data.dropItem.isEmpty())
                    {
                        Identifier itemId = Identifier.tryParse(data.dropItem);

                        if (itemId != null)
                        {
                            Item item = Registries.ITEM.get(itemId);

                            if (item != null && item != Items.AIR)
                            {
                                int count = Math.max(0, Math.min(64, data.dropCount));

                                if (count > 0)
                                {
                                    Block.dropStack(world, pos, new ItemStack(item, count));
                                }

                                dropped = true;
                            }
                        }
                    }

                    if (!dropped && data.dropsSelf)
                    {
                        Block.dropStack(world, pos, new ItemStack(CustomContentHelper.itemFor(this.registryId)));
                    }
                }
            }

            CustomContentHelper.fireEvent(data, false, true, false, false, world, pos, player,
                Hand.MAIN_HAND, null, state);

            synchronized (POWERED)
            {
                Map<BlockPos, Boolean> positions = POWERED.get(world);

                if (positions != null)
                {
                    positions.remove(pos);
                }
            }
        }

        super.onBreak(world, pos, state, player);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
        BlockHitResult hit)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && CustomBlockForm.byName(data.form).isDoor() && state.contains(Properties.OPEN))
        {
            if (!world.isClient)
            {
                boolean open = !state.get(Properties.OPEN);
                BlockState toggled = state.with(Properties.OPEN, open);

                world.setBlockState(pos, toggled, Block.NOTIFY_ALL);
                CustomContentHelper.fireEvent(data, false, false, true, false, world, pos, player, hand,
                    hit == null ? null : hit.getSide(), toggled);
            }

            return ActionResult.SUCCESS;
        }

        if (!world.isClient && hand == Hand.MAIN_HAND)
        {
            CustomContentHelper.fireEvent(data, false, false, true, false, world, pos, player, hand,
                hit == null ? null : hit.getSide(), state);
        }

        return ActionResult.PASS;
    }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player)
    {
        if (!world.isClient)
        {
            CustomContentHelper.fireEvent(this.getDefinition(), false, false, false, true, world, pos, player,
                Hand.MAIN_HAND, null, state);
        }

        super.onBlockBreakStart(state, world, pos, player);
    }
}
