package mchorse.mappet.blocks;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** A configured block whose behavior is read from its definition at runtime. */
public class BlockCustom extends Block
{
    private final String registryId;

    public BlockCustom(String registryId, Settings settings)
    {
        super(settings);
        this.registryId = registryId;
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
    public MutableText getName()
    {
        CustomBlockData data = this.getDefinition();

        return data != null && data.name != null && !data.name.isEmpty() ? Text.literal(data.name) : super.getName();
    }

    @Override
    public float getHardness()
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? (float) data.hardness : super.getHardness();
    }

    @Override
    public float getBlastResistance()
    {
        CustomBlockData data = this.getDefinition();

        return data != null ? (float) data.resistance : super.getBlastResistance();
    }

    @Override
    public BlockSoundGroup getSoundGroup(BlockState state)
    {
        CustomBlockData data = this.getDefinition();

        if (data != null && data.sound != null && !data.sound.isEmpty())
        {
            return CustomContentHelper.soundGroup(data.sound);
        }

        return super.getSoundGroup(state);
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
        return new ItemStack(CustomContentHelper.itemFor(this.registryId));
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
        }
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player)
    {
        if (!world.isClient)
        {
            CustomBlockData data = this.getDefinition();

            if (data != null && data.dropsSelf && (player == null || !player.isCreative()))
            {
                Block.dropStack(world, pos, new ItemStack(CustomContentHelper.itemFor(this.registryId)));
            }

            CustomContentHelper.fireEvent(data, false, true, false, false, world, pos, player,
                Hand.MAIN_HAND, null, state);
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
