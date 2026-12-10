package mchorse.mappet.api.huds;

import mchorse.mappet.api.utils.AbstractData;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import javax.vecmath.Vector3f;
import java.util.ArrayList;
import java.util.List;

public class HUDScene extends AbstractData
{
    public List<HUDMorph> morphs = new ArrayList<HUDMorph>();
    public float fov = 70F;
    public boolean hide;
    public boolean global;
    public boolean globalFollowGuiScale;
    public int globalReferenceGuiScale;
    public int globalExpire;
    public float globalScale = 1F;
    public Vector3f globalOffset = new Vector3f();
    /** GUI-scaled size the HUD was authored at; 0 means capture on first render. */
    public int referenceWidth;
    public int referenceHeight;

    @Environment(EnvType.CLIENT)
    public boolean update(boolean allowExpiring)
    {
        this.morphs.removeIf((morph) -> morph.update(allowExpiring, this.globalExpire));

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

        if (this.globalFollowGuiScale)
        {
            tag.putBoolean("GlobalFollowGuiScale", true);
            tag.putInt("GlobalReferenceGuiScale", this.globalReferenceGuiScale);
        }

        if (this.globalExpire > 0)
        {
            tag.putInt("GlobalExpire", this.globalExpire);
        }

        if (this.globalScale != 1F)
        {
            tag.putFloat("GlobalScale", this.globalScale);
        }

        if (this.globalOffset.x != 0 || this.globalOffset.y != 0 || this.globalOffset.z != 0)
        {
            tag.put("GlobalOffset", NBTUtils.writeFloatList(new NbtList(), this.globalOffset));
        }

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

        this.globalFollowGuiScale = tag.getBoolean("GlobalFollowGuiScale");
        this.globalReferenceGuiScale = tag.getInt("GlobalReferenceGuiScale");
        this.globalExpire = tag.getInt("GlobalExpire");

        if (tag.contains("GlobalScale"))
        {
            this.globalScale = tag.getFloat("GlobalScale");
        }

        NBTUtils.readFloatList(tag.getList("GlobalOffset", 5), this.globalOffset);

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