package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.code.conditions.ScriptChecker;
import mchorse.mappet.api.scripts.user.blocks.IScriptEmitterTileEntity;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import mchorse.mappet.tile.TileEmitter;
import net.minecraft.block.entity.BlockEntity;

public class ScriptEmitterTileEntity extends ScriptTileEntity implements IScriptEmitterTileEntity
{
    public ScriptEmitterTileEntity(BlockEntity tile)
    {
        super(tile);
    }

    @Override
    public TileEmitter getMinecraftTileEntity()
    {
        return (TileEmitter) super.getMinecraftBlockEntity();
    }

    @Override
    public IScriptChecker getChecker()
    {
        return new ScriptChecker(this.getMinecraftTileEntity().getChecker());
    }

    @Override
    public void setChecker(IScriptChecker checker)
    {
        TileEmitter tile = this.getMinecraftTileEntity();
        PacketEditEmitter packet = new PacketEditEmitter(tile);

        if (checker instanceof ScriptChecker scriptChecker)
        {
            packet.checker = scriptChecker.getChecker().toNBT();
        }
        else
        {
            packet.checker = tile.getChecker().toNBT();
        }

        tile.setExpression(packet);
    }

    @Override
    public float getRadius()
    {
        return this.getMinecraftTileEntity().getRadius();
    }

    @Override
    public void setRadius(float radius)
    {
        PacketEditEmitter packet = new PacketEditEmitter(this.getMinecraftTileEntity());
        packet.radius = radius;
        this.getMinecraftTileEntity().setExpression(packet);
    }

    @Override
    public int getUpdate()
    {
        return this.getMinecraftTileEntity().getUpdate();
    }

    @Override
    public void setUpdate(int update)
    {
        PacketEditEmitter packet = new PacketEditEmitter(this.getMinecraftTileEntity());
        packet.update = update;
        this.getMinecraftTileEntity().setExpression(packet);
    }

    @Override
    public boolean isDisable()
    {
        return this.getMinecraftTileEntity().getDisable();
    }

    @Override
    public void setDisable(boolean disable)
    {
        PacketEditEmitter packet = new PacketEditEmitter(this.getMinecraftTileEntity());
        packet.disable = disable;
        this.getMinecraftTileEntity().setExpression(packet);
    }
}
