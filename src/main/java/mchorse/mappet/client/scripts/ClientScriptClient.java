package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.client.scripts.voicechat.ClientScriptVoiceChat;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

public class ClientScriptClient implements IScriptClient
{
    private final ClientScriptEvent event;

    public ClientScriptClient(ClientScriptEvent event)
    {
        this.event = event;
    }

    @Override
    public IScriptWorld getWorld()
    {
        return this.event.getWorld();
    }

    @Override
    public MinecraftClient getMinecraft()
    {
        return this.event.getMinecraft();
    }

    @Override
    public int getPing()
    {
        MinecraftClient client = this.event.getMinecraft();

        if (client.player == null || client.getNetworkHandler() == null)
        {
            return 0;
        }

        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());

        if (entry != null)
        {
            return entry.getLatency();
        }

        ServerInfo info = client.getCurrentServerEntry();

        return info == null ? 0 : (int) info.ping;
    }

    @Override
    public String getServerAddress()
    {
        MinecraftClient client = this.event.getMinecraft();
        ServerInfo info = client.getCurrentServerEntry();

        return info == null ? "" : info.address;
    }

    @Override
    public boolean isSingleplayer()
    {
        return this.event.getMinecraft().isInSingleplayer();
    }

    @Override
    public int getPlayerCount()
    {
        MinecraftClient client = this.event.getMinecraft();

        return client.getNetworkHandler() == null ? 0 : client.getNetworkHandler().getPlayerList().size();
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }

    @Override
    public IScriptClientVoiceChat getVoiceChat()
    {
        return VoicechatCompat.isModLoaded() ? new ClientScriptVoiceChat() : null;
    }

    @Override
    public IMinecraftCamera getCamera()
    {
        return new ClientCamera();
    }

    @Override
    public IMinecraftHUD getMinecraftHUD(String hud)
    {
        return new ClientHud(hud);
    }

    @Override
    public IMinecraftArmRender getArmRender(int hand)
    {
        return new ClientArmRender(hand);
    }

    @Override
    public void resetAllMinecraftHUDs()
    {
        String[] huds = {
            "HELMET", "PORTAL", "CROSSHAIRS", "BOSSHEALTH", "BOSSINFO",
            "ARMOR", "HEALTH", "FOOD", "AIR", "HOTBAR", "EXPERIENCE",
            "TEXT", "HEALTHMOUNT", "JUMPBAR", "CHAT", "PLAYER_LIST",
            "DEBUG", "POTION_ICONS", "SUBTITLES", "FPS_GRAPH", "VIGNETTE"
        };

        for (String hud : huds)
        {
            this.getMinecraftHUD(hud).reset();
        }
    }

    @Override
    public boolean setupHUD(String id)
    {
        if (id == null || id.isEmpty())
        {
            return false;
        }

        HUDScene scene = ClientHUDLibrary.copy(id);

        if (scene == null)
        {
            RenderingHandler.stage.scenes.remove(id);

            return false;
        }

        RenderingHandler.stage.scenes.put(id, scene);

        return true;
    }

    @Override
    public void changeHUDMorph(String id, int index, AbstractMorph morph)
    {
        if (id == null || morph == null)
        {
            return;
        }

        HUDScene scene = RenderingHandler.stage.scenes.get(id);

        if (scene != null)
        {
            if (index < 0 || index >= scene.morphs.size())
            {
                return;
            }

            scene.morphs.get(index).morph.setDirect(MorphUtils.copy(morph));
        }

        ClientHUDLibrary.changeMorph(id, index, morph);
    }

    @Override
    public void changeHUDMorph(String id, int index, INBTCompound morph)
    {
        if (morph == null)
        {
            return;
        }

        AbstractMorph created = MorphManager.INSTANCE.morphFromNBT(morph.getNbtCompound());

        if (created != null)
        {
            this.changeHUDMorph(id, index, created);
        }
    }

    @Override
    public boolean closeHUD(String id)
    {
        if (id == null || id.isEmpty())
        {
            boolean hadScenes = !RenderingHandler.stage.scenes.isEmpty();

            RenderingHandler.stage.scenes.clear();

            return hadScenes;
        }

        return RenderingHandler.stage.scenes.remove(id) != null;
    }

    @Override
    public IMappetUIContext getUIContext()
    {
        UIContext context = ClientUI.getUIContext();

        if (context == null)
        {
            context = this.event.getUIContextInternal();
        }

        return context == null ? null : new MappetUIContext(context);
    }

    @Override
    public void openUI(IMappetUIBuilder builder)
    {
        ClientUI.open(this.event.getMinecraft().player, builder, this.event.getScript(), this.event.getFunction());
    }

    @Override
    public void closeUI()
    {
        ClientUI.close();
    }

    @Override
    public void executeScript(String scriptName)
    {
        this.executeScript(scriptName, "main");
    }

    @Override
    public void executeScript(String scriptName, String function)
    {
        this.executeScript(scriptName, function, new Object[0]);
    }

    @Override
    public void executeScript(String scriptName, String function, Object... args)
    {
        if (scriptName == null || scriptName.isEmpty())
        {
            return;
        }

        String targetFunction = function == null || function.isEmpty() ? "main" : function;
        MinecraftClient client = MinecraftClient.getInstance();

        client.execute(() -> ClientScriptManager.get().execute(scriptName, targetFunction, args));
    }
}
