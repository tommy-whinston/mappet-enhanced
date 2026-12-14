package mchorse.mappet.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * The visible, full-cube texture block. Slab and stairs variants are registered
 * as hidden blocks and can only be produced by switching the form in the
 * editor; they have no items of their own.
 */
public class BlockFacade extends Block implements BlockEntityProvider, IFacadeBlock
{
    /** Item NBT key that remembers the hidden block form for pick-block. */
    public static final String FORM_TAG = "FacadeForm";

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

        return true;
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
                    .with(StairsBlock.FACING, facing == null ? Direction.NORTH : facing)
                    .with(StairsBlock.HALF, half == null ? BlockHalf.BOTTOM : half)
                    .with(StairsBlock.SHAPE, StairShape.STRAIGHT);

            default:
                return Mappet.facadeBlock.getDefaultState();
        }
    }

    /** Vanilla state used for geometry and culling, so UVs and shapes are exact. */
    public static BlockState template(BlockState state)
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

            default:
                return Blocks.STONE.getDefaultState();
        }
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
        return FacadeBlockSupport.onUse(state, world, pos, player, hand);
    }
}
