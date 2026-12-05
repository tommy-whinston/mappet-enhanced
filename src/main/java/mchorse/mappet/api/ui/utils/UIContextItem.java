package mchorse.mappet.api.ui.utils;

import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class UIContextItem implements INBTSerializable<NbtCompound>
{
    public String icon = "";
    public String action = "";
    public String label = "";
    public int color;

    public UIContextItem()
    {}

    public UIContextItem(String icon, String action, String label, int color)
    {
        this.icon = icon;
        this.action = action;
        this.label = label;
        this.color = color;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Icon", this.icon);
        tag.putString("Action", this.action);
        tag.putString("Label", this.label);
        tag.putInt("Color", this.color);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.icon = tag.getString("Icon");
        this.action = tag.getString("Action");
        this.label = tag.getString("Label");
        this.color = tag.getInt("Color");
    }
}