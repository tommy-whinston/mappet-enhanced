package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.BlockState;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes custom blocks with enchantment power act as enchanting table bookshelves. */
@Mixin(EnchantingTableBlock.class)
public abstract class EnchantingTableBlockCustomMixin
{
    @Inject(method = "canAccessPowerProvider", at = @At("HEAD"), cancellable = true)
    private static void mappet$customPowerProvider(World world, BlockPos pos, BlockPos offset,
        CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = world.getBlockState(pos.add(offset));

        if (!(state.getBlock() instanceof BlockCustom custom))
        {
            return;
        }

        CustomBlockData data = custom.getDefinition();

        if (data != null && data.enchantmentPower > 0)
        {
            BlockPos between = pos.add(offset.getX() / 2, offset.getY(), offset.getZ() / 2);

            if (world.getBlockState(between).isIn(BlockTags.ENCHANTMENT_POWER_TRANSMITTER))
            {
                cir.setReturnValue(true);
            }
        }
    }
}
