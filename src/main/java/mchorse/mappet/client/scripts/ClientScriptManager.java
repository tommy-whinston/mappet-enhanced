package mchorse.mappet.client.scripts;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.client.hud.ClientHudManager;
import mchorse.mappet.client.overlay.ClientWorldOverlay;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesPush;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mappet.network.common.scripts.PacketClientScriptsRequest;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import javax.script.ScriptException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.Inflater;

/**
 * Client-side registry of server-stored client scripts. The server sends a
 * snapshot on join and after every change; this class compiles the snapshot
 * with the normal Nashorn pipeline and runs each script's {@code main}.
 */
public final class ClientScriptManager
{
    private static final ClientScriptManager INSTANCE = new ClientScriptManager();

    private static final int MAX_CHUNKS = 4096;
    private static final int MAX_SNAPSHOT_SIZE = 16 * 1024 * 1024;
    private static final long TRANSFER_TIMEOUT = 30000L;

    private final Map<String, Script> scripts = new LinkedHashMap<String, Script>();
    private final Map<Long, Transfer> transfers = new LinkedHashMap<Long, Transfer>();
    private final Set<String> priorityScripts = new LinkedHashSet<String>();
    private final Set<String> pendingCompile = new LinkedHashSet<String>();
    private ScriptManager compiler = new ScriptManager(null, true, true, new ClientScriptFactory());
    private static final long STATE_SYNC_INTERVAL = 5000L;
    private static final long FULL_REQUEST_COOLDOWN = 2000L;
    private long latestTransfer = -1;
    private long version;
    private boolean loaded;
    private long lastFullRequest;

    private States states;
    private boolean statesLoaded;
    private boolean statesDirty;
    private long lastStatesSync;
    private NbtCompound lastSyncedStates;
    private int inlineCounter;

    private States localStates;
    private States globalStates;
    private String localStatesKey;
    private boolean localStatesLoaded;
    private boolean globalStatesLoaded;
    private NbtCompound lastLocalStatesSnapshot;
    private NbtCompound lastGlobalStatesSnapshot;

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

    private static File localStatesFolder()
    {
        File base = CommonProxy.configFolder == null ? new File("config", "mappet") : CommonProxy.configFolder;
        File folder = new File(base, "client_states");

        folder.mkdirs();

        return folder;
    }

    private static String sanitizeKey(String key)
    {
        if (key == null || key.isEmpty())
        {
            key = "unknown";
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < key.length(); i++)
        {
            char c = key.charAt(i);

            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == '_')
            {
                builder.append(c);
            }
            else
            {
                builder.append('_');
            }
        }

        String result = builder.toString();

        if (result.length() > 96)
        {
            result = result.substring(0, 96);
        }

        return result.isEmpty() ? "unknown" : result;
    }

    public String getLocalStatesKey()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null)
        {
            return "unknown";
        }

        if (!client.isInSingleplayer() && client.getCurrentServerEntry() != null)
        {
            return sanitizeKey(client.getCurrentServerEntry().address);
        }

        if (client.getServer() != null)
        {
            return "world_" + sanitizeKey(client.getServer().getSaveProperties().getLevelName());
        }

        if (!client.isInSingleplayer() && client.getNetworkHandler() != null)
        {
            try
            {
                return sanitizeKey(client.getNetworkHandler().getConnection().getAddress().toString());
            }
            catch (Exception e)
            {
                return "unknown";
            }
        }

        if (client.world != null)
        {
            return "world_" + sanitizeKey(client.world.getRegistryKey().getValue().toString());
        }

        return "unknown";
    }

    /** Local persistent states for the current server/world. */
    public States getLocalStates()
    {
        String key = this.getLocalStatesKey();

        if (this.localStates == null || !this.localStatesLoaded || !key.equals(this.localStatesKey))
        {
            this.saveLocalStates();
            this.localStatesKey = key;

            File file = new File(localStatesFolder(), key + ".json");
            States states = new States(file).clientSide();

            states.load();
            this.localStates = states;
            this.localStatesLoaded = true;
            this.lastLocalStatesSnapshot = states.serializeNBT();
        }

        return this.localStates;
    }

    /** Global persistent states shared between all servers and worlds. */
    public States getGlobalStates()
    {
        if (this.globalStates == null || !this.globalStatesLoaded)
        {
            File file = new File(localStatesFolder(), "_global.json");
            States states = new States(file).clientSide();

            states.load();
            this.globalStates = states;
            this.globalStatesLoaded = true;
            this.lastGlobalStatesSnapshot = states.serializeNBT();
        }

        return this.globalStates;
    }

    public void saveLocalStates()
    {
        if (this.localStates != null && this.localStatesLoaded)
        {
            NbtCompound snapshot = this.localStates.serializeNBT();

            if (this.lastLocalStatesSnapshot == null || !snapshot.equals(this.lastLocalStatesSnapshot))
            {
                this.localStates.save();
                this.lastLocalStatesSnapshot = snapshot;
            }
        }
    }

    public void saveGlobalStates()
    {
        if (this.globalStates != null && this.globalStatesLoaded)
        {
            NbtCompound snapshot = this.globalStates.serializeNBT();

            if (this.lastGlobalStatesSnapshot == null || !snapshot.equals(this.lastGlobalStatesSnapshot))
            {
                this.globalStates.save();
                this.lastGlobalStatesSnapshot = snapshot;
            }
        }
    }

    /** Version of the scripts currently available to triggers, or -1. */
    public long getLoadedVersion()
    {
        return this.loaded ? this.version : -1L;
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
        this.saveLocalStates();
        this.saveGlobalStates();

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
        ClientTriggerManager.get().tryJoin();
    }

    /** Kept for compatibility with older callers. */
    public void applyRemoteStates(NbtCompound data)
    {
        this.applyServerStates(data);
    }

    public void flushStates()
    {
        this.saveStates();
        this.saveLocalStates();
        this.saveGlobalStates();
        this.pushStates();
    }

    public void receiveChunk(int kind, long version, long baseVersion, long transferId, int index, int total, boolean compressed, int size, byte[] data)
    {
        /* The login preload already has this version; ignore the duplicate
         * full snapshot instead of reassembling and recompiling it. */
        if (kind == PacketClientScripts.KIND_FULL
            && (this.loaded && version == this.version || ClientScriptPreloader.isPreloading(version)))
        {
            return;
        }

        long now = System.currentTimeMillis();

        this.transfers.entrySet().removeIf(entry -> now - entry.getValue().started > TRANSFER_TIMEOUT);

        if (transferId < this.latestTransfer)
        {
            return;
        }

        if (transferId > this.latestTransfer)
        {
            this.latestTransfer = transferId;
            this.transfers.clear();
        }

        if (kind != PacketClientScripts.KIND_FULL && kind != PacketClientScripts.KIND_DELTA)
        {
            return;
        }

        if (total <= 0 || total > MAX_CHUNKS || index < 0 || index >= total || data == null
            || size < 0 || size > MAX_SNAPSHOT_SIZE)
        {
            return;
        }

        Transfer transfer = this.transfers.get(transferId);

        if (transfer == null)
        {
            transfer = new Transfer(kind, version, baseVersion, total, compressed, size);
            this.transfers.put(transferId, transfer);
        }

        if (transfer.kind != kind || transfer.version != version || transfer.baseVersion != baseVersion
            || transfer.total != total || transfer.compressed != compressed || transfer.size != size)
        {
            this.transfers.remove(transferId);

            return;
        }

        if (transfer.chunks[index] == null)
        {
            transfer.chunks[index] = data;
            transfer.received += 1;
        }

        if (transfer.received < total)
        {
            return;
        }

        this.transfers.remove(transferId);

        try
        {
            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(64, size));

            for (byte[] chunk : transfer.chunks)
            {
                output.write(chunk);
            }

            byte[] bytes = output.toByteArray();

            if (compressed)
            {
                bytes = inflate(bytes, size);
            }

            ByteBuf buffer = Unpooled.wrappedBuffer(bytes);

            try
            {
                NbtCompound tag = NBTUtils.readInfiniteTag(buffer);

                if (kind == PacketClientScripts.KIND_FULL)
                {
                    this.applyFull(tag, version);
                }
                else
                {
                    this.applyDelta(tag, version, baseVersion);
                }
            }
            finally
            {
                buffer.release();
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Failed to receive Mappet client scripts", e);
            Mappet.logClientError("Failed to receive Mappet client scripts: " + e.getMessage());
        }
    }

    private static byte[] inflate(byte[] data, int expected) throws IOException
    {
        if (expected < 0 || expected > MAX_SNAPSHOT_SIZE)
        {
            throw new IOException("Invalid Mappet client scripts size: " + expected);
        }

        Inflater inflater = new Inflater();

        try
        {
            inflater.setInput(data);

            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(64, expected));
            byte[] buffer = new byte[8192];

            while (!inflater.finished())
            {
                int count;

                try
                {
                    count = inflater.inflate(buffer);
                }
                catch (java.util.zip.DataFormatException e)
                {
                    throw new IOException(e);
                }

                if (count <= 0)
                {
                    if (inflater.needsInput() || inflater.needsDictionary())
                    {
                        break;
                    }

                    continue;
                }

                output.write(buffer, 0, count);

                if (output.size() > MAX_SNAPSHOT_SIZE)
                {
                    throw new IOException("Mappet client scripts snapshot is too large");
                }
            }

            return output.toByteArray();
        }
        finally
        {
            inflater.end();
        }
    }

    private void applyFull(NbtCompound data, long version)
    {
        if (version < this.version)
        {
            return;
        }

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
                next.put(id, this.readScript(id, entry));
            }
        }

        ClientTaskScheduler.reset();
        this.scripts.clear();
        this.scripts.putAll(next);
        this.pendingCompile.clear();
        this.pendingCompile.addAll(this.applyCompilerSnapshot(next));
        this.compilePriority();
        this.version = version;
        this.loaded = true;
        ClientTriggerManager.get().setScriptsReady(true);

        Mappet.LOGGER.info("Received {} Mappet client script(s)", this.scripts.size());
    }

    private void applyDelta(NbtCompound data, long version, long baseVersion)
    {
        if (version <= this.version)
        {
            return;
        }

        if (!this.loaded || baseVersion != this.version || version != baseVersion + 1)
        {
            this.requestFull();

            return;
        }

        Map<String, Script> next = new LinkedHashMap<String, Script>(this.scripts);
        NbtList list = data == null ? null : data.getList("Scripts", NbtElement.COMPOUND_TYPE);

        if (list != null)
        {
            for (int i = 0; i < list.size(); i++)
            {
                NbtCompound entry = list.getCompound(i);
                String id = entry.getString("Id");

                if (!id.isEmpty())
                {
                    id = normalizeId(id);
                    next.put(id, this.readScript(id, entry));
                }
            }
        }

        NbtList removed = data == null ? null : data.getList("Removed", NbtElement.STRING_TYPE);

        if (removed != null)
        {
            for (int i = 0; i < removed.size(); i++)
            {
                next.remove(normalizeId(removed.getString(i)));
            }
        }

        ClientTaskScheduler.reset();
        this.scripts.clear();
        this.scripts.putAll(next);
        this.pendingCompile.removeIf(id -> !next.containsKey(id));
        this.pendingCompile.addAll(this.applyCompilerSnapshot(next));
        this.compilePriority();
        this.version = version;
    }

    private Set<String> applyCompilerSnapshot(Map<String, Script> next)
    {
        Set<String> changed = this.compiler.applyInMemory(next.values());
        Set<String> removed = new LinkedHashSet<String>(changed);

        removed.removeAll(next.keySet());

        if (!removed.isEmpty())
        {
            this.compiler.compileScripts(removed);
            changed.removeAll(removed);
        }

        return changed;
    }

    private Script readScript(String id, NbtCompound entry)
    {
        Script current = this.scripts.get(id);
        byte[] code = entry.getByteArray("Code");

        if (current != null && Arrays.equals(current.code.getBytes(StandardCharsets.UTF_8), code))
        {
            return current;
        }

        Script script = new Script();

        script.deserializeNBT(entry);
        script.setId(id);

        return script;
    }

    public void requestFullSnapshot()
    {
        this.lastFullRequest = 0;
        this.requestFull();
    }

    private void requestFull()
    {
        long now = System.currentTimeMillis();

        if (now - this.lastFullRequest < FULL_REQUEST_COOLDOWN)
        {
            return;
        }

        this.lastFullRequest = now;
        Dispatcher.sendToServer(new PacketClientScriptsRequest());
    }

    /** Applies scripts that were compiled during the login phase. */
    public void applyPrecompiled(ScriptManager compiler, Collection<Script> definitions, long version)
    {
        /* A newer full snapshot may have arrived while the login preload was
         * still compiling; never overwrite newer scripts with older ones. */
        if (this.loaded && version <= this.version)
        {
            return;
        }

        ClientTaskScheduler.reset();
        this.compiler = compiler;
        this.scripts.clear();

        for (Script script : definitions)
        {
            String id = normalizeId(script.getId());

            if (id != null && !id.isEmpty())
            {
                this.scripts.put(id, script);
            }
        }

        this.pendingCompile.clear();
        this.version = version;
        this.loaded = true;
        ClientTriggerManager.get().setScriptsReady(true);
    }

    /** Scripts used by join/tick/hotkey triggers are compiled first. */
    public void setPriorityScripts(Collection<String> ids)
    {
        this.priorityScripts.clear();
        this.addPriorityScripts(ids);
    }

    public void addPriorityScripts(Collection<String> ids)
    {
        if (ids == null)
        {
            return;
        }

        for (String id : ids)
        {
            id = normalizeId(id);

            if (id != null && !id.isEmpty())
            {
                this.priorityScripts.add(id);
            }
        }

        if (this.loaded)
        {
            this.compilePriority();
        }
    }

    /** Compiles a couple of remaining scripts per client tick. */
    public void tickCompile()
    {
        if (!this.loaded || this.pendingCompile.isEmpty())
        {
            return;
        }

        this.compilePriority();

        if (this.pendingCompile.isEmpty())
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (String id : this.pendingCompile)
        {
            ids.add(id);

            if (ids.size() >= 2)
            {
                break;
            }
        }

        this.pendingCompile.removeAll(ids);
        this.compiler.compileScripts(ids);
    }

    private void compilePriority()
    {
        if (this.pendingCompile.isEmpty())
        {
            return;
        }

        Set<String> ids = new LinkedHashSet<String>();

        for (String id : this.pendingCompile)
        {
            if (this.priorityScripts.contains(id))
            {
                ids.add(id);
            }
        }

        if (!ids.isEmpty())
        {
            this.pendingCompile.removeAll(ids);
            this.compiler.compileScripts(ids);
        }
    }

    public Script getCachedScript(String id)
    {
        return this.scripts.get(normalizeId(id));
    }

    public ClientScriptEvent execute(String id, String function, String code)
    {
        id = normalizeId(id);

        Script script = this.scripts.get(id);

        if (code != null && (script == null || !code.equals(script.code)))
        {
            /* Replace the definition with a fresh Script object. Mutating the
             * existing one in place would also mutate the copy cached inside
             * the compiler, which then thinks the source did not change and
             * keeps executing the old compiled bytecode. */
            Script replacement = new Script();

            replacement.setId(id);
            replacement.code = code;
            this.scripts.put(id, replacement);
            this.pendingCompile.remove(id);
            this.compiler.replaceInMemoryIncremental(this.scripts.values());
        }
        else if (script != null && this.compiler.getCompiledScript(id) == null)
        {
            this.pendingCompile.remove(id);
            this.compiler.compileScripts(Collections.singleton(id));
        }

        /* Manual runs (F6 / the play button) have no trigger subject, but
         * scripts commonly expect the local player there. */
        NbtCompound data = new NbtCompound();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            data.putString("_subject", mc.player.getUuidAsString());
        }

        return this.executeInternal(id, function, null, data, true);
    }

    public ClientScriptEvent execute(String id, String function)
    {
        return this.executeInternal(id, function, (UIContext) null, (NbtCompound) null, false);
    }

    public ClientScriptEvent execute(String id, String function, UIContext uiContext)
    {
        return this.executeInternal(id, function, uiContext, null, false);
    }

    public ClientScriptEvent execute(String id, String function, NbtCompound data)
    {
        return this.executeInternal(id, function, null, data, false);
    }

    public ClientScriptEvent execute(String id, String function, UIContext uiContext, NbtCompound data)
    {
        return this.executeInternal(id, function, uiContext, data, false);
    }

    public ClientScriptEvent execute(String id, String function, Object... args)
    {
        NbtCompound data = new NbtCompound();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            data.putString("_subject", mc.player.getUuidAsString());
        }

        return this.executeInternal(id, function, null, data, false, args);
    }

    private ClientScriptEvent executeInternal(String id, String function, UIContext uiContext, NbtCompound data, boolean reportErrors, Object... args)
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

            script.executeWithEventArgs(function, event, args);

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
            this.saveLocalStates();
            this.saveGlobalStates();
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
        this.executeInternal(id, function, null, data, true);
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
            this.saveLocalStates();
            this.saveGlobalStates();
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
        this.clear();
    }

    /** Clears server-bound state before a new connection without sending packets. */
    public void resetForConnect()
    {
        this.clear();
        ClientTriggerManager.get().reset();
    }

    private void clear()
    {
        this.saveLocalStates();
        this.saveGlobalStates();

        ClientScriptFactory.clearObjects();
        ClientRenderState.reset();
        ClientTaskScheduler.reset();
        ClientHudManager.reset();
        ClientWorldOverlay.INSTANCE.reset();
        ClientHudScenes.reset();
        ClientScriptInput.reset();

        this.localStates = null;
        this.globalStates = null;
        this.localStatesKey = null;
        this.localStatesLoaded = false;
        this.globalStatesLoaded = false;
        this.lastLocalStatesSnapshot = null;
        this.lastGlobalStatesSnapshot = null;
        this.states = null;
        this.statesLoaded = false;
        this.statesDirty = false;
        this.lastSyncedStates = null;
        this.scripts.clear();
        this.transfers.clear();
        this.priorityScripts.clear();
        this.pendingCompile.clear();
        this.latestTransfer = -1;
        this.version = 0;
        this.loaded = false;
        this.lastFullRequest = 0;
        ClientTriggerManager.get().setScriptsReady(false);
        this.compiler.replaceInMemoryIncremental(Collections.emptyList());
    }

    private static final class Transfer
    {
        private final byte[][] chunks;
        private final int kind;
        private final long version;
        private final long baseVersion;
        private final boolean compressed;
        private final int size;
        private final int total;
        private final long started = System.currentTimeMillis();
        private int received;

        private Transfer(int kind, long version, long baseVersion, int total, boolean compressed, int size)
        {
            this.chunks = new byte[total][];
            this.kind = kind;
            this.version = version;
            this.baseVersion = baseVersion;
            this.compressed = compressed;
            this.size = size;
            this.total = total;
        }
    }
}
