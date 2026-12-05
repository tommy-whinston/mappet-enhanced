package mchorse.mappet.network.server.content;

import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.utils.manager.IManager;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentFolder;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ServerHandlerContentFolder extends ServerMessageHandler<PacketContentFolder>
{

    private static void deleteRecursively(File file)
    {
        if (file == null || !file.exists())
        {
            return;
        }

        File[] children = file.listFiles();

        if (children != null)
        {
            for (File child : children)
            {
                deleteRecursively(child);
            }
        }

        file.delete();
    }

    @Override
    public void run(ServerPlayerEntity player, PacketContentFolder message)
    {
        IManager manager = message.type.getManager();
        Path folder = manager.getFolder().toPath();

        if (message.rename != null && !message.path.isEmpty())
        {
            int lastIndex = message.path.lastIndexOf('/');
            String newPath = lastIndex == -1 ? "" + message.rename : message.path.substring(0, lastIndex + 1) + message.rename;

            folder.resolve(message.path).toFile().renameTo(folder.resolve(newPath).toFile());
        }
        else if (message.delete && !message.path.isEmpty())
        {
            deleteRecursively(folder.resolve(message.path).toFile());
        }
        else
        {
            folder.resolve(message.path + message.name).toFile().mkdirs();
        }

        if ((message.delete || message.rename != null) && manager instanceof ScriptManager scripts)
        {
            if (ClientScriptSync.isClientScripts(message.type))
            {
                scripts.loadDefinitions();
            }
            else
            {
                /* Drop definitions and source from the deleted/renamed folder. */
                scripts.initiateAllScripts();
            }
        }

        if (ClientScriptSync.isClientScripts(message.type))
        {
            ClientScriptSync.broadcast();
        }

        /* Synchronize names to players */
        List<String> names = new ArrayList<String>(message.type.getManager().getKeys());

        for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(new PacketContentNames(message.type, names), otherPlayer);
        }
    }
}
