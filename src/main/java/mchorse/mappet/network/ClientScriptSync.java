package mchorse.mappet.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mclib.network.ForgeByteBufUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.Deflater;

/** Server-side helper that pushes the client-script snapshot to players. */
public final class ClientScriptSync
{
    private static final long BROADCAST_DELAY = 1000L;
    private static final int CHUNK_SIZE = 32 * 1024;
    private static final int COMPRESSION_THRESHOLD = 1024;

    private static final AtomicLong TRANSFER_IDS = new AtomicLong();

    private static boolean dirty;
    private static long dirtySince;
    private static String cachedHash;
    private static Snapshot cachedSnapshot;

    private ClientScriptSync() {}

    public static boolean isClientScripts(IContentType type)
    {
        return type != null && "CLIENT_SCRIPTS".equals(type.getName());
    }

    public static void sendTo(ServerPlayerEntity player)
    {
        if (Mappet.clientScripts == null)
        {
            return;
        }

        send(player, snapshot(Mappet.clientScripts.getDefinitions()));
    }

    public static void broadcast()
    {
        dirty = true;
        dirtySince = System.currentTimeMillis();
    }

    /** Sends one coalesced snapshot after the debounce delay. */
    public static void tick()
    {
        if (!dirty || Mappet.server == null)
        {
            return;
        }

        if (System.currentTimeMillis() - dirtySince < BROADCAST_DELAY)
        {
            return;
        }

        dirty = false;

        Collection<ServerPlayerEntity> players = Mappet.server.getPlayerManager().getPlayerList();

        if (players.isEmpty() || Mappet.clientScripts == null)
        {
            return;
        }

        Snapshot snapshot = snapshot(Mappet.clientScripts.getDefinitions());

        for (ServerPlayerEntity player : players)
        {
            send(player, snapshot);
        }
    }

    private static void send(ServerPlayerEntity player, Snapshot snapshot)
    {
        long transferId = TRANSFER_IDS.incrementAndGet();
        int total = Math.max(1, (snapshot.data.length + CHUNK_SIZE - 1) / CHUNK_SIZE);

        for (int index = 0; index < total; index++)
        {
            int start = index * CHUNK_SIZE;
            int end = Math.min(snapshot.data.length, start + CHUNK_SIZE);
            byte[] chunk = Arrays.copyOfRange(snapshot.data, start, end);

            Dispatcher.sendTo(new PacketClientScripts(transferId, index, total, snapshot.compressed, snapshot.size, chunk), player);
        }
    }

    private static Snapshot snapshot(Collection<Script> definitions)
    {
        String hash = hash(definitions);

        if (hash.equals(cachedHash) && cachedSnapshot != null)
        {
            return cachedSnapshot;
        }

        NbtCompound tag = new NbtCompound();
        NbtList list = new NbtList();

        for (Script script : definitions)
        {
            if (script == null || script.getId() == null)
            {
                continue;
            }

            NbtCompound entry = script.serializeNBT();

            entry.putString("Id", script.getId());
            list.add(entry);
        }

        tag.put("Scripts", list);

        ByteBuf buffer = Unpooled.buffer();
        byte[] raw;

        try
        {
            ForgeByteBufUtils.writeTag(buffer, tag);
            raw = new byte[buffer.readableBytes()];
            buffer.readBytes(raw);
        }
        finally
        {
            buffer.release();
        }

        byte[] data = raw;
        boolean compressed = false;

        if (raw.length >= COMPRESSION_THRESHOLD)
        {
            byte[] deflated = deflate(raw);

            if (deflated.length < raw.length)
            {
                data = deflated;
                compressed = true;
            }
        }

        cachedHash = hash;
        cachedSnapshot = new Snapshot(data, compressed, raw.length);

        return cachedSnapshot;
    }

    private static String hash(Collection<Script> definitions)
    {
        MessageDigest digest;

        try
        {
            digest = MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException e)
        {
            throw new IllegalStateException(e);
        }

        for (Script script : definitions)
        {
            if (script == null || script.getId() == null)
            {
                continue;
            }

            digest.update(script.getId().getBytes(StandardCharsets.UTF_8));
            digest.update((byte) (script.unique ? 1 : 0));
            digest.update(script.code.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private static byte[] deflate(byte[] raw)
    {
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION);

        try
        {
            deflater.setInput(raw);
            deflater.finish();

            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(64, raw.length / 2));
            byte[] buffer = new byte[8192];

            while (!deflater.finished())
            {
                int count = deflater.deflate(buffer);

                if (count <= 0)
                {
                    break;
                }

                output.write(buffer, 0, count);
            }

            return output.toByteArray();
        }
        finally
        {
            deflater.end();
        }
    }

    private static final class Snapshot
    {
        private final byte[] data;
        private final boolean compressed;
        private final int size;

        private Snapshot(byte[] data, boolean compressed, int size)
        {
            this.data = data;
            this.compressed = compressed;
            this.size = size;
        }
    }
}
