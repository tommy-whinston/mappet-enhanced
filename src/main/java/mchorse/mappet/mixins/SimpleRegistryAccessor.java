package mchorse.mappet.mixins;

import net.minecraft.registry.SimpleRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Allows temporarily unfreezing registries for in-game custom block registration. */
@Mixin(SimpleRegistry.class)
public interface SimpleRegistryAccessor
{
    @Accessor("frozen")
    boolean mappet$isFrozen();

    @Accessor("frozen")
    void mappet$setFrozen(boolean frozen);

    @Accessor("intrusiveValueToEntry")
    Map mappet$getIntrusiveValueToEntry();

    @Accessor("intrusiveValueToEntry")
    void mappet$setIntrusiveValueToEntry(Map map);
}
