package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.util.hit.HitResult;

/**
 * Client-side ray trace result.
 */
public interface IScriptRayTrace
{
    HitResult getMinecraftRayTraceResult();

    boolean isMissed();

    boolean isBlock();

    boolean isEntity();

    /** Hit entity, or null. */
    IScriptEntity getEntity();

    /** Block position, or null. */
    ScriptVector getBlock();

    ScriptVector getHitPosition();
}
