package mchorse.mappet.mixins;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Changes the registry key of an existing entry while keeping its raw ID and value. */
@Mixin(RegistryEntry.Reference.class)
public interface RegistryEntryReferenceAccessor
{
    @Invoker("setRegistryKey")
    void mappet$setRegistryKey(RegistryKey<?> key);
}
