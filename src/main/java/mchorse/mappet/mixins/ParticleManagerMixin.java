package mchorse.mappet.mixins;

import mchorse.mappet.client.renders.block.FacadeParticleSheetAdder;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** Allows custom direct-texture particle sheets to be rendered with other sheets. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin implements FacadeParticleSheetAdder
{
    @Shadow
    @Final
    @Mutable
    private static List<ParticleTextureSheet> PARTICLE_TEXTURE_SHEETS;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mappet$mutableParticleSheets(ClientWorld world, TextureManager textureManager, CallbackInfo ci)
    {
        PARTICLE_TEXTURE_SHEETS = new ArrayList<>(PARTICLE_TEXTURE_SHEETS);
    }

    @Override
    public void mappet$addParticleSheet(ParticleTextureSheet sheet)
    {
        if (!PARTICLE_TEXTURE_SHEETS.contains(sheet))
        {
            PARTICLE_TEXTURE_SHEETS.add(sheet);
        }
    }
}
