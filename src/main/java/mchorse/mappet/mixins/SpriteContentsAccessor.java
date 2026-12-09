package mchorse.mappet.mixins;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the sprite pixels so facade faces can detect alpha before choosing a render layer. */
@Mixin(SpriteContents.class)
public interface SpriteContentsAccessor
{
    @Accessor("image")
    NativeImage mappet$getImage();
}
