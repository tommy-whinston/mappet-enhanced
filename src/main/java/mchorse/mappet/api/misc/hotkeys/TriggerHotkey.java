package mchorse.mappet.api.misc.hotkeys;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class TriggerHotkey implements INBTSerializable<NbtCompound>
{
    public int keycode;
    public boolean toggle;
    public Trigger trigger = new Trigger();
    public Checker enabled = new Checker(true);

    public TriggerHotkey()
    {
        this.trigger = new Trigger();
        this.enabled = new Checker(true);
    }

    public TriggerHotkey(int keycode, boolean toggle)
    {
        this.keycode = keycode;
        this.toggle = toggle;
    }

    public void execute(DataContext context)
    {
        if (this.isEnabled(context))
        {
            this.trigger.trigger(context);
        }
    }

    private boolean isEnabled(DataContext context)
    {
        return this.enabled.check(context);
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putInt("Keycode", this.keycode);
        tag.putBoolean("Toggle", this.toggle);
        tag.put("Trigger", this.trigger.serializeNBT());
        tag.put("Enabled", this.enabled.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.keycode = tag.getInt("Keycode");
        this.toggle = tag.getBoolean("Toggle");
        this.trigger.deserializeNBT(tag.getCompound("Trigger"));
        this.enabled.deserializeNBT(tag.get("Enabled"));
    }
}