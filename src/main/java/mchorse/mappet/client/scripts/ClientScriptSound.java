package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptSound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

/**
 * Local-only sound playback backed by a single sound instance.
 */
@Environment(EnvType.CLIENT)
public class ClientScriptSound implements IScriptSound
{
    private final SoundInstance instance;
    private final SoundManager manager;
    private boolean stopped;
    private boolean started;

    private ClientScriptSound(SoundInstance instance)
    {
        this.instance = instance;
        this.manager = MinecraftClient.getInstance().getSoundManager();
    }

    public static ClientScriptSound play(String soundId, float volume, float pitch, boolean loop)
    {
        Identifier id = parse(soundId);

        if (id == null)
        {
            return null;
        }

        PositionedSoundInstance instance = new PositionedSoundInstance(id, SoundCategory.MASTER,
            Math.max(0, volume), Math.max(0.01f, pitch), SoundInstance.createRandom(), loop, 0,
            SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
        ClientScriptSound sound = new ClientScriptSound(instance);

        sound.start();

        return sound;
    }

    public static ClientScriptSound playAt(String soundId, double x, double y, double z, float volume, float pitch, float range, boolean loop)
    {
        Identifier id = parse(soundId);

        if (id == null)
        {
            return null;
        }

        float attenuation = Math.max(0.01f, range / 16f);
        PositionedSoundInstance instance = new PositionedSoundInstance(id, SoundCategory.NEUTRAL,
            Math.max(0, volume * attenuation), Math.max(0.01f, pitch), SoundInstance.createRandom(), loop, 0,
            SoundInstance.AttenuationType.LINEAR, x, y, z, false);
        ClientScriptSound sound = new ClientScriptSound(instance);

        sound.start();

        return sound;
    }

    private static Identifier parse(String soundId)
    {
        if (soundId == null || soundId.isEmpty())
        {
            return null;
        }

        return Identifier.tryParse(soundId);
    }

    private void start()
    {
        if (!this.started)
        {
            this.started = true;
            this.manager.play(this.instance);
        }
    }

    @Override
    public void stop()
    {
        if (!this.stopped)
        {
            this.stopped = true;
            this.manager.stop(this.instance);
        }
    }

    @Override
    public boolean isPlaying()
    {
        return !this.stopped && this.started && this.manager.isPlaying(this.instance);
    }
}
