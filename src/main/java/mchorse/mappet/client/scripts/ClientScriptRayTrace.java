package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class ClientScriptRayTrace implements IScriptRayTrace
{
    private final HitResult result;

    public ClientScriptRayTrace(HitResult result)
    {
        this.result = result;
    }

    @Override
    public HitResult getMinecraftRayTraceResult()
    {
        return this.result;
    }

    @Override
    public boolean isMissed()
    {
        return this.result == null || this.result.getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean isBlock()
    {
        return this.result != null && this.result.getType() == HitResult.Type.BLOCK;
    }

    @Override
    public boolean isEntity()
    {
        return this.result != null && this.result.getType() == HitResult.Type.ENTITY;
    }

    @Override
    public IScriptEntity getEntity()
    {
        return this.result instanceof EntityHitResult hit ? new ClientScriptEntity(hit.getEntity()) : null;
    }

    @Override
    public ScriptVector getBlock()
    {
        return this.result instanceof BlockHitResult hit ? new ScriptVector(hit.getBlockPos()) : null;
    }

    @Override
    public ScriptVector getHitPosition()
    {
        return this.result == null ? null : new ScriptVector(this.result.getPos());
    }
}
