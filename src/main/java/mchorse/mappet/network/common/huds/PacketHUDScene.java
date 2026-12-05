package mchorse.mappet.network.common.huds;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketHUDScene implements IMessage
{
    public String id = "";
    public NbtCompound tag;

    public PacketHUDScene()
    {}

    public PacketHUDScene(String id, NbtCompound tag)
    {
        this.id = id;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.id = ForgeByteBufUtils.readUTF8String(buf);
        this.tag = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.id);
        ForgeByteBufUtils.writeTag(buf, this.tag);
    }
}