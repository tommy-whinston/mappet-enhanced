package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.SaplingBlock;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SaplingBlock.class)
public abstract class SaplingBlockMixin
{
    @Inject(method = "grow", at = @At("TAIL"))
    private void mappet$grow(ServerWorld world, Random random, BlockPos pos, BlockState state, CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.blockGrow.isEmpty() || world.getServer() == null || world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        BlockState current = world.getBlockState(pos);

        if (current.getBlock() == state.getBlock() || current.isAir())
        {
            return;
        }

        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(state.getBlock()).toString())
                .set("new", Registries.BLOCK.getId(current.getBlock()).toString())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        Mappet.settings.blockGrow.trigger(context);
    }
}
