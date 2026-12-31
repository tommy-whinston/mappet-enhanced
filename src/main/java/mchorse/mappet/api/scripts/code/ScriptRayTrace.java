package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ScriptRayTrace implements IScriptRayTrace
{
    private final HitResult result;
    private final World world;
    private final Vec3d origin;
    private IScriptEntity entity;

    public ScriptRayTrace(HitResult result)
    {
        this(result, null, null);
    }

    public ScriptRayTrace(HitResult result, World world, Vec3d origin)
    {
        this.result = result;
        this.world = world;
        this.origin = origin;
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
    public String getBlockFace()
    {
        return this.result instanceof BlockHitResult hit && hit.getSide() != null ? hit.getSide().getName() : null;
    }

    @Override
    public IScriptBlockState getBlockState()
    {
        if (!(this.result instanceof BlockHitResult hit) || this.world == null)
        {
            return null;
        }

        return ScriptBlockState.create(this.world.getBlockState(hit.getBlockPos()));
    }

    @Override
    public double getDistance()
    {
        if (this.origin == null || this.result == null || this.result.getPos() == null)
        {
            return 0;
        }

        return this.origin.distanceTo(this.result.getPos());
    }

    @Override
    public ScriptVector getHitPosition()
    {
        return this.result == null || this.result.getPos() == null ? null : new ScriptVector(this.result.getPos());
    }
}
