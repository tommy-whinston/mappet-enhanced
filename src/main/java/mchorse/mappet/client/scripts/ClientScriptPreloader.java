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
import java.util.List;
import java.util.Map;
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

        Thread thread = new Thread(() ->
        {
            try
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

                ScriptManager manager = new ScriptManager(null, true, true, new ClientScriptFactory());

                manager.setDeferUniqueInit(true);
                manager.replaceInMemoryIncremental(scripts);

                synchronized (ClientScriptPreloader.class)
                {
                    if (generation != compileGeneration || epoch != currentEpoch)
                    {
                        return;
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
        }, "Mappet client script preloader");

        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        thread.setContextClassLoader(ClientScriptPreloader.class.getClassLoader());
        thread.start();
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
