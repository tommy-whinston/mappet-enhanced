package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.BlockHitResult;

public class ScriptRayTrace implements IScriptRayTrace
{
    private HitResult result;
    private IScriptEntity entity;

    public ScriptRayTrace(HitResult result)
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
        return this.result.getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean isBlock()
    {
        return this.result.getType() == HitResult.Type.BLOCK;
    }

    @Override
    public boolean isEntity()
    {
        return this.result.getType() == HitResult.Type.ENTITY;
    }

    @Override
    public IScriptEntity getEntity()
    {
        if (!(this.result instanceof EntityHitResult hit))
        {
            return null;
        }

        if (this.entity == null)
        {
            this.entity = ScriptEntity.create(hit.getEntity());
        }

        return this.entity;
    }

    @Override
    public ScriptVector getBlock()
    {
        return this.result instanceof BlockHitResult hit ? new ScriptVector(hit.getBlockPos()) : null;
    }

    @Override
    public ScriptVector getHitPosition()
    {
        return new ScriptVector(this.result.getPos());
    }
}
