package mchorse.mappet.network.server.content;

import mchorse.mappet.api.blocks.CustomBlockSync;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.api.utils.manager.IManager;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.HUDSceneSync;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mappet.utils.CurrentSession;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public class ServerHandlerContentData extends ServerMessageHandler<PacketContentData>
{
    @Override
    public void run(ServerPlayerEntity player, PacketContentData message)
    {
        IManager manager = message.type.getManager();
        boolean isEditing = !Character.get(player).getCurrentSession().isEditing(message.type, message.name);
        boolean exists = manager.exists(message.name);
        boolean renameOrDelete = message.rename != null || message.data == null;
        boolean editingByOther = false;

        if (exists && player.getServer() != null)
        {
            for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList())
            {
                if (otherPlayer != player && Character.get(otherPlayer).getCurrentSession().isEditing(message.type, message.name))
                {
                    editingByOther = true;

                    break;
                }
            }
        }

        if (!OpHelper.isPlayerOp(player) || editingByOther || (isEditing && exists && !renameOrDelete))
        {
            if (renameOrDelete)
            {
                Dispatcher.sendTo(new PacketContentNames(message.type, new ArrayList<String>(manager.getKeys())), player);
            }
            else if (exists)
            {
                Object current = manager.load(message.name);

                if (current instanceof AbstractData data)
                {
                    Dispatcher.sendTo(new PacketContentData(message.type, message.name, data.serializeNBT()).disallow(), player);
                }
            }

            return;
        }

        boolean detached = message.rename != null;

        if (message.rename != null)
        {
            manager.rename(message.name, message.rename);

            if (message.data != null)
            {
                manager.save(message.rename, message.data);
            }
        }
        else if (message.data == null)
        {
            detached = manager.delete(message.name);
        }
        else
        {
            manager.save(message.name, message.data);
        }

        CurrentSession current = Character.get(player).getCurrentSession();

        if (message.rename != null && current.type == message.type && current.id.equals(message.name))
        {
            current.set(message.type, message.rename);

            if (current.activeType == message.type && current.activeId.equals(message.name))
            {
                current.setActive(message.type, message.rename);
            }
        }
        else if (detached && current.type == message.type && current.id.equals(message.name))
        {
            current.reset();
        }

        if (!exists && manager.exists(message.name))
        {
            current.set(message.type, message.name);
            current.setActive(message.type, message.name);
        }

        if (ClientScriptSync.isClientScripts(message.type))
        {
            ClientScriptSync.broadcast();
        }

        if (message.type == ContentType.BLOCKS || message.type == ContentType.PLANTS)
        {
            if (message.data != null && mchorse.mappet.Mappet.customBlocks != null)
            {
                String savedId = message.rename != null ? message.rename : message.name;
                mchorse.mappet.api.blocks.CustomBlockData saved =
                    mchorse.mappet.Mappet.customBlocks.getDefinition(savedId);

                if (saved != null)
                {
                    mchorse.mappet.api.blocks.RuntimeCustomBlocks.ensureRegistered(saved);
                }
            }

            CustomBlockSync.broadcast();
        }
        else if (message.type == ContentType.ITEMS || message.type == ContentType.TOOLS || message.type == ContentType.ARMOR)
        {
            if (message.data != null && mchorse.mappet.Mappet.customItems != null)
            {
                String savedId = message.rename != null ? message.rename : message.name;
                mchorse.mappet.api.items.CustomItemData saved =
                    mchorse.mappet.Mappet.customItems.getDefinition(savedId);

                if (saved != null)
                {
                    mchorse.mappet.api.items.RuntimeCustomItems.ensureAllRegistered(saved);
                }
            }

            CustomBlockSync.broadcast();
        }
        else if (message.type == ContentType.CREATIVE_TABS)
        {
            if (message.data != null && mchorse.mappet.Mappet.creativeTabs != null)
            {
                String savedId = message.rename != null ? message.rename : message.name;
                mchorse.mappet.api.blocks.CreativeTabData saved =
                    mchorse.mappet.Mappet.creativeTabs.getTab(savedId);

                if (saved != null)
                {
                    mchorse.mappet.Mappet.creativeTabs.ensureRegistered(saved);
                }
            }

            CustomBlockSync.broadcast();
        }
        else if (message.type == ContentType.RECIPES)
        {
            mchorse.mappet.api.recipes.CustomRecipes.applyAndSync(player.getServer());
        }

        if (HUDSceneSync.isHuds(message.type))
        {
            if (message.rename != null)
            {
                HUDSceneSync.broadcastRemove(message.name);
                HUDSceneSync.broadcastScene(message.rename);
            }
            else if (message.data == null)
            {
                HUDSceneSync.broadcastRemove(message.name);
            }
            else
            {
                HUDSceneSync.broadcastScene(message.name);
            }
        }

        /* Synchronize names to other players (and to the sender after rename/delete). */
        List<String> names = new ArrayList<String>(manager.getKeys());

        for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList())
        {
            if (otherPlayer == player)
            {
                if (detached)
                {
                    Dispatcher.sendTo(new PacketContentNames(message.type, names), player);
                }

                continue;
            }

            CurrentSession session = Character.get(otherPlayer).getCurrentSession();

            Dispatcher.sendTo(new PacketContentNames(message.type, names), otherPlayer);

            if (detached)
            {
                if (session.type == message.type && session.id.equals(message.name))
                {
                    session.reset();
                }

                Dispatcher.sendTo(new PacketContentData(message.type, message.name, null).disallow(), otherPlayer);
            }
            else if (session.isActive(message.type, message.name))
            {
                Dispatcher.sendTo(message.disallow(), otherPlayer);
            }
        }
    }
}