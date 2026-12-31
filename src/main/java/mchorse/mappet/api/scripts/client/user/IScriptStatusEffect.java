package mchorse.mappet.api.scripts.client.user;

/**
 * Read-only client-side status effect instance. Active effects of the local
 * player are available through {@code c.getPlayer().getEffects()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var effects = c.getPlayer().getEffects();
 *
 *     for (var i = 0; i < effects.size(); i++)
 *     {
 *         var effect = effects.get(i);
 *         var duration = effect.getDuration() === -1 ? "infinite" : effect.getDuration() + " ticks";
 *
 *         c.send(effect.getId() + " " + (effect.getAmplifier() + 1) + " (" + duration + ")");
 *     }
 * }
 * }</pre>
 */
public interface IScriptStatusEffect
{
    /**
     * Status effect registry ID, e.g. {@code minecraft:speed}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         if (effect.getId() === "minecraft:speed")
     *         {
     *             c.send("You are under the Speed effect!");
     *         }
     *     }
     * }
     * }</pre>
     */
    String getId();

    /**
     * Get the amplifier (level) of this effect. Level I is {@code 0}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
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
    int getAmplifier();

    /**
     * Remaining duration in ticks, or {@code -1} for infinite effects.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *         var duration = effect.getDuration();
     *
     *         if (duration === -1)
     *         {
     *             c.send(effect.getId() + " lasts forever");
     *         }
     *         else
     *         {
     *             c.send(effect.getId() + " expires in " + duration + " ticks");
     *         }
     *     }
     * }
     * }</pre>
     */
    int getDuration();

    /**
     * Whether this effect is ambient (for example from a beacon or conduit).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         if (effects.get(i).isAmbient())
     *         {
     *             c.send(effects.get(i).getId() + " is an ambient effect");
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean isAmbient();

    /**
     * Whether this effect is configured to show particles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " shows particles: " + effect.showParticles());
     *     }
     * }
     * }</pre>
     */
    boolean showParticles();

    /**
     * Whether this effect displays its icon in the HUD.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " shows icon: " + effect.showIcon());
     *     }
     * }
     * }</pre>
     */
    boolean showIcon();
}
