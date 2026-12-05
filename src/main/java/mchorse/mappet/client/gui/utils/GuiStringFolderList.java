package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.context.GuiContextMenu;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import mchorse.mappet.compat.client.LegacyGlStateManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class GuiStringFolderList extends GuiStringListElement
{
    public GuiStringFolderList(MinecraftClient mc, Consumer<List<String>> callback)
    {
        super(mc, callback);

        this.callback = (l) -> this.fileCallback(callback, l);
    }

    /**
     * A list of paths.
     */
    private final List<String> hierarchy = new ArrayList<String>();

    /**
     * Path in which current list is located. It's expected to be
     * something like "abc/def/ghi" (i.e. without trailing slash).
     */
    private String path = "";

    /**
     * Icon that is used to render "files."
     */
    private Icon fileIcon = Icons.FILE;

    /** Current search filter, used to map the display index back to the list. */
    private String contextFilter = "";

    /** Display-only extension for files (e.g. .js for scripts). */
    private String fileExtension = "";

    /** Display name in the current folder -> full content ID. */
    private final Map<String, String> displayToPath = new HashMap<String, String>();

    /** Full content ID -> display name in its folder. */
    private final Map<String, String> pathToDisplay = new HashMap<String, String>();

    private void fileCallback(Consumer<List<String>> callback, List<String> strings)
    {
        String display = strings.get(0);

        if (display.endsWith("/"))
        {
            String newPath;

            if (display.equals("../"))
            {
                int index = this.path.lastIndexOf('/');

                newPath = index == -1 ? "" : this.path.substring(0, index);
            }
            else
            {
                display = display.substring(0, display.length() - 1);
                newPath = this.getPath(display);
            }

            this.goTo(newPath);
        }
        else
        {
            strings.clear();
            strings.add(this.displayToPath.getOrDefault(display, this.getPath(display)));

            callback.accept(strings);
        }
    }

    public void setFileExtension(String fileExtension)
    {
        this.fileExtension = fileExtension == null ? "" : fileExtension;
        this.updateStrings();
    }

    public void setFileIcon(Icon icon)
    {
        this.fileIcon = icon;
    }

    public String getPath()
    {
        return this.path;
    }

    public String getPath(String name)
    {
        String mapped = this.displayToPath.get(name);

        if (mapped == null)
        {
            mapped = this.displayToPath.get(name + "/");
        }

        if (mapped != null)
        {
            return mapped;
        }

        if (name.endsWith("/"))
        {
            name = name.substring(0, name.length() - 1);
        }

        if (!this.fileExtension.isEmpty() && name.endsWith(this.fileExtension))
        {
            name = name.substring(0, name.length() - this.fileExtension.length());
        }

        if (this.path.isEmpty())
        {
            return name;
        }

        return this.path + "/" + name;
    }

    public void fill(Collection<String> hierarchy)
    {
        this.hierarchy.clear();
        this.hierarchy.addAll(hierarchy);

        this.goTo("");
    }

    private void goTo(String path)
    {
        this.path = path;

        this.filter("");
        this.setIndex(-1);
        this.updateStrings();
    }

    private void updateStrings()
    {
        Set<String> files = new LinkedHashSet<String>();
        Map<String, String> displayToPath = new HashMap<String, String>();
        Map<String, String> pathToDisplay = new HashMap<String, String>();

        if (!this.path.isEmpty())
        {
            files.add("../");
        }

        for (String path : this.hierarchy)
        {
            if (this.path.isEmpty())
            {
                int i = path.indexOf('/');

                if (i < 0)
                {
                    String display = path + this.fileExtension;

                    files.add(display);
                    displayToPath.put(display, path);
                    pathToDisplay.put(path, display);
                }
                else
                {
                    String folder = path.substring(0, i);
                    String display = folder + "/";

                    files.add(display);
                    displayToPath.put(display, folder);
                    pathToDisplay.put(folder, display);
                }
            }
            else if (path.startsWith(this.path + '/'))
            {
                String newPath = path.substring(this.path.length() + 1);

                if (newPath.isEmpty())
                {
                    continue;
                }

                int index = newPath.indexOf('/');

                if (index >= 0)
                {
                    String folder = newPath.substring(0, index);
                    String display = folder + "/";
                    String folderPath = this.path + "/" + folder;

                    files.add(display);
                    displayToPath.put(display, folderPath);
                    pathToDisplay.put(folderPath, display);
                }
                else
                {
                    String display = newPath + this.fileExtension;

                    files.add(display);
                    displayToPath.put(display, path);
                    pathToDisplay.put(path, display);
                }
            }
        }

        this.displayToPath.clear();
        this.displayToPath.putAll(displayToPath);
        this.pathToDisplay.clear();
        this.pathToDisplay.putAll(pathToDisplay);

        this.list.clear();
        this.list.addAll(files);

        this.sort();
        this.update();
    }

    @Override
    public void filter(String filter)
    {
        this.contextFilter = filter == null ? "" : filter.toLowerCase();

        super.filter(filter);
    }

    @Override
    public GuiContextMenu createContextMenu(GuiContext context)
    {
        int display = this.scroll.isInside(context) ? this.scroll.getIndex(context.mouseX, context.mouseY) : -1;

        this.setIndex(this.resolveIndex(display));

        return super.createContextMenu(context);
    }

    private int resolveIndex(int display)
    {
        if (display < 0)
        {
            return -1;
        }

        int current = 0;

        for (int i = 0; i < this.list.size(); i++)
        {
            String value = this.list.get(i);

            if (this.contextFilter.isEmpty() || this.elementToString(value).toLowerCase().contains(this.contextFilter))
            {
                if (current == display)
                {
                    return i;
                }

                current++;
            }
        }

        return -1;
    }

    /**
     * Enters a folder (or goes up for {@code ../}) selected in the list.
     */
    public void openFolder(String name)
    {
        this.setCurrentScroll(name);
        this.callback.accept(this.getCurrent());
    }

    public boolean hasInHierarchy(String path)
    {
        return this.hierarchy.contains(path);
    }

    public boolean hasFolder(String path)
    {
        if (path.isEmpty())
        {
            return true;
        }

        for (String entry : this.hierarchy)
        {
            if (entry.equals(path) || entry.startsWith(path + "/"))
            {
                return true;
            }
        }

        return false;
    }

    public void setFolder(String path)
    {
        this.goTo(path);
    }

    /**
     * Add file path to this hierarchy.
     */
    public void addFile(String path)
    {
        if (!this.hierarchy.contains(path))
        {
            this.hierarchy.add(path);
            this.updateStrings();
            this.setCurrentFile(path);
        }
    }

    /**
     * Removes given path from the hierarchy and currently displayed list.
     */
    public void removeFile(String path)
    {
        if (this.hierarchy.remove(path))
        {
            this.updateStrings();
            this.setIndex(-1);
        }
    }

    /**
     * It's like {@link #setCurrentScroll(Object)} but using file paths
     * listed in {@link #hierarchy}.
     */
    public void setCurrentFile(String path)
    {
        if (path == null)
        {
            return;
        }

        if (!this.fileExtension.isEmpty() && path.endsWith(this.fileExtension))
        {
            path = path.substring(0, path.length() - this.fileExtension.length());
        }

        if (!this.hierarchy.contains(path))
        {
            return;
        }

        int lastIndex = path.lastIndexOf('/');
        String folder = lastIndex < 0 ? "" : path.substring(0, lastIndex);
        String name = lastIndex < 0 ? path : path.substring(lastIndex + 1);
        String display = this.pathToDisplay.get(path);

        if (!this.fileExtension.isEmpty() && name.endsWith(this.fileExtension))
        {
            name = name.substring(0, name.length() - this.fileExtension.length());
        }

        if (display == null)
        {
            display = name + this.fileExtension;
        }

        this.goTo(folder);
        this.setCurrentScroll(display);
    }

    @Override
    protected void drawElementPart(String element, int i, int x, int y, boolean hover, boolean selected)
    {
        if (hover)
        {
            GuiHoverEffects.drawRow(x, y, this.scroll.w - 4, this.scroll.scrollItemSize);
        }

        LegacyGlStateManager.color(1, 1, 1, 1);
        (element.endsWith("/") ? Icons.FOLDER : this.fileIcon).render(x, y);

        super.drawElementPart(element, i, x + 12, y, hover, selected);
    }

    @Override
    protected boolean sortElements()
    {
        this.list.sort((p1, p2) ->
        {
            int isP1Folder = p1.equals("../") ? Integer.MAX_VALUE : p1.endsWith("/") ? 1 : 0;
            int isP2Folder = p2.equals("../") ? Integer.MAX_VALUE : p2.endsWith("/") ? 1 : 0;

            if (isP1Folder == isP2Folder)
            {
                return p1.compareTo(p2);
            }

            return (isP2Folder) - (isP1Folder);
        });

        return true;
    }
}
