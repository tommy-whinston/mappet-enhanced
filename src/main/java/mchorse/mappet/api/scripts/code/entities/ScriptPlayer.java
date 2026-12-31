package mchorse.mappet.api.scripts.code.entities;

import com.google.common.hash.Hashing;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import mchorse.aperture.network.common.PacketCameraState;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.ScriptServer;
import mchorse.mappet.api.scripts.code.client.MinecraftArmRender;
import mchorse.mappet.api.scripts.code.voicechat.ScriptVoiceChatPlayer;
import mchorse.mappet.api.scripts.code.client.MinecraftCamera;
import mchorse.mappet.api.scripts.code.client.MinecraftHUD;
import mchorse.mappet.api.scripts.code.items.ScriptInventory;
import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.client.IMinecraftArmRender;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftHUD;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatPlayer;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.mixins.ServerPlayerEntityAccessor;
import mchorse.mappet.utils.ClientLanguage;
import mchorse.mappet.utils.MappetText;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientControl;
import mchorse.mappet.network.common.scripts.PacketEntityRotations;
import mchorse.mappet.network.common.scripts.PacketServerData;
import mchorse.mappet.network.common.scripts.PacketSound;
import mchorse.mappet.network.common.ui.PacketCloseUI;
import mchorse.mappet.network.common.ui.PacketUI;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mappet.utils.ClientControlCallbacks;
import mchorse.mappet.utils.MorphVisibilityManager;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketMorphPlayer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import net.minecraft.item.PotionItem;
import net.minecraft.util.UseAction;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class ScriptPlayer extends ScriptEntity<ServerPlayerEntity> implements IScriptPlayer
{

    private IScriptInventory inventory;

    private IScriptInventory enderChest;

    public ScriptPlayer(ServerPlayerEntity entity)
    {
        super(entity);
    }

    @Override
    public ServerPlayerEntity getMinecraftPlayer()
    {
        return this.entity;
    }

    @Override
    public void setMotion(double x, double y, double z)
    {
        super.setMotion(x, y, z);

        this.entity.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(this.entity));
    }

    @Override
    public void setRotations(float pitch, float yaw, float yawHead)
    {
        super.setRotations(pitch, yaw, yawHead);

        Dispatcher.sendTo(new PacketEntityRotations(this.entity.getId(), yaw, yawHead, pitch), this.entity);
    }

    @Override
    public void swingArm(int arm)
    {
        super.swingArm(arm);

        this.entity.networkHandler.sendPacket(new EntityAnimationS2CPacket(this.entity, (byte) (arm == 1 ? 3 : 0)));
    }

    /* Player's methods */

    @Override
    public int getGameMode()
    {
        return this.entity.interactionManager.getGameMode().getId();
    }

    @Override
    public void setSpectating(IScriptEntity entity)
    {
        if (entity != null && this.entity.interactionManager.getGameMode() == GameMode.SPECTATOR)
        {
            this.entity.setCameraEntity(entity.getMinecraftEntity());
        }
    }

    @Override
    public boolean isSleeping()
    {
        return this.entity.isSleeping();
    }

    @Override
    public String getLanguage()
    {
        return ClientLanguage.get(this.entity.getUuid());
    }

    @Override
    public void soundUpdate()
    {
        this.sendControl("sound_update", new NbtCompound(), null);
    }

    @Override
    public void textureUpdate()
    {
        this.sendControl("texture_update", new NbtCompound(), null);
    }

    @Override
    public int getPing()
    {
        return this.entity.pingMilliseconds;
    }

    @Override
    public int getRespawnInvulnerability()
    {
        return ((ServerPlayerEntityAccessor) this.entity).mappet$getJoinInvulnerabilityTicks();
    }

    @Override
    public void loadResourcePack(String url, String hash)
    {
        this.entity.networkHandler.sendPacket(new ResourcePackSendS2CPacket(url, hash, false, Text.empty()));
    }

    @Override
    public IScriptServer getServer()
    {
        return new ScriptServer(this.entity.server);
    }

    @Override
    public boolean isEat()
    {
        return this.entity.isUsingItem() && this.entity.getActiveItem().getUseAction() == UseAction.EAT;
    }

    @Override
    public boolean isDrink()
    {
        return this.entity.isUsingItem() && this.entity.getActiveItem().getUseAction() == UseAction.DRINK;
    }

    @Override
    public void disconnect(String reason)
    {
        this.entity.networkHandler.disconnect(MappetText.literal(reason));
    }

    @Override
    public void setPerspective(Integer perspective)
    {
        NbtCompound data = new NbtCompound();
        data.putInt("value", perspective == null ? 0 : perspective);
        this.sendControl("perspective_set", data, null);
    }

    @Override
    public void getPerspective(Consumer<Object> callback)
    {
        this.sendControl("perspective_get", new NbtCompound(), ClientControlCallbacks.request(callback));
    }

    @Override
    public void setClipboard(String text)
    {
        NbtCompound data = new NbtCompound();
        data.putString("value", text == null ? "" : text);
        this.sendControl("clipboard_set", data, null);
    }

    @Override
    public void getClipboard(Consumer<Object> callback)
    {
        this.sendControl("clipboard_get", new NbtCompound(), ClientControlCallbacks.request(callback));
    }

    @Override
    public void openWebLink(String address)
    {
        NbtCompound data = new NbtCompound();
        data.putString("value", address == null ? "" : address);
        this.sendControl("web_link", data, null);
    }

    @Override
    public void setMousePosition(int x, int y, boolean insideWindow)
    {
        NbtCompound data = new NbtCompound();
        data.putInt("x", x);
        data.putInt("y", y);
        data.putBoolean("inside", insideWindow);
        this.sendControl("mouse_set", data, null);
    }

    @Override
    public void getMousePosition(Consumer<Object> callback, boolean insideWindow)
    {
        NbtCompound data = new NbtCompound();
        data.putBoolean("inside", insideWindow);
        this.sendControl("mouse_get", data, ClientControlCallbacks.request(callback));
    }

    @Override
    public void setSetting(String key, Object value)
    {
        NbtCompound data = new NbtCompound();
        data.putString("key", key == null ? "" : key);
        data.putString("value", value == null ? "" : String.valueOf(value));
        this.sendControl("setting_set", data, null);
    }

    @Override
    public void getSetting(String key, Consumer<Object> callback)
    {
        NbtCompound data = new NbtCompound();
        data.putString("key", key == null ? "" : key);
        this.sendControl("setting_get", data, ClientControlCallbacks.request(callback));
    }

    @Override
    public void getResolution(Consumer<Object> callback)
    {
        this.sendControl("resolution_get", new NbtCompound(), ClientControlCallbacks.request(callback));
    }

    @Override
    public IMinecraftCamera getCamera()
    {
        return new MinecraftCamera(this.entity);
    }

    @Override
    public IMinecraftHUD getMinecraftHUD(String hud)
    {
        return new MinecraftHUD(this.entity, hud);
    }

    @Override
    public IMinecraftArmRender getArmRender(int hand)
    {
        return new MinecraftArmRender(this.entity, hand);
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

    private void sendControl(String action, NbtCompound data, UUID request)
    {
        Dispatcher.sendTo(new PacketClientControl(action, request, data), this.entity);
    }

    @Override
    public void setGameMode(int gameMode)
    {
        GameMode type = GameMode.byId(gameMode);

        if (gameMode >= 0 && gameMode <= 3)
        {
            this.entity.changeGameMode(type);
        }
    }

    @Override
    public IScriptInventory getInventory()
    {
        if (this.inventory == null)
        {
            this.inventory = new ScriptInventory(this.entity.getInventory());
        }

        return this.inventory;
    }

    @Override
    public IScriptInventory getEnderChest()
    {
        if (this.enderChest == null)
        {
            this.enderChest = new ScriptInventory(this.entity.getEnderChestInventory());
        }

        return this.enderChest;
    }

    @Override
    public void executeCommand(String command)
    {
        this.entity.getServer().getCommandManager().executeWithPrefix(this.entity.getCommandSource(), command);
    }

    @Override
    public void setSpawnPoint(double x, double y, double z)
    {
        this.entity.setSpawnPoint(this.entity.getWorld().getRegistryKey(), BlockPos.ofFloored(x, y, z), 0F, true, false);
    }

    @Override
    public ScriptVector getSpawnPoint()
    {
        BlockPos pos = this.entity.getSpawnPointPosition();

        if (pos == null)
        {
            pos = this.entity.getServerWorld().getSpawnPos();
        }

        return new ScriptVector(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public boolean isFlying()
    {
        return this.entity.getAbilities().flying;
    }

    @Override
    public float getWalkSpeed()
    {
        return this.entity.getAbilities().getWalkSpeed();
    }

    @Override
    public void setFlyingEnabled(boolean enabled)
    {
        this.entity.getAbilities().allowFlying = enabled;
        this.entity.sendAbilitiesUpdate();
    }

    @Override
    public float getFlySpeed()
    {
        return this.entity.getAbilities().getFlySpeed();
    }

    @Override
    public void setFlySpeed(float speed)
    {
        this.entity.getAbilities().setFlySpeed(speed);
        this.entity.sendAbilitiesUpdate();
    }

    @Override
    public void resetFlySpeed()
    {
        this.setFlySpeed(0.05F);
    }

    @Override
    public void setWalkSpeed(float speed)
    {
        this.entity.getAbilities().setWalkSpeed(speed);
        this.entity.sendAbilitiesUpdate();
    }

    @Override
    public void resetWalkSpeed()
    {
        this.setWalkSpeed(0.1F);
    }

    @Override
    public float getCooldown(IScriptItemStack item)
    {
        if (item == null || item.isEmpty())
        {
            return 0;
        }

        return this.entity.getItemCooldownManager().getCooldownProgress(item.getMinecraftItemStack().getItem(), 0);
    }

    @Override
    public float getCooldown(int inventorySlot)
    {
        return this.getCooldown(this.getInventory().getStack(inventorySlot));
    }

    @Override
    public void setCooldown(IScriptItemStack item, int ticks)
    {
        if (item != null && !item.isEmpty())
        {
            this.entity.getItemCooldownManager().set(item.getMinecraftItemStack().getItem(), ticks);
        }
    }

    @Override
    public void setCooldown(int inventorySlot, int ticks)
    {
        this.setCooldown(this.getInventory().getStack(inventorySlot), ticks);
    }

    @Override
    public void resetCooldown(IScriptItemStack item)
    {
        if (item != null && !item.isEmpty())
        {
            this.entity.getItemCooldownManager().remove(item.getMinecraftItemStack().getItem());
        }
    }

    @Override
    public void resetCooldown(int inventorySlot)
    {
        this.resetCooldown(this.getInventory().getStack(inventorySlot));
    }

    @Override
    public int getHotbarIndex()
    {
        return this.entity.getInventory().selectedSlot;
    }

    @Override
    public void setHotbarIndex(int slot)
    {
        if (slot < 0 || slot >= 9)
        {
            return;
        }

        this.entity.getInventory().selectedSlot = slot;

        this.entity.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(slot));
    }

    @Override
    public void send(String message)
    {
        this.entity.sendMessage(MappetText.literal(MappetText.require(message, "player.send()")));
    }

    @Override
    public void sendRaw(INBT message)
    {
        if (message == null)
        {
            return;
        }

        String json = message instanceof INBTCompound ? ((INBTCompound) message).dumpJSON() : message.stringify();

        try
        {
            Text component = Text.Serializer.fromJson(json);

            if (component != null)
            {
                this.entity.sendMessage(component);
            }
        }
        catch (Exception ignored)
        {
        }
    }

    @Override
    public String getSkin()
    {
        try
        {
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures =
                this.entity.getServer().getSessionService().getTextures(this.entity.getGameProfile(), false);
            MinecraftProfileTexture skin = textures.get(MinecraftProfileTexture.Type.SKIN);

            if (skin != null)
            {
                /* PlayerSkinProvider registers 1.20 textures under SHA-1(getHash()). */
                String hash = Hashing.sha1().hashUnencodedChars(skin.getHash()).toString();
                return "minecraft:skins/" + hash;
            }
        }
        catch (RuntimeException ignored)
        {}

        return "minecraft:skins/" + Formatting.strip(this.getName().toLowerCase());
    }

    @Override
    public void sendTitleDurations(int fadeIn, int idle, int fadeOut)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new TitleFadeS2CPacket(fadeIn, idle, fadeOut));
    }

    @Override
    public void sendTitle(String title)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new TitleS2CPacket(MappetText.literal(MappetText.require(title, "player.sendTitle()"))));
    }

    @Override
    public void sendSubtitle(String title)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new SubtitleS2CPacket(MappetText.literal(MappetText.require(title, "player.sendSubtitle()"))));
    }

    @Override
    public void sendActionBar(String title)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new OverlayMessageS2CPacket(MappetText.literal(MappetText.require(title, "player.sendActionBar()"))));
    }

    /* XP methods */

    @Override
    public void setXp(int level, int points)
    {
        this.entity.addExperienceLevels(-this.getXpLevel() - 1);
        this.entity.addExperienceLevels(level);
        this.entity.addExperience(points);
    }

    @Override
    public void addXp(int points)
    {
        this.entity.addExperience(points);
    }

    @Override
    public int getXpLevel()
    {
        return this.entity.experienceLevel;
    }

    @Override
    public int getXpPoints()
    {
        return (int) (this.entity.experienceProgress * this.entity.getNextLevelExperience());
    }

    @Override
    public void setHunger(int value)
    {
        this.entity.getHungerManager().setFoodLevel(value);
    }

    @Override
    public int getHunger()
    {
        return this.entity.getHungerManager().getFoodLevel();
    }

    @Override
    public void setSaturation(float value)
    {
        this.entity.getHungerManager().setSaturationLevel(value);
    }

    @Override
    public float getSaturation()
    {
        return this.entity.getHungerManager().getSaturationLevel();
    }

    /* Sounds */

    @Override
    public void playSound(String event, double x, double y, double z, float volume, float pitch)
    {
        WorldUtils.playSound(this.entity, event, x, y, z, volume, pitch);
    }

    @Override
    public void playSound(String event, String soundCategory, double x, double y, double z, float volume, float pitch)
    {
        WorldUtils.playSound(this.entity, event, soundCategory, x, y, z, volume, pitch);
    }

    @Override
    public void playSound(String event, String soundCategory, double x, double y, double z)
    {
        WorldUtils.playSound(this.entity, event, soundCategory, x, y, z, 1F, 1F);
    }

    @Override
    public void stopSound(String event, String category)
    {
        Identifier id = event == null || event.isEmpty() ? null : Identifier.tryParse(event);
        SoundCategory soundCategory = category == null || category.isEmpty() ? null : SoundCategory.valueOf(category.toUpperCase(java.util.Locale.ROOT));
        this.entity.networkHandler.sendPacket(new StopSoundS2CPacket(id, soundCategory));
    }

    @Override
    public void playStaticSound(String event, float volume, float pitch)
    {
        this.playStaticSound(event, "master", volume, pitch);
    }

    @Override
    public void playStaticSound(String event, String soundCategory, float volume, float pitch)
    {
        Dispatcher.sendTo(new PacketSound(event, soundCategory, volume, pitch), this.entity);
    }

    /* Mappet stuff */


    @Override
    public AbstractMorph getMorph()
    {
        IMorphing cap = Morphing.get(this.entity);

        if (cap != null)
        {
            return cap.getCurrentMorph();
        }

        return super.getMorph();
    }

    @Override
    public boolean setMorph(AbstractMorph morph)
    {
        ICharacter character = Character.get(this.entity);

        if (character != null)
        {
            character.setLocalMorph(null);
        }

        if (morph == null)
        {
            MorphAPI.demorph(this.entity);
        }
        else
        {
            MorphAPI.morph(this.entity, morph, true);
        }

        return true;
    }

    @Override
    public void setLocalMorph(AbstractMorph morph)
    {
        ICharacter character = Character.get(this.entity);

        if (character != null)
        {
            character.setLocalMorph(morph);
        }

        /* PacketMorphPlayer changes only the target client's morph capability.
         * Sending it to this player alone keeps the morph local: the server
         * player and other clients aren't touched. */
        mchorse.metamorph.network.Dispatcher.sendTo(new PacketMorphPlayer(this.entity.getId(), morph), this.entity);
    }

    @Override
    public AbstractMorph getLocalMorph()
    {
        ICharacter character = Character.get(this.entity);

        return character == null ? null : character.getLocalMorph();
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, IScriptPlayer viewer)
    {
        if (viewer != null)
        {
            MorphVisibilityManager.set(this.entity, viewer.getMinecraftPlayer(), morph);
        }
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, List<IScriptPlayer> viewers)
    {
        if (viewers == null || viewers.isEmpty())
        {
            return;
        }

        for (IScriptPlayer viewer : viewers)
        {
            if (viewer != null)
            {
                MorphVisibilityManager.set(this.entity, viewer.getMinecraftPlayer(), morph);
            }
        }
    }

    @Override
    public boolean openUI(IMappetUIBuilder in, boolean defaultData)
    {
        if (!(in instanceof MappetUIBuilder))
        {
            return false;
        }

        MappetUIBuilder builder = (MappetUIBuilder) in;

        ICharacter character = Character.get(this.entity);
        boolean noContext = character.getUIContext() == null;

        if (!noContext)
        {
            character.getUIContext().close();
        }

        UI ui = builder.getUI();
        UIContext context = new UIContext(ui, this.entity, builder.getScript(), builder.getFunction());

        character.setUIContext(context);
        Dispatcher.sendTo(new PacketUI(ui), this.getMinecraftPlayer());

        if (defaultData)
        {
            context.populateDefaultData();
        }

        context.clearChanges();

        return noContext;
    }

    @Override
    public void closeUI()
    {
        Dispatcher.sendTo(new PacketCloseUI(), this.getMinecraftPlayer());
    }

    @Override
    public void sendToClient(Object data)
    {
        Dispatcher.sendTo(new PacketServerData(ScriptFactory.toNbtCompound(data)), this.getMinecraftPlayer());
    }

    @Override
    public void sendToClient(String channel, Object data)
    {
        Dispatcher.sendTo(new PacketServerData(ScriptFactory.toNbtCompound(data, channel)), this.getMinecraftPlayer());
    }

    @Override
    public IMappetUIContext getUIContext()
    {
        ICharacter character = Character.get(this.entity);
        UIContext context = character.getUIContext();

        return context == null ? null : new MappetUIContext(context);
    }

    @Override
    public Set<String> getFactions()
    {
        Set<String> factions = new HashSet<>();

        ICharacter character = Character.get(entity);
        if (character != null)
        {
            factions = character.getStates().getFactionNames();
        }

        return factions;
    }


    /* HUD scenes API */

    @Override
    public boolean setupHUD(String id)
    {
        return Character.get(this.entity).setupHUD(id, true);
    }

    @Override
    public void changeHUDMorph(String id, int index, AbstractMorph morph)
    {
        if (morph == null)
        {
            return;
        }

        Character.get(this.entity).changeHUDMorph(id, index, MorphUtils.toNBT(morph));
    }

    @Override
    public void changeHUDMorph(String id, int index, INBTCompound morph)
    {
        if (morph == null)
        {
            return;
        }

        Character.get(this.entity).changeHUDMorph(id, index, morph.getNbtCompound());
    }

    @Override
    public void closeHUD(String id)
    {
        Character.get(this.entity).closeHUD(id);
    }

    @Override
    public void closeAllHUD()
    {
        Character.get(this.entity).closeAllHUD();
    }

    @Override
    public INBTCompound getDisplayedHUDs()
    {
        ICharacter character = Character.get(this.entity);
        NbtCompound tag = ((Character) character).getDisplayedHUDsTag();
        return new ScriptNBTCompound(tag);
    }

    @Override
    public INBTCompound getGlobalDisplayedHUDs()
    {
        ICharacter character = Character.get(this.entity);
        NbtCompound tag = ((Character) character).getGlobalDisplayedHUDsTag();
        return new ScriptNBTCompound(tag);
    }

    /* Aperture API */

    @Override
    public void playScene(String sceneName)
    {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("aperture"))
        {
            this.playApertureScene(sceneName, true);
        }
    }

    @Override
    public void stopScene()
    {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("aperture"))
        {
            this.playApertureScene("", false);
        }
    }
    private void playApertureScene(String sceneName, boolean toPlay)
    {
        mchorse.aperture.network.Dispatcher.sendTo(new PacketCameraState(sceneName, toPlay), this.entity);
    }

    /* Simple Voice Chat API */

    @Override
    public IScriptVoiceChatPlayer getVoiceChat()
    {
        return VoicechatCompat.isModLoaded() ? new ScriptVoiceChatPlayer(this.entity.getUuid()) : null;
    }
}
