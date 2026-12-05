package mchorse.mappet.network.common.blocks;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

public class PacketEditFacade implements IMessage
{
    public BlockPos pos;
    public NbtCompound tag;
    public boolean open;

    public PacketEditFacade() {}

    public PacketEditFacade(TileFacade tile, boolean open)
    {
        this(tile.getPos(), tile.writeFacadeNbt(new NbtCompound()), open);
    }

    public PacketEditFacade(BlockPos pos, NbtCompound tag, boolean open)
    {
        this.pos = pos;
        this.tag = tag;
        this.open = open;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        this.tag = NBTUtils.readInfiniteTag(buf);
        this.open = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.pos.getX());
        buf.writeInt(this.pos.getY());
        buf.writeInt(this.pos.getZ());
        ForgeByteBufUtils.writeTag(buf, this.tag);
        buf.writeBoolean(this.open);
    }
}
