package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.Hand;
import mchorse.mclib.network.IMessage;

public class PacketClick implements IMessage
{
    public Hand hand = Hand.MAIN_HAND;

    public PacketClick()
    {}

    public PacketClick(Hand hand)
    {
        this.hand = hand;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.hand = Hand.values()[buf.readInt()];
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.hand.ordinal());
    }
}
