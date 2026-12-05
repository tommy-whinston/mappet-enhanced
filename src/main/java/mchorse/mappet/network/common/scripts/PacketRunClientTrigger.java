package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Asks a client to run one of its synchronized client triggers. */
public class PacketRunClientTrigger implements IMessage
{
    public String id = "";
    public NbtCompound data;

    public PacketRunClientTrigger()
    {}

    public PacketRunClientTrigger(String id, NbtCompound data)
    {
        this.id = id == null ? "" : id;
        this.data = data;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.id = ForgeByteBufUtils.readUTF8String(buf);
        this.data = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.id == null ? "" : this.id);
        ForgeByteBufUtils.writeTag(buf, this.data == null ? new NbtCompound() : this.data);
    }
}
