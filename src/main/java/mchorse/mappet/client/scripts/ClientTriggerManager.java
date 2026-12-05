package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side registry of server-stored client triggers.
 *
 * <p>Only client-safe blocks are executed: scripts and sounds. Server-only
 * blocks are ignored with a log message.</p>
 */
public final class ClientTriggerManager
{
    private static final ClientTriggerManager INSTANCE = new ClientTriggerManager();

    private final Map<String, Trigger> triggers = new LinkedHashMap<String, Trigger>();
    private final Map<AbstractTriggerBlock, Integer> counters = new HashMap<AbstractTriggerBlock, Integer>();
    private boolean joinPending;

    private ClientTriggerManager() {}

    public static ClientTriggerManager get()
    {
        return INSTANCE;
    }

    public void receive(NbtCompound data)
    {
        this.triggers.clear();
        this.counters.clear();

        if (data != null)
        {
            for (String key : data.getKeys())
            {
                Trigger trigger = new Trigger();

                trigger.deserializeNBT(data.getCompound(key));
                this.triggers.put(key, trigger);
            }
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

    public void leave()
    {
        this.run("client_leave", null);
        this.reset();
    }

    public void run(String id, NbtCompound data)
    {
        Trigger trigger = this.triggers.get(id);

        if (trigger == null)
        {
            return;
        }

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

            if (block instanceof ScriptTriggerBlock script)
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
            else if (block instanceof SoundTriggerBlock sound)
            {
                this.playSound(sound.string);
            }
            else if (block instanceof CommandTriggerBlock command)
            {
                this.runCommand(command.string);
            }
            else
            {
                Mappet.LOGGER.warn("Client trigger '{}' contains a server-only block {}; ignored", id, block.getClass().getSimpleName());
            }
        }
    }

    private void runCommand(String command)
    {
        if (command == null || command.isEmpty() || MinecraftClient.getInstance().player == null)
        {
            return;
        }

        String value = command.startsWith("/") ? command.substring(1) : command;

        if (!value.isEmpty())
        {
            MinecraftClient.getInstance().player.networkHandler.sendCommand(value);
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
    }
}
