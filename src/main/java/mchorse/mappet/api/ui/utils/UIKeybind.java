package mchorse.mappet.api.ui.utils;

import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class UIKeybind implements INBTSerializable<NbtCompound>
{
    public int keyCode;
    public String action;
    public String label;
    public int modifier;

    public static int createModifier(boolean shift, boolean ctrl, boolean alt)
    {
        int modifier = shift ? 1 : 0;

        modifier += (ctrl ? 1 : 0) << 1;
        modifier += (alt ? 1 : 0) << 2;

        return modifier;
    }

    public UIKeybind()
    {}

    public UIKeybind(int keyCode, String action, String label, int modifier)
    {
        this.keyCode = keyCode;
        this.action = action;
        this.label = label;
        this.modifier = modifier;
    }

    public boolean isShift()
    {
        return (this.modifier & 0b1) == 1;
    }

    public boolean isCtrl()
    {
        return ((this.modifier >> 1) & 0b1) == 1;
    }

    public boolean isAlt()
    {
        return ((this.modifier >> 2) & 0b1) == 1;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putInt("KeyCode", this.keyCode);
        tag.putString("Action", this.action);
        tag.putString("Label", this.label);
        tag.putInt("Modifier", this.modifier);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.keyCode = tag.getInt("KeyCode");
        this.action = tag.getString("Action");
        this.label = tag.getString("Label");
        this.modifier = tag.getInt("Modifier");
    }
}