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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(Explosion.class)
public abstract class ExplosionMixin
{
    @Shadow private World world;

    @Unique private final Map<BlockPos, BlockState> mappet$states = new HashMap<>();

    @Inject(method = "affectWorld", at = @At("HEAD"))
    private void mappet$beforeAffectWorld(boolean particles, CallbackInfo ci)
    {
        this.mappet$states.clear();

        if (Mappet.settings == null || Mappet.settings.blockExplode.isEmpty() || this.world.isClient || this.world.getServer() == null || this.world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        for (BlockPos pos : ((Explosion) (Object) this).getAffectedBlocks())
        {
            BlockPos immutable = pos.toImmutable();

            this.mappet$states.put(immutable, this.world.getBlockState(immutable));
        }
    }

    @Inject(method = "affectWorld", at = @At("TAIL"))
    private void mappet$afterAffectWorld(boolean particles, CallbackInfo ci)
    {
        if (this.mappet$states.isEmpty())
        {
            return;
        }

        Entity source = ((Explosion) (Object) this).getEntity();

        for (Map.Entry<BlockPos, BlockState> entry : this.mappet$states.entrySet())
        {
            BlockPos pos = entry.getKey();
            BlockState old = entry.getValue();

            if (this.world.getBlockState(pos).equals(old))
            {
                continue;
            }

            DataContext context = new DataContext(this.world)
                    .set("block", Registries.BLOCK.getId(old.getBlock()).toString())
                    .set("x", pos.getX())
                    .set("y", pos.getY())
                    .set("z", pos.getZ())
                    .set("dimension", this.world.getRegistryKey().getValue().toString());

            if (source != null)
            {
                context.set("entity", source.getUuidAsString());
                context.set("entity_name", source.getName().getString());
                context.set("entity_type", Registries.ENTITY_TYPE.getId(source.getType()).toString());
            }

            Mappet.settings.blockExplode.trigger(context);
        }

        this.mappet$states.clear();
    }
}
