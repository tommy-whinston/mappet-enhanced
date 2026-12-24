package mchorse.mappet.mixins;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.BakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Lets legacy block states keep a valid baked model after a live schema change. */
@Mixin(BlockModels.class)
public interface BlockModelsAccessor
{
    @Accessor("models")
    Map<BlockState, BakedModel> mappet$getModels();

    @Mutable
    @Accessor("models")
    void mappet$setModels(Map<BlockState, BakedModel> models);
}
