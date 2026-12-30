package mchorse.mappet.client.gui.utils;

import mchorse.mappet.client.CustomBlockPack;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.input.GuiTexturePicker;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.utils.files.FileTree;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FileEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Opens McLib's texture picker with Mappet's selectable textures. */
public final class MappetTexturePicker
{
    private static final Map<String, MappetTextureTree> TREES = new HashMap<String, MappetTextureTree>();
    private static final FileTree ROOT = new FileTree()
    {{
        this.root = new FolderEntry("root", null, null);
    }};

    private MappetTexturePicker()
    {}

    public static void open(MinecraftClient mc, Identifier current, Consumer<Identifier> callback)
    {
        refreshTrees();

        GuiContext context = GuiBase.getCurrent();

        if (context == null || context.screen == null)
        {
            return;
        }

        GuiTexturePicker picker = new GuiTexturePicker(mc, value ->
        {
            if (value == null)
            {
                if (callback != null)
                {
                    callback.accept(null);
                }

                return;
            }

            Identifier id = Identifier.tryParse(value.toString());

            if (id == null)
            {
                try
                {
                    id = value.toIdentifier();
                }
                catch (Exception ignored)
                {}
            }

            /* Ignore unsupported values (e.g. multi-skin composites) instead
               of clearing the currently selected texture. */
            if (id != null && callback != null)
            {
                callback.accept(id);
            }
        });

        picker.tree = ROOT;
        picker.fill(current == null ? null
            : RLUtils.create(current.getNamespace(), current.getPath()));
        picker.flex().relative(context.screen.root).wh(1F, 1F);
        context.screen.root.add(picker);
        context.screen.root.resize();
    }

    private static void refreshTrees()
    {
        Set<Identifier> textures = new LinkedHashSet<Identifier>();

        textures.addAll(CustomBlockTextures.getAvailableForItems());
        textures.addAll(CustomBlockTextures.getArmorTextures());

        Map<String, List<Identifier>> byNamespace = new HashMap<String, List<Identifier>>();

        for (Identifier texture : textures)
        {
            if (texture == null)
            {
                continue;
            }

            List<Identifier> list = byNamespace.get(texture.getNamespace());

            if (list == null)
            {
                list = new ArrayList<Identifier>();
                byNamespace.put(texture.getNamespace(), list);
            }

            list.add(texture);
        }

        Iterator<Map.Entry<String, MappetTextureTree>> iterator = TREES.entrySet().iterator();

        while (iterator.hasNext())
        {
            Map.Entry<String, MappetTextureTree> entry = iterator.next();

            if (!byNamespace.containsKey(entry.getKey()))
            {
                ROOT.root.getRawEntries().remove(entry.getValue().root);
                iterator.remove();
            }
        }

        for (Map.Entry<String, List<Identifier>> entry : byNamespace.entrySet())
        {
            String namespace = entry.getKey();
            MappetTextureTree tree = TREES.get(namespace);

            if (tree == null)
            {
                tree = new MappetTextureTree(namespace);
                tree.root.parent = ROOT.root;
                ROOT.root.getRawEntries().add(tree.root);
                TREES.put(namespace, tree);
            }

            tree.populate(entry.getValue());
        }

        ROOT.root.getRawEntries().sort((a, b) ->
        {
            int priorityA = namespacePriority(a.title);
            int priorityB = namespacePriority(b.title);

            return priorityA != priorityB ? Integer.compare(priorityA, priorityB) : FileTree.SORTER.compare(a, b);
        });
    }

    private static int namespacePriority(String namespace)
    {
        if (CustomBlockPack.MODEL_NS.equals(namespace))
        {
            return 0;
        }

        if ("minecraft".equals(namespace))
        {
            return 1;
        }

        return 2;
    }

    private static class MappetTextureTree extends FileTree
    {
        private final String namespace;

        MappetTextureTree(String namespace)
        {
            super();

            this.namespace = namespace;
            this.root = new FolderEntry(namespace, null, null);
        }

        void populate(List<Identifier> textures)
        {
            this.root.getRawEntries().clear();

            for (Identifier texture : textures)
            {
                this.addTexture(texture);
            }

            this.sort(this.root);

            if (this.root.parent != null)
            {
                FileTree.addBackEntry(this.root);
            }
        }

        private void addTexture(Identifier texture)
        {
            String path = texture.getPath();
            String[] segments = path.split("/");

            if (segments.length == 0)
            {
                return;
            }

            FolderEntry folder = this.root;

            for (int i = 0; i < segments.length - 1; i++)
            {
                String segment = segments[i];
                FolderEntry child = null;

                for (AbstractEntry entry : folder.getRawEntries())
                {
                    if (entry instanceof FolderEntry && entry.title.equals(segment))
                    {
                        child = (FolderEntry) entry;
                        break;
                    }
                }

                if (child == null)
                {
                    child = new FolderEntry(segment, null, folder);
                    FileTree.addBackEntry(child);
                    folder.getRawEntries().add(child);
                }

                folder = child;
            }

            String name = segments[segments.length - 1];
            ResourceLocation resource = RLUtils.create(this.namespace, path);

            folder.getRawEntries().add(new FileEntry(name, null, resource));
        }

        private void sort(FolderEntry folder)
        {
            folder.getRawEntries().sort(FileTree.SORTER);

            for (AbstractEntry entry : folder.getRawEntries())
            {
                if (entry instanceof FolderEntry)
                {
                    this.sort((FolderEntry) entry);
                }
            }
        }
    }
}
