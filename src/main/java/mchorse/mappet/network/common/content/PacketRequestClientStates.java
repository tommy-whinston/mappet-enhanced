package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;

/** Server asks the client to send its local client states. */
public class PacketRequestClientStates implements IMessage
{
    public PacketRequestClientStates()
    {}

    @Override
    public void fromBytes(ByteBuf buf)
    {}

    @Override
    public void toBytes(ByteBuf buf)
    {}
}
