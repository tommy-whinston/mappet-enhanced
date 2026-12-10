package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptInventory;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.utils.MappetText;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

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
    public boolean setupHUD(String id)
    {
        if (id == null || id.isEmpty())
        {
            return false;
        }

        HUDScene scene = ClientHUDLibrary.copy(id);

        /* Setting up an already displayed scene replaces it with a fresh copy,
         * so setupHUD doubles as a refresh. */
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
    public IMappetUIContext getUIContext()
    {
        UIContext context = ClientUI.getUIContext();

        return context == null ? null : new MappetUIContext(context);
    }

    @Override
    public void openUI(IMappetUIBuilder builder)
    {
        ClientUI.open(this.player, builder, null, null);
    }

    @Override
    public void closeUI()
    {
        ClientUI.close();
    }
}
