package mchorse.mappet.tile;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.blocks.BlockEmitter;
import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class TileEmitter extends BlockEntity
{
    private Checker checker = new Checker();
    private float radius;
    private int update = 5;
    private boolean disable;

    private int tick = 0;

    public TileEmitter(BlockPos pos, BlockState state)
    {
        super(Mappet.emitterTile, pos, state);
    }

    public Checker getChecker()
    {
        return this.checker;
    }

    public float getRadius()
    {
        return this.radius;
    }

    public int getUpdate()
    {
        return this.update;
    }

    public boolean getDisable()
    {
        return this.disable;
    }

    public void setExpression(PacketEditEmitter message)
    {
        this.checker.deserializeNBT(message.checker);
        this.radius = message.radius;
        this.update = Math.max(message.update, 1);
        this.disable = message.disable;
        this.updateExpression();
        this.markDirty();
    }

    public void tick()
    {
        if (this.world.isClient)
        {
            return;
        }

        if (this.tick % this.update == 0 && !this.checker.isEmpty())
        {
            this.updateExpression();
        }

        this.tick += 1;
    }

    private void updateExpression()
    {
        List<PlayerEntity> playersInside = new ArrayList<PlayerEntity>();

        if (this.radius > 0)
        {
            BlockPos pos = this.getPos();
            boolean playerIn = false;

            for (PlayerEntity player : this.world.getPlayers())
            {
                if (Math.sqrt(player.squaredDistanceTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)) <= this.radius)
                {
                    playerIn = true;

                    playersInside.add(player);

                    break;
                }
            }

            if (!playerIn)
            {
                if (this.disable)
                {
                    this.updateState(false);
                }

                return;
            }
        }

        boolean result = this.checker.check(new DataContext(this.world, this.getPos()));

        /* Don't judge me, I only have one brain cell */
        if (!result)
        {
            for (PlayerEntity player : playersInside)
            {
                result = this.checker.check(new DataContext(player));

                if (result)
                {
                    break;
                }
            }
        }
        this.updateState(result);
    }

    private void updateState(boolean result)
    {
        BlockState state = this.world.getBlockState(this.pos);

        if (state.get(BlockEmitter.POWERED) != result)
        {
            this.world.setBlockState(this.pos, state.with(BlockEmitter.POWERED, result));
        }
    }

    public NbtCompound writeToNBT(NbtCompound tag)
    {
        tag.put("Checker", this.checker.serializeNBT());

        if (this.radius > 0)
        {
            tag.putFloat("Radius", this.radius);
        }

        if (this.update > 0)
        {
            tag.putInt("Update", this.update);
        }

        if (this.disable)
        {
            tag.putBoolean("Disable", this.disable);
        }

        return tag;
    }

    public void readFromNBT(NbtCompound tag)
    {
        if (tag.contains("Checker"))
        {
            this.checker.deserializeNBT(tag.get("Checker"));
        }

        if (tag.contains("Radius"))
        {
            this.radius = tag.getFloat("Radius");
        }

        if (tag.contains("Update"))
        {
            this.update = tag.getInt("Update");
        }

        if (tag.contains("Disable"))
        {
            this.disable = tag.getBoolean("Disable");
        }
    }

    @Override protected void writeNbt(NbtCompound tag) { super.writeNbt(tag); writeToNBT(tag); }
    @Override public void readNbt(NbtCompound tag) { super.readNbt(tag); readFromNBT(tag); }
}
