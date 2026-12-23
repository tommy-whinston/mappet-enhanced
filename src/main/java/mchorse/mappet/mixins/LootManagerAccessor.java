package mchorse.mappet.mixins;

import net.minecraft.loot.LootDataKey;
import net.minecraft.loot.LootManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Allows injecting dynamically built loot tables for custom blocks. */
@Mixin(LootManager.class)
public interface LootManagerAccessor
{
    @Accessor("keyToValue")
    Map<LootDataKey<?>, Object> mappet$getKeyToValue();

    @Accessor("keyToValue")
    void mappet$setKeyToValue(Map<LootDataKey<?>, Object> map);
}
