package mchorse.mappet.mixins;

import net.minecraft.registry.SimpleRegistry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Allows temporarily unfreezing registries and remapping dynamic custom IDs at runtime. */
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

    @Accessor("idToEntry")
    Map<Identifier, Object> mappet$getIdToEntry();

    @Accessor("keyToEntry")
    Map<Object, Object> mappet$getKeyToEntry();
}
