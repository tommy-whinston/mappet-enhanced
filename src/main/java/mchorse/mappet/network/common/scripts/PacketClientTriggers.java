package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

import java.util.Map;

/** Snapshot of server-stored client triggers. */
public class PacketClientTriggers implements IMessage
{
    public NbtCompound data;

    public PacketClientTriggers()
    {}

    public PacketClientTriggers(Map<String, Trigger> triggers)
    {
        NbtCompound tag = new NbtCompound();

        for (Map.Entry<String, Trigger> entry : triggers.entrySet())
        {
            tag.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        this.data = tag;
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
