package mchorse.mappet.client.huds;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.utils.ContentFactory;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.network.common.huds.PacketHUDLibrary;
import mchorse.mappet.network.common.huds.PacketHUDLibraryDelta;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtTagSizeTracker;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.Inflater;

/**
 * Client-side copy of every HUD scene available on the server. The full
 * snapshot is decompressed and parsed on background threads; client scripts
 * then set up HUDs locally without asking the server.
 */
@Environment(EnvType.CLIENT)
public final class ClientHUDLibrary
{
    private static final int MAX_CHUNKS = 4096;
    private static final int MAX_SNAPSHOT_SIZE = 16 * 1024 * 1024;
    private static final long TRANSFER_TIMEOUT = 30000L;

    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(2, runnable ->
    {
        Thread thread = new Thread(runnable, "Mappet HUD preloader");

        thread.setDaemon(true);

        return thread;
    });

    private static final Map<String, HUDScene> scenes = new LinkedHashMap<String, HUDScene>();
    private static final Map<Long, Transfer> transfers = new LinkedHashMap<Long, Transfer>();
    private static final List<PacketHUDLibraryDelta> pending = new ArrayList<PacketHUDLibraryDelta>();

    private static volatile boolean loaded;
    private static long version = -1L;
    private static long latestTransfer = -1L;
    private static long generation;

    private ClientHUDLibrary() {}

    public static boolean isLoaded()
    {
        return loaded;
    }

    public static synchronized void receiveChunk(PacketHUDLibrary packet)
    {
        if (packet == null || packet.total <= 0 || packet.total > MAX_CHUNKS || packet.index < 0 || packet.index >= packet.total)
        {
            return;
        }

        /* The play-phase join snapshot repeats the login snapshot. */
        if (loaded && packet.version <= version && packet.transferId != latestTransfer)
        {
            return;
        }

        if (packet.version < version)
        {
            return;
        }

        cleanupTransfers();

        long now = System.currentTimeMillis();
        Transfer transfer = transfers.get(packet.transferId);

        if (transfer == null)
        {
            transfer = new Transfer(packet.version, packet.total, packet.compressed, packet.size);
            transfers.put(packet.transferId, transfer);
            latestTransfer = packet.transferId;
        }
        else if (transfer.version != packet.version || transfer.total != packet.total)
        {
            return;
        }

        if (transfer.chunks[packet.index] == null)
        {
            transfer.chunks[packet.index] = packet.data;
            transfer.received += 1;
        }

        transfer.lastUpdate = now;

        if (transfer.received == transfer.total)
        {
            transfers.remove(packet.transferId);
            parseAsync(transfer);
        }
    }

    public static synchronized void receiveDelta(PacketHUDLibraryDelta delta)
    {
        if (delta == null || delta.id.isEmpty())
        {
            return;
        }

        cleanupTransfers();

        /* Deltas are queued while the initial full snapshot is being parsed,
         * so a newer delta can be applied on top of it. */
        if (!loaded || !transfers.isEmpty())
        {
            pending.add(delta);

            if (pending.size() > 64)
            {
                pending.remove(0);
            }

            return;
        }

        if (delta.version <= version)
        {
            return;
        }

        applyDelta(delta);
    }

    public static HUDScene copy(String id)
    {
        HUDScene scene = scenes.get(id);

        if (scene == null)
        {
            return null;
        }

        return (HUDScene) ContentFactory.create(ContentType.HUDS, id, scene.serializeNBT());
    }

    public static synchronized void reset()
    {
        generation += 1;
        scenes.clear();
        transfers.clear();
        pending.clear();
        loaded = false;
        version = -1L;
        latestTransfer = -1L;
    }

    private static void cleanupTransfers()
    {
        long now = System.currentTimeMillis();

        transfers.values().removeIf(transfer -> now - transfer.lastUpdate > TRANSFER_TIMEOUT);
    }

    private static void parseAsync(Transfer transfer)
    {
        long generation = ClientHUDLibrary.generation;
        byte[][] chunks = transfer.chunks;

        WORKERS.submit(() ->
        {
            try
            {
                byte[] data = assemble(chunks);
                byte[] payload = transfer.compressed ? inflate(data, transfer.size) : data;
                NbtCompound root = NbtIo.read(new DataInputStream(new ByteArrayInputStream(payload)), new NbtTagSizeTracker(MAX_SNAPSHOT_SIZE));
                Map<String, HUDScene> parsed = parse(root);

                MinecraftClient.getInstance().execute(() -> apply(parsed, transfer.version, generation));
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to parse Mappet HUD scenes", e);
            }
        });
    }

    private static Map<String, HUDScene> parse(NbtCompound root)
    {
        Map<String, HUDScene> parsed = new LinkedHashMap<String, HUDScene>();

        if (root == null)
        {
            return parsed;
        }

        NbtList list = root.getList("Scenes", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++)
        {
            NbtCompound entry = list.getCompound(i);
            String id = entry.getString("Id");

            if (id.isEmpty())
            {
                continue;
            }

            try
            {
                HUDScene scene = (HUDScene) ContentFactory.create(ContentType.HUDS, id, entry.getCompound("Data"));

                if (scene != null)
                {
                    parsed.put(id, scene);
                }
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to parse Mappet HUD scene {}", id, e);
            }
        }

        return parsed;
    }

    private static synchronized void apply(Map<String, HUDScene> parsed, long snapshotVersion, long generation)
    {
        if (generation != ClientHUDLibrary.generation || snapshotVersion < version)
        {
            return;
        }

        scenes.clear();
        scenes.putAll(parsed);
        version = snapshotVersion;
        loaded = true;

        processPending();

        ClientTriggerManager.get().tryJoin();
    }

    private static void processPending()
    {
        Iterator<PacketHUDLibraryDelta> iterator = pending.iterator();

        while (iterator.hasNext())
        {
            PacketHUDLibraryDelta delta = iterator.next();

            iterator.remove();

            if (delta.version > version)
            {
                applyDelta(delta);
            }
        }
    }

    private static void applyDelta(PacketHUDLibraryDelta delta)
    {
        if (delta.remove)
        {
            scenes.remove(delta.id);
        }
        else if (delta.tag != null)
        {
            try
            {
                HUDScene scene = (HUDScene) ContentFactory.create(ContentType.HUDS, delta.id, delta.tag);

                if (scene != null)
                {
                    scenes.put(delta.id, scene);
                }
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to parse Mappet HUD scene {}", delta.id, e);
            }
        }

        version = delta.version;
    }

    private static byte[] assemble(byte[][] chunks)
    {
        int length = 0;

        for (byte[] chunk : chunks)
        {
            length += chunk.length;
        }

        byte[] data = new byte[length];
        int offset = 0;

        for (byte[] chunk : chunks)
        {
            System.arraycopy(chunk, 0, data, offset, chunk.length);
            offset += chunk.length;
        }

        return data;
    }

    private static byte[] inflate(byte[] data, int expected) throws IOException
    {
        if (expected < 0 || expected > MAX_SNAPSHOT_SIZE)
        {
            throw new IOException("Invalid Mappet HUD snapshot size: " + expected);
        }

        Inflater inflater = new Inflater();
        ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(1, expected));
        byte[] buffer = new byte[8192];

        try
        {
            inflater.setInput(data);

            while (!inflater.finished())
            {
                int count = inflater.inflate(buffer);

                if (count == 0)
                {
                    if (inflater.needsInput() || inflater.needsDictionary())
                    {
                        throw new IOException("Incomplete Mappet HUD snapshot");
                    }

                    continue;
                }

                output.write(buffer, 0, count);

                if (output.size() > MAX_SNAPSHOT_SIZE)
                {
                    throw new IOException("Mappet HUD snapshot is too large");
                }
            }
        }
        catch (java.util.zip.DataFormatException e)
        {
            throw new IOException("Invalid Mappet HUD snapshot", e);
        }
        finally
        {
            inflater.end();
        }

        return output.toByteArray();
    }

    private static final class Transfer
    {
        public final long version;
        public final int total;
        public final boolean compressed;
        public final int size;
        public final byte[][] chunks;
        public int received;
        public long lastUpdate = System.currentTimeMillis();

        public Transfer(long version, int total, boolean compressed, int size)
        {
            this.version = version;
            this.total = total;
            this.compressed = compressed;
            this.size = size;
            this.chunks = new byte[total][];
        }
    }
}
