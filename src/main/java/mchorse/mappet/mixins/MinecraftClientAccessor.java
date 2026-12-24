package mchorse.mappet.mixins;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes vanilla item colors for resolving default facade material tints. */
@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor
{
    @Accessor("itemColors")
    ItemColors mappet$getItemColors();

    @Accessor("resourceManager")
    ReloadableResourceManagerImpl mappet$getResourceManager();
}
