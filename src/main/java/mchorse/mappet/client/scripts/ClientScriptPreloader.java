package mchorse.mappet.client.scripts;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.network.client.content.ClientHandlerClientSettings;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.Inflater;

/**
 * Receives client scripts during the login phase and compiles them in a
 * background thread while the client is still loading the world.
 */
public final class ClientScriptPreloader
{
    private static final int MAX_CHUNKS = 4096;
    private static final int MAX_SNAPSHOT_SIZE = 16 * 1024 * 1024;
    private static final long TRANSFER_TIMEOUT = 30000L;
    private static final int MAX_COMPILE_WORKERS = 8;

    private static final Map<Long, Transfer> transfers = new LinkedHashMap<Long, Transfer>();

    private static long latestTransfer = -1;
    private static volatile NbtCompound settings;
    private static volatile long version = -1L;
    private static volatile long compilingVersion = -1L;
    private static volatile ScriptManager compiledManager;
    private static volatile Collection<Script> compiledScripts;
    private static volatile boolean ready;
    private static volatile boolean failed;
    private static volatile int epoch;
    private static int compileGeneration;
    private static boolean applied;
    private static boolean settingsApplied;
    private static boolean fallbackRequested;

    private ClientScriptPreloader() {}

    public static synchronized void receive(PacketByteBuf buf)
    {
        int type = buf.readByte();

        if (type == 0)
        {
            NbtCompound tag = buf.readNbt();

            if (tag != null)
            {
                settings = tag;
            }

            return;
        }

        if (type != 1)
        {
            return;
        }

        PacketClientScripts packet = new PacketClientScripts();

        packet.fromBytes(buf);

        receiveChunk(packet);
    }

    private static synchronized void receiveChunk(PacketClientScripts packet)
    {
        long now = System.currentTimeMillis();

        transfers.entrySet().removeIf(entry -> now - entry.getValue().started > TRANSFER_TIMEOUT);

        if (packet.kind != PacketClientScripts.KIND_FULL || packet.transferId < latestTransfer)
        {
            return;
        }

        if (ready && packet.version <= version)
        {
            return;
        }

        if (!ready && !failed && packet.version <= compilingVersion)
        {
            return;
        }

        if (packet.transferId > latestTransfer)
        {
            latestTransfer = packet.transferId;
            transfers.clear();
        }

        if (packet.total <= 0 || packet.total > MAX_CHUNKS || packet.index < 0 || packet.index >= packet.total
            || packet.data == null || packet.size < 0 || packet.size > MAX_SNAPSHOT_SIZE)
        {
            return;
        }

        Transfer transfer = transfers.get(packet.transferId);

        if (transfer == null)
        {
            transfer = new Transfer(packet.total, packet.compressed, packet.size, packet.version);
            transfers.put(packet.transferId, transfer);
        }

        if (transfer.total != packet.total || transfer.compressed != packet.compressed
            || transfer.size != packet.size || transfer.version != packet.version)
        {
            transfers.remove(packet.transferId);

            return;
        }

        if (transfer.chunks[packet.index] == null)
        {
            transfer.chunks[packet.index] = packet.data;
            transfer.received += 1;
        }

        if (transfer.received < packet.total)
        {
            return;
        }

        transfers.remove(packet.transferId);

        try
        {
            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(64, packet.size));

            for (byte[] chunk : transfer.chunks)
            {
                output.write(chunk);
            }

            startCompile(output.toByteArray(), packet.compressed, packet.size, packet.version);
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Failed to assemble Mappet client scripts", e);
        }
    }

    private static synchronized void startCompile(byte[] data, boolean compressed, int size, long version)
    {
        if (ready && version <= ClientScriptPreloader.version)
        {
            return;
        }

        if (!ready && !failed && version <= compilingVersion)
        {
            return;
        }

        int currentEpoch = epoch;
        int generation = ++compileGeneration;

        compilingVersion = version;
        ready = false;
        failed = false;
        applied = false;
        ClientScriptPreloader.version = version;

        Thread thread = new Thread(() -> compile(data, compressed, size, currentEpoch, generation), "Mappet client script preloader");

        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        thread.setContextClassLoader(ClientScriptPreloader.class.getClassLoader());
        thread.start();
    }

    private static void compile(byte[] data, boolean compressed, int size, int currentEpoch, int generation)
    {
        try
        {
            long started = System.nanoTime();
            List<Script> scripts = parseScripts(data, compressed, size);
            int workers = computeWorkers(scripts.size());
            ScriptManager manager = compileAll(scripts, workers);

            synchronized (ClientScriptPreloader.class)
            {
                if (generation != compileGeneration || epoch != currentEpoch)
                {
                    return;
                }

                if (!scripts.isEmpty())
                {
                    long elapsed = (System.nanoTime() - started) / 1_000_000L;

                    Mappet.LOGGER.info("Compiled {} Mappet client script(s) in {} ms using {} worker(s)", scripts.size(), elapsed, workers);
                }

                compiledManager = manager;
                compiledScripts = scripts;
                ready = true;
            }
        }
        catch (Throwable e)
        {
            synchronized (ClientScriptPreloader.class)
            {
                if (generation != compileGeneration || epoch != currentEpoch)
                {
                    return;
                }

                failed = true;
            }

            Mappet.LOGGER.error("Failed to precompile Mappet client scripts", e);
        }
    }

    private static List<Script> parseScripts(byte[] data, boolean compressed, int size) throws IOException
    {
        byte[] bytes = compressed ? inflate(data, size) : data;
        ByteBuf buffer = Unpooled.wrappedBuffer(bytes);
        NbtCompound tag;

        try
        {
            tag = NBTUtils.readInfiniteTag(buffer);
        }
        finally
        {
            buffer.release();
        }

        List<Script> scripts = new ArrayList<Script>();
        NbtList list = tag.getList("Scripts", NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < list.size(); i++)
        {
            NbtCompound entry = list.getCompound(i);
            String id = normalizeId(entry.getString("Id"));

            if (id == null || id.isEmpty())
            {
                continue;
            }

            Script script = new Script();

            script.deserializeNBT(entry);
            script.setId(id);
            scripts.add(script);
        }

        return scripts;
    }

    private static int computeWorkers(int scriptCount)
    {
        /* Half of the logical cores, capped to keep thread and memory
         * overhead reasonable. This leaves enough CPU for world loading
         * while still scaling up on machines with many cores. */
        int workers = Math.max(1, Math.min(MAX_COMPILE_WORKERS, Runtime.getRuntime().availableProcessors() / 2));

        return Math.max(1, Math.min(workers, scriptCount));
    }

    private static ScriptManager compileAll(List<Script> scripts, int workers) throws InterruptedException
    {
        if (workers <= 1 || scripts.size() < 2)
        {
            ScriptManager manager = new ScriptManager(null, true, true, new ClientScriptFactory());

            manager.setDeferUniqueInit(true);
            manager.setInMemory(cloneDefinitions(scripts));

            Set<String> ids = new LinkedHashSet<String>();

            for (Script script : scripts)
            {
                ids.add(script.getId());
            }

            manager.compileScripts(ids);

            return manager;
        }

        List<List<Script>> buckets = new ArrayList<List<Script>>(workers);
        long[] sizes = new long[workers];

        for (int i = 0; i < workers; i++)
        {
            buckets.add(new ArrayList<Script>());
        }

        /* Greedy split by source length keeps the workers roughly even. */
        for (Script script : scripts)
        {
            int best = 0;

            for (int i = 1; i < workers; i++)
            {
                if (sizes[i] < sizes[best])
                {
                    best = i;
                }
            }

            buckets.get(best).add(script);
            sizes[best] += script.code.length();
        }

        ScriptManager finalManager = new ScriptManager(null, true, true, new ClientScriptFactory());
        finalManager.setInMemory(cloneDefinitions(scripts));

        Map<String, Script> compiled = new ConcurrentHashMap<String, Script>();
        CountDownLatch latch = new CountDownLatch(workers);
        AtomicBoolean workerFailure = new AtomicBoolean();

        for (int i = 0; i < workers; i++)
        {
            List<Script> assigned = buckets.get(i);
            Thread thread = new Thread(() ->
            {
                try
                {
                    ScriptManager worker = new ScriptManager(null, true, true, new ClientScriptFactory());

                    worker.setDeferUniqueInit(true);
                    worker.setInMemory(cloneDefinitions(scripts));

                    Set<String> ids = new LinkedHashSet<String>();

                    for (Script script : assigned)
                    {
                        ids.add(script.getId());
                    }

                    worker.compileScripts(ids);
                    compiled.putAll(worker.getCompiledScripts());
                }
                catch (Throwable e)
                {
                    workerFailure.set(true);
                    Mappet.LOGGER.error("Failed to precompile Mappet client scripts in a worker", e);
                }
                finally
                {
                    latch.countDown();
                }
            }, "Mappet client script preloader " + (i + 1));

            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            thread.setContextClassLoader(ClientScriptPreloader.class.getClassLoader());
            thread.start();
        }

        latch.await();
        finalManager.adoptCompiled(compiled);

        if (workerFailure.get() && compiled.isEmpty() && !scripts.isEmpty())
        {
            throw new IllegalStateException("All Mappet client script preload workers failed");
        }

        return finalManager;
    }

    private static List<Script> cloneDefinitions(List<Script> definitions)
    {
        List<Script> copies = new ArrayList<Script>(definitions.size());

        for (Script script : definitions)
        {
            Script copy = new Script();

            copy.setId(script.getId());
            copy.code = script.code;
            copy.unique = script.unique;
            copies.add(copy);
        }

        return copies;
    }

    /** Version to report in the handshake, or -1 when the client has nothing. */
    public static long getHandshakeVersion()
    {
        if (failed)
        {
            return -1L;
        }

        return ready || compilingVersion >= 0 ? version : -1L;
    }

    /** Whether a login preload for this version is still waiting to be applied. */
    public static boolean isPreloading(long version)
    {
        if (ready)
        {
            return !applied && ClientScriptPreloader.version >= version;
        }

        return !failed && compilingVersion >= version;
    }

    /** Called on the client thread to publish the precompiled scripts. */
    public static void tick()
    {
        /* Settings must be applied before scripts become ready, otherwise
         * client_join could run before the trigger map is available. */
        if (settings != null && !settingsApplied)
        {
            settingsApplied = true;

            try
            {
                ClientHandlerClientSettings.apply(settings);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to apply preloaded Mappet client settings", e);
            }
        }

        if (ready && !applied)
        {
            applied = true;

            if (compiledManager != null)
            {
                /* Nashorn compilation ran on the worker; the top-level code of
                 * unique scripts still has to run on the client thread. */
                compiledManager.initializeDeferred();
            }

            ClientScriptManager.get().applyPrecompiled(compiledManager, compiledScripts, version);
        }

        if (failed && !fallbackRequested && ClientScriptManager.get().isStatesLoaded())
        {
            fallbackRequested = true;
            ClientScriptManager.get().requestFullSnapshot();
        }
    }

    public static synchronized void reset()
    {
        epoch += 1;
        compileGeneration += 1;
        transfers.clear();
        latestTransfer = -1;
        settings = null;
        version = -1L;
        compilingVersion = -1L;
        compiledManager = null;
        compiledScripts = null;
        ready = false;
        failed = false;
        applied = false;
        settingsApplied = false;
        fallbackRequested = false;
    }

    private static String normalizeId(String id)
    {
        return id != null && id.endsWith(".js") ? id.substring(0, id.length() - 3) : id;
    }

    private static byte[] inflate(byte[] data, int expected) throws IOException    {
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

    private static final class Transfer
    {
        private final byte[][] chunks;
        private final boolean compressed;
        private final int size;
        private final int total;
        private final long version;
        private final long started = System.currentTimeMillis();
        private int received;

        private Transfer(int total, boolean compressed, int size, long version)
        {
            this.chunks = new byte[total][];
            this.compressed = compressed;
            this.size = size;
            this.total = total;
            this.version = version;
        }
    }
}
