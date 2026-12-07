package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public class PacketClientControl implements IMessage
{
    public String action = "";
    public UUID request;
    public NbtCompound data = new NbtCompound();

    public PacketClientControl()
    {}

    public PacketClientControl(String action, UUID request, NbtCompound data)
    {
        this.action = action;
        this.request = request;
        this.data = data == null ? new NbtCompound() : data;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.action = ForgeByteBufUtils.readUTF8String(buf);
        this.request = buf.readBoolean() ? new UUID(buf.readLong(), buf.readLong()) : null;
        this.data = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.action);
        buf.writeBoolean(this.request != null);

        if (this.request != null)
        {
            buf.writeLong(this.request.getMostSignificantBits());
            buf.writeLong(this.request.getLeastSignificantBits());
        }

        ForgeByteBufUtils.writeTag(buf, this.data == null ? new NbtCompound() : this.data);
    }
}
