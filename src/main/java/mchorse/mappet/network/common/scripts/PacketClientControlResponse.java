package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public class PacketClientControlResponse implements IMessage
{
    public UUID request;
    public NbtCompound data = new NbtCompound();

    public PacketClientControlResponse()
    {}

    public PacketClientControlResponse(UUID request, NbtCompound data)
    {
        this.request = request;
        this.data = data == null ? new NbtCompound() : data;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.request = new UUID(buf.readLong(), buf.readLong());
        this.data = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeLong(this.request.getMostSignificantBits());
        buf.writeLong(this.request.getLeastSignificantBits());
        mchorse.mclib.network.ForgeByteBufUtils.writeTag(buf, this.data);
    }
}
