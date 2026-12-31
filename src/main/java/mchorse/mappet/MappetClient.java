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
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.client.gui.scripts.themes.Themes;
import mchorse.mappet.client.renders.entity.RenderNpc;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.ClientEventBridge;
import mchorse.mappet.client.ClientTriggerRegistrar;
import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.client.MappetUpdateChecker;
import mchorse.mappet.client.hud.ClientHudManager;
import mchorse.mappet.client.overlay.ClientWorldOverlay;
import mchorse.mappet.client.scripts.ClientScriptInput;
import mchorse.mappet.client.scripts.ClientTaskScheduler;
import mchorse.mappet.api.ui.components.UIComponentRegistry;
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
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.tile.FacadeCustomTextureRenderer;
import mchorse.mappet.client.renders.tile.TileConditionModelRenderer;
import mchorse.mappet.client.renders.tile.TileRegionRenderer;
import mchorse.mappet.client.renders.tile.TileTriggerRenderer;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mappet.utils.ValueButtons;
import mchorse.mappet.utils.ValueSyntaxStyle;
import mchorse.mappet.utils.MPEIcons;
import mchorse.mappet.utils.MPIcons;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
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
        /*
         * Indium is a soft dependency in the mod metadata so dedicated servers
         * don't have to ship a client-only jar, but the client cannot render
         * textured blocks without it. Failing here beats loading the world with
         * purple placeholder facades.
         */
        if (!FabricLoader.getInstance().isModLoaded("indium"))
        {
            throw new RuntimeException("Mappet Enhanced requires Indium on the client. "
                + "Install Indium and Sodium for Minecraft 1.20.1. "
                + "Mappet Enhanced требует Indium на клиенте: установите Indium и Sodium для Minecraft 1.20.1.");
        }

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
            FacadeBakedModel.clearSpriteCache();
            mchorse.mappet.client.renders.block.ConfigMeshParser.clearCache();
            mchorse.mappet.client.renders.block.FacadeMeshRenderer.clearCache();

            try
            {
                context.addModels(mchorse.mappet.client.renders.block.ConfigMeshModels.extraItemModels());
            }
            catch (Throwable ignored)
            {
            }

            context.resolveModel().register(modelContext ->
                mchorse.mappet.client.renders.block.ConfigMeshModels.resolve(modelContext.id()));
            context.modifyModelAfterBake().register((model, modelContext) ->
                isFacadeModel(modelContext.id()) ? new FacadeBakedModel(model) : model);
        });
        EntityRendererRegistry.register(Mappet.npcEntity, RenderNpc::new);
        BlockEntityRendererRegistry.register(Mappet.conditionModelTile, context -> new TileConditionModelRenderer());
        BlockEntityRendererRegistry.register(Mappet.regionTile, context -> new TileRegionRenderer());
        BlockEntityRendererRegistry.register(Mappet.triggerTile, context -> new TileTriggerRenderer());
        BlockEntityRendererRegistry.register(Mappet.facadeTile, context -> new FacadeCustomTextureRenderer());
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
        UIComponentRegistry.registerDefaults();
        Mappet.EVENT_BUS.register(new ClientTriggerRegistrar());
        HudRenderCallback.EVENT.register((context, tickDelta) -> ClientHudManager.render(context, tickDelta));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> ClientWorldOverlay.INSTANCE.renderText(context));
        WorldRenderEvents.LAST.register(context -> ClientWorldOverlay.INSTANCE.renderWorld(context));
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
            ClientTaskScheduler.tick();
            ClientWorldOverlay.INSTANCE.tick();
            ClientTriggerManager.get().tick(client);
            ClientTriggerManager.get().run("client_tick", null);
        });
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
        {
            if (ClientTriggerManager.get().isChatSuppressed())
            {
                return true;
            }

            NbtCompound data = new NbtCompound();

            data.putString("message", message.getString());
            data.putString("sender", sender == null ? "" : sender.getName());

            return !ClientTriggerManager.get().runResult("client_chat", data).isCanceled();
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) ->
        {
            if (ClientTriggerManager.get().isChatSuppressed())
            {
                return true;
            }

            NbtCompound data = new NbtCompound();

            data.putString("message", message.getString());
            data.putBoolean("overlay", overlay);

            return !ClientTriggerManager.get().runResult("client_chat", data).isCanceled();
        });
        ClientSendMessageEvents.ALLOW_CHAT.register((message) ->
        {
            NbtCompound data = new NbtCompound();

            data.putString("message", message);

            return !ClientTriggerManager.get().runResult("client_chat_send", data).isCanceled();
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

            Mappet.tickCustomNamespace();
            mchorse.mappet.network.client.blocks.ClientHandlerCustomBlocks.tick(client);
            mchorse.mappet.client.RuntimeCustomBlocksClient.ensureModels(client);
            mchorse.mappet.tile.TileFacade.flushClientRefresh();
            mappet$tickResourcePackChange(client);

            if (mchorse.mappet.client.CustomBlockPack.needsMaterialRetry()
                && !(client.getOverlay() instanceof net.minecraft.client.gui.screen.SplashOverlay))
            {
                mchorse.mappet.client.CustomBlockPack.beginMaterialRetry();
                reloadResourcesSeamless(client, null);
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
        ((ResourcePackManagerAccessor) packs).mappet$getProviders().add(consumer -> consumer.accept(
            ResourcePackProfile.of("mappet_custom_blocks", Text.literal("Mappet custom blocks"), true,
                name -> new mchorse.mappet.client.CustomBlockPack(),
                new ResourcePackProfile.Metadata(Text.literal("Mappet custom block models and textures"), 15, FeatureSet.empty()),
                ResourceType.CLIENT_RESOURCES, ResourcePackProfile.InsertionPosition.TOP, true, ResourcePackSource.BUILTIN)
        ));
        packs.scanPacks();
        packs.enable("mappet_custom_sounds");
        packs.enable("mappet_custom_blocks");
        Mappet.clientNamespaceRefresh = MappetClient::onContentNamespaceChanged;
        setupCustomBlockLayers();
        Themes.initiate();
        Highlighters.initiate();
        MPIcons.register();
        MPEIcons.register();
    }

    public static boolean isRemoteServerConnection()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return client != null && client.getNetworkHandler() != null && !client.isIntegratedServerRunning();
    }

    /** Rebuilds item models and generated resources after a live ID namespace change. */
    public static void onContentNamespaceChanged()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null)
        {
            return;
        }

        client.execute(() ->
        {
            if (client.getItemRenderer() != null)
            {
                mchorse.mappet.network.client.blocks.ClientHandlerCustomBlocks.registerItemModels(client);
            }

            mchorse.mappet.client.CustomBlockPack.allowMaterialRetry();
            reloadResourcesSeamless(client, () ->
                mchorse.mappet.network.client.blocks.ClientHandlerCustomBlocks.refreshCreativeTabs(client));
        });
    }

    private static boolean resourceReloadRunning;
    private static boolean resourceReloadQueued;
    private static Runnable resourceReloadCallback;
    private static String lastResourcePackSignature;
    private static long resourceReloadVersion;

    /** Increases after every seamless resource reload finished. */
    public static long getResourceReloadVersion()
    {
        return resourceReloadVersion;
    }

    private static String mappet$resourcePackSignature(net.minecraft.client.MinecraftClient client)
    {
        java.util.List<String> names = new java.util.ArrayList<String>(client.getResourcePackManager().getEnabledNames());
        java.util.Collections.sort(names);

        return String.join("|", names);
    }

    /**
     * After a resource pack is toggled, Minecraft's own reload has already
     * changed the atlas and block models. One extra in-place pass rebuilds the
     * generated custom block models against the new resource pack instead of
     * the models cached from the previous pack.
     */
    private static void mappet$tickResourcePackChange(net.minecraft.client.MinecraftClient client)
    {
        if (client.world == null || client.player == null)
        {
            lastResourcePackSignature = mappet$resourcePackSignature(client);
            return;
        }

        String signature = mappet$resourcePackSignature(client);

        if (lastResourcePackSignature == null)
        {
            lastResourcePackSignature = signature;
            return;
        }

        if (!signature.equals(lastResourcePackSignature)
            && !(client.getOverlay() instanceof net.minecraft.client.gui.screen.SplashOverlay))
        {
            lastResourcePackSignature = signature;
            mchorse.mappet.client.CustomBlockPack.allowMaterialRetry();
            reloadResourcesSeamless(client, null);
        }
    }

    /**
     * Reloads resource packs without Minecraft's splash overlay. Models,
     * textures and blockstates update in place while the world stays visible.
     */
    public static void reloadResourcesSeamless(net.minecraft.client.MinecraftClient client, Runnable callback)
    {
        if (client == null)
        {
            return;
        }

        if (resourceReloadRunning || client.getOverlay() instanceof net.minecraft.client.gui.screen.SplashOverlay)
        {
            resourceReloadQueued = true;

            if (callback != null)
            {
                resourceReloadCallback = callback;
            }

            return;
        }

        resourceReloadRunning = true;

        if (callback != null)
        {
            resourceReloadCallback = callback;
        }

        try
        {
            net.minecraft.resource.ResourcePackManager packs = client.getResourcePackManager();
            packs.scanPacks();
            java.util.List<net.minecraft.resource.ResourcePack> list = packs.createResourcePacks();
            net.minecraft.resource.ReloadableResourceManagerImpl manager =
                ((mchorse.mappet.mixins.MinecraftClientAccessor) client).mappet$getResourceManager();
            net.minecraft.resource.ResourceReload reload = manager.reload(
                net.minecraft.util.Util.getMainWorkerExecutor(), client,
                java.util.concurrent.CompletableFuture.completedFuture(net.minecraft.util.Unit.INSTANCE), list);

            reload.whenComplete().whenComplete((value, error) -> client.execute(() ->
            {
                resourceReloadRunning = false;

                if (error != null)
                {
                    Mappet.LOGGER.error("Failed to reload custom block resources", error);
                }

                FacadeBakedModel.clearSpriteCache();
                resourceReloadVersion++;
                mchorse.mappet.client.RuntimeCustomBlocksClient.ensureModels(client);

                Runnable run = resourceReloadCallback;
                resourceReloadCallback = null;

                if (run != null)
                {
                    run.run();
                }

                if (resourceReloadQueued)
                {
                    resourceReloadQueued = false;
                    reloadResourcesSeamless(client, null);
                }
            }));
        }
        catch (Exception e)
        {
            resourceReloadRunning = false;
            Mappet.LOGGER.error("Failed to start custom block resource reload", e);
        }
    }

    private static final java.util.Set<mchorse.mappet.blocks.BlockCustom> REGISTERED_CLIENT_BLOCKS =
        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<mchorse.mappet.blocks.BlockCustom, Boolean>());
    private static final java.util.Map<mchorse.mappet.blocks.BlockCustom, String> CLIENT_BLOCK_LAYERS =
        java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<mchorse.mappet.blocks.BlockCustom, String>());
    private static final java.util.Map<mchorse.mappet.blocks.BlockCustom, Boolean> CLIENT_BLOCK_FLUID_OVERLAYS =
        java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<mchorse.mappet.blocks.BlockCustom, Boolean>());

    private static void setupCustomBlockLayers()
    {
        if (Mappet.customBlocks == null)
        {
            return;
        }

        for (mchorse.mappet.blocks.BlockCustom block : Mappet.customBlocks.getRegisteredBlocks())
        {
            registerCustomBlockLayers(block);
        }
    }

    /**
     * Registers the client render layer and tint providers for a custom block,
     * or updates the render layer when its transparency settings changed.
     */
    public static boolean registerCustomBlockLayers(mchorse.mappet.blocks.BlockCustom block)
    {
        if (block == null)
        {
            return false;
        }

        mchorse.mappet.api.blocks.CustomBlockData definition = block.getDefinition();
        String layerKey = customBlockRenderLayerKey(definition);
        boolean fluidOverlay = definition != null && definition.hideFluidTexture;
        boolean added;

        synchronized (REGISTERED_CLIENT_BLOCKS)
        {
            added = REGISTERED_CLIENT_BLOCKS.add(block);
        }

        String previous = CLIENT_BLOCK_LAYERS.put(block, layerKey);
        Boolean previousOverlay = CLIENT_BLOCK_FLUID_OVERLAYS.put(block, fluidOverlay);
        boolean layerChanged = added || !layerKey.equals(previous);
        boolean overlayChanged = added || previousOverlay == null || previousOverlay.booleanValue() != fluidOverlay;

        if (layerChanged)
        {
            net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE
                .putBlock(block, customBlockRenderLayer(layerKey));
        }

        if (overlayChanged)
        {
            /* Fabric fluid renderers (and Sodium through the same registry)
               draw the water overlay sprite over submerged faces of blocks
               marked transparent. MCreator's "hide fluid texture when
               submerged" toggle maps exactly to this flag. */
            net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE
                .setBlockTransparency(block, fluidOverlay);
        }

        if (!added)
        {
            return layerChanged || overlayChanged;
        }

        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register((state, world, pos, index) ->
        {
            mchorse.mappet.api.blocks.CustomBlockData data = block.getDefinition();
            return mchorse.mappet.client.CustomBlockTint.blockFaceTint(block, data, state, world, pos, index);
        }, block);
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, index) ->
        {
            mchorse.mappet.api.blocks.CustomBlockData data = block.getDefinition();
            return mchorse.mappet.client.CustomBlockTint.itemTintColor(data, index);
        }, mchorse.mappet.api.blocks.CustomContentHelper.itemFor(block.getRegistryId()));

        return true;
    }

    /**
     * Effective render layer key: SOLID, CUTOUT, CUTOUT_MIPPED or TRANSLUCENT.
     * Mirrors MCreator: SOLID + "has transparent parts" actually renders as
     * CUTOUT; the transparency type is used otherwise.
     */
    public static String customBlockRenderLayerKey(mchorse.mappet.api.blocks.CustomBlockData data)
    {
        if (data == null)
        {
            return "SOLID";
        }

        /* MCreator leaves base inherits vanilla block/leaves which is always
           rendered with the cutout mipped layer (transparency controls are
           disabled for it in MCreator). */
        mchorse.mappet.api.blocks.CustomBlockForm form =
            mchorse.mappet.api.blocks.CustomBlockForm.byName(data.form);

        if (form == mchorse.mappet.api.blocks.CustomBlockForm.LEAVES
            || form == mchorse.mappet.api.blocks.CustomBlockForm.PLANT)
        {
            return "CUTOUT_MIPPED";
        }

        String type = data.renderType == null ? "CUTOUT" : data.renderType.toUpperCase(java.util.Locale.ROOT);

        if ("SOLID".equals(type))
        {
            return data.transparent ? "CUTOUT" : "SOLID";
        }

        if ("CUTOUT".equals(type) || "CUTOUT_MIPPED".equals(type) || "TRANSLUCENT".equals(type))
        {
            return type;
        }

        return "CUTOUT";
    }

    private static net.minecraft.client.render.RenderLayer customBlockRenderLayer(String key)
    {
        return switch (key)
        {
            case "SOLID" -> net.minecraft.client.render.RenderLayer.getSolid();
            case "CUTOUT_MIPPED" -> net.minecraft.client.render.RenderLayer.getCutoutMipped();
            case "TRANSLUCENT" -> net.minecraft.client.render.RenderLayer.getTranslucent();
            default -> net.minecraft.client.render.RenderLayer.getCutout();
        };
    }

    private static final String[] FACADE_MODEL_NAMES = {
        "facade", "facade_slab", "facade_stairs", "facade_fence", "facade_fence_gate",
        "facade_wall", "facade_chain", "facade_bars", "facade_trapdoor",
        "facade_pressure_plate", "facade_button", "facade_door"
    };

    /** Whether a model id belongs to a texture block variant. */
    private static boolean isFacadeModel(Object id)
    {
        if (id instanceof ModelIdentifier modelId)
        {
            if (!modelId.getNamespace().equals(Mappet.MOD_ID))
            {
                return false;
            }

            String path = modelId.getPath();

            for (String name : FACADE_MODEL_NAMES)
            {
                if (path.equals(name))
                {
                    return true;
                }
            }

            return false;
        }

        if (!(id instanceof Identifier location) || !location.getNamespace().equals(Mappet.MOD_ID))
        {
            return false;
        }

        String path = location.getPath();

        if (path.equals("item/facade"))
        {
            return true;
        }

        for (String name : FACADE_MODEL_NAMES)
        {
            if (path.equals("block/" + name))
            {
                return true;
            }
        }

        return false;
    }

    private static void resetServerBoundClientState()
    {
        ClientProxy.resetRequests();
        mchorse.mappet.client.gui.GuiMappetDashboard.dashboard = null;
        VoicechatCompat.setServerHasVoicechat(false);
        KeyboardHandler.resetServerHotkeys();
        RenderingHandler.reset();
    }
}
