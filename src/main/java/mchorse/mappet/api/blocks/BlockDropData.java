package mchorse.mappet.api.blocks;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;

/**
 * One additional drop of a custom block. Every entry is rolled independently
 * using its chance and condition, and drops a random count in the configured
 * range.
 */
public class BlockDropData implements INBTSerializable<NbtCompound>
{
    public String itemId = "";
    public int minCount = 1;
    public int maxCount = 1;
    public double chance = 1.0D;
    public final Condition condition = new Condition(true);

    public BlockDropData()
    {}

    public BlockDropData(String itemId, int minCount, int maxCount, double chance)
    {
        this.itemId = itemId == null ? "" : itemId;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.chance = chance;
    }

    public void normalize()
    {
        this.itemId = this.itemId == null ? "" : this.itemId.trim();
        this.minCount = Math.max(0, Math.min(64, this.minCount));
        this.maxCount = Math.max(0, Math.min(64, this.maxCount));
        this.chance = Math.max(0D, Math.min(1D, this.chance));
    }

    public BlockDropData copy()
    {
        BlockDropData copy = new BlockDropData(this.itemId, this.minCount, this.maxCount, this.chance);

        copy.condition.deserializeNBT(this.condition.serializeNBT());

        return copy;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        this.normalize();

        NbtCompound tag = new NbtCompound();

        tag.putString("Item", this.itemId);
        tag.putInt("MinCount", this.minCount);
        tag.putInt("MaxCount", this.maxCount);
        tag.putDouble("Chance", this.chance);
        tag.put("Condition", this.condition.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.itemId = tag.contains("Item") ? tag.getString("Item") : "";
        this.minCount = tag.contains("MinCount") ? tag.getInt("MinCount") : 1;
        this.maxCount = tag.contains("MaxCount") ? tag.getInt("MaxCount") : this.minCount;
        this.chance = tag.contains("Chance") ? tag.getDouble("Chance") : 1.0D;
        this.condition.deserializeNBT(tag.getCompound("Condition"));
        this.normalize();
    }

    public static BlockDropData deserialize(NbtCompound tag)
    {
        BlockDropData drop = new BlockDropData();

        if (tag != null)
        {
            drop.deserializeNBT(tag);
        }

        return drop;
    }
}
