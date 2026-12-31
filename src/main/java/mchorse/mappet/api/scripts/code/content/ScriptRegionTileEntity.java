package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.regions.Region;
import mchorse.mappet.api.regions.shapes.BoxShape;
import mchorse.mappet.api.scripts.code.blocks.ScriptTileEntity;
import mchorse.mappet.api.scripts.code.conditions.ScriptChecker;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.tile.TileRegion;
import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import javax.vecmath.Vector3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Typed script wrapper for a region block entity.
 */
public class ScriptRegionTileEntity extends ScriptTileEntity implements IScriptRegionTileEntity
{
    public ScriptRegionTileEntity(BlockEntity tile)
    {
        super(tile);
    }

    public TileRegion getTileRegion()
    {
        return (TileRegion) this.getMinecraftBlockEntity();
    }

    private Region region()
    {
        TileRegion tile = this.getTileRegion();

        if (tile.region == null)
        {
            tile.region = new Region();
        }

        return tile.region;
    }

    private void dirty()
    {
        this.getTileRegion().markDirty();
    }

    @Override
    public String getName()
    {
        return this.region().name == null ? "" : this.region().name;
    }

    @Override
    public void setName(String name)
    {
        this.region().name = name == null ? "" : name;
        this.dirty();
    }

    @Override
    public boolean contains(IScriptEntity entity)
    {
        if (entity == null || entity.getMinecraftEntity() == null)
        {
            return false;
        }

        return this.region().isPlayerInside(entity.getMinecraftEntity(), this.getTileRegion().getPos());
    }

    @Override
    public boolean contains(double x, double y, double z)
    {
        return this.region().isPlayerInside(x, y, z, this.getTileRegion().getPos());
    }

    @Override
    public List<IScriptEntity> getEntitiesInside()
    {
        List<IScriptEntity> result = new ArrayList<IScriptEntity>();
        TileRegion tile = this.getTileRegion();
        World world = tile.getWorld();

        if (world == null)
        {
            return result;
        }

        Box box = this.region().getBoundingBox(tile.getPos());

        if (box == null)
        {
            return result;
        }

        for (Entity entity : world.getOtherEntities(null, box))
        {
            if (this.region().isPlayerInside(entity, tile.getPos()))
            {
                IScriptEntity wrapper = ScriptEntity.create(entity);

                if (wrapper != null)
                {
                    result.add(wrapper);
                }
            }
        }

        return result;
    }

    @Override
    public List<IScriptPlayer> getPlayersInside()
    {
        List<IScriptPlayer> result = new ArrayList<IScriptPlayer>();

        for (IScriptEntity entity : this.getEntitiesInside())
        {
            if (entity instanceof IScriptPlayer player)
            {
                result.add(player);
            }
        }

        return result;
    }

    @Override
    public boolean isEnabled(IScriptEntity entity)
    {
        return entity != null && entity.getMinecraftEntity() != null
            && this.region().isEnabled(entity.getMinecraftEntity());
    }

    @Override
    public IScriptChecker getEnabled()
    {
        return new ScriptChecker(this.region().enabled);
    }

    @Override
    public void setEnabled(IScriptChecker checker)
    {
        this.region().enabled = toChecker(checker);
        this.dirty();
    }

    private static Checker toChecker(IScriptChecker checker)
    {
        if (checker == null)
        {
            return new Checker(true);
        }

        if (checker instanceof ScriptChecker scriptChecker)
        {
            return scriptChecker.getChecker();
        }

        Checker converted = new Checker(false);

        try
        {
            converted.mode = Checker.Mode.valueOf(String.valueOf(checker.getMode()).toUpperCase(Locale.ROOT));
        }
        catch (Exception ignored)
        {
            converted.mode = Checker.Mode.CONDITION;
        }

        converted.expression = checker.getExpression() == null ? "" : checker.getExpression();

        if (checker.getCondition() != null)
        {
            converted.condition = checker.getCondition();
        }

        converted.resetExpressionCache();

        return converted;
    }

    @Override
    public IScriptTrigger getEnterTrigger()
    {
        return new ScriptTrigger(this.region().onEnter);
    }

    @Override
    public void setEnterTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? null : trigger.getTrigger();

        this.region().onEnter = value == null ? new Trigger() : value;
        this.dirty();
    }

    @Override
    public IScriptTrigger getExitTrigger()
    {
        return new ScriptTrigger(this.region().onExit);
    }

    @Override
    public void setExitTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? null : trigger.getTrigger();

        this.region().onExit = value == null ? new Trigger() : value;
        this.dirty();
    }

    @Override
    public IScriptTrigger getTickTrigger()
    {
        return new ScriptTrigger(this.region().onTick);
    }

    @Override
    public void setTickTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? null : trigger.getTrigger();

        this.region().onTick = value == null ? new Trigger() : value;
        this.dirty();
    }

    @Override
    public int getDelay()
    {
        return this.region().delay;
    }

    @Override
    public void setDelay(int delay)
    {
        this.region().delay = Math.max(0, delay);
        this.dirty();
    }

    @Override
    public int getUpdateRate()
    {
        return this.region().update;
    }

    @Override
    public void setUpdateRate(int ticks)
    {
        this.region().update = Math.max(1, ticks);
        this.dirty();
    }

    @Override
    public boolean isPassable()
    {
        return this.region().passable;
    }

    @Override
    public void setPassable(boolean passable)
    {
        this.region().passable = passable;
        this.dirty();
    }

    @Override
    public boolean isCheckEntities()
    {
        return this.region().checkEntities;
    }

    @Override
    public void setCheckEntities(boolean check)
    {
        this.region().checkEntities = check;
        this.dirty();
    }

    @Override
    public boolean isOnce()
    {
        return this.region().once;
    }

    @Override
    public void setOnce(boolean once)
    {
        this.region().once = once;
        this.dirty();
    }

    @Override
    public boolean isWriteState()
    {
        return this.region().writeState;
    }

    @Override
    public void setWriteState(boolean write)
    {
        this.region().writeState = write;
        this.dirty();
    }

    @Override
    public String getStateName()
    {
        return this.region().state == null ? "" : this.region().state;
    }

    @Override
    public void setStateName(String name)
    {
        this.region().state = name == null ? "" : name;
        this.dirty();
    }

    @Override
    public String getStateTarget()
    {
        return this.region().target.name();
    }

    @Override
    public void setStateTarget(String mode)
    {
        if (mode == null)
        {
            return;
        }

        try
        {
            this.region().target = TargetMode.valueOf(mode.trim().toUpperCase(Locale.ROOT));
            this.dirty();
        }
        catch (IllegalArgumentException ignored)
        {}
    }

    @Override
    public boolean isAdditive()
    {
        return this.region().additive;
    }

    @Override
    public void setAdditive(boolean additive)
    {
        this.region().additive = additive;
        this.dirty();
    }

    @Override
    public void clearShapes()
    {
        this.region().shapes.clear();
        this.dirty();
    }

    @Override
    public void addBox(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        BlockPos pos = this.getTileRegion().getPos();
        BoxShape shape = new BoxShape();

        shape.pos = new Vector3d(
            (x1 + x2) / 2D - (pos.getX() + 0.5D),
            (y1 + y2) / 2D - (pos.getY() + 0.5D),
            (z1 + z2) / 2D - (pos.getZ() + 0.5D)
        );
        shape.size = new Vector3d(
            Math.abs(x2 - x1) / 2D,
            Math.abs(y2 - y1) / 2D,
            Math.abs(z2 - z1) / 2D
        );
        this.region().shapes.add(shape);
        this.dirty();
    }

    @Override
    public boolean save()
    {
        TileRegion tile = this.getTileRegion();

        tile.markDirty();
        ScriptUtils.sendTileUpdatePacket(tile);

        return true;
    }
}
