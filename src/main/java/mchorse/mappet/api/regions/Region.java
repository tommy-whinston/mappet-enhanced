package mchorse.mappet.api.regions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.integration.GlobalTriggers;
import mchorse.mappet.api.regions.shapes.AbstractShape;
import mchorse.mappet.api.regions.shapes.BoxShape;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EntityUtils;
import mchorse.mappet.utils.EnumUtils;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class Region implements INBTSerializable<NbtCompound>
{
    /** Optional display name used by the script API and global region triggers. */
    public String name = "";
    public boolean passable = true;
    public boolean checkEntities = false;
    public Checker enabled = new Checker(true);
    public int delay;
    public int update = 3;
    public Trigger onEnter = new Trigger();
    public Trigger onExit = new Trigger();
    public Trigger onTick = new Trigger();

    public List<AbstractShape> shapes = new ArrayList<AbstractShape>();

    public States states = new States();

    public Region()
    {
        this.shapes.add(new BoxShape());
    }

    /* Automatic state writing */
    public boolean writeState;
    public String state = "";
    public TargetMode target = TargetMode.GLOBAL;
    public boolean additive = true;
    public boolean once;

    public boolean isEnabled(Entity entity)
    {
        if (this.once)
        {
            States states = this.getStates(entity);

            if (states != null && states.values.containsKey(this.state))
            {
                return false;
            }
        }

        return this.enabled.check(new DataContext(entity));
    }

    public boolean isPlayerInside(Entity entity, BlockPos pos)
    {
        for (AbstractShape shape : this.shapes)
        {
            if (shape.isEntityInside(entity, pos))
            {
                return true;
            }
        }

        return false;
    }

    public boolean isPlayerInside(double x, double y, double z, BlockPos pos)
    {
        for (AbstractShape shape : this.shapes)
        {
            if (shape.isEntityInside(x, y, z, pos))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Smallest box that contains every shape of this region.
     *
     * Used to ask the world only for nearby entities instead of walking over
     * every entity or every player of the world on each check.
     */
    public Box getBoundingBox(BlockPos pos)
    {
        Box box = null;

        for (AbstractShape shape : this.shapes)
        {
            Box shapeBox = shape.getBoundingBox(pos);

            if (shapeBox == null)
            {
                continue;
            }

            box = box == null ? shapeBox : box.union(shapeBox);
        }

        return box;
    }

    private DataContext createTriggerContext(Entity entity, BlockPos pos)
    {
        DataContext context = new DataContext(entity)
            .set("x", pos.getX())
            .set("y", pos.getY())
            .set("z", pos.getZ());

        context.put("region", this.name == null ? "" : this.name);

        return context;
    }

    public void triggerEnter(Entity entity, BlockPos pos)
    {
        if (this.writeState && !this.state.isEmpty())
        {
            States states = getStates(entity);

            if (this.additive)
            {
                states.add(this.state, 1);
            }
            else
            {
                states.setNumber(this.state, 1);
            }
        }

        boolean local = !this.onEnter.isEmpty();
        boolean global = GlobalTriggers.hasTrigger(GlobalTriggers.REGION_ENTER);

        /* Building a DataContext is not free, so don't build one for a
         * trigger that has nothing to run */
        if (local || global)
        {
            DataContext context = this.createTriggerContext(entity, pos);

            if (local)
            {
                this.onEnter.trigger(context);
            }

            if (global)
            {
                GlobalTriggers.fire(GlobalTriggers.REGION_ENTER, context);
            }
        }
    }

    public void triggerExit(Entity entity, BlockPos pos)
    {
        if (this.writeState && !this.state.isEmpty())
        {
            States states = this.getStates(entity);

            if (!this.additive)
            {
                states.reset(this.state);
            }
        }

        boolean local = !this.onExit.isEmpty();
        boolean global = GlobalTriggers.hasTrigger(GlobalTriggers.REGION_EXIT);

        if (local || global)
        {
            DataContext context = this.createTriggerContext(entity, pos);

            if (local)
            {
                this.onExit.trigger(context);
            }

            if (global)
            {
                GlobalTriggers.fire(GlobalTriggers.REGION_EXIT, context);
            }
        }
    }

    public void triggerTick(Entity entity, BlockPos pos)
    {
        if (this.onTick.isEmpty())
        {
            return;
        }

        this.onTick.trigger(new DataContext(entity).set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ()));
    }

    private States getStates(Entity entity)
    {
        return this.target == TargetMode.GLOBAL ? Mappet.states : EntityUtils.getStates(entity);
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putBoolean("Passable", this.passable);
        tag.put("Enabled", this.enabled.serializeNBT());
        tag.putInt("Delay", this.delay);
        tag.putInt("Update", this.update);
        tag.putBoolean("CheckEntities", this.checkEntities);
        tag.put("OnEnter", this.onEnter.serializeNBT());
        tag.put("OnExit", this.onExit.serializeNBT());
        tag.put("OnTick", this.onTick.serializeNBT());

        NbtList shapes = new NbtList();

        for (AbstractShape shape : this.shapes)
        {
            NbtCompound shapeTag = shape.serializeNBT();

            shapeTag.putString("Type", shape.getType());
            shapes.add(shapeTag);
        }

        tag.put("Shapes", shapes);
        tag.putBoolean("WriteState", this.writeState);
        tag.putString("State", this.state.trim());
        tag.putInt("Target", this.target.ordinal());
        tag.putBoolean("Additive", this.additive);
        tag.putBoolean("Once", this.once);
        tag.put("States", this.states.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.name = tag.contains("Name") ? tag.getString("Name") : "";

        if (tag.contains("Passable"))
        {
            this.passable = tag.getBoolean("Passable");
        }

        if (tag.contains("Enabled", Constants.NBT.TAG_COMPOUND))
        {
            this.enabled.deserializeNBT(tag.get("Enabled"));
        }

        if (tag.contains("Delay", Constants.NBT.TAG_ANY_NUMERIC))
        {
            this.delay = tag.getInt("Delay");
        }

        if (tag.contains("Update", Constants.NBT.TAG_ANY_NUMERIC))
        {
            this.update = tag.getInt("Update");
        }

        if (tag.contains("CheckEntities"))
        {
            this.checkEntities = tag.getBoolean("CheckEntities");
        }

        if (tag.contains("OnEnter", Constants.NBT.TAG_COMPOUND))
        {
            this.onEnter.deserializeNBT(tag.getCompound("OnEnter"));
        }

        if (tag.contains("OnExit", Constants.NBT.TAG_COMPOUND))
        {
            this.onExit.deserializeNBT(tag.getCompound("OnExit"));
        }

        if (tag.contains("OnTick", Constants.NBT.TAG_COMPOUND))
        {
            this.onTick.deserializeNBT(tag.getCompound("OnTick"));
        }

        if (tag.contains("States"))
        {
            this.states.deserializeNBT(tag.getCompound("States"));
        }


        this.shapes.clear();

        if (tag.contains("Shape", Constants.NBT.TAG_COMPOUND))
        {
            AbstractShape shape = this.readShape(tag.getCompound("Shape"));

            if (shape != null)
            {
                this.shapes.add(shape);
            }
        }
        else if (tag.contains("Shapes", Constants.NBT.TAG_LIST))
        {
            NbtList list = tag.getList("Shapes", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < list.size(); i++)
            {
                AbstractShape shape = this.readShape(list.getCompound(i));

                if (shape != null)
                {
                    this.shapes.add(shape);
                }
            }
        }

        if (this.shapes.isEmpty())
        {
            this.shapes.add(new BoxShape());
        }

        this.writeState = tag.getBoolean("WriteState");
        this.state = tag.getString("State");
        this.target = EnumUtils.getValue(tag.getInt("Target"), TargetMode.values(), TargetMode.GLOBAL);
        this.additive = tag.getBoolean("Additive");
        this.once = tag.getBoolean("Once");
    }

    private AbstractShape readShape(NbtCompound shapeTag)
    {
        if (shapeTag.contains("Type"))
        {
            AbstractShape shape = AbstractShape.fromString(shapeTag.getString("Type"));

            if (shape != null)
            {
                shape.deserializeNBT(shapeTag);

                return shape;
            }
        }

        return null;
    }
}