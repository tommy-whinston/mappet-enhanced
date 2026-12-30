package mchorse.mappet.network.server.content;

import mchorse.mappet.api.blocks.CreativeTabManager;
import mchorse.mappet.api.blocks.CustomBlockManager;
import mchorse.mappet.api.blocks.CustomBlockSync;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.utils.manager.FolderManager;
import mchorse.mappet.api.utils.manager.IManager;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.HUDSceneSync;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentFolder;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mappet.utils.CurrentSession;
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
        IManager<?> manager = message.type.getManager();
        Path folder = manager.getFolder().toPath();
        List<String> affected = new ArrayList<String>();

        if (message.delete || message.rename != null)
        {
            String prefix = message.path + "/";

            for (String key : manager.getKeys())
            {
                if (key.equals(message.path) || key.startsWith(prefix))
                {
                    affected.add(key);
                }
            }

            for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList())
            {
                if (otherPlayer == player)
                {
                    continue;
                }

                CurrentSession session = Character.get(otherPlayer).getCurrentSession();

                if (session.type == message.type && (session.id.equals(message.path) || session.id.startsWith(prefix)))
                {
                    Dispatcher.sendTo(new PacketContentNames(message.type, new ArrayList<String>(manager.getKeys())), player);

                    return;
                }
            }
        }

        String newPath = null;

        if (message.rename != null && !message.path.isEmpty())
        {
            int lastIndex = message.path.lastIndexOf('/');
            newPath = lastIndex == -1 ? "" + message.rename : message.path.substring(0, lastIndex + 1) + message.rename;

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

        if (manager instanceof FolderManager<?> folderManager)
        {
            for (String id : affected)
            {
                folderManager.invalidate(id);
            }

            if (message.rename != null && newPath != null)
            {
                for (String id : affected)
                {
                    folderManager.invalidate(newPath + id.substring(message.path.length()));
                }
            }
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

        if (HUDSceneSync.isHuds(message.type))
        {
            HUDSceneSync.broadcastAll();
        }

        if (manager instanceof CustomBlockManager blocks)
        {
            if (message.rename != null && newPath != null && !message.path.isEmpty())
            {
                blocks.renameTabReferences(message.path, newPath, true);
            }

            blocks.reloadCatalog();
            CustomBlockSync.broadcast();
        }
        else if (manager instanceof CreativeTabManager tabs)
        {
            tabs.reloadCatalog();
            CustomBlockSync.broadcast();
        }
        else if (manager instanceof mchorse.mappet.api.items.CustomItemManager items)
        {
            items.reloadCatalog();
            CustomBlockSync.broadcast();
        }
        else if (manager instanceof mchorse.mappet.api.recipes.CustomRecipeManager recipes)
        {
            recipes.reloadCatalog();
            mchorse.mappet.api.recipes.CustomRecipes.applyAndSync(player.getServer());
        }

        CurrentSession senderSession = Character.get(player).getCurrentSession();

        if (senderSession.type == message.type && affected.contains(senderSession.id))
        {
            if (message.rename != null && newPath != null)
            {
                String newId = newPath + senderSession.id.substring(message.path.length());

                senderSession.set(message.type, newId);

                if (senderSession.activeType == message.type && affected.contains(senderSession.activeId))
                {
                    senderSession.setActive(message.type, newPath + senderSession.activeId.substring(message.path.length()));
                }
            }
            else
            {
                senderSession.reset();
            }
        }

        /* Synchronize names to players */
        List<String> names = new ArrayList<String>(message.type.getManager().getKeys());

        for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList())
        {
            if (otherPlayer == player)
            {
                /* Refresh sender's list too, otherwise deleted folders stay visible. */
                Dispatcher.sendTo(new PacketContentNames(message.type, names), player);

                continue;
            }

            Dispatcher.sendTo(new PacketContentNames(message.type, names), otherPlayer);

            if (!affected.isEmpty())
            {
                CurrentSession session = Character.get(otherPlayer).getCurrentSession();

                if (session.type == message.type && affected.contains(session.id))
                {
                    session.reset();
                }

                for (String id : affected)
                {
                    Dispatcher.sendTo(new PacketContentData(message.type, id, null).disallow(), otherPlayer);
                }
            }
        }
    }
}
