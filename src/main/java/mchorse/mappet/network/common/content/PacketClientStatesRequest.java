package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

/** Server asks a player's client to send its client states to an operator. */
public class PacketClientStatesRequest implements IMessage
{
    public String requester;

    public PacketClientStatesRequest()
    {}

    public PacketClientStatesRequest(String requester)
    {
        this.requester = requester;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.requester = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.requester == null ? "" : this.requester);
    }
}
