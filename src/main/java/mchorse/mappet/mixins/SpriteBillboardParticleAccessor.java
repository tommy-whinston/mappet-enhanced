package mchorse.mappet.mixins;

import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.texture.Sprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the protected sprite field so block crumb sprites can be replaced. */
@Mixin(SpriteBillboardParticle.class)
public interface SpriteBillboardParticleAccessor
{
    @Accessor("sprite")
    void setSprite(Sprite sprite);
}
