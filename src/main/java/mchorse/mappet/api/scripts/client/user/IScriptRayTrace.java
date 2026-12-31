package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.util.hit.HitResult;

/**
 * Client-side ray trace result.
 *
 * <p>Returned by entity ray tracing methods such as
 * {@code c.getPlayer().rayTrace(maxDistance)} and
 * {@code c.getPlayer().rayTraceBlock(maxDistance)}. It tells whether a block or
 * entity was hit and provides the corresponding hit data.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var trace = c.getPlayer().rayTrace(32);
 *
 *     if (trace.isMissed())
 *     {
 *         c.send("You are looking at nothing within 32 blocks");
 *         return;
 *     }
 *
 *     if (trace.isEntity())
 *     {
 *         var entity = trace.getEntity();
 *
 *         c.send("Looking at entity: " + entity.getName() + " (" + entity.getEntityId() + ")");
 *     }
 *     else if (trace.isBlock())
 *     {
 *         var block = trace.getBlock();
 *
 *         c.send("Looking at block at " + block.x + ", " + block.y + ", " + block.z);
 *     }
 *
 *     var hit = trace.getHitPosition();
 *
 *     if (hit !== null)
 *     {
 *         c.getWorld().spawnParticle("minecraft:flame", hit.x, hit.y, hit.z, 0, 0, 0);
 *     }
 * }
 * }</pre>
 */
public interface IScriptRayTrace
{
    /**
     * Get the underlying Minecraft ray trace result. <b>BEWARE:</b> you need to
     * know the Yarn mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *     var result = trace.getMinecraftRayTraceResult();
     *
     *     if (result !== null)
     *     {
     *         c.send("Raw hit result type: " + result.getType());
     *     }
     * }
     * }</pre>
     *
     * @return wrapped Minecraft hit result, or null when there is none
     */
    HitResult getMinecraftRayTraceResult();

    /**
     * Check whether this ray trace didn't hit any block or entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *
     *     if (trace.isMissed())
     *     {
     *         c.send("You are looking at nothing within 32 blocks");
     *     }
     * }
     * }</pre>
     *
     * @return true if the ray missed everything
     */
    boolean isMissed();

    /**
     * Check whether this ray trace hit a block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var pos = trace.getBlock();
     *
     *         c.send("Looking at block at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     *
     * @return true if the ray hit a block
     */
    boolean isBlock();

    /**
     * Check whether this ray trace hit an entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *
     *     if (trace.isEntity())
     *     {
     *         c.send("Looking at " + trace.getEntity().getName());
     *     }
     * }
     * }</pre>
     *
     * @return true if the ray hit an entity
     */
    boolean isEntity();

    /**
     * Hit entity, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *     var entity = trace.getEntity();
     *
     *     if (entity !== null)
     *     {
     *         c.send("Looking at " + entity.getName());
     *     }
     * }
     * }</pre>
     *
     * @return hit entity, or null when no entity was hit
     */
    IScriptEntity getEntity();

    /**
     * Block position, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var pos = trace.getBlock();
     *
     *         c.send("Block position: " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     *
     * @return block position, or null when no block was hit
     */
    ScriptVector getBlock();

    /**
     * Get the precise position where the ray hit. Returns null when no hit
     * result is available.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getPlayer().rayTrace(32);
     *     var hit = trace.getHitPosition();
     *
     *     if (hit !== null)
     *     {
     *         c.getWorld().spawnParticle("minecraft:flame", hit.x, hit.y, hit.z, 0, 0, 0);
     *     }
     * }
     * }</pre>
     *
     * @return exact hit position, or null when the ray missed
     */
    ScriptVector getHitPosition();
}
