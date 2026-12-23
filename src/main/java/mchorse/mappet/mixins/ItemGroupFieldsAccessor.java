package mchorse.mappet.mixins;

import net.minecraft.item.ItemGroup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows compacting dynamic creative tab rows after filtering unused pool slots. */
@Mixin(ItemGroup.class)
public interface ItemGroupFieldsAccessor
{
    @Accessor("row")
    @Mutable
    @Final
    void mappet$setRow(ItemGroup.Row row);

    @Accessor("column")
    @Mutable
    @Final
    void mappet$setColumn(int column);
}
