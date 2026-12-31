package mchorse.mappet.api.scripts.code;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.code.voicechat.ScriptVoiceChat;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChat;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.EntitySelectorReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.world.World;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ScriptServer implements IScriptServer
{
    private MinecraftServer server;

    private IMappetStates states;

    public ScriptServer(MinecraftServer server)
    {
        this.server = server;
    }

    @Override
    public MinecraftServer getMinecraftServer()
    {
        return this.server;
    }

    @Override
    public IScriptWorld getWorld(int dimension)
    {
        return new ScriptWorld(this.server.getWorld(dimension == -1 ? World.NETHER : dimension == 1 ? World.END : World.OVERWORLD));
    }

    @Override
    public List<IScriptEntity> getEntities(String targetSelector)
    {
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        try
        {
            EntitySelector selector = new EntitySelectorReader(new StringReader(targetSelector), true).read();
            for (Entity entity : selector.getEntities(this.server.getCommandSource()))
            {
                entities.add(ScriptEntity.create(entity));
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to parse entity selector '{}': {}", targetSelector, e.getMessage());
        }

        return entities;
    }

    @Override
    public IScriptEntity getEntity(String uuid)
    {
        return ScriptEntity.create(this.findEntity(UUID.fromString(uuid)));
    }

    @Override
    public List<IScriptPlayer> getAllPlayers()
    {
        List<IScriptPlayer> entities = new ArrayList<IScriptPlayer>();

        for (ServerPlayerEntity player : this.server.getPlayerManager().getPlayerList())
        {
            entities.add(new ScriptPlayer(player));
        }

        return entities;
    }

    @Override
    public IScriptPlayer getPlayer(String username)
    {
        ServerPlayerEntity player = this.server.getPlayerManager().getPlayer(username);

        if (player != null)
        {
            return new ScriptPlayer(player);
        }

        return null;
    }

    @Override
    public void sendToAllClients(Object data)
    {
        for (IScriptPlayer player : this.getAllPlayers())
        {
            player.sendToClient(data);
        }
    }

    @Override
    public void sendToAllClients(String channel, Object data)
    {
        for (IScriptPlayer player : this.getAllPlayers())
        {
            player.sendToClient(channel, data);
        }
    }

    @Override
    public boolean isSinglePlayer()
    {
        return this.server.isSingleplayer();
    }

    @Override
    public boolean isDedicatedServer()
    {
        return this.server.isDedicated();
    }

    @Override
    public List<String> getOppedPlayerNames()
    {
        List<String> names = new ArrayList<String>();

        for (String name : this.server.getPlayerManager().getOpList().getNames())
        {
            names.add(name);
        }

        return names;
    }

    @Override
    public String getDifficulty()
    {
        return this.server.getSaveProperties().getDifficulty().getName();
    }

    @Override
    public void stopServer()
    {
        this.server.stop(false);
    }

    @Override
    public boolean isServerInOnlineMode()
    {
        return this.server.isOnlineMode();
    }

    @Override
    public IScriptTrigger getGlobalTrigger(String type)
    {
        Trigger trigger = Mappet.settings == null ? null : Mappet.settings.registered.get(type);

        return trigger == null ? null : new ScriptTrigger(trigger);
    }

    @Override
    public List<String> getRegisteredDimensions()
    {
        List<String> dimensions = new ArrayList<String>();

        for (net.minecraft.server.world.ServerWorld world : this.server.getWorlds())
        {
            dimensions.add(world.getRegistryKey().getValue().toString());
        }

        return dimensions;
    }

    @Override
    public IMappetStates getStates()
    {
        if (this.states == null)
        {
            this.states = new MappetStates(Mappet.states);
        }

        return this.states;
    }

    @Override
    public boolean entityExists(String uuid) throws IllegalArgumentException
    {
        try
        {
            UUID parsedUuid = UUID.fromString(uuid);

            return this.findEntity(parsedUuid) != null;
        }
        catch (IllegalArgumentException ex)
        {
            throw new IllegalArgumentException("Invalid UUID string: " + uuid, ex);
        }
    }

    @Override
    public IScriptVoiceChat getVoiceChat()
    {
        return VoicechatCompat.isModLoaded() ? new ScriptVoiceChat() : null;
    }

    private Entity findEntity(UUID uuid)
    {
        for (net.minecraft.server.world.ServerWorld world : this.server.getWorlds())
        {
            Entity entity = world.getEntity(uuid);
            if (entity != null) return entity;
        }
        return null;
    }

    @Override
    public void executeScript(String scriptName)
    {
        executeScript(scriptName, "main");
    }

    @Override
    public void executeScript(String scriptName, String function)
    {
        DataContext context = new DataContext(server);
        try
        {
            Mappet.scripts.execute(scriptName, function, context);
        }
        catch (ScriptException e)
        {
            String fileName = e.getFileName() == null ? scriptName : e.getFileName();

            e.printStackTrace();
            throw new RuntimeException("Script Error: " + fileName + " - Line: " + e.getLineNumber() + " - Column: " + e.getColumnNumber() + " - Message: " + e.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException("Script Empty: " + scriptName + " - Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void executeScript(String scriptName, String function, Object... args)
    {
        DataContext context = new DataContext(server);

        try
        {
            Mappet.scripts.execute(scriptName, function, context, args);
        }
        catch (ScriptException e)
        {
            String fileName = e.getFileName() == null ? scriptName : e.getFileName();
            e.printStackTrace();
            throw new RuntimeException("Script Error: " + fileName + " - Line: " + e.getLineNumber() + " - Column: " + e.getColumnNumber() + " - Message: " + e.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException("Script Empty: " + scriptName + " - Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
        }
    }
}
