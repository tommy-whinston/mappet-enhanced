package mchorse.mappet.mixins;

import net.minecraft.registry.SimpleRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows temporarily unfreezing registries for in-game custom block registration. */
@Mixin(SimpleRegistry.class)
public interface SimpleRegistryAccessor
{
    @Accessor("frozen")
    boolean mappet$isFrozen();

    @Accessor("frozen")
    void mappet$setFrozen(boolean frozen);
}
