package mchorse.mappet.mixins;

import mchorse.mappet.items.ItemCustom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the custom tool's additional drop condition to vanilla block drops. */
@Mixin(Block.class)
public abstract class BlockDropStacksMixin
{
    @Inject(method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
        at = @At("HEAD"), cancellable = true)
    private static void mappet$toolDropCondition(BlockState state, World world, BlockPos pos, BlockEntity blockEntity,
        Entity entity, ItemStack stack, CallbackInfo ci)
    {
        if (!ItemCustom.canToolDrop(stack, world, pos, entity, state))
        {
            ci.cancel();
        }
    }
}
