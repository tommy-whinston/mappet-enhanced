package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.blocks.IScriptTriggerTileEntity;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.blocks.BlockTrigger;
import mchorse.mappet.tile.TileTrigger;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;

public class ScriptTriggerTileEntity extends ScriptTileEntity implements IScriptTriggerTileEntity
{
    public ScriptTriggerTileEntity(BlockEntity tile)
    {
        super(tile);
    }

    @Override
    public TileTrigger getMinecraftTileEntity()
    {
        return (TileTrigger) super.getMinecraftBlockEntity();
    }

    @Override
    public IScriptTrigger getLeft()
    {
        return new ScriptTrigger(this.getMinecraftTileEntity().leftClick);
    }

    @Override
    public void setLeft(IScriptTrigger trigger)
    {
        TileTrigger tile = this.getMinecraftTileEntity();

        tile.leftClick = trigger == null ? new mchorse.mappet.api.triggers.Trigger() : trigger.getTrigger();
        this.sync();
    }

    @Override
    public IScriptTrigger getRight()
    {
        return new ScriptTrigger(this.getMinecraftTileEntity().rightClick);
    }

    @Override
    public void setRight(IScriptTrigger trigger)
    {
        TileTrigger tile = this.getMinecraftTileEntity();

        tile.rightClick = trigger == null ? new mchorse.mappet.api.triggers.Trigger() : trigger.getTrigger();
        this.sync();
    }

    @Override
    public boolean isCollidable()
    {
        BlockState state = this.getMinecraftTileEntity().getWorld().getBlockState(this.getMinecraftTileEntity().getPos());

        return state.contains(BlockTrigger.COLLIDABLE) && state.get(BlockTrigger.COLLIDABLE);
    }

    @Override
    public void setCollidable(boolean collidable)
    {
        TileTrigger tile = this.getMinecraftTileEntity();
        BlockState state = tile.getWorld().getBlockState(tile.getPos());

        if (state.contains(BlockTrigger.COLLIDABLE))
        {
            tile.getWorld().setBlockState(tile.getPos(), state.with(BlockTrigger.COLLIDABLE, collidable), 3);
            this.sync();
        }
    }

    private void sync()
    {
        TileTrigger tile = this.getMinecraftTileEntity();

        tile.markDirty();
        tile.getWorld().updateListeners(tile.getPos(), tile.getWorld().getBlockState(tile.getPos()), tile.getWorld().getBlockState(tile.getPos()), 3);
    }
}
