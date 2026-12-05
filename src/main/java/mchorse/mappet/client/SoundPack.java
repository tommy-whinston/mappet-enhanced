package mchorse.mappet.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mchorse.mappet.CommonProxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

/** Runtime resource pack exposing the user's config/mappet/sounds OGG files. */
@Environment(EnvType.CLIENT)
public class SoundPack implements ResourcePack
{
    public static final String NAMESPACE = "mp.sounds";
    private final File folder;

    public SoundPack(File folder)
    {
        this.folder = folder;
        this.folder.mkdirs();
    }

    private InputStream jsonStream(JsonObject object)
    {
        return new ByteArrayInputStream(object.toString().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public InputSupplier<InputStream> openRoot(String... segments)
    {
        if (segments.length == 1 && "pack.mcmeta".equals(segments[0]))
        {
            return () -> new ByteArrayInputStream("{\"pack\":{\"pack_format\":15,\"description\":\"Mappet custom sounds\"}}".getBytes(StandardCharsets.UTF_8));
        }
        return null;
    }

    @Override
    public InputSupplier<InputStream> open(ResourceType type, Identifier id)
    {
        if (type != ResourceType.CLIENT_RESOURCES || !NAMESPACE.equals(id.getNamespace())) return null;
        if ("sounds.json".equals(id.getPath())) return () -> this.jsonStream(this.generateJson(this.folder, "", new JsonObject()));

        File file = this.getFile(id.getPath());
        return file.isFile() ? () -> new FileInputStream(file) : null;
    }

    @Override
    public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer)
    {
        if (type != ResourceType.CLIENT_RESOURCES || !NAMESPACE.equals(namespace)) return;
        if ("sounds.json".startsWith(prefix)) consumer.accept(new Identifier(NAMESPACE, "sounds.json"), () -> this.jsonStream(this.generateJson(this.folder, "", new JsonObject())));

        if (!this.folder.isDirectory()) return;
        try
        {
            Files.walk(this.folder.toPath()).filter(Files::isRegularFile).filter(path -> path.toString().toLowerCase().endsWith(".ogg")).forEach(path -> {
                String relative = this.folder.toPath().relativize(path).toString().replace('\\', '/');
                String resourcePath = "sounds/" + relative;
                if (resourcePath.startsWith(prefix)) consumer.accept(new Identifier(NAMESPACE, resourcePath), () -> Files.newInputStream(path));
            });
        }
        catch (IOException ignored) {}
    }

    @Override public Set<String> getNamespaces(ResourceType type) { return type == ResourceType.CLIENT_RESOURCES ? Collections.singleton(NAMESPACE) : Collections.emptySet(); }
    @Override public <T> T parseMetadata(ResourceMetadataReader<T> reader) { return null; }
    @Override public String getName() { return "Mappet custom sounds"; }
    @Override public boolean isAlwaysStable() { return true; }
    @Override public void close() {}

    private JsonObject generateJson(File directory, String prefix, JsonObject object)
    {
        File[] files = directory.listFiles();
        if (files == null) return object;

        for (File file : files)
        {
            String name = file.getName();
            if (file.isDirectory()) this.generateJson(file, prefix + name + "/", object);
            else if (name.toLowerCase().endsWith(".ogg"))
            {
                String id = name.substring(0, name.length() - 4);
                JsonObject sound = new JsonObject();
                JsonArray sounds = new JsonArray();
                sounds.add(NAMESPACE + ":" + prefix + id);
                sound.add("sounds", sounds);
                object.add(prefix.replace('/', '.') + id, sound);
            }
        }
        return object;
    }

    private File getFile(String path)
    {
        if (!path.startsWith("sounds/")) return new File(this.folder, "__missing__");
        return new File(this.folder, path.substring("sounds/".length()));
    }

    public static List<String> getCustomSoundEvents()
    {
        File soundsFolder = new File(CommonProxy.configFolder, "sounds");
        JsonObject json = new SoundPack(soundsFolder).generateJson(soundsFolder, "", new JsonObject());
        List<String> events = new ArrayList<>();
        for (Entry<String, JsonElement> entry : json.entrySet()) events.add(NAMESPACE + ":" + entry.getKey());
        return events;
    }
}
