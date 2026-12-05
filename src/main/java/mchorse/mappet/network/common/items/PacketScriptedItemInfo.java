package mchorse.mappet.network.common.items;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketScriptedItemInfo implements IMessage
{
    public NbtCompound tag;
    public NbtCompound stackTag;
    public int entity;

    public PacketScriptedItemInfo()
    {
        this.tag = new NbtCompound();
    }

    public PacketScriptedItemInfo(NbtCompound tag, NbtCompound stackTag, int entity)
    {
        this.tag = tag;
        this.stackTag = stackTag;
        this.entity = entity;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.tag = NBTUtils.readInfiniteTag(buf);

        if (buf.readBoolean())
        {
            this.stackTag = NBTUtils.readInfiniteTag(buf);
        }

        this.entity = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeTag(buf, this.tag);

        buf.writeBoolean(this.stackTag != null);

        if (this.stackTag != null)
        {
            ForgeByteBufUtils.writeTag(buf, this.stackTag);
        }

        buf.writeInt(this.entity);
    }
}
