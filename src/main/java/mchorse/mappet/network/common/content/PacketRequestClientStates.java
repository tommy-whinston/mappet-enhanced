package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

/** Operator asks the server for another player's client states. */
public class PacketRequestClientStates implements IMessage
{
    public String target;

    public PacketRequestClientStates()
    {}

    public PacketRequestClientStates(String target)
    {
        this.target = target;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.target = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.target == null ? "" : this.target);
    }
}
