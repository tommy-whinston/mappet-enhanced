package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.tile.TileTrigger;

public interface IScriptTriggerTileEntity
{
    IScriptTrigger getLeft();

    void setLeft(IScriptTrigger trigger);

    IScriptTrigger getRight();

    void setRight(IScriptTrigger trigger);

    boolean isCollidable();

    void setCollidable(boolean collidable);

    TileTrigger getMinecraftTileEntity();
}
