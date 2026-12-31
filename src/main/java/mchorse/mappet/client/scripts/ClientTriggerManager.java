package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.integration.ClientTriggerBlocks;
import mchorse.mappet.client.api.ClientTriggerResult;
import mchorse.mappet.api.misc.hotkeys.TriggerHotkey;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;
import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.events.PacketPlayerGUI;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Client-side registry of server-stored client triggers.
 *
 * <p>Only client-safe actions are executed: client scripts, sounds and
 * commands. Server actions are ignored with a log message.</p>
 */
public final class ClientTriggerManager
{
    private static final ClientTriggerManager INSTANCE = new ClientTriggerManager();

    private final Map<String, Trigger> triggers = new LinkedHashMap<String, Trigger>();
    private final Map<AbstractTriggerBlock, Integer> counters = new HashMap<AbstractTriggerBlock, Integer>();
    private boolean joinPending;
    private boolean scriptsReady;
    private boolean settingsReceived;
    private boolean initialized;
    private boolean wasAlive;
    private RegistryKey<World> lastDimension;
    private float lastHealth = -1;
    private boolean lastSneaking;
    private boolean lastSprinting;
    private int lastHotbarSlot = -1;
    private int lastVehicleId = Integer.MIN_VALUE;
    private boolean lastSleeping;
    private String lastGui;
    private String lastScreenId;
    private boolean lastWasContainer;
    private boolean lastUsingItem;
    private ItemStack lastUseItem = ItemStack.EMPTY;
    private int lastUseTimeLeft;
    private int lastFoodLevel = -1;
    private int lastExperienceLevel = -1;
    private int lastTotalExperience = -1;
    private boolean lastFallFlying;
    private boolean lastSwimming;
    private int chatSuppressDepth;
    private boolean runningChat;

    private ClientTriggerManager() {}

    public static ClientTriggerManager get()
    {
        return INSTANCE;
    }

    public void receive(Map<String, Trigger> triggers)
    {
        this.triggers.clear();
        this.counters.clear();

        if (triggers != null)
        {
            this.triggers.putAll(triggers);
        }

        StringBuilder summary = new StringBuilder();

        for (Map.Entry<String, Trigger> entry : this.triggers.entrySet())
        {
            if (!summary.isEmpty())
            {
                summary.append(", ");
            }

            summary.append(entry.getKey()).append('=').append(entry.getValue().blocks.size());
        }

        Mappet.LOGGER.info("Received {} Mappet client trigger(s): {}", this.triggers.size(), summary);

        this.settingsReceived = true;
        ClientScriptManager.get().setPriorityScripts(this.getScriptIds());

        this.tryJoin();
    }

    public void markJoin()
    {
        this.joinPending = true;
        this.tryJoin();
    }

    public void setScriptsReady(boolean ready)
    {
        this.scriptsReady = ready;
        this.tryJoin();
    }

    public void tryJoin()
    {
        if (!this.joinPending || !this.settingsReceived || !this.scriptsReady
            || !ClientScriptManager.get().isStatesLoaded()
            || !ClientHUDLibrary.isLoaded())
        {
            return;
        }

        /* Settings can arrive without a client_join trigger; in that case
         * there is nothing to run, but waiting for the trigger map prevents
         * losing the event if settings are still in flight. */
        if (!this.triggers.containsKey("client_join"))
        {
            return;
        }

        this.joinPending = false;
        this.run("client_join", null);
    }

    public Set<String> getScriptIds()
    {
        Set<String> ids = new HashSet<String>();

        for (Trigger trigger : this.triggers.values())
        {
            ids.addAll(getScriptIds(trigger));
        }

        return ids;
    }

    public static Set<String> getScriptIds(Trigger trigger)
    {
        Set<String> ids = new HashSet<String>();

        if (trigger == null)
        {
            return ids;
        }

        for (AbstractTriggerBlock block : trigger.blocks)
        {
            if (block instanceof ClientScriptTriggerBlock script && !script.inline && !script.string.isEmpty())
            {
                ids.add(script.string);
            }
        }

        return ids;
    }

    /** Client-only death, respawn and dimension events. */
    public void tick(MinecraftClient client)
    {
        if (client.player == null || client.world == null)
        {
            return;
        }

        boolean alive = client.player.isAlive() && client.player.getHealth() > 0;
        RegistryKey<World> dimension = client.world.getRegistryKey();

        if (!this.initialized)
        {
            this.initialized = true;
            this.wasAlive = alive;
            this.lastDimension = dimension;
            this.lastHealth = client.player.getHealth();
            this.lastSneaking = client.player.isSneaking();
            this.lastSprinting = client.player.isSprinting();
            this.lastHotbarSlot = client.player.getInventory().selectedSlot;
            this.lastVehicleId = client.player.getVehicle() == null ? -1 : client.player.getVehicle().getId();
            this.lastSleeping = client.player.isSleeping();
            this.lastGui = client.currentScreen == null ? "" : client.currentScreen.getClass().getName();
            this.lastScreenId = ClientScreenIds.of(client.currentScreen);
            this.lastWasContainer = client.currentScreen instanceof HandledScreen;
            this.lastUsingItem = client.player.isUsingItem();
            this.lastUseItem = client.player.getActiveItem().copy();
            this.lastUseTimeLeft = client.player.getItemUseTimeLeft();
            this.lastFoodLevel = client.player.getHungerManager().getFoodLevel();
            this.lastExperienceLevel = client.player.experienceLevel;
            this.lastTotalExperience = client.player.totalExperience;
            this.lastFallFlying = client.player.isFallFlying();
            this.lastSwimming = client.player.isSwimming();

            return;
        }

        if (this.wasAlive && !alive)
        {
            this.run("client_death", null);
        }
        else if (!this.wasAlive && alive)
        {
            this.run("client_respawn", null);
        }

        this.wasAlive = alive;

        if (this.lastDimension != null && !this.lastDimension.equals(dimension))
        {
            NbtCompound data = new NbtCompound();

            data.putString("dimension", dimension.getValue().toString());
            this.run("client_dimension", data);
        }

        this.lastDimension = dimension;

        float health = client.player.getHealth();

        if (health != this.lastHealth)
        {
            if (health < this.lastHealth)
            {
                NbtCompound data = new NbtCompound();

                data.putFloat("damage", this.lastHealth - health);
                data.putFloat("health", health);
                this.run("client_damage", data);
            }

            NbtCompound data = new NbtCompound();

            data.putFloat("health", health);
            data.putFloat("previous", this.lastHealth);
            data.putFloat("change", health - this.lastHealth);
            this.run("client_health_change", data);
        }

        this.lastHealth = health;

        boolean sneaking = client.player.isSneaking();

        if (sneaking != this.lastSneaking)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("sneaking", sneaking);
            this.run("client_sneak", data);
        }

        this.lastSneaking = sneaking;

        boolean sprinting = client.player.isSprinting();

        if (sprinting != this.lastSprinting)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("sprinting", sprinting);
            this.run("client_sprint", data);
        }

        this.lastSprinting = sprinting;

        int food = client.player.getHungerManager().getFoodLevel();

        if (food != this.lastFoodLevel)
        {
            NbtCompound data = new NbtCompound();

            data.putInt("food", food);
            data.putInt("previous", this.lastFoodLevel);
            data.putFloat("saturation", client.player.getHungerManager().getSaturationLevel());
            this.run("client_food_change", data);
        }

        this.lastFoodLevel = food;

        int level = client.player.experienceLevel;
        int totalExperience = client.player.totalExperience;

        if (level != this.lastExperienceLevel || totalExperience != this.lastTotalExperience)
        {
            NbtCompound data = new NbtCompound();

            data.putInt("level", level);
            data.putInt("experience", totalExperience);
            data.putInt("previous_level", this.lastExperienceLevel);
            data.putInt("previous_experience", this.lastTotalExperience);
            this.run("client_xp_change", data);
        }

        this.lastExperienceLevel = level;
        this.lastTotalExperience = totalExperience;

        boolean fallFlying = client.player.isFallFlying();

        if (fallFlying != this.lastFallFlying)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("flying", fallFlying);
            this.run("client_elytra", data);
        }

        this.lastFallFlying = fallFlying;

        boolean swimming = client.player.isSwimming();

        if (swimming != this.lastSwimming)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("swimming", swimming);
            this.run("client_swim", data);
        }

        this.lastSwimming = swimming;

        boolean usingItem = client.player.isUsingItem();

        if (usingItem && !this.lastUsingItem)
        {
            ItemStack item = client.player.getActiveItem();
            NbtCompound data = new NbtCompound();

            data.putString("state", "start");
            data.putString("item", Registries.ITEM.getId(item.getItem()).toString());
            data.putInt("count", item.getCount());
            data.putInt("duration", client.player.getItemUseTimeLeft());
            this.run("client_item_use", data);
        }
        else if (!usingItem && this.lastUsingItem)
        {
            ItemStack item = this.lastUseItem;
            boolean finished = this.lastUseTimeLeft <= 1;
            NbtCompound data = new NbtCompound();

            data.putString("state", finished ? "finish" : "stop");
            data.putString("item", Registries.ITEM.getId(item.getItem()).toString());
            data.putInt("count", item.getCount());
            data.putInt("duration", this.lastUseTimeLeft);
            this.run("client_item_use", data);
        }

        if (usingItem)
        {
            this.lastUseItem = client.player.getActiveItem().copy();
            this.lastUseTimeLeft = client.player.getItemUseTimeLeft();
        }

        this.lastUsingItem = usingItem;

        int slot = client.player.getInventory().selectedSlot;

        if (slot != this.lastHotbarSlot)
        {
            NbtCompound data = new NbtCompound();

            data.putInt("slot", slot);
            data.putInt("previous", this.lastHotbarSlot);
            this.run("client_hotbar_slot", data);
        }

        this.lastHotbarSlot = slot;

        Entity vehicle = client.player.getVehicle();
        int vehicleId = vehicle == null ? -1 : vehicle.getId();

        if (vehicleId != this.lastVehicleId)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("riding", vehicle != null);

            if (vehicle != null)
            {
                data.putString("entity", vehicle.getUuidAsString());
                data.putString("entity_name", vehicle.getName().getString());
                data.putString("entity_type", Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());
            }

            this.run("client_riding", data);
            this.run("client_ride_entity", data.copy());
        }

        this.lastVehicleId = vehicleId;

        boolean sleeping = client.player.isSleeping();

        if (sleeping != this.lastSleeping)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("sleeping", sleeping);
            this.run("client_sleep", data);
        }

        this.lastSleeping = sleeping;

        String gui = client.currentScreen == null ? "" : client.currentScreen.getClass().getName();
        String screenId = ClientScreenIds.of(client.currentScreen);
        boolean container = client.currentScreen instanceof HandledScreen;

        if (!gui.equals(this.lastGui) || !screenId.equals(this.lastScreenId))
        {
            if (!this.lastGui.isEmpty() || (this.lastScreenId != null && !this.lastScreenId.isEmpty()))
            {
                NbtCompound data = new NbtCompound();

                data.putString("gui", this.lastGui == null ? "" : this.lastGui);
                data.putString("screen", this.lastScreenId == null ? "" : this.lastScreenId);
                data.putString("screen_class", this.lastGui == null ? "" : this.lastGui);
                this.run("client_gui_close", data);

                if (this.lastWasContainer)
                {
                    this.run("client_container_close", data.copy());
                }

                Dispatcher.sendToServer(new PacketPlayerGUI(false, this.lastGui == null ? "" : this.lastGui));
            }

            if (!gui.isEmpty() || !screenId.isEmpty())
            {
                NbtCompound data = new NbtCompound();

                data.putString("gui", gui);
                data.putString("screen", screenId);
                data.putString("screen_class", gui);
                this.run("client_gui_open", data);

                if (container)
                {
                    this.run("client_container_open", data.copy());
                }

                Dispatcher.sendToServer(new PacketPlayerGUI(true, gui));
            }
        }

        this.lastGui = gui;
        this.lastScreenId = screenId;
        this.lastWasContainer = container;
    }

    public void leave()
    {
        this.run("client_leave", null);
        this.reset();
    }

    private NbtCompound prepareEventData(NbtCompound data)
    {
        if (data == null)
        {
            data = new NbtCompound();
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null)
        {
            data.putString("_subject", client.player.getUuidAsString());
        }

        if (data.contains("entity"))
        {
            String entity = data.getString("entity");

            if (!entity.isEmpty())
            {
                data.putString("_object", entity);
            }
        }

        return data;
    }

    public boolean run(String id, NbtCompound data)
    {
        return this.runResult(id, data).isCanceled();
    }

    public ClientTriggerResult runResult(String id, NbtCompound data)
    {
        if (!ClientScriptManager.get().isStatesLoaded())
        {
            return ClientTriggerResult.NOT_CANCELED;
        }

        if (!this.scriptsReady && !"client_leave".equals(id))
        {
            return ClientTriggerResult.NOT_CANCELED;
        }

        Trigger trigger = this.triggers.get(id);

        if (trigger == null)
        {
            return ClientTriggerResult.NOT_CANCELED;
        }

        data = this.prepareEventData(data);

        if ("client_chat".equals(id))
        {
            if (this.runningChat)
            {
                return ClientTriggerResult.NOT_CANCELED;
            }

            this.runningChat = true;

            try
            {
                return this.execute(id, trigger, data);
            }
            finally
            {
                this.runningChat = false;
            }
        }

        return this.execute(id, trigger, data);
    }

    /** Prevents chat messages sent by a client script from re-triggering client_chat. */
    public void pushChatSuppression()
    {
        this.chatSuppressDepth++;
    }

    public void popChatSuppression()
    {
        if (this.chatSuppressDepth > 0)
        {
            this.chatSuppressDepth--;
        }
    }

    public boolean isChatSuppressed()
    {
        return this.chatSuppressDepth > 0;
    }

    public void runHotkey(TriggerHotkey hotkey, boolean down)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || hotkey == null || !this.scriptsReady
            || !ClientScriptManager.get().isStatesLoaded())
        {
            return;
        }

        DataContext context = new DataContext(client.player)
                .set("key", hotkey.keycode)
                .set("down", down ? 1 : 0);

        try
        {
            if (!hotkey.enabled.check(context))
            {
                return;
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to check client hotkey condition", e);

            return;
        }

        NbtCompound data = new NbtCompound();

        data.putInt("key", hotkey.keycode);
        data.putInt("down", down ? 1 : 0);
        data.putString("key_name", ClientScriptInput.getKeyName(hotkey.keycode));

        this.execute("hotkey", hotkey.trigger, data);
    }

    private ClientTriggerResult execute(String id, Trigger trigger, NbtCompound data)
    {
        boolean canceled = false;
        String cancelReason = null;

        for (AbstractTriggerBlock block : trigger.blocks)
        {
            int frequency = Math.max(block.frequency, 1);
            int counter = this.counters.getOrDefault(block, 0) + 1;

            if (counter < frequency)
            {
                this.counters.put(block, counter);

                continue;
            }

            this.counters.put(block, 0);

            if (block instanceof ClientScriptTriggerBlock script)
            {
                ClientScriptEvent event = null;

                if (script.inline)
                {
                    if (!script.code.isEmpty())
                    {
                        event = ClientScriptManager.get().executeInline(script.code, data);
                    }
                }
                else if (!script.string.isEmpty())
                {
                    event = ClientScriptManager.get().execute(script.string, script.function, data);
                }

                if (event != null && event.isCanceled())
                {
                    canceled = true;
                    cancelReason = event.getCancelReason();

                    break;
                }
            }
            else if (block instanceof ScriptTriggerBlock)
            {
                Mappet.LOGGER.warn("Client trigger '{}' contains a server script action; ignored", id);
                Mappet.logClientWarn("Client trigger '" + id + "' contains a server script action; ignored");
            }
            else if (block instanceof SoundTriggerBlock sound)
            {
                this.playSound(sound.string);
            }
            else if (block instanceof StateTriggerBlock state)
            {
                this.runState(state);
            }
            else if (block instanceof MorphTriggerBlock morph)
            {
                this.runMorph(morph);
            }
            else if (block instanceof CommandTriggerBlock command)
            {
                this.runCommand(command.string);
            }
            else if (ClientTriggerBlocks.execute(block, data))
            {
                /* Handled by an addon-registered client trigger block. */
            }
            else
            {
                Mappet.LOGGER.warn("Client trigger '{}' contains a server-only block {}; ignored", id, block.getClass().getSimpleName());
                Mappet.logClientWarn("Client trigger '" + id + "' contains a server-only block " + block.getClass().getSimpleName() + "; ignored");
            }
        }

        return canceled ? new ClientTriggerResult(true, cancelReason) : ClientTriggerResult.NOT_CANCELED;
    }

    private void runState(StateTriggerBlock block)
    {
        block.apply(ClientScriptManager.get().getStates());
        ClientScriptManager.get().saveStates();
    }

    private void runMorph(MorphTriggerBlock block)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null)
        {
            return;
        }

        AbstractMorph morph = block.morph == null ? null : MorphManager.INSTANCE.morphFromNBT(block.morph);

        if (morph == null)
        {
            MorphAPI.demorph(client.player);
        }
        else
        {
            MorphAPI.morph(client.player, morph, true);
        }
    }

    private void runCommand(String command)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (command == null || command.isEmpty() || client.player == null)
        {
            return;
        }

        String value = command.startsWith("/") ? command.substring(1) : command;

        if (value.isEmpty())
        {
            return;
        }

        /* In singleplayer the client owns the integrated server, so client
         * actions can execute commands with full permissions regardless of
         * whether cheats are enabled. In multiplayer keep vanilla behaviour
         * and let the server check the player's permissions. */
        if (client.isInSingleplayer())
        {
            IntegratedServer server = client.getServer();
            ServerPlayerEntity serverPlayer = server == null ? null : server.getPlayerManager().getPlayer(client.player.getUuid());

            if (serverPlayer != null)
            {
                ServerCommandSource source = serverPlayer.getCommandSource().withLevel(4);

                server.execute(() -> server.getCommandManager().executeWithPrefix(source, value));

                return;
            }
        }

        /* Always send the command packet instead of relying on the client's
         * command tree: proxies and permission plugins may not expose the
         * command client-side, even though the server accepts it. */
        client.player.networkHandler.sendChatCommand(value);
    }

    private void playSound(String sound)
    {
        if (sound.isEmpty())
        {
            return;
        }

        Identifier id = Identifier.tryParse(sound);

        if (id == null)
        {
            return;
        }

        SoundEvent event = Registries.SOUND_EVENT.get(id);

        if (event != null)
        {
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(event, 1.0F));
        }
    }

    public void reset()
    {
        this.triggers.clear();
        this.counters.clear();
        this.joinPending = false;
        this.scriptsReady = false;
        this.settingsReceived = false;
        this.initialized = false;
        this.wasAlive = false;
        this.lastDimension = null;
        this.lastHealth = -1;
        this.lastSneaking = false;
        this.lastSprinting = false;
        this.lastHotbarSlot = -1;
        this.lastVehicleId = Integer.MIN_VALUE;
        this.lastSleeping = false;
        this.lastGui = null;
        this.lastScreenId = null;
        this.lastWasContainer = false;
        this.lastUsingItem = false;
        this.lastUseItem = ItemStack.EMPTY;
        this.lastUseTimeLeft = 0;
        this.lastFoodLevel = -1;
        this.lastExperienceLevel = -1;
        this.lastTotalExperience = -1;
        this.lastFallFlying = false;
        this.lastSwimming = false;
        this.chatSuppressDepth = 0;
        this.runningChat = false;
    }
}
