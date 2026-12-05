package mchorse.mappet.utils;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldUtils
{
    public static BlockEntity getBlockEntity(World world, BlockPos pos)
    {
        return world.isChunkLoaded(pos) ? world.getBlockEntity(pos) : null;
    }

    public static void playSound(ServerPlayerEntity player, String event, String category)
    {
        playSound(player, event, category, player.getX(), player.getY(), player.getZ(), 1F, 1F);
    }

    public static void playSound(ServerPlayerEntity player, String event)
    {
        playSound(player, event, "master");
    }

    public static void playSound(ServerPlayerEntity player, String event, String category, double x, double y, double z, float volume, float pitch)
    {
        Identifier id = Identifier.tryParse(event);
        if (id == null) return;
        SoundCategory soundCategory;
        try { soundCategory = SoundCategory.valueOf(category.toUpperCase(java.util.Locale.ROOT)); }
        catch (Exception ignored) { soundCategory = SoundCategory.MASTER; }
        player.networkHandler.sendPacket(new PlaySoundS2CPacket(RegistryEntry.of(SoundEvent.of(id)), soundCategory, x, y, z, volume, pitch, player.getRandom().nextLong()));
    }

    public static void playSound(ServerPlayerEntity player, String event, double x, double y, double z, float volume, float pitch)
    {
        playSound(player, event, "master", x, y, z, volume, pitch);
    }

    public static void stopSound(ServerPlayerEntity player, String event)
    {
        player.networkHandler.sendPacket(new StopSoundS2CPacket(Identifier.tryParse(event), null));
    }
}
