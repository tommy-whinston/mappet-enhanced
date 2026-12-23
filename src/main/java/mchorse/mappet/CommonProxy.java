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
import mchorse.mappet.api.ui.components.UIButtonComponent;
import mchorse.mappet.api.ui.components.UIClickComponent;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UIIconButtonComponent;
import mchorse.mappet.api.ui.components.UILabelComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UIStringListComponent;
import mchorse.mappet.api.ui.components.UITextComponent;
import mchorse.mappet.api.ui.components.UITextareaComponent;
import mchorse.mappet.api.ui.components.UITextboxComponent;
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

        Mappet.customBlocks = new mchorse.mappet.api.blocks.CustomBlockManager(new File(configFolder, "blocks"));
        Mappet.creativeTabs = new mchorse.mappet.api.blocks.CreativeTabManager(new File(configFolder, "creative_tabs"));
        Mappet.customBlocks.reloadCatalog();
        Mappet.creativeTabs.reloadCatalog();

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
                .register("text", UITextComponent.class, 0xffffff)
                .register("textbox", UITextboxComponent.class, 0xffffff)
                .register("textarea", UITextareaComponent.class, 0xffffff)
                .register("toggle", UIToggleComponent.class, 0xffffff)
                .register("trackpad", UITrackpadComponent.class, 0xffffff)
                .register("strings", UIStringListComponent.class, 0xffffff)
                .register("item", UIStackComponent.class, 0xffffff)
                .register("layout", UILayoutComponent.class, 0xffffff)
                .register("morph", UIMorphComponent.class, 0xffffff)
                .register("clickarea", UIClickComponent.class, 0xffffff);

        uiComponents = ui;
        Mappet.EVENT_BUS.post(new RegisterUIComponentEvent(ui));
    }
}
