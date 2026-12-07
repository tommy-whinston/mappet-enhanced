package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.IScriptConditionModel;
import mchorse.mappet.tile.TileConditionModel;

import java.util.List;

public interface IScriptConditionModelTileEntity
{
    List<IScriptConditionModel> getConditionModels();

    void setConditionModels(List<IScriptConditionModel> models);

    IScriptConditionModel addNew();

    void add(IScriptConditionModel model);

    void remove(int index);

    void set(int index, IScriptConditionModel model);

    IScriptConditionModel get(int index);

    TileConditionModel getMinecraftTileEntity();

    int getFrequency();

    void setFrequency(int frequency);

    boolean isGlobal();

    void setGlobal(boolean global);

    boolean isShadow();

    void setShadow(boolean shadow);
}
