package mchorse.mappet.client.overlay;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptWorldShape;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Single world-space overlay shape.
 */
public class ClientWorldShape implements IScriptWorldShape
{
    public enum Type
    {
        LINE, POLYLINE, BOX, FILLED_BOX, BEAM, SPRITE, TEXT
    }

    public final Type type;
    public final List<double[]> points = new ArrayList<double[]>();
    public ScriptBox box;
    public String texture;
    public String text;
    public float width = 1;
    public float height = 1;
    public float scale = 1;
    public int color = 0xffffffff;
    public int outlineColor = 0xffffffff;
    public boolean throughWalls;
    public int duration = -1;
    public int ticksLeft = -1;
    public boolean removed;
    public IScriptEntity attachedEntity;
    public double baseX;
    public double baseY;
    public double baseZ;
    public double maxDistance;
    private final ClientWorldOverlay overlay;

    public ClientWorldShape(Type type, ClientWorldOverlay overlay)
    {
        this.type = type;
        this.overlay = overlay;
    }

    public ClientWorldShape addPoint(ScriptVector vector)
    {
        if (vector != null)
        {
            this.points.add(new double[] {vector.x, vector.y, vector.z});
        }

        return this;
    }

    @Override
    public IScriptWorldShape setDuration(int ticks)
    {
        this.duration = ticks;
        this.ticksLeft = ticks > 0 ? ticks : -1;

        return this;
    }

    @Override
    public IScriptWorldShape setThroughWalls(boolean throughWalls)
    {
        this.throughWalls = throughWalls;

        return this;
    }

    @Override
    public IScriptWorldShape setColor(int color)
    {
        this.color = color;

        return this;
    }

    @Override
    public IScriptWorldShape attachTo(IScriptEntity entity)
    {
        this.attachedEntity = entity;

        if (entity != null && entity.getMinecraftEntity() != null)
        {
            Entity mcEntity = entity.getMinecraftEntity();

            this.baseX = mcEntity.getX();
            this.baseY = mcEntity.getY();
            this.baseZ = mcEntity.getZ();
        }

        return this;
    }

    @Override
    public IScriptWorldShape setMaxDistance(double distance)
    {
        this.maxDistance = distance;

        return this;
    }

    public double[] shift()
    {
        if (this.attachedEntity != null)
        {
            Entity entity = this.attachedEntity.getMinecraftEntity();

            if (entity != null)
            {
                return new double[] {entity.getX() - this.baseX, entity.getY() - this.baseY, entity.getZ() - this.baseZ};
            }
        }

        return new double[] {0, 0, 0};
    }

    @Override
    public void remove()
    {
        this.removed = true;
        this.overlay.forget(this);
    }

    @Override
    public boolean isRemoved()
    {
        return this.removed;
    }
}
