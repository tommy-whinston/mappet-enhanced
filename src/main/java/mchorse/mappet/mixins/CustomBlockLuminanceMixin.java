package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reads custom block settings that Minecraft caches on block states from the config live. */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class CustomBlockLuminanceMixin
{
    @Inject(method = "getLuminance", at = @At("HEAD"), cancellable = true)
    private void mappet$customLuminance(CallbackInfoReturnable<Integer> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                int luminance = Math.max(0, Math.min(15, data.luminance));

                if (CustomBlockForm.byName(data.form).isEndRod())
                {
                    luminance = Math.max(luminance, 14);
                }

                cir.setReturnValue(luminance);
            }
        }
    }

    @Inject(method = "getHardness", at = @At("HEAD"), cancellable = true)
    private void mappet$customHardness(BlockView world, BlockPos pos, CallbackInfoReturnable<Float> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.unbreakable ? -1F : (float) data.hardness);
            }
        }
    }

    @Inject(method = "isBurnable", at = @At("HEAD"), cancellable = true)
    private void mappet$customBurnable(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.burnable);
            }
        }
    }

    @Inject(method = "isReplaceable", at = @At("HEAD"), cancellable = true)
    private void mappet$customReplaceable(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.replaceable);
            }
        }
    }

    @Inject(method = "getMapColor", at = @At("HEAD"), cancellable = true)
    private void mappet$customMapColor(BlockView world, BlockPos pos, CallbackInfoReturnable<MapColor> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(BlockCustom.resolveMapColor(data.mapColor));
            }
        }
    }

    @Inject(method = "hasModelOffset", at = @At("HEAD"), cancellable = true)
    private void mappet$customHasModelOffset(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue("XZ".equals(data.randomOffset) || "XYZ".equals(data.randomOffset));
            }
        }
    }

    @Inject(method = "getModelOffset", at = @At("HEAD"), cancellable = true)
    private void mappet$customModelOffset(BlockView world, BlockPos pos, CallbackInfoReturnable<Vec3d> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                String type = data.randomOffset == null ? "NONE" : data.randomOffset;

                if (!"XZ".equals(type) && !"XYZ".equals(type))
                {
                    cir.setReturnValue(Vec3d.ZERO);
                    return;
                }

                long hash = MathHelper.hashCode(pos.getX(), 0, pos.getZ());
                float horizontal = state.getBlock().getMaxHorizontalModelOffset();
                double x = MathHelper.clamp(((hash & 15L) / 15.0F - 0.5D) * 0.5D, -horizontal, horizontal);
                double z = MathHelper.clamp((((hash >> 8) & 15L) / 15.0F - 0.5D) * 0.5D, -horizontal, horizontal);

                if ("XZ".equals(type))
                {
                    cir.setReturnValue(new Vec3d(x, 0.0D, z));
                }
                else
                {
                    double y = (((hash >> 4) & 15L) / 15.0D - 1.0D)
                        * state.getBlock().getVerticalModelOffsetMultiplier();

                    cir.setReturnValue(new Vec3d(x, y, z));
                }
            }
        }
    }
}
