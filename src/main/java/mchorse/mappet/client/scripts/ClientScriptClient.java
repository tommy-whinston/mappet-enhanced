package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IClientCamera;
import mchorse.mappet.api.scripts.client.user.IClientHotkey;
import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptHud;
import mchorse.mappet.api.scripts.client.user.IScriptSound;
import mchorse.mappet.api.scripts.client.user.IScriptTask;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.client.user.IScriptWorldOverlay;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.hud.ClientHudManager;
import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.client.overlay.ClientWorldOverlay;
import mchorse.mappet.client.scripts.voicechat.ClientScriptVoiceChat;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.List;
import java.util.Set;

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
    public IMappetStates getLocalStates()
    {
        return new MappetStates(ClientScriptManager.get().getLocalStates());
    }

    @Override
    public IMappetStates getGlobalStates()
    {
        return new MappetStates(ClientScriptManager.get().getGlobalStates());
    }

    @Override
    public void flushStates()
    {
        ClientScriptManager.get().flushStates();
    }

    @Override
    public boolean isStatesLoaded()
    {
        return ClientScriptManager.get().isStatesLoaded();
    }

    @Override
    public IScriptClientVoiceChat getVoiceChat()
    {
        return VoicechatCompat.isModLoaded() ? new ClientScriptVoiceChat() : null;
    }

    @Override
    public IClientCamera getCamera()
    {
        return new ClientCamera();
    }

    @Override
    public IScriptHud createHud()
    {
        return ClientHudManager.create(null);
    }

    @Override
    public IScriptHud createHud(String id)
    {
        return ClientHudManager.create(id);
    }

    @Override
    public IScriptHud getHud(String id)
    {
        return ClientHudManager.get(id);
    }

    @Override
    public boolean removeHud(String id)
    {
        return ClientHudManager.remove(id);
    }

    @Override
    public void clearHuds()
    {
        ClientHudManager.clear();
    }

    @Override
    public IScriptWorldOverlay getWorldOverlay()
    {
        return ClientWorldOverlay.INSTANCE;
    }

    @Override
    public IScriptSound playSound(String soundId, float volume, float pitch)
    {
        return this.playSound(soundId, volume, pitch, false);
    }

    @Override
    public IScriptSound playSound(String soundId, float volume, float pitch, boolean loop)
    {
        return ClientScriptSound.play(soundId, volume, pitch, loop);
    }

    @Override
    public IScriptSound playSoundAt(String soundId, double x, double y, double z, float volume, float pitch, float range)
    {
        return this.playSoundAt(soundId, x, y, z, volume, pitch, range, false);
    }

    @Override
    public IScriptSound playSoundAt(String soundId, double x, double y, double z, float volume, float pitch, float range, boolean loop)
    {
        return ClientScriptSound.playAt(soundId, x, y, z, volume, pitch, range, loop);
    }

    @Override
    public IScriptTask schedule(int delayTicks, ScriptObjectMirror callback)
    {
        return ClientTaskScheduler.scheduleCallback(delayTicks, this.event, callback);
    }

    @Override
    public IScriptTask schedule(int delayTicks, String script, String function)
    {
        return ClientTaskScheduler.scheduleScript(delayTicks, script, function);
    }

    @Override
    public IScriptTask scheduleRepeating(int delayTicks, int intervalTicks, int repetitions, ScriptObjectMirror callback)
    {
        return ClientTaskScheduler.scheduleRepeating(delayTicks, intervalTicks, repetitions, this.event, callback);
    }

    @Override
    public boolean isKeyDown(int keyCode)
    {
        return ClientScriptInput.isKeyDown(keyCode);
    }

    @Override
    public boolean isMouseButtonDown(int button)
    {
        return ClientScriptInput.isMouseButtonDown(button);
    }

    @Override
    public IClientHotkey registerHotkey(int keyCode, String script, String function, boolean toggle, boolean activeInGui)
    {
        return ClientScriptInput.register(keyCode, script, function, toggle, activeInGui);
    }

    @Override
    public IClientHotkey registerHotkey(String id, int keyCode, String script, String function, boolean toggle, boolean activeInGui)
    {
        return ClientScriptInput.register(id, keyCode, script, function, toggle, activeInGui);
    }

    @Override
    public void unregisterHotkey(IClientHotkey hotkey)
    {
        ClientScriptInput.unregister(hotkey);
    }

    @Override
    public List<IClientHotkey> getHotkeys()
    {
        return ClientScriptInput.getHotkeys();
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
            "ALL", "PORTAL", "CROSSHAIRS", "BOSSHEALTH", "BOSSINFO",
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
        return ClientHudScenes.setup(id);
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
        return ClientHudScenes.close(id);
    }

    @Override
    public Set<String> getHUDIds()
    {
        return ClientHudScenes.getDisplayedIds();
    }

    @Override
    public boolean isHUDShown(String id)
    {
        return ClientHudScenes.isShown(id);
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
    public boolean openUI(IMappetUIBuilder builder, boolean defaultData)
    {
        return ClientUI.open(this.event.getMinecraft().player, builder, this.event.getScript(), this.event.getFunction(), defaultData);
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
