package mchorse.mappet.api.huds;

import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

public class HUDScene extends AbstractData
{
    public List<HUDMorph> morphs = new ArrayList<HUDMorph>();
    public float fov = 70F;
    public boolean hide;
    public boolean global;
    /** GUI-scaled size the HUD was authored at; 0 means capture on first render. */
    public int referenceWidth;
    public int referenceHeight;

    @Environment(EnvType.CLIENT)
    public boolean update(boolean allowExpiring)
    {
        this.morphs.removeIf((morph) -> morph.update(allowExpiring));

        return allowExpiring && this.morphs.isEmpty();
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList morphs = new NbtList();

        for (HUDMorph morph : this.morphs)
        {
            morphs.add(morph.serializeNBT());
        }

        tag.put("Morphs", morphs);
        tag.putFloat("Fov", this.fov);
        tag.putBoolean("Hide", this.hide);
        tag.putBoolean("Global", this.global);

        if (this.referenceWidth > 0 && this.referenceHeight > 0)
        {
            tag.putInt("ReferenceWidth", this.referenceWidth);
            tag.putInt("ReferenceHeight", this.referenceHeight);
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Morphs", Constants.NBT.TAG_LIST))
        {
            NbtList list = tag.getList("Morphs", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < list.size(); i++)
            {
                HUDMorph morph = new HUDMorph();

                morph.deserializeNBT(list.getCompound(i));
                this.morphs.add(morph);
            }
        }

        if (tag.contains("Fov"))
        {
            this.fov = tag.getFloat("Fov");
        }

        if (tag.contains("Hide"))
        {
            this.hide = tag.getBoolean("Hide");
        }
        if (tag.contains("Global"))
        {
            this.global = tag.getBoolean("Global");
        }

        if (tag.contains("ReferenceWidth"))
        {
            this.referenceWidth = tag.getInt("ReferenceWidth");
        }

        if (tag.contains("ReferenceHeight"))
        {
            this.referenceHeight = tag.getInt("ReferenceHeight");
        }
    }
}