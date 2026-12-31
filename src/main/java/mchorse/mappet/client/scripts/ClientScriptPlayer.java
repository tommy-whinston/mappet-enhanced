package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptInventory;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.client.scripts.voicechat.ClientScriptVoiceChat;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.utils.MappetText;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

import java.util.List;

public class ClientScriptPlayer extends ClientScriptEntity implements IScriptPlayer
{
    private final ClientPlayerEntity player;

    public ClientScriptPlayer(ClientPlayerEntity player)
    {
        super(player);

        this.player = player;
    }

    @Override
    public String getName()
    {
        return this.player.getName().getString();
    }

    @Override
    public IScriptClientVoiceChat getVoiceChat()
    {
        return VoicechatCompat.isModLoaded() ? new ClientScriptVoiceChat() : null;
    }

    @Override
    public ClientPlayerEntity getMinecraftPlayer()
    {
        return this.player;
    }

    @Override
    public String getUniqueId()
    {
        return this.player.getUuidAsString();
    }

    @Override
    public ScriptVector getPosition()
    {
        return new ScriptVector(this.player.getX(), this.player.getY(), this.player.getZ());
    }

    @Override
    public float getYaw()
    {
        return this.player.getYaw();
    }

    @Override
    public float getPitch()
    {
        return this.player.getPitch();
    }

    @Override
    public IScriptWorld getWorld()
    {
        return new ClientScriptWorld((ClientWorld) this.player.getWorld());
    }

    @Override
    public IScriptEntity getMount()
    {
        return this.player.getVehicle() == null ? null : new ClientScriptEntity(this.player.getVehicle());
    }

    @Override
    public float getHp()
    {
        return this.player.getHealth();
    }

    @Override
    public float getMaxHp()
    {
        return this.player.getMaxHealth();
    }

    @Override
    public int getFoodLevel()
    {
        return this.player.getHungerManager().getFoodLevel();
    }

    @Override
    public float getSaturation()
    {
        return this.player.getHungerManager().getSaturationLevel();
    }

    @Override
    public int getXpLevel()
    {
        return this.player.experienceLevel;
    }

    @Override
    public int getXpPoints()
    {
        return this.player.totalExperience;
    }

    @Override
    public int getArmor()
    {
        return this.player.getArmor();
    }

    @Override
    public int getAir()
    {
        return this.player.getAir();
    }

    @Override
    public int getHotbarIndex()
    {
        return this.player.getInventory().selectedSlot;
    }

    @Override
    public IScriptInventory getInventory()
    {
        return new ClientScriptInventory(this.player.getInventory());
    }

    @Override
    public IScriptItemStack getMainItem()
    {
        return new ClientScriptItemStack(this.player.getMainHandStack());
    }

    @Override
    public IScriptItemStack getOffItem()
    {
        return new ClientScriptItemStack(this.player.getOffHandStack());
    }

    @Override
    public void send(String message)
    {
        ClientTriggerManager manager = ClientTriggerManager.get();

        manager.pushChatSuppression();

        try
        {
            this.player.sendMessage(MappetText.literal(MappetText.require(message, "player.send()")), false);
        }
        finally
        {
            manager.popChatSuppression();
        }
    }

    @Override
    public int getGameMode()
    {
        return net.minecraft.client.MinecraftClient.getInstance().interactionManager.getCurrentGameMode().getId();
    }

    @Override
    public String getLanguage()
    {
        return net.minecraft.client.MinecraftClient.getInstance().options.language;
    }

    @Override
    public void soundUpdate()
    {
        ClientControl.soundUpdate();
    }

    @Override
    public void textureUpdate()
    {
        ClientControl.textureUpdate();
    }

    @Override
    public void setPerspective(Integer perspective)
    {
        ClientControl.setPerspective(perspective == null ? 0 : perspective);
    }

    @Override
    public void getPerspective(java.util.function.Consumer<Object> callback)
    {
        if (callback != null)
        {
            callback.accept(ClientControl.getPerspective());
        }
    }

    @Override
    public void setClipboard(String text)
    {
        ClientControl.setClipboard(text);
    }

    @Override
    public void getClipboard(java.util.function.Consumer<Object> callback)
    {
        if (callback != null)
        {
            callback.accept(ClientControl.getClipboard());
        }
    }

    @Override
    public void openWebLink(String address)
    {
        ClientControl.openWebLink(address);
    }

    @Override
    public void setMousePosition(int x, int y, boolean insideWindow)
    {
        ClientControl.setMousePosition(x, y);
    }

    @Override
    public void getMousePosition(java.util.function.Consumer<Object> callback, boolean insideWindow)
    {
        if (callback != null)
        {
            callback.accept(ClientControl.getMousePosition());
        }
    }

    @Override
    public void setSetting(String key, Object value)
    {
        ClientControl.setSetting(key, value);
    }

    @Override
    public void getSetting(String key, java.util.function.Consumer<Object> callback)
    {
        if (callback != null)
        {
            callback.accept(ClientControl.getSetting(key));
        }
    }

    @Override
    public void getResolution(java.util.function.Consumer<Object> callback)
    {
        if (callback != null)
        {
            callback.accept(ClientControl.getResolution());
        }
    }

    @Override
    public AbstractMorph getMorph()
    {
        IMorphing morphing = Morphing.get(this.player);

        return morphing == null ? null : morphing.getCurrentMorph();
    }

    @Override
    public boolean setMorph(AbstractMorph morph)
    {
        /* On a client world MorphAPI only changes the local capability and
         * doesn't send any packets to the server. */
        return morph == null ? MorphAPI.demorph(this.player) : MorphAPI.morph(this.player, morph, true);
    }

    @Override
    public IScriptItemStack getCursorItem()
    {
        return new ClientScriptItemStack(this.player.currentScreenHandler == null ? null : this.player.currentScreenHandler.getCursorStack());
    }

    @Override
    public float getCooldown(IScriptItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return 0;
        }

        return this.player.getItemCooldownManager().getCooldownProgress(stack.getMinecraftItemStack().getItem(), 0);
    }

    @Override
    public float getCooldown(int inventorySlot)
    {
        if (inventorySlot < 0 || inventorySlot >= this.player.getInventory().size())
        {
            return 0;
        }

        return this.getCooldown(new ClientScriptItemStack(this.player.getInventory().getStack(inventorySlot)));
    }

    @Override
    public float getAttackCooldown()
    {
        return this.player.getAttackCooldownProgress(MinecraftClient.getInstance().getTickDelta());
    }

    @Override
    public boolean isFallFlying()
    {
        return this.player.isFallFlying();
    }

    @Override
    public boolean isSwimming()
    {
        return this.player.isSwimming();
    }

    @Override
    public float getXpProgress()
    {
        return this.player.experienceProgress;
    }

    @Override
    public int getTotalXp()
    {
        return this.player.totalExperience;
    }

    @Override
    public void sendTitle(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.inGameHud == null)
        {
            return;
        }

        mc.inGameHud.setTitleTicks(Math.max(0, fadeInTicks), Math.max(0, stayTicks), Math.max(0, fadeOutTicks));
        mc.inGameHud.setTitle(MappetText.literal(title == null ? "" : title));
        mc.inGameHud.setSubtitle(MappetText.literal(subtitle == null ? "" : subtitle));
    }

    @Override
    public void sendActionBar(String message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.inGameHud != null)
        {
            mc.inGameHud.setOverlayMessage(MappetText.literal(message == null ? "" : message), false);
        }
    }

    @Override
    public void clearTitle()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.inGameHud != null)
        {
            mc.inGameHud.clearTitle();
        }
    }

    @Override
    public void showToast(String icon, String title, String description)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.getToastManager() != null)
        {
            mc.getToastManager().add(new MappetToast(icon, title, description));
        }
    }

    @Override
    public int getPerspectiveValue()
    {
        return ClientControl.getPerspective();
    }

    @Override
    public String getClipboardValue()
    {
        return ClientControl.getClipboard();
    }

    @Override
    public Object getSettingValue(String key)
    {
        return ClientControl.getSetting(key);
    }

    @Override
    public boolean setSettingValue(String key, Object value)
    {
        return ClientControl.setSettingValue(key, value);
    }

    @Override
    public List<String> getSettingKeys()
    {
        return ClientControl.getSettingKeys();
    }

    @Override
    public boolean saveSettings()
    {
        return ClientControl.saveSettings();
    }

    @Override
    public ScriptVector getResolutionVector()
    {
        return ClientControl.getScaledResolution();
    }

    @Override
    public ScriptVector getMousePositionNow()
    {
        return ClientControl.getMousePositionNow();
    }
}
