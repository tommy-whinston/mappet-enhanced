package mchorse.mappet.api.ui;

import mchorse.mappet.api.utils.manager.BaseManager;
import net.minecraft.nbt.NbtCompound;

import java.io.File;

/**
 * File manager for visual UI builder layouts ({@code mappet/ui}).
 */
public class UIManager extends BaseManager<UIProject>
{
    public UIManager(File folder)
    {
        super(folder);
    }

    @Override
    protected UIProject createData(String id, NbtCompound tag)
    {
        UIProject project = new UIProject();

        if (tag != null)
        {
            project.deserializeNBT(tag);
        }

        return project;
    }

    @Override
    public UIProject load(String id)
    {
        try
        {
            File file = this.getFile(id);

            if (file == null || !file.exists())
            {
                return null;
            }

            NbtCompound tag = this.getCached(id);

            if (tag == null)
            {
                return null;
            }

            return this.create(id, tag);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }
}
