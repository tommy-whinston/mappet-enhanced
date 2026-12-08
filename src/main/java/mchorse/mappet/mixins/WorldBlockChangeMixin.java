package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.DaylightDetectorBlock;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.RedstoneTorchBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TargetBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;

@Mixin(World.class)
public abstract class WorldBlockChangeMixin
{
    @Unique private final ThreadLocal<ArrayDeque<BlockState>> mappet$states = ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z", at = @At("HEAD"))
    private void mappet$beforeSetBlockState(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<Boolean> cir)
    {
        if (!mappet$active())
        {
            return;
        }

        World world = (World) (Object) this;

        if (world.isClient || world.getServer() == null || world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        this.mappet$states.get().push(world.getBlockState(pos));
    }

    @Inject(method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z", at = @At("RETURN"))
    private void mappet$afterSetBlockState(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<Boolean> cir)
    {
        ArrayDeque<BlockState> states = this.mappet$states.get();

        if (states.isEmpty())
        {
            return;
        }

        BlockState old = states.pop();

        if (!cir.getReturnValueZ())
        {
            return;
        }

        World world = (World) (Object) this;
        BlockState current = world.getBlockState(pos);

        if (old == current)
        {
            return;
        }

        this.mappet$grow(world, pos, old, current);
        this.mappet$burn(world, pos, old, current);
        this.mappet$redstone(world, pos, old, current);
    }

    private static boolean mappet$active()
    {
        return Mappet.settings != null
                && (!Mappet.settings.blockGrow.isEmpty()
                || !Mappet.settings.blockBurn.isEmpty()
                || !Mappet.settings.blockRedstone.isEmpty());
    }

    @Unique
    private void mappet$grow(World world, BlockPos pos, BlockState old, BlockState current)
    {
        if (Mappet.settings.blockGrow.isEmpty())
        {
            return;
        }

        boolean grow = false;
        int age = -1;

        if (old.getBlock() instanceof CropBlock && current.getBlock() == old.getBlock())
        {
            int previous = old.get(CropBlock.AGE);
            int next = current.get(CropBlock.AGE);

            if (next > previous)
            {
                grow = true;
                age = next;
            }
        }
        else if (old.getBlock() instanceof NetherWartBlock && current.getBlock() == old.getBlock())
        {
            int previous = old.get(NetherWartBlock.AGE);
            int next = current.get(NetherWartBlock.AGE);

            if (next > previous)
            {
                grow = true;
                age = next;
            }
        }
        else if (old.getBlock() instanceof StemBlock && (current.isOf(Blocks.PUMPKIN) || current.isOf(Blocks.MELON)))
        {
            grow = true;
        }
        else if (old.isAir()
                && (current.getBlock() instanceof SugarCaneBlock
                || current.getBlock() instanceof CactusBlock
                || current.getBlock() instanceof BambooBlock
                || current.getBlock() instanceof KelpBlock)
                && world.getBlockState(pos.down()).getBlock() == current.getBlock())
        {
            grow = true;
        }

        if (!grow)
        {
            return;
        }

        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(old.getBlock()).toString())
                .set("new", Registries.BLOCK.getId(current.getBlock()).toString())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        if (age >= 0)
        {
            context.set("age", age);
        }

        Mappet.settings.blockGrow.trigger(context);
    }

    @Unique
    private void mappet$burn(World world, BlockPos pos, BlockState old, BlockState current)
    {
        if (Mappet.settings.blockBurn.isEmpty() || !current.isOf(Blocks.FIRE) || old.isAir() || old.isOf(Blocks.FIRE))
        {
            return;
        }

        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(old.getBlock()).toString())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        Mappet.settings.blockBurn.trigger(context);
    }

    @Unique
    private void mappet$redstone(World world, BlockPos pos, BlockState old, BlockState current)
    {
        if (Mappet.settings.blockRedstone.isEmpty() || (!mappet$isRedstone(old.getBlock()) && !mappet$isRedstone(current.getBlock())))
        {
            return;
        }

        Block block = current.isAir() ? old.getBlock() : current.getBlock();
        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(block).toString())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        if (current.contains(RedstoneWireBlock.POWER))
        {
            context.set("power", current.get(RedstoneWireBlock.POWER));
        }

        Mappet.settings.blockRedstone.trigger(context);
    }

    private static boolean mappet$isRedstone(Block block)
    {
        return block instanceof RedstoneWireBlock
                || block instanceof AbstractRedstoneGateBlock
                || block instanceof RedstoneTorchBlock
                || block instanceof LeverBlock
                || block instanceof ButtonBlock
                || block instanceof ObserverBlock
                || block instanceof DaylightDetectorBlock
                || block instanceof TargetBlock
                || block instanceof TripwireBlock
                || block instanceof TripwireHookBlock;
    }
}
