package mchorse.mappet.api.scripts.user.entities;

/**
 * Read-only snapshot of an active status effect on a living entity.
 *
 * <p>Obtained from {@code entity.getActivePotions()} (for example
 * {@code c.getSubject().getActivePotions()}), which returns a list of currently
 * applied effects with their duration, amplifier and display flags.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var effects = c.getSubject().getActivePotions();
 *
 *     for (var i = 0; i < effects.size(); i++)
 *     {
 *         var effect = effects.get(i);
 *
 *         if (effect.getId() === "minecraft:speed")
 *         {
 *             c.send("Speed level " + (effect.getAmplifier() + 1)
 *                 + " for " + effect.getDuration() + " more ticks"
 *                 + " (ambient: " + effect.isAmbient()
 *                 + ", particles: " + effect.isShowParticles()
 *                 + ", icon: " + effect.isShowIcon() + ")");
 *         }
 *     }
 * }
 * }</pre>
 */
public interface IScriptPotionEffect
{
    /**
     * Get the status effect registry ID, for example {@code "minecraft:speed"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         if (effects.get(i).getId() === "minecraft:speed")
     *         {
     *             c.send("The entity has the Speed effect!");
     *         }
     *     }
     * }
     * }</pre>
     */
    public String getId();

    /**
     * Get the remaining duration of this effect in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " lasts " + effect.getDuration() + " more ticks");
     *     }
     * }
     * }</pre>
     */
    public int getDuration();

    /**
     * Get the amplifier (level) of this effect. Level I is {@code 0}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " level: " + (effect.getAmplifier() + 1));
     *     }
     * }
     * }</pre>
     */
    public int getAmplifier();

    /**
     * Whether this effect is ambient (beacon/conduit style, less intrusive).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         if (effect.isAmbient())
     *         {
     *             c.send(effect.getId() + " is ambient");
     *         }
     *     }
     * }
     * }</pre>
     */
    public boolean isAmbient();

    /**
     * Whether this effect emits particles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " shows particles: " + effect.isShowParticles());
     *     }
     * }
     * }</pre>
     */
    public boolean isShowParticles();

    /**
     * Whether this effect displays its icon in the player's HUD.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " shows icon: " + effect.isShowIcon());
     *     }
     * }
     * }</pre>
     */
    public boolean isShowIcon();
}
