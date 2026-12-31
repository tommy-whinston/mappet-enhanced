package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ChainBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.HorizontalConnectingBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.enums.WallMountLocation;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The visible, full-cube texture block. Slab and stairs variants are registered
 * as hidden blocks and can only be produced by switching the form in the
 * editor; they have no items of their own.
 */
public class BlockFacade extends Block implements BlockEntityProvider, IFacadeBlock
{
    /** Item NBT key that remembers the hidden block form for pick-block. */
    public static final String FORM_TAG = "FacadeForm";
    /** Item NBT key that stores the upper door half data for a copied door. */
    public static final String DOOR_PARTNER_TAG = "FacadeDoorPartner";

    private static final Map<BlockState, BlockState> TEMPLATE_CACHE = new ConcurrentHashMap<>();

    public BlockFacade()
    {
        super(settings());
    }

    public static Settings settings()
    {
        return Settings.create().mapColor(MapColor.STONE_GRAY).strength(1.5F, 6.0F);
    }

    public static FacadeForm formOf(ItemStack stack)
    {
        NbtCompound nbt = stack.getNbt();

        return nbt == null || !nbt.contains(FORM_TAG) ? FacadeForm.FULL : FacadeForm.byName(nbt.getString(FORM_TAG));
    }

    public static boolean hasFormTag(ItemStack stack)
    {
        NbtCompound nbt = stack.getNbt();

        return nbt != null && nbt.contains(FORM_TAG);
    }

    /** Only slabs with identical face data may merge into a double slab. */
    public static boolean sameFacadeTextures(BlockView world, BlockPos pos, ItemStack stack)
    {
        NbtCompound held = net.minecraft.item.BlockItem.getBlockEntityNbt(stack);

        if (held == null)
        {
            return true;
        }

        if (!(world.getBlockEntity(pos) instanceof TileFacade tile))
        {
            return false;
        }

        NbtCompound existing = tile.writeFacadeNbt(new NbtCompound());

        /* BlockItem adds an "id" key that the tile NBT does not have. */
        for (Direction side : Direction.values())
        {
            if (!held.getCompound(side.getName()).equals(existing.getCompound(side.getName())))
            {
                return false;
            }
        }

        for (String key : new String[] {"TriggerPlace", "TriggerBreak", "TriggerInteract", "TriggerClick", "TriggerEdit",
            "RotationMode", "RotationFront", "RotationUp", "CustomHitbox", "Collidable", "Model"})
        {
            if (!Objects.equals(held.get(key), existing.get(key)))
            {
                return false;
            }
        }

        if (!mchorse.mappet.utils.FacadeHitbox.sameBoxes(
            mchorse.mappet.utils.FacadeHitbox.readBoxes(held),
            mchorse.mappet.utils.FacadeHitbox.readBoxes(existing)))
        {
            return false;
        }

        return Objects.equals(Identifier.tryParse(held.getString("Sound")), Identifier.tryParse(existing.getString("Sound")));
    }

    /** Builds the hidden block state for the editor's selected form. */
    public static BlockState buildState(FacadeForm form, Direction facing, BlockHalf half)
    {
        switch (form)
        {
            case SLAB:
                return Mappet.facadeSlabBlock.getDefaultState().with(SlabBlock.TYPE, SlabType.BOTTOM);

            case SLAB_TOP:
                return Mappet.facadeSlabBlock.getDefaultState().with(SlabBlock.TYPE, SlabType.TOP);

            case SLAB_DOUBLE:
                return Mappet.facadeSlabBlock.getDefaultState().with(SlabBlock.TYPE, SlabType.DOUBLE);

            case STAIRS:
                return Mappet.facadeStairsBlock.getDefaultState()
                    .with(StairsBlock.FACING, horizontalFacing(facing))
                    .with(StairsBlock.HALF, half == null ? BlockHalf.BOTTOM : half)
                    .with(StairsBlock.SHAPE, StairShape.STRAIGHT);

            case FENCE:
                return Mappet.facadeFenceBlock.getDefaultState();

            case FENCE_GATE:
                return Mappet.facadeFenceGateBlock.getDefaultState()
                    .with(FenceGateBlock.FACING, horizontalFacing(facing));

            case WALL:
                return Mappet.facadeWallBlock.getDefaultState();

            case CHAIN:
                return Mappet.facadeChainBlock.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.Y);

            case BARS:
                return Mappet.facadeBarsBlock.getDefaultState();

            case TRAPDOOR:
                return Mappet.facadeTrapdoorBlock.getDefaultState()
                    .with(HorizontalFacingBlock.FACING, horizontalFacing(facing))
                    .with(TrapdoorBlock.OPEN, false)
                    .with(TrapdoorBlock.HALF, BlockHalf.BOTTOM)
                    .with(TrapdoorBlock.POWERED, false)
                    .with(TrapdoorBlock.WATERLOGGED, false);

            case PRESSURE_PLATE:
                return Mappet.facadePressurePlateBlock.getDefaultState().with(PressurePlateBlock.POWERED, false);

            case BUTTON:
                return Mappet.facadeButtonBlock.getDefaultState()
                    .with(WallMountedBlock.FACE, WallMountLocation.FLOOR)
                    .with(HorizontalFacingBlock.FACING, horizontalFacing(facing))
                    .with(ButtonBlock.POWERED, false);

            case DOOR:
                return Mappet.facadeDoorBlock.getDefaultState()
                    .with(DoorBlock.FACING, horizontalFacing(facing))
                    .with(DoorBlock.OPEN, false)
                    .with(DoorBlock.HINGE, DoorHinge.LEFT)
                    .with(DoorBlock.POWERED, false)
                    .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);

            default:
                return Mappet.facadeBlock.getDefaultState();
        }
    }

    /** Builds a state for changing form or resyncing shape without losing existing state properties. */
    public static BlockState buildTargetState(BlockState current, FacadeForm form, Direction facing, BlockHalf half,
        World world, BlockPos pos)
    {
        FacadeForm targetForm = form == null ? FacadeForm.FULL : form;
        BlockState target;

        if (current != null && current.getBlock() instanceof IFacadeBlock && FacadeForm.of(current) == targetForm)
        {
            target = current;

            if (targetForm.usesFacing() && facing != null && facing.getAxis().isHorizontal()
                && target.contains(HorizontalFacingBlock.FACING))
            {
                target = target.with(HorizontalFacingBlock.FACING, facing);
            }
        }
        else
        {
            target = buildState(targetForm, facing, half);
        }

        return updateShape(target, world, pos);
    }

    /** Recomputes shape connections of a facade block for the current neighbours. */
    public static BlockState updateShape(BlockState state, World world, BlockPos pos)
    {
        if (state == null || world == null || pos == null || !(state.getBlock() instanceof IFacadeBlock))
        {
            return state;
        }

        FacadeForm form = FacadeForm.of(state);

        if (form == FacadeForm.FULL)
        {
            return state;
        }

        if (form.isStairs())
        {
            return BlockFacadeStairs.withShape(state, world, pos);
        }

        for (Direction direction : Direction.values())
        {
            BlockPos neighborPos = pos.offset(direction);

            state = state.getBlock().getStateForNeighborUpdate(state, direction, world.getBlockState(neighborPos),
                world, pos, neighborPos);
        }

        return state;
    }

    private static Direction horizontalFacing(Direction facing)
    {
        return facing != null && facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
    }

    /** Vanilla state used for geometry and culling, so UVs and shapes are exact. */
    public static BlockState template(BlockState state)
    {
        BlockState cached = TEMPLATE_CACHE.get(state);

        if (cached != null)
        {
            return cached;
        }

        BlockState template = createTemplate(state);

        if (TEMPLATE_CACHE.size() > 4096)
        {
            TEMPLATE_CACHE.clear();
        }

        TEMPLATE_CACHE.put(state, template);

        return template;
    }

    public static void clearTemplateCache()
    {
        TEMPLATE_CACHE.clear();
    }

    private static BlockState createTemplate(BlockState state)
    {
        switch (FacadeForm.of(state))
        {
            case SLAB:
            case SLAB_TOP:
            case SLAB_DOUBLE:
                return Blocks.STONE_SLAB.getDefaultState().with(SlabBlock.TYPE, state.get(SlabBlock.TYPE));

            case STAIRS:
                return Blocks.STONE_STAIRS.getDefaultState()
                    .with(StairsBlock.FACING, state.get(StairsBlock.FACING))
                    .with(StairsBlock.HALF, state.get(StairsBlock.HALF))
                    .with(StairsBlock.SHAPE, state.get(StairsBlock.SHAPE));

            case FENCE:
                return Blocks.OAK_FENCE.getDefaultState()
                    .with(HorizontalConnectingBlock.NORTH, state.get(HorizontalConnectingBlock.NORTH))
                    .with(HorizontalConnectingBlock.EAST, state.get(HorizontalConnectingBlock.EAST))
                    .with(HorizontalConnectingBlock.SOUTH, state.get(HorizontalConnectingBlock.SOUTH))
                    .with(HorizontalConnectingBlock.WEST, state.get(HorizontalConnectingBlock.WEST))
                    .with(HorizontalConnectingBlock.WATERLOGGED, state.get(HorizontalConnectingBlock.WATERLOGGED));

            case FENCE_GATE:
                return Blocks.OAK_FENCE_GATE.getDefaultState()
                    .with(HorizontalFacingBlock.FACING, state.get(FenceGateBlock.FACING))
                    .with(FenceGateBlock.OPEN, state.get(FenceGateBlock.OPEN))
                    .with(FenceGateBlock.POWERED, state.get(FenceGateBlock.POWERED))
                    .with(FenceGateBlock.IN_WALL, state.get(FenceGateBlock.IN_WALL));

            case WALL:
                return Blocks.COBBLESTONE_WALL.getDefaultState()
                    .with(WallBlock.UP, state.get(WallBlock.UP))
                    .with(WallBlock.NORTH_SHAPE, state.get(WallBlock.NORTH_SHAPE))
                    .with(WallBlock.EAST_SHAPE, state.get(WallBlock.EAST_SHAPE))
                    .with(WallBlock.SOUTH_SHAPE, state.get(WallBlock.SOUTH_SHAPE))
                    .with(WallBlock.WEST_SHAPE, state.get(WallBlock.WEST_SHAPE))
                    .with(WallBlock.WATERLOGGED, state.get(WallBlock.WATERLOGGED));

            case CHAIN:
                return Blocks.CHAIN.getDefaultState()
                    .with(PillarBlock.AXIS, state.get(PillarBlock.AXIS))
                    .with(ChainBlock.WATERLOGGED, state.get(ChainBlock.WATERLOGGED));

            case BARS:
                return Blocks.IRON_BARS.getDefaultState()
                    .with(HorizontalConnectingBlock.NORTH, state.get(HorizontalConnectingBlock.NORTH))
                    .with(HorizontalConnectingBlock.EAST, state.get(HorizontalConnectingBlock.EAST))
                    .with(HorizontalConnectingBlock.SOUTH, state.get(HorizontalConnectingBlock.SOUTH))
                    .with(HorizontalConnectingBlock.WEST, state.get(HorizontalConnectingBlock.WEST))
                    .with(HorizontalConnectingBlock.WATERLOGGED, state.get(HorizontalConnectingBlock.WATERLOGGED));

            case TRAPDOOR:
                return Blocks.OAK_TRAPDOOR.getDefaultState()
                    .with(HorizontalFacingBlock.FACING, state.get(HorizontalFacingBlock.FACING))
                    .with(TrapdoorBlock.OPEN, state.get(TrapdoorBlock.OPEN))
                    .with(TrapdoorBlock.HALF, state.get(TrapdoorBlock.HALF))
                    .with(TrapdoorBlock.POWERED, state.get(TrapdoorBlock.POWERED))
                    .with(TrapdoorBlock.WATERLOGGED, state.get(TrapdoorBlock.WATERLOGGED));

            case PRESSURE_PLATE:
                return Blocks.STONE_PRESSURE_PLATE.getDefaultState()
                    .with(PressurePlateBlock.POWERED, state.get(PressurePlateBlock.POWERED));

            case BUTTON:
                return Blocks.STONE_BUTTON.getDefaultState()
                    .with(WallMountedBlock.FACE, state.get(WallMountedBlock.FACE))
                    .with(HorizontalFacingBlock.FACING, state.get(HorizontalFacingBlock.FACING))
                    .with(ButtonBlock.POWERED, state.get(ButtonBlock.POWERED));

            case DOOR:
                return Blocks.OAK_DOOR.getDefaultState()
                    .with(DoorBlock.FACING, state.get(DoorBlock.FACING))
                    .with(DoorBlock.OPEN, state.get(DoorBlock.OPEN))
                    .with(DoorBlock.HINGE, state.get(DoorBlock.HINGE))
                    .with(DoorBlock.POWERED, state.get(DoorBlock.POWERED))
                    .with(DoorBlock.HALF, state.get(DoorBlock.HALF));

            default:
                return Blocks.STONE.getDefaultState();
        }
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customOutlineShape(world, pos);

        return shape != null ? shape : super.getOutlineShape(state, world, pos, context);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context)
    {
        VoxelShape shape = FacadeBlockSupport.customCollisionShape(world, pos);

        return shape != null ? shape : super.getCollisionShape(state, world, pos, context);
    }

    @Override
    public net.minecraft.util.shape.VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos)
    {
        return VoxelShapes.fullCube();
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
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state)
    {
        return FacadeBlockSupport.getPickStack(this, world, pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit)
    {
        return FacadeBlockSupport.onUse(state, world, pos, player, hand, hit);
    }
}
