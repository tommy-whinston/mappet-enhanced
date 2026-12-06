package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Client states exchange between a client and the server mirror. */
public class PacketClientStates implements IMessage
{
    public NbtCompound states;

    public PacketClientStates()
    {}

    public PacketClientStates(NbtCompound states)
    {
        this.states = states;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.states = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeTag(buf, this.states);
    }
}
