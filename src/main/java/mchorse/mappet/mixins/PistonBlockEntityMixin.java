package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonBlockEntity.class)
public abstract class PistonBlockEntityMixin
{
    @Shadow private BlockState pushedBlock;
    @Shadow private Direction facing;
    @Shadow private boolean extending;
    @Shadow private boolean source;

    @Unique private boolean mappet$pistonEventFired;

    /**
     * Fires after the piston block entity was added to the world. The
     * constructor runs before {@link #getWorld()} is set, so it cannot be used.
     */
    @Inject(method = "setWorld", at = @At("TAIL"))
    private void mappet$setWorld(World world, CallbackInfo ci)
    {
        if (this.mappet$pistonEventFired || !this.source || Mappet.settings == null || Mappet.settings.blockPiston.isEmpty())
        {
            return;
        }

        if (world == null || world.isClient || world.getServer() == null || world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        this.mappet$pistonEventFired = true;

        PistonBlockEntity piston = (PistonBlockEntity) (Object) this;
        BlockPos pos = piston.getPos();
        BlockState state = piston.getCachedState();

        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(state.getBlock()).toString())
                .set("moved", Registries.BLOCK.getId(this.pushedBlock.getBlock()).toString())
                .set("extending", this.extending ? 1 : 0)
                .set("direction", this.facing.getName())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        Mappet.settings.blockPiston.trigger(context);
    }
}
