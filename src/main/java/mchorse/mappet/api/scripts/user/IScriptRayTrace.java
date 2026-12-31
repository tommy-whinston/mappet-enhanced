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
     */
    public HitResult getMinecraftRayTraceResult();

    /**
     * Check whether this ray trace result didn't capture anything.
     */
    public boolean isMissed();

    /**
     * Check whether this ray trace result hit a block.
     */
    public boolean isBlock();

    /**
     * Check whether this ray trace result hit an entity.
     */
    public boolean isEntity();

    /**
     * Get entity that was captured by this ray trace result (it can be null).
     */
    public IScriptEntity getEntity();

    /**
     * Get block position it hit, or null when it didn't hit a block.
     */
    public ScriptVector getBlock();

    /**
     * Get the face of the hit block: {@code "north"}, {@code "south"},
     * {@code "east"}, {@code "west"}, {@code "up"} or {@code "down"}.
     * Returns null when no block was hit.
     */
    public String getBlockFace();

    /**
     * Get the block state at the hit block position, or null when no block was hit.
     */
    public IScriptBlockState getBlockState();

    /**
     * Get distance from the start of the ray to the hit point (0 when not available).
     */
    public double getDistance();

    /**
     * Get precise position where it hit.
     */
    public ScriptVector getHitPosition();
}
