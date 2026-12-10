package mchorse.mappet.network.common.huds;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/**
 * One HUD scene added, updated or removed in the client's HUD library.
 */
public class PacketHUDLibraryDelta implements IMessage
{
    public long version;
    public String id = "";
    public boolean remove;
    public NbtCompound tag;

    public PacketHUDLibraryDelta()
    {}

    public PacketHUDLibraryDelta(long version, String id, boolean remove, NbtCompound tag)
    {
        this.version = version;
        this.id = id;
        this.remove = remove;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.version = buf.readLong();
        this.id = ForgeByteBufUtils.readUTF8String(buf);
        this.remove = buf.readBoolean();

        if (!this.remove)
        {
            this.tag = NBTUtils.readInfiniteTag(buf);
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeLong(this.version);
        ForgeByteBufUtils.writeUTF8String(buf, this.id);
        buf.writeBoolean(this.remove);

        if (!this.remove)
        {
            ForgeByteBufUtils.writeTag(buf, this.tag);
        }
    }
}
