package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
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
                cir.setReturnValue(Math.max(0, Math.min(15, data.luminance)));
            }
        }
    }

    @Inject(method = "getOpacity", at = @At("HEAD"), cancellable = true)
    private void mappet$customOpacity(BlockView world, BlockPos pos, CallbackInfoReturnable<Integer> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(custom.getOpacity(state, world, pos));
            }
        }
    }

    @Inject(method = "hasRandomTicks", at = @At("HEAD"), cancellable = true)
    private void mappet$customHasRandomTicks(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(custom.hasRandomTicks(state));
            }
        }
    }

    @Inject(method = "isSolid", at = @At("HEAD"), cancellable = true)
    private void mappet$customSolid(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(custom.isSolidState(state, data));
            }
        }
    }

    @Inject(method = "isSolidBlock", at = @At("HEAD"), cancellable = true)
    private void mappet$customRedstoneConductor(BlockView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                /* MCreator: hasTransparency adds .isRedstoneConductor(false);
                   otherwise vanilla default is a full cube shape. */
                cir.setReturnValue(!data.transparent && state.isFullCube(world, pos));
            }
        }
    }

    @Inject(method = "isOpaque", at = @At("HEAD"), cancellable = true)
    private void mappet$customOpaque(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                /* Mirrors MCreator's .noOcclusion(): applied when the block has
                   transparent parts or uses the Leaves base. Read live so the
                   transparency toggle changes neighbour face culling at once. */
                CustomBlockForm form = CustomBlockForm.byName(data.form);
                boolean looseModel = data.model != null && !data.model.trim().isEmpty()
                    && (data.isModelOversized()
                        || !mchorse.mappet.client.renders.block.ConfigMeshParser.isModelFullCube(data.model));

                cir.setReturnValue(!(data.transparent
                    || form == CustomBlockForm.LEAVES
                    || form == CustomBlockForm.FULL && looseModel));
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
                cir.setReturnValue(BlockCustom.isMaterialIgnitedByLava(data));
            }
        }
    }

    @Inject(method = "isLiquid", at = @At("HEAD"), cancellable = true)
    private void mappet$customLiquid(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(BlockCustom.isMaterialLiquid(data));
            }
        }
    }

    @Inject(method = "isAir", at = @At("HEAD"), cancellable = true)
    private void mappet$customAir(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(BlockCustom.isMaterialAir(data));
            }
        }
    }

    @Inject(method = "getInstrument", at = @At("HEAD"), cancellable = true)
    private void mappet$customInstrument(CallbackInfoReturnable<net.minecraft.block.enums.Instrument> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(BlockCustom.materialInstrument(data));
            }
        }
    }

    @Inject(method = "isToolRequired", at = @At("HEAD"), cancellable = true)
    private void mappet$customToolRequired(CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.requiresTool);
            }
        }
    }

    @Inject(method = "isIn(Lnet/minecraft/registry/tag/TagKey;)Z", at = @At("HEAD"), cancellable = true)
    private void mappet$customBlockTags(net.minecraft.registry.tag.TagKey<net.minecraft.block.Block> tag,
        CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (!(state.getBlock() instanceof BlockCustom custom))
        {
            return;
        }

        CustomBlockData data = custom.getDefinition();
        Boolean value = data == null ? null : mappet$customTagValue(data, tag);

        if (value != null)
        {
            cir.setReturnValue(value);
        }
    }

    @Inject(method = "isIn(Lnet/minecraft/registry/tag/TagKey;Ljava/util/function/Predicate;)Z", at = @At("HEAD"), cancellable = true)
    private void mappet$customBlockTagsTest(net.minecraft.registry.tag.TagKey<net.minecraft.block.Block> tag,
        java.util.function.Predicate<Object> predicate, CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (!(state.getBlock() instanceof BlockCustom custom))
        {
            return;
        }

        CustomBlockData data = custom.getDefinition();
        Boolean value = data == null ? null : mappet$customTagValue(data, tag);

        if (value != null)
        {
            cir.setReturnValue(value && predicate.test(this));
        }
    }

    private static Boolean mappet$customTagValue(CustomBlockData data, net.minecraft.registry.tag.TagKey<net.minecraft.block.Block> tag)
    {
        if (mchorse.mappet.api.blocks.CustomContentTags.blockHasTag(data, tag))
        {
            return true;
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);

        if (tag == net.minecraft.registry.tag.BlockTags.PICKAXE_MINEABLE)
        {
            return "pickaxe".equals(data.tool);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.AXE_MINEABLE)
        {
            return "axe".equals(data.tool);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.SHOVEL_MINEABLE)
        {
            return "shovel".equals(data.tool);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.HOE_MINEABLE)
        {
            return "hoe".equals(data.tool);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.NEEDS_STONE_TOOL)
        {
            return data.requiresTool && "STONE".equals(data.toolTier);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.NEEDS_IRON_TOOL)
        {
            return data.requiresTool && "IRON".equals(data.toolTier);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.NEEDS_DIAMOND_TOOL)
        {
            return data.requiresTool && "DIAMOND".equals(data.toolTier);
        }

        if (tag == net.minecraft.registry.tag.BlockTags.STAIRS)
        {
            return form.isStairs();
        }

        if (tag == net.minecraft.registry.tag.BlockTags.SLABS)
        {
            return form.isSlab();
        }

        if (tag == net.minecraft.registry.tag.BlockTags.FENCES)
        {
            return form.isFence();
        }

        if (tag == net.minecraft.registry.tag.BlockTags.WALLS)
        {
            return form.isWall();
        }

        if (tag == net.minecraft.registry.tag.BlockTags.LEAVES)
        {
            return form.isLeaves();
        }

        if (tag == net.minecraft.registry.tag.BlockTags.REPLACEABLE)
        {
            return data.replaceable;
        }

        return null;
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

    @Inject(method = "getPistonBehavior", at = @At("HEAD"), cancellable = true)
    private void mappet$customPistonBehavior(CallbackInfoReturnable<PistonBehavior> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(BlockCustom.pistonBehavior(data));
            }
        }
    }

    @Inject(method = "hasEmissiveLighting", at = @At("HEAD"), cancellable = true)
    private void mappet$customEmissiveLighting(BlockView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.emissiveRendering);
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
