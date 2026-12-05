package mchorse.mappet.network.client.scripts;

import mchorse.mappet.network.common.scripts.PacketSound;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerSound extends ClientMessageHandler<PacketSound>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketSound message)
    {
        Identifier rl = new Identifier(message.sound);
        SoundCategory category;
        try { category = SoundCategory.valueOf(message.soundCategory.toUpperCase(java.util.Locale.ROOT)); }
        catch (Exception ignored) { category = SoundCategory.MASTER; }

        PositionedSoundInstance sound = new PositionedSoundInstance(rl, category, message.volume, message.pitch,
            Random.create(), false, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
        MinecraftClient.getInstance().getSoundManager().play(sound);
    }
}
