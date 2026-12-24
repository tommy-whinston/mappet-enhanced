package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.RuntimeCustomBlocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkSerializer;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.poi.PointOfInterestStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cleans old custom block state properties from chunk palettes before decoding. */
@Mixin(ChunkSerializer.class)
public abstract class ChunkSerializerStateSanitizerMixin
{
    @Inject(method = "deserialize", at = @At("HEAD"))
    private static void mappet$sanitizeCustomBlockStates(ServerWorld world, PointOfInterestStorage pointOfInterestStorage,
        ChunkPos chunkPos, NbtCompound nbt, CallbackInfoReturnable<ProtoChunk> cir)
    {
        RuntimeCustomBlocks.sanitizeChunkTag(nbt);
    }
}
