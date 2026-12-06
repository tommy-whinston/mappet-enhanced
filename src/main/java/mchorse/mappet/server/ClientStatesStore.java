package mchorse.mappet.server;

import mchorse.mappet.Mappet;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Small crash journal for client states. Playerdata is the primary storage,
 * but Minecraft saves it on its own schedule. This journal is written at most
 * once every five seconds for all online players at once, so a server crash
 * doesn't silently drop a long session of client state changes.
 */
public final class ClientStatesStore
{
    private static final long SAVE_INTERVAL = 5000L;

    private static final Map<UUID, NbtCompound> states = new HashMap<UUID, NbtCompound>();
    private static File file;
    private static boolean dirty;
    private static long lastSave;

    private ClientStatesStore()
    {}

    public static void load(MinecraftServer server)
    {
        clear();

        if (server == null)
        {
            return;
        }

        file = new File(server.getSavePath(WorldSavePath.ROOT).toFile(), "mappet/clientstates.json");

        if (!file.isFile())
        {
            return;
        }

        try
        {
            NbtCompound root = NBTToJsonLike.read(file);

            for (String key : root.getKeys())
            {
                try
                {
                    states.put(UUID.fromString(key), root.getCompound(key).copy());
                }
                catch (IllegalArgumentException ignored)
                {}
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to read client states journal", e);
        }
    }

    public static NbtCompound get(UUID id)
    {
        NbtCompound state = states.get(id);

        return state == null ? null : state.copy();
    }

    public static void put(UUID id, NbtCompound state)
    {
        if (id == null)
        {
            return;
        }

        states.put(id, state == null ? new NbtCompound() : state.copy());
        dirty = true;
    }

    public static void tick()
    {
        if (!dirty)
        {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - lastSave >= SAVE_INTERVAL)
        {
            flush();
        }
    }

    public static void flush()
    {
        if (!dirty || file == null)
        {
            return;
        }

        dirty = false;
        lastSave = System.currentTimeMillis();

        try
        {
            NbtCompound root = new NbtCompound();

            for (Map.Entry<UUID, NbtCompound> entry : states.entrySet())
            {
                root.put(entry.getKey().toString(), entry.getValue().copy());
            }

            File parent = file.getAbsoluteFile().getParentFile();
            File temp = new File(parent, file.getName() + ".tmp");

            parent.mkdirs();
            NBTToJsonLike.write(temp, root);

            Path source = temp.toPath();
            Path target = file.toPath();

            try
            {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e)
            {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (Exception e)
        {
            dirty = true;
            Mappet.LOGGER.warn("Failed to save client states journal", e);
        }
    }

    public static void clear()
    {
        states.clear();
        file = null;
        dirty = false;
        lastSave = 0;
    }
}
