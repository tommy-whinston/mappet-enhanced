package mchorse.mappet.network.common.blocks;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;

/** Synchronizes custom block and creative tab definitions to clients. */
public class PacketCustomBlocksSync implements IMessage
{
    public NbtCompound blocks = new NbtCompound();
    public NbtCompound tabs = new NbtCompound();
    public NbtCompound items = new NbtCompound();

    public PacketCustomBlocksSync() {}

    public PacketCustomBlocksSync(NbtCompound blocks, NbtCompound tabs)
    {
        this(blocks, tabs, new NbtCompound());
    }

    public PacketCustomBlocksSync(NbtCompound blocks, NbtCompound tabs, NbtCompound items)
    {
        this.blocks = blocks == null ? new NbtCompound() : blocks;
        this.tabs = tabs == null ? new NbtCompound() : tabs;
        this.items = items == null ? new NbtCompound() : items;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.blocks = NBTUtils.readInfiniteTag(buf);
        this.tabs = NBTUtils.readInfiniteTag(buf);
        this.items = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        ForgeByteBufUtils.writeTag(buf, this.blocks);
        ForgeByteBufUtils.writeTag(buf, this.tabs);
        ForgeByteBufUtils.writeTag(buf, this.items);
    }
}
