package mchorse.mappet.api.scripts.code;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.bossbar.BossBarManager;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.scheduling.ScheduledScriptFork;
import mchorse.mappet.api.scripts.code.scoreboard.ScriptScoreboard;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.code.voicechat.ScriptVoiceChat;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.bossbar.IScriptBossBar;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.scoreboard.IScriptScoreboard;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChat;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.EntitySelectorReader;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;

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
    public IScriptWorld getWorld(String dimensionKey)
    {
        if (dimensionKey == null || dimensionKey.isEmpty())
        {
            return null;
        }

        Identifier id = Identifier.tryParse(dimensionKey);

        if (id == null)
        {
            return null;
        }

        RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, id);
        ServerWorld world = this.server.getWorld(key);

        return world == null ? null : new ScriptWorld(world);
    }

    @Override
    public List<IScriptWorld> getWorlds()
    {
        List<IScriptWorld> worlds = new ArrayList<IScriptWorld>();

        for (ServerWorld world : this.server.getWorlds())
        {
            worlds.add(new ScriptWorld(world));
        }

        return worlds;
    }

    @Override
    public int executeCommand(String command)
    {
        if (command == null)
        {
            return 0;
        }

        return this.server.getCommandManager().executeWithPrefix(this.server.getCommandSource(), stripSlash(command));
    }

    @Override
    public int executeCommand(IScriptWorld world, double x, double y, double z, String command)
    {
        if (command == null)
        {
            return 0;
        }

        ServerCommandSource source = this.server.getCommandSource();

        if (world != null && world.getMinecraftWorld() instanceof ServerWorld serverWorld)
        {
            source = source.withWorld(serverWorld).withPosition(new Vec3d(x, y, z));
        }

        return this.server.getCommandManager().executeWithPrefix(source, stripSlash(command));
    }

    private static String stripSlash(String command)
    {
        return command.startsWith("/") ? command.substring(1) : command;
    }

    @Override
    public boolean isOp(String username)
    {
        if (username == null || username.isEmpty())
        {
            return false;
        }

        ServerPlayerEntity online = this.server.getPlayerManager().getPlayer(username);

        if (online != null)
        {
            return this.server.getPlayerManager().isOperator(online.getGameProfile());
        }

        GameProfile profile = this.findProfile(username);

        if (profile != null)
        {
            return this.server.getPlayerManager().isOperator(profile);
        }

        for (String name : this.server.getPlayerManager().getOpList().getNames())
        {
            if (name.equalsIgnoreCase(username))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean setOp(String username, boolean op)
    {
        if (username == null || username.isEmpty())
        {
            return false;
        }

        ServerPlayerEntity online = this.server.getPlayerManager().getPlayer(username);
        GameProfile profile = online != null ? online.getGameProfile() : this.findProfile(username);

        if (profile == null)
        {
            return false;
        }

        if (op)
        {
            this.server.getPlayerManager().addToOperators(profile);
        }
        else
        {
            this.server.getPlayerManager().removeFromOperators(profile);
        }

        return true;
    }

    private GameProfile findProfile(String username)
    {
        if (username == null || username.isEmpty())
        {
            return null;
        }

        try
        {
            return this.server.getUserCache().findByName(username).orElse(null);
        }
        catch (RuntimeException e)
        {
            return null;
        }
    }

    @Override
    public IScriptPlayer getPlayerByUuid(String uuid)
    {
        if (uuid == null || uuid.isEmpty())
        {
            return null;
        }

        try
        {
            ServerPlayerEntity player = this.server.getPlayerManager().getPlayer(UUID.fromString(uuid));

            return player == null ? null : new ScriptPlayer(player);
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }

    @Override
    public int getPlayerCount()
    {
        return this.server.getCurrentPlayerCount();
    }

    @Override
    public int getMaxPlayers()
    {
        return this.server.getMaxPlayerCount();
    }

    @Override
    public boolean saveAll()
    {
        return this.server.saveAll(false, true, true);
    }

    @Override
    public void setDifficulty(String difficulty)
    {
        if (difficulty == null)
        {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }

        Difficulty parsed = Difficulty.byName(difficulty.trim().toLowerCase(Locale.ROOT));

        if (parsed == null)
        {
            throw new IllegalArgumentException("Unknown difficulty: " + difficulty);
        }

        this.server.setDifficulty(parsed, true);
    }

    @Override
    public void setDifficultyLocked(boolean locked)
    {
        this.server.setDifficultyLocked(locked);
    }

    @Override
    public boolean isHardcore()
    {
        return this.server.getSaveProperties().isHardcore();
    }

    @Override
    public boolean isDifficultyLocked()
    {
        return this.server.getSaveProperties().isDifficultyLocked();
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks)
    {
        this.scheduleScript(script, function, delayTicks, new Object[0]);
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks, Object... args)
    {
        if (CommonProxy.eventHandler != null)
        {
            CommonProxy.eventHandler.addExecutable(new ScheduledScriptFork(new DataContext(this.server), script, function, delayTicks, args));
        }
    }

    @Override
    public IScriptBossBar getBossBar(String id)
    {
        return id == null ? null : BossBarManager.getOrCreate(this.server, id);
    }

    @Override
    public boolean removeBossBar(String id)
    {
        return BossBarManager.remove(this.server, id);
    }

    @Override
    public List<String> getBossBarIds()
    {
        return BossBarManager.getIds(this.server);
    }

    @Override
    public IScriptScoreboard getScoreboard()
    {
        return new ScriptScoreboard(this.server);
    }

    @Override
    public List<IScriptEntity> getEntities(String targetSelector)
    {
        return this.getEntities(targetSelector, this.server.getCommandSource());
    }

    private List<IScriptEntity> getEntities(String targetSelector, ServerCommandSource source)
    {
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        if (targetSelector == null)
        {
            return entities;
        }

        try
        {
            EntitySelector selector = new EntitySelectorReader(new StringReader(targetSelector), true).read();

            for (Entity entity : selector.getEntities(source))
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
        try
        {
            return ScriptEntity.create(this.findEntity(UUID.fromString(uuid)));
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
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

    private final mchorse.mappet.api.scripts.code.content.ScriptCommandManager customCommands =
        new mchorse.mappet.api.scripts.code.content.ScriptCommandManager();
    private final mchorse.mappet.api.scripts.code.content.ScriptRecipeManager customRecipes =
        new mchorse.mappet.api.scripts.code.content.ScriptRecipeManager();
    private final mchorse.mappet.api.scripts.code.content.ScriptDataSlots dataSlots =
        new mchorse.mappet.api.scripts.code.content.ScriptDataSlots();

    @Override
    public List<mchorse.mappet.api.scripts.user.content.IScriptCustomCommand> getCustomCommands()
    {
        return this.customCommands.getAll();
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand getCustomCommand(String label)
    {
        return this.customCommands.get(label);
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptCustomCommand createCustomCommand(String name)
    {
        return this.customCommands.create(name);
    }

    @Override
    public boolean removeCustomCommand(String name)
    {
        return this.customCommands.remove(name);
    }

    @Override
    public void applyCustomCommands()
    {
        this.customCommands.apply();
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptCommandManager getCommands()
    {
        return this.customCommands;
    }

    @Override
    public void reloadCustomContent()
    {
        new ScriptFactory().reloadCustomContent();
    }

    @Override
    public void reloadCustomBlocks()
    {
        new ScriptFactory().reloadCustomBlocks();
    }

    @Override
    public void reloadCustomItems()
    {
        new ScriptFactory().reloadCustomItems();
    }

    @Override
    public List<String> getRecipeIds()
    {
        return this.customRecipes.getIds();
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe getRecipe(String id)
    {
        return this.customRecipes.get(id);
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptRecipe createRecipe(String id)
    {
        return this.customRecipes.create(id);
    }

    @Override
    public boolean removeRecipe(String id)
    {
        return this.customRecipes.remove(id);
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptRecipeManager getRecipes()
    {
        return this.customRecipes;
    }

    @Override
    public boolean saveDataSlot(String id, IScriptPlayer player)
    {
        return this.dataSlots.save(id, player);
    }

    @Override
    public boolean loadDataSlot(String id, IScriptPlayer player, boolean global)
    {
        return this.dataSlots.load(id, player, global);
    }

    @Override
    public boolean hasDataSlot(String id)
    {
        return this.dataSlots.has(id);
    }

    @Override
    public List<String> getDataSlotIds()
    {
        return this.dataSlots.getIds();
    }

    @Override
    public boolean deleteDataSlot(String id)
    {
        return this.dataSlots.delete(id);
    }

    @Override
    public mchorse.mappet.api.scripts.user.content.IScriptDataSlots getDataSlots()
    {
        return this.dataSlots;
    }
}
