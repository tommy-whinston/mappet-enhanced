package mchorse.mappet.api.misc.commands;

import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom server chat commands configured in server settings.
 */
public class CustomCommands implements INBTSerializable<NbtCompound>
{
    public List<CustomCommand> commands = new ArrayList<CustomCommand>();

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList list = new NbtList();

        for (CustomCommand command : this.commands)
        {
            list.add(command.serializeNBT());
        }

        tag.put("Commands", list);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.commands.clear();

        if (tag != null && tag.contains("Commands", Constants.NBT.TAG_LIST))
        {
            NbtList list = tag.getList("Commands", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < list.size(); i++)
            {
                CustomCommand command = new CustomCommand();

                command.deserializeNBT(list.getCompound(i));
                this.commands.add(command);
            }
        }
    }
}
