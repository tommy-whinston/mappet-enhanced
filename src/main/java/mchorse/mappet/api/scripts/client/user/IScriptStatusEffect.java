package mchorse.mappet.api.scripts.client.user;

/**
 * Read-only client-side status effect instance.
 */
public interface IScriptStatusEffect
{
    /** Status effect registry ID, e.g. {@code minecraft:speed}. */
    String getId();

    int getAmplifier();

    /** Remaining duration in ticks, or {@code -1} for infinite effects. */
    int getDuration();

    boolean isAmbient();

    boolean showParticles();

    boolean showIcon();
}
