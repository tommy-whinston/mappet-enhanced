package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.client.blocks.ClientHandlerEditConditionModel;
import mchorse.mappet.network.client.blocks.ClientHandlerEditEmitter;
import mchorse.mappet.network.client.blocks.ClientHandlerEditRegion;
import mchorse.mappet.network.client.blocks.ClientHandlerEditTrigger;
import mchorse.mappet.network.client.content.ClientHandlerClientSettings;
import mchorse.mappet.network.client.content.ClientHandlerClientStatesApply;
import mchorse.mappet.network.client.content.ClientHandlerClientStatesData;
import mchorse.mappet.network.client.content.ClientHandlerClientStatesRequest;
import mchorse.mappet.network.client.content.ClientHandlerContentData;
import mchorse.mappet.network.client.content.ClientHandlerContentNames;
import mchorse.mappet.network.client.content.ClientHandlerServerSettings;
import mchorse.mappet.network.client.content.ClientHandlerStates;
import mchorse.mappet.network.client.events.ClientHandlerEventPlayerHotkeys;
import mchorse.mappet.network.client.events.ClientHandlerPlayerJournal;
import mchorse.mappet.network.client.factions.ClientHandlerFactions;
import mchorse.mappet.network.client.huds.ClientHandlerHUDMorph;
import mchorse.mappet.network.client.huds.ClientHandlerHUDScene;
import mchorse.mappet.network.client.items.ClientHandlerScriptedItemInfo;
import mchorse.mappet.network.client.logs.ClientHandlerLogs;
import mchorse.mappet.network.client.npc.ClientHandlerNpcList;
import mchorse.mappet.network.client.npc.ClientHandlerNpcState;
import mchorse.mappet.network.client.npc.ClientHandlerNpcStateChange;
import mchorse.mappet.network.client.scripts.ClientHandlerEntityRotations;
import mchorse.mappet.network.client.scripts.ClientHandlerSound;
import mchorse.mappet.network.client.scripts.ClientHandlerWorldMorph;
import mchorse.mappet.network.client.scripts.ClientHandlerOpenScriptProposal;
import mchorse.mappet.network.client.ui.ClientHandlerCloseUI;
import mchorse.mappet.network.client.ui.ClientHandlerUI;
import mchorse.mappet.network.client.ui.ClientHandlerUIData;
import mchorse.mappet.network.client.utils.ClientHandlerChangedBoundingBox;
import mchorse.mappet.network.common.PacketHandshake;
import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.network.common.blocks.PacketEditRegion;
import mchorse.mappet.network.common.blocks.PacketEditTrigger;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketClientStatesApply;
import mchorse.mappet.network.common.content.PacketClientStatesData;
import mchorse.mappet.network.common.content.PacketClientStatesPush;
import mchorse.mappet.network.common.content.PacketClientStatesRequest;
import mchorse.mappet.network.common.content.PacketClientStatesResponse;
import mchorse.mappet.network.common.content.PacketClientStatesUpdate;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentExit;
import mchorse.mappet.network.common.content.PacketContentFolder;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mappet.network.common.content.PacketContentRequestData;
import mchorse.mappet.network.common.content.PacketContentRequestNames;
import mchorse.mappet.network.common.content.PacketRequestClientSettings;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mappet.network.common.content.PacketRequestServerSettings;
import mchorse.mappet.network.common.content.PacketRequestStates;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mappet.network.common.content.PacketStates;
import mchorse.mappet.network.common.events.PacketEventHotkey;
import mchorse.mappet.network.common.events.PacketEventHotkeys;
import mchorse.mappet.network.common.events.PacketPlayerJournal;
import mchorse.mappet.network.common.events.PacketPlayerGUI;
import mchorse.mappet.network.common.factions.PacketFactions;
import mchorse.mappet.network.common.factions.PacketRequestFactions;
import mchorse.mappet.network.common.huds.PacketHUDLibrary;
import mchorse.mappet.network.common.huds.PacketHUDLibraryDelta;
import mchorse.mappet.network.common.huds.PacketHUDMorph;
import mchorse.mappet.network.common.huds.PacketHUDScene;
import mchorse.mappet.network.common.items.PacketScriptedItemInfo;
import mchorse.mappet.network.common.logs.PacketLogs;
import mchorse.mappet.network.common.logs.PacketRequestLogs;
import mchorse.mappet.network.common.npc.PacketNpcJump;
import mchorse.mappet.network.common.npc.PacketNpcList;
import mchorse.mappet.network.common.npc.PacketNpcState;
import mchorse.mappet.network.common.npc.PacketNpcStateChange;
import mchorse.mappet.network.common.npc.PacketNpcTool;
import mchorse.mappet.network.common.scripts.PacketClick;
import mchorse.mappet.network.common.scripts.PacketClientData;
import mchorse.mappet.network.common.scripts.PacketClientControl;
import mchorse.mappet.network.common.scripts.PacketClientControlResponse;
import mchorse.mappet.network.common.scripts.PacketPlayAnimation;
import mchorse.mappet.network.common.scripts.PacketClientScriptExec;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mappet.network.common.scripts.PacketClientScriptsRequest;
import mchorse.mappet.network.common.scripts.PacketRequestScriptSources;
import mchorse.mappet.network.common.scripts.PacketScriptSources;
import mchorse.mappet.network.common.scripts.PacketServerData;
import mchorse.mappet.network.common.scripts.PacketEntityRotations;
import mchorse.mappet.network.common.scripts.PacketSound;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mappet.network.common.scripts.PacketOpenScriptProposal;
import mchorse.mappet.network.common.scripts.PacketScriptProposal;
import mchorse.mappet.network.common.ui.PacketCloseUI;
import mchorse.mappet.network.common.ui.PacketUI;
import mchorse.mappet.network.common.ui.PacketUIData;
import mchorse.mappet.network.common.utils.PacketChangedBoundingBox;
import mchorse.mappet.network.server.ServerHandlerHandshake;
import mchorse.mappet.network.server.blocks.ServerHandlerEditConditionModel;
import mchorse.mappet.network.server.blocks.ServerHandlerEditEmitter;
import mchorse.mappet.network.server.blocks.ServerHandlerEditFacade;
import mchorse.mappet.network.server.blocks.ServerHandlerEditRegion;
import mchorse.mappet.network.server.blocks.ServerHandlerEditTrigger;
import mchorse.mappet.network.server.content.ServerHandlerClientSettings;
import mchorse.mappet.network.server.content.ServerHandlerClientStatesResponse;
import mchorse.mappet.network.server.content.ServerHandlerClientStatesPush;
import mchorse.mappet.network.server.content.ServerHandlerClientStatesUpdate;
import mchorse.mappet.network.server.content.ServerHandlerContentData;
import mchorse.mappet.network.server.content.ServerHandlerContentExit;
import mchorse.mappet.network.server.content.ServerHandlerContentFolder;
import mchorse.mappet.network.server.content.ServerHandlerContentRequestData;
import mchorse.mappet.network.server.content.ServerHandlerContentRequestNames;
import mchorse.mappet.network.server.content.ServerHandlerRequestClientSettings;
import mchorse.mappet.network.server.content.ServerHandlerRequestClientStates;
import mchorse.mappet.network.server.content.ServerHandlerRequestServerSettings;
import mchorse.mappet.network.server.content.ServerHandlerRequestStates;
import mchorse.mappet.network.server.content.ServerHandlerServerSettings;
import mchorse.mappet.network.server.content.ServerHandlerStates;
import mchorse.mappet.network.server.events.ServerHandlerEventHotkey;
import mchorse.mappet.network.server.events.ServerHandlerPlayerJournal;
import mchorse.mappet.network.server.events.ServerHandlerPlayerGUI;
import mchorse.mappet.network.server.factions.ServerHandlerRequestFactions;
import mchorse.mappet.network.server.items.ServerHandlerScriptedItemInfo;
import mchorse.mappet.network.server.logs.ServerHandlerLogs;
import mchorse.mappet.network.server.npc.ServerHandlerNpcJump;
import mchorse.mappet.network.server.npc.ServerHandlerNpcList;
import mchorse.mappet.network.server.npc.ServerHandlerNpcState;
import mchorse.mappet.network.server.npc.ServerHandlerNpcTool;
import mchorse.mappet.network.server.scripts.ServerHandlerClick;
import mchorse.mappet.network.server.scripts.ServerHandlerClientControlResponse;
import mchorse.mappet.network.server.scripts.ServerHandlerClientData;
import mchorse.mappet.network.server.scripts.ServerHandlerClientScriptsRequest;
import mchorse.mappet.network.server.scripts.ServerHandlerRequestScriptSources;
import mchorse.mappet.network.server.scripts.ServerHandlerScriptProposal;
import mchorse.mappet.network.server.ui.ServerHandlerUI;
import mchorse.mappet.network.server.ui.ServerHandlerUIData;
import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.network.Side;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Network dispatcher
 */
public class Dispatcher
{
    /**
     * Bump this whenever the packet layout changes in an incompatible way.
     * Both sides exchange it right after joining a world.
     */
    public static final int PROTOCOL_VERSION = 9;

    public static final AbstractDispatcher DISPATCHER = new AbstractDispatcher(Mappet.MOD_ID)
    {
        @Override
        public void register()
        {
            /* Handshake */
            this.register(PacketHandshake.class, "mchorse.mappet.network.client.ClientHandlerHandshake", Side.CLIENT);
            this.register(PacketHandshake.class, ServerHandlerHandshake.class, Side.SERVER);

            /* Blocks */
            this.register(PacketEditEmitter.class, "mchorse.mappet.network.client.blocks.ClientHandlerEditEmitter", Side.CLIENT);
            this.register(PacketEditEmitter.class, ServerHandlerEditEmitter.class, Side.SERVER);

            this.register(PacketEditFacade.class, "mchorse.mappet.network.client.blocks.ClientHandlerEditFacade", Side.CLIENT);
            this.register(PacketEditFacade.class, ServerHandlerEditFacade.class, Side.SERVER);

            this.register(PacketEditTrigger.class, "mchorse.mappet.network.client.blocks.ClientHandlerEditTrigger", Side.CLIENT);
            this.register(PacketEditTrigger.class, ServerHandlerEditTrigger.class, Side.SERVER);

            this.register(PacketEditRegion.class, "mchorse.mappet.network.client.blocks.ClientHandlerEditRegion", Side.CLIENT);
            this.register(PacketEditRegion.class, ServerHandlerEditRegion.class, Side.SERVER);

            this.register(PacketEditConditionModel.class, "mchorse.mappet.network.client.blocks.ClientHandlerEditConditionModel", Side.CLIENT);
            this.register(PacketEditConditionModel.class, ServerHandlerEditConditionModel.class, Side.SERVER);

            /* Scripted item */
            this.register(PacketScriptedItemInfo.class, "mchorse.mappet.network.client.items.ClientHandlerScriptedItemInfo", Side.CLIENT);
            this.register(PacketScriptedItemInfo.class, ServerHandlerScriptedItemInfo.class, Side.SERVER);

            /* Creative editing */
            this.register(PacketContentRequestNames.class, ServerHandlerContentRequestNames.class, Side.SERVER);
            this.register(PacketContentRequestData.class, ServerHandlerContentRequestData.class, Side.SERVER);
            this.register(PacketContentData.class, "mchorse.mappet.network.client.content.ClientHandlerContentData", Side.CLIENT);
            this.register(PacketContentData.class, ServerHandlerContentData.class, Side.SERVER);
            this.register(PacketContentFolder.class, ServerHandlerContentFolder.class, Side.SERVER);
            this.register(PacketContentNames.class, "mchorse.mappet.network.client.content.ClientHandlerContentNames", Side.CLIENT);
            this.register(PacketContentExit.class, ServerHandlerContentExit.class, Side.SERVER);

            this.register(PacketServerSettings.class, "mchorse.mappet.network.client.content.ClientHandlerServerSettings", Side.CLIENT);
            this.register(PacketServerSettings.class, ServerHandlerServerSettings.class, Side.SERVER);
            this.register(PacketRequestServerSettings.class, ServerHandlerRequestServerSettings.class, Side.SERVER);
            this.register(PacketClientSettings.class, "mchorse.mappet.network.client.content.ClientHandlerClientSettings", Side.CLIENT);
            this.register(PacketClientSettings.class, ServerHandlerClientSettings.class, Side.SERVER);
            this.register(PacketRequestClientSettings.class, ServerHandlerRequestClientSettings.class, Side.SERVER);
            this.register(PacketRequestClientStates.class, ServerHandlerRequestClientStates.class, Side.SERVER);
            this.register(PacketClientStatesRequest.class, "mchorse.mappet.network.client.content.ClientHandlerClientStatesRequest", Side.CLIENT);
            this.register(PacketClientStatesResponse.class, ServerHandlerClientStatesResponse.class, Side.SERVER);
            this.register(PacketClientStatesData.class, "mchorse.mappet.network.client.content.ClientHandlerClientStatesData", Side.CLIENT);
            this.register(PacketClientStatesUpdate.class, ServerHandlerClientStatesUpdate.class, Side.SERVER);
            this.register(PacketClientStatesPush.class, ServerHandlerClientStatesPush.class, Side.SERVER);
            this.register(PacketClientStatesApply.class, "mchorse.mappet.network.client.content.ClientHandlerClientStatesApply", Side.CLIENT);
            this.register(PacketStates.class, "mchorse.mappet.network.client.content.ClientHandlerStates", Side.CLIENT);
            this.register(PacketStates.class, ServerHandlerStates.class, Side.SERVER);
            this.register(PacketRequestStates.class, ServerHandlerRequestStates.class, Side.SERVER);

            /* NPCs */
            this.register(PacketNpcStateChange.class, "mchorse.mappet.network.client.npc.ClientHandlerNpcStateChange", Side.CLIENT);
            this.register(PacketNpcState.class, "mchorse.mappet.network.client.npc.ClientHandlerNpcState", Side.CLIENT);
            this.register(PacketNpcState.class, ServerHandlerNpcState.class, Side.SERVER);
            this.register(PacketNpcList.class, "mchorse.mappet.network.client.npc.ClientHandlerNpcList", Side.CLIENT);
            this.register(PacketNpcList.class, ServerHandlerNpcList.class, Side.SERVER);
            this.register(PacketNpcTool.class, ServerHandlerNpcTool.class, Side.SERVER);
            this.register(PacketNpcJump.class, ServerHandlerNpcJump.class, Side.SERVER);


            /* Factions */
            this.register(PacketFactions.class, "mchorse.mappet.network.client.factions.ClientHandlerFactions", Side.CLIENT);
            this.register(PacketRequestFactions.class, ServerHandlerRequestFactions.class, Side.SERVER);

            /* Events */
            this.register(PacketEventHotkeys.class, "mchorse.mappet.network.client.events.ClientHandlerEventPlayerHotkeys", Side.CLIENT);
            this.register(PacketEventHotkey.class, ServerHandlerEventHotkey.class, Side.SERVER);
            this.register(PacketPlayerJournal.class, "mchorse.mappet.network.client.events.ClientHandlerPlayerJournal", Side.CLIENT);
            this.register(PacketPlayerJournal.class, ServerHandlerPlayerJournal.class, Side.SERVER);
            this.register(PacketPlayerGUI.class, ServerHandlerPlayerGUI.class, Side.SERVER);

            /* Scripts */
            this.register(PacketEntityRotations.class, "mchorse.mappet.network.client.scripts.ClientHandlerEntityRotations", Side.CLIENT);
            this.register(PacketClick.class, ServerHandlerClick.class, Side.SERVER);
            this.register(PacketSound.class, "mchorse.mappet.network.client.scripts.ClientHandlerSound", Side.CLIENT);
            this.register(PacketWorldMorph.class, "mchorse.mappet.network.client.scripts.ClientHandlerWorldMorph", Side.CLIENT);
            this.register(PacketOpenScriptProposal.class, "mchorse.mappet.network.client.scripts.ClientHandlerOpenScriptProposal", Side.CLIENT);
            this.register(PacketScriptProposal.class, ServerHandlerScriptProposal.class, Side.SERVER);
            this.register(PacketClientScripts.class, "mchorse.mappet.network.client.scripts.ClientHandlerClientScripts", Side.CLIENT);
            this.register(PacketClientScriptsRequest.class, ServerHandlerClientScriptsRequest.class, Side.SERVER);
            this.register(PacketClientScriptExec.class, "mchorse.mappet.network.client.scripts.ClientHandlerClientScriptExec", Side.CLIENT);
            this.register(PacketClientData.class, ServerHandlerClientData.class, Side.SERVER);
            this.register(PacketServerData.class, "mchorse.mappet.network.client.scripts.ClientHandlerServerData", Side.CLIENT);
            this.register(PacketClientControl.class, "mchorse.mappet.network.client.scripts.ClientHandlerClientControl", Side.CLIENT);
            this.register(PacketClientControlResponse.class, ServerHandlerClientControlResponse.class, Side.SERVER);
            this.register(PacketPlayAnimation.class, "mchorse.mappet.network.client.scripts.ClientHandlerPlayAnimation", Side.CLIENT);
            this.register(PacketRequestScriptSources.class, ServerHandlerRequestScriptSources.class, Side.SERVER);
            this.register(PacketScriptSources.class, "mchorse.mappet.network.client.scripts.ClientHandlerScriptSources", Side.CLIENT);

            /* HUD & UI */
            this.register(PacketHUDScene.class, "mchorse.mappet.network.client.huds.ClientHandlerHUDScene", Side.CLIENT);
            this.register(PacketHUDMorph.class, "mchorse.mappet.network.client.huds.ClientHandlerHUDMorph", Side.CLIENT);
            this.register(PacketHUDLibrary.class, "mchorse.mappet.network.client.huds.ClientHandlerHUDLibrary", Side.CLIENT);
            this.register(PacketHUDLibraryDelta.class, "mchorse.mappet.network.client.huds.ClientHandlerHUDLibraryDelta", Side.CLIENT);

            this.register(PacketUI.class, "mchorse.mappet.network.client.ui.ClientHandlerUI", Side.CLIENT);
            this.register(PacketUI.class, ServerHandlerUI.class, Side.SERVER);
            this.register(PacketUIData.class, "mchorse.mappet.network.client.ui.ClientHandlerUIData", Side.CLIENT);
            this.register(PacketUIData.class, ServerHandlerUIData.class, Side.SERVER);
            this.register(PacketCloseUI.class, "mchorse.mappet.network.client.ui.ClientHandlerCloseUI", Side.CLIENT);

            /* Logs */
            this.register(PacketRequestLogs.class, ServerHandlerLogs.class, Side.SERVER);
            this.register(PacketLogs.class, "mchorse.mappet.network.client.logs.ClientHandlerLogs", Side.CLIENT);

            /* Utils */
            this.register(PacketChangedBoundingBox.class, "mchorse.mappet.network.client.utils.ClientHandlerChangedBoundingBox", Side.CLIENT);
        }
    };

    /**
     * Send message to players who are tracking given entity
     */
    public static void sendToTracked(Entity entity, IMessage message)
    {
        DISPATCHER.sendToTracked(entity, message);
    }

    /**
     * Send message to given player
     */
    public static void sendTo(IMessage message, ServerPlayerEntity player)
    {
        DISPATCHER.sendTo(message, player);
    }

    /**
     * Send message to the server
     */
    public static void sendToServer(IMessage message)
    {
        DISPATCHER.sendToServer(message);
    }

    /**
     * Register all the networking messages and message handlers
     */
    private static boolean registered;

    public static synchronized void register()
    {
        if (!registered)
        {
            registered = true;
            DISPATCHER.register();
        }
    }
}
