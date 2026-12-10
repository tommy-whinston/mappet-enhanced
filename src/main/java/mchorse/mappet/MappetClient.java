package mchorse.mappet;

import mchorse.mappet.api.expressions.ExpressionManager;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.mappet.client.gui.scripts.highlights.Highlighters;
import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.client.scripts.ClientScriptPreloader;
import mchorse.mappet.client.scripts.ClientScriptSources;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.client.gui.scripts.themes.Themes;
import mchorse.mappet.client.renders.entity.RenderNpc;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.ClientEventBridge;
import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.client.MappetUpdateChecker;
import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.HUDSceneSync;
import mchorse.mappet.network.common.huds.PacketHUDLibrary;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.PacketHandshake;
import mchorse.mclib.network.ClientDispatcherHooks;
import mchorse.mclib.McLib;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.client.renders.tile.TileConditionModelRenderer;
import mchorse.mappet.client.renders.tile.TileRegionRenderer;
import mchorse.mappet.client.renders.tile.TileTriggerRenderer;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.tile.FacadeFallbackRenderer;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mappet.utils.ValueButtons;
import mchorse.mappet.utils.ValueSyntaxStyle;
import mchorse.mappet.utils.MPEIcons;
import mchorse.mappet.utils.MPIcons;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.resource.language.I18n;
import java.util.Arrays;
import mchorse.mappet.client.SoundPack;
import mchorse.mappet.mixins.ResourcePackManagerAccessor;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.text.Text;

import java.io.File;
import java.util.concurrent.CompletableFuture;

public class MappetClient implements ClientModInitializer
{
    private static boolean handshakePending;

    @Override
    public void onInitializeClient()
    {
        File configFolder = CommonProxy.configFolder != null ? CommonProxy.configFolder : new File("config", Mappet.MOD_ID);

        if (Mappet.expressions == null)
        {
            Mappet.expressions = new ExpressionManager();
        }

        Mappet.clientLogger = new MappetLogger("mappet-client", new File(configFolder, "client"));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Mappet.closeClientLogger());

        ClientDispatcherHooks.install();
        ClientDispatcherHooks.registerClientReceivers(Dispatcher.DISPATCHER);
        ModelLoadingPlugin.register(context ->
        {
            mchorse.mappet.client.renders.block.FacadeBakedModel.clearSpriteCache();
            context.modifyModelAfterBake().register((model, modelContext) ->
                (modelContext.id().equals(new net.minecraft.util.Identifier(Mappet.MOD_ID, "block/facade"))
                    || modelContext.id().equals(new net.minecraft.util.Identifier(Mappet.MOD_ID, "item/facade"))
                    || (modelContext.id() instanceof net.minecraft.client.util.ModelIdentifier modelId
                        && modelId.getNamespace().equals(Mappet.MOD_ID) && modelId.getPath().equals("facade")
                        && modelId.getVariant().equals("inventory")))
                    ? new mchorse.mappet.client.renders.block.FacadeBakedModel(model)
                    : model);
        });
        EntityRendererRegistry.register(Mappet.npcEntity, RenderNpc::new);
        BlockEntityRendererRegistry.register(Mappet.conditionModelTile, context -> new TileConditionModelRenderer());
        BlockEntityRendererRegistry.register(Mappet.regionTile, context -> new TileRegionRenderer());
        BlockEntityRendererRegistry.register(Mappet.triggerTile, context -> new TileTriggerRenderer());

        /*
         * Sodium replaces terrain rendering and only understands FabricBakedModel
         * through Indium. Without Indium, the facade would keep its plain purple
         * fallback skin, so use a block entity renderer that paints the applied
         * materials and stop the chunk model from emitting its default quads.
         */
        boolean sodium = FabricLoader.getInstance().isModLoaded("sodium")
            || FabricLoader.getInstance().isModLoaded("embeddium");
        boolean indium = FabricLoader.getInstance().isModLoaded("indium");
        boolean facadeFallback = sodium && !indium;

        FacadeBakedModel.setFallbackRendererActive(facadeFallback);

        if (facadeFallback)
        {
            BlockEntityRendererRegistry.register(Mappet.facadeTile, context -> new FacadeFallbackRenderer());
            Mappet.LOGGER.info("Sodium without Indium detected: using facade block entity renderer fallback");
        }
        mchorse.mclib.config.Config mappetConfig = McLib.proxy.configs.modules.get(Mappet.MOD_ID);
        if (mappetConfig != null)
        {
            mchorse.mclib.config.values.Value general = mappetConfig.values.get("general");
            if (general != null && general.getSubValue("buttons") == null)
            {
                ValueButtons buttons = new ValueButtons("buttons");
                buttons.clientSide();
                buttons.setConfig(mappetConfig);
                general.addSubValue(buttons);
            }
        }
        ConfigGuiProviders.register(ValueButtons.class, (mc, config, value) -> Arrays.asList(
            Elements.column(mc, 5,
                new mchorse.mappet.client.gui.utils.text.GuiText(mc).text(IKey.lang("mappet.translation.credit")),
                Elements.row(mc, 5,
                    new GuiButtonElement(mc, IKey.lang("mappet.translation.wiki"), b -> GuiUtils.openWebLink(I18n.translate("mappet.translation.wiki_url"))),
                    new GuiButtonElement(mc, IKey.lang("mappet.translation.community"), b -> GuiUtils.openWebLink(I18n.translate("mappet.translation.community_url")))
                ),
                new GuiButtonElement(mc, IKey.lang("mappet.translation.sounds"), b -> GuiUtils.openWebLink(ClientProxy.sounds.toURI()))
            ).marginTop(6)
        ));
        ConfigGuiProviders.register(ValueSyntaxStyle.class, (mc, config, value) -> Arrays.asList(
            new GuiButtonElement(mc, IKey.lang("mappet.gui.syntax_theme.edit"), b ->
                mchorse.mappet.client.gui.utils.overlays.GuiOverlay.addOverlay(
                    mchorse.mclib.client.gui.framework.GuiBase.getCurrent(),
                    new mchorse.mappet.client.gui.scripts.themes.GuiThemeEditorOverlayPanel(mc), 0.6F, 0.95F
                )
            ).tooltip(IKey.lang(value.getCommentKey()))
        ));
        RenderingHandler.register();
        KeyboardHandler.register();
        ClientEventBridge.register();
        MappetUpdateChecker.check();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ClientScriptManager.get().pushStates());

        ClientLoginConnectionEvents.INIT.register((handler, client) ->
        {
            /* Start every connection from a clean slate, even if a previous
             * login failed before the play-phase disconnect was fired. */
            ClientScriptPreloader.reset();
            ClientScriptManager.get().resetForConnect();
            ClientHUDLibrary.reset();
            KeyboardHandler.resetClientHotkeys();
        });

        ClientLoginNetworking.registerGlobalReceiver(ClientScriptSync.LOGIN_CHANNEL, (client, handler, buf, listenerAdder) ->
        {
            try
            {
                ClientScriptPreloader.receive(buf);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to read preloaded Mappet client scripts", e);
            }

            return CompletableFuture.completedFuture(PacketByteBufs.empty());
        });

        ClientLoginNetworking.registerGlobalReceiver(HUDSceneSync.LOGIN_CHANNEL, (client, handler, buf, listenerAdder) ->
        {
            try
            {
                PacketHUDLibrary packet = new PacketHUDLibrary();

                packet.fromBytes(buf);
                ClientHUDLibrary.receiveChunk(packet);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to read Mappet HUD scenes", e);
            }

            return CompletableFuture.completedFuture(PacketByteBufs.empty());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
        {
            resetServerBoundClientState();
            ClientTriggerManager.get().markJoin();
            MappetUpdateChecker.onJoin();
            handshakePending = true;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
        {
            resetServerBoundClientState();
            ClientTriggerManager.get().leave();
            ClientScriptManager.get().reset();
            ClientScriptPreloader.reset();
            ClientHUDLibrary.reset();
            ClientScriptSources.clear();
            KeyboardHandler.resetClientHotkeys();
            handshakePending = false;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            ClientScriptPreloader.tick();
            ClientScriptManager.get().tickStates();
            ClientScriptManager.get().tickCompile();
            ClientTriggerManager.get().tick(client);
            ClientTriggerManager.get().run("client_tick", null);
        });
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
        {
            if (ClientTriggerManager.get().isChatSuppressed())
            {
                return;
            }

            NbtCompound data = new NbtCompound();

            data.putString("message", message.getString());
            data.putString("sender", sender == null ? "" : sender.getName());
            ClientTriggerManager.get().run("client_chat", data);
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) ->
        {
            if (ClientTriggerManager.get().isChatSuppressed())
            {
                return;
            }

            NbtCompound data = new NbtCompound();

            data.putString("message", message.getString());
            data.putBoolean("overlay", overlay);
            ClientTriggerManager.get().run("client_chat", data);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            if (handshakePending && client.player != null)
            {
                handshakePending = false;

                try
                {
                    long scriptVersion = Math.max(ClientScriptPreloader.getHandshakeVersion(), ClientScriptManager.get().getLoadedVersion());

                    Dispatcher.sendToServer(new PacketHandshake(Dispatcher.PROTOCOL_VERSION, Mappet.VERSION, scriptVersion));
                }
                catch (Exception e)
                {
                    Mappet.LOGGER.warn("Failed to send Mappet handshake to server", e);
                }
            }
        });
        ClientProxy.sounds = new File(CommonProxy.configFolder, "sounds");
        net.minecraft.resource.ResourcePackManager packs = net.minecraft.client.MinecraftClient.getInstance().getResourcePackManager();
        ((ResourcePackManagerAccessor) packs).mappet$getProviders().add(consumer -> consumer.accept(
            ResourcePackProfile.of("mappet_custom_sounds", Text.literal("Mappet custom sounds"), true,
                name -> new SoundPack(ClientProxy.sounds),
                new ResourcePackProfile.Metadata(Text.literal("Mappet custom OGG files"), 15, FeatureSet.empty()),
                ResourceType.CLIENT_RESOURCES, ResourcePackProfile.InsertionPosition.TOP, true, ResourcePackSource.BUILTIN)
        ));
        packs.scanPacks();
        packs.enable("mappet_custom_sounds");
        Themes.initiate();
        Highlighters.initiate();
        MPIcons.register();
        MPEIcons.register();
    }

    private static void resetServerBoundClientState()
    {
        ClientProxy.resetRequests();
        mchorse.mappet.client.gui.GuiMappetDashboard.dashboard = null;
        KeyboardHandler.resetServerHotkeys();
        RenderingHandler.reset();
    }
}
