package mchorse.mappet.mixins;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.server.world.ThreadedAnvilChunkStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes loaded chunk positions for live custom block state migration. */
@Mixin(ThreadedAnvilChunkStorage.class)
public interface ThreadedAnvilChunkStorageAccessor
{
    @Accessor("loadedChunks")
    LongSet mappet$getLoadedChunks();
}
