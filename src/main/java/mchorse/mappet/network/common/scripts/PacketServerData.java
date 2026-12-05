package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Data sent from the server to a client; automatically runs server_data. */
public class PacketServerData implements IMessage
{
    public NbtCompound data;

    public PacketServerData()
    {}

    public PacketServerData(NbtCompound data)
    {
        this.data = data;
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
