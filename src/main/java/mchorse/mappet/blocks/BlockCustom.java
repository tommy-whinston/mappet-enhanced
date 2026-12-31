package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.BlockDropData;
import mchorse.mappet.api.blocks.BoundingBoxData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomBlockManager;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.blocks.StringStateProperty;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.tile.TileCustomBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WoodType;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.enums.WallMountLocation;
import net.minecraft.block.enums.WallShape;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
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
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;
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
import java.util.concurrent.ConcurrentHashMap;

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
    public static final ThreadLocal<Boolean> PENDING_WATERLOGGED = new ThreadLocal<Boolean>();
    public static final ThreadLocal<Integer> PENDING_PLANT_STAGES = new ThreadLocal<Integer>();
    private final String registryId;
    private IntProperty plantStageProperty;
    private int plantStageMax;
    private final Map<String, Property<?>> stateProperties = new LinkedHashMap<String, Property<?>>();
    private final Map<BlockState, VoxelShape> outlineShapeCache = new ConcurrentHashMap<BlockState, VoxelShape>();
    private final Map<BlockState, VoxelShape> collisionShapeCache = new ConcurrentHashMap<BlockState, VoxelShape>();
    private final Map<BlockState, VoxelShape> cullingShapeCache = new ConcurrentHashMap<BlockState, VoxelShape>();
    private volatile String initializedCacheSignature;
    private volatile CustomBlockData cachedDefinition;
    private volatile int cachedDefinitionVersion = -1;
    private volatile BlockSoundGroup cachedSoundGroup;
    private volatile int cachedSoundVersion = -1;

    private static final WoodType GATE_WOOD_TYPE = WoodType.OAK;
    private static final ThreadLocal<BlockPos> SUPPRESSED_PLACE_TRIGGER = new ThreadLocal<BlockPos>();

    /**
     * Marks the position whose place triggers were already fired before the
     * block item actually placed the block (see BlockItemEventMixin).
     */
    public static void suppressPlaceTriggers(BlockPos pos)
    {
        SUPPRESSED_PLACE_TRIGGER.set(pos == null ? null : pos.toImmutable());
    }

    public static void clearSuppressedPlaceTriggers()
    {
        SUPPRESSED_PLACE_TRIGGER.remove();
    }

    private static boolean consumePlaceTriggerSuppression(BlockPos pos, boolean clear)
    {
        BlockPos suppressed = SUPPRESSED_PLACE_TRIGGER.get();

        if (suppressed != null && suppressed.equals(pos))
        {
            if (clear)
            {
                SUPPRESSED_PLACE_TRIGGER.remove();
            }

            return true;
        }

        return false;
    }

    public BlockCustom(String registryId, Settings settings)
    {
        super(settings);
        this.registryId = registryId;

        Property<?> stageProperty = this.stateManager.getProperty("stage");

        if (stageProperty instanceof IntProperty stage)
        {
            this.plantStageProperty = stage;
            this.plantStageMax = maxStage(stage);
        }

        List<Property<?>> pending = PENDING_STATE_PROPERTIES.get();

        if (pending != null)
        {
            for (Property<?> property : pending)
            {
                this.stateProperties.put(property.getName(), property);
            }
        }
    }

    private static int maxStage(IntProperty property)
    {
        int max = 0;

        for (int value : property.getValues())
        {
            if (value > max)
            {
                max = value;
            }
        }

        return max;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder)
    {
        Integer plantStages = PENDING_PLANT_STAGES.get();
        for (Property<?> property : collectProperties(PENDING_ROTATION_MODE.get(), PENDING_CAN_TILT.get(),
            PENDING_FORM.get(), PENDING_WATERLOGGED.get(), pendingOrEmpty(PENDING_STATE_PROPERTIES.get()),
            plantStages == null ? 1 : plantStages).values())
        {
            builder.add(property);
        }
    }

    private static List<Property<?>> pendingOrEmpty(List<Property<?>> pending)
    {
        return pending == null ? Collections.emptyList() : pending;
    }

    private static java.util.LinkedHashMap<String, Property<?>> collectProperties(String mode, Boolean canTilt,
        String formName, Boolean fullWaterlogged, List<Property<?>> pending, int plantStages)
    {
        java.util.LinkedHashMap<String, Property<?>> properties = new java.util.LinkedHashMap<String, Property<?>>();
        CustomBlockForm form = CustomBlockForm.byName(formName);

        /* Like MCreator/vanilla, waterlogged only exists on waterloggable bases. */
        boolean waterlogged = form == CustomBlockForm.FULL || form == CustomBlockForm.PLANT
            ? Boolean.TRUE.equals(fullWaterlogged) : form.isWaterloggable();

        if (waterlogged)
        {
            addProperty(properties, Properties.WATERLOGGED);
        }

        /* Free rotation is only a property of the basic full block (MCreator). */
        if (form == CustomBlockForm.FULL)
        {
            if ("y_player".equals(mode) || "y_face".equals(mode))
            {
                addProperty(properties, Properties.HORIZONTAL_FACING);

                if (Boolean.TRUE.equals(canTilt))
                {
                    addProperty(properties, Properties.WALL_MOUNT_LOCATION);
                }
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

        switch (form)
        {
            case STAIRS:
                addProperty(properties, Properties.BLOCK_HALF);
                addProperty(properties, Properties.STAIR_SHAPE);
                break;
            case SLAB:
                addProperty(properties, Properties.SLAB_TYPE);
                break;
            case FENCE:
            case PANE:
                addProperty(properties, Properties.NORTH);
                addProperty(properties, Properties.EAST);
                addProperty(properties, Properties.SOUTH);
                addProperty(properties, Properties.WEST);
                break;
            case WALL:
                addProperty(properties, Properties.UP);
                addProperty(properties, Properties.NORTH_WALL_SHAPE);
                addProperty(properties, Properties.EAST_WALL_SHAPE);
                addProperty(properties, Properties.SOUTH_WALL_SHAPE);
                addProperty(properties, Properties.WEST_WALL_SHAPE);
                break;
            case LEAVES:
                addProperty(properties, Properties.DISTANCE_1_7);
                addProperty(properties, Properties.PERSISTENT);
                break;
            case TRAPDOOR:
                addProperty(properties, Properties.BLOCK_HALF);
                addProperty(properties, Properties.OPEN);
                addProperty(properties, Properties.POWERED);
                break;
            case DOOR:
                addProperty(properties, Properties.DOUBLE_BLOCK_HALF);
                addProperty(properties, Properties.OPEN);
                addProperty(properties, Properties.DOOR_HINGE);
                addProperty(properties, Properties.POWERED);
                break;
            case FENCE_GATE:
                addProperty(properties, Properties.OPEN);
                addProperty(properties, Properties.POWERED);
                addProperty(properties, Properties.IN_WALL);
                break;
            case END_ROD:
                addProperty(properties, Properties.FACING);
                break;
            case PRESSURE_PLATE:
                addProperty(properties, Properties.POWERED);
                break;
            case BUTTON:
                addProperty(properties, Properties.WALL_MOUNT_LOCATION);
                addProperty(properties, Properties.POWERED);
                break;
            case PLANT:
                if (plantStages > 1)
                {
                    addProperty(properties, IntProperty.of("stage", 0, Math.min(7, plantStages - 1)));
                }
                break;
            default:
                break;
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
            data != null && data.canTilt, data == null ? null : data.form,
            data != null && data.waterlogged, custom, data == null ? 1 : data.plantStages).values());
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
        java.util.Map<String, Property<?>> all = collectProperties(data.rotationMode, data.canTilt, data.form,
            data.waterlogged, custom, data.plantStages);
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
        Property<?> stageProperty = manager.getProperty("stage");
        this.plantStageProperty = stageProperty instanceof IntProperty stage ? stage : null;
        this.plantStageMax = this.plantStageProperty == null ? 0 : maxStage(this.plantStageProperty);
        this.applyStateDefaults(data);
        this.outlineShapeCache.clear();
        this.collisionShapeCache.clear();
        this.cullingShapeCache.clear();
        this.initializeStateCaches();
    }

    /**
     * Registers missing states in the global state id list and initializes
     * their shape/fluid/random-tick caches (vanilla does this for built-in
     * blocks right after registration).
     */
    public void initializeStateCaches()
    {
        for (BlockState state : this.stateManager.getStates())
        {
            if (Block.STATE_IDS.getRawId(state) < 0)
            {
                Block.STATE_IDS.add(state);
            }

            state.initShapeCache();
        }

        CustomBlockData data = this.getDefinition();
        this.initializedCacheSignature = data == null ? null : cacheSignature(data);
    }

    /** Data fields that affect cached block state properties or visible flags. */
    public static String cacheSignature(CustomBlockData data)
    {
        if (data == null)
        {
            return "";
        }

        StringBuilder builder = new StringBuilder();

        builder.append(data.form).append('|').append(data.transparent).append('|').append(data.lightOpacity)
            .append('|').append(data.randomTick).append('|').append(data.flammability).append('|')
            .append(data.fireSpreadSpeed).append('|').append(data.material)
            .append('|').append(data.replaceable).append('|').append(data.luminance).append('|').append(data.mapColor)
            .append('|').append(data.randomOffset).append('|').append(data.disableOffset)
            .append('|').append(data.collidable).append('|')
            .append(data.customHitbox).append('|').append(data.hitboxPos1).append('|').append(data.hitboxPos2);

        for (BoundingBoxData box : data.boxes)
        {
            builder.append('|').append(box.minX).append(',').append(box.minY).append(',').append(box.minZ)
                .append(',').append(box.maxX).append(',').append(box.maxY).append(',').append(box.maxZ)
                .append(',').append(box.subtract);
        }

        return builder.toString();
    }

    public boolean refreshStateCachesIfChanged(CustomBlockData data)
    {
        String signature = cacheSignature(data);

        if (signature.equals(this.initializedCacheSignature))
        {
            return false;
        }

        this.outlineShapeCache.clear();
        this.collisionShapeCache.clear();
        this.cullingShapeCache.clear();
        this.initializeStateCaches();

        return true;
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
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        Direction side = context.getSide();
        FluidState fluid = world.getFluidState(pos);
        boolean water = canWaterlog(form, data) && fluid.getFluid() == Fluids.WATER;
        double hitY = context.getHitPos().y - pos.getY();

        if (state.contains(Properties.WATERLOGGED))
        {
            state = state.with(Properties.WATERLOGGED, water);
        }

        switch (form)
        {
            case SLAB:
                BlockState existing = world.getBlockState(pos);

                if (existing.isOf(this) && existing.contains(Properties.SLAB_TYPE))
                {
                    state = existing.with(Properties.SLAB_TYPE, SlabType.DOUBLE);

                    if (state.contains(Properties.WATERLOGGED))
                    {
                        state = state.with(Properties.WATERLOGGED, false);
                    }
                }
                else
                {
                    SlabType slabType = side == Direction.DOWN || (side != Direction.UP && hitY > 0.5D)
                        ? SlabType.TOP : SlabType.BOTTOM;

                    state = state.with(Properties.SLAB_TYPE, slabType);
                }
                break;

            case STAIRS:
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    state = state.with(Properties.HORIZONTAL_FACING, context.getHorizontalPlayerFacing());
                }

                if (state.contains(Properties.BLOCK_HALF))
                {
                    BlockHalf half = side == Direction.DOWN || (side != Direction.UP && hitY > 0.5D)
                        ? BlockHalf.TOP : BlockHalf.BOTTOM;

                    state = state.with(Properties.BLOCK_HALF, half);
                }

                if (state.contains(Properties.STAIR_SHAPE))
                {
                    state = state.with(Properties.STAIR_SHAPE, getStairsShape(state, world, pos));
                }
                break;

            case FENCE:
            case PANE:
                state = this.withConnections(state, world, pos, form);
                break;

            case WALL:
                state = this.getWallState(world, pos, state);
                break;

            case LEAVES:
                if (state.contains(Properties.PERSISTENT))
                {
                    state = state.with(Properties.PERSISTENT, true);
                }
                break;

            case TRAPDOOR:
                if (state.contains(Properties.HORIZONTAL_FACING) && state.contains(Properties.BLOCK_HALF))
                {
                    if (!context.canReplaceExisting() && side.getAxis().isHorizontal())
                    {
                        state = state.with(Properties.HORIZONTAL_FACING, side)
                            .with(Properties.BLOCK_HALF, hitY > 0.5D ? BlockHalf.TOP : BlockHalf.BOTTOM);
                    }
                    else
                    {
                        state = state.with(Properties.HORIZONTAL_FACING,
                                context.getHorizontalPlayerFacing().getOpposite())
                            .with(Properties.BLOCK_HALF, side == Direction.UP ? BlockHalf.BOTTOM : BlockHalf.TOP);
                    }

                    boolean powered = world.isReceivingRedstonePower(pos);

                    state = state.with(Properties.OPEN, powered).with(Properties.POWERED, powered);
                }
                break;

            case DOOR:
                if (pos.getY() >= world.getTopY() - 1 || !world.getBlockState(pos.up()).canReplace(context))
                {
                    return null;
                }

                boolean powered = world.isReceivingRedstonePower(pos) || world.isReceivingRedstonePower(pos.up());

                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    state = state.with(Properties.HORIZONTAL_FACING, context.getHorizontalPlayerFacing());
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
                break;

            case FENCE_GATE:
                boolean gatePowered = world.isReceivingRedstonePower(pos);
                Direction gateFacing = context.getHorizontalPlayerFacing();
                Direction.Axis gateAxis = gateFacing.getAxis();
                boolean inWall = gateAxis == Direction.Axis.Z
                    ? isWallState(world.getBlockState(pos.west())) || isWallState(world.getBlockState(pos.east()))
                    : isWallState(world.getBlockState(pos.north())) || isWallState(world.getBlockState(pos.south()));

                state = state.with(Properties.HORIZONTAL_FACING, gateFacing)
                    .with(Properties.OPEN, gatePowered)
                    .with(Properties.POWERED, gatePowered)
                    .with(Properties.IN_WALL, inWall);
                break;

            case END_ROD:
                /* Vanilla end rods chain end-to-end when placed against one. */
                BlockState rodNeighbor = world.getBlockState(pos.offset(side.getOpposite()));

                if (rodNeighbor.isOf(this) && rodNeighbor.contains(Properties.FACING)
                    && rodNeighbor.get(Properties.FACING) == side)
                {
                    state = state.with(Properties.FACING, side.getOpposite());
                }
                else
                {
                    state = state.with(Properties.FACING, side);
                }
                break;

            case BUTTON:
                BlockState placed = null;

                for (Direction direction : context.getPlacementDirections())
                {
                    BlockState candidate;

                    if (direction.getAxis() == Direction.Axis.Y)
                    {
                        candidate = state.with(Properties.WALL_MOUNT_LOCATION,
                                direction == Direction.UP ? WallMountLocation.CEILING : WallMountLocation.FLOOR)
                            .with(Properties.HORIZONTAL_FACING, context.getHorizontalPlayerFacing());
                    }
                    else
                    {
                        candidate = state.with(Properties.WALL_MOUNT_LOCATION, WallMountLocation.WALL)
                            .with(Properties.HORIZONTAL_FACING, direction.getOpposite());
                    }

                    if (candidate.canPlaceAt(world, pos))
                    {
                        placed = candidate;
                        break;
                    }
                }

                if (placed == null)
                {
                    return null;
                }

                state = placed;
                break;

            case FULL:
                if (data != null)
                {
                    String mode = data.rotationMode == null ? "none" : data.rotationMode;

                    if (("y_player".equals(mode) || "y_face".equals(mode))
                        && state.contains(Properties.HORIZONTAL_FACING))
                    {
                        Direction facing;

                        if (data.canTilt && state.contains(Properties.WALL_MOUNT_LOCATION))
                        {
                            /* MCreator: Y rotation from player side or clicked
                               block face, plus optional floor/wall/ceiling pitch. */
                            if ("y_player".equals(mode))
                            {
                                Direction look = context.getPlayerLookDirection();
                                WallMountLocation face = look == Direction.UP ? WallMountLocation.CEILING
                                    : look == Direction.DOWN ? WallMountLocation.FLOOR : WallMountLocation.WALL;

                                state = state.with(Properties.WALL_MOUNT_LOCATION, face);
                                facing = context.getHorizontalPlayerFacing().getOpposite();
                            }
                            else
                            {
                                Direction clickedSide = context.getSide();

                                if (clickedSide.getAxis().isVertical())
                                {
                                    state = state.with(Properties.WALL_MOUNT_LOCATION,
                                        clickedSide == Direction.UP ? WallMountLocation.FLOOR : WallMountLocation.CEILING);
                                    facing = context.getHorizontalPlayerFacing();
                                }
                                else
                                {
                                    state = state.with(Properties.WALL_MOUNT_LOCATION, WallMountLocation.WALL);
                                    facing = clickedSide;
                                }
                            }
                        }
                        else if ("y_face".equals(mode))
                        {
                            facing = context.getSide().getAxis().isHorizontal() ? context.getSide() : Direction.NORTH;
                        }
                        else
                        {
                            facing = context.getHorizontalPlayerFacing().getOpposite();
                        }

                        state = state.with(Properties.HORIZONTAL_FACING, facing);
                    }
                    else if (state.contains(Properties.FACING)
                        && ("du_player".equals(mode) || "du_face".equals(mode)))
                    {
                        Direction facing = "du_face".equals(mode) ? context.getSide()
                            : context.getPlayerLookDirection().getOpposite();

                        state = state.with(Properties.FACING, facing);
                    }
                    else if (state.contains(Properties.AXIS) && "log".equals(mode))
                    {
                        state = state.with(Properties.AXIS, context.getSide().getAxis());
                    }
                }
                break;

            default:
                break;
        }

        if (data != null && !data.placeCondition.blocks.isEmpty() && !world.isClient)
        {
            DataContext condition = CustomContentHelper.createContext(world, pos, context.getPlayer(), state, data);

            if (!data.placeCondition.execute(condition))
            {
                return null;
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

        if ((leftDoor && !rightDoor) || solid > 0)
        {
            return DoorHinge.RIGHT;
        }

        if ((rightDoor && !leftDoor) || solid < 0)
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
        if (state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED))
        {
            return Fluids.WATER.getStill(false);
        }

        return super.getFluidState(state);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();
        boolean supported = super.canPlaceAt(state, world, pos);

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isDoor() && state.contains(Properties.DOUBLE_BLOCK_HALF))
            {
                BlockPos downPos = pos.down();
                BlockState below = world.getBlockState(downPos);

                if (state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER)
                {
                    supported = below.isSideSolidFullSquare(world, downPos, Direction.UP);
                }
                else
                {
                    supported = below.isOf(this) && below.contains(Properties.DOUBLE_BLOCK_HALF)
                        && below.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
                }
            }
            else if (form.isPressurePlate())
            {
                BlockPos downPos = pos.down();

                supported = Block.hasTopRim(world, downPos)
                    || Block.sideCoversSmallSquare(world, downPos, Direction.UP);
            }
            else if (form.isPlant())
            {
                BlockPos downPos = pos.down();
                BlockState below = world.getBlockState(downPos);

                if (!data.plantSoils.isEmpty())
                {
                    Identifier belowId = Registries.BLOCK.getId(below.getBlock());
                    supported = false;

                    for (String soil : data.plantSoils)
                    {
                        if (soil == null || soil.isEmpty())
                        {
                            continue;
                        }

                        if (soil.startsWith("#"))
                        {
                            Identifier tagId = Identifier.tryParse(soil.substring(1));

                            if (tagId != null && below.isIn(net.minecraft.registry.tag.TagKey.of(
                                net.minecraft.registry.RegistryKeys.BLOCK, tagId)))
                            {
                                supported = true;
                                break;
                            }
                        }
                        else if (soil.equals(belowId.toString()))
                        {
                            supported = true;
                            break;
                        }
                    }
                }
                else
                {
                    supported = below.isSideSolidFullSquare(world, downPos, Direction.UP)
                        && !below.isOf(Blocks.MAGMA_BLOCK);
                }
            }
            else if (form.isButton() && state.contains(Properties.WALL_MOUNT_LOCATION)
                && state.contains(Properties.HORIZONTAL_FACING))
            {
                Direction mount = buttonMountDirection(state);
                BlockPos supportPos = pos.offset(mount.getOpposite());

                supported = world.getBlockState(supportPos).isSideSolidFullSquare(world, supportPos, mount);
            }

            if (!supported)
            {
                return false;
            }

            return this.checkPlaceCondition(world, pos, state, data);
        }

        return supported;
    }

    /** MCreator placingCondition: block survives while the condition evaluates to true. */
    private boolean checkPlaceCondition(WorldView world, BlockPos pos, BlockState state, CustomBlockData data)
    {
        if (data == null || data.placeCondition.blocks.isEmpty())
        {
            return true;
        }

        if (!(world instanceof World actual) || actual.isClient)
        {
            return true;
        }

        return data.placeCondition.execute(CustomContentHelper.createContext(actual, pos, null, state, data));
    }

    private BlockState getBaseStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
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
            else if (form.isFence() || form.isPane())
            {
                BooleanProperty property = connectionProperty(direction);

                if (property != null && state.contains(property))
                {
                    state = state.with(property, canConnect(form, neighborState, direction, world, neighborPos));
                }
            }
            else if (form.isWall() && state.contains(Properties.UP))
            {
                if (direction == Direction.UP)
                {
                    state = this.getWallStateAt(world, state, neighborPos, neighborState);
                }
                else if (direction.getAxis().isHorizontal())
                {
                    state = this.getWallStateWithNeighbor(world, pos, state, neighborPos, neighborState, direction);
                }
                else
                {
                    state = super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
                }
            }
            else if (form.isLeaves())
            {
                int neighborDistance = logDistance(neighborState) + 1;
                int distance = state.contains(Properties.DISTANCE_1_7)
                    ? state.get(Properties.DISTANCE_1_7) : Properties.DISTANCE_1_7_MAX;

                if (neighborDistance != 1 || distance != neighborDistance)
                {
                    world.scheduleBlockTick(pos, this, 1);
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
            else if (form.isFenceGate() && state.contains(Properties.IN_WALL)
                && state.contains(Properties.HORIZONTAL_FACING))
            {
                Direction.Axis axis = direction.getAxis();

                if (state.get(Properties.HORIZONTAL_FACING).rotateYClockwise().getAxis() == axis)
                {
                    boolean inWall = isWallState(neighborState)
                        || isWallState(world.getBlockState(pos.offset(direction.getOpposite())));

                    return state.with(Properties.IN_WALL, inWall);
                }
            }
            else if (form.isPressurePlate() && direction == Direction.DOWN
                && !state.canPlaceAt(world, pos))
            {
                return Blocks.AIR.getDefaultState();
            }
            else if (form.isButton() && state.contains(Properties.WALL_MOUNT_LOCATION)
                && state.contains(Properties.HORIZONTAL_FACING)
                && direction == buttonMountDirection(state).getOpposite() && !state.canPlaceAt(world, pos))
            {
                return Blocks.AIR.getDefaultState();
            }
            else if (form.isPlant() && direction == Direction.DOWN && !state.canPlaceAt(world, pos))
            {
                return Blocks.AIR.getDefaultState();
            }
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
        WorldAccess world, BlockPos pos, BlockPos neighborPos)
    {
        CustomBlockData data = this.getDefinition();
        BlockState updated = this.getBaseStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);

        if (updated.isAir() || data == null || data.placeCondition.blocks.isEmpty()
            || !(updated.getBlock() instanceof BlockCustom))
        {
            return updated;
        }

        return updated.canPlaceAt(world, pos) ? updated : Blocks.AIR.getDefaultState();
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
        else if (form.isFence() || form.isPane())
        {
            state = this.withConnections(state, world, pos, form);
        }
        else if (form.isWall() && state.contains(Properties.UP))
        {
            state = this.getWallState(world, pos, state);
        }
        else if (form.isLeaves() && state.contains(Properties.DISTANCE_1_7))
        {
            state = updateLeavesDistance(state, world, pos);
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
        if (form == CustomBlockForm.FULL || form == CustomBlockForm.PLANT)
        {
            return data != null && data.waterlogged;
        }

        return form.isWaterloggable();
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

    private static EnumProperty<WallShape> wallShapeProperty(Direction direction)
    {
        return switch (direction)
        {
            case NORTH -> Properties.NORTH_WALL_SHAPE;
            case EAST -> Properties.EAST_WALL_SHAPE;
            case SOUTH -> Properties.SOUTH_WALL_SHAPE;
            case WEST -> Properties.WEST_WALL_SHAPE;
            default -> null;
        };
    }

    private boolean isForm(CustomBlockForm expected)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && CustomBlockForm.byName(data.form) == expected;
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
        boolean gate = isGateConnected(neighbor, direction);

        if (form == CustomBlockForm.FENCE)
        {
            if (block instanceof BlockCustom custom && custom.isForm(CustomBlockForm.FENCE))
            {
                return true;
            }

            if (block instanceof FenceBlock || gate || neighbor.isIn(BlockTags.FENCES))
            {
                return true;
            }

            return !Block.cannotConnect(neighbor) && solid;
        }

        if (form == CustomBlockForm.WALL)
        {
            if (block instanceof BlockCustom custom
                && (custom.isForm(CustomBlockForm.WALL) || custom.isForm(CustomBlockForm.PANE)))
            {
                return true;
            }

            if (block instanceof WallBlock || neighbor.isIn(BlockTags.WALLS)
                || block instanceof net.minecraft.block.PaneBlock || gate)
            {
                return true;
            }

            return !Block.cannotConnect(neighbor) && solid;
        }

        if (form == CustomBlockForm.PANE)
        {
            if (block instanceof BlockCustom custom && custom.isForm(CustomBlockForm.PANE))
            {
                return true;
            }

            if (block instanceof net.minecraft.block.PaneBlock)
            {
                return true;
            }

            /* Vanilla panes also attach to walls (BlockTags.WALLS). */
            if (block instanceof WallBlock || neighbor.isIn(BlockTags.WALLS)
                || (block instanceof BlockCustom custom && custom.isForm(CustomBlockForm.WALL)))
            {
                return true;
            }

            return !Block.cannotConnect(neighbor) && solid;
        }

        return solid;
    }

    private static boolean isWallState(BlockState state)
    {
        if (state.isIn(BlockTags.WALLS))
        {
            return true;
        }

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            return data != null && CustomBlockForm.byName(data.form) == CustomBlockForm.WALL;
        }

        return false;
    }

    /** Vanilla FenceGateBlock.canWallConnect, extended to custom fence gates. */
    private static boolean isGateConnected(BlockState state, Direction direction)
    {
        Block block = state.getBlock();

        if (block instanceof FenceGateBlock)
        {
            return FenceGateBlock.canWallConnect(state, direction);
        }

        if (block instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null && CustomBlockForm.byName(data.form) == CustomBlockForm.FENCE_GATE
                && state.contains(Properties.HORIZONTAL_FACING))
            {
                return state.get(Properties.HORIZONTAL_FACING).getAxis()
                    == direction.rotateYClockwise().getAxis();
            }
        }

        return false;
    }

    private static boolean shouldConnectToWall(WorldAccess world, BlockState state, BlockPos pos, Direction direction)
    {
        Block block = state.getBlock();

        if (isGateConnected(state, direction))
        {
            return true;
        }

        if (block instanceof WallBlock || state.isIn(BlockTags.WALLS))
        {
            return true;
        }

        if (block instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                CustomBlockForm form = CustomBlockForm.byName(data.form);

                if (form == CustomBlockForm.WALL || form == CustomBlockForm.PANE)
                {
                    return true;
                }
            }
        }

        if (block instanceof net.minecraft.block.PaneBlock)
        {
            return true;
        }

        boolean solid = state.isSideSolidFullSquare(world, pos, direction);

        return !Block.cannotConnect(state) && solid;
    }

    private static boolean isWallConnected(BlockState state, EnumProperty<WallShape> property)
    {
        return state.get(property) != WallShape.NONE;
    }

    private static boolean shouldUseTallShape(VoxelShape aboveFace, VoxelShape tallShape)
    {
        return !VoxelShapes.matchesAnywhere(tallShape, aboveFace, BooleanBiFunction.ONLY_FIRST);
    }

    private static WallShape wallShapeFor(boolean connected, VoxelShape aboveFace, VoxelShape tallArm)
    {
        if (!connected)
        {
            return WallShape.NONE;
        }

        return shouldUseTallShape(aboveFace, tallArm) ? WallShape.TALL : WallShape.LOW;
    }

    private static VoxelShape wallArm(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return VoxelShapes.cuboid(x1 / 16D, y1 / 16D, z1 / 16D, x2 / 16D, y2 / 16D, z2 / 16D);
    }

    /* Vanilla WallBlock TALL_*_SHAPE guards (2px core, extending 1px into the post). */
    private static final VoxelShape WALL_POST_TALL = wallArm(7, 0, 7, 9, 16, 9);
    private static final VoxelShape WALL_NORTH_TALL = wallArm(7, 0, 0, 9, 16, 9);
    private static final VoxelShape WALL_SOUTH_TALL = wallArm(7, 0, 7, 9, 16, 16);
    private static final VoxelShape WALL_WEST_TALL = wallArm(0, 0, 7, 9, 16, 9);
    private static final VoxelShape WALL_EAST_TALL = wallArm(7, 0, 7, 16, 16, 9);

    private static boolean shouldHaveWallPost(BlockState state, BlockState aboveState, VoxelShape aboveFace)
    {
        if (aboveState.getBlock() instanceof WallBlock && aboveState.contains(Properties.UP)
            && aboveState.get(Properties.UP))
        {
            return true;
        }

        if (aboveState.getBlock() instanceof BlockCustom custom && custom.isForm(CustomBlockForm.WALL)
            && aboveState.contains(Properties.UP) && aboveState.get(Properties.UP))
        {
            return true;
        }

        WallShape north = state.get(Properties.NORTH_WALL_SHAPE);
        WallShape south = state.get(Properties.SOUTH_WALL_SHAPE);
        WallShape east = state.get(Properties.EAST_WALL_SHAPE);
        WallShape west = state.get(Properties.WEST_WALL_SHAPE);
        boolean northEmpty = north == WallShape.NONE;
        boolean southEmpty = south == WallShape.NONE;
        boolean eastEmpty = east == WallShape.NONE;
        boolean westEmpty = west == WallShape.NONE;

        if (northEmpty && southEmpty && eastEmpty && westEmpty)
        {
            return true;
        }

        if (northEmpty != southEmpty || westEmpty != eastEmpty)
        {
            return true;
        }

        if ((north == WallShape.TALL && south == WallShape.TALL)
            || (east == WallShape.TALL && west == WallShape.TALL))
        {
            return false;
        }

        return aboveState.isIn(BlockTags.WALL_POST_OVERRIDE) || shouldUseTallShape(aboveFace, WALL_POST_TALL);
    }

    private BlockState getWallStateWithShapes(BlockState state, boolean north, boolean east, boolean south,
        boolean west, VoxelShape aboveFace)
    {
        return state
            .with(Properties.NORTH_WALL_SHAPE, wallShapeFor(north, aboveFace, WALL_NORTH_TALL))
            .with(Properties.EAST_WALL_SHAPE, wallShapeFor(east, aboveFace, WALL_EAST_TALL))
            .with(Properties.SOUTH_WALL_SHAPE, wallShapeFor(south, aboveFace, WALL_SOUTH_TALL))
            .with(Properties.WEST_WALL_SHAPE, wallShapeFor(west, aboveFace, WALL_WEST_TALL));
    }

    private BlockState getWallStateWith(WorldAccess world, BlockState state, BlockPos abovePos, BlockState aboveState,
        boolean north, boolean east, boolean south, boolean west)
    {
        VoxelShape aboveFace = aboveState.getCollisionShape(world, abovePos).getFace(Direction.DOWN);
        BlockState shaped = this.getWallStateWithShapes(state, north, east, south, west, aboveFace);

        return shaped.with(Properties.UP, shouldHaveWallPost(shaped, aboveState, aboveFace));
    }

    private BlockState getWallStateAt(WorldAccess world, BlockState state, BlockPos abovePos, BlockState aboveState)
    {
        boolean north = isWallConnected(state, Properties.NORTH_WALL_SHAPE);
        boolean east = isWallConnected(state, Properties.EAST_WALL_SHAPE);
        boolean south = isWallConnected(state, Properties.SOUTH_WALL_SHAPE);
        boolean west = isWallConnected(state, Properties.WEST_WALL_SHAPE);

        return this.getWallStateWith(world, state, abovePos, aboveState, north, east, south, west);
    }

    private BlockState getWallStateWithNeighbor(WorldAccess world, BlockPos pos, BlockState state, BlockPos neighborPos,
        BlockState neighborState, Direction direction)
    {
        Direction opposite = direction.getOpposite();
        boolean north = direction == Direction.NORTH
            ? shouldConnectToWall(world, neighborState, neighborPos, opposite)
            : isWallConnected(state, Properties.NORTH_WALL_SHAPE);
        boolean east = direction == Direction.EAST
            ? shouldConnectToWall(world, neighborState, neighborPos, opposite)
            : isWallConnected(state, Properties.EAST_WALL_SHAPE);
        boolean south = direction == Direction.SOUTH
            ? shouldConnectToWall(world, neighborState, neighborPos, opposite)
            : isWallConnected(state, Properties.SOUTH_WALL_SHAPE);
        boolean west = direction == Direction.WEST
            ? shouldConnectToWall(world, neighborState, neighborPos, opposite)
            : isWallConnected(state, Properties.WEST_WALL_SHAPE);
        BlockPos abovePos = pos.up();

        return this.getWallStateWith(world, state, abovePos, world.getBlockState(abovePos), north, east, south, west);
    }

    private BlockState getWallState(WorldAccess world, BlockPos pos, BlockState state)
    {
        BlockPos northPos = pos.north();
        BlockPos eastPos = pos.east();
        BlockPos southPos = pos.south();
        BlockPos westPos = pos.west();
        boolean north = shouldConnectToWall(world, world.getBlockState(northPos), northPos, Direction.SOUTH);
        boolean east = shouldConnectToWall(world, world.getBlockState(eastPos), eastPos, Direction.WEST);
        boolean south = shouldConnectToWall(world, world.getBlockState(southPos), southPos, Direction.NORTH);
        boolean west = shouldConnectToWall(world, world.getBlockState(westPos), westPos, Direction.EAST);
        BlockPos abovePos = pos.up();

        return this.getWallStateWith(world, state, abovePos, world.getBlockState(abovePos), north, east, south, west);
    }

    private static int logDistance(BlockState state)
    {
        if (state.isIn(BlockTags.LOGS))
        {
            return 0;
        }

        if (state.contains(Properties.DISTANCE_1_7))
        {
            return state.get(Properties.DISTANCE_1_7);
        }

        return Properties.DISTANCE_1_7_MAX;
    }

    private static BlockState updateLeavesDistance(BlockState state, WorldAccess world, BlockPos pos)
    {
        int distance = Properties.DISTANCE_1_7_MAX;

        for (Direction direction : Direction.values())
        {
            BlockState neighbor = world.getBlockState(pos.offset(direction));
            distance = Math.min(distance, logDistance(neighbor) + 1);

            if (distance == 1)
            {
                break;
            }
        }

        return state.with(Properties.DISTANCE_1_7, Math.max(1, Math.min(Properties.DISTANCE_1_7_MAX, distance)));
    }

    private static Direction buttonMountDirection(BlockState state)
    {
        WallMountLocation face = state.get(Properties.WALL_MOUNT_LOCATION);

        if (face == WallMountLocation.FLOOR)
        {
            return Direction.UP;
        }

        if (face == WallMountLocation.CEILING)
        {
            return Direction.DOWN;
        }

        return state.get(Properties.HORIZONTAL_FACING);
    }

    private void updateButtonNeighbors(World world, BlockState state, BlockPos pos)
    {
        world.updateNeighborsAlways(pos, this);
        world.updateNeighborsAlways(pos.offset(buttonMountDirection(state).getOpposite()), this);
    }

    /** Vanilla ButtonBlock#tryPowerWithProjectiles: wooden buttons stay pressed
        while a projectile is stuck inside, stone buttons always release. */
    private void updateButtonWithProjectiles(BlockState state, World world, BlockPos pos, CustomBlockData data)
    {
        if (world.isClient || data == null || !state.contains(Properties.POWERED))
        {
            return;
        }

        PersistentProjectileEntity projectile = null;

        if (isWoodenButton(data))
        {
            VoxelShape shape = this.getOutlineShape(state, world, pos, ShapeContext.absent());
            Box box = shape.isEmpty() ? new Box(pos) : shape.getBoundingBox().offset(pos);
            List<PersistentProjectileEntity> projectiles =
                world.getNonSpectatingEntities(PersistentProjectileEntity.class, box);

            if (!projectiles.isEmpty())
            {
                projectile = projectiles.get(0);
            }
        }

        boolean powered = projectile != null;
        boolean wasPowered = state.get(Properties.POWERED);

        if (powered != wasPowered)
        {
            world.setBlockState(pos, state.with(Properties.POWERED, powered), Block.NOTIFY_ALL);
            this.updateButtonNeighbors(world, state, pos);
            playButtonSound(world, pos, powered, data);
            world.emitGameEvent(projectile, powered ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
        }

        if (powered)
        {
            world.scheduleBlockTick(pos, this, buttonPressTicks(data));
        }
    }

    private static String blockMaterial(CustomBlockData data)
    {
        return data == null ? "ROCK" : CustomBlockData.normalizeMaterial(data.material);
    }

    private static boolean isWoodenMaterial(CustomBlockData data)
    {
        return "WOOD".equals(blockMaterial(data));
    }

    private static boolean isIronMaterial(CustomBlockData data)
    {
        return "IRON".equals(blockMaterial(data));
    }

    /** MCreator material mapping: .ignitedByLava() materials. */
    public static boolean isMaterialIgnitedByLava(CustomBlockData data)
    {
        if (data == null)
        {
            return false;
        }

        return switch (blockMaterial(data))
        {
            case "WOOD", "LEAVES", "TALL_PLANTS", "CLOTH", "CARPET", "TNT", "BAMBOO_SAPLING", "BAMBOO" -> true;
            default -> false;
        };
    }

    /** MCreator material mapping: .liquid() materials. */
    public static boolean isMaterialLiquid(CustomBlockData data)
    {
        if (data == null)
        {
            return false;
        }

        return switch (blockMaterial(data))
        {
            case "WATER", "LAVA", "BUBBLE_COLUMN" -> true;
            default -> false;
        };
    }

    /** MCreator material mapping: .air() materials. */
    public static boolean isMaterialAir(CustomBlockData data)
    {
        if (data == null)
        {
            return false;
        }

        return switch (blockMaterial(data))
        {
            case "AIR", "STRUCTURE_VOID" -> true;
            default -> false;
        };
    }

    /** MCreator material mapping: NoteBlockInstrument property preset. */
    public static net.minecraft.block.enums.Instrument materialInstrument(CustomBlockData data)
    {
        if (data == null)
        {
            return net.minecraft.block.enums.Instrument.HARP;
        }

        return switch (blockMaterial(data))
        {
            case "ROCK", "OCEAN_PLANT" -> net.minecraft.block.enums.Instrument.BASEDRUM;
            case "WOOD" -> net.minecraft.block.enums.Instrument.BASS;
            case "SAND" -> net.minecraft.block.enums.Instrument.SNARE;
            case "GLASS" -> net.minecraft.block.enums.Instrument.HAT;
            default -> net.minecraft.block.enums.Instrument.HARP;
        };
    }

    /** Mirrors MCreator's DoorBlock/TrapDoorBlock BlockSetType choice. */
    public static BlockSetType doorSetType(CustomBlockData data)
    {
        if (isWoodenMaterial(data))
        {
            return BlockSetType.OAK;
        }

        return isIronMaterial(data) ? BlockSetType.IRON : BlockSetType.STONE;
    }

    /** Mirrors MCreator's ButtonBlock BlockSetType choice. */
    public static BlockSetType buttonSetType(CustomBlockData data)
    {
        return isWoodenMaterial(data) ? BlockSetType.OAK : BlockSetType.STONE;
    }

    /** Mirrors MCreator's PressurePlateBlock BlockSetType choice. */
    public static BlockSetType plateSetType(CustomBlockData data)
    {
        return isWoodenMaterial(data) ? BlockSetType.OAK : BlockSetType.IRON;
    }

    public static PistonBehavior pistonBehavior(CustomBlockData data)
    {
        String reaction = data == null ? "NORMAL" : CustomBlockData.normalizePistonReaction(data.pistonReaction);

        return switch (reaction)
        {
            case "DESTROY" -> PistonBehavior.DESTROY;
            case "BLOCK" -> PistonBehavior.BLOCK;
            case "PUSH_ONLY" -> PistonBehavior.PUSH_ONLY;
            case "IGNORE" -> PistonBehavior.IGNORE;
            default -> PistonBehavior.NORMAL;
        };
    }

    public static boolean isWoodenButton(CustomBlockData data)
    {
        return isWoodenMaterial(data);
    }

    public static int buttonPressTicks(CustomBlockData data)
    {
        return isWoodenMaterial(data) ? 30 : 20;
    }

    private static void playToggleSound(World world, BlockPos pos, SoundEvent sound, PlayerEntity player)
    {
        world.playSound(player, pos, sound, SoundCategory.BLOCKS, 1.0F,
            (world.getRandom().nextFloat() * 0.1F) + 0.9F);
    }

    private static void playDoorSound(World world, BlockPos pos, boolean open, CustomBlockData data, PlayerEntity player)
    {
        BlockSetType type = doorSetType(data);
        SoundEvent fallback = open ? type.doorOpen() : type.doorClose();

        playToggleSound(world, pos, resolveSound(open ? data.soundOpen : data.soundClose, fallback), player);
    }

    private static void playTrapdoorSound(World world, BlockPos pos, boolean open, CustomBlockData data, PlayerEntity player)
    {
        BlockSetType type = doorSetType(data);
        SoundEvent fallback = open ? type.trapdoorOpen() : type.trapdoorClose();

        playToggleSound(world, pos, resolveSound(open ? data.soundOpen : data.soundClose, fallback), player);
    }

    private static void playGateSound(World world, BlockPos pos, boolean open, CustomBlockData data, PlayerEntity player)
    {
        SoundEvent fallback = open ? GATE_WOOD_TYPE.fenceGateOpen() : GATE_WOOD_TYPE.fenceGateClose();

        playToggleSound(world, pos, resolveSound(data == null ? "" : (open ? data.soundOpen : data.soundClose), fallback), player);
    }

    private static void playButtonSound(World world, BlockPos pos, boolean on, CustomBlockData data)
    {
        BlockSetType type = buttonSetType(data);

        world.playSound(null, pos, on ? type.buttonClickOn() : type.buttonClickOff(), SoundCategory.BLOCKS);
    }

    private static void playPlateSound(World world, BlockPos pos, boolean on, CustomBlockData data)
    {
        BlockSetType type = plateSetType(data);

        world.playSound(null, pos, on ? type.pressurePlateClickOn() : type.pressurePlateClickOff(),
            SoundCategory.BLOCKS);
    }

    private static int getPlateOutput(World world, BlockPos pos, CustomBlockData data)
    {
        Box box = new Box(pos.getX() + 1D / 16D, pos.getY(), pos.getZ() + 1D / 16D,
            pos.getX() + 15D / 16D, pos.getY() + 0.25D, pos.getZ() + 15D / 16D);

        /* MCreator: material WOOD -> Sensitivity.EVERYTHING, otherwise MOBS. */
        boolean occupied;

        if (isWoodenMaterial(data))
        {
            occupied = !world.getEntitiesByClass(Entity.class, box,
                entity -> !entity.isSpectator() && !entity.canAvoidTraps()).isEmpty();
        }
        else
        {
            occupied = !world.getEntitiesByClass(LivingEntity.class, box,
                entity -> !entity.isSpectator() && !entity.canAvoidTraps()).isEmpty();
        }

        return occupied ? 15 : 0;
    }

    private void updatePressurePlate(Entity entity, World world, BlockPos pos, BlockState state, int oldOutput)
    {
        CustomBlockData data = this.getDefinition();

        if (world.isClient || data == null || !state.contains(Properties.POWERED))
        {
            return;
        }

        int newOutput = getPlateOutput(world, pos, data);
        boolean wasPressed = oldOutput > 0;
        boolean pressed = newOutput > 0;

        if (oldOutput != newOutput)
        {
            BlockState updated = state.with(Properties.POWERED, pressed);

            world.setBlockState(pos, updated, Block.NOTIFY_LISTENERS);
            world.updateNeighborsAlways(pos, this);
            world.updateNeighborsAlways(pos.down(), this);
            world.scheduleBlockRerenderIfNeeded(pos, state, updated);
        }

        if (!pressed && wasPressed)
        {
            playPlateSound(world, pos, false, data);
            world.emitGameEvent(entity, GameEvent.BLOCK_DEACTIVATE, pos);
        }
        else if (pressed && !wasPressed)
        {
            playPlateSound(world, pos, true, data);
            world.emitGameEvent(entity, GameEvent.BLOCK_ACTIVATE, pos);
        }

        if (pressed)
        {
            world.scheduleBlockTick(pos, this, 20);
        }
    }

    @Override
    public boolean canFillWithFluid(BlockView world, BlockPos pos, BlockState state, Fluid fluid)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && canWaterlog(CustomBlockForm.byName(data.form), data)
            && state.contains(Properties.WATERLOGGED) && !state.get(Properties.WATERLOGGED)
            && fluid.isIn(FluidTags.WATER);
    }

    @Override
    public boolean tryFillWithFluid(WorldAccess world, BlockPos pos, BlockState state, FluidState fluidState)
    {
        CustomBlockData data = this.getDefinition();

        /* Guard the Waterloggable default, which assumes every instance has a
           WATERLOGGED property (doors, gates, buttons, etc. do not). */
        if (data == null || !state.contains(Properties.WATERLOGGED)
            || !canWaterlog(CustomBlockForm.byName(data.form), data)
            || fluidState.getFluid() != Fluids.WATER || state.get(Properties.WATERLOGGED))
        {
            return false;
        }

        if (!world.isClient())
        {
            world.setBlockState(pos, state.with(Properties.WATERLOGGED, true), Block.NOTIFY_ALL);
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return true;
    }

    @Override
    public ItemStack tryDrainFluid(WorldAccess world, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !state.contains(Properties.WATERLOGGED)
            || !canWaterlog(CustomBlockForm.byName(data.form), data)
            || !state.get(Properties.WATERLOGGED))
        {
            return ItemStack.EMPTY;
        }

        if (!world.isClient())
        {
            world.setBlockState(pos, state.with(Properties.WATERLOGGED, false), Block.NOTIFY_ALL);
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return new ItemStack(Items.WATER_BUCKET);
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

        CustomBlockForm form = CustomBlockForm.byName(data.form);
        BlockState state = this.getDefaultState();

        /* Keep the fallback state sane when old chunks miss a property. */
        if (state.contains(Properties.WATERLOGGED))
        {
            state = state.with(Properties.WATERLOGGED, false);
        }

        if (this.plantStageProperty != null && state.contains(this.plantStageProperty))
        {
            state = state.with(this.plantStageProperty, 0);
        }

        if (state.contains(Properties.FACING))
        {
            state = state.with(Properties.FACING, form.isEndRod() ? Direction.UP : Direction.NORTH);
        }

        if (state.contains(Properties.HORIZONTAL_FACING))
        {
            state = state.with(Properties.HORIZONTAL_FACING, Direction.NORTH);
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

        if (state.contains(Properties.SLAB_TYPE))
        {
            state = state.with(Properties.SLAB_TYPE, SlabType.BOTTOM);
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

        if (state.contains(Properties.IN_WALL))
        {
            state = state.with(Properties.IN_WALL, false);
        }

        if (state.contains(Properties.DISTANCE_1_7))
        {
            state = state.with(Properties.DISTANCE_1_7, Properties.DISTANCE_1_7_MAX);
        }

        if (state.contains(Properties.PERSISTENT))
        {
            state = state.with(Properties.PERSISTENT, false);
        }

        if (state.contains(Properties.WALL_MOUNT_LOCATION))
        {
            state = state.with(Properties.WALL_MOUNT_LOCATION, WallMountLocation.WALL);
        }

        if (state.contains(Properties.UP))
        {
            state = state.with(Properties.UP, true);
        }

        if (state.contains(Properties.NORTH_WALL_SHAPE))
        {
            state = state.with(Properties.NORTH_WALL_SHAPE, WallShape.NONE);
            state = state.with(Properties.EAST_WALL_SHAPE, WallShape.NONE);
            state = state.with(Properties.SOUTH_WALL_SHAPE, WallShape.NONE);
            state = state.with(Properties.WEST_WALL_SHAPE, WallShape.NONE);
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
        CustomBlockManager manager = Mappet.customBlocks;

        if (manager == null)
        {
            return null;
        }

        int version = manager.getCatalogVersion();

        if (this.cachedDefinitionVersion == version)
        {
            return this.cachedDefinition;
        }

        CustomBlockData data = manager.getByRegistryId(this.registryId);

        this.cachedDefinition = data;
        this.cachedDefinitionVersion = version;

        return data;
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
    public net.minecraft.screen.NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world,
        BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null || !data.blockEntity || !data.entityInventory || world == null)
        {
            return null;
        }

        return world.getBlockEntity(pos) instanceof net.minecraft.screen.NamedScreenHandlerFactory factory ? factory : null;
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

    /** Map color preset selected in the advanced properties tab (MCreator colorOnMap mapping). */
    public static net.minecraft.block.MapColor resolveMapColor(String key)
    {
        if (key == null)
        {
            return net.minecraft.block.MapColor.STONE_GRAY;
        }

        return switch (key.trim().toUpperCase(java.util.Locale.ROOT))
        {
            /* Legacy keys used by earlier Mappet Enhanced configs. */
            case "STONE_GRAY" -> net.minecraft.block.MapColor.STONE_GRAY;
            case "GRASS_GREEN" -> net.minecraft.block.MapColor.PALE_GREEN;
            case "WOOD_BROWN" -> net.minecraft.block.MapColor.OAK_TAN;
            case "SAND_YELLOW" -> net.minecraft.block.MapColor.PALE_YELLOW;
            case "METAL_BLUE" -> net.minecraft.block.MapColor.LIGHT_BLUE_GRAY;
            /* MCreator colorOnMap presets. */
            case "AIR", "NONE" -> net.minecraft.block.MapColor.CLEAR;
            case "GRASS" -> net.minecraft.block.MapColor.PALE_GREEN;
            case "SAND" -> net.minecraft.block.MapColor.PALE_YELLOW;
            case "CLOTH" -> net.minecraft.block.MapColor.WHITE_GRAY;
            case "TNT" -> net.minecraft.block.MapColor.BRIGHT_RED;
            case "ICE" -> net.minecraft.block.MapColor.PALE_PURPLE;
            case "IRON" -> net.minecraft.block.MapColor.IRON_GRAY;
            case "FOLIAGE" -> net.minecraft.block.MapColor.DARK_GREEN;
            case "SNOW" -> net.minecraft.block.MapColor.WHITE;
            case "CLAY" -> net.minecraft.block.MapColor.LIGHT_BLUE_GRAY;
            case "DIRT" -> net.minecraft.block.MapColor.DIRT_BROWN;
            case "STONE" -> net.minecraft.block.MapColor.STONE_GRAY;
            case "WATER" -> net.minecraft.block.MapColor.WATER_BLUE;
            case "WOOD" -> net.minecraft.block.MapColor.OAK_TAN;
            case "QUARTZ" -> net.minecraft.block.MapColor.OFF_WHITE;
            case "ADOBE" -> net.minecraft.block.MapColor.ORANGE;
            case "MAGENTA" -> net.minecraft.block.MapColor.MAGENTA;
            case "LIGHT_BLUE" -> net.minecraft.block.MapColor.LIGHT_BLUE;
            case "YELLOW" -> net.minecraft.block.MapColor.YELLOW;
            case "LIME" -> net.minecraft.block.MapColor.LIME;
            case "PINK" -> net.minecraft.block.MapColor.PINK;
            case "GRAY" -> net.minecraft.block.MapColor.GRAY;
            case "SILVER" -> net.minecraft.block.MapColor.LIGHT_GRAY;
            case "CYAN" -> net.minecraft.block.MapColor.CYAN;
            case "PURPLE" -> net.minecraft.block.MapColor.PURPLE;
            case "BLUE" -> net.minecraft.block.MapColor.BLUE;
            case "BROWN" -> net.minecraft.block.MapColor.BROWN;
            case "GREEN" -> net.minecraft.block.MapColor.GREEN;
            case "RED" -> net.minecraft.block.MapColor.RED;
            case "BLACK" -> net.minecraft.block.MapColor.BLACK;
            case "GOLD" -> net.minecraft.block.MapColor.GOLD;
            case "DIAMOND" -> net.minecraft.block.MapColor.DIAMOND_BLUE;
            case "LAPIS" -> net.minecraft.block.MapColor.LAPIS_BLUE;
            case "EMERALD" -> net.minecraft.block.MapColor.EMERALD_GREEN;
            case "PODZOL" -> net.minecraft.block.MapColor.SPRUCE_BROWN;
            case "NETHERRACK" -> net.minecraft.block.MapColor.DARK_RED;
            case "WHITE_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_WHITE;
            case "ORANGE_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_ORANGE;
            case "MAGENTA_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_MAGENTA;
            case "LIGHT_BLUE_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_LIGHT_BLUE;
            case "YELLOW_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_YELLOW;
            case "LIME_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_LIME;
            case "PINK_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_PINK;
            case "GRAY_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_GRAY;
            case "LIGHT_GRAY_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_LIGHT_GRAY;
            case "CYAN_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_CYAN;
            case "PURPLE_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_PURPLE;
            case "BLUE_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_BLUE;
            case "BROWN_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_BROWN;
            case "GREEN_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_GREEN;
            case "RED_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_RED;
            case "BLACK_TERRACOTTA" -> net.minecraft.block.MapColor.TERRACOTTA_BLACK;
            case "CRIMSON_NYLIUM" -> net.minecraft.block.MapColor.DULL_RED;
            case "CRIMSON_STEM" -> net.minecraft.block.MapColor.DULL_PINK;
            case "CRIMSON_HYPHAE" -> net.minecraft.block.MapColor.DARK_CRIMSON;
            case "WARPED_NYLIUM" -> net.minecraft.block.MapColor.TEAL;
            case "WARPED_STEM" -> net.minecraft.block.MapColor.DARK_AQUA;
            case "WARPED_HYPHAE" -> net.minecraft.block.MapColor.DARK_DULL_PINK;
            case "WARPED_WART" -> net.minecraft.block.MapColor.BRIGHT_TEAL;
            case "DEEPSLATE_GRAY" -> net.minecraft.block.MapColor.DEEPSLATE_GRAY;
            case "RAW_IRON_PINK" -> net.minecraft.block.MapColor.RAW_IRON_PINK;
            case "LICHEN_GREEN" -> net.minecraft.block.MapColor.LICHEN_GREEN;
            default -> net.minecraft.block.MapColor.STONE_GRAY;
        };
    }

    @Override
    public boolean canReplace(BlockState state, ItemPlacementContext context)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.canReplace(state, context);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);
        ItemStack stack = context.getStack();
        boolean sameItem = stack != null && stack.isOf(CustomContentHelper.itemFor(this.registryId));

        if (form.isSlab() && state.contains(Properties.SLAB_TYPE))
        {
            SlabType type = state.get(Properties.SLAB_TYPE);

            if (type != SlabType.DOUBLE && sameItem)
            {
                /* Vanilla slab merging. */
                if (!context.canReplaceExisting())
                {
                    return true;
                }

                boolean hitTop = context.getHitPos().y - context.getBlockPos().getY() > 0.5D;
                Direction side = context.getSide();

                if (type == SlabType.BOTTOM)
                {
                    return side == Direction.UP || (hitTop && side.getAxis().isHorizontal());
                }

                return side == Direction.DOWN || (!hitTop && side.getAxis().isHorizontal());
            }

            if (data.replaceable)
            {
                /* MCreator: replaceable blocks can be replaced by any other
                   item, but not by the block's own item. */
                return !sameItem;
            }

            return false;
        }

        if (data.replaceable)
        {
            return !sameItem;
        }

        return super.canReplace(state, context);
    }

    @Override
    public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state, boolean isClient)
    {
        CustomBlockData data = this.getDefinition();

        CustomBlockForm form = data == null ? null : CustomBlockForm.byName(data.form);

        if (form != null && form.isPlant() && this.plantStageProperty != null && state.contains(this.plantStageProperty)
            && state.get(this.plantStageProperty) >= this.plantStageMax)
        {
            return false;
        }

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
        CustomBlockForm form = data == null ? null : CustomBlockForm.byName(data.form);

        if (form != null && form.isPlant() && this.plantStageProperty != null && state.contains(this.plantStageProperty)
            && state.get(this.plantStageProperty) >= this.plantStageMax)
        {
            return false;
        }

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

            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (!data.boneMealSuccessCondition.blocks.isEmpty()
                && !data.boneMealSuccessCondition.execute(CustomContentHelper.createContext(world, pos, null, state, data)))
            {
                return;
            }

            if (form.isPlant() && this.plantStageProperty != null && state.contains(this.plantStageProperty))
            {
                int stage = state.get(this.plantStageProperty);
                int next = Math.min(this.plantStageMax, stage + 1 + random.nextInt(2));

                if (next != stage)
                {
                    state = state.with(this.plantStageProperty, next);
                    world.setBlockState(pos, state, Block.NOTIFY_ALL);
                }
            }

            FacadeBlockSupport.fireEvent(data.triggerBonemeal, world, pos, null, null, null, state);
        }
    }

    @Override
    public boolean hasRandomTicks(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return false;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isLeaves() && state.contains(Properties.DISTANCE_1_7) && state.contains(Properties.PERSISTENT))
        {
            return state.get(Properties.DISTANCE_1_7) == Properties.DISTANCE_1_7_MAX
                && !state.get(Properties.PERSISTENT);
        }

        return data.randomTick;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isLeaves() && state.contains(Properties.DISTANCE_1_7) && state.contains(Properties.PERSISTENT)
            && state.get(Properties.DISTANCE_1_7) == Properties.DISTANCE_1_7_MAX
            && !state.get(Properties.PERSISTENT))
        {
            this.dropCustomBlock(world, pos, state, null, 1);
            world.removeBlock(pos, false);
        }

        if (form.isPlant() && this.plantStageProperty != null && state.contains(this.plantStageProperty))
        {
            int stage = state.get(this.plantStageProperty);

            if (stage < this.plantStageMax && random.nextInt(4) == 0)
            {
                state = state.with(this.plantStageProperty, stage + 1);
                world.setBlockState(pos, state, Block.NOTIFY_ALL);
            }
        }

        if (data.randomTick)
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

                if (!consumePlaceTriggerSuppression(pos, false))
                {
                    FacadeBlockSupport.fireEvent(data.triggerPlace, world, pos, null, null, null, state);
                }
            }
        }
    }

    private void scheduleNext(World world, BlockPos pos, CustomBlockData data)
    {
        boolean tickUpdate = data.tickRate > 0 && !data.triggerTickUpdate.blocks.isEmpty();

        if (!tickUpdate && !data.gravity)
        {
            return;
        }

        int delay = tickUpdate ? data.tickRate : 2;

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

        FacadeBlockSupport.fireNeighborEvent(data.triggerNeighborChanged, world, pos, neighborPos, neighborBlock, state);
        this.scheduleNext(world, pos, data);

        boolean powered = world.isReceivingRedstonePower(pos);

        /* MCreator fires onRedstoneOn/off on every neighbour change based on
           the current redstone state, not only on power transitions. */
        if (!data.triggerRedstoneOn.blocks.isEmpty() || !data.triggerRedstoneOff.blocks.isEmpty())
        {
            FacadeBlockSupport.fireEvent(powered ? data.triggerRedstoneOn : data.triggerRedstoneOff,
                world, pos, null, null, null, state);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isDoor() && state.contains(Properties.POWERED) && state.contains(Properties.OPEN)
            && state.contains(Properties.DOUBLE_BLOCK_HALF))
        {
            DoubleBlockHalf half = state.get(Properties.DOUBLE_BLOCK_HALF);
            BlockPos partnerPos = half == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
            boolean doorPowered = powered || world.isReceivingRedstonePower(partnerPos);
            boolean wasPowered = state.get(Properties.POWERED);

            if (neighborBlock != this && doorPowered != wasPowered)
            {
                if (state.get(Properties.OPEN) != doorPowered)
                {
                    playDoorSound(world, pos, doorPowered, data, null);
                    world.emitGameEvent(null, doorPowered ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                }

                world.setBlockState(pos,
                    state.with(Properties.POWERED, doorPowered).with(Properties.OPEN, doorPowered),
                    Block.NOTIFY_LISTENERS);
            }
        }
        else if (form.isTrapdoor() && state.contains(Properties.POWERED) && state.contains(Properties.OPEN))
        {
            boolean wasPowered = state.get(Properties.POWERED);

            if (powered != wasPowered)
            {
                BlockState updated = state.with(Properties.POWERED, powered);

                if (state.get(Properties.OPEN) != powered)
                {
                    updated = updated.with(Properties.OPEN, powered);
                    playTrapdoorSound(world, pos, powered, data, null);
                    world.emitGameEvent(null, powered ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                }

                world.setBlockState(pos, updated, Block.NOTIFY_LISTENERS);

                if (state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED))
                {
                    world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
                }
            }
        }
        else if (form.isFenceGate() && state.contains(Properties.POWERED) && state.contains(Properties.OPEN))
        {
            boolean wasPowered = state.get(Properties.POWERED);

            if (powered != wasPowered)
            {
                boolean wasOpen = state.get(Properties.OPEN);

                world.setBlockState(pos, state.with(Properties.POWERED, powered).with(Properties.OPEN, powered),
                    Block.NOTIFY_LISTENERS);

                if (wasOpen != powered)
                {
                    playGateSound(world, pos, powered, data, null);
                    world.emitGameEvent(null, powered ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                }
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

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isLeaves() && state.contains(Properties.DISTANCE_1_7))
        {
            state = updateLeavesDistance(state, world, pos);
            world.setBlockState(pos, state, Block.NOTIFY_ALL);
        }

        if (form.isPressurePlate())
        {
            if (state.contains(Properties.POWERED) && state.get(Properties.POWERED))
            {
                this.updatePressurePlate(null, world, pos, state, 15);
            }

            return;
        }

        if (form.isButton())
        {
            if (state.contains(Properties.POWERED) && state.get(Properties.POWERED))
            {
                this.updateButtonWithProjectiles(state, world, pos, data);
            }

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

        if (data.tickRate > 0 && !data.triggerTickUpdate.blocks.isEmpty())
        {
            FacadeBlockSupport.fireEvent(data.triggerTickUpdate, world, pos, null, null, null, state);
        }

        this.scheduleNext(world, pos, data);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random)
    {
        super.randomDisplayTick(state, world, pos, random);

        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isEndRod() && state.contains(Properties.FACING) && random.nextInt(5) == 0)
            {
                Direction direction = state.get(Properties.FACING);
                double x = pos.getX() + 0.55D - random.nextFloat() * 0.1F;
                double y = pos.getY() + 0.55D - random.nextFloat() * 0.1F;
                double z = pos.getZ() + 0.55D - random.nextFloat() * 0.1F;
                double spread = 0.4D - (random.nextFloat() + random.nextFloat()) * 0.4D;

                world.addParticle(ParticleTypes.END_ROD, x + direction.getOffsetX() * spread,
                    y + direction.getOffsetY() * spread, z + direction.getOffsetZ() * spread,
                    random.nextGaussian() * 0.005D, random.nextGaussian() * 0.005D, random.nextGaussian() * 0.005D);
            }
            else if (form.isLeaves() && world.hasRain(pos.up()) && random.nextInt(15) == 1)
            {
                BlockPos belowPos = pos.down();
                BlockState below = world.getBlockState(belowPos);

                if (!below.isOpaque() || !below.isSideSolidFullSquare(world, belowPos, Direction.UP))
                {
                    net.minecraft.client.util.ParticleUtil.spawnParticle(world, pos, random,
                        ParticleTypes.DRIPPING_WATER);
                }
            }
        }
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

                FacadeBlockSupport.fireEvent(data.triggerEntityWalk, world, pos, player, entity, null, null, state);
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
                CustomBlockForm collisionForm = CustomBlockForm.byName(data.form);

                if (collisionForm.isPressurePlate()
                    && state.contains(Properties.POWERED) && !state.get(Properties.POWERED))
                {
                    this.updatePressurePlate(entity, world, pos, state, 0);
                }
                else if (collisionForm.isButton() && isWoodenButton(data)
                    && state.contains(Properties.POWERED) && !state.get(Properties.POWERED))
                {
                    this.updateButtonWithProjectiles(state, world, pos, data);
                }

                PlayerEntity player = entity instanceof PlayerEntity found ? found : null;

                FacadeBlockSupport.fireEvent(data.triggerEntityCollision, world, pos, player, entity, null, null, state);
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

                FacadeBlockSupport.fireProjectileEvent(data.triggerProjectileHit, world, hit.getBlockPos(), player,
                    projectile, hit.getSide(), state);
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
                BlockState droppedState = world.getBlockState(pos);

                if (data.entityDropInventory && world.getBlockEntity(pos) instanceof TileCustomBlock tile)
                {
                    tile.dropInventory(world, pos);
                }

                CustomBlockForm form = CustomBlockForm.byName(data.form);

                if (!form.isDoor() || !droppedState.contains(Properties.DOUBLE_BLOCK_HALF)
                    || droppedState.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER)
                {
                    int multiplier = form.isSlab() && droppedState.contains(Properties.SLAB_TYPE)
                        && droppedState.get(Properties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1;

                    this.dropCustomBlock(world, pos, droppedState, null, multiplier);
                }

                FacadeBlockSupport.fireEvent(data.triggerExplosion, world, pos, null,
                    explosion == null ? null : explosion.getCausingEntity(), null, null, droppedState);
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
        CustomBlockManager manager = Mappet.customBlocks;
        int version = manager == null ? -1 : manager.getCatalogVersion();
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            if (this.cachedSoundGroup != null && this.cachedSoundVersion == version)
            {
                return this.cachedSoundGroup;
            }

            BlockSoundGroup fallback = super.getSoundGroup(state);

            if (data.sound != null && !data.sound.isEmpty())
            {
                fallback = CustomContentHelper.soundGroup(data.sound);
            }
            else
            {
                BlockSoundGroup materialGroup = materialSoundGroup(data);

                if (materialGroup != null)
                {
                    fallback = materialGroup;
                }
            }

            if ((data.sound == null || data.sound.isEmpty()) && materialSoundGroup(data) == null
                && CustomBlockForm.byName(data.form) == CustomBlockForm.PLANT)
            {
                fallback = BlockSoundGroup.GRASS;
            }

            BlockSoundGroup base = fallback;
            boolean custom = data.sound != null && !data.sound.isEmpty()
                || hasSound(data.soundBreak) || hasSound(data.soundStep) || hasSound(data.soundPlace)
                || hasSound(data.soundHit) || hasSound(data.soundFall);

            if (custom)
            {
                base = new BlockSoundGroup(1F, 1F,
                    resolveSound(data.soundBreak, base.getBreakSound()),
                    resolveSound(data.soundStep, base.getStepSound()),
                    resolveSound(data.soundPlace, base.getPlaceSound()),
                    resolveSound(data.soundHit, base.getHitSound()),
                    resolveSound(data.soundFall, base.getFallSound()));
            }

            this.cachedSoundGroup = base;
            this.cachedSoundVersion = version;

            return base;
        }

        return super.getSoundGroup(state);
    }

    /** Legacy Material sound defaults used when no explicit sound is chosen. */
    private static BlockSoundGroup materialSoundGroup(CustomBlockData data)
    {
        return switch (blockMaterial(data))
        {
            case "WOOD" -> BlockSoundGroup.WOOD;
            case "LEAVES", "TALL_PLANTS", "OCEAN_PLANT", "SEA_GRASS", "FROGSPAWN" -> BlockSoundGroup.GRASS;
            case "SAND" -> BlockSoundGroup.SAND;
            case "GLASS", "BUILDABLE_GLASS" -> BlockSoundGroup.GLASS;
            case "CLOTH", "CARPET" -> BlockSoundGroup.WOOL;
            case "BAMBOO", "BAMBOO_SAPLING" -> BlockSoundGroup.BAMBOO;
            case "GOURD" -> BlockSoundGroup.WOOD;
            case "SNOW", "CRAFTED_SNOW", "POWDER_SNOW" -> BlockSoundGroup.SNOW;
            default -> null;
        };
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

        if (data == null)
        {
            return super.getOpacity(state, world, pos);
        }

        int opacity = Math.max(0, Math.min(15, data.lightOpacity));
        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isPlant() || data.isModelOversized())
        {
            return 0;
        }

        if (data.lightOpacity != 15)
        {
            return opacity;
        }

        /*
         * Custom hitboxes and models that do not fill the block cube use the
         * same light opacity as vanilla non-full shapes: they must not count
         * as a full opaque cube, otherwise grass below would turn into dirt.
         */
        if (form == CustomBlockForm.FULL)
        {
            if (data.customHitbox)
            {
                VoxelShape shape = this.cachedHitboxShape(data, state, null, null, this.outlineShapeCache);

                if (!isShapeFullCube(shape))
                {
                    return state.isTransparent(world, pos) ? 0 : 1;
                }
            }
            else if (this.hasNonFullModel(data))
            {
                return 1;
            }
        }

        /* Full blocks and Leaves always override the light block amount in
           MCreator; other bases only when lightOpacity differs from 15. */
        if (form == CustomBlockForm.FULL || form == CustomBlockForm.LEAVES)
        {
            return opacity;
        }

        /* Vanilla AbstractBlock default: opaque full cubes block all light,
           sky-transparent shapes block none, remaining shapes block 1. */
        int maxLight = world == null ? 15 : world.getMaxLightLevel();

        if (state.isOpaqueFullCube(world, pos))
        {
            return maxLight;
        }

        return state.isTransparent(world, pos) ? 0 : 1;
    }

    @Override
    public boolean isTransparent(BlockState state, BlockView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isPlant() || data.isModelOversized() || this.hasNonFullModel(data))
            {
                return true;
            }

            /* MCreator propagatesSkylightDown override for basic full blocks
               and Leaves when lightOpacity is 0. */
            if ((form == CustomBlockForm.FULL || form == CustomBlockForm.LEAVES) && data.lightOpacity == 0)
            {
                return data.waterlogged ? state.getFluidState().isEmpty() : true;
            }

            /* Vanilla HorizontalConnectingBlock (fences, panes) and WallBlock. */
            if (form.isFence() || form.isPane() || form.isWall())
            {
                return !(state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED));
            }
        }

        return super.isTransparent(state, world, pos);
    }

    @Override
    public boolean hasSidedTransparency(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isPlant() || this.hasNonFullModel(data))
            {
                return true;
            }

            if (form.isStairs())
            {
                return true;
            }

            if (form.isSlab())
            {
                return !state.contains(Properties.SLAB_TYPE)
                    || state.get(Properties.SLAB_TYPE) != SlabType.DOUBLE;
            }
        }

        return super.hasSidedTransparency(state);
    }

    @Override
    public boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (this.hasNonFullModel(data))
            {
                return false;
            }

            if (form.isPane() && stateFrom.isOf(this))
            {
                if (!direction.getAxis().isHorizontal())
                {
                    return true;
                }

                BooleanProperty property = connectionProperty(direction);
                BooleanProperty opposite = connectionProperty(direction.getOpposite());

                if (property != null && state.contains(property) && state.get(property)
                    && stateFrom.contains(opposite) && stateFrom.get(opposite))
                {
                    return true;
                }
            }

            /* "Connected sides" hides shared faces between adjacent blocks
               of the same type only where the neighbour's actual shape covers
               the face, matching vanilla shape culling and avoiding holes
               between slabs/stairs of different halves. Partial bases also
               use this shape culling by default when transparent parts
               disabled vanilla occlusion; full blocks and leaves only hide
               shared faces when connected sides is enabled. Panes use the
               vanilla PaneBlock logic above. */
            if (stateFrom.getBlock() == this && !form.isPane()
                && (data.bothSides || (form != CustomBlockForm.FULL && form != CustomBlockForm.LEAVES)))
            {
                VoxelShape currentShape = this.cullingShape(state);
                VoxelShape neighborShape = stateFrom == state ? currentShape : this.cullingShape(stateFrom);

                return coversFace(currentShape, neighborShape, direction);
            }
        }

        return super.isSideInvisible(state, stateFrom, direction);
    }

    private boolean hasNonFullModel(CustomBlockData data)
    {
        if (data == null || data.model == null || data.model.trim().isEmpty())
        {
            return false;
        }

        return data.isModelOversized()
            || !mchorse.mappet.client.renders.block.ConfigMeshParser.isModelFullCube(data.model);
    }

    private VoxelShape cullingShape(BlockState state)
    {
        VoxelShape shape = this.getCullingShape(state, null, BlockPos.ORIGIN);

        return shape == null ? VoxelShapes.fullCube() : shape;
    }

    /**
     * Vanilla Block#shouldDrawSide shape test: hides the face only when the
     * neighbour shape fully covers the current block's boundary face.
     */
    private static boolean coversFace(VoxelShape currentShape, VoxelShape neighborShape, Direction direction)
    {
        if (currentShape == VoxelShapes.fullCube() && neighborShape == VoxelShapes.fullCube())
        {
            return true;
        }

        VoxelShape currentFace = currentShape.getFace(direction);

        if (currentFace.isEmpty())
        {
            return false;
        }

        VoxelShape neighborFace = neighborShape.getFace(direction.getOpposite());

        if (neighborFace.isEmpty())
        {
            return false;
        }

        Direction.Axis axis = direction.getAxis();
        VoxelShape currentFlat = flattenFace(currentFace, axis);
        VoxelShape neighborFlat = flattenFace(neighborFace, axis);

        if (currentFlat.isEmpty() || neighborFlat.isEmpty())
        {
            return false;
        }

        return !VoxelShapes.matchesAnywhere(currentFlat, neighborFlat, BooleanBiFunction.ONLY_FIRST);
    }

    private static VoxelShape flattenFace(VoxelShape face, Direction.Axis axis)
    {
        VoxelShape flat = VoxelShapes.empty();

        for (Box box : face.getBoundingBoxes())
        {
            VoxelShape projected = switch (axis)
            {
                case X -> VoxelShapes.cuboid(0D, box.minY, box.minZ, 1D, box.maxY, box.maxZ);
                case Y -> VoxelShapes.cuboid(box.minX, 0D, box.minZ, box.maxX, 1D, box.maxZ);
                default -> VoxelShapes.cuboid(box.minX, box.minY, 0D, box.maxX, box.maxY, 1D);
            };

            flat = VoxelShapes.union(flat, projected);
        }

        return flat;
    }

    private static BlockState rotateConnections(BlockState state,
        java.util.function.UnaryOperator<Direction> mapper)
    {
        Direction[] directions = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        boolean[] values = new boolean[4];

        for (int i = 0; i < directions.length; i++)
        {
            BooleanProperty property = connectionProperty(directions[i]);

            values[i] = property != null && state.contains(property) && state.get(property);
        }

        BlockState result = state;

        for (int i = 0; i < directions.length; i++)
        {
            BooleanProperty property = connectionProperty(directions[i]);

            if (property == null || !state.contains(property))
            {
                continue;
            }

            BooleanProperty target = connectionProperty(mapper.apply(directions[i]));

            if (target != null && result.contains(target))
            {
                result = result.with(target, values[i]);
            }
        }

        return result;
    }

    private static BlockState rotateWallShapes(BlockState state,
        java.util.function.UnaryOperator<Direction> mapper)
    {
        Direction[] directions = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        WallShape[] values = new WallShape[4];

        for (int i = 0; i < directions.length; i++)
        {
            EnumProperty<WallShape> property = wallShapeProperty(directions[i]);

            if (property != null && state.contains(property))
            {
                values[i] = state.get(property);
            }
        }

        BlockState result = state;

        for (int i = 0; i < directions.length; i++)
        {
            EnumProperty<WallShape> property = wallShapeProperty(directions[i]);

            if (property == null || values[i] == null)
            {
                continue;
            }

            EnumProperty<WallShape> target = wallShapeProperty(mapper.apply(directions[i]));

            if (target != null && result.contains(target))
            {
                result = result.with(target, values[i]);
            }
        }

        return result;
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form == CustomBlockForm.FULL)
            {
                String mode = data.rotationMode == null ? "none" : data.rotationMode;

                if (("y_player".equals(mode) || "y_face".equals(mode))
                    && state.contains(Properties.HORIZONTAL_FACING))
                {
                    return state.with(Properties.HORIZONTAL_FACING,
                        rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));
                }

                if (("du_player".equals(mode) || "du_face".equals(mode)) && state.contains(Properties.FACING))
                {
                    return state.with(Properties.FACING, rotation.rotate(state.get(Properties.FACING)));
                }

                if ("log".equals(mode) && state.contains(Properties.AXIS))
                {
                    Direction.Axis axis = state.get(Properties.AXIS);

                    if (rotation == BlockRotation.CLOCKWISE_90 || rotation == BlockRotation.COUNTERCLOCKWISE_90)
                    {
                        axis = axis == Direction.Axis.X ? Direction.Axis.Z
                            : axis == Direction.Axis.Z ? Direction.Axis.X : axis;
                    }

                    return state.with(Properties.AXIS, axis);
                }
            }
            else if (form.isStairs())
            {
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    return state.with(Properties.HORIZONTAL_FACING,
                        rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));
                }
            }
            else if (form.isFence() || form.isPane())
            {
                return rotateConnections(state, rotation::rotate);
            }
            else if (form.isWall())
            {
                return rotateWallShapes(state, rotation::rotate);
            }
            else if (form.isDoor() || form.isTrapdoor() || form.isFenceGate() || form.isButton())
            {
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    return state.with(Properties.HORIZONTAL_FACING,
                        rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));
                }
            }
            else if (form.isEndRod() && state.contains(Properties.FACING))
            {
                return state.with(Properties.FACING, rotation.rotate(state.get(Properties.FACING)));
            }
        }

        return super.rotate(state, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form == CustomBlockForm.FULL)
            {
                String mode = data.rotationMode == null ? "none" : data.rotationMode;

                if (("y_player".equals(mode) || "y_face".equals(mode))
                    && state.contains(Properties.HORIZONTAL_FACING))
                {
                    return state.with(Properties.HORIZONTAL_FACING,
                        mirror.apply(state.get(Properties.HORIZONTAL_FACING)));
                }

                if (("du_player".equals(mode) || "du_face".equals(mode)) && state.contains(Properties.FACING))
                {
                    return state.with(Properties.FACING, mirror.apply(state.get(Properties.FACING)));
                }
            }
            else if (form.isStairs())
            {
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    Direction facing = state.get(Properties.HORIZONTAL_FACING);
                    StairShape shape = state.contains(Properties.STAIR_SHAPE)
                        ? state.get(Properties.STAIR_SHAPE) : StairShape.STRAIGHT;
                    boolean flip = mirror == BlockMirror.LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z
                        || mirror == BlockMirror.FRONT_BACK && facing.getAxis() == Direction.Axis.X;

                    state = state.with(Properties.HORIZONTAL_FACING, mirror.apply(facing));

                    if (flip && state.contains(Properties.STAIR_SHAPE))
                    {
                        StairShape swapped = switch (shape)
                        {
                            case INNER_LEFT -> StairShape.INNER_RIGHT;
                            case INNER_RIGHT -> StairShape.INNER_LEFT;
                            case OUTER_LEFT -> StairShape.OUTER_RIGHT;
                            case OUTER_RIGHT -> StairShape.OUTER_LEFT;
                            default -> shape;
                        };

                        state = state.with(Properties.STAIR_SHAPE, swapped);
                    }

                    return state;
                }
            }
            else if (form.isFence() || form.isPane())
            {
                return rotateConnections(state, mirror::apply);
            }
            else if (form.isWall())
            {
                return rotateWallShapes(state, mirror::apply);
            }
            else if (form.isDoor())
            {
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    state = state.with(Properties.HORIZONTAL_FACING,
                        mirror.apply(state.get(Properties.HORIZONTAL_FACING)));

                    if (mirror != BlockMirror.NONE && state.contains(Properties.DOOR_HINGE))
                    {
                        state = state.with(Properties.DOOR_HINGE,
                            state.get(Properties.DOOR_HINGE) == DoorHinge.LEFT ? DoorHinge.RIGHT : DoorHinge.LEFT);
                    }

                    return state;
                }
            }
            else if (form.isTrapdoor() || form.isFenceGate() || form.isButton())
            {
                if (state.contains(Properties.HORIZONTAL_FACING))
                {
                    return state.with(Properties.HORIZONTAL_FACING,
                        mirror.apply(state.get(Properties.HORIZONTAL_FACING)));
                }
            }
            else if (form.isEndRod() && state.contains(Properties.FACING))
            {
                return state.with(Properties.FACING, mirror.apply(state.get(Properties.FACING)));
            }
        }

        return super.mirror(state, mirror);
    }

    @Override
    public VoxelShape getSidesShape(BlockState state, BlockView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isLeaves())
            {
                return VoxelShapes.empty();
            }

            if (form.isFenceGate() && state.contains(Properties.OPEN))
            {
                if (state.get(Properties.OPEN))
                {
                    return VoxelShapes.empty();
                }

                boolean axisZ = horizontalFacing(state).getAxis() == Direction.Axis.Z;

                return axisZ
                    ? VoxelShapes.cuboid(0D, 5D / 16D, 6D / 16D, 1D, 1.5D, 10D / 16D)
                    : VoxelShapes.cuboid(6D / 16D, 5D / 16D, 0D, 10D / 16D, 1.5D, 1D);
            }
        }

        return super.getSidesShape(state, world, pos);
    }

    @Override
    public long getRenderingSeed(BlockState state, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && CustomBlockForm.byName(data.form).isDoor()
            && state.contains(Properties.DOUBLE_BLOCK_HALF))
        {
            int lowerOffset = state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? 0 : 1;

            return net.minecraft.util.math.MathHelper.hashCode(pos.getX(), pos.getY() - lowerOffset, pos.getZ());
        }

        return super.getRenderingSeed(state, pos);
    }

    @Override
    public boolean canMobSpawnInside(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && CustomBlockForm.byName(data.form).isPressurePlate())
        {
            return false;
        }

        return super.canMobSpawnInside(state);
    }

    @Override
    public VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            if (form.isFence() || form.isFenceGate())
            {
                VoxelShape cached = this.cullingShapeCache.get(state);

                if (cached != null)
                {
                    return cached;
                }

                if (form.isFence())
                {
                    VoxelShape shape = VoxelShapes.cuboid(6D / 16D, 0D, 6D / 16D, 10D / 16D, 1D, 10D / 16D);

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

                        /* Vanilla FenceBlock culling shapes: 2px rails from y 6 to 15. */
                        VoxelShape arm = switch (direction)
                        {
                            case NORTH -> VoxelShapes.cuboid(7D / 16D, 6D / 16D, 0D, 9D / 16D, 15D / 16D, 9D / 16D);
                            case SOUTH -> VoxelShapes.cuboid(7D / 16D, 6D / 16D, 7D / 16D, 9D / 16D, 15D / 16D, 1D);
                            case WEST -> VoxelShapes.cuboid(0D, 6D / 16D, 7D / 16D, 9D / 16D, 15D / 16D, 9D / 16D);
                            default -> VoxelShapes.cuboid(7D / 16D, 6D / 16D, 7D / 16D, 1D, 15D / 16D, 9D / 16D);
                        };

                        shape = VoxelShapes.union(shape, arm);
                    }

                    this.cullingShapeCache.put(state, shape);

                    return shape;
                }

                boolean inWall = state.contains(Properties.IN_WALL) && state.get(Properties.IN_WALL);
                double y1 = inWall ? 2D / 16D : 5D / 16D;
                double y2 = inWall ? 13D / 16D : 1D;
                boolean axisZ = horizontalFacing(state).getAxis() == Direction.Axis.Z;
                VoxelShape shape;

                if (axisZ)
                {
                    shape = VoxelShapes.union(
                        VoxelShapes.cuboid(0D, y1, 7D / 16D, 2D / 16D, y2, 9D / 16D),
                        VoxelShapes.cuboid(14D / 16D, y1, 7D / 16D, 1D, y2, 9D / 16D));
                }
                else
                {
                    shape = VoxelShapes.union(
                        VoxelShapes.cuboid(7D / 16D, y1, 0D, 9D / 16D, y2, 2D / 16D),
                        VoxelShapes.cuboid(7D / 16D, y1, 14D / 16D, 9D / 16D, y2, 1D));
                }

                this.cullingShapeCache.put(state, shape);

                return shape;
            }
        }

        return super.getCullingShape(state, world, pos);
    }

    @Override
    public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        if (this.isForm(CustomBlockForm.FENCE))
        {
            /* Vanilla FenceBlock lets the camera use the shorter outline shape. */
            return this.getOutlineShape(state, world, pos, context);
        }

        if (this.isForm(CustomBlockForm.PANE))
        {
            /* Vanilla PaneBlock lets the camera pass through panes. */
            return VoxelShapes.empty();
        }

        return super.getCameraCollisionShape(state, world, pos, context);
    }

    /** Live equivalent of vanilla AbstractBlockState#shouldBeSolid for MCreator bases. */
    public boolean isSolidState(BlockState state, CustomBlockData data)
    {
        if (data == null)
        {
            return true;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (!data.collidable)
        {
            return false;
        }

        VoxelShape shape;

        if (form == CustomBlockForm.FULL)
        {
            shape = data.customHitbox
                ? this.cachedHitboxShape(data, state, null, null, this.collisionShapeCache)
                : VoxelShapes.fullCube();
        }
        else
        {
            shape = this.collisionShapeCache.get(state);

            if (shape == null)
            {
                shape = this.collisionShapeCache.computeIfAbsent(state, key -> computeFormShape(key, data, true));
            }
        }

        if (shape.isEmpty())
        {
            return false;
        }

        Box box = shape.getBoundingBox();

        return box.getAverageSideLength() >= 0.7291666666666666D || box.getYLength() >= 1D;
    }

    @Override
    public boolean emitsRedstonePower(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return false;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (data.emitsRedstone)
        {
            return true;
        }

        return form.isPressurePlate() || form.isButton();
    }

    @Override
    public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return 0;
        }

        if (data.emitsRedstone)
        {
            return Math.max(0, Math.min(15, data.redstonePower));
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isPressurePlate() || form.isButton())
        {
            return state.contains(Properties.POWERED) && state.get(Properties.POWERED) ? 15 : 0;
        }

        return 0;
    }

    @Override
    public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return 0;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isPressurePlate())
        {
            return direction == Direction.UP && state.contains(Properties.POWERED) && state.get(Properties.POWERED)
                ? 15 : 0;
        }

        if (form.isButton())
        {
            return state.contains(Properties.POWERED) && state.get(Properties.POWERED)
                && state.contains(Properties.WALL_MOUNT_LOCATION) && direction == buttonMountDirection(state)
                ? 15 : 0;
        }

        /* MCreator only generates getSignal (weak power), not getDirectSignal. */
        return 0;
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            CustomBlockForm form = CustomBlockForm.byName(data.form);

            switch (form)
            {
                case STAIRS:
                case FENCE:
                case WALL:
                case PANE:
                    return false;
                case SLAB:
                    return type == NavigationType.WATER
                        && world.getFluidState(pos).isIn(FluidTags.WATER);
                case DOOR:
                case FENCE_GATE:
                    return (type == NavigationType.LAND || type == NavigationType.AIR)
                        && state.contains(Properties.OPEN) && state.get(Properties.OPEN);
                case TRAPDOOR:
                    if (type == NavigationType.LAND || type == NavigationType.AIR)
                    {
                        return state.contains(Properties.OPEN) && state.get(Properties.OPEN);
                    }

                    return type == NavigationType.WATER && state.contains(Properties.WATERLOGGED)
                        && state.get(Properties.WATERLOGGED);
                default:
                    /* AbstractBlock default used by full blocks, leaves, buttons,
                       pressure plates and end rods. */
                    if (type == NavigationType.WATER)
                    {
                        return world.getFluidState(pos).isIn(FluidTags.WATER);
                    }

                    return (type == NavigationType.LAND || type == NavigationType.AIR)
                        && !state.isFullCube(world, pos);
            }
        }

        return super.canPathfindThrough(state, world, pos, type);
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

        if (data.customHitbox)
        {
            return this.cachedHitboxShape(data, state, world, pos, this.outlineShapeCache);
        }

        if (form == CustomBlockForm.FULL)
        {
            return VoxelShapes.fullCube();
        }

        VoxelShape cached = this.outlineShapeCache.get(state);

        if (cached != null)
        {
            return cached;
        }

        return this.outlineShapeCache.computeIfAbsent(state, key -> computeFormShape(key, data, false));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return super.getCollisionShape(state, world, pos, context);
        }

        if (data.customHitbox)
        {
            return data.collidable
                ? this.cachedHitboxShape(data, state, world, pos, this.collisionShapeCache)
                : VoxelShapes.empty();
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (form.isPlant())
        {
            return data.collidable ? VoxelShapes.fullCube() : VoxelShapes.empty();
        }

        if (!data.collidable)
        {
            return VoxelShapes.empty();
        }

        if (form == CustomBlockForm.FULL)
        {
            return data.customHitbox
                ? this.cachedHitboxShape(data, state, world, pos, this.collisionShapeCache)
                : VoxelShapes.fullCube();
        }

        VoxelShape cached = this.collisionShapeCache.get(state);

        if (cached != null)
        {
            return cached;
        }

        return this.collisionShapeCache.computeIfAbsent(state, key -> computeFormShape(key, data, true));
    }

    /**
     * Custom hitboxes with many boxes are expensive to union on every call,
     * and custom blocks use dynamic bounds so vanilla cannot cache them. Cache
     * the base shape per block state and only apply the positional model offset
     * on top of the cached shape.
     */
    private VoxelShape cachedHitboxShape(CustomBlockData data, BlockState state, BlockView world, BlockPos pos,
        Map<BlockState, VoxelShape> cache)
    {
        VoxelShape shape = cache.computeIfAbsent(state, key -> CustomContentHelper.hitboxShape(data, key, null, null));

        if (!data.disableOffset && world != null && pos != null)
        {
            try
            {
                Vec3d offset = state.getModelOffset(world, pos);

                if (offset != null && (offset.x != 0D || offset.y != 0D || offset.z != 0D))
                {
                    shape = shape.offset(offset.x, offset.y, offset.z);
                }
            }
            catch (Exception ignored)
            {
            }
        }

        return shape;
    }

    private static VoxelShape computeFormShape(BlockState state, CustomBlockData data, boolean collision)
    {
        CustomBlockForm form = CustomBlockForm.byName(data.form);

        switch (form)
        {
            case SLAB:
                SlabType type = state.contains(Properties.SLAB_TYPE) ? state.get(Properties.SLAB_TYPE) : SlabType.BOTTOM;

                if (type == SlabType.DOUBLE)
                {
                    return VoxelShapes.fullCube();
                }

                return type == SlabType.TOP
                    ? VoxelShapes.cuboid(0D, 0.5D, 0D, 1D, 1D, 1D)
                    : VoxelShapes.cuboid(0D, 0D, 0D, 1D, 0.5D, 1D);
            case STAIRS:
                return computeStairsShape(state);
            case FENCE:
                return computeFenceShape(state, collision);
            case WALL:
                return computeWallShape(state, collision);
            case PANE:
                return computePaneShape(state);
            case DOOR:
                return computeDoorShape(state);
            case TRAPDOOR:
                return computeTrapdoorShape(state);
            case FENCE_GATE:
                return computeFenceGateShape(state, collision);
            case PRESSURE_PLATE:
                boolean platePowered = state.contains(Properties.POWERED) && state.get(Properties.POWERED);

                return platePowered
                    ? VoxelShapes.cuboid(1D / 16D, 0D, 1D / 16D, 15D / 16D, 0.5D / 16D, 15D / 16D)
                    : VoxelShapes.cuboid(1D / 16D, 0D, 1D / 16D, 15D / 16D, 1D / 16D, 15D / 16D);
            case BUTTON:
                return computeButtonShape(state);
            case END_ROD:
                return computeEndRodShape(state);
            case PLANT:
                return VoxelShapes.cuboid(5D / 16D, 0D, 5D / 16D, 11D / 16D, 10D / 16D, 11D / 16D);
            default:
                return VoxelShapes.fullCube();
        }
    }

    private static VoxelShape rotateBox(double x1, double y1, double z1, double x2, double y2, double z2,
        int xRot, int yRot)
    {
        double[] xs = {x1 / 16D, x2 / 16D};
        double[] ys = {y1 / 16D, y2 / 16D};
        double[] zs = {z1 / 16D, z2 / 16D};
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;

        for (double px : xs)
        {
            for (double py : ys)
            {
                for (double pz : zs)
                {
                    double x = px;
                    double y = py;
                    double z = pz;

                    if (xRot == 90)
                    {
                        double ny = z;
                        double nz = 1D - y;
                        y = ny;
                        z = nz;
                    }
                    else if (xRot == 180)
                    {
                        y = 1D - y;
                        z = 1D - z;
                    }
                    else if (xRot == 270)
                    {
                        double ny = 1D - z;
                        double nz = y;
                        y = ny;
                        z = nz;
                    }

                    if (yRot == 90)
                    {
                        double nx = 1D - z;
                        double nz = x;
                        x = nx;
                        z = nz;
                    }
                    else if (yRot == 180)
                    {
                        x = 1D - x;
                        z = 1D - z;
                    }
                    else if (yRot == 270)
                    {
                        double nx = z;
                        double nz = 1D - x;
                        x = nx;
                        z = nz;
                    }

                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    minZ = Math.min(minZ, z);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                    maxZ = Math.max(maxZ, z);
                }
            }
        }

        return VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static int facingDegrees(Direction facing)
    {
        if (facing == Direction.EAST)
        {
            return 90;
        }

        if (facing == Direction.SOUTH)
        {
            return 180;
        }

        if (facing == Direction.WEST)
        {
            return 270;
        }

        return 0;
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
        BlockHalf half = state.contains(Properties.BLOCK_HALF)
            ? state.get(Properties.BLOCK_HALF) : BlockHalf.BOTTOM;

        if (isStairsState(front) && front.contains(Properties.BLOCK_HALF)
            && front.get(Properties.BLOCK_HALF) == half)
        {
            Direction frontFacing = horizontalFacing(front);

            if (frontFacing.getAxis() != facing.getAxis()
                && isDifferentStairsOrientation(state, world, pos, frontFacing.getOpposite()))
            {
                return frontFacing == facing.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT;
            }
        }

        BlockState back = world.getBlockState(pos.offset(facing.getOpposite()));

        if (isStairsState(back) && back.contains(Properties.BLOCK_HALF)
            && back.get(Properties.BLOCK_HALF) == half)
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

    private static boolean isDifferentStairsOrientation(BlockState state, BlockView world, BlockPos pos,
        Direction direction)
    {
        BlockState neighbor = world.getBlockState(pos.offset(direction));

        if (!isStairsState(neighbor))
        {
            return true;
        }

        return horizontalFacing(neighbor) != horizontalFacing(state)
            || neighbor.contains(Properties.BLOCK_HALF) != state.contains(Properties.BLOCK_HALF)
            || (state.contains(Properties.BLOCK_HALF)
                && neighbor.get(Properties.BLOCK_HALF) != state.get(Properties.BLOCK_HALF));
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

    private static VoxelShape computeStairsShape(BlockState state)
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

    private static VoxelShape computeFenceShape(BlockState state, boolean collision)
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

            /* Vanilla fence shapes use 4px rails (6..10), 2px wider than the model. */
            VoxelShape arm = switch (direction)
            {
                case NORTH -> VoxelShapes.cuboid(thickness1, 0D, 0D, thickness2, height, thickness2);
                case SOUTH -> VoxelShapes.cuboid(thickness1, 0D, thickness1, thickness2, height, 1D);
                case WEST -> VoxelShapes.cuboid(0D, 0D, thickness1, thickness2, height, thickness2);
                default -> VoxelShapes.cuboid(thickness1, 0D, thickness1, 1D, height, thickness2);
            };

            shape = VoxelShapes.union(shape, arm);
        }

        return shape;
    }

    private static VoxelShape computeWallShape(BlockState state, boolean collision)
    {
        double height = collision ? 1.5D : 1D;
        double x1 = 4D / 16D, x2 = 12D / 16D;
        VoxelShape shape = VoxelShapes.empty();

        if (state.contains(Properties.UP) && state.get(Properties.UP))
        {
            shape = VoxelShapes.cuboid(x1, 0D, x1, x2, height, x2);
        }

        for (Direction direction : Direction.values())
        {
            EnumProperty<WallShape> property = wallShapeProperty(direction);

            if (property == null || !state.contains(property))
            {
                continue;
            }

            WallShape wallShape = state.get(property);

            if (wallShape == WallShape.NONE)
            {
                continue;
            }

            double armHeight = collision ? 1.5D : (wallShape == WallShape.TALL ? 1D : 14D / 16D);
            /* Vanilla walls use 6px wide arms extending to 11/16 from the edge. */
            VoxelShape arm = switch (direction)
            {
                case NORTH -> VoxelShapes.cuboid(5D / 16D, 0D, 0D, 11D / 16D, armHeight, 11D / 16D);
                case SOUTH -> VoxelShapes.cuboid(5D / 16D, 0D, 5D / 16D, 11D / 16D, armHeight, 1D);
                case WEST -> VoxelShapes.cuboid(0D, 0D, 5D / 16D, 11D / 16D, armHeight, 11D / 16D);
                default -> VoxelShapes.cuboid(5D / 16D, 0D, 5D / 16D, 1D, armHeight, 11D / 16D);
            };

            shape = VoxelShapes.union(shape, arm);
        }

        return shape;
    }

    private static VoxelShape computePaneShape(BlockState state)
    {
        VoxelShape shape = VoxelShapes.cuboid(7D / 16D, 0D, 7D / 16D, 9D / 16D, 1D, 9D / 16D);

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
                case NORTH -> VoxelShapes.cuboid(7D / 16D, 0D, 0D, 9D / 16D, 1D, 7D / 16D);
                case SOUTH -> VoxelShapes.cuboid(7D / 16D, 0D, 9D / 16D, 9D / 16D, 1D, 1D);
                case WEST -> VoxelShapes.cuboid(0D, 0D, 7D / 16D, 7D / 16D, 1D, 9D / 16D);
                default -> VoxelShapes.cuboid(9D / 16D, 0D, 7D / 16D, 1D, 1D, 9D / 16D);
            };

            shape = VoxelShapes.union(shape, arm);
        }

        return shape;
    }

    private static VoxelShape computeDoorShape(BlockState state)
    {
        Direction facing = horizontalFacing(state);
        boolean open = state.contains(Properties.OPEN) && state.get(Properties.OPEN);
        DoorHinge hinge = state.contains(Properties.DOOR_HINGE) ? state.get(Properties.DOOR_HINGE) : DoorHinge.LEFT;
        /* Closed doors sit on the edge opposite their facing regardless of
           the hinge; opening swings the leaf to the hinge side. */
        Direction edge = facing.getOpposite();

        if (open)
        {
            edge = hinge == DoorHinge.RIGHT ? edge.rotateYCounterclockwise() : edge.rotateYClockwise();
        }

        return switch (edge)
        {
            case NORTH -> VoxelShapes.cuboid(0D, 0D, 0D, 1D, 1D, 3D / 16D);
            case WEST -> VoxelShapes.cuboid(0D, 0D, 0D, 3D / 16D, 1D, 1D);
            case EAST -> VoxelShapes.cuboid(13D / 16D, 0D, 0D, 1D, 1D, 1D);
            default -> VoxelShapes.cuboid(0D, 0D, 13D / 16D, 1D, 1D, 1D);
        };
    }

    private static VoxelShape computeTrapdoorShape(BlockState state)
    {
        boolean open = state.contains(Properties.OPEN) && state.get(Properties.OPEN);

        if (!open)
        {
            boolean top = state.contains(Properties.BLOCK_HALF) && state.get(Properties.BLOCK_HALF) == BlockHalf.TOP;

            return top
                ? VoxelShapes.cuboid(0D, 13D / 16D, 0D, 1D, 1D, 1D)
                : VoxelShapes.cuboid(0D, 0D, 0D, 1D, 3D / 16D, 1D);
        }

        return switch (horizontalFacing(state))
        {
            case NORTH -> VoxelShapes.cuboid(0D, 0D, 13D / 16D, 1D, 1D, 1D);
            case EAST -> VoxelShapes.cuboid(0D, 0D, 0D, 3D / 16D, 1D, 1D);
            case SOUTH -> VoxelShapes.cuboid(0D, 0D, 0D, 1D, 1D, 3D / 16D);
            default -> VoxelShapes.cuboid(13D / 16D, 0D, 0D, 1D, 1D, 1D);
        };
    }

    private static VoxelShape computeFenceGateShape(BlockState state, boolean collision)
    {
        boolean open = state.contains(Properties.OPEN) && state.get(Properties.OPEN);

        if (collision && open)
        {
            return VoxelShapes.empty();
        }

        boolean inWall = state.contains(Properties.IN_WALL) && state.get(Properties.IN_WALL);
        double height = collision ? 1.5D : inWall ? 13D / 16D : 1D;
        Direction.Axis axis = horizontalFacing(state).getAxis();

        return axis == Direction.Axis.Z
            ? VoxelShapes.cuboid(0D, 0D, 6D / 16D, 1D, height, 10D / 16D)
            : VoxelShapes.cuboid(6D / 16D, 0D, 0D, 10D / 16D, height, 1D);
    }

    private static VoxelShape computeButtonShape(BlockState state)
    {
        boolean powered = state.contains(Properties.POWERED) && state.get(Properties.POWERED);
        double height = powered ? 1D : 2D;
        int facing = facingDegrees(state.contains(Properties.HORIZONTAL_FACING)
            ? state.get(Properties.HORIZONTAL_FACING) : Direction.NORTH);
        int xRot = 0;
        int yRot = facing;

        if (state.contains(Properties.WALL_MOUNT_LOCATION))
        {
            WallMountLocation face = state.get(Properties.WALL_MOUNT_LOCATION);

            if (face == WallMountLocation.CEILING)
            {
                xRot = 180;
                yRot = (facing + 180) % 360;
            }
            else if (face == WallMountLocation.WALL)
            {
                xRot = 90;
                yRot = facing;
            }
        }

        return rotateBox(5, 0, 6, 11, height, 10, xRot, yRot);
    }

    private static VoxelShape computeEndRodShape(BlockState state)
    {
        Direction facing = state.contains(Properties.FACING) ? state.get(Properties.FACING) : Direction.UP;
        int xRot = 0;
        int yRot = 0;

        switch (facing)
        {
            case DOWN -> xRot = 180;
            case NORTH -> xRot = 90;
            case SOUTH -> { xRot = 90; yRot = 180; }
            case EAST -> { xRot = 90; yRot = 90; }
            case WEST -> { xRot = 90; yRot = 270; }
            default -> {}
        }

        return rotateBox(6, 0, 6, 10, 16, 10, xRot, yRot);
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

    /** Exact vanilla/MCreator tool check using the dynamic mineable/needs tags. */
    private static boolean canHarvest(PlayerEntity player, CustomBlockData data, BlockState state)
    {
        if (player == null)
        {
            return false;
        }

        if (data == null || !data.requiresTool)
        {
            return true;
        }

        return player.getMainHandStack().isSuitableFor(state);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        super.onPlaced(world, pos, state, placer, stack);

        CustomBlockData data = this.getDefinition();

        /*
         * Mirrors vanilla DoorBlock.onPlaced: the upper half is placed on the
         * client too, so it appears together with the lower half instead of
         * popping in after the server block update.
         */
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

        if (!world.isClient)
        {
            PlayerEntity player = placer instanceof PlayerEntity found ? found : null;
            boolean suppressed = consumePlaceTriggerSuppression(pos, true);

            if (data != null && !suppressed)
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
            CustomBlockData removedData = this.getDefinition();

            if (removedData != null && state.contains(Properties.POWERED) && state.get(Properties.POWERED))
            {
                CustomBlockForm removedForm = CustomBlockForm.byName(removedData.form);

                if (removedForm.isButton())
                {
                    this.updateButtonNeighbors(world, state, pos);
                }
                else if (removedForm.isPressurePlate())
                {
                    world.updateNeighborsAlways(pos, this);
                    world.updateNeighborsAlways(pos.down(), this);
                }
            }

            if (world.getBlockEntity(pos) instanceof TileCustomBlock tile)
            {
                CustomBlockData data = this.getDefinition();

                if (data == null || data.entityDropInventory)
                {
                    tile.dropInventory(world, pos);
                }
            }

        }

        super.onStateReplaced(state, world, pos, newState, moved);
    }

    private void dropCustomBlock(World world, BlockPos pos, BlockState state, PlayerEntity player, int multiplier)
    {
        CustomBlockData data = this.getDefinition();

        if (data == null)
        {
            return;
        }

        boolean dropAllowed = data.dropCondition.blocks.isEmpty()
            || data.dropCondition.execute(CustomContentHelper.createContext(world, pos, player, state, data));

        if (!dropAllowed)
        {
            return;
        }

        boolean dropped = false;
        boolean silkTouch = player != null && EnchantmentHelper.hasSilkTouch(player.getMainHandStack());

        if (silkTouch && data.silkTouchDropsSelf)
        {
            int count = Math.max(1, Math.min(64, multiplier));

            Block.dropStack(world, pos, new ItemStack(CustomContentHelper.itemFor(this.registryId), count));
            dropped = true;
        }

        if (!dropped && !data.drops.isEmpty())
        {
            for (BlockDropData drop : data.drops)
            {
                if (drop == null || drop.itemId == null || drop.itemId.trim().isEmpty())
                {
                    continue;
                }

                if (drop.condition != null && !drop.condition.blocks.isEmpty()
                    && !drop.condition.execute(CustomContentHelper.createContext(world, pos, player, state, data)))
                {
                    continue;
                }

                double chance = Math.max(0D, Math.min(1D, drop.chance));

                if (chance < 1D && world.getRandom().nextDouble() >= chance)
                {
                    continue;
                }

                Identifier itemId = Identifier.tryParse(drop.itemId.trim());

                if (itemId == null)
                {
                    continue;
                }

                Item item = Registries.ITEM.get(itemId);

                if (item == null || item == Items.AIR)
                {
                    continue;
                }

                int min = Math.max(0, Math.min(64, Math.min(drop.minCount, drop.maxCount)));
                int max = Math.max(0, Math.min(64, Math.max(drop.minCount, drop.maxCount)));
                int count = min + (max > min ? world.getRandom().nextInt(max - min + 1) : 0);

                if (count > 0)
                {
                    Block.dropStack(world, pos, new ItemStack(item, count));
                }

                dropped = true;
            }
        }

        if (!dropped && data.drops.isEmpty())
        {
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
                /* MCreator: dropAmount != 1 uses the count directly; the default
                   dropAmount == 1 doubles only for a double slab. */
                int count = Math.max(0, Math.min(64, data.dropCount));

                if (count > 0)
                {
                    if (count == 1)
                    {
                        count = Math.max(1, multiplier);
                    }

                    Block.dropStack(world, pos, new ItemStack(CustomContentHelper.itemFor(this.registryId), count));
                }
            }
        }

        if (data.dropExperience > 0 && world instanceof ServerWorld serverWorld)
        {
            ExperienceOrbEntity.spawn(serverWorld, Vec3d.ofCenter(pos), data.dropExperience);
        }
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

            boolean doorUpper = form.isDoor() && state.contains(Properties.DOUBLE_BLOCK_HALF)
                && state.get(Properties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER;

            if (!doorUpper && data != null && (player == null || !player.isCreative())
                && (!data.requiresTool || canHarvest(player, data, state))
                && mchorse.mappet.items.ItemCustom.canToolDrop(
                    player == null ? null : player.getMainHandStack(), world, pos, player, state))
            {
                int multiplier = form.isSlab() && state.contains(Properties.SLAB_TYPE)
                    && state.get(Properties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1;

                this.dropCustomBlock(world, pos, state, player, multiplier);
            }
        }

        super.onBreak(world, pos, state, player);
    }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player)
    {
        super.onBlockBreakStart(state, world, pos, player);

        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null && !data.triggerClick.isEmpty())
            {
                FacadeBlockSupport.fireEvent(data.triggerClick, world, pos, player, null, null, null, state);
            }
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
        BlockHitResult hit)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            if (this.tryStrip(state, world, pos, player, hand))
            {
                return ActionResult.success(world.isClient);
            }

            CustomBlockForm form = CustomBlockForm.byName(data.form);
            Direction face = hit == null ? null : hit.getSide();
            boolean openGui = data.blockEntity && data.entityInventory && data.entityOpenGui;

            if (form.isDoor() && state.contains(Properties.OPEN))
            {
                if (doorSetType(data).canOpenByHand())
                {
                    boolean open = !state.get(Properties.OPEN);
                    BlockState toggled = state.with(Properties.OPEN, open);

                    if (!world.isClient && this.isInteractCanceled(data, world, pos, player, hand, face, toggled))
                    {
                        return ActionResult.CONSUME;
                    }

                    /* Toggle on both sides like vanilla DoorBlock so the other half opens instantly. */
                    world.setBlockState(pos, toggled, 10);
                    playDoorSound(world, pos, open, data, player);
                    world.emitGameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);

                    return ActionResult.success(world.isClient);
                }
            }
            else if (form.isTrapdoor() && state.contains(Properties.OPEN))
            {
                if (doorSetType(data).canOpenByHand())
                {
                    boolean open = !state.get(Properties.OPEN);
                    BlockState toggled = state.with(Properties.OPEN, open);

                    if (!world.isClient && this.isInteractCanceled(data, world, pos, player, hand, face, toggled))
                    {
                        return ActionResult.CONSUME;
                    }

                    world.setBlockState(pos, toggled, 10);

                    if (state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED))
                    {
                        world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
                    }

                    playTrapdoorSound(world, pos, open, data, player);
                    world.emitGameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);

                    return ActionResult.success(world.isClient);
                }
            }
            else if (form.isFenceGate() && state.contains(Properties.OPEN)
                && state.contains(Properties.HORIZONTAL_FACING))
            {
                BlockState toggled = state;
                boolean open;

                if (state.get(Properties.OPEN))
                {
                    toggled = state.with(Properties.OPEN, false);
                    open = false;
                }
                else
                {
                    Direction playerFacing = player.getHorizontalFacing();

                    if (state.get(Properties.HORIZONTAL_FACING) == playerFacing.getOpposite())
                    {
                        toggled = toggled.with(Properties.HORIZONTAL_FACING, playerFacing);
                    }

                    toggled = toggled.with(Properties.OPEN, true);
                    open = true;
                }

                if (!world.isClient && this.isInteractCanceled(data, world, pos, player, hand, face, toggled))
                {
                    return ActionResult.CONSUME;
                }

                world.setBlockState(pos, toggled, 10);
                playGateSound(world, pos, open, data, player);
                world.emitGameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);

                return ActionResult.success(world.isClient);
            }
            else if (form.isButton() && state.contains(Properties.POWERED))
            {
                if (state.get(Properties.POWERED))
                {
                    return ActionResult.CONSUME;
                }

                if (!world.isClient)
                {
                    BlockState pressed = state.with(Properties.POWERED, true);

                    if (this.isInteractCanceled(data, world, pos, player, hand, face, pressed))
                    {
                        return ActionResult.CONSUME;
                    }

                    world.setBlockState(pos, pressed, Block.NOTIFY_ALL);
                    this.updateButtonNeighbors(world, pressed, pos);
                    world.scheduleBlockTick(pos, this, buttonPressTicks(data));
                    playButtonSound(world, pos, true, data);
                    world.emitGameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
                }

                return ActionResult.success(world.isClient);
            }

            boolean hasInteract = !data.triggerInteract.blocks.isEmpty();

            if (!world.isClient)
            {
                if (hand == Hand.MAIN_HAND && hasInteract
                    && this.isInteractCanceled(data, world, pos, player, hand, face, state))
                {
                    return ActionResult.CONSUME;
                }

                if (openGui && hand == Hand.MAIN_HAND && player != null)
                {
                    net.minecraft.screen.NamedScreenHandlerFactory factory = state.createScreenHandlerFactory(world, pos);

                    if (factory != null)
                    {
                        player.openHandledScreen(factory);
                    }
                }
            }

            if (openGui || (hasInteract && hand == Hand.MAIN_HAND))
            {
                return ActionResult.success(world.isClient);
            }

            return ActionResult.PASS;
        }

        return ActionResult.PASS;
    }

    /** Vanilla axe stripping: turns this block into the configured block, preserving shared properties. */
    private boolean tryStrip(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand)
    {
        if (player == null || hand == null)
        {
            return false;
        }

        CustomBlockData data = this.getDefinition();

        if (data == null || data.stripBlock == null || data.stripBlock.isEmpty())
        {
            return false;
        }

        ItemStack stack = player.getStackInHand(hand);

        if (!isAxeItem(stack))
        {
            return false;
        }

        Identifier id = Identifier.tryParse(data.stripBlock);
        Block target = id == null ? null : Registries.BLOCK.get(id);

        if (target == null || target == Blocks.AIR)
        {
            return false;
        }

        BlockState stripped = target.getDefaultState();

        for (Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet())
        {
            stripped = copyProperty(stripped, entry.getKey(), entry.getValue());
        }

        if (stripped.equals(state))
        {
            return false;
        }

        world.playSound(player, pos, SoundEvents.ITEM_AXE_STRIP, SoundCategory.BLOCKS, 1F, 1F);

        if (!world.isClient)
        {
            world.setBlockState(pos, stripped, 11);
            world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
        }

        return true;
    }

    private static boolean isAxeItem(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }

        if (stack.getItem() instanceof AxeItem || stack.isIn(net.minecraft.registry.tag.ItemTags.AXES))
        {
            return true;
        }

        return stack.getItem() instanceof mchorse.mappet.items.ItemCustom custom && custom.isAxeTool();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState copyProperty(BlockState target, Property property, Comparable value)
    {
        if (property == null || value == null || !target.contains(property))
        {
            return target;
        }

        try
        {
            return target.with(property, value);
        }
        catch (Exception ignored)
        {
            return target;
        }
    }

    /** Fires the interact trigger before the block action; true when a script canceled it. */
    private boolean isInteractCanceled(CustomBlockData data, World world, BlockPos pos, PlayerEntity player,
        Hand hand, Direction face, BlockState state)
    {
        if (data == null || data.triggerInteract.isEmpty())
        {
            return false;
        }

        DataContext context = FacadeBlockSupport.fireEventWithState(data.triggerInteract, world, pos, player,
            null, hand, face, state);

        return context != null && context.isCanceled();
    }
}
