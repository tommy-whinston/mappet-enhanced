package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import net.minecraft.util.hit.HitResult;

/**
 * This interface represents a ray tracing result.
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var result = c.getSubject().rayTrace(32);
 *
 *        if (result.isBlock())
 *        {
 *            // Ray hit a block, so we'll change the block to diamond block
 *            var pos = result.getBlock();
 *
 *            c.getWorld().setBlock(mappet.createBlockState("minecraft:diamond_block", 0), pos.x, pos.y, pos.z);
 *        }
 *        else if (result.isEntity())
 *        {
 *            // Ray hit an entity, so we'll throw it in the air
 *            result.getEntity().setMotion(0, 1, 0);
 *        }
 *        else // if (result.isMissed())
 *        {
 *            c.send("Good luck next time!");
 *        }
 *    }
 * }</pre>
 */
public interface IScriptRayTrace
{
    /**
     * Get Minecraft ray trace result. <b>BEWARE:</b> you need to know the
     * Yarn mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *     var result = trace.getMinecraftRayTraceResult();
     *
     *     if (result !== null)
     *     {
     *         c.send("Hit result type: " + result.getType());
     *     }
     * }
     * }</pre>
     */
    public HitResult getMinecraftRayTraceResult();

    /**
     * Check whether this ray trace result didn't capture anything.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isMissed())
     *     {
     *         c.send("You are looking at nothing within 32 blocks");
     *     }
     * }
     * }</pre>
     */
    public boolean isMissed();

    /**
     * Check whether this ray trace result hit a block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var pos = trace.getBlock();
     *
     *         c.send("Looking at block at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     */
    public boolean isBlock();

    /**
     * Check whether this ray trace result hit an entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isEntity())
     *     {
     *         c.send("Looking at " + trace.getEntity().getName());
     *     }
     * }
     * }</pre>
     */
    public boolean isEntity();

    /**
     * Get entity that was captured by this ray trace result (it can be null).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *     var entity = trace.getEntity();
     *
     *     if (entity !== null)
     *     {
     *         entity.setBurning(5);
     *     }
     * }
     * }</pre>
     */
    public IScriptEntity getEntity();

    /**
     * Get block position it hit, or null when it didn't hit a block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var pos = trace.getBlock();
     *
     *         c.getWorld().setBlock("minecraft:gold_block", pos.x, pos.y, pos.z);
     *     }
     * }
     * }</pre>
     */
    public ScriptVector getBlock();

    /**
     * Get the face of the hit block: {@code "north"}, {@code "south"},
     * {@code "east"}, {@code "west"}, {@code "up"} or {@code "down"}.
     * Returns null when no block was hit.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var pos = trace.getBlock();
     *         var face = trace.getBlockFace();
     *
     *         c.send("You hit the " + face + " face of the block at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     */
    public String getBlockFace();

    /**
     * Get the block state at the hit block position, or null when no block was hit.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (trace.isBlock())
     *     {
     *         var state = trace.getBlockState();
     *         var stone = mappet.createBlockState("minecraft:stone");
     *
     *         if (state.isSameBlock(stone))
     *         {
     *             c.send("You are looking at stone!");
     *         }
     *     }
     * }
     * }</pre>
     */
    public IScriptBlockState getBlockState();

    /**
     * Get distance from the start of the ray to the hit point (0 when not available).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *
     *     if (!trace.isMissed())
     *     {
     *         c.send("Hit at distance: " + trace.getDistance());
     *     }
     * }
     * }</pre>
     */
    public double getDistance();

    /**
     * Get precise position where it hit.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trace = c.getSubject().rayTrace(32);
     *     var hit = trace.getHitPosition();
     *
     *     if (hit !== null)
     *     {
     *         c.getWorld().playSound("minecraft:block.amethyst_block.chime", hit.x, hit.y, hit.z);
     *     }
     * }
     * }</pre>
     */
    public ScriptVector getHitPosition();
}
