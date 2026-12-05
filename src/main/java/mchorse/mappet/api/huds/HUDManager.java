package mchorse.mappet.api.huds;

import mchorse.mappet.api.utils.manager.BaseManager;
import net.minecraft.nbt.NbtCompound;

import java.io.File;

public class HUDManager extends BaseManager<HUDScene>
{
    public HUDManager(File folder)
    {
        super(folder);
    }

    @Override
    protected HUDScene createData(String id, NbtCompound tag)
    {
        HUDScene scene = new HUDScene();

        if (tag != null)
        {
            scene.deserializeNBT(tag);
        }

        return scene;
    }
}