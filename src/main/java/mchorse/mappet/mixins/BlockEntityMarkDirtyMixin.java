package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMarkDirtyMixin
{
    @Inject(method = "markDirty", at = @At("HEAD"))
    private void mappet$markDirty(CallbackInfo ci)
    {
        if (Mappet.settings == null || Mappet.settings.blockInventoryChange.isEmpty())
        {
            return;
        }

        BlockEntity entity = (BlockEntity) (Object) this;
        World world = entity.getWorld();

        if (!(entity instanceof Inventory) || world == null || world.isClient || world.getServer() == null || world.getServer().getThread() != Thread.currentThread())
        {
            return;
        }

        BlockPos pos = entity.getPos();
        BlockState state = entity.getCachedState();
        DataContext context = new DataContext(world)
                .set("block", Registries.BLOCK.getId(state.getBlock()).toString())
                .set("x", pos.getX())
                .set("y", pos.getY())
                .set("z", pos.getZ())
                .set("dimension", world.getRegistryKey().getValue().toString());

        Mappet.settings.blockInventoryChange.trigger(context);
    }
}
