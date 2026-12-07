package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.tile.TileEmitter;

public interface IScriptEmitterTileEntity
{
    IScriptChecker getChecker();

    void setChecker(IScriptChecker checker);

    float getRadius();

    void setRadius(float radius);

    int getUpdate();

    void setUpdate(int update);

    boolean isDisable();

    void setDisable(boolean disable);

    TileEmitter getMinecraftTileEntity();
}
