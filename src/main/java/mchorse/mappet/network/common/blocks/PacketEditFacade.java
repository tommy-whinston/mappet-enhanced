package mchorse.mappet.network.common.blocks;

import io.netty.buffer.ByteBuf;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class PacketEditFacade implements IMessage
{
    public BlockPos pos;
    public NbtCompound tag;
    public FacadeForm form = FacadeForm.FULL;
    public Direction facing = Direction.NORTH;
    public BlockHalf half = BlockHalf.BOTTOM;
    public Direction targetSide = Direction.NORTH;
    public boolean open;

    public PacketEditFacade() {}

    public PacketEditFacade(TileFacade tile, boolean open)
    {
        this(tile, null, open);
    }

    public PacketEditFacade(TileFacade tile, Direction targetSide, boolean open)
    {
        this.pos = tile.getPos();
        this.tag = tile.writeFacadeNbt(new NbtCompound());
        this.form = FacadeForm.of(tile.getCachedState());
        this.facing = tile.getCachedState().contains(StairsBlock.FACING)
            ? tile.getCachedState().get(StairsBlock.FACING) : Direction.NORTH;
        this.half = tile.getCachedState().contains(StairsBlock.HALF)
            ? tile.getCachedState().get(StairsBlock.HALF) : BlockHalf.BOTTOM;
        this.targetSide = targetSide == null ? Direction.NORTH : targetSide;
        this.open = open;
    }

    public PacketEditFacade(BlockPos pos, NbtCompound tag, FacadeForm form, Direction facing, BlockHalf half, boolean open)
    {
        this.pos = pos;
        this.tag = tag;
        this.form = form == null ? FacadeForm.FULL : form;
        this.facing = facing == null ? Direction.NORTH : facing;
        this.half = half == null ? BlockHalf.BOTTOM : half;
        this.open = open;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        this.tag = NBTUtils.readInfiniteTag(buf);
        this.form = FacadeForm.values()[Math.floorMod(buf.readByte(), FacadeForm.values().length)];
        this.facing = Direction.byId(buf.readByte());
        this.half = buf.readBoolean() ? BlockHalf.TOP : BlockHalf.BOTTOM;
        Direction side = Direction.byId(buf.readByte());
        this.targetSide = side == null ? Direction.NORTH : side;
        this.open = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeInt(this.pos.getX());
        buf.writeInt(this.pos.getY());
        buf.writeInt(this.pos.getZ());
        ForgeByteBufUtils.writeTag(buf, this.tag);
        buf.writeByte(this.form.ordinal());
        buf.writeByte(this.facing.getId());
        buf.writeBoolean(this.half == BlockHalf.TOP);
        buf.writeByte(this.targetSide == null ? Direction.NORTH.getId() : this.targetSide.getId());
        buf.writeBoolean(this.open);
    }
}
