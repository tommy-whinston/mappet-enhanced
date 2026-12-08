package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonBlockEntity.class)
public abstract class PistonBlockEntityMixin
{
    @Inject(method = "<init>(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;ZZ)V", at = @At("TAIL"))
    private void mappet$init(BlockPos pos, BlockState state, BlockState pushedBlock, Direction direction, boolean extending, boolean source, CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.blockPiston.isEmpty())
        {
            return;
        }

        PistonBlockEntity piston = (PistonBlockEntity) (Object) this;
        var world = piston.getWorld();

        if (world == null || world.isClient || world.getServer() == null || world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(state.getBlock()).toString())
                .set("moved", Registries.BLOCK.getId(pushedBlock.getBlock()).toString())
                .set("extending", extending ? 1 : 0)
                .set("direction", direction.getName())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        Mappet.settings.blockPiston.trigger(context);
    }
}
