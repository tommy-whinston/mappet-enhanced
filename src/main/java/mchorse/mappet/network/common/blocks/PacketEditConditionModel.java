package mchorse.mappet.network.common.blocks;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;


public class PacketEditConditionModel implements IMessage
{

    public BlockPos pos;
    public boolean isEdit;
    public NbtCompound tag;

    public PacketEditConditionModel()
    {
    }

    public PacketEditConditionModel(BlockPos pos, NbtCompound tag)
    {
        this.isEdit = true;
        this.pos = pos;
        this.tag = tag;
    }

    public PacketEditConditionModel setIsEdit(boolean isEdit)
    {
        this.isEdit = isEdit;
        return this;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        this.isEdit = buf.readBoolean();
        this.tag = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.pos.getX());
        buf.writeInt(this.pos.getY());
        buf.writeInt(this.pos.getZ());
        buf.writeBoolean(this.isEdit);
        ForgeByteBufUtils.writeTag(buf, this.tag);
    }
}