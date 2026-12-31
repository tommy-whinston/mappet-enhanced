package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.misc.commands.CustomCommand;
import mchorse.mappet.api.misc.commands.CustomCommandArgument;
import mchorse.mappet.api.misc.commands.CustomCommandNodes;
import mchorse.mappet.api.scripts.user.content.IScriptCommandManager;
import mchorse.mappet.api.scripts.user.content.IScriptCustomCommand;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mappet.network.common.events.PacketEventHotkeys;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Script manager for custom commands stored in {@link ServerSettings}.
 */
public class ScriptCommandManager implements IScriptCommandManager
{
    private static List<CustomCommand> commands()
    {
        if (Mappet.settings == null || Mappet.settings.commands == null)
        {
            return null;
        }

        return Mappet.settings.commands.commands;
    }

    @Override
    public List<IScriptCustomCommand> getAll()
    {
        List<IScriptCustomCommand> result = new ArrayList<IScriptCustomCommand>();
        List<CustomCommand> commands = commands();

        if (commands != null)
        {
            for (CustomCommand command : commands)
            {
                result.add(new ScriptCustomCommand(command));
            }
        }

        return result;
    }

    public CustomCommand findCommand(String label)
    {
        List<CustomCommand> commands = commands();

        if (commands == null || label == null)
        {
            return null;
        }

        String normalized = CustomCommand.normalizeLabel(label);

        if (normalized.isEmpty())
        {
            return null;
        }

        for (CustomCommand command : commands)
        {
            for (String entry : command.getLabels())
            {
                if (entry.equalsIgnoreCase(normalized))
                {
                    return command;
                }
            }
        }

        return null;
    }

    @Override
    public IScriptCustomCommand get(String label)
    {
        CustomCommand command = this.findCommand(label);

        return command == null ? null : new ScriptCustomCommand(command);
    }

    @Override
    public IScriptCustomCommand create(String name)
    {
        List<CustomCommand> commands = commands();

        if (commands == null || name == null)
        {
            return null;
        }

        String label = CustomCommand.normalizeLabel(name);

        if (label.isEmpty() || this.findCommand(label) != null)
        {
            return null;
        }

        CustomCommand command = new CustomCommand();

        command.name = label;
        commands.add(command);

        return new ScriptCustomCommand(command);
    }

    @Override
    public boolean remove(String name)
    {
        CustomCommand command = this.findCommand(name);

        if (command == null)
        {
            return false;
        }

        return commands().remove(command);
    }

    @Override
    public void apply()
    {
        applyAll();
    }

    @Override
    public List<String> getArgumentTypes()
    {
        return CustomCommandArgument.getTypes();
    }

    /**
     * Saves server settings, rebuilds the custom command tree and sends the
     * updated settings to operators, mirroring the dashboard save handler.
     */
    public static void applyAll()
    {
        if (Mappet.settings == null)
        {
            return;
        }

        Mappet.settings.save();

        MinecraftServer server = Mappet.server;

        if (server != null)
        {
            CustomCommandNodes.sync(server);
        }

        NbtCompound tag = Mappet.settings.serializeNBT();

        if (server != null)
        {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
            {
                Dispatcher.sendTo(new PacketEventHotkeys(Mappet.settings), player);

                if (OpHelper.isPlayerOp(player))
                {
                    Dispatcher.sendTo(new PacketServerSettings(tag.copy()), player);
                }
            }
        }
    }
}
