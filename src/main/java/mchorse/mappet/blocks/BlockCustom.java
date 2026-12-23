package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.blocks.StringStateProperty;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.tile.TileCustomBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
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
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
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
        builder.add(Properties.WATERLOGGED);

        String mode = PENDING_ROTATION_MODE.get();

        if ("y_player".equals(mode) || "y_face".equals(mode))
        {
            builder.add(Boolean.TRUE.equals(PENDING_CAN_TILT.get()) ? Properties.FACING : Properties.HORIZONTAL_FACING);
        }
        else if ("du_player".equals(mode) || "du_face".equals(mode))
        {
            builder.add(Properties.FACING);
        }
        else if ("log".equals(mode))
        {
            builder.add(Properties.AXIS);
        }

        List<Property<?>> pending = PENDING_STATE_PROPERTIES.get();

        if (pending != null)
        {
            for (Property<?> property : pending)
            {
                builder.add(property);
            }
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
        FluidState fluid = context.getWorld().getFluidState(context.getBlockPos());
        boolean water = data != null && data.waterlogged && fluid.isIn(FluidTags.WATER)
            && fluid.getLevel() == 8;

        state = state.with(Properties.WATERLOGGED, water);

        if (data != null)
        {
            if (data.canTilt && state.contains(Properties.FACING)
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

        return state;
    }

    @Override
    public FluidState getFluidState(BlockState state)
    {
        return state.get(Properties.WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public boolean canFillWithFluid(BlockView world, BlockPos pos, BlockState state, Fluid fluid)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.waterlogged && !state.get(Properties.WATERLOGGED)
            && fluid.isIn(FluidTags.WATER);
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

        int result = data.entityInventory
            ? ScreenHandler.calculateComparatorOutput((net.minecraft.inventory.Inventory) tile) : 0;

        if (data.entityEnergy && data.energyCapacity > 0)
        {
            result = Math.max(result, (int) Math.floor(15D * Math.min(tile.getEnergy(), data.energyCapacity) / data.energyCapacity));
        }

        if (data.entityFluid && data.fluidCapacity > 0)
        {
            result = Math.max(result, (int) Math.floor(15D * Math.min(tile.getFluid(), data.fluidCapacity) / data.fluidCapacity));
        }

        return result;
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
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos,
        net.minecraft.entity.ai.pathing.NavigationType type)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
        {
            if ("OPEN".equals(data.aiPathNodeType) || "WALKABLE".equals(data.aiPathNodeType))
            {
                return true;
            }

            if ("BLOCKED".equals(data.aiPathNodeType))
            {
                return false;
            }
        }

        return super.canPathfindThrough(state, world, pos, type);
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

        return data != null && data.boneMeal;
    }

    @Override
    public boolean canGrow(World world, Random random, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.boneMeal;
    }

    @Override
    public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.boneMeal)
        {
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

        return data != null && data.customHitbox ? CustomContentHelper.hitboxShape(data) : VoxelShapes.fullCube();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null)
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

        return VoxelShapes.fullCube();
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

            CustomContentHelper.fireEvent(data, true, false, false, false, world, pos, player, null, null, state);

            if (data != null)
            {
                FacadeBlockSupport.fireEvent(data.triggerPlacedByEntity, world, pos, player, null, null, state);
            }
        }
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null && data.blockEntity && data.entityInventory && data.entityDropInventory
                && world.getBlockEntity(pos) instanceof TileCustomBlock tile)
            {
                tile.dropInventory(world, pos);
            }

            if (data != null && (player == null || !player.isCreative())
                && (!data.requiresTool || canHarvest(player, data)))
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
        if (!world.isClient && hand == Hand.MAIN_HAND)
        {
            CustomContentHelper.fireEvent(this.getDefinition(), false, false, true, false, world, pos, player, hand,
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
