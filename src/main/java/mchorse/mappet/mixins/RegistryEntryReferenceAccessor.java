package mchorse.mappet.mixins;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Changes the registry key of an existing entry while keeping its raw ID and value. */
@Mixin(RegistryEntry.Reference.class)
public interface RegistryEntryReferenceAccessor
{
    @Accessor("registryKey")
    void mappet$setRegistryKeyDirect(RegistryKey<?> key);
}
