package mchorse.mappet.api.items;

import mchorse.mappet.api.conditions.Condition;
import net.minecraft.nbt.NbtCompound;

/** One visual appearance state of a custom item, picked by its condition. */
public class ItemStateDefinition
{
    public String label = "State";
    /** Texture override; empty inherits the item texture. */
    public String texture = "";
    /** normal, tool or custom; empty inherits the item model type. */
    public String modelType = "";
    /** Custom JSON model path relative to config/mappet/models/items. */
    public String model = "";
    public final Condition condition = new Condition(true);

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putString("Texture", this.texture == null ? "" : this.texture);
        tag.putString("ModelType", this.modelType == null ? "" : this.modelType);
        tag.putString("Model", this.model == null ? "" : this.model);
        tag.put("Condition", this.condition.serializeNBT());

        return tag;
    }

    public static ItemStateDefinition deserializeNBT(NbtCompound tag)
    {
        ItemStateDefinition state = new ItemStateDefinition();

        state.label = tag.contains("Label") ? tag.getString("Label") : "State";
        state.texture = tag.getString("Texture");
        state.modelType = tag.getString("ModelType");
        state.model = tag.getString("Model");
        state.condition.deserializeNBT(tag.getCompound("Condition"));

        return state;
    }
}
