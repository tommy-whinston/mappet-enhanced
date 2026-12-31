package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.client.IMinecraftCameraShake;

/**
 * Extended client camera shake controls.
 */
public interface IClientCameraShake extends IMinecraftCameraShake
{
    /** Starts a one-shot shake with linear decay over the whole duration. */
    default void play(int durationTicks, double amplitude, double frequency)
    {
        this.play(durationTicks, amplitude, frequency, 1.0D);
    }

    /**
     * Starts a one-shot shake.
     *
     * @param durationTicks total duration in ticks.
     * @param amplitude rotation amplitude in degrees.
     * @param frequency oscillation frequency.
     * @param decay fraction of the duration ({@code 0..1}) used for fading out.
     */
    void play(int durationTicks, double amplitude, double frequency, double decay);

    /** Positional shake amplitudes in blocks for each axis. */
    void setOffset(double x, double y, double z);
}
