package mchorse.mappet.api.npcs;

import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.Constants;

import java.util.HashMap;
import java.util.Map;

public class Npc extends AbstractData
{
    public Map<String, NpcState> states = new HashMap<String, NpcState>();

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtCompound states = new NbtCompound();

        for (Map.Entry<String, NpcState> entry : this.states.entrySet())
        {
            NbtCompound state = entry.getValue().serializeNBT();

            if (state.getSize() > 0)
            {
                states.put(entry.getKey(), state);
            }
        }

        if (states.getSize() > 0)
        {
            tag.put("States", states);
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("States", Constants.NBT.TAG_COMPOUND))
        {
            NbtCompound states = tag.getCompound("States");

            for (String key : states.getKeys())
            {
                NpcState state = new NpcState();

                state.deserializeNBT(states.getCompound(key));
                this.states.put(key, state);
            }
        }
    }
}