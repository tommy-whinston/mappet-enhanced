package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.scripts.Script;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.Collection;

/**
 * Full snapshot of server-stored client scripts. Sent when a player joins and
 * whenever a client script is changed, so every client runs the same code.
 */
public class PacketClientScripts implements IMessage
{
    public NbtCompound data;

    public PacketClientScripts()
    {}

    public PacketClientScripts(Collection<Script> scripts)
    {
        NbtList list = new NbtList();

        for (Script script : scripts)
        {
            if (script == null || script.getId() == null)
            {
                continue;
            }

            NbtCompound entry = script.serializeNBT();

            entry.putString("Id", script.getId());
            list.add(entry);
        }

        this.data = new NbtCompound();
        this.data.put("Scripts", list);
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.data = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeTag(buf, this.data == null ? new NbtCompound() : this.data);
    }
}
