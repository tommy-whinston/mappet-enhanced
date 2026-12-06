package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

/** Tells the client which server world it is in, for local client states. */
public class PacketClientScope implements IMessage
{
    public String world;

    public PacketClientScope()
    {}

    public PacketClientScope(String world)
    {
        this.world = world;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.world = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.world == null ? "" : this.world);
    }
}
