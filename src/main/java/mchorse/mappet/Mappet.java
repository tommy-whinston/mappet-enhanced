package mchorse.mappet;

import mchorse.mappet.api.blocks.CreativeTabManager;
import mchorse.mappet.api.blocks.CustomBlockManager;
import mchorse.mappet.api.blocks.CustomContentMigration;
import mchorse.mappet.api.items.CustomItemManager;
import mchorse.mappet.api.data.DataManager;
import mchorse.mappet.api.expressions.ExpressionManager;
import mchorse.mappet.api.factions.FactionManager;
import mchorse.mappet.api.huds.HUDManager;
import mchorse.mappet.api.ui.UIManager;
import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.npcs.NpcManager;
import mchorse.mappet.api.schematics.SchematicManager;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.mappet.blocks.BlockConditionModel;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.BlockEmitter;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.BlockFacadeBars;
import mchorse.mappet.blocks.BlockFacadeButton;
import mchorse.mappet.blocks.BlockFacadeChain;
import mchorse.mappet.blocks.BlockFacadeDoor;
import mchorse.mappet.blocks.BlockFacadeFence;
import mchorse.mappet.blocks.BlockFacadeFenceGate;
import mchorse.mappet.blocks.BlockFacadePressurePlate;
import mchorse.mappet.blocks.BlockFacadeSlab;
import mchorse.mappet.blocks.BlockFacadeStairs;
import mchorse.mappet.blocks.BlockFacadeTrapdoor;
import mchorse.mappet.blocks.BlockFacadeWall;
import mchorse.mappet.blocks.BlockRegion;
import mchorse.mappet.blocks.BlockTrigger;
import mchorse.mappet.commands.CommandMappet;
import mchorse.mappet.items.BlockItemCustom;

import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.HUDSceneSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesApply;

import mchorse.mappet.compat.events.EventBus;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.tile.TileCustomBlock;
import mchorse.mappet.tile.TileEmitter;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.tile.TileRegion;
import mchorse.mappet.tile.TileTrigger;
import mchorse.mappet.utils.FacadeSyncQueue;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.MappetNpcSelector;
import mchorse.mappet.utils.MorphVisibilityManager;
import mchorse.mappet.utils.ValueSyntaxStyle;
import mchorse.mclib.McLib;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.config.Config;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.events.RegisterConfigEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Locale;
import java.util.logging.Handler;

/** Mappet's Fabric 1.20.1 entry point. */
public final class Mappet implements ModInitializer
{
    public static final String MOD_ID = "mappet";
    public static final String VERSION = FabricLoader.getInstance()
        .getModContainer(MOD_ID)
        .map(container -> container.getMetadata().getVersion().getFriendlyString())
        .orElse("dev");
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Mappet instance;
    public static CommonProxy proxy;
    public static final L10n l10n = new L10n(MOD_ID);
    public static final EventBus EVENT_BUS = new EventBus();
    public static MappetLogger logger;
    public static MappetLogger clientLogger;
    public static MinecraftServer server;

    public static Item npcTool;
    public static Item facadeTool;
    public static BlockEmitter emitterBlock;
    public static BlockFacade facadeBlock;
    public static BlockFacadeSlab facadeSlabBlock;
    public static BlockFacadeStairs facadeStairsBlock;
    public static BlockFacadeFence facadeFenceBlock;
    public static BlockFacadeFenceGate facadeFenceGateBlock;
    public static BlockFacadeWall facadeWallBlock;
    public static BlockFacadeChain facadeChainBlock;
    public static BlockFacadeBars facadeBarsBlock;
    public static BlockFacadeTrapdoor facadeTrapdoorBlock;
    public static BlockFacadePressurePlate facadePressurePlateBlock;
    public static BlockFacadeButton facadeButtonBlock;
    public static BlockFacadeDoor facadeDoorBlock;
    public static BlockTrigger triggerBlock;
    public static BlockRegion regionBlock;
    public static BlockConditionModel conditionModelBlock;
    public static EntityType<EntityNpc> npcEntity;
    public static BlockEntityType<TileEmitter> emitterTile;
    public static BlockEntityType<TileFacade> facadeTile;
    public static BlockEntityType<TileCustomBlock> customBlockTile;
    public static BlockEntityType<TileTrigger> triggerTile;
    public static BlockEntityType<TileRegion> regionTile;
    public static BlockEntityType<TileConditionModel> conditionModelTile;

    public static ServerSettings settings;
    public static ClientSettings clientSettings;
    public static States states;
    public static SchematicManager schematics;
    public static ExpressionManager expressions;
    public static NpcManager npcs;
    public static FactionManager factions;
    public static DataManager data;
    public static ScriptManager scripts;
    public static ScriptManager clientScripts;
    public static HUDManager huds;
    public static UIManager uis;
    public static CustomBlockManager customBlocks;
    public static CustomItemManager customItems;
    public static CreativeTabManager creativeTabs;
    public static mchorse.mappet.api.recipes.CustomRecipeManager customRecipes;

    public static ValueBoolean generalDataCaching;
    public static ValueString idNamespace;
    /** Current sanitized ID namespace; empty keeps legacy mappet:custom/... ids. */
    public static String customNamespace = "";
    /** Registered by MappetClient to refresh baked models after a live namespace change. */
    public static Runnable clientNamespaceRefresh;
    private static String namespaceRawSeen = "";
    private static volatile boolean namespaceRecipesDirty;
    public static ValueBoolean loadCustomSoundsOnLogin;
    public static ValueBoolean npcsPeacefulDamage;
    public static ValueBoolean eventUseServerForCommands;
    public static ValueBoolean enableForgeTriggers;
    public static ValueBoolean updateNotifications;
    public static ValueInt journalButtonX;
    public static ValueInt journalButtonY;
    public static ValueBoolean dashboardSidebarLeft;
    public static ValueSyntaxStyle scriptEditorSyntaxStyle;
    public static ValueBoolean scriptUIDebug;
    public static ValueBoolean scriptDocsNewStructure;

    public static ValueBoolean smoothAnimations;
    public static ValueInt smoothness;

    public static void onConfigRegister(RegisterConfigEvent event)
    {
        ConfigBuilder builder = event.createBuilder(MOD_ID);
        builder.category("general");
        generalDataCaching = builder.getBoolean("data_caching", true);
        enableForgeTriggers = builder.getBoolean("enable_forge_triggers", false);
        loadCustomSoundsOnLogin = builder.getBoolean("load_custom_sounds_on_login", true);
        npcsPeacefulDamage = builder.category("npc").getBoolean("peaceful_damage", true);
        eventUseServerForCommands = builder.category("events").getBoolean("use_server_for_commands", false);
        journalButtonX = builder.category("gui").getInt("journal_button_x", 0, 0, 300);
        journalButtonY = builder.getInt("journal_button_y", 0, 0, 300);
        dashboardSidebarLeft = builder.getBoolean("sidebar_left", false);
        dashboardSidebarLeft.invisible();
        updateNotifications = builder.getBoolean("update_notifications", true);
        builder.getCategory().markClientSide();
        builder.category("script_editor").register(scriptEditorSyntaxStyle = new ValueSyntaxStyle("syntax_style"));
        scriptUIDebug = builder.getBoolean("ui_debug", false);
        scriptDocsNewStructure = builder.getBoolean("docs_new_structure", false);
        builder.getCategory().markClientSide();

        builder.category("smoothness");
        smoothAnimations = builder.getBoolean("smooth_animations", true);
        smoothness = builder.getInt("smoothness", 5, 1, 10);
        builder.getCategory().markClientSide();

        builder.category("content_ids");
        idNamespace = builder.getString("id_namespace", "");
    }

    /**
     * Polls the locally edited config value (not the stale server-synced copy)
     * and applies a changed namespace immediately on the next tick.
     */
    public static synchronized void tickCustomNamespace()
    {
        if (idNamespace == null || isRemoteClientConnection())
        {
            return;
        }

        String raw = rawNamespaceValue();

        if (raw.equals(namespaceRawSeen))
        {
            return;
        }

        namespaceRawSeen = raw;

        String next = sanitizeNamespace(raw);

        if (next.equals(customNamespace))
        {
            return;
        }

        if (mchorse.mappet.api.blocks.CustomContentHelper.applyCustomNamespace(next))
        {
            LOGGER.info("Changed custom content ID namespace to '{}'",
                next.isEmpty() ? "mappet:custom (legacy)" : next);
            namespaceRecipesDirty = true;

            if (clientNamespaceRefresh != null)
            {
                clientNamespaceRefresh.run();
            }
        }
        else
        {
            LOGGER.warn("Could not change custom content ID namespace to '{}'", next);
        }
    }

    /** Live ID remapping must not run while connected to a remote server. */
    private static boolean isRemoteClientConnection()
    {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT)
        {
            return false;
        }

        return MappetClient.isRemoteServerConnection();
    }

    /** Reads the locally edited config value; McLib's get() prefers the stale server copy. */
    private static String rawNamespaceValue()
    {
        if (idNamespace == null)
        {
            return "";
        }

        Object local;

        try
        {
            local = ((mchorse.mappet.mixins.GenericBaseValueAccessor) (Object) idNamespace)
                .mappet$getLocalValue();
        }
        catch (Throwable ignored)
        {
            local = idNamespace.get();
        }

        return local == null ? "" : String.valueOf(local);
    }

    /** Moves the old general.id_namespace value into the new content_ids config section. */
    private static void migrateIdNamespaceConfig()
    {
        mchorse.mclib.config.Config config = mchorse.mclib.McLib.proxy.configs.modules.get(MOD_ID);

        if (config == null || config.file == null || !config.file.isFile())
        {
            return;
        }

        try (java.io.Reader reader = java.nio.file.Files.newBufferedReader(config.file.toPath(),
            java.nio.charset.StandardCharsets.UTF_8))
        {
            com.google.gson.JsonElement parsed = com.google.gson.JsonParser.parseReader(reader);

            if (!parsed.isJsonObject())
            {
                return;
            }

            com.google.gson.JsonObject root = parsed.getAsJsonObject();
            com.google.gson.JsonElement content = root.get("content_ids");

            if (content != null && content.isJsonObject()
                && content.getAsJsonObject().has("id_namespace"))
            {
                return;
            }

            com.google.gson.JsonElement general = root.get("general");

            if (general != null && general.isJsonObject())
            {
                com.google.gson.JsonElement old = general.getAsJsonObject().get("id_namespace");

                if (old != null && old.isJsonPrimitive())
                {
                    String value = old.getAsString();

                    if (value != null && !value.isEmpty())
                    {
                        idNamespace.set(value);
                        config.save();
                    }
                }
            }
        }
        catch (Exception e)
        {
            LOGGER.warn("Failed to migrate id_namespace config", e);
        }
    }

    /** Accepts a namespace like "mymod", "mymod:" or "mymod:block"; empty keeps legacy IDs. */
    public static String sanitizeNamespace(String value)
    {
        if (value == null)
        {
            return "";
        }

        String result = value.trim().toLowerCase(Locale.ROOT);
        int colon = result.indexOf(':');

        if (colon >= 0)
        {
            result = result.substring(0, colon);
        }

        result = result.replaceAll("[^a-z0-9_.-]", "_");

        while (result.startsWith("_"))
        {
            result = result.substring(1);
        }

        while (result.endsWith("_") || result.endsWith(".") || result.endsWith("-"))
        {
            result = result.substring(0, result.length() - 1);
        }

        return result;
    }

    private static void registerConfig()
    {
        RegisterConfigEvent event = new RegisterConfigEvent(FabricLoader.getInstance().getConfigDir().toFile());
        onConfigRegister(event);

        for (Config module : event.modules)
        {
            if (MOD_ID.equals(module.id))
            {
                McLib.proxy.configs.modules.put(module.id, module);
            }
        }

        McLib.proxy.configs.reload();
        migrateIdNamespaceConfig();
    }

    @Override
    public void onInitialize()
    {
        instance = this;
        proxy = new CommonProxy();
        registerConfig();
        namespaceRawSeen = rawNamespaceValue();
        customNamespace = sanitizeNamespace(namespaceRawSeen);

        CommonProxy.configFolder = new File(
            net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().toFile().getAbsolutePath(), MOD_ID);
        CommonProxy.configFolder.mkdirs();
        customBlocks = new CustomBlockManager(new File(CommonProxy.configFolder, "blocks"));
        customItems = new CustomItemManager(new File(CommonProxy.configFolder, "items"));
        creativeTabs = new CreativeTabManager(new File(CommonProxy.configFolder, "creative_tabs"));
        customRecipes = new mchorse.mappet.api.recipes.CustomRecipeManager(new File(CommonProxy.configFolder, "recipes"));

        /* Initialize proxies first: block configs contain triggers and conditions
           which need the trigger/condition factories registered by postInit(). */
        proxy.preInit();
        proxy.init();
        proxy.postInit();
        customBlocks.reloadCatalog();
        customItems.reloadCatalog();
        creativeTabs.reloadCatalog();
        customRecipes.reloadCatalog();
        mchorse.mappet.api.blocks.CustomContentHelper.migrateLegacyCreativeTabMembership();

        RegisterHandler.registerContent();
        MappetNpcSelector.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            new CommandMappet().register(dispatcher);
        });
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) ->
            mchorse.mappet.api.blocks.RuntimeCustomBlocks.relightLooseBlocks(world, chunk));
        ServerLifecycleEvents.SERVER_STARTING.register(CustomContentMigration::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(Mappet::serverStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(Mappet::serverStopped);
        ServerTickEvents.END_SERVER_TICK.register(server ->
        {
            tickCustomNamespace();

            if (namespaceRecipesDirty && Mappet.server != null)
            {
                namespaceRecipesDirty = false;
                mchorse.mappet.api.recipes.CustomRecipes.applyAndSync(Mappet.server);
            }

            FacadeSyncQueue.flush();
            ClientScriptSync.tick();
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((newPlayer, oldPlayer, alive) -> MorphVisibilityManager.onViewerChanged(newPlayer));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> MorphVisibilityManager.onViewerChanged(player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
        {
            ServerPlayerEntity player = handler.player;

            Dispatcher.sendTo(new PacketClientStatesApply(((ClientStatesHolder) player).mappet$getClientStates().serializeNBT()), player);
            mchorse.mappet.api.blocks.CustomBlockSync.sendTo(player);
            MorphVisibilityManager.onViewerChanged(player);
        });
        LOGGER.info("Mappet {} initialized", VERSION);
    }

    private static void serverStarted(MinecraftServer server)
    {
        Mappet.server = server;
        MorphVisibilityManager.load(server);
        MorphVisibilityManager.registerMorphListener();
        File root = server.getSavePath(WorldSavePath.ROOT).resolve(MOD_ID).toFile();
        root.mkdirs();
        closeLogger();
        logger = new MappetLogger(MOD_ID, root);
        settings = new ServerSettings(new File(root, "settings.json")); settings.load();
        mchorse.mappet.api.misc.commands.CustomCommandNodes.sync(server);
        clientSettings = new ClientSettings(new File(root, "client_settings.json")); clientSettings.load();
        states = new States(new File(root, "states.json")); states.load();
        schematics = new SchematicManager(new File(root, "schematics"));
        expressions = new ExpressionManager();
        npcs = new NpcManager(new File(root, "npcs"));
        factions = new FactionManager(new File(root, "factions"));
        data = new DataManager(new File(root, "data"));
        scripts = new ScriptManager(new File(root, "scripts_server"));
        clientScripts = new ScriptManager(new File(root, "scripts_client"), false, false);
        huds = new HUDManager(new File(root, "huds"));
        uis = new UIManager(new File(root, "ui"));

        mchorse.mappet.api.recipes.CustomRecipes.applyAndSync(server);

        ScriptUtils.initiateScriptEngine();
        scripts.initiateAllScripts();
        clientScripts.loadDefinitions();
        if (!settings.serverLoad.isEmpty()) settings.serverLoad.trigger(new DataContext(server));
        EventHandler.getRegisteredEvents();

        for (ServerWorld world : server.getWorlds())
        {
            CommonProxy.eventHandler.onWorldLoad(world);
        }
    }

    private static void serverStopped(MinecraftServer server)
    {
        if (settings != null)
        {
            settings.save();
            states.save();
        }

        if (clientSettings != null)
        {
            clientSettings.save();
        }

        mchorse.mappet.api.misc.commands.CustomCommandNodes.reset();
        settings = null; clientSettings = null; states = null; schematics = null;
        expressions = null; npcs = null; factions = null;
        data = null; scripts = null; clientScripts = null; huds = null; uis = null;
        MorphVisibilityManager.save(server);
        if (CommonProxy.eventHandler != null) CommonProxy.eventHandler.reset();
        FacadeSyncQueue.clear();
        ClientScriptSync.reset();
        HUDSceneSync.reset();
        closeLogger();
        Mappet.server = null;
    }

    private static void closeLogger()
    {
        closeLogger(logger);
        logger = null;
    }

    private static void closeLogger(MappetLogger target)
    {
        if (target == null) return;
        for (Handler handler : target.getHandlers())
        {
            handler.close();
            target.removeHandler(handler);
        }
    }

    public static void closeClientLogger()
    {
        closeLogger(clientLogger);
        clientLogger = null;
    }

    public static void logClientInfo(String message)
    {
        if (clientLogger != null)
        {
            clientLogger.info(message);
        }
    }

    public static void logClientWarn(String message)
    {
        if (clientLogger != null)
        {
            clientLogger.warning(message);
        }
    }

    public static void logClientError(String message)
    {
        if (clientLogger != null)
        {
            clientLogger.error(message);
        }
    }
}
