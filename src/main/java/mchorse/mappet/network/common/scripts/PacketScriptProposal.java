package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketScriptProposal implements IMessage
{
    public String name = "";
    public String code = "";

    public PacketScriptProposal() {}
    public PacketScriptProposal(String name, String code) { this.name = name; this.code = code; }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.name = ForgeByteBufUtils.readUTF8String(buf);
        this.code = ForgeByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.name);
        ForgeByteBufUtils.writeUTF8String(buf, this.code);
    }
}
