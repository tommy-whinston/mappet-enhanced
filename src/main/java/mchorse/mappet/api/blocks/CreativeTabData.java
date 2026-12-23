package mchorse.mappet.api.blocks;

import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;

/** Configuration of one custom creative tab stored in config/mappet/creative_tabs. */
public class CreativeTabData extends AbstractData
{
    public int slot = -1;
    public String title = "Creative tab";
    public String icon = "";
    public final List<String> blocks = new ArrayList<String>();

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList list = new NbtList();

        tag.putInt("Slot", this.slot);
        tag.putString("Title", this.title == null ? "" : this.title);
        tag.putString("Icon", this.icon == null ? "" : this.icon);

        for (String id : this.blocks)
        {
            if (id != null && !id.isEmpty())
            {
                list.add(NbtString.of(id));
            }
        }

        tag.put("Blocks", list);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.slot = tag.getInt("Slot");
        this.title = tag.contains("Title") ? tag.getString("Title") : "Creative tab";
        this.icon = tag.getString("Icon");
        this.blocks.clear();

        NbtList list = tag.getList("Blocks", 8);

        for (int i = 0; i < list.size(); i++)
        {
            String id = list.getString(i);

            if (!id.isEmpty())
            {
                this.blocks.add(id);
            }
        }
    }
}
