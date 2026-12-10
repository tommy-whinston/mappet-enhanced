package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.ContentFactory;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.GuiStringFolderList;
import mchorse.mappet.client.gui.utils.GuiStringFolderSearchListElement;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentExit;
import mchorse.mappet.network.common.content.PacketContentFolder;
import mchorse.mappet.network.common.content.PacketContentRequestData;
import mchorse.mappet.network.common.content.PacketContentRequestNames;
import mchorse.mappet.utils.Colors;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.modals.GuiConfirmModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiPromptModal;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDrawable;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import org.apache.commons.io.FilenameUtils;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.util.List;

public abstract class GuiMappetDashboardPanel <T extends AbstractData> extends GuiDashboardPanel<GuiMappetDashboard>
{
    public static final IKey KEYS_CATEGORY = IKey.lang("mappet.gui.panels.keys.category");

    protected static final int SIDEBAR_WIDTH = 160;
    protected static final int ICON_BAR_WIDTH = 20;

    public GuiElement iconBar;
    public GuiIconElement toggleSide;
    public GuiIconElement toggleSidebar;
    public GuiElement sidebar;

    public GuiStringFolderSearchListElement names;
    public GuiStringFolderList namesList;

    public GuiElement editor;
    protected boolean sidebarLeft;
    protected boolean update;
    protected T data;
    protected boolean allowed;
    protected boolean save;
    protected String pendingDuplicate;

    public GuiMappetDashboardPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.sidebarLeft = Mappet.dashboardSidebarLeft != null && Mappet.dashboardSidebarLeft.get();

        this.sidebar = new GuiElement(mc);
        this.sidebar.flex().relative(this).x(1F).w(SIDEBAR_WIDTH).h(1F).anchorX(1F);
        this.iconBar = new GuiElement(mc);
        this.iconBar.flex().relative(this.sidebar).x(-ICON_BAR_WIDTH).w(ICON_BAR_WIDTH).h(1F).column(2);

        this.toggleSide = new GuiIconElement(mc, this.sidebarLeft ? Icons.MOVE_RIGHT : Icons.MOVE_LEFT, (element) -> this.toggleSidebarSide());
        this.toggleSide.tooltip(IKey.lang("mappet.gui.scripts.sidebar.side"), Direction.LEFT);
        this.toggleSidebar = new GuiIconElement(mc, Icons.RIGHTLOAD, (element) -> this.toggleSidebar());
        this.iconBar.add(this.toggleSidebar, this.toggleSide);

        GuiDrawable drawable = new GuiDrawable((context) -> mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawStringWithShadow(this.font, I18n.translate(this.getTitle()), this.names.area.x, this.area.y + 10, 0xffffff));

        this.names = new GuiStringFolderSearchListElement(mc, (list) -> this.pickData(list.get(0)));
        this.namesList = (GuiStringFolderList) this.names.list;
        this.names.label(IKey.lang("mappet.gui.search"));
        this.names.flex().relative(this.sidebar).xy(10, 25).w(1F, -20).h(1F, -35);
        this.names.list.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc);
            String selected = this.namesList.getCurrentFirst();
            String path = this.namesList.getPath();
            boolean parent = "../".equals(selected);
            boolean folder = selected != null && selected.endsWith("/") && !parent;
            boolean file = selected != null && !folder && !parent;
            String fullPath = selected == null || parent ? null : this.namesList.getPath(selected);
            String folderPath = folder ? this.namesList.getPath(selected.substring(0, selected.length() - 1)) : path;

            if (file)
            {
                String id = fullPath;

                menu.action(Icons.EDIT, IKey.lang("mappet.gui.panels.context.edit"), () -> this.pickData(id));
                menu.action(Icons.DUPE, IKey.lang("mappet.gui.panels.context.duplicate"), () -> this.duplicate(id));
                menu.action(Icons.EDIT, IKey.lang("mappet.gui.panels.context.rename"), () -> this.renameSelected(id));
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.panels.context.remove"), () -> this.removeSelected(id), Colors.NEGATIVE);
            }
            else if (folder)
            {
                menu.action(Icons.FOLDER, IKey.lang("mappet.gui.panels.context.open"), () -> this.namesList.openFolder(selected));
                menu.action(Icons.EDIT, IKey.lang("mappet.gui.panels.context.rename"), () -> this.renameSelectedFolder(folderPath));
                menu.action(Icons.REMOVE, IKey.lang("mappet.gui.panels.context.remove"), () -> this.removeSelectedFolder(folderPath), Colors.NEGATIVE);
            }
            else if (parent)
            {
                menu.action(Icons.FOLDER, IKey.lang("mappet.gui.panels.context.open"), () -> this.namesList.openFolder("../"));
            }
            else
            {
                menu.action(Icons.ADD, IKey.lang("mappet.gui.panels.context.create"), () -> this.addNewData((GuiIconElement) null, null));
                menu.action(Icons.ADD, IKey.lang("mappet.gui.panels.context.add_folder"), this::addFolder);
            }

            if (mc.isInSingleplayer() && (file || folder || selected == null))
            {
                menu.action(Icons.FOLDER, IKey.lang("mappet.gui.panels.context.open_folder"), () -> this.openFolderOnDisk(folderPath));
            }

            return menu.actions.getList().isEmpty() ? null : menu.shadow();
        });
        this.sidebar.add(drawable, this.names);

        this.editor = new GuiElement(mc);
        this.editor.flex().relative(this).wTo(this.iconBar.area).h(1F);

        this.markContainer();
        this.add(this.sidebar, this.iconBar, this.editor);

        this.keys().register(IKey.lang("mappet.gui.panels.keys.toggle_sidebar"), Keyboard.KEY_N, () -> this.toggleSidebar.clickItself(GuiBase.getCurrent())).category(KEYS_CATEGORY);

        this.applySidebarSide();
    }

    private void renameSelected(String id)
    {
        String name = fileName(id);

        GuiModal.addFullModal(this.sidebar, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.rename"), (value) ->
        {
            value = this.normalizeName(value);

            if (value.isEmpty())
            {
                return;
            }

            String newId = parentPath(id) + value;

            if (this.namesList.hasInHierarchy(newId))
            {
                return;
            }

            if (this.data != null && id.equals(this.data.getId()))
            {
                this.save = false;
                this.fill(null);
                Dispatcher.sendToServer(new PacketContentExit());
            }

            this.save();
            Dispatcher.sendToServer(new PacketContentData(this.getType(), id, null).rename(newId));
            this.namesList.removeFile(id);
            this.namesList.addFile(newId);
        }).filename().setValue(name));
    }

    private void removeSelected(String id)
    {
        GuiModal.addFullModal(this.sidebar, () -> new GuiConfirmModal(this.mc, IKey.lang("mappet.gui.panels.modals.remove"), (confirm) ->
        {
            if (!confirm)
            {
                return;
            }

            Dispatcher.sendToServer(new PacketContentData(this.getType(), id, null));
            this.namesList.removeFile(id);

            if (this.data != null && id.equals(this.data.getId()))
            {
                this.fill(null);
            }
        }));
    }

    private void renameSelectedFolder(String path)
    {
        String name = fileName(path);

        GuiModal.addFullModal(this.sidebar, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.rename_folder"), (value) ->
        {
            if (value.isEmpty())
            {
                return;
            }

            if (this.data != null && (this.data.getId().equals(path) || this.data.getId().startsWith(path + "/")))
            {
                this.save = false;
                this.fill(null);
                Dispatcher.sendToServer(new PacketContentExit());
            }

            Dispatcher.sendToServer(new PacketContentFolder(this.getType(), "", path).rename(value));
        }).filename().setValue(name));
    }

    private void removeSelectedFolder(String path)
    {
        GuiModal.addFullModal(this.sidebar, () -> new GuiConfirmModal(this.mc, IKey.lang("mappet.gui.panels.modals.remove_folder"), (confirm) ->
        {
            if (confirm)
            {
                if (this.data != null && (this.data.getId().equals(path) || this.data.getId().startsWith(path + "/")))
                {
                    this.save = false;
                    this.fill(null);
                    Dispatcher.sendToServer(new PacketContentExit());
                }

                Dispatcher.sendToServer(new PacketContentFolder(this.getType(), "", path).delete());
            }
        }));
    }

    private void openFolderOnDisk(String path)
    {
        File folder = this.getType().getManager().getFolder();

        if (folder == null)
        {
            return;
        }

        GuiUtils.openFolder(path.isEmpty() ? folder.getAbsolutePath() : new File(folder, path).getAbsolutePath());
    }

    private static String fileName(String id)
    {
        int index = id.lastIndexOf('/');

        return index == -1 ? id : id.substring(index + 1);
    }

    private static String parentPath(String id)
    {
        int index = id.lastIndexOf('/');

        return index == -1 ? "" : id.substring(0, index + 1);
    }

    private void toggleSidebar()
    {
        this.sidebar.toggleVisible();

        this.applySidebarSide();
    }

    public void toggleSidebarSide()
    {
        this.sidebarLeft = !this.sidebarLeft;

        if (Mappet.dashboardSidebarLeft == null)
        {
            this.applySidebarSide();

            return;
        }

        Mappet.dashboardSidebarLeft.set(this.sidebarLeft);

        if (Mappet.dashboardSidebarLeft.getConfig() != null)
        {
            Mappet.dashboardSidebarLeft.getConfig().save();
        }

        this.dashboard.syncSidebarSide();
    }

    /** Applies the saved sidebar side to every dashboard file panel. */
    public void syncSidebarSide()
    {
        this.sidebarLeft = Mappet.dashboardSidebarLeft != null && Mappet.dashboardSidebarLeft.get();
        this.applySidebarSide();
    }

    public boolean isSidebarLeft()
    {
        return this.sidebarLeft;
    }

    protected void applySidebarSide()
    {
        if (this.sidebar.isVisible())
        {
            if (this.sidebarLeft)
            {
                this.sidebar.flex().relative(this).x(0).w(SIDEBAR_WIDTH).h(1F).anchorX(0);
                this.iconBar.flex().relative(this.sidebar).x(SIDEBAR_WIDTH).w(ICON_BAR_WIDTH).h(1F).column(2);
                this.editor.flex().relative(this).x(SIDEBAR_WIDTH + ICON_BAR_WIDTH).w(1F, -(SIDEBAR_WIDTH + ICON_BAR_WIDTH)).h(1F);
            }
            else
            {
                this.sidebar.flex().relative(this).x(1F).w(SIDEBAR_WIDTH).h(1F).anchorX(1F);
                this.iconBar.flex().relative(this.sidebar).x(-ICON_BAR_WIDTH).w(ICON_BAR_WIDTH).h(1F).column(2);
                this.editor.flex().relative(this).x(0).w(1F, -(SIDEBAR_WIDTH + ICON_BAR_WIDTH)).h(1F);
            }
        }
        else if (this.sidebarLeft)
        {
            this.iconBar.flex().relative(this).x(0).w(ICON_BAR_WIDTH).h(1F).column(2);
            this.editor.flex().relative(this).x(ICON_BAR_WIDTH).w(1F, -ICON_BAR_WIDTH).h(1F);
        }
        else
        {
            this.iconBar.flex().relative(this).x(1F, -ICON_BAR_WIDTH).w(ICON_BAR_WIDTH).h(1F).column(2);
            this.editor.flex().relative(this).x(0).w(1F, -ICON_BAR_WIDTH).h(1F);
        }

        this.updateSidebarIcon();
        this.updateSideToggleIcon();
        this.resize();
    }

    private void updateSidebarIcon()
    {
        boolean left = this.sidebar.isVisible() == this.sidebarLeft;

        this.toggleSidebar.both(left ? Icons.LEFTLOAD : Icons.RIGHTLOAD);
    }

    private void updateSideToggleIcon()
    {
        this.toggleSide.both(this.sidebarLeft ? Icons.MOVE_RIGHT : Icons.MOVE_LEFT);
    }

    protected void toggleWithSidebar()
    {
        this.editor.flex().wTo(this.iconBar.area);
    }

    protected void toggleFull()
    {
        this.editor.flex().wTo(this.iconBar.area);
    }

    /**
     * Get the content type of this panel
     */
    public abstract IContentType getType();

    public abstract String getTitle();

    public void pickData(String id)
    {
        this.pendingDuplicate = null;
        this.save();

        Dispatcher.sendToServer(new PacketContentRequestData(this.getType(), id));
    }

    /* CRUD */

    protected void addNewData(GuiIconElement element)
    {
        this.addNewData(element, null);
    }

    protected void addNewData(GuiIconElement element, T data)
    {
        GuiModal.addFullModal(this.sidebar, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.add"), (name) -> this.addNewData(this.namesList.getPath(name), data)).filename());
    }

    protected void addNewData(String name, T data)
    {
        name = this.normalizeName(name);

        if (!this.namesList.hasInHierarchy(name))
        {
            this.save();

            if (data == null)
            {
                data = (T) ContentFactory.create(this.getType(), name, null);
                this.fillDefaultData(data);
            }
            else
            {
                data.setId(name);
            }

            Dispatcher.sendToServer(new PacketContentData(this.getType(), name, data.serializeNBT()));
            this.namesList.addFile(name);

            this.fill(data);
        }
    }

    private void addFolder()
    {
        GuiModal.addFullModal(this.sidebar, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.add_folder"), this::addFolder).filename());
    }

    private void addFolder(String name)
    {
        Dispatcher.sendToServer(new PacketContentFolder(this.getType(), name, this.namesList.getPath("")));
    }

    private void renameFolder()
    {
        if (this.namesList.getPath().isEmpty())
        {
            return;
        }

        String name = FilenameUtils.getBaseName(this.namesList.getPath());

        GuiModal.addFullModal(this.sidebar, () -> new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.rename_folder"), this::renameFolder).filename().setValue(name));
    }

    private void renameFolder(String name)
    {
        String path = this.namesList.getPath("");

        Dispatcher.sendToServer(new PacketContentFolder(this.getType(), "", path.substring(0, path.length() - 1)).rename(name));
        this.fill(null);
    }

    private void removeFolder()
    {
        if (!this.namesList.getPath().isEmpty())
        {
            return;
        }

        GuiModal.addFullModal(this.sidebar, () -> new GuiConfirmModal(this.mc, IKey.lang("mappet.gui.panels.modals.remove_folder"), this::removeFolder));
    }

    private void removeFolder(Boolean isDelete)
    {
        if (isDelete)
        {
            String path = this.namesList.getPath("");
            Dispatcher.sendToServer(new PacketContentFolder(this.getType(), "", path.substring(0, path.length() - 1)).delete());
        }
    }

    protected void fillDefaultData(T data)
    {}

    protected void dupeData(GuiIconElement element)
    {
        if (this.data == null)
        {
            return;
        }

        GuiModal.addFullModal(this.sidebar, () ->
        {
            String path = this.getDataPath();
            String base = fileName(this.data.getId());
            String name = base + "_copy";
            int index = 2;

            while (this.namesList.hasInHierarchy(path + name))
            {
                name = base + "_copy" + index;
                index += 1;
            }

            GuiPromptModal promptModal = new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.dupe"), this::dupeData);

            return promptModal.setValue(name).filename();
        });
    }

    /**
     * Duplicates the right-clicked entry. If it isn't open yet, request its
     * data first and finish duplication once the panel receives it.
     */
    protected void duplicate(String id)
    {
        if (id == null)
        {
            return;
        }

        if (this.data != null && id.equals(this.data.getId()))
        {
            this.dupeData((GuiIconElement) null);

            return;
        }

        this.pickData(id);
        this.pendingDuplicate = id;
    }

    protected void dupeData(String name)
    {
        if (this.data == null)
        {
            return;
        }

        name = this.normalizeName(name);

        if (name.isEmpty())
        {
            return;
        }

        String newId = this.getDataPath() + name;

        if (!this.namesList.hasInHierarchy(newId))
        {
            this.save();

            T data = (T) ContentFactory.create(this.getType(), newId, this.data.serializeNBT());

            Dispatcher.sendToServer(new PacketContentData(this.getType(), newId, data.serializeNBT()));

            this.namesList.addFile(newId);

            this.fill(data);
        }
    }

    protected void renameData(GuiIconElement element)
    {
        if (this.data == null)
        {
            return;
        }

        GuiModal.addFullModal(this.sidebar, () ->
        {
            GuiPromptModal promptModal = new GuiPromptModal(this.mc, IKey.lang("mappet.gui.panels.modals.rename"), this::renameData);

            return promptModal.setValue(this.data.getId().substring(this.data.getId().lastIndexOf('/') + 1)).filename();
        });
    }

    protected void renameData(String name)
    {
        name = this.normalizeName(name);

        if (!this.namesList.hasInHierarchy(name))
        {
            String path = this.getDataPath();
            String newId = path + name;
            Dispatcher.sendToServer(new PacketContentData(this.getType(), this.data.getId(), this.data.serializeNBT()).rename(newId));

            this.namesList.removeFile(this.data.getId());
            this.namesList.addFile(newId);

            this.data.setId(newId);
        }
    }

    /**
     * Hook for content types that need to normalize user-provided IDs (for
     * example, scripts shouldn't store the {@code .js} extension in their ID).
     */
    protected String normalizeName(String name)
    {
        return name;
    }

    protected String getDataPath()
    {
        String output = "";
        int index = this.data.getId().lastIndexOf('/');

        if (index != -1)
        {
            output = this.data.getId().substring(0, index + 1);
        }

        return output;
    }

    protected void removeData(GuiIconElement element)
    {
        if (this.data == null)
        {
            return;
        }

        GuiModal.addFullModal(this.sidebar, () -> new GuiConfirmModal(this.mc, IKey.lang("mappet.gui.panels.modals.remove"), this::removeData));
    }

    protected void removeData(boolean confirm)
    {
        if (this.data != null && confirm)
        {
            Dispatcher.sendToServer(new PacketContentData(this.getType(), this.data.getId(), null));

            this.namesList.removeFile(this.data.getId());
            this.fill(null);
        }
    }

    /* Data population */

    public final void fill(T data)
    {
        this.fill(data, true);
    }

    public T getData()
    {
        return this.data;
    }

    public void fill(T data, boolean allowed)
    {
        this.data = data;
        this.allowed = allowed;
        this.editor.setEnabled(allowed);
        this.save = data != null && allowed;

        if (data == null)
        {
            this.pendingDuplicate = null;
        }
        else if (this.pendingDuplicate != null && this.pendingDuplicate.equals(data.getId()))
        {
            String id = this.pendingDuplicate;

            this.pendingDuplicate = null;

            /* Run after the panel's own fill() finished, so duplicating an
             * unopened script doesn't save the previous editor contents. */
            MinecraftClient.getInstance().execute(() ->
            {
                if (this.data != null && id.equals(this.data.getId()))
                {
                    this.dupeData((GuiIconElement) null);
                }
            });
        }
    }

    /**
     * Applies data coming from the server. A local editor that already owns
     * the editing lock must not be overwritten by a stale broadcast.
     */
    public void receive(T data, boolean allowed)
    {
        if (allowed && this.allowed && this.data != null && data != null && this.data.getId().equals(data.getId()))
        {
            return;
        }

        this.fill(data, allowed);
    }

    public void fillNames(List<String> names)
    {
        String value = this.data == null ? null : this.data.getId();
        String folder = this.namesList.getPath();
        String selected = this.namesList.getCurrentFirst();

        if (value != null && !this.allowed && !names.contains(value))
        {
            this.save = false;
            this.fill(null);
            value = null;
        }

        this.namesList.fill(names);
        this.namesList.sort();

        if (!folder.isEmpty() && this.namesList.hasFolder(folder))
        {
            this.namesList.setFolder(folder);

            if (selected != null && this.namesList.getList().contains(selected))
            {
                this.namesList.setCurrentScroll(selected);
            }
            else if (value != null && parentFolder(value).equals(folder))
            {
                this.namesList.setCurrentFile(value);
            }
        }
        else if (value != null)
        {
            this.namesList.setCurrentFile(value);
        }
    }

    private static String parentFolder(String id)
    {
        int index = id.lastIndexOf('/');

        return index == -1 ? "" : id.substring(0, index);
    }

    protected GuiScrollElement createScrollEditor()
    {
        GuiScrollElement scrollEditor = new GuiScrollElement(mc);

        scrollEditor.flex().relative(this.editor).wh(1F, 1F).column(5).stretch().vertical().scroll().padding(10);

        return scrollEditor;
    }

    @Override
    public void open()
    {
        super.open();

        this.update = true;
        this.save = true;
    }

    @Override
    public void appear()
    {
        super.appear();

        if (this.update)
        {
            this.update = false;

            this.requestDataNames();
        }

        if (this.data != null)
        {
            Dispatcher.sendToServer(new PacketContentRequestData(this.getType(), this.data.getId()));
        }
    }

    public void requestDataNames()
    {
        Dispatcher.sendToServer(new PacketContentRequestNames(this.getType()));
    }

    @Override
    public void disappear()
    {
        super.disappear();

        if (this.save)
        {
            this.save();
        }

        this.allowed = false;
        Dispatcher.sendToServer(new PacketContentExit());
    }

    @Override
    public void close()
    {
        super.close();

        if (this.save)
        {
            this.save();
        }
    }

    public void save()
    {
        if (!this.update && this.data != null && this.editor.isEnabled())
        {
            this.preSave();
            Dispatcher.sendToServer(new PacketContentData(this.getType(), this.data.getId(), this.data.serializeNBT()));
        }
    }

    protected void preSave()
    {}

    @Override
    public void draw(GuiContext context)
    {
        if (this.drawsPanelBackground())
        {
            this.area.draw(0xFF0E1013);
        }

        if (this.iconBar.isVisible())
        {
            this.iconBar.area.draw(0xFF101216);
        }

        if (this.drawsPanelBackground())
        {
            if (this.sidebarLeft)
            {
                GuiDraw.drawHorizontalGradientRect(this.iconBar.area.ex(), this.iconBar.area.y, this.iconBar.area.ex() + 6, this.iconBar.area.ey(), 0x29000000, 0);
            }
            else
            {
                GuiDraw.drawHorizontalGradientRect(this.iconBar.area.x - 6, this.iconBar.area.y, this.iconBar.area.x, this.iconBar.area.ey(), 0, 0x29000000);
            }
        }

        if (this.sidebar.isVisible())
        {
            this.sidebar.area.draw(0xFF17191D);
        }

        super.draw(context);

        if (!this.editor.isEnabled() && this.data != null)
        {
            GuiDraw.drawLockedArea(this.editor);
        }
    }

    /** Whether this panel paints its own dark background over the world. */
    protected boolean drawsPanelBackground()
    {
        return true;
    }
}
