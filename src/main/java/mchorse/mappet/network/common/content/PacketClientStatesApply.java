package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Server asks a player's client to replace its local client states. */
public class PacketClientStatesApply implements IMessage
{
    public NbtCompound states;

    public PacketClientStatesApply()
    {}

    public PacketClientStatesApply(NbtCompound states)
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
        ForgeByteBufUtils.writeTag(buf, this.states == null ? new NbtCompound() : this.states);
    }
}
