package mchorse.mappet.api.scripts.user.entities;

/**
 * Read-only snapshot of an active status effect on a living entity.
 */
public interface IScriptPotionEffect
{
    /**
     * Get the status effect registry ID, for example {@code "minecraft:speed"}.
     */
    public String getId();

    /**
     * Get the remaining duration of this effect in ticks.
     */
    public int getDuration();

    /**
     * Get the amplifier (level) of this effect. Level I is {@code 0}.
     */
    public int getAmplifier();

    /**
     * Whether this effect is ambient (beacon/conduit style, less intrusive).
     */
    public boolean isAmbient();

    /**
     * Whether this effect emits particles.
     */
    public boolean isShowParticles();

    /**
     * Whether this effect displays its icon in the player's HUD.
     */
    public boolean isShowIcon();
}
