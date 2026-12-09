package mchorse.mappet.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mclib.network.ForgeByteBufUtils;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.Deflater;

/** Server-side helper that pushes the client-script snapshot to players. */
public final class ClientScriptSync
{
    public static final Identifier LOGIN_CHANNEL = new Identifier(Mappet.MOD_ID, "client_scripts_login");

    private static final long BROADCAST_DELAY = 1000L;
    private static final int CHUNK_SIZE = 32 * 1024;
    private static final int COMPRESSION_THRESHOLD = 1024;

    private static final AtomicLong TRANSFER_IDS = new AtomicLong();

    private static boolean dirty;
    private static long dirtySince;
    private static String cachedHash;
    private static Snapshot cachedSnapshot;

    private static final Map<String, Script> lastState = new LinkedHashMap<String, Script>();
    private static long version;
    private static boolean stateInitialized;

    private ClientScriptSync() {}

    public static boolean isClientScripts(IContentType type)
    {
        return type != null && "CLIENT_SCRIPTS".equals(type.getName());
    }

    /** Current snapshot version, including the initial implicit version. */
    public static long getVersion()
    {
        ensureState();

        return version;
    }

    /** Sends settings and the current script snapshot during the login phase. */
    public static void sendLogin(PacketSender sender)
    {
        if (Mappet.clientSettings != null)
        {
            try
            {
                PacketByteBuf buffer = PacketByteBufs.create();

                buffer.writeByte(0);
                buffer.writeNbt(Mappet.clientSettings.serializeSyncNBT());
                sender.sendPacket(LOGIN_CHANNEL, buffer);
            }
            catch (Exception e)
            {
                /* Settings are also sent after join; a failed login query must
                 * not prevent the script snapshot from being sent. */
                Mappet.LOGGER.warn("Failed to send Mappet client settings during login", e);
            }
        }

        if (Mappet.clientScripts == null)
        {
            return;
        }

        ensureState();

        Snapshot snapshot = fullSnapshot(Mappet.clientScripts.getDefinitions());
        long transferId = TRANSFER_IDS.incrementAndGet();
        int total = Math.max(1, (snapshot.data.length + CHUNK_SIZE - 1) / CHUNK_SIZE);

        for (int index = 0; index < total; index++)
        {
            int start = index * CHUNK_SIZE;
            int end = Math.min(snapshot.data.length, start + CHUNK_SIZE);
            byte[] chunk = Arrays.copyOfRange(snapshot.data, start, end);
            PacketClientScripts packet = new PacketClientScripts(PacketClientScripts.KIND_FULL, version, 0L, transferId, index, total, snapshot.compressed, snapshot.size, chunk);
            PacketByteBuf buffer = PacketByteBufs.create();

            buffer.writeByte(1);
            packet.toBytes(buffer);
            sender.sendPacket(LOGIN_CHANNEL, buffer);
        }
    }

    public static void sendTo(ServerPlayerEntity player)
    {
        if (Mappet.clientScripts == null)
        {
            return;
        }

        ensureState();

        sendPayload(player, fullSnapshot(Mappet.clientScripts.getDefinitions()), PacketClientScripts.KIND_FULL, version, 0L);
    }

    public static void broadcast()
    {
        dirty = true;
        dirtySince = System.currentTimeMillis();
    }

    public static void reset()
    {
        dirty = false;
        dirtySince = 0L;
        cachedHash = null;
        cachedSnapshot = null;
        lastState.clear();
        version = 0L;
        stateInitialized = false;
    }

    /** Sends one coalesced delta after the debounce delay. */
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

        flush();
    }

    private static void flush()
    {
        if (Mappet.clientScripts == null)
        {
            return;
        }

        ensureState();

        Map<String, Script> current = currentState();

        if (sameState(lastState, current))
        {
            lastState.clear();
            lastState.putAll(current);

            return;
        }

        long base = version;
        version += 1;

        NbtCompound delta = buildDelta(lastState, current);
        Snapshot snapshot = payload(delta);

        lastState.clear();
        lastState.putAll(current);

        if (Mappet.server == null)
        {
            return;
        }

        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            sendPayload(player, snapshot, PacketClientScripts.KIND_DELTA, version, base);
        }
    }

    private static void ensureState()
    {
        if (stateInitialized || Mappet.clientScripts == null)
        {
            return;
        }

        lastState.clear();
        lastState.putAll(currentState());
        version = 1;
        stateInitialized = true;
    }

    private static Map<String, Script> currentState()
    {
        Map<String, Script> state = new LinkedHashMap<String, Script>();

        if (Mappet.clientScripts == null)
        {
            return state;
        }

        for (Script script : Mappet.clientScripts.getDefinitions())
        {
            if (script != null && script.getId() != null)
            {
                state.put(script.getId(), script);
            }
        }

        return state;
    }

    private static boolean sameState(Map<String, Script> first, Map<String, Script> second)
    {
        if (first.size() != second.size())
        {
            return false;
        }

        for (Map.Entry<String, Script> entry : first.entrySet())
        {
            Script other = second.get(entry.getKey());

            if (other == null || other.unique != entry.getValue().unique || !other.code.equals(entry.getValue().code))
            {
                return false;
            }
        }

        return true;
    }

    private static NbtCompound buildDelta(Map<String, Script> previous, Map<String, Script> current)
    {
        NbtCompound tag = new NbtCompound();
        NbtList scripts = new NbtList();
        NbtList removed = new NbtList();

        for (Map.Entry<String, Script> entry : current.entrySet())
        {
            Script old = previous.get(entry.getKey());
            Script script = entry.getValue();

            if (old == null || old.unique != script.unique || !old.code.equals(script.code))
            {
                NbtCompound data = script.serializeNBT();

                data.putString("Id", entry.getKey());
                scripts.add(data);
            }
        }

        for (String id : previous.keySet())
        {
            if (!current.containsKey(id))
            {
                removed.add(NbtString.of(id));
            }
        }

        tag.put("Scripts", scripts);
        tag.put("Removed", removed);

        return tag;
    }

    private static Snapshot fullSnapshot(Collection<Script> definitions)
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

        cachedHash = hash;
        cachedSnapshot = payload(tag);

        return cachedSnapshot;
    }

    private static Snapshot payload(NbtCompound tag)
    {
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

        return new Snapshot(data, compressed, raw.length);
    }

    private static void sendPayload(ServerPlayerEntity player, Snapshot snapshot, int kind, long version, long base)
    {
        long transferId = TRANSFER_IDS.incrementAndGet();
        int total = Math.max(1, (snapshot.data.length + CHUNK_SIZE - 1) / CHUNK_SIZE);

        for (int index = 0; index < total; index++)
        {
            int start = index * CHUNK_SIZE;
            int end = Math.min(snapshot.data.length, start + CHUNK_SIZE);
            byte[] chunk = Arrays.copyOfRange(snapshot.data, start, end);

            Dispatcher.sendTo(new PacketClientScripts(kind, version, base, transferId, index, total, snapshot.compressed, snapshot.size, chunk), player);
        }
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
