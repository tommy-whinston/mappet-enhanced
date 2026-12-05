package mchorse.mappet.api.factions;

import mchorse.mappet.api.utils.manager.BaseManager;
import net.minecraft.nbt.NbtCompound;

import java.io.File;

public class FactionManager extends BaseManager<Faction>
{
    public FactionManager(File folder)
    {
        super(folder);
    }

    @Override
    protected Faction createData(String id, NbtCompound tag)
    {
        Faction faction = new Faction();

        if (tag != null)
        {
            faction.deserializeNBT(tag);
        }

        return faction;
    }
}