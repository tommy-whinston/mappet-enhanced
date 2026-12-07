package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketPlayAnimation implements IMessage
{
    public String animation = "";
    public String uuid = "";

    public PacketPlayAnimation()
    {}

    public PacketPlayAnimation(String animation, String uuid)
    {
        this.animation = animation;
        this.uuid = uuid;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.animation = ForgeByteBufUtils.readUTF8String(buf);
        this.uuid = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.animation);
        ForgeByteBufUtils.writeUTF8String(buf, this.uuid);
    }
}
