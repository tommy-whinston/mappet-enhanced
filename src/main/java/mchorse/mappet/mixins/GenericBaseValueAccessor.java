package mchorse.mappet.mixins;

import mchorse.mclib.config.values.GenericBaseValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the local (client-edited) config value instead of the stale server-synced copy. */
@Mixin(GenericBaseValue.class)
public interface GenericBaseValueAccessor
{
    @Accessor("value")
    Object mappet$getLocalValue();
}
