package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.client.IMinecraftCameraShake;

/**
 * Extended client camera shake controls.
 *
 * <p>Extends {@link IMinecraftCameraShake} with one-shot timed shakes and
 * positional offsets. Obtain it from the local camera using
 * {@code c.getClient().getCamera().getShake()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var shake = c.getClient().getCamera().getShake();
 *
 *     // One-shot shake: 40 ticks, 2 degrees amplitude, frequency 15, fading out over the last 25%
 *     shake.play(40, 2.0, 15.0, 0.25);
 *
 *     // Add a slight positional offset and keep the shake active
 *     shake.setOffset(0.05, 0.1, 0.05);
 *     shake.setActive(true);
 *
 *     c.send("Camera shake active: " + shake.isActive());
 * }
 * }</pre>
 */
public interface IClientCameraShake extends IMinecraftCameraShake
{
    /**
     * Starts a one-shot shake with linear decay over the whole duration.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.play(20, 3.0, 12.0);
     * }
     * }</pre>
     *
     * @param durationTicks total duration in ticks
     * @param amplitude rotation amplitude in degrees
     * @param frequency oscillation frequency
     */
    default void play(int durationTicks, double amplitude, double frequency)
    {
        this.play(durationTicks, amplitude, frequency, 1.0D);
    }

    /**
     * Starts a one-shot shake.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     // Shake for 40 ticks (2 seconds), fading out over the last 25%
     *     shake.play(40, 2.0, 15.0, 0.25);
     * }
     * }</pre>
     *
     * @param durationTicks total duration in ticks.
     * @param amplitude rotation amplitude in degrees.
     * @param frequency oscillation frequency.
     * @param decay fraction of the duration ({@code 0..1}) used for fading out.
     */
    void play(int durationTicks, double amplitude, double frequency, double decay);

    /**
     * Positional shake amplitudes in blocks for each axis.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setOffset(0.05, 0.1, 0.05);
     *     shake.setActive(true);
     * }
     * }</pre>
     *
     * @param x shake amplitude along the X axis in blocks
     * @param y shake amplitude along the Y axis in blocks
     * @param z shake amplitude along the Z axis in blocks
     */
    void setOffset(double x, double y, double z);
}
