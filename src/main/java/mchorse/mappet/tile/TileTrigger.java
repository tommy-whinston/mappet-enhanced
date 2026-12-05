package mchorse.mappet.tile;

import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockTrigger;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.utils.PacketChangedBoundingBox;
import mchorse.mappet.utils.NBTUtils;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TileTrigger extends BlockEntity
{
    public TileTrigger(BlockPos pos, BlockState state)
    {
        super(Mappet.triggerTile, pos, state);
    }

    public Trigger leftClick = new Trigger();
    public Trigger rightClick = new Trigger();
    public Vec3d boundingBoxPos1 = new Vec3d(0, 0, 0);
    public Vec3d boundingBoxPos2 = new Vec3d(1, 1, 1);

    public void set(NbtCompound left, NbtCompound right, boolean collidable, Vec3d boundingBoxPos1, Vec3d boundingBoxPos2)
    {
        this.leftClick = new Trigger();
        this.leftClick.deserializeNBT(left);
        this.rightClick = new Trigger();
        this.rightClick.deserializeNBT(right);
        this.world.setBlockState(this.pos, this.world.getBlockState(this.pos).with(BlockTrigger.COLLIDABLE, collidable));

        this.boundingBoxPos1 = boundingBoxPos1;
        this.boundingBoxPos2 = boundingBoxPos2;

        this.sendChangesToAll();

        this.markDirty();
    }

    public void sendChangesToAll()
    {
        if (this.world.isClient)
        {
            return;
        }

        PacketChangedBoundingBox message = new PacketChangedBoundingBox(this.pos, this.boundingBoxPos1, this.boundingBoxPos2);

        for (PlayerEntity player : this.world.getPlayers())
        {
            Dispatcher.sendTo(message, (ServerPlayerEntity) player);
        }
    }

    public NbtCompound writeToNBT(NbtCompound tag)
    {
        tag.put("Left", this.leftClick.serializeNBT());
        tag.put("Right", this.rightClick.serializeNBT());

        tag.put("BoundingBoxPos1", NBTUtils.vec3dTo(this.boundingBoxPos1));
        tag.put("BoundingBoxPos2", NBTUtils.vec3dTo(this.boundingBoxPos2));

        return tag;
    }

    public void readFromNBT(NbtCompound tag)
    {
        if (tag.contains("Left"))
        {
            this.leftClick.deserializeNBT(tag.getCompound("Left"));
        }

        if (tag.contains("Right"))
        {
            this.rightClick.deserializeNBT(tag.getCompound("Right"));
        }

        if (tag.contains("BoundingBoxPos1"))
        {
            this.boundingBoxPos1 = NBTUtils.vec3dFrom(tag.get("BoundingBoxPos1"));
        }

        if (tag.contains("BoundingBoxPos2"))
        {
            this.boundingBoxPos2 = NBTUtils.vec3dFrom(tag.get("BoundingBoxPos2"));
        }
    }
    public NbtCompound getUpdateTag()
    {
        return this.createNbt();
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket()
    {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override protected void writeNbt(NbtCompound tag) { super.writeNbt(tag); writeToNBT(tag); }
    @Override public void readNbt(NbtCompound tag) { super.readNbt(tag); readFromNBT(tag); }
}
