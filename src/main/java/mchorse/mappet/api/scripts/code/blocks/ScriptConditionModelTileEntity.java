package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.code.ScriptConditionModel;
import mchorse.mappet.api.scripts.user.IScriptConditionModel;
import mchorse.mappet.api.scripts.user.blocks.IScriptConditionModelTileEntity;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.utils.ConditionModel;
import net.minecraft.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

public class ScriptConditionModelTileEntity extends ScriptTileEntity implements IScriptConditionModelTileEntity
{
    public ScriptConditionModelTileEntity(BlockEntity tile)
    {
        super(tile);
    }

    @Override
    public TileConditionModel getMinecraftTileEntity()
    {
        return (TileConditionModel) super.getMinecraftBlockEntity();
    }

    @Override
    public List<IScriptConditionModel> getConditionModels()
    {
        List<IScriptConditionModel> models = new ArrayList<IScriptConditionModel>();

        for (ConditionModel model : this.getMinecraftTileEntity().list)
        {
            models.add(new ScriptConditionModel(model));
        }

        return models;
    }

    @Override
    public void setConditionModels(List<IScriptConditionModel> models)
    {
        TileConditionModel tile = this.getMinecraftTileEntity();

        tile.list.clear();

        for (IScriptConditionModel model : models)
        {
            if (model instanceof ScriptConditionModel scriptModel)
            {
                tile.list.add(scriptModel.getConditionModel());
            }
        }

        tile.markDirty();
    }

    @Override
    public IScriptConditionModel addNew()
    {
        TileConditionModel tile = this.getMinecraftTileEntity();
        ConditionModel model = new ConditionModel();

        tile.list.add(model);
        tile.markDirty();

        return new ScriptConditionModel(model);
    }

    @Override
    public void add(IScriptConditionModel model)
    {
        if (model instanceof ScriptConditionModel scriptModel)
        {
            this.getMinecraftTileEntity().list.add(scriptModel.getConditionModel());
            this.getMinecraftTileEntity().markDirty();
        }
    }

    @Override
    public void remove(int index)
    {
        this.getMinecraftTileEntity().list.remove(index);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public void set(int index, IScriptConditionModel model)
    {
        if (model instanceof ScriptConditionModel scriptModel)
        {
            this.getMinecraftTileEntity().list.set(index, scriptModel.getConditionModel());
            this.getMinecraftTileEntity().markDirty();
        }
    }

    @Override
    public IScriptConditionModel get(int index)
    {
        return new ScriptConditionModel(this.getMinecraftTileEntity().list.get(index));
    }

    @Override
    public int getFrequency()
    {
        return this.getMinecraftTileEntity().frequency;
    }

    @Override
    public void setFrequency(int frequency)
    {
        this.getMinecraftTileEntity().frequency = frequency;
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isGlobal()
    {
        return this.getMinecraftTileEntity().isGlobal;
    }

    @Override
    public void setGlobal(boolean global)
    {
        this.getMinecraftTileEntity().isGlobal = global;
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isShadow()
    {
        return this.getMinecraftTileEntity().isShadow;
    }

    @Override
    public void setShadow(boolean shadow)
    {
        this.getMinecraftTileEntity().isShadow = shadow;
        this.getMinecraftTileEntity().markDirty();
    }
}
