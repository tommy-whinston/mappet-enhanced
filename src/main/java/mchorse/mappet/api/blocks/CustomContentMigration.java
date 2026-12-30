package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * Migrates saved world block/item identifiers when the custom content ID
 * namespace differs from the one the world was saved with. Unknown custom IDs
 * are resolved by their content slug, so legacy mappet:custom/..., old custom
 * namespaces and stale configs from previous tests all map to the current IDs.
 */
public final class CustomContentMigration
{
    private static final String MARKER_FILE = "content_namespace.txt";
    private static final Pattern JSON_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    private CustomContentMigration() {}

    public static void onServerStarting(MinecraftServer server)
    {
        if (server == null)
        {
            return;
        }

        try
        {
            Path root = server.getSavePath(WorldSavePath.ROOT);
            Path marker = root.resolve(Mappet.MOD_ID).resolve(MARKER_FILE);
            String current = CustomContentHelper.customNamespace();
            String previous = null;

            if (Files.isRegularFile(marker))
            {
                previous = new String(Files.readAllBytes(marker), StandardCharsets.UTF_8).trim();
            }

            if (previous != null && previous.equals(current))
            {
                return;
            }

            Files.createDirectories(marker.getParent());

            if (previous == null && current.isEmpty())
            {
                /* Existing worlds before migration support are already legacy;
                   just remember the baseline so a later namespace change migrates. */
                Files.write(marker, current.getBytes(StandardCharsets.UTF_8));
                return;
            }

            Mappet.LOGGER.info("Migrating world custom content IDs to namespace '{}'...",
                current.isEmpty() ? "mappet:custom (legacy)" : current);

            long started = System.currentTimeMillis();
            int[] counts = migrateWorld(root);

            Files.write(marker, current.getBytes(StandardCharsets.UTF_8));
            Mappet.LOGGER.info("World custom content ID migration done in {} ms: {} region file(s), {} NBT file(s), {} JSON file(s)",
                System.currentTimeMillis() - started, counts[0], counts[1], counts[2]);
        }
        catch (Throwable t)
        {
            Mappet.LOGGER.warn("Failed to migrate world custom content IDs", t);
        }
    }

    /** Translates stale custom block/item IDs in a chunk tag before Minecraft decodes it. */
    public static boolean translateChunkTag(NbtCompound nbt)
    {
        return translateCompound(nbt);
    }

    private static int[] migrateWorld(Path root) throws IOException
    {
        int[] counts = new int[3];
        Path mappetDir = root.resolve(Mappet.MOD_ID);
        List<Path> files = new ArrayList<Path>();

        try (Stream<Path> stream = Files.walk(root))
        {
            stream.filter(Files::isRegularFile).forEach(files::add);
        }

        for (Path file : files)
        {
            if (file.startsWith(mappetDir))
            {
                continue;
            }

            String name = file.getFileName().toString().toLowerCase();

            if (name.endsWith(".mappet-backup") || name.endsWith(".mappet-tmp")
                || name.equals("session.lock") || name.equals("level.dat") || name.equals("level.dat_old")
                || name.equals("fabricregistry.dat"))
            {
                continue;
            }

            try
            {
                if (name.endsWith(".mca"))
                {
                    if (migrateRegionFile(file))
                    {
                        counts[0]++;
                    }
                }
                else if (name.endsWith(".dat"))
                {
                    if (migrateDatFile(file))
                    {
                        counts[1]++;
                    }
                }
                else if (name.endsWith(".json"))
                {
                    Path relative = root.relativize(file);
                    String top = relative.getNameCount() > 0 ? relative.getName(0).toString() : "";

                    if (("stats".equals(top) || "advancements".equals(top)) && migrateJsonFile(file))
                    {
                        counts[2]++;
                    }
                }
            }
            catch (Throwable t)
            {
                Mappet.LOGGER.warn("Could not migrate world data file {}", file, t);
            }
        }

        return counts;
    }

    private static boolean migrateDatFile(Path file) throws IOException
    {
        NbtCompound tag;

        try (InputStream in = Files.newInputStream(file))
        {
            tag = NbtIo.readCompressed(in);
        }

        if (tag == null || !translateCompound(tag))
        {
            return false;
        }

        backup(file);
        Path temp = file.resolveSibling(file.getFileName().toString() + ".mappet-tmp");

        try (OutputStream out = Files.newOutputStream(temp))
        {
            NbtIo.writeCompressed(tag, out);
        }

        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    private static boolean migrateJsonFile(Path file) throws IOException
    {
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        Matcher matcher = JSON_ID.matcher(text);
        StringBuffer out = new StringBuffer();
        boolean changed = false;

        while (matcher.find())
        {
            String oldId = matcher.group();
            String newId = mapBlockId(oldId);

            if (newId == null)
            {
                newId = mapItemId(oldId);
            }

            if (newId != null && !newId.equals(oldId))
            {
                changed = true;
                matcher.appendReplacement(out, Matcher.quoteReplacement(newId));
            }
            else
            {
                matcher.appendReplacement(out, Matcher.quoteReplacement(oldId));
            }
        }

        matcher.appendTail(out);

        if (!changed)
        {
            return false;
        }

        backup(file);
        Files.write(file, out.toString().getBytes(StandardCharsets.UTF_8));
        return true;
    }

    private static boolean migrateRegionFile(Path file) throws IOException
    {
        byte[] old = Files.readAllBytes(file);

        if (old.length < 8192)
        {
            return false;
        }

        Map<Integer, ChunkPayload> chunks = new LinkedHashMap<Integer, ChunkPayload>();
        boolean anyChanged = false;

        for (int index = 0; index < 1024; index++)
        {
            int location = ((old[index * 4] & 255) << 16) | ((old[index * 4 + 1] & 255) << 8) | (old[index * 4 + 2] & 255);
            int sectors = old[index * 4 + 3] & 255;

            if (location == 0 || sectors == 0)
            {
                continue;
            }

            int offset = location * 4096;

            if (offset + 5 > old.length)
            {
                return false;
            }

            int length = readInt(old, offset);

            if (length < 1 || offset + 4 + length > old.length)
            {
                return false;
            }

            int compression = old[offset + 4] & 255;
            byte[] raw = new byte[length - 1];
            System.arraycopy(old, offset + 5, raw, 0, raw.length);
            boolean changed = false;

            try
            {
                byte[] nbtBytes = decompress(raw, compression);
                NbtCompound tag = NbtIo.read(new DataInputStream(new ByteArrayInputStream(nbtBytes)));

                if (tag != null && translateCompound(tag))
                {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    DataOutputStream dataOut = new DataOutputStream(buffer);
                    NbtIo.write(tag, dataOut);
                    dataOut.flush();
                    raw = compressZlib(buffer.toByteArray());
                    compression = 2;
                    changed = true;
                    anyChanged = true;
                }
            }
            catch (Throwable ignored)
            {
                /* Keep unknown/broken chunks untouched. */
            }

            chunks.put(index, new ChunkPayload(compression, raw));
        }

        if (!anyChanged)
        {
            return false;
        }

        backup(file);

        int totalSectors = 2;
        int[] offsets = new int[1024];
        int[] counts = new int[1024];
        List<Integer> indices = new ArrayList<Integer>(chunks.keySet());

        for (int index : indices)
        {
            ChunkPayload payload = chunks.get(index);
            int bytes = 4 + 1 + payload.data.length;
            int used = (bytes + 4095) / 4096;
            offsets[index] = totalSectors;
            counts[index] = used;
            totalSectors += used;
        }

        byte[] result = new byte[totalSectors * 4096];
        System.arraycopy(old, 4096, result, 4096, 4096);

        for (int index : indices)
        {
            ChunkPayload payload = chunks.get(index);
            int sector = offsets[index];
            result[index * 4] = (byte) (sector >> 16);
            result[index * 4 + 1] = (byte) (sector >> 8);
            result[index * 4 + 2] = (byte) sector;
            result[index * 4 + 3] = (byte) Math.min(255, counts[index]);
            int offset = sector * 4096;
            writeInt(result, offset, 1 + payload.data.length);
            result[offset + 4] = (byte) payload.compression;
            System.arraycopy(payload.data, 0, result, offset + 5, payload.data.length);
        }

        Path temp = file.resolveSibling(file.getFileName().toString() + ".mappet-tmp");
        Files.write(temp, result);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    private static void backup(Path file) throws IOException
    {
        Path backup = file.resolveSibling(file.getFileName().toString() + ".mappet-backup");

        if (!Files.exists(backup))
        {
            Files.copy(file, backup);
        }
    }

    private static byte[] decompress(byte[] raw, int compression) throws IOException
    {
        if (compression == 1)
        {
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(raw)))
            {
                return readAll(in);
            }
        }

        if (compression == 2)
        {
            try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(raw)))
            {
                return readAll(in);
            }
        }

        if (compression == 3)
        {
            return raw;
        }

        throw new IOException("Unknown region compression " + compression);
    }

    private static byte[] readAll(InputStream in) throws IOException
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;

        while ((read = in.read(buffer)) >= 0)
        {
            out.write(buffer, 0, read);
        }

        return out.toByteArray();
    }

    private static byte[] compressZlib(byte[] data) throws IOException
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (DeflaterOutputStream deflater = new DeflaterOutputStream(out))
        {
            deflater.write(data);
        }

        return out.toByteArray();
    }

    private static int readInt(byte[] data, int offset)
    {
        return ((data[offset] & 255) << 24) | ((data[offset + 1] & 255) << 16)
            | ((data[offset + 2] & 255) << 8) | (data[offset + 3] & 255);
    }

    private static void writeInt(byte[] data, int offset, int value)
    {
        data[offset] = (byte) (value >>> 24);
        data[offset + 1] = (byte) (value >>> 16);
        data[offset + 2] = (byte) (value >>> 8);
        data[offset + 3] = (byte) value;
    }

    private static boolean translateCompound(NbtCompound compound)
    {
        boolean changed = false;

        for (String key : new ArrayList<String>(compound.getKeys()))
        {
            NbtElement element = compound.get(key);

            if (element instanceof NbtCompound child)
            {
                changed |= translateCompound(child);
            }
            else if (element instanceof NbtList list)
            {
                changed |= translateList(list);
            }
            else if (element instanceof NbtString string)
            {
                String value = string.asString();
                String mapped = null;

                if ("Name".equals(key))
                {
                    mapped = mapBlockId(value);
                }
                else if ("id".equals(key))
                {
                    mapped = mapItemId(value);
                }

                if (mapped != null && !mapped.equals(value))
                {
                    compound.putString(key, mapped);
                    changed = true;
                }
            }
        }

        return changed;
    }

    private static boolean translateList(NbtList list)
    {
        boolean changed = false;

        for (int i = 0; i < list.size(); i++)
        {
            NbtElement element = list.get(i);

            if (element instanceof NbtCompound child)
            {
                changed |= translateCompound(child);
            }
            else if (element instanceof NbtList child)
            {
                changed |= translateList(child);
            }
        }

        return changed;
    }

    private static String mapBlockId(String value)
    {
        Identifier id = Identifier.tryParse(value);

        if (id == null || Registries.BLOCK.getOrEmpty(id).isPresent())
        {
            return null;
        }

        String path = id.getPath();
        String slug = null;

        if (path.startsWith("custom/"))
        {
            slug = path.substring("custom/".length());
        }
        else if (path.indexOf('/') < 0)
        {
            slug = path;
        }

        if (slug == null || Mappet.customBlocks == null)
        {
            return null;
        }

        CustomBlockData data = Mappet.customBlocks.getByRegistryId(slug);

        if (data == null || data.registryId == null || data.registryId.isEmpty())
        {
            return null;
        }

        return CustomContentHelper.registryIdentifier(data.registryId).toString();
    }

    private static String mapItemId(String value)
    {
        Identifier id = Identifier.tryParse(value);

        if (id == null || Registries.ITEM.getOrEmpty(id).isPresent()
            || Registries.ENTITY_TYPE.getOrEmpty(id).isPresent()
            || Registries.BLOCK_ENTITY_TYPE.getOrEmpty(id).isPresent())
        {
            return null;
        }

        String path = id.getPath();
        String slug = null;
        boolean customItemPath = false;

        if (path.startsWith("custom_item/"))
        {
            slug = path.substring("custom_item/".length());
            customItemPath = true;
        }
        else if (path.startsWith("custom/"))
        {
            slug = path.substring("custom/".length());
        }
        else if (path.indexOf('/') < 0)
        {
            slug = path;
        }

        if (slug == null)
        {
            return null;
        }

        if (!customItemPath && Mappet.customBlocks != null)
        {
            CustomBlockData block = Mappet.customBlocks.getByRegistryId(slug);

            if (block != null && block.registryId != null && !block.registryId.isEmpty())
            {
                return CustomContentHelper.registryIdentifier(block.registryId).toString();
            }
        }

        CustomItemData piece = findCustomItem(slug);

        if (piece != null && piece.registryId != null && !piece.registryId.isEmpty())
        {
            return CustomContentHelper.customItemIdentifier(piece.registryId).toString();
        }

        return null;
    }

    private static CustomItemData findCustomItem(String slug)
    {
        if (Mappet.customItems == null)
        {
            return null;
        }

        CustomItemData piece = Mappet.customItems.getByRegistryId(slug);

        if (piece != null)
        {
            return piece;
        }

        if (slug.matches(".+_item\\d*"))
        {
            String base = slug.replaceFirst("_item\\d*$", "");
            return Mappet.customItems.getByRegistryId(base);
        }

        return null;
    }

    private record ChunkPayload(int compression, byte[] data) {}
}
