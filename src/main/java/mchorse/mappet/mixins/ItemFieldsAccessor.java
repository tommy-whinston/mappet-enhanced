package mchorse.mappet.mixins;

import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows custom items to refresh max stack size, durability and recipe remainder live. */
@Mixin(Item.class)
public interface ItemFieldsAccessor
{
    @Accessor("maxCount")
    @Mutable
    void mappet$setMaxCount(int maxCount);

    @Accessor("maxDamage")
    @Mutable
    void mappet$setMaxDamage(int maxDamage);

    @Accessor("recipeRemainder")
    @Mutable
    void mappet$setRecipeRemainder(Item remainder);
}
