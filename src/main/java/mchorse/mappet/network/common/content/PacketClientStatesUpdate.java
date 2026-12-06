package mchorse.mappet.network.common.content;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Operator sends changed client states for another player back to the server. */
public class PacketClientStatesUpdate implements IMessage
{
    public String target;
    public NbtCompound states;

    public PacketClientStatesUpdate()
    {}

    public PacketClientStatesUpdate(String target, NbtCompound states)
    {
        this.target = target;
        this.states = states;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.target = ForgeByteBufUtils.readUTF8String(buf);
        this.states = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.target == null ? "" : this.target);
        ForgeByteBufUtils.writeTag(buf, this.states == null ? new NbtCompound() : this.states);
    }
}
