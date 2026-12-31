package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerFacadeMixin
{
    @Unique
    private BlockState mappet$brokenState;

    @Unique
    private BlockPos mappet$brokenPos;

    @Inject(method = "breakBlock", at = @At("HEAD"))
    private void mappet$captureBrokenBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        this.mappet$brokenPos = pos;
        this.mappet$brokenState = client.world == null ? null : client.world.getBlockState(pos);
    }

    @Inject(method = "breakBlock", at = @At("RETURN"))
    private void mappet$clientBlockBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValue() && this.mappet$brokenState != null && this.mappet$brokenPos != null)
        {
            NbtCompound data = new NbtCompound();

            data.putString("block", Registries.BLOCK.getId(this.mappet$brokenState.getBlock()).toString());
            data.putInt("x", this.mappet$brokenPos.getX());
            data.putInt("y", this.mappet$brokenPos.getY());
            data.putInt("z", this.mappet$brokenPos.getZ());
            ClientTriggerManager.get().run("client_block_break", data);
        }

        this.mappet$brokenState = null;
        this.mappet$brokenPos = null;
    }
    @Redirect(
        method = "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getSoundGroup()Lnet/minecraft/sound/BlockSoundGroup;")
    )
    private BlockSoundGroup mappet$facadeHitSound(BlockState state, BlockPos pos, Direction direction)
    {
        if (state.getBlock() instanceof IFacadeBlock)
        {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.world != null && client.world.getBlockEntity(pos) instanceof TileFacade tile)
            {
                BlockSoundGroup selected = tile.getSelectedSoundGroup();

                if (selected != null)
                {
                    return selected;
                }

                BlockState material = tile.getDominantMaterial();

                if (material != null && !material.isAir())
                {
                    return material.getSoundGroup();
                }
            }
        }

        return state.getSoundGroup();
    }
}
