package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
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
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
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
import java.util.LinkedHashMap;
import java.util.Map;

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
    private boolean initialized;
    private boolean wasAlive;
    private RegistryKey<World> lastDimension;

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

        if (this.joinPending)
        {
            this.joinPending = false;
            this.run("client_join", null);
        }
    }

    public void markJoin()
    {
        if (!this.triggers.isEmpty())
        {
            this.run("client_join", null);
        }
        else
        {
            this.joinPending = true;
        }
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
    }

    public void leave()
    {
        this.run("client_leave", null);
        this.reset();
    }

    public void run(String id, NbtCompound data)
    {
        if (!ClientScriptManager.get().isStatesLoaded())
        {
            return;
        }

        Trigger trigger = this.triggers.get(id);

        if (trigger == null)
        {
            return;
        }

        this.execute(id, trigger, data);
    }

    public void runHotkey(TriggerHotkey hotkey, boolean down)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || hotkey == null)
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

        this.execute("hotkey", hotkey.trigger, data);
    }

    private void execute(String id, Trigger trigger, NbtCompound data)
    {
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
                if (script.inline)
                {
                    if (!script.code.isEmpty())
                    {
                        ClientScriptManager.get().executeInline(script.code, data);
                    }
                }
                else if (!script.string.isEmpty())
                {
                    ClientScriptManager.get().execute(script.string, script.function, data);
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
            else
            {
                Mappet.LOGGER.warn("Client trigger '{}' contains a server-only block {}; ignored", id, block.getClass().getSimpleName());
                Mappet.logClientWarn("Client trigger '" + id + "' contains a server-only block " + block.getClass().getSimpleName() + "; ignored");
            }
        }
    }

    private void runState(StateTriggerBlock block)
    {
        States states = ClientScriptManager.get().getStates();

        if (block.mode == StateTriggerBlock.StateMode.ADD && block.value instanceof Number)
        {
            states.add(block.string, ((Number) block.value).doubleValue());
        }
        else if (block.mode == StateTriggerBlock.StateMode.SET)
        {
            if (block.value instanceof Number)
            {
                states.setNumber(block.string, ((Number) block.value).doubleValue());
            }
            else if (block.value instanceof String)
            {
                states.setString(block.string, (String) block.value);
            }
        }
        else
        {
            states.resetMasked(block.string);
        }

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

        if (!client.player.networkHandler.sendCommand(value))
        {
            Mappet.logClientWarn("Client command failed to parse: " + value);
        }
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
        this.initialized = false;
        this.wasAlive = false;
        this.lastDimension = null;
    }
}
