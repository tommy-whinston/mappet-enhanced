package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.network.common.huds.PacketHUDLibrary;
import mchorse.mappet.network.common.huds.PacketHUDLibraryDelta;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.Deflater;

/**
 * Pushes the server's HUD scene library to clients on login and after every
 * change. The full snapshot is compressed and split into chunks; small changes
 * are sent as deltas. Clients keep the library locally so client scripts can
 * call setupHUD without a server round trip.
 */
public final class HUDSceneSync
{
    public static final Identifier LOGIN_CHANNEL = new Identifier(Mappet.MOD_ID, "hud_scenes_login");

    private static final int CHUNK_SIZE = 32 * 1024;
    private static final int COMPRESSION_THRESHOLD = 1024;
    private static final AtomicLong TRANSFER_IDS = new AtomicLong();

    private static long version;

    private HUDSceneSync() {}

    public static boolean isHuds(IContentType type)
    {
        return type != null && "HUDS".equals(type.getName());
    }

    public static void sendLogin(PacketSender sender)
    {
        Snapshot snapshot = snapshot();

        if (snapshot == null)
        {
            return;
        }

        Mappet.LOGGER.info("HUD sync: login snapshot version {} ({} bytes)", snapshot.version, snapshot.data.length);

        long transferId = TRANSFER_IDS.incrementAndGet();
        int total = Math.max(1, (snapshot.data.length + CHUNK_SIZE - 1) / CHUNK_SIZE);

        for (int index = 0; index < total; index++)
        {
            int start = index * CHUNK_SIZE;
            int end = Math.min(snapshot.data.length, start + CHUNK_SIZE);
            byte[] chunk = Arrays.copyOfRange(snapshot.data, start, end);
            PacketHUDLibrary packet = new PacketHUDLibrary(snapshot.version, transferId, index, total, snapshot.compressed, snapshot.size, chunk);
            PacketByteBuf buffer = PacketByteBufs.create();

            packet.toBytes(buffer);
            sender.sendPacket(LOGIN_CHANNEL, buffer);
        }
    }

    public static void sendAll(ServerPlayerEntity player)
    {
        Snapshot snapshot = snapshot();

        if (snapshot != null)
        {
            Mappet.LOGGER.info("HUD sync: join snapshot version {} ({} bytes) for {}", snapshot.version, snapshot.data.length, player.getName().getString());
            sendSnapshot(player, snapshot);
        }
    }

    public static void broadcastAll()
    {
        if (Mappet.server == null || Mappet.huds == null)
        {
            return;
        }

        version += 1;

        Snapshot snapshot = snapshot();

        if (snapshot == null)
        {
            return;
        }

        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            sendSnapshot(player, snapshot);
        }
    }

    public static void broadcastScene(String id)
    {
        if (Mappet.server == null || Mappet.huds == null)
        {
            return;
        }

        HUDScene scene = Mappet.huds.load(id);

        if (scene == null)
        {
            broadcastRemove(id);

            return;
        }

        long version = ++HUDSceneSync.version;

        Mappet.LOGGER.info("HUD sync: scene {} updated (version {})", id, version);

        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(new PacketHUDLibraryDelta(version, id, false, scene.serializeNBT()), player);
        }
    }

    public static void broadcastRemove(String id)
    {
        if (Mappet.server == null || Mappet.huds == null)
        {
            return;
        }

        long version = ++HUDSceneSync.version;

        Mappet.LOGGER.info("HUD sync: scene {} removed (version {})", id, version);

        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(new PacketHUDLibraryDelta(version, id, true, null), player);
        }
    }

    public static void reset()
    {
        version = 0L;
        TRANSFER_IDS.set(0L);
    }

    private static void sendSnapshot(ServerPlayerEntity player, Snapshot snapshot)
    {
        long transferId = TRANSFER_IDS.incrementAndGet();
        int total = Math.max(1, (snapshot.data.length + CHUNK_SIZE - 1) / CHUNK_SIZE);

        for (int index = 0; index < total; index++)
        {
            int start = index * CHUNK_SIZE;
            int end = Math.min(snapshot.data.length, start + CHUNK_SIZE);
            byte[] chunk = Arrays.copyOfRange(snapshot.data, start, end);

            Dispatcher.sendTo(new PacketHUDLibrary(snapshot.version, transferId, index, total, snapshot.compressed, snapshot.size, chunk), player);
        }
    }

    private static Snapshot snapshot()
    {
        if (Mappet.huds == null)
        {
            return null;
        }

        NbtCompound root = new NbtCompound();
        NbtList scenes = new NbtList();

        for (String id : Mappet.huds.getKeys())
        {
            HUDScene scene = Mappet.huds.load(id);

            if (scene == null)
            {
                continue;
            }

            NbtCompound entry = new NbtCompound();

            entry.putString("Id", id);
            entry.put("Data", scene.serializeNBT());
            scenes.add(entry);
        }

        root.put("Scenes", scenes);

        try
        {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            NbtIo.write(root, new DataOutputStream(output));
            byte[] raw = output.toByteArray();
            boolean compressed = raw.length > COMPRESSION_THRESHOLD;
            byte[] data = compressed ? deflate(raw) : raw;

            return new Snapshot(version, data, compressed, raw.length);
        }
        catch (IOException e)
        {
            Mappet.LOGGER.error("Failed to serialize Mappet HUD scenes", e);

            return null;
        }
    }

    private static byte[] deflate(byte[] raw)
    {
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];

        try
        {
            deflater.setInput(raw);
            deflater.finish();

            while (!deflater.finished())
            {
                int count = deflater.deflate(buffer);

                output.write(buffer, 0, count);
            }
        }
        finally
        {
            deflater.end();
        }

        return output.toByteArray();
    }

    private static final class Snapshot
    {
        public final long version;
        public final byte[] data;
        public final boolean compressed;
        public final int size;

        public Snapshot(long version, byte[] data, boolean compressed, int size)
        {
            this.version = version;
            this.data = data;
            this.compressed = compressed;
            this.size = size;
        }
    }
}
