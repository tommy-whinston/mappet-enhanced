package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClientScriptPlayer implements IScriptPlayer
{
    private final ClientPlayerEntity player;

    public ClientScriptPlayer(ClientPlayerEntity player)
    {
        this.player = player;
    }

    @Override
    public String getName()
    {
        return this.player.getName().getString();
    }

    @Override
    public ClientPlayerEntity getMinecraftPlayer()
    {
        return this.player;
    }

    @Override
    public String getUUID()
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
    public IScriptEntity getVehicle()
    {
        return this.player.getVehicle() == null ? null : new ClientScriptEntity(this.player.getVehicle());
    }

    @Override
    public float getHealth()
    {
        return this.player.getHealth();
    }

    @Override
    public float getMaxHealth()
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
    public int getXPLevel()
    {
        return this.player.experienceLevel;
    }

    @Override
    public int getXP()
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
    public int getSelectedSlot()
    {
        return this.player.getInventory().selectedSlot;
    }

    @Override
    public List<IScriptItemStack> getInventory()
    {
        List<IScriptItemStack> items = new ArrayList<>();

        for (int i = 0; i < this.player.getInventory().size(); i++)
        {
            items.add(new ClientScriptItemStack(this.player.getInventory().getStack(i)));
        }

        return items;
    }

    @Override
    public IScriptItemStack getItem(int slot)
    {
        if (slot < 0 || slot >= this.player.getInventory().size())
        {
            return new ClientScriptItemStack(null);
        }

        return new ClientScriptItemStack(this.player.getInventory().getStack(slot));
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
            this.player.sendMessage(Text.literal(message), false);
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
    public mchorse.mappet.api.scripts.user.client.IMinecraftCamera getCamera()
    {
        return new ClientCamera();
    }

    @Override
    public mchorse.mappet.api.scripts.user.client.IMinecraftHUD getMinecraftHUD(String hud)
    {
        return new ClientHud(hud);
    }

    @Override
    public mchorse.mappet.api.scripts.user.client.IMinecraftArmRender getArmRender(int hand)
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
}
