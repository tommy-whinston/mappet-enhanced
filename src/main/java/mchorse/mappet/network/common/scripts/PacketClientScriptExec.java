package mchorse.mappet.network.common.scripts;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Asks a client to execute one of its client scripts or an inline snippet. */
public class PacketClientScriptExec implements IMessage
{
    public String id = "";
    public String function = "main";
    public String code = "";
    public boolean inline;
    public NbtCompound data;

    public PacketClientScriptExec()
    {}

    public PacketClientScriptExec(String id, String function, NbtCompound data)
    {
        this.id = id == null ? "" : id;
        this.function = function == null ? "main" : function;
        this.data = data;
    }

    public PacketClientScriptExec(String code)
    {
        this.code = code == null ? "" : code;
        this.inline = true;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.id = ForgeByteBufUtils.readUTF8String(buf);
        this.function = ForgeByteBufUtils.readUTF8String(buf);
        this.code = ForgeByteBufUtils.readUTF8String(buf);
        this.inline = buf.readBoolean();
        this.data = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.id);
        ForgeByteBufUtils.writeUTF8String(buf, this.function);
        ForgeByteBufUtils.writeUTF8String(buf, this.code);
        buf.writeBoolean(this.inline);
        ForgeByteBufUtils.writeTag(buf, this.data == null ? new NbtCompound() : this.data);
    }
}
