package mchorse.mappet.api.scripts.client.user;

/**
 * Handle to a locally playing client sound.
 */
public interface IScriptSound
{
    /**
     * Stop this local sound immediately. Calling this method on a sound that
     * has already been stopped has no effect.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSound("minecraft:block.note_block.bell", 1, 1, true);
     *
     *     if (sound !== null)
     *     {
     *         sound.stop();
     *         c.send("Looping sound stopped");
     *     }
     * }
     * }</pre>
     */
    void stop();

    /**
     * Check whether this local sound is still playing. Returns {@code false}
     * after {@link #stop()} was called or when the sound finished playing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var sound = c.getClient().playSoundAt("minecraft:entity.creeper.primed", 0, 64, 0, 1, 1, 16);
     *
     *     if (sound !== null)
     *     {
     *         c.send("Sound is playing: " + sound.isPlaying());
     *     }
     * }
     * }</pre>
     *
     * @return whether the sound is currently playing
     */
    boolean isPlaying();
}
