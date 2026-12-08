package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Explosion.class)
public abstract class ExplosionMixin
{
    @Shadow private World world;

    @Inject(method = "affectWorld", at = @At("HEAD"), cancellable = true)
    private void mappet$beforeAffectWorld(boolean particles, CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.blockExplode.isEmpty() || this.world.isClient || this.world.getServer() == null || this.world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        Explosion explosion = (Explosion) (Object) this;
        Entity source = explosion.getEntity();
        List<BlockPos> canceled = new ArrayList<>();

        for (BlockPos pos : explosion.getAffectedBlocks())
        {
            BlockPos immutable = pos.toImmutable();
            BlockState state = this.world.getBlockState(immutable);

            if (state.isAir())
            {
                continue;
            }

            DataContext context = new DataContext(this.world)
                    .set("block", Registries.BLOCK.getId(state.getBlock()).toString())
                    .set("x", immutable.getX())
                    .set("y", immutable.getY())
                    .set("z", immutable.getZ())
                    .set("dimension", this.world.getRegistryKey().getValue().toString());

            if (source != null)
            {
                context.set("entity", source.getUuidAsString());
                context.set("entity_name", source.getName().getString());
                context.set("entity_type", Registries.ENTITY_TYPE.getId(source.getType()).toString());
            }

            Mappet.settings.blockExplode.trigger(context);

            if (context.isCanceled())
            {
                canceled.add(immutable);
            }
        }

        if (!canceled.isEmpty())
        {
            explosion.getAffectedBlocks().removeAll(canceled);
        }
    }
}
