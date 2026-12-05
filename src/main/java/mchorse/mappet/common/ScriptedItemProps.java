package mchorse.mappet.common;

import mchorse.mappet.api.triggers.Trigger;
import net.minecraft.nbt.NbtCompound;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Scripted item properties
 * <p>
 * This class is responsible for storing properties of scripted items.
 * Including Triggers and display morphs.
 * <p>
 */
public class ScriptedItemProps
{
    private HashMap<Trigger, String> initialState = new HashMap<>();
    public HashMap<String, Trigger> registered = new LinkedHashMap<>();
    public Trigger interactWithAir = new Trigger();
    public Trigger interactWithEntity = new Trigger();
    public Trigger interactWithBlock = new Trigger();
    public Trigger attackEntity = new Trigger();
    public Trigger breakBlock = new Trigger();
    public Trigger placeBlock = new Trigger();
    public Trigger hitBlock = new Trigger();
    public Trigger onHolderTick = new Trigger();
    public Trigger pickup = new Trigger();
    public Trigger toss = new Trigger();
    public Trigger firstPickup = new Trigger();
    public boolean pickedUp = false;
    public Trigger startedHolding = new Trigger();
    public Trigger stoppedHolding = new Trigger();
    public Trigger useStart = new Trigger();
    public Trigger useStop = new Trigger();
    public Trigger onUseTick = new Trigger();
    public Trigger finishedUsing = new Trigger();

    public ScriptedItemProps()
    {
        reset();
    }

    public ScriptedItemProps(NbtCompound tag)
    {
        reset();
        this.fromNBT(tag);
    }

    /**
     * Reset properties to default values
     */
    public void reset()
    {
        this.interactWithAir = register("interact_with_air", new Trigger());
        this.interactWithEntity = register("interact_with_entity", new Trigger());
        this.interactWithBlock = register("interact_with_block", new Trigger());
        this.attackEntity = register("attack_entity", new Trigger());
        this.breakBlock = register("break_block", new Trigger());
        this.placeBlock = register("place_block", new Trigger());
        this.hitBlock = register("hit_block", new Trigger());
        this.onHolderTick = register("on_holder_tick", new Trigger());
        this.pickup = register("pickup", new Trigger());
        this.toss = register("toss", new Trigger());
        this.firstPickup = register("first_pickup", new Trigger());
        this.pickedUp = false;
        this.startedHolding = register("started_holding", new Trigger());
        this.stoppedHolding = register("stopped_holding", new Trigger());
        this.useStart = register("use_start", new Trigger());
        this.useStop = register("use_stop", new Trigger());
        this.onUseTick = register("on_use_tick", new Trigger());
        this.finishedUsing = register("finished_using", new Trigger());
    }

    public Trigger register(String key, Trigger trigger)
    {
        this.registered.put(key, trigger);
        return trigger;
    }

    public void fromNBT(NbtCompound tag)
    {
        this.reset();

        if (tag.contains("InteractWithAir"))
        {
            this.interactWithAir.deserializeNBT(tag.getCompound("InteractWithAir"));
        }
        if (tag.contains("InteractWithEntity"))
        {
            this.interactWithEntity.deserializeNBT(tag.getCompound("InteractWithEntity"));
        }
        if (tag.contains("InteractWithBlock"))
        {
            this.interactWithBlock.deserializeNBT(tag.getCompound("InteractWithBlock"));
        }
        if (tag.contains("AttackEntity"))
        {
            this.attackEntity.deserializeNBT(tag.getCompound("AttackEntity"));
        }
        if (tag.contains("BreakBlock"))
        {
            this.breakBlock.deserializeNBT(tag.getCompound("BreakBlock"));
        }
        if (tag.contains("PlaceBlock"))
        {
            this.placeBlock.deserializeNBT(tag.getCompound("PlaceBlock"));
        }
        if (tag.contains("HitBlock"))
        {
            this.hitBlock.deserializeNBT(tag.getCompound("HitBlock"));
        }
        if (tag.contains("OnHolderTick"))
        {
            this.onHolderTick.deserializeNBT(tag.getCompound("OnHolderTick"));
        }
        if (tag.contains("Pickup"))
        {
            this.pickup.deserializeNBT(tag.getCompound("Pickup"));
        }
        if (tag.contains("Toss"))
        {
            this.toss.deserializeNBT(tag.getCompound("Toss"));
        }
        if (tag.contains("FirstPickup"))
        {
            this.firstPickup.deserializeNBT(tag.getCompound("FirstPickup"));
        }
        if (tag.contains("PickedUp"))
        {
            this.pickedUp = tag.getBoolean("PickedUp");
        }
        if (tag.contains("StartedHolding"))
        {
            this.startedHolding.deserializeNBT(tag.getCompound("StartedHolding"));
        }
        if (tag.contains("StoppedHolding"))
        {
            this.stoppedHolding.deserializeNBT(tag.getCompound("StoppedHolding"));
        }
        if (tag.contains("UseStart"))
        {
            this.useStart.deserializeNBT(tag.getCompound("UseStart"));
        }
        if (tag.contains("UseStop"))
        {
            this.useStop.deserializeNBT(tag.getCompound("UseStop"));
        }
        if (tag.contains("OnUseTick"))
        {
            this.onUseTick.deserializeNBT(tag.getCompound("OnUseTick"));
        }
        if (tag.contains("FinishedUsing"))
        {
            this.finishedUsing.deserializeNBT(tag.getCompound("FinishedUsing"));
        }
    }

    public NbtCompound toNBT()
    {
        NbtCompound tag = new NbtCompound();
        tag.put("InteractWithAir", this.interactWithAir.serializeNBT());
        tag.put("InteractWithEntity", this.interactWithEntity.serializeNBT());
        tag.put("InteractWithBlock", this.interactWithBlock.serializeNBT());
        tag.put("AttackEntity", this.attackEntity.serializeNBT());
        tag.put("BreakBlock", this.breakBlock.serializeNBT());
        tag.put("PlaceBlock", this.placeBlock.serializeNBT());
        tag.put("HitBlock", this.hitBlock.serializeNBT());
        tag.put("OnHolderTick", this.onHolderTick.serializeNBT());
        tag.put("Pickup", this.pickup.serializeNBT());
        tag.put("Toss", this.toss.serializeNBT());
        tag.put("FirstPickup", this.firstPickup.serializeNBT());
        tag.putBoolean("PickedUp", this.pickedUp);
        tag.put("StartedHolding", this.startedHolding.serializeNBT());
        tag.put("StoppedHolding", this.stoppedHolding.serializeNBT());
        tag.put("UseStart", this.useStart.serializeNBT());
        tag.put("UseStop", this.useStop.serializeNBT());
        tag.put("OnUseTick", this.onUseTick.serializeNBT());
        tag.put("FinishedUsing", this.finishedUsing.serializeNBT());

        return tag;
    }
}