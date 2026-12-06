package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** A player's client sends its states back for the requesting operator. */
public class PacketClientStatesResponse implements IMessage
{
    public String requester;
    public NbtCompound states;

    public PacketClientStatesResponse()
    {}

    public PacketClientStatesResponse(String requester, NbtCompound states)
    {
        this.requester = requester;
        this.states = states;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.requester = ForgeByteBufUtils.readUTF8String(buf);
        this.states = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.requester == null ? "" : this.requester);
        ForgeByteBufUtils.writeTag(buf, this.states == null ? new NbtCompound() : this.states);
    }
}
