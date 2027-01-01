package mchorse.mappet.api.scripts.code.entities;

import com.google.common.hash.Hashing;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import mchorse.aperture.network.common.PacketCameraState;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.integration.ScriptExtensions;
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
import mchorse.mappet.api.ui.UIProject;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.events.RegisterScriptVariablesEvent;
import mchorse.mappet.utils.ScriptUtils;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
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
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.network.packet.s2c.play.ClearTitleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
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
import net.minecraft.world.World;
import net.minecraft.item.PotionItem;
import net.minecraft.util.UseAction;

import javax.script.ScriptEngine;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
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
        this.loadResourcePack(url, hash, false, "");
    }

    @Override
    public void loadResourcePack(String url, String hash, boolean required, String prompt)
    {
        Text promptText = prompt == null || prompt.isEmpty() ? Text.empty() : MappetText.literal(prompt);

        this.entity.networkHandler.sendPacket(new ResourcePackSendS2CPacket(
            url == null ? "" : url,
            hash == null ? "" : hash,
            required,
            promptText
        ));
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
            this.inventory = new ScriptInventory(this.entity.getInventory(), this.entity);
        }

        return this.inventory;
    }

    @Override
    public IScriptInventory getEnderChest()
    {
        if (this.enderChest == null)
        {
            this.enderChest = new ScriptInventory(this.entity.getEnderChestInventory(), this.entity);
        }

        return this.enderChest;
    }

    @Override
    public int executeCommand(String command)
    {
        if (command == null)
        {
            return 0;
        }

        String normalized = command.startsWith("/") ? command.substring(1) : command;

        return this.entity.getServer().getCommandManager().executeWithPrefix(this.entity.getCommandSource(), normalized);
    }

    @Override
    public java.util.List<IScriptEntity> getEntities(String selector)
    {
        return this.selectEntities(selector, this.entity.getCommandSource());
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks)
    {
        this.scheduleScript(script, function, delayTicks, new Object[0]);
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks, Object... args)
    {
        if (CommonProxy.eventHandler != null)
        {
            CommonProxy.eventHandler.addExecutable(new mchorse.mappet.api.scripts.code.scheduling.ScheduledScriptFork(
                new DataContext(this.entity), script, function, delayTicks, args));
        }
    }

    @Override
    public boolean isOp()
    {
        return mchorse.mappet.api.scripts.code.player.PlayerExtras.isOp(this);
    }

    @Override
    public int getPermissionLevel()
    {
        return mchorse.mappet.api.scripts.code.player.PlayerExtras.getPermissionLevel(this);
    }

    @Override
    public boolean hasPermissionLevel(int level)
    {
        return mchorse.mappet.api.scripts.code.player.PlayerExtras.hasPermissionLevel(this, level);
    }

    @Override
    public int getFactionScore(String id)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.getScore(this, id);
    }

    @Override
    public boolean hasFaction(String id)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.hasFaction(this, id);
    }

    @Override
    public void setFactionScore(String id, int score)
    {
        mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.setScore(this, id, score);
    }

    @Override
    public void addFactionScore(String id, int amount)
    {
        mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.addScore(this, id, amount);
    }

    @Override
    public boolean joinFaction(String id)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.join(this, id);
    }

    @Override
    public boolean leaveFaction(String id)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.leave(this, id);
    }

    @Override
    public String getFactionAttitude(String id)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptFactionSupport.getAttitude(this, id);
    }

    private final mchorse.mappet.api.scripts.code.content.ScriptQuestManager questManager =
        new mchorse.mappet.api.scripts.code.content.ScriptQuestManager();

    @Override
    public boolean startQuest(String questId)
    {
        return this.questManager.start(this, questId);
    }

    @Override
    public String getQuestState(String questId)
    {
        return this.questManager.getState(this, questId);
    }

    @Override
    public boolean setQuestState(String questId, String state)
    {
        return this.questManager.setState(this, questId, state);
    }

    @Override
    public boolean completeQuest(String questId)
    {
        return this.questManager.complete(this, questId);
    }

    @Override
    public boolean failQuest(String questId)
    {
        return this.questManager.fail(this, questId);
    }

    @Override
    public java.util.List<String> getActiveQuests()
    {
        return this.questManager.getActive(this);
    }

    @Override
    public double getObjective(String questId, String objectiveId)
    {
        return this.questManager.getProgress(this, questId, objectiveId);
    }

    @Override
    public double setObjective(String questId, String objectiveId, double value)
    {
        return this.questManager.setProgress(this, questId, objectiveId, value);
    }

    @Override
    public double addObjective(String questId, String objectiveId, double amount)
    {
        return this.questManager.addProgress(this, questId, objectiveId, amount);
    }

    @Override
    public boolean completeObjective(String questId, String objectiveId)
    {
        return this.questManager.completeObjective(this, questId, objectiveId);
    }

    @Override
    public boolean isObjectiveComplete(String questId, String objectiveId)
    {
        return this.questManager.isObjectiveComplete(this, questId, objectiveId);
    }

    @Override
    public void setSpawnPoint(double x, double y, double z)
    {
        this.setSpawnPoint(x, y, z, 0F, null);
    }

    @Override
    public void setSpawnPoint(double x, double y, double z, float angle)
    {
        this.setSpawnPoint(x, y, z, angle, null);
    }

    @Override
    public void setSpawnPoint(double x, double y, double z, float angle, String dimensionKey)
    {
        RegistryKey<World> dimension = this.entity.getWorld().getRegistryKey();

        if (dimensionKey != null && !dimensionKey.isEmpty())
        {
            Identifier id = Identifier.tryParse(dimensionKey);

            if (id != null)
            {
                RegistryKey<World> candidate = RegistryKey.of(RegistryKeys.WORLD, id);
                boolean valid = this.entity.getServer() != null && this.entity.getServer().getWorld(candidate) != null;

                if (valid)
                {
                    dimension = candidate;
                }
            }
        }

        this.entity.setSpawnPoint(dimension, BlockPos.ofFloored(x, y, z), angle, true, false);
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
    public String getSpawnPointDimension()
    {
        RegistryKey<World> dimension = this.entity.getSpawnPointDimension();

        return dimension == null ? this.entity.getWorld().getRegistryKey().getValue().toString() : dimension.getValue().toString();
    }

    @Override
    public float getSpawnPointAngle()
    {
        return this.entity.getSpawnAngle();
    }

    @Override
    public int getAir()
    {
        return this.entity.getAir();
    }

    @Override
    public void setAir(int ticks)
    {
        this.entity.setAir(ticks);
    }

    @Override
    public int getMaxAir()
    {
        return this.entity.getMaxAir();
    }

    @Override
    public float getExhaustion()
    {
        return this.entity.getHungerManager().getExhaustion();
    }

    @Override
    public void setExhaustion(float value)
    {
        this.entity.getHungerManager().setExhaustion(value);
    }

    @Override
    public void setFlying(boolean flying)
    {
        this.entity.getAbilities().flying = flying;
        this.entity.sendAbilitiesUpdate();
    }

    @Override
    public boolean isFlyingAllowed()
    {
        return this.entity.getAbilities().allowFlying;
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
    public void sendRaw(String json)
    {
        if (json == null || json.isEmpty())
        {
            return;
        }

        this.entity.sendMessage(parseRawText(json));
    }

    private static Text parseRawText(String json)
    {
        if (json == null || json.isEmpty())
        {
            return Text.empty();
        }

        try
        {
            Text text = Text.Serializer.fromJson(json);

            return text == null ? MappetText.literal(json) : text;
        }
        catch (Exception ignored)
        {
            return MappetText.literal(json);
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
    public void sendTitle(String title, String subtitle, int fadeIn, int idle, int fadeOut)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new TitleFadeS2CPacket(fadeIn, idle, fadeOut));

        if (title != null)
        {
            this.getMinecraftPlayer().networkHandler.sendPacket(new TitleS2CPacket(MappetText.literal(title)));
        }

        if (subtitle != null)
        {
            this.getMinecraftPlayer().networkHandler.sendPacket(new SubtitleS2CPacket(MappetText.literal(subtitle)));
        }
    }

    @Override
    public void sendTitleRaw(String titleJson, String subtitleJson, int fadeIn, int idle, int fadeOut)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new TitleFadeS2CPacket(fadeIn, idle, fadeOut));

        if (titleJson != null && !titleJson.isEmpty())
        {
            this.getMinecraftPlayer().networkHandler.sendPacket(new TitleS2CPacket(parseRawText(titleJson)));
        }

        if (subtitleJson != null && !subtitleJson.isEmpty())
        {
            this.getMinecraftPlayer().networkHandler.sendPacket(new SubtitleS2CPacket(parseRawText(subtitleJson)));
        }
    }

    @Override
    public void clearTitle()
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new ClearTitleS2CPacket(false));
    }

    @Override
    public void resetTitle()
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new ClearTitleS2CPacket(true));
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

    @Override
    public void sendActionBarRaw(String json)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new OverlayMessageS2CPacket(parseRawText(json)));
    }

    @Override
    public void sendTabHeaderFooter(String header, String footer)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new PlayerListHeaderS2CPacket(MappetText.literal(header), MappetText.literal(footer)));
    }

    @Override
    public void sendTabHeaderFooterRaw(String headerJson, String footerJson)
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new PlayerListHeaderS2CPacket(parseRawText(headerJson), parseRawText(footerJson)));
    }

    @Override
    public void clearTabHeaderFooter()
    {
        this.getMinecraftPlayer().networkHandler.sendPacket(new PlayerListHeaderS2CPacket(Text.empty(), Text.empty()));
    }

    @Override
    public boolean openInventory(IScriptInventory inventory, String title)
    {
        if (inventory == null)
        {
            return false;
        }

        Inventory mcInventory = inventory.getMinecraftInventory();

        if (mcInventory == null)
        {
            return false;
        }

        int size = mcInventory.size();

        if (size < 9 || size > 54 || size % 9 != 0)
        {
            return false;
        }

        int rows = size / 9;
        ScreenHandlerType<GenericContainerScreenHandler> type = getGenericContainerType(rows);

        if (type == null)
        {
            return false;
        }

        Text titleText = MappetText.literal(title == null || title.isEmpty() ? inventory.getName() : title);
        NamedScreenHandlerFactory factory = new SimpleNamedScreenHandlerFactory(
            (syncId, playerInventory, playerEntity) -> new GenericContainerScreenHandler(type, syncId, playerInventory, mcInventory, rows),
            titleText
        );
        OptionalInt result = this.entity.openHandledScreen(factory);

        return result.isPresent();
    }

    private static ScreenHandlerType<GenericContainerScreenHandler> getGenericContainerType(int rows)
    {
        switch (rows)
        {
            case 1: return ScreenHandlerType.GENERIC_9X1;
            case 2: return ScreenHandlerType.GENERIC_9X2;
            case 3: return ScreenHandlerType.GENERIC_9X3;
            case 4: return ScreenHandlerType.GENERIC_9X4;
            case 5: return ScreenHandlerType.GENERIC_9X5;
            case 6: return ScreenHandlerType.GENERIC_9X6;
            default: return null;
        }
    }

    @Override
    public boolean openBlockInventory(int x, int y, int z)
    {
        BlockEntity blockEntity = this.entity.getWorld().getBlockEntity(new BlockPos(x, y, z));

        if (blockEntity instanceof NamedScreenHandlerFactory factory)
        {
            return this.entity.openHandledScreen(factory).isPresent();
        }

        return false;
    }

    @Override
    public void closeInventory()
    {
        this.entity.closeHandledScreen();
    }

    /* Advancements and recipes */

    private Advancement findAdvancement(String advancementId)
    {
        if (advancementId == null || advancementId.isEmpty() || this.entity.getServer() == null)
        {
            return null;
        }

        Identifier id = Identifier.tryParse(advancementId);

        return id == null ? null : this.entity.getServer().getAdvancementLoader().get(id);
    }

    @Override
    public boolean grantAdvancement(String advancementId, String criterion)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        if (advancement == null || criterion == null || !advancement.getCriteria().containsKey(criterion))
        {
            return false;
        }

        return this.entity.getAdvancementTracker().grantCriterion(advancement, criterion);
    }

    @Override
    public boolean grantAdvancement(String advancementId)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        if (advancement == null)
        {
            return false;
        }

        PlayerAdvancementTracker tracker = this.entity.getAdvancementTracker();
        boolean changed = false;

        for (String criterion : advancement.getCriteria().keySet())
        {
            changed |= tracker.grantCriterion(advancement, criterion);
        }

        return changed || tracker.getProgress(advancement).isDone();
    }

    @Override
    public boolean revokeAdvancement(String advancementId, String criterion)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        if (advancement == null || criterion == null || !advancement.getCriteria().containsKey(criterion))
        {
            return false;
        }

        return this.entity.getAdvancementTracker().revokeCriterion(advancement, criterion);
    }

    @Override
    public boolean revokeAdvancement(String advancementId)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        if (advancement == null)
        {
            return false;
        }

        PlayerAdvancementTracker tracker = this.entity.getAdvancementTracker();
        boolean changed = false;

        for (String criterion : advancement.getCriteria().keySet())
        {
            changed |= tracker.revokeCriterion(advancement, criterion);
        }

        return changed;
    }

    @Override
    public boolean hasAdvancement(String advancementId)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        return advancement != null && this.entity.getAdvancementTracker().getProgress(advancement).isDone();
    }

    @Override
    public boolean hasAdvancementCriterion(String advancementId, String criterion)
    {
        Advancement advancement = this.findAdvancement(advancementId);

        if (advancement == null || criterion == null)
        {
            return false;
        }

        AdvancementProgress progress = this.entity.getAdvancementTracker().getProgress(advancement);

        for (String obtained : progress.getObtainedCriteria())
        {
            if (criterion.equals(obtained))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public int unlockRecipe(String recipeId)
    {
        if (recipeId == null || recipeId.isEmpty() || this.entity.getServer() == null)
        {
            return 0;
        }

        Identifier id = Identifier.tryParse(recipeId);

        if (id == null)
        {
            return 0;
        }

        Optional<? extends Recipe<?>> recipe = this.entity.getServer().getRecipeManager().get(id);

        if (recipe.isEmpty())
        {
            return 0;
        }

        return this.entity.unlockRecipes(Collections.singletonList((Recipe<?>) recipe.get()));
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
    public boolean openUI(String templateId, String script, String function, boolean defaultData)
    {
        if (templateId == null || templateId.isEmpty() || mchorse.mappet.Mappet.uis == null)
        {
            return false;
        }

        UIProject project = mchorse.mappet.Mappet.uis.load(templateId);

        if (project == null)
        {
            return false;
        }

        UI ui = project.createRuntimeUI();

        attachTemplateCallbacks(ui, project.callbacks);

        String handlerScript = script != null && !script.trim().isEmpty() ? script.trim()
            : (project.handlerScript == null ? "" : project.handlerScript.trim());
        String handlerFunction = function != null && !function.trim().isEmpty() ? function.trim()
            : (project.handlerFunction == null ? "handler" : project.handlerFunction.trim());
        ICharacter character = Character.get(this.entity);
        boolean noContext = character.getUIContext() == null;

        if (!noContext)
        {
            character.getUIContext().close();
        }

        UIContext context = new UIContext(ui, this.entity,
            handlerScript == null ? "" : handlerScript,
            handlerFunction == null ? "" : handlerFunction);

        character.setUIContext(context);
        Dispatcher.sendTo(new PacketUI(ui), this.getMinecraftPlayer());

        if (defaultData)
        {
            context.populateDefaultData();
        }

        context.clearChanges();

        return noContext;
    }

    private static void attachTemplateCallbacks(UI ui, Map<String, String> callbacks)
    {
        if (callbacks == null || callbacks.isEmpty() || Mappet.scripts == null)
        {
            return;
        }

        ScriptEngine engine = null;

        for (Map.Entry<String, String> entry : callbacks.entrySet())
        {
            String id = entry.getKey();
            String code = entry.getValue();

            if (id == null || id.isEmpty() || code == null || code.trim().isEmpty())
            {
                continue;
            }

            UIComponent component = findUIComponent(ui.root, id);

            if (component == null)
            {
                continue;
            }

            try
            {
                if (engine == null)
                {
                    engine = Mappet.scripts.createEngine();

                    synchronized (Mappet.EVENT_BUS)
                    {
                        Mappet.EVENT_BUS.post(new RegisterScriptVariablesEvent(engine));
                    }

                    ScriptExtensions.inject(engine, Mappet.scripts.isRestricted());
                    engine.put("mappet", Mappet.scripts.createScriptFactory());
                }

                String trimmed = code.trim();
                String source = (trimmed.startsWith("function") || trimmed.startsWith("(") || trimmed.startsWith("async"))
                    ? "(" + trimmed + ")" : "(function (event, component, uiContext, id) {\n" + code + "\n})";

                ScriptEngine previous = ScriptUtils.currentEngine();

                ScriptUtils.setCurrentEngine(engine);

                try
                {
                    Object result = engine.eval(source);

                    if (result instanceof ScriptObjectMirror mirror && mirror.isFunction())
                    {
                        component.callback(mirror);
                    }
                }
                finally
                {
                    ScriptUtils.setCurrentEngine(previous);
                }
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to compile UI callback '{}': {}", id, e.getMessage());
            }
        }
    }

    private static UIComponent findUIComponent(UIComponent component, String id)
    {
        if (component == null)
        {
            return null;
        }

        if (id.equals(component.id))
        {
            return component;
        }

        for (UIComponent child : component.getChildComponents())
        {
            UIComponent found = findUIComponent(child, id);

            if (found != null)
            {
                return found;
            }
        }

        return null;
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
