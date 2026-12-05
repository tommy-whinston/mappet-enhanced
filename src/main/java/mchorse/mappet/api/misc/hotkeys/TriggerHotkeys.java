package mchorse.mappet.api.misc.hotkeys;

import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class TriggerHotkeys implements INBTSerializable<NbtCompound>
{
    public List<TriggerHotkey> hotkeys = new ArrayList<TriggerHotkey>();

    public void execute(PlayerEntity player, int keycode, boolean down)
    {
        for (TriggerHotkey hotkey : this.hotkeys)
        {
            if (hotkey.keycode == keycode)
            {
                hotkey.execute(new DataContext(player).set("key", keycode).set("down", down ? 1 : 0));

                break;
            }
        }
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList hotkeys = new NbtList();

        for (TriggerHotkey hotkey : this.hotkeys)
        {
            hotkeys.add(hotkey.serializeNBT());
        }

        tag.put("Hotkeys", hotkeys);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.hotkeys.clear();

        if (tag.contains("Hotkeys", Constants.NBT.TAG_LIST))
        {
            NbtList hotkeys = tag.getList("Hotkeys", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < hotkeys.size(); i++)
            {
                TriggerHotkey hotkey = new TriggerHotkey();

                hotkey.deserializeNBT(hotkeys.getCompound(i));
                this.hotkeys.add(hotkey);
            }
        }
    }
}