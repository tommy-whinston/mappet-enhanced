package mchorse.mappet.client.renders.block;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.client.CustomBlockPack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Collects textures selectable for custom blocks and texture blocks. */
public final class CustomBlockTextures
{
    private CustomBlockTextures() {}

    public static Set<Identifier> getAvailable()
    {
        Set<Identifier> result = new HashSet<Identifier>();
        MinecraftClient mc = MinecraftClient.getInstance();

        try
        {
            for (Identifier resource : mc.getResourceManager()
                .findResources("textures/block", id -> id.getPath().endsWith(".png")).keySet())
            {
                result.add(resource);
            }
        }
        catch (Exception ignored)
        {
        }

        File config = CommonProxy.configFolder;
        File models = new File(config, "models/blocks");

        collect(result, models, "models/");
        collect(result, new File(new File(config, "blockbuster"), "models"), "blockbuster/");
        collect(result, new File(new File(config, "chameleon"), "models"), "chameleon/");

        return result;
    }

    public static List<String> getModels()
    {
        List<String> models = new ArrayList<String>();
        File folder = new File(CommonProxy.configFolder, "models/blocks");

        if (folder == null || !folder.isDirectory())
        {
            return models;
        }

        try
        {
            Files.walk(folder.toPath()).filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(".json"))
                .forEach(path -> models.add(folder.toPath().relativize(path).toString().replace('\\', '/')));
        }
        catch (IOException ignored)
        {
        }

        Collections.sort(models);

        return models;
    }

    private static void collect(Set<Identifier> result, File folder, String prefix)
    {
        if (folder == null || !folder.isDirectory())
        {
            return;
        }

        try
        {
            Files.walk(folder.toPath()).filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                .forEach(path -> {
                    String relative = folder.toPath().relativize(path).toString().replace('\\', '/');

                    try
                    {
                        result.add(new Identifier(CustomBlockPack.MODEL_NS, CustomBlockPack.MODEL_TEXTURE_PREFIX + prefix + relative));
                    }
                    catch (Exception ignored)
                    {
                    }
                });
        }
        catch (IOException ignored)
        {
        }
    }
}
