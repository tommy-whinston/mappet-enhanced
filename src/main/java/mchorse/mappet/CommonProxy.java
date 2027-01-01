package mchorse.mappet;

import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;
import mchorse.mappet.api.ui.components.UIAvatarComponent;
import mchorse.mappet.api.ui.components.UIBadgeComponent;
import mchorse.mappet.api.ui.components.UIAlertComponent;
import mchorse.mappet.api.ui.components.UIBarChartComponent;
import mchorse.mappet.api.ui.components.UIBreadcrumbComponent;
import mchorse.mappet.api.ui.components.UIButtonComponent;
import mchorse.mappet.api.ui.components.UICircularProgressComponent;
import mchorse.mappet.api.ui.components.UIClickComponent;
import mchorse.mappet.api.ui.components.UICodeBlockComponent;
import mchorse.mappet.api.ui.components.UICollapseComponent;
import mchorse.mappet.api.ui.components.UIColorComponent;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UICycleComponent;
import mchorse.mappet.api.ui.components.UIDropdownComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UIIconButtonComponent;
import mchorse.mappet.api.ui.components.UIInfoCardComponent;
import mchorse.mappet.api.ui.components.UIItemGridComponent;
import mchorse.mappet.api.ui.components.UIKnobComponent;
import mchorse.mappet.api.ui.components.UILabelComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UILineChartComponent;
import mchorse.mappet.api.ui.components.UIMarqueeComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIMultiSelectComponent;
import mchorse.mappet.api.ui.components.UIPaginationComponent;
import mchorse.mappet.api.ui.components.UIPaletteComponent;
import mchorse.mappet.api.ui.components.UIPanelComponent;
import mchorse.mappet.api.ui.components.UIProgressStepsComponent;
import mchorse.mappet.api.ui.components.UIRadioGroupComponent;
import mchorse.mappet.api.ui.components.UIRangeComponent;
import mchorse.mappet.api.ui.components.UISearchListComponent;
import mchorse.mappet.api.ui.components.UISegmentedComponent;
import mchorse.mappet.api.ui.components.UISeparatorComponent;
import mchorse.mappet.api.ui.components.UISpinnerComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UIStarRatingComponent;
import mchorse.mappet.api.ui.components.UIStatusDotComponent;
import mchorse.mappet.api.ui.components.UIStepperComponent;
import mchorse.mappet.api.ui.components.UIStringListComponent;
import mchorse.mappet.api.ui.components.UISwitchComponent;
import mchorse.mappet.api.ui.components.UITableComponent;
import mchorse.mappet.api.ui.components.UITabsComponent;
import mchorse.mappet.api.ui.components.UITextComponent;
import mchorse.mappet.api.ui.components.UITextareaComponent;
import mchorse.mappet.api.ui.components.UITextboxComponent;
import mchorse.mappet.api.ui.components.UITextureComponent;
import mchorse.mappet.api.ui.components.UITimelineComponent;
import mchorse.mappet.api.ui.components.UIToggleComponent;
import mchorse.mappet.api.ui.components.UITrackpadComponent;
import mchorse.mappet.api.utils.factory.IFactory;
import mchorse.mappet.api.utils.factory.MapFactory;
import mchorse.mappet.events.RegisterConditionBlockEvent;
import mchorse.mappet.events.RegisterTriggerBlockEvent;
import mchorse.mappet.events.RegisterUIComponentEvent;
import mchorse.mappet.events.ScriptedItemEventHandler;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.ClientSettingsSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.HUDSceneSync;
import mchorse.mappet.network.common.PacketHandshake;
import mchorse.mappet.compat.events.FabricEventBridge;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.utils.Colors;
import mchorse.mappet.utils.ScriptUtils;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;

/**
 * Common proxy
 */
public class CommonProxy
{
    private static IFactory<AbstractConditionBlock> conditionBlocks;
    private static IFactory<AbstractTriggerBlock> triggerBlocks;
    private static IFactory<UIComponent> uiComponents;

    public static IFactory<AbstractConditionBlock> getConditionBlocks()
    {
        return conditionBlocks;
    }

    public static IFactory<AbstractTriggerBlock> getTriggerBlocks()
    {
        return triggerBlocks;
    }

    public static IFactory<UIComponent> getUiComponents()
    {
        return uiComponents;
    }

    /**
     * Client folder where saved selectors and animations are getting
     * stored.
     */
    public static File configFolder;

    public static EventHandler eventHandler;
    public static ScriptedItemEventHandler scriptedItemEventHandler;

    public void preInit()
    {
        /* Setup config folder path */
        String path = FabricLoader.getInstance().getConfigDir().toFile().getAbsolutePath();

        configFolder = new File(path, Mappet.MOD_ID);
        configFolder.mkdir();

        Dispatcher.register();

        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, synchronizer) ->
        {
            try
            {
                ClientScriptSync.sendLogin(sender);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to send Mappet client scripts during login", e);
            }

            try
            {
                HUDSceneSync.sendLogin(sender);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to send Mappet HUD scenes during login", e);
            }
        });

        ServerLoginNetworking.registerGlobalReceiver(ClientScriptSync.LOGIN_CHANNEL, (server, handler, understood, buf, synchronizer, responseSender) ->
        {
            /* The client acknowledges each query; the payload is empty. */
        });

        ServerLoginNetworking.registerGlobalReceiver(HUDSceneSync.LOGIN_CHANNEL, (server, handler, understood, buf, synchronizer, responseSender) ->
        {
            /* The client acknowledges each query; the payload is empty. */
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
        {
            try
            {
                Dispatcher.sendTo(new PacketHandshake(Dispatcher.PROTOCOL_VERSION, Mappet.VERSION, -1L, VoicechatCompat.isModLoaded()), handler.player);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to send Mappet handshake to {}", handler.player.getName().getString(), e);
            }

            try
            {
                ClientSettingsSync.sendTo(handler.player);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to sync client settings to {}", handler.player.getName().getString(), e);
            }

            try
            {
                /* Login sync is the primary path; this also covers clients
                 * that missed the login payload. */
                HUDSceneSync.sendAll(handler.player);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to sync HUD scenes to {}", handler.player.getName().getString(), e);
            }

            /* Client scripts are sent during the login phase, so they can be
             * compiled while the world is loading. If the client missed them,
             * its handshake asks for a full snapshot. */
        });

        eventHandler = new EventHandler();
        scriptedItemEventHandler = new ScriptedItemEventHandler();
        Mappet.EVENT_BUS.register(eventHandler);
        FabricEventBridge.register();
    }

    public void init()
    {
        ScriptUtils.initiateScriptEngine();
    }


    public void postInit()
    {
        /* Register condition blocks */
        MapFactory<AbstractConditionBlock> conditions = new MapFactory<AbstractConditionBlock>()
                .register("state", StateConditionBlock.class, Colors.STATE)
                .register("faction", FactionConditionBlock.class, Colors.FACTION)
                .register("permission", mchorse.mappet.api.conditions.blocks.PermissionConditionBlock.class, Colors.ENTITY)
                .register("item", ItemConditionBlock.class, Colors.CRAFTING)
                .register("world_time", WorldTimeConditionBlock.class, Colors.TIME)
                .register("entity", EntityConditionBlock.class, Colors.ENTITY)
                .register("condition", ConditionConditionBlock.class, Colors.CONDITION)
                .register("morph", MorphConditionBlock.class, Colors.MORPH)
                .register("expression", ExpressionConditionBlock.class, Colors.CANCEL);

        conditionBlocks = conditions;
        Mappet.EVENT_BUS.post(new RegisterConditionBlockEvent(conditions));

        /* Register trigger blocks */
        MapFactory<AbstractTriggerBlock> triggers = new MapFactory<AbstractTriggerBlock>()
                .register("command", CommandTriggerBlock.class, Colors.COMMAND)
                .register("sound", SoundTriggerBlock.class, Colors.REPLY)
                .register("script", ScriptTriggerBlock.class, Colors.ENTITY)
                .register("client_script", ClientScriptTriggerBlock.class, Colors.ENTITY)
                .register("item", ItemTriggerBlock.class, Colors.CRAFTING)
                .register("state", StateTriggerBlock.class, Colors.STATE)
                .register("morph", MorphTriggerBlock.class, Colors.MORPH);

        triggerBlocks = triggers;
        Mappet.EVENT_BUS.post(new RegisterTriggerBlockEvent(triggers));

        /* Register UI components */
        MapFactory<UIComponent> ui = new MapFactory<UIComponent>()
                .register("graphics", UIGraphicsComponent.class, 0xffffff)
                .register("button", UIButtonComponent.class, 0xffffff)
                .register("icon", UIIconButtonComponent.class, 0xffffff)
                .register("label", UILabelComponent.class, 0xffffff)
                .register("badge", UIBadgeComponent.class, 0xffffff)
                .register("alert", UIAlertComponent.class, 0xffffff)
                .register("segmented", UISegmentedComponent.class, 0xffffff)
                .register("pagination", UIPaginationComponent.class, 0xffffff)
                .register("text", UITextComponent.class, 0xffffff)
                .register("textbox", UITextboxComponent.class, 0xffffff)
                .register("textarea", UITextareaComponent.class, 0xffffff)
                .register("toggle", UIToggleComponent.class, 0xffffff)
                .register("trackpad", UITrackpadComponent.class, 0xffffff)
                .register("strings", UIStringListComponent.class, 0xffffff)
                .register("item", UIStackComponent.class, 0xffffff)
                .register("layout", UILayoutComponent.class, 0xffffff)
                .register("panel", UIPanelComponent.class, 0xffffff)
                .register("table", UITableComponent.class, 0xffffff)
                .register("infocard", UIInfoCardComponent.class, 0xffffff)
                .register("progresssteps", UIProgressStepsComponent.class, 0xffffff)
                .register("itemgrid", UIItemGridComponent.class, 0xffffff)
                .register("radiogroup", UIRadioGroupComponent.class, 0xffffff)
                .register("stepper", UIStepperComponent.class, 0xffffff)
                .register("linechart", UILineChartComponent.class, 0xffffff)
                .register("morph", UIMorphComponent.class, 0xffffff)
                .register("clickarea", UIClickComponent.class, 0xffffff)
                .register("color", UIColorComponent.class, 0xffffff)
                .register("cycle", UICycleComponent.class, 0xffffff)
                .register("collapse", UICollapseComponent.class, 0xffffff)
                .register("separator", UISeparatorComponent.class, 0xffffff)
                .register("searchlist", UISearchListComponent.class, 0xffffff)
                .register("texture", UITextureComponent.class, 0xffffff)
                .register("range", UIRangeComponent.class, 0xffffff)
                .register("dropdown", UIDropdownComponent.class, 0xffffff)
                .register("multilist", UIMultiSelectComponent.class, 0xffffff)
                .register("tabs", UITabsComponent.class, 0xffffff)
                .register("barchart", UIBarChartComponent.class, 0xffffff)
                .register("switch", UISwitchComponent.class, 0xffffff)
                .register("statusdot", UIStatusDotComponent.class, 0xffffff)
                .register("spinner", UISpinnerComponent.class, 0xffffff)
                .register("palette", UIPaletteComponent.class, 0xffffff)
                .register("starrating", UIStarRatingComponent.class, 0xffffff)
                .register("knob", UIKnobComponent.class, 0xffffff)
                .register("circularprogress", UICircularProgressComponent.class, 0xffffff)
                .register("avatar", UIAvatarComponent.class, 0xffffff)
                .register("breadcrumb", UIBreadcrumbComponent.class, 0xffffff)
                .register("codeblock", UICodeBlockComponent.class, 0xffffff)
                .register("marquee", UIMarqueeComponent.class, 0xffffff)
                .register("timeline", UITimelineComponent.class, 0xffffff);

        uiComponents = ui;
        Mappet.EVENT_BUS.post(new RegisterUIComponentEvent(ui));
    }

    /** Common config folder: config/mappet's parent is the game's config directory. */
    public static File configRootFolder()
    {
        File config = configFolder;

        if (config == null)
        {
            return null;
        }

        File parent = config.getParentFile();
        return parent == null ? config : parent;
    }

    /**
     * Resolves a config model file on either side. Models prefixed with
     * {@code blockbuster/} or {@code chameleon/} live in those mods' config
     * model folders; other paths are relative to config/mappet/models, then
     * the legacy blocks/ or items/ subfolders.
     */
    public static File resolveModelFile(String model, boolean forItem)
    {
        if (model == null || model.trim().isEmpty() || configFolder == null)
        {
            return null;
        }

        String path = model.trim().replace('\\', '/');

        if (path.startsWith("/") || path.contains(".."))
        {
            return null;
        }

        File config = configFolder;
        File configRoot = configRootFolder();
        File root;
        boolean external = false;

        if (path.startsWith("blockbuster/"))
        {
            root = new File(new File(configRoot, "blockbuster"), "models");
            path = path.substring("blockbuster/".length());
            external = true;
        }
        else if (path.startsWith("chameleon/"))
        {
            root = new File(new File(configRoot, "chameleon"), "models");
            path = path.substring("chameleon/".length());
            external = true;
        }
        else
        {
            root = new File(config, "models");
        }

        if (path.isEmpty())
        {
            return null;
        }

        if (!hasFileExtension(path))
        {
            path += ".json";
        }

        File file = safeChildFile(root, path);

        if (file != null && file.isFile())
        {
            return file;
        }

        if (external)
        {
            return null;
        }

        File first = new File(root, forItem ? "items" : "blocks");
        File second = new File(root, forItem ? "blocks" : "items");

        file = safeChildFile(first, path);

        if (file != null && file.isFile())
        {
            return file;
        }

        file = safeChildFile(second, path);

        return file != null && file.isFile() ? file : null;
    }

    private static boolean hasFileExtension(String path)
    {
        int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.indexOf('.', slash + 1) >= 0;
    }

    private static File safeChildFile(File root, String path)
    {
        if (root == null || path == null || path.isEmpty() || path.contains(".."))
        {
            return null;
        }

        try
        {
            File file = new File(root, path);
            String rootPath = root.getCanonicalPath();
            String filePath = file.getCanonicalPath();

            if (!filePath.equals(rootPath) && !filePath.startsWith(rootPath + File.separator))
            {
                return null;
            }

            return file;
        }
        catch (java.io.IOException ignored)
        {
            return null;
        }
    }
}
