package mchorse.mappet.api.ui.utils;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.utils.resizers.Flex;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class UIUnit implements INBTSerializable<NbtCompound>
{
    public float value;
    public int offset;
    public int max;
    public float anchor;
    public String target = "";
    public float targetAnchor;

    @Environment(EnvType.CLIENT)
    public void apply(Flex.Unit unit, UIContext context)
    {
        GuiElement target = context.getElement(this.target);

        if (this.value != 0)
        {
            unit.set(this.value, Flex.Measure.RELATIVE);
            unit.offset = this.offset;
        }
        else
        {
            unit.set(this.offset, Flex.Measure.PIXELS);
        }

        unit.max = this.max;
        unit.anchor = this.anchor;
        unit.target = target == null ? null : target.flex();
        unit.targetAnchor = this.targetAnchor;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putFloat("Value", this.value);
        tag.putInt("Offset", this.offset);
        tag.putFloat("Anchor", this.anchor);
        tag.putString("Target", this.target);
        tag.putFloat("TagetAnchor", this.targetAnchor);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.value = tag.getFloat("Value");
        this.offset = tag.getInt("Offset");
        this.anchor = tag.getFloat("Anchor");
        this.target = tag.getString("Target");
        this.targetAnchor = tag.getFloat("TagetAnchor");
    }
}