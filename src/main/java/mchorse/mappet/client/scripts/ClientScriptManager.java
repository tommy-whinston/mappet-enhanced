package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesPush;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import javax.script.ScriptException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side registry of server-stored client scripts. The server sends a
 * snapshot on join and after every change; this class compiles the snapshot
 * with the normal Nashorn pipeline and runs each script's {@code main}.
 */
public final class ClientScriptManager
{
    private static final ClientScriptManager INSTANCE = new ClientScriptManager();

    private final Map<String, Script> scripts = new LinkedHashMap<String, Script>();
    private final ScriptManager compiler = new ScriptManager(null, true, true, new ClientScriptFactory());
    private static final long STATE_SYNC_INTERVAL = 5000L;

    private States states;
    private boolean statesLoaded;
    private boolean statesDirty;
    private long lastStatesSync;
    private NbtCompound lastSyncedStates;
    private int inlineCounter;

    private ClientScriptManager() {}

    public static ClientScriptManager get()
    {
        return INSTANCE;
    }

    /** Client states are kept in memory while connected to a server. */
    public States getStates()
    {
        if (this.states == null)
        {
            this.states = new States().clientSide();
        }

        return this.states;
    }

    public boolean isStatesLoaded()
    {
        return this.statesLoaded;
    }

    /** Marks states as changed; the actual sync happens on a timer or logout. */
    public void saveStates()
    {
        if (this.statesLoaded && this.states != null)
        {
            this.statesDirty = true;
        }
    }

    /** Sends a dirty state snapshot to the server at most once per 5 seconds. */
    public void tickStates()
    {
        if (!this.statesDirty || !this.statesLoaded || this.states == null)
        {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - this.lastStatesSync >= STATE_SYNC_INTERVAL)
        {
            this.pushStates();
        }
    }

    public void pushStates()
    {
        if (!this.statesLoaded || this.states == null)
        {
            return;
        }

        NbtCompound data = this.states.serializeNBT();

        if (data.equals(this.lastSyncedStates))
        {
            this.lastStatesSync = System.currentTimeMillis();
            this.statesDirty = false;

            return;
        }

        try
        {
            Dispatcher.sendToServer(new PacketClientStatesPush(data));

            this.lastSyncedStates = data;
            this.lastStatesSync = System.currentTimeMillis();
            this.statesDirty = false;
        }
        catch (Throwable ignored)
        {
            /* The connection may already be closing. The next periodic sync
             * or the server-side copy will remain authoritative. */
        }
    }

    /** Replaces in-memory states with the authoritative server snapshot. */
    public void applyServerStates(NbtCompound data)
    {
        States states = this.getStates();

        states.deserializeNBT(data == null ? new NbtCompound() : data);
        this.statesLoaded = true;
        this.statesDirty = false;
        this.lastSyncedStates = states.serializeNBT();
        this.lastStatesSync = System.currentTimeMillis();
    }

    /** Kept for compatibility with older callers. */
    public void applyRemoteStates(NbtCompound data)
    {
        this.applyServerStates(data);
    }

    public void flushStates()
    {
        this.pushStates();
    }

    public void receive(NbtCompound data)
    {
        Map<String, Script> next = new LinkedHashMap<String, Script>();
        NbtList list = data == null ? null : data.getList("Scripts", NbtElement.COMPOUND_TYPE);

        if (list != null)
        {
            for (int i = 0; i < list.size(); i++)
            {
                NbtCompound entry = list.getCompound(i);
                String id = entry.getString("Id");

                if (id.isEmpty())
                {
                    continue;
                }

                id = normalizeId(id);

                Script current = this.scripts.get(id);
                boolean unique = entry.getBoolean("Unique");
                byte[] code = entry.getByteArray("Code");

                if (current != null && current.unique == unique
                    && Arrays.equals(current.code.getBytes(StandardCharsets.UTF_8), code))
                {
                    next.put(id, current);
                }
                else
                {
                    Script script = new Script();

                    script.deserializeNBT(entry);
                    script.setId(id);
                    next.put(id, script);
                }
            }
        }

        this.scripts.clear();
        this.scripts.putAll(next);

        /* Only changed scripts and their dependents are recompiled. */
        this.compiler.replaceInMemoryIncremental(next.values());

        Mappet.LOGGER.info("Received {} Mappet client script(s)", this.scripts.size());
    }

    public Script getCachedScript(String id)
    {
        return this.scripts.get(normalizeId(id));
    }

    public ClientScriptEvent execute(String id, String function, String code)
    {
        id = normalizeId(id);

        Script script = this.scripts.get(id);

        if (script == null && code != null)
        {
            script = new Script();
            script.setId(id);
            script.code = code;
            this.scripts.put(id, script);
            this.compiler.replaceInMemoryIncremental(this.scripts.values());
        }
        else if (script != null && code != null && !code.equals(script.code))
        {
            script.code = code;
            this.compiler.replaceInMemoryIncremental(this.scripts.values());
        }

        return this.execute(id, function, null, null, true);
    }

    public ClientScriptEvent execute(String id, String function)
    {
        return this.execute(id, function, (UIContext) null, (NbtCompound) null);
    }

    public ClientScriptEvent execute(String id, String function, UIContext uiContext)
    {
        return this.execute(id, function, uiContext, null);
    }

    public ClientScriptEvent execute(String id, String function, NbtCompound data)
    {
        return this.execute(id, function, null, data);
    }

    public ClientScriptEvent execute(String id, String function, UIContext uiContext, NbtCompound data)
    {
        return this.execute(id, function, uiContext, data, false);
    }

    private ClientScriptEvent execute(String id, String function, UIContext uiContext, NbtCompound data, boolean reportErrors)
    {
        id = normalizeId(id);

        if (function == null || function.isEmpty())
        {
            function = "main";
        }

        Script script = this.compiler.getCompiledScript(id);

        if (script == null)
        {
            Mappet.LOGGER.warn("Client script '{}' is missing or failed to compile", id);
            Mappet.logClientWarn("Client script '" + id + "' is missing or failed to compile");

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, "Compilation failed, see client logs");
            }

            return null;
        }

        try
        {
            ClientScriptEvent event = new ClientScriptEvent(MinecraftClient.getInstance(), id, function, uiContext, data);

            script.executeWithEvent(function, event);

            return event;
        }
        catch (NoSuchMethodException e)
        {
            /* Not every script needs a main; absence is not an error unless
             * the user explicitly runs this script from the dashboard. */
            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        catch (ScriptException e)
        {
            String error = errorText(e);

            Mappet.LOGGER.error("Client script '{}' failed in {}: {}", id, function, error);
            Mappet.logClientError("Client script '" + id + "' failed in " + function + ": " + error);

            if (reportErrors)
            {
                String fileName = e.getFileName() == null ? id : e.getFileName();

                this.reportError("mappet.error.script.error", id, fileName, e.getLineNumber(), e.getColumnNumber(), error);
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Client script '{}' failed in {}: {}", id, function, e.getMessage());
            Mappet.logClientError("Client script '" + id + "' failed in " + function + ": " + e.getMessage());

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        finally
        {
            this.saveStates();
        }

        return null;
    }

    private static String errorText(ScriptException error)
    {
        String message = error.getMessage();

        if (message == null)
        {
            return "";
        }

        /* Nashorn prints the column right next to the line number. */
        return message.replaceAll("(line number \\d+)\\((\\d+)\\)", "$1 ($2)");
    }

    private void reportError(String key, Object... args)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            ClientTriggerManager manager = ClientTriggerManager.get();

            manager.pushChatSuppression();

            try
            {
                /* Literal text lets Minecraft apply the § formatting codes
                 * from the language string (translatable components keep them
                 * as plain text on some versions). */
                mc.player.sendMessage(Text.literal(I18n.translate(key, args)), false);
            }
            finally
            {
                manager.popChatSuppression();
            }
        }
    }

    public void executeCommand(String id, String function, NbtCompound data)
    {
        this.execute(id, function, null, data, true);
    }

    public ClientScriptEvent executeInline(String code, NbtCompound data)
    {
        return this.executeInline(code, data, false);
    }

    public void executeInlineCommand(String code)
    {
        this.executeInline(code, null, true);
    }

    private ClientScriptEvent executeInline(String code, NbtCompound data, boolean reportErrors)
    {
        if (code == null || code.isBlank())
        {
            return null;
        }

        String id = "__inline_" + (this.inlineCounter++);
        Script script = new Script();

        script.setId(id);
        script.code = "function main(c)\n{\n" + code + "\n}";

        ScriptManager manager = new ScriptManager(null, true, true, new ClientScriptFactory());

        manager.putInMemory(id, script);
        manager.compileInMemory();

        Script compiled = manager.getCompiledScript(id);

        if (compiled == null)
        {
            Mappet.LOGGER.warn("Inline client script failed to compile");
            Mappet.logClientWarn("Inline client script failed to compile");

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, "Compilation failed, see client logs");
            }

            return null;
        }

        try
        {
            ClientScriptEvent event = new ClientScriptEvent(MinecraftClient.getInstance(), id, "main", null, data);

            compiled.executeWithEvent("main", event);

            return event;
        }
        catch (NoSuchMethodException e)
        {
            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        catch (ScriptException e)
        {
            String error = errorText(e);

            Mappet.LOGGER.error("Inline client script failed: {}", error);
            Mappet.logClientError("Inline client script failed: " + error);

            if (reportErrors)
            {
                String fileName = e.getFileName() == null ? id : e.getFileName();

                this.reportError("mappet.error.script.error", id, fileName, e.getLineNumber(), e.getColumnNumber(), error);
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Inline client script failed: {}", e.getMessage());
            Mappet.logClientError("Inline client script failed: " + e.getMessage());

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        finally
        {
            this.saveStates();
        }

        return null;
    }

    public void runAll()
    {
        if (MinecraftClient.getInstance().player == null)
        {
            return;
        }

        for (String id : new ArrayList<String>(this.scripts.keySet()))
        {
            this.execute(id, "main");
        }
    }

    public Collection<String> getIds()
    {
        return new ArrayList<String>(this.scripts.keySet());
    }

    private static String normalizeId(String id)
    {
        return id != null && id.endsWith(".js") ? id.substring(0, id.length() - 3) : id;
    }

    public void reset()
    {
        this.pushStates();
        ClientScriptFactory.clearObjects();
        this.states = null;
        this.statesLoaded = false;
        this.statesDirty = false;
        this.lastSyncedStates = null;
        this.scripts.clear();
        this.compiler.replaceInMemoryIncremental(Collections.emptyList());
    }
}
