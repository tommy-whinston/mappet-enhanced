package mchorse.mappet.client.renders.block;

import net.minecraft.client.particle.ParticleTextureSheet;

/** Implemented by the ParticleManager mixin so custom facade textures can render particles. */
public interface FacadeParticleSheetAdder
{
    void mappet$addParticleSheet(ParticleTextureSheet sheet);
}
