package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.ui.UIProject;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIComponentRegistry;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIParentComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.utils.LayoutType;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.GuiUserInterface;
import mchorse.mappet.client.gui.scripts.GuiTextEditor;
import mchorse.mappet.client.gui.uibuilder.GuiUIBuilderPreview;
import mchorse.mappet.client.gui.uibuilder.UIBuilderCatalog;
import mchorse.mappet.client.gui.uibuilder.UIBuilderCodeGenerator;
import mchorse.mappet.client.gui.utils.MappetItemPicker;
import mchorse.mappet.client.gui.utils.graphics.EllipseGraphic;
import mchorse.mappet.client.gui.utils.graphics.GradientGraphic;
import mchorse.mappet.client.gui.utils.graphics.Graphic;
import mchorse.mappet.client.gui.utils.graphics.IconGraphic;
import mchorse.mappet.client.gui.utils.graphics.ImageGraphic;
import mchorse.mappet.client.gui.utils.graphics.LineGraphic;
import mchorse.mappet.client.gui.utils.graphics.OutlineGraphic;
import mchorse.mappet.client.gui.utils.graphics.RectGraphic;
import mchorse.mappet.client.gui.utils.graphics.RoundedRectGraphic;
import mchorse.mappet.client.gui.utils.graphics.ShadowGraphic;
import mchorse.mappet.client.gui.utils.graphics.TextGraphic;
import mchorse.mappet.client.gui.utils.graphics.VignetteGraphic;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiCirculateElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiColorElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.StringNbtReader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

/**
 * Visual UI builder panel for the Mappet dashboard. Stores projects as regular
 * content files and edits component trees with live preview, reflection based
 * property inspector, graphics shapes and JavaScript code generation.
 */
public class GuiUIBuilderPanel extends GuiMappetDashboardPanel<UIProject>
{
    private static class NodeEntry
    {
        public final Object target;
        public final Object parent;
        public final int index;
        public final int depth;
        public final boolean project;

        public NodeEntry(Object target, Object parent, int index, int depth, boolean project)
        {
            this.target = target;
            this.parent = parent;
            this.index = index;
            this.depth = depth;
            this.project = project;
        }
    }

    private final GuiElement rightPanel;
    private final GuiElement toolbar;
    private final GuiStringListElement tree;
    private final GuiScrollElement inspector;
    private final GuiUIBuilderPreview preview;
    private final GuiIconElement componentsTabButton;
    private final GuiIconElement settingsTabButton;
    private final GuiIconElement hideButton;
    private final GuiIconElement showButton;
    private final GuiButtonElement saveButton;
    private final GuiButtonElement codeButton;
    private final GuiButtonElement testButton;

    private final List<NodeEntry> entries = new ArrayList<NodeEntry>();
    private final Map<String, Object> addMap = new LinkedHashMap<String, Object>();
    private Object selected;
    private NodeEntry selectedEntry;
    private boolean projectSelected = true;
    private boolean settingsTab;
    private boolean sidebarHidden;
    private boolean suppressTree;
    private NbtCompound clipboardComponent;
    private NbtCompound clipboardGraphic;
    private String clipboardGraphicType = "";
    private final Map<String, String> clipboardCallbacks = new HashMap<String, String>();

    public GuiUIBuilderPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.CODE);

        /* Full-screen live preview over the world, like the original builder. */
        this.preview = new GuiUIBuilderPreview(mc);
        this.preview.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);

        this.rightPanel = new GuiElement(mc)
        {
            @Override
            public void draw(GuiContext context)
            {
                GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.ey(), 0xAA000000);
                GuiDraw.drawRect(this.area.x, this.area.y, this.area.x + 1, this.area.ey(), 0x44FFFFFF);
                super.draw(context);
            }
        };
        this.rightPanel.flex().relative(this.editor).x(1F, -290).y(0).w(290).h(1F);

        GuiElement topRow = new GuiElement(mc);
        topRow.flex().relative(this.rightPanel).xy(4, 4).w(1F, -8).h(18);

        this.componentsTabButton = new GuiIconElement(mc, Icons.FOLDER, b -> this.setTab(false));
        this.componentsTabButton.tooltip(IKey.str("Components"));
        this.componentsTabButton.flex().relative(topRow).xy(0, 0).wh(16, 16);

        this.settingsTabButton = new GuiIconElement(mc, Icons.GEAR, b -> this.setTab(true));
        this.settingsTabButton.tooltip(IKey.str("Settings"));
        this.settingsTabButton.flex().relative(topRow).xy(18, 0).wh(16, 16);

        GuiElement title = Elements.label(IKey.str("Config")).color(0xff9aa4b2);
        title.flex().relative(topRow).x(38).y(4);

        this.saveButton = new GuiButtonElement(mc, IKey.str("Save"), b -> this.save());
        this.saveButton.color(0x15803d);
        this.saveButton.flex().relative(topRow).x(72).y(1).wh(54, 16);

        this.codeButton = new GuiButtonElement(mc, IKey.str("Code"), b -> this.showCode());
        this.codeButton.color(0x1d4ed8);
        this.codeButton.flex().relative(topRow).x(128).y(1).wh(54, 16);

        this.testButton = new GuiButtonElement(mc, IKey.str("Test"), b -> this.testOpen());
        this.testButton.color(0x6d28d9);
        this.testButton.flex().relative(topRow).x(184).y(1).wh(54, 16);

        this.hideButton = new GuiIconElement(mc, Icons.RIGHTLOAD, b -> this.toggleSidebar());
        this.hideButton.tooltip(IKey.str("Hide config panel"));
        this.hideButton.flex().relative(topRow).x(1F, -16).y(0).wh(16, 16);

        topRow.add(this.componentsTabButton, this.settingsTabButton, title, this.saveButton, this.codeButton, this.testButton, this.hideButton);

        this.toolbar = new GuiElement(mc);
        this.toolbar.flex().relative(this.rightPanel).xy(4, 26).w(1F, -8).h(16);

        GuiIconElement add = new GuiIconElement(mc, Icons.ADD, b -> this.openAddOverlay());
        add.tooltip(IKey.str("Add component"));
        add.flex().relative(this.toolbar).x(0).y(0).wh(16, 16);

        GuiIconElement copy = new GuiIconElement(mc, Icons.COPY, b -> this.copySelected());
        copy.tooltip(IKey.str("Copy"));
        copy.flex().relative(this.toolbar).x(18).y(0).wh(16, 16);

        GuiIconElement paste = new GuiIconElement(mc, Icons.PASTE, b -> this.pasteClipboard());
        paste.tooltip(IKey.str("Paste"));
        paste.flex().relative(this.toolbar).x(36).y(0).wh(16, 16);

        GuiIconElement dupe = new GuiIconElement(mc, Icons.DUPE, b -> this.duplicateSelected());
        dupe.tooltip(IKey.str("Duplicate"));
        dupe.flex().relative(this.toolbar).x(54).y(0).wh(16, 16);

        GuiIconElement remove = new GuiIconElement(mc, Icons.REMOVE, b -> this.removeSelected());
        remove.tooltip(IKey.str("Remove"));
        remove.flex().relative(this.toolbar).x(72).y(0).wh(16, 16);

        GuiIconElement up = new GuiIconElement(mc, Icons.MOVE_UP, b -> this.moveSelected(-1));
        up.tooltip(IKey.str("Move up"));
        up.flex().relative(this.toolbar).x(90).y(0).wh(16, 16);

        GuiIconElement down = new GuiIconElement(mc, Icons.MOVE_DOWN, b -> this.moveSelected(1));
        down.tooltip(IKey.str("Move down"));
        down.flex().relative(this.toolbar).x(108).y(0).wh(16, 16);

        this.toolbar.add(add, copy, paste, dupe, remove, up, down);

        this.tree = new GuiStringListElement(mc, list -> this.onTreePicked());
        this.tree.background();
        this.tree.flex().relative(this.rightPanel).xy(4, 46).w(1F, -8).h(112);

        this.inspector = new GuiScrollElement(mc);
        this.inspector.flex().relative(this.rightPanel).xy(4, 162).w(1F, -8).h(1F, -166).column(4).vertical().stretch().scroll().padding(4);
        this.inspector.scroll.scrollSpeed *= 2;

        this.rightPanel.add(topRow, this.toolbar, this.tree, this.inspector);

        this.showButton = new GuiIconElement(mc, Icons.LEFTLOAD, b -> this.toggleSidebar());
        this.showButton.tooltip(IKey.str("Show config panel"));
        this.showButton.flex().relative(this.editor).x(1F, -20).y(4).wh(16, 16);

        this.editor.add(this.preview, this.rightPanel, this.showButton);

        this.settingsTab = false;
        this.applyTabState();
        this.showButton.setVisible(false);
    }

    private void setTab(boolean settings)
    {
        if (this.settingsTab == settings)
        {
            return;
        }

        this.settingsTab = settings;
        this.applyTabState();

        if (this.data != null)
        {
            this.rebuildInspector();
        }

        this.rightPanel.resize();
    }

    private void applyTabState()
    {
        boolean components = !this.settingsTab;

        this.componentsTabButton.setEnabled(components);
        this.settingsTabButton.setEnabled(!components);
        this.toolbar.setVisible(components);
        this.tree.setVisible(components);

        if (components)
        {
            this.inspector.flex().xy(4, 162).w(1F, -8).h(1F, -166);
        }
        else
        {
            this.inspector.flex().xy(4, 28).w(1F, -8).h(1F, -32);
        }
    }

    private void toggleSidebar()
    {
        this.sidebarHidden = !this.sidebarHidden;

        boolean visible = this.data != null;

        this.rightPanel.setVisible(visible && !this.sidebarHidden);
        this.showButton.setVisible(visible && this.sidebarHidden);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.UIS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.uis";
    }

    @Override
    public boolean needsBackground()
    {
        return false;
    }

    @Override
    protected boolean drawsPanelBackground()
    {
        return false;
    }

    @Override
    public void fill(UIProject data, boolean allowed)
    {
        super.fill(data, allowed);

        this.clipboardComponent = null;
        this.clipboardGraphic = null;
        this.clipboardGraphicType = "";
        this.clipboardCallbacks.clear();
        this.selected = null;
        this.selectedEntry = null;
        this.projectSelected = data != null;
        this.settingsTab = false;
        this.applyTabState();

        this.preview.setVisible(data != null);
        this.preview.setProject(data);
        this.preview.setSelected(null);
        this.rightPanel.setVisible(data != null && !this.sidebarHidden);
        this.showButton.setVisible(data != null && this.sidebarHidden);

        this.rebuildTree();
        this.rebuildInspector();
    }

    /* ==================== Tree ==================== */

    private void refreshTree()
    {
        this.entries.clear();
        this.entries.add(new NodeEntry(null, null, -1, 0, true));

        if (this.data != null)
        {
            for (int i = 0; i < this.data.ui.root.getChildComponents().size(); i++)
            {
                this.collectComponent(this.data.ui.root.getChildComponents().get(i), this.data.ui.root, i, 1);
            }
        }

        List<String> labels = new ArrayList<String>();
        int selectedIndex = 0;
        NodeEntry matchedEntry = null;

        for (int i = 0; i < this.entries.size(); i++)
        {
            NodeEntry entry = this.entries.get(i);

            labels.add(this.labelFor(entry));

            if (this.selectedEntry != null && entry.target == this.selectedEntry.target && entry.project == this.selectedEntry.project)
            {
                selectedIndex = i;
                matchedEntry = entry;
            }
        }

        if (matchedEntry != null)
        {
            this.selectedEntry = matchedEntry;
        }

        this.suppressTree = true;

        try
        {
            this.tree.setList(labels);

            if (!labels.isEmpty())
            {
                this.tree.setIndex(selectedIndex);
            }
        }
        finally
        {
            this.suppressTree = false;
        }
    }

    private void collectComponent(UIComponent component, Object parent, int index, int depth)
    {
        this.entries.add(new NodeEntry(component, parent, index, depth, false));

        if (component instanceof UIGraphicsComponent graphics)
        {
            for (int i = 0; i < graphics.graphics.size(); i++)
            {
                this.entries.add(new NodeEntry(graphics.graphics.get(i), graphics, i, depth + 1, false));
            }
        }

        if (component instanceof UIParentComponent parentComponent)
        {
            for (int i = 0; i < parentComponent.getChildComponents().size(); i++)
            {
                this.collectComponent(parentComponent.getChildComponents().get(i), parentComponent, i, depth + 1);
            }
        }
    }

    private String labelFor(NodeEntry entry)
    {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < entry.depth; i++)
        {
            sb.append("  ");
        }

        if (entry.project)
        {
            return "Project: " + (this.data == null ? "-" : this.data.getId());
        }

        if (entry.target instanceof Graphic graphic)
        {
            String name = graphicName(graphic);
            String extra = "";

            if (graphic instanceof TextGraphic text && text.text != null)
            {
                extra = UIBuilderCatalog.shorten(text.text, 16);
            }
            else if (graphic instanceof IconGraphic icon && icon.id != null)
            {
                extra = icon.id;
            }

            return sb + name + (extra.isEmpty() ? "" : " · " + extra);
        }

        if (entry.target instanceof UIComponent component)
        {
            return sb + UIBuilderCatalog.describe(component);
        }

        return sb.toString();
    }

    private static String graphicName(Graphic graphic)
    {
        if (graphic instanceof GradientGraphic) return "Gradient";
        if (graphic instanceof ShadowGraphic) return "Shadow";
        if (graphic instanceof TextGraphic) return "Text";
        if (graphic instanceof IconGraphic) return "Icon";
        if (graphic instanceof ImageGraphic) return "Image";
        if (graphic instanceof OutlineGraphic) return "Outline";
        if (graphic instanceof LineGraphic) return "Line";
        if (graphic instanceof EllipseGraphic) return "Ellipse";
        if (graphic instanceof RoundedRectGraphic) return "Rounded Rect";
        if (graphic instanceof VignetteGraphic) return "Vignette";
        if (graphic instanceof RectGraphic) return "Rect";

        return "Graphic";
    }

    private void rebuildTree()
    {
        this.refreshTree();
    }

    private void onTreePicked()
    {
        if (this.suppressTree)
        {
            return;
        }

        int index = this.tree.getIndex();

        if (index >= 0 && index < this.entries.size())
        {
            this.selectEntry(this.entries.get(index));
        }
    }

    private void selectEntry(NodeEntry entry)
    {
        this.selectedEntry = entry;

        if (entry == null || entry.project)
        {
            this.projectSelected = true;
            this.selected = null;

            if (!this.settingsTab)
            {
                this.settingsTab = true;
                this.applyTabState();
            }
        }
        else
        {
            this.projectSelected = false;
            this.selected = entry.target;

            if (this.settingsTab)
            {
                this.settingsTab = false;
                this.applyTabState();
            }
        }

        this.preview.setSelected(this.selected instanceof UIComponent component ? component : null);
        this.rebuildInspector();

        int index = this.entries.indexOf(entry);

        if (index >= 0)
        {
            this.suppressTree = true;
            this.tree.setIndex(index);
            this.suppressTree = false;
        }
    }

    private NodeEntry entryFor(Object target)
    {
        for (NodeEntry entry : this.entries)
        {
            if (entry.target == target)
            {
                return entry;
            }
        }

        return null;
    }

    private void selectTarget(Object target)
    {
        if (target == null)
        {
            this.selectEntry(this.entries.isEmpty() ? null : this.entries.get(0));

            return;
        }

        NodeEntry entry = this.entryFor(target);

        if (entry != null)
        {
            this.selectEntry(entry);
        }
    }

    /* ==================== Model operations ==================== */

    private Set<String> collectIds()
    {
        Set<String> ids = new HashSet<String>();

        if (this.data != null)
        {
            this.collectIds(this.data.ui.root, ids);
        }

        return ids;
    }

    private void collectIds(UIComponent component, Set<String> ids)
    {
        if (component.id != null && !component.id.isEmpty())
        {
            ids.add(component.id);
        }

        if (component instanceof UIParentComponent parent)
        {
            for (UIComponent child : parent.getChildComponents())
            {
                this.collectIds(child, ids);
            }
        }
    }

    private String uniqueId(String base)
    {
        return this.uniqueId(base, this.collectIds());
    }

    private String uniqueId(String base, Set<String> ids)
    {
        String clean = base == null || base.isEmpty() ? "component" : base.replaceAll("[^A-Za-z0-9_.-]", "_");
        String candidate = clean;
        int index = 1;

        while (ids.contains(candidate))
        {
            candidate = clean + "_" + index;
            index++;
        }

        ids.add(candidate);

        return candidate;
    }

    private void reassignIds(UIComponent component, Map<String, String> mapping, Set<String> ids)
    {
        String oldId = component.id == null ? "" : component.id;
        String newId = this.uniqueId(oldId.isEmpty() ? UIBuilderCatalog.typeDef(component).id : oldId, ids);

        component.id = newId;

        if (!oldId.isEmpty())
        {
            mapping.put(oldId, newId);
        }

        if (component instanceof UIParentComponent parent)
        {
            for (UIComponent child : parent.getChildComponents())
            {
                this.reassignIds(child, mapping, ids);
            }
        }
    }

    private void copyComponentCallbacks(UIComponent component, Map<String, String> target)
    {
        if (this.data != null && component.id != null && !component.id.isEmpty())
        {
            String callback = this.data.getCallback(component.id);

            if (!callback.isEmpty())
            {
                target.put(component.id, callback);
            }
        }

        if (component instanceof UIParentComponent parent)
        {
            for (UIComponent child : parent.getChildComponents())
            {
                this.copyComponentCallbacks(child, target);
            }
        }
    }

    private void applyMappedCallbacks(UIComponent component, Map<String, String> mapping, Map<String, String> source)
    {
        if (source.isEmpty())
        {
            return;
        }

        for (Map.Entry<String, String> entry : mapping.entrySet())
        {
            String callback = source.get(entry.getKey());

            if (callback != null && !callback.trim().isEmpty())
            {
                if (this.data != null)
                {
                    this.data.setCallback(entry.getValue(), callback);
                }
            }
        }
    }

    private void addComponent(UIComponent component)
    {
        if (this.data == null || component == null)
        {
            return;
        }

        component.id = this.uniqueId(UIBuilderCatalog.typeDef(component).id);

        if (this.projectSelected || this.selectedEntry == null)
        {
            this.data.ui.root.getChildComponents().add(component);
        }
        else if (this.selected instanceof UIParentComponent parent && !(this.selected instanceof UIGraphicsComponent))
        {
            parent.getChildComponents().add(component);
        }
        else if (this.selectedEntry.parent instanceof UIParentComponent parent)
        {
            int index = Math.min(parent.getChildComponents().size(), this.selectedEntry.index + 1);

            parent.getChildComponents().add(index, component);
        }
        else
        {
            this.data.ui.root.getChildComponents().add(component);
        }

        this.afterStructureChange(component);
    }

    private void addGraphic(String kind)
    {
        if (this.data == null)
        {
            return;
        }

        UIGraphicsComponent canvas = null;

        if (this.selected instanceof UIGraphicsComponent graphics)
        {
            canvas = graphics;
        }
        else if (this.selectedEntry != null && this.selectedEntry.parent instanceof UIGraphicsComponent graphics)
        {
            canvas = graphics;
        }

        if (canvas == null)
        {
            UIComponent raw = UIComponentRegistry.create("graphics");

            if (raw instanceof UIGraphicsComponent graphics)
            {
                graphics.id = this.uniqueId("graphics");
                graphics.x.value = 0.5F;
                graphics.x.anchor = 0.5F;
                graphics.y.value = 0.5F;
                graphics.y.anchor = 0.5F;
                graphics.w.offset = 220;
                graphics.h.offset = 130;
                this.data.ui.root.getChildComponents().add(graphics);
                canvas = graphics;
            }
        }

        if (canvas == null)
        {
            return;
        }

        Graphic graphic = createGraphic(kind);

        if (graphic == null)
        {
            return;
        }

        graphic.setOwner(canvas);
        canvas.graphics.add(graphic);
        canvas.markGraphicsChanged();
        this.afterStructureChange(graphic);
    }

    private static Graphic createGraphic(String kind)
    {
        if ("gradient".equals(kind))
        {
            GradientGraphic g = new GradientGraphic();
            g.primary = 0x88ffffff;
            g.secondary = 0x00ffffff;
            g.pixels.set(0, 0, 100, 40);
            return g;
        }
        else if ("shadow".equals(kind))
        {
            ShadowGraphic g = new ShadowGraphic();
            g.primary = 0x88ffffff;
            g.secondary = 0x00ffffff;
            g.offset = 2;
            g.pixels.set(0, 0, 100, 40);
            return g;
        }
        else if ("text".equals(kind))
        {
            TextGraphic g = new TextGraphic();
            g.text = "Text";
            g.primary = 0xffffffff;
            g.pixels.set(0, 0, 100, 20);
            return g;
        }
        else if ("icon".equals(kind))
        {
            IconGraphic g = new IconGraphic();
            g.id = "refresh";
            g.primary = 0xffffffff;
            g.pixels.set(0, 0, 20, 20);
            return g;
        }
        else if ("image".equals(kind))
        {
            ImageGraphic g = new ImageGraphic();
            g.picture = RLUtils.create("minecraft:textures/block/stone.png");
            g.width = 16;
            g.height = 16;
            g.primary = 0xffffffff;
            g.pixels.set(0, 0, 64, 64);
            return g;
        }
        else if ("outline".equals(kind))
        {
            OutlineGraphic g = new OutlineGraphic();
            g.primary = 0xffffffff;
            g.thickness = 1;
            g.pixels.set(0, 0, 100, 40);
            return g;
        }
        else if ("line".equals(kind))
        {
            LineGraphic g = new LineGraphic();
            g.primary = 0xffffffff;
            g.dx = 60;
            g.dy = 20;
            g.thickness = 1;
            g.pixels.set(0, 0, 0, 0);
            return g;
        }
        else if ("ellipse".equals(kind))
        {
            EllipseGraphic g = new EllipseGraphic();
            g.primary = 0xffffffff;
            g.pixels.set(0, 0, 60, 60);
            return g;
        }
        else if ("rounded_rect".equals(kind))
        {
            RoundedRectGraphic g = new RoundedRectGraphic();
            g.primary = 0xffffffff;
            g.radius = 6;
            g.pixels.set(0, 0, 100, 40);
            return g;
        }
        else if ("vignette".equals(kind))
        {
            VignetteGraphic g = new VignetteGraphic();
            g.primary = 0xaa000000;
            g.size = 24;
            g.pixels.set(0, 0, 100, 60);
            return g;
        }
        else if ("rect".equals(kind))
        {
            RectGraphic g = new RectGraphic();
            g.primary = 0x88000000;
            g.pixels.set(0, 0, 100, 40);
            return g;
        }

        return null;
    }

    private void afterStructureChange(Object newSelection)
    {
        this.preview.rebuild();
        this.refreshTree();
        this.selectTarget(newSelection);
    }

    private void onPropertyChanged()
    {
        this.preview.rebuild();
        this.refreshTree();
    }

    private void openAddOverlay()
    {
        if (this.data == null)
        {
            return;
        }

        this.addMap.clear();

        for (UIBuilderCatalog.TypeDef def : UIBuilderCatalog.TYPES)
        {
            this.addMap.put(def.label, def.id);
        }

        this.addMap.put("Graphic: Rect", "graphic:rect");
        this.addMap.put("Graphic: Gradient", "graphic:gradient");
        this.addMap.put("Graphic: Shadow", "graphic:shadow");
        this.addMap.put("Graphic: Text", "graphic:text");
        this.addMap.put("Graphic: Icon", "graphic:icon");
        this.addMap.put("Graphic: Image", "graphic:image");
        this.addMap.put("Graphic: Outline", "graphic:outline");
        this.addMap.put("Graphic: Line", "graphic:line");
        this.addMap.put("Graphic: Ellipse", "graphic:ellipse");
        this.addMap.put("Graphic: Rounded Rect", "graphic:rounded_rect");
        this.addMap.put("Graphic: Vignette", "graphic:vignette");

        GuiStringOverlayPanel panel = new GuiStringOverlayPanel(this.mc, IKey.str("Add component"), false,
            new ArrayList<String>(this.addMap.keySet()), this::onAddPicked);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 0.35F, 0.78F);
    }

    private void onAddPicked(String label)
    {
        Object value = this.addMap.get(label);

        if (value == null)
        {
            return;
        }

        String id = String.valueOf(value);

        if (id.startsWith("graphic:"))
        {
            this.addGraphic(id.substring("graphic:".length()));
            return;
        }

        UIBuilderCatalog.TypeDef def = UIBuilderCatalog.BY_ID.get(id);

        if (def != null)
        {
            this.addComponent(UIBuilderCatalog.create(def));
        }
    }

    private void copySelected()
    {
        if (this.selected instanceof UIComponent component)
        {
            this.clipboardComponent = component.serializeNBT();
            this.clipboardComponent.putString("Type", UIBuilderCatalog.typeId(component));
            this.clipboardGraphic = null;
            this.clipboardCallbacks.clear();
            this.copyComponentCallbacks(component, this.clipboardCallbacks);
        }
        else if (this.selected instanceof Graphic graphic)
        {
            this.clipboardGraphic = Graphic.toNBT(graphic);
            this.clipboardComponent = null;
            this.clipboardCallbacks.clear();
        }
    }

    private void duplicateSelected()
    {
        if (this.data == null)
        {
            return;
        }

        if (this.selected instanceof UIComponent component && this.selectedEntry != null)
        {
            UIComponent copy = UIComponentRegistry.create(UIBuilderCatalog.typeId(component));

            if (copy == null)
            {
                return;
            }

            copy.deserializeNBT(component.serializeNBT());

            Map<String, String> mapping = new HashMap<String, String>();
            Set<String> ids = this.collectIds();

            this.reassignIds(copy, mapping, ids);

            Map<String, String> callbacks = new HashMap<String, String>();
            this.copyComponentCallbacks(component, callbacks);
            this.applyMappedCallbacks(copy, mapping, callbacks);

            if (this.selectedEntry.parent instanceof UIParentComponent parent)
            {
                int index = Math.min(parent.getChildComponents().size(), this.selectedEntry.index + 1);
                parent.getChildComponents().add(index, copy);
                this.afterStructureChange(copy);
            }
        }
        else if (this.selected instanceof Graphic graphic && this.selectedEntry != null && this.selectedEntry.parent instanceof UIGraphicsComponent canvas)
        {
            Graphic copy = Graphic.fromNBT(Graphic.toNBT(graphic));

            if (copy != null)
            {
                copy.setOwner(canvas);
                int index = Math.min(canvas.graphics.size(), this.selectedEntry.index + 1);
                canvas.graphics.add(index, copy);
                canvas.markGraphicsChanged();
                this.afterStructureChange(copy);
            }
        }
    }

    private void pasteClipboard()
    {
        if (this.data == null)
        {
            return;
        }

        if (this.clipboardComponent != null)
        {
            UIComponent copy = UIComponentRegistry.create(this.clipboardComponent.getString("Type"));

            if (copy == null)
            {
                return;
            }

            NbtCompound tag = this.clipboardComponent.copy();
            Map<String, String> mapping = new HashMap<String, String>();

            tag.remove("Type");
            copy.deserializeNBT(tag);
            this.reassignIds(copy, mapping, this.collectIds());
            this.applyMappedCallbacks(copy, mapping, this.clipboardCallbacks);

            if (this.selectedEntry == null || this.projectSelected)
            {
                this.data.ui.root.getChildComponents().add(copy);
            }
            else if (this.selected instanceof UIParentComponent parent && !(this.selected instanceof UIGraphicsComponent))
            {
                parent.getChildComponents().add(copy);
            }
            else if (this.selectedEntry.parent instanceof UIParentComponent parent)
            {
                int index = Math.min(parent.getChildComponents().size(), this.selectedEntry.index + 1);
                parent.getChildComponents().add(index, copy);
            }
            else
            {
                this.data.ui.root.getChildComponents().add(copy);
            }

            this.afterStructureChange(copy);
        }
        else if (this.clipboardGraphic != null)
        {
            UIGraphicsComponent canvas = null;

            if (this.selected instanceof UIGraphicsComponent graphics)
            {
                canvas = graphics;
            }
            else if (this.selectedEntry != null && this.selectedEntry.parent instanceof UIGraphicsComponent graphics)
            {
                canvas = graphics;
            }

            if (canvas == null)
            {
                return;
            }

            Graphic copy = Graphic.fromNBT(this.clipboardGraphic.copy());

            if (copy != null)
            {
                copy.setOwner(canvas);
                int index = canvas.graphics.size();

                if (this.selected instanceof Graphic && this.selectedEntry != null)
                {
                    index = Math.min(canvas.graphics.size(), this.selectedEntry.index + 1);
                }

                canvas.graphics.add(index, copy);
                canvas.markGraphicsChanged();
                this.afterStructureChange(copy);
            }
        }
    }

    private void removeSelected()
    {
        if (this.data == null || this.selectedEntry == null || this.projectSelected)
        {
            return;
        }

        if (this.selected instanceof UIComponent && this.selectedEntry.parent instanceof UIParentComponent parent)
        {
            this.removeIdCallbacks(this.selected);
            parent.getChildComponents().remove(this.selectedEntry.index);
            this.selected = null;
            this.selectedEntry = null;
            this.afterStructureChange(null);
        }
        else if (this.selected instanceof Graphic && this.selectedEntry.parent instanceof UIGraphicsComponent canvas)
        {
            canvas.graphics.remove(this.selectedEntry.index);
            canvas.markGraphicsChanged();
            this.selected = null;
            this.selectedEntry = null;
            this.afterStructureChange(null);
        }
    }

    private void removeIdCallbacks(Object target)
    {
        if (!(target instanceof UIComponent component))
        {
            return;
        }

        if (component.id != null && !component.id.isEmpty())
        {
            this.data.setCallback(component.id, "");
        }

        if (component instanceof UIParentComponent parent)
        {
            for (UIComponent child : parent.getChildComponents())
            {
                this.removeIdCallbacks(child);
            }
        }
    }

    private void moveSelected(int direction)
    {
        if (this.selectedEntry == null || this.projectSelected || this.selected == null)
        {
            return;
        }

        if (this.selected instanceof UIComponent && this.selectedEntry.parent instanceof UIParentComponent parent)
        {
            List<UIComponent> list = parent.getChildComponents();
            int index = this.selectedEntry.index;
            int target = index + direction;

            if (target >= 0 && target < list.size())
            {
                UIComponent component = list.remove(index);
                list.add(target, component);
                this.afterStructureChange(component);
            }
        }
        else if (this.selected instanceof Graphic && this.selectedEntry.parent instanceof UIGraphicsComponent canvas)
        {
            List<Graphic> list = canvas.graphics;
            int index = this.selectedEntry.index;
            int target = index + direction;

            if (target >= 0 && target < list.size())
            {
                Graphic graphic = list.remove(index);
                list.add(target, graphic);
                canvas.markGraphicsChanged();
                this.afterStructureChange(graphic);
            }
        }
    }

    private void showCode()
    {
        if (this.data == null)
        {
            return;
        }

        String code = UIBuilderCodeGenerator.generate(this.data);
        GuiUtils.setClipboardString(code);

        GuiOverlayPanel overlay = new GuiOverlayPanel(this.mc, IKey.str("Generated code"));
        GuiTextEditor editor = new GuiTextEditor(this.mc, null);

        editor.setText(code);
        editor.background().flex().relative(overlay.content).xy(0, 0).w(1F, -110).h(1F);

        GuiButtonElement copy = new GuiButtonElement(this.mc, IKey.str("Copy"), b -> GuiUtils.setClipboardString(editor.getText()));
        copy.flex().relative(overlay.content).x(1F, -104).y(0).wh(104, 20);

        var hint = Elements.label(IKey.str("Code copied to clipboard")).color(0x99a4b2);

        GuiButtonElement save = new GuiButtonElement(this.mc, IKey.str("Save .js"), b -> hint.label = IKey.str(this.saveGeneratedCode(editor.getText())));
        save.flex().relative(overlay.content).x(1F, -104).y(24).wh(104, 20);

        hint.flex().relative(overlay.content).x(1F, -104).y(50).w(104);

        overlay.content.add(editor, copy, save, hint);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.72F, 0.86F);
    }

    private String saveGeneratedCode(String code)
    {
        if (this.data == null)
        {
            return "No layout";
        }

        try
        {
            File base = Mappet.scripts != null ? Mappet.scripts.getFolder() : (Mappet.uis != null ? Mappet.uis.getFolder() : null);

            if (base == null)
            {
                return "Server only";
            }

            File folder = Mappet.scripts != null ? base : new File(base, "ui");
            File file = new File(folder, this.data.getId() + ".js");

            if (file.getParentFile() != null)
            {
                file.getParentFile().mkdirs();
            }

            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))
            {
                writer.write(code);
            }

            return "Saved: " + file.getName();
        }
        catch (Exception e)
        {
            e.printStackTrace();

            return "Save failed";
        }
    }

    private void testOpen()
    {
        if (this.data == null)
        {
            return;
        }

        try
        {
            mchorse.mappet.api.ui.UI runtime = this.data.createRuntimeUI();

            this.mc.setScreen(new GuiUserInterface(this.mc, runtime,
                new GuiUIBuilderPreview.PreviewContext(runtime), true)
            {
                @Override
                protected void closeScreen()
                {
                    super.closeScreen();

                    if (MinecraftClient.getInstance().currentScreen == null)
                    {
                        MinecraftClient.getInstance().setScreen(GuiMappetDashboard.get(MinecraftClient.getInstance()));
                    }
                }
            });
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /* ==================== Inspector ==================== */

    private void rebuildInspector()
    {
        this.inspector.removeAll();

        if (this.settingsTab)
        {
            this.buildProjectInspector();
        }
        else if (this.projectSelected)
        {
            this.inspector.add(Elements.label(IKey.str("Select a component or add a new one.")).color(0xff9aa4b2));
        }
        else if (this.selected instanceof UIComponent component)
        {
            this.buildComponentInspector(component);
        }
        else if (this.selected instanceof Graphic graphic)
        {
            this.buildGraphicInspector(graphic);
        }

        this.inspector.resize();
        this.rightPanel.resize();
    }

    private void addHeader(String text)
    {
        this.inspector.add(Elements.label(IKey.str(text)).color(0xffffffff).marginTop(4));
    }

    private void addColumn(String label, GuiElement control)
    {
        this.inspector.add(Elements.column(this.mc, 2, Elements.label(IKey.str(label)).color(0xff9aa4b2), control));
    }

    private GuiTextElement textControl(String value, int maxLength, Consumer<String> callback)
    {
        GuiTextElement text = new GuiTextElement(this.mc, maxLength, callback);

        text.setText(value == null ? "" : value);

        return text;
    }

    private GuiTrackpadElement numberControl(double value, double min, double max, boolean integer, DoubleConsumer callback)
    {
        GuiTrackpadElement pad = new GuiTrackpadElement(this.mc, v -> callback.accept(v));

        pad.limit(min, max);
        pad.setValue(value);

        if (integer)
        {
            pad.integer();
        }
        else
        {
            pad.increment(0.01);
        }

        return pad;
    }

    private GuiElement colorControl(Integer color, boolean nullable, Consumer<Integer> setter)
    {
        GuiColorElement swatch = new GuiColorElement(this.mc, picked ->
        {
            setter.accept(picked);
            this.onPropertyChanged();
        });

        swatch.picker.editAlpha();
        swatch.picker.setColor(color == null ? 0 : color);
        swatch.tooltip(IKey.str("Click to open color picker"));

        if (!nullable)
        {
            return swatch;
        }

        GuiButtonElement reset = new GuiButtonElement(this.mc, IKey.str("×"), b ->
        {
            setter.accept(null);
            swatch.picker.setColor(0);
            this.onPropertyChanged();
        });

        reset.tooltip(IKey.str("Reset to default"));
        reset.color(0x475569);
        reset.flex().w(20);
        swatch.flex().w(1F, -22);

        return Elements.row(this.mc, 2, swatch, reset);
    }

    private static boolean isIconFieldName(String name)
    {
        if (name == null)
        {
            return false;
        }

        String lower = name.toLowerCase();

        return (lower.equals("icon") || lower.endsWith("icon") || lower.equals("iconon") || lower.equals("iconoff"))
            && !lower.contains("position");
    }

    private void openIconPicker(Consumer<String> callback)
    {
        GuiOverlayPanel overlay = new GuiOverlayPanel(this.mc, IKey.str("Pick icon"));
        final GuiOverlayPanel[] ref = new GuiOverlayPanel[] { overlay };
        GuiScrollElement scroll = new GuiScrollElement(this.mc);

        scroll.flex().relative(overlay.content).wh(1F, 1F).column(2).vertical().stretch().scroll().padding(4);
        scroll.scroll.scrollSpeed *= 2;

        List<String> names = new ArrayList<String>(IconRegistry.icons.keySet());

        Collections.sort(names);

        int perRow = 12;

        for (int i = 0; i < names.size(); i += perRow)
        {
            List<GuiElement> rowButtons = new ArrayList<GuiElement>();

            for (int j = i; j < Math.min(names.size(), i + perRow); j++)
            {
                String name = names.get(j);
                Icon icon = IconRegistry.icons.get(name);

                if (icon == null)
                {
                    continue;
                }

                GuiIconElement button = new GuiIconElement(this.mc, icon, b ->
                {
                    callback.accept(name);
                    ref[0].close();
                });

                button.tooltip(IKey.str(name));
                button.flex().wh(18, 18);
                rowButtons.add(button);
            }

            if (!rowButtons.isEmpty())
            {
                GuiElement row = new GuiElement(this.mc);

                row.flex().row(2).height(18);
                row.add(rowButtons.toArray(new GuiElement[0]));
                scroll.add(row);
            }
        }

        overlay.content.add(scroll);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.45F, 0.8F);
    }

    private static String humanize(String name)
    {
        if (name == null || name.isEmpty())
        {
            return "";
        }

        String spaced = name.replaceAll("([a-z0-9])([A-Z])", "$1 $2").replace('_', ' ');

        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private void buildProjectInspector()
    {
        UIProject project = this.data;

        if (project == null)
        {
            return;
        }

        this.addHeader("Project: " + project.getId());

        GuiTextElement handlerScript = this.textControl(project.handlerScript, 1000, value ->
        {
            project.handlerScript = value.trim();
            this.onPropertyChanged();
        });

        this.addColumn("Handler script", handlerScript);

        GuiTextElement handlerFunction = this.textControl(project.handlerFunction, 1000, value ->
        {
            project.handlerFunction = value.trim().isEmpty() ? "handler" : value.trim();
            this.onPropertyChanged();
        });

        this.addColumn("Handler function", handlerFunction);

        GuiToggleElement background = new GuiToggleElement(this.mc, IKey.str("Background"), project.ui.background, b ->
        {
            project.ui.background = b.isToggled();
            this.onPropertyChanged();
        });

        this.inspector.add(background);

        GuiElement top = this.colorControl(project.ui.backgroundTop, true, color ->
        {
            project.ui.backgroundTop = color;
        });

        this.addColumn("Background top color", top);

        GuiElement bottom = this.colorControl(project.ui.backgroundBottom, true, color ->
        {
            project.ui.backgroundBottom = color;
        });

        this.addColumn("Background bottom color", bottom);

        GuiTextElement image = this.textControl(project.ui.backgroundImage, 1000, value ->
        {
            project.ui.backgroundImage = value.trim();
            this.onPropertyChanged();
        });

        this.addColumn("Background image", image);

        GuiTrackpadElement imageWidth = this.numberControl(project.ui.backgroundImageWidth, 1, 100000, true, value ->
        {
            project.ui.backgroundImageWidth = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn("Image width", imageWidth);

        GuiTrackpadElement imageHeight = this.numberControl(project.ui.backgroundImageHeight, 1, 100000, true, value ->
        {
            project.ui.backgroundImageHeight = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn("Image height", imageHeight);

        GuiToggleElement closable = new GuiToggleElement(this.mc, IKey.str("Closable"), project.ui.closable, b ->
        {
            project.ui.closable = b.isToggled();
            this.onPropertyChanged();
        });

        this.inspector.add(closable);

        GuiToggleElement paused = new GuiToggleElement(this.mc, IKey.str("Paused"), project.ui.paused, b ->
        {
            project.ui.paused = b.isToggled();
            this.onPropertyChanged();
        });

        this.inspector.add(paused);
    }

    private void buildComponentInspector(UIComponent component)
    {
        UIComponent fresh = null;

        try
        {
            fresh = UIComponentRegistry.create(UIBuilderCatalog.typeId(component));
        }
        catch (Exception e)
        {}

        this.addHeader(UIBuilderCatalog.typeDef(component).label + (component.id.isEmpty() ? "" : ": " + component.id));

        /* Common properties */
        final GuiTextElement[] idRef = new GuiTextElement[1];
        GuiTextElement id = this.textControl(component.id, 1000, value ->
        {
            String oldId = component.id == null ? "" : component.id;
            String newId = value.trim();

            if (!newId.matches("[A-Za-z0-9_.-]+") || this.idExists(newId, component))
            {
                if (idRef[0] != null)
                {
                    idRef[0].setText(oldId);
                }

                return;
            }

            if (newId.equals(oldId))
            {
                return;
            }

            component.id = newId;

            if (!oldId.isEmpty())
            {
                if (this.data != null)
                {
                    this.data.renameCallback(oldId, newId);
                }
            }

            this.onPropertyChanged();
        });

        idRef[0] = id;
        this.addColumn("ID", id);

        GuiTextElement tooltip = this.textControl(component.tooltip, 1000, value ->
        {
            component.tooltip = value;
            this.onPropertyChanged();
        });

        this.addColumn("Tooltip", tooltip);

        GuiToggleElement visible = new GuiToggleElement(this.mc, IKey.str("Visible"), component.visible, b ->
        {
            component.visible = b.isToggled();
            this.onPropertyChanged();
        });

        this.inspector.add(visible);

        GuiToggleElement enabled = new GuiToggleElement(this.mc, IKey.str("Enabled"), component.enabled, b ->
        {
            component.enabled = b.isToggled();
            this.onPropertyChanged();
        });

        this.inspector.add(enabled);

        GuiTrackpadElement delay = this.numberControl(component.updateDelay, 0, 100000, true, value ->
        {
            component.updateDelay = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn("Update delay", delay);

        GuiTrackpadElement tooltipDir = this.numberControl(component.tooltipDirection, 0, 3, true, value ->
        {
            component.tooltipDirection = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn("Tooltip direction (0-3)", tooltipDir);

        GuiTrackpadElement marginTop = this.numberControl(component.marginTop, -10000, 10000, true, value -> { component.marginTop = (int) Math.round(value); this.onPropertyChanged(); });
        GuiTrackpadElement marginBottom = this.numberControl(component.marginBottom, -10000, 10000, true, value -> { component.marginBottom = (int) Math.round(value); this.onPropertyChanged(); });
        GuiTrackpadElement marginLeft = this.numberControl(component.marginLeft, -10000, 10000, true, value -> { component.marginLeft = (int) Math.round(value); this.onPropertyChanged(); });
        GuiTrackpadElement marginRight = this.numberControl(component.marginRight, -10000, 10000, true, value -> { component.marginRight = (int) Math.round(value); this.onPropertyChanged(); });

        this.addColumn("Margin top / bottom", Elements.row(this.mc, 2, marginTop, marginBottom));
        this.addColumn("Margin left / right", Elements.row(this.mc, 2, marginLeft, marginRight));

        /* Geometry */
        this.addHeader("Position & Size");

        this.addAxisControls("X", component.x, true);
        this.addAxisControls("Y", component.y, false);
        this.addSizeControls("Width", component.w, true);
        this.addSizeControls("Height", component.h, false);

        GuiTrackpadElement anchorX = this.numberControl(component.x.anchor, -10, 10, false, value -> { component.x.anchor = (float) value; this.onPropertyChanged(); });
        GuiTrackpadElement anchorY = this.numberControl(component.y.anchor, -10, 10, false, value -> { component.y.anchor = (float) value; this.onPropertyChanged(); });

        this.addColumn("Anchor X / Y", Elements.row(this.mc, 2, anchorX, anchorY));

        /* Morph / stack special fields */
        if (component instanceof UIMorphComponent morph)
        {
            GuiTextElement morphField = this.textControl(morph.morph == null ? "" : morph.morph.toString(), 100000, value ->
            {
                String text = value.trim();

                if (text.isEmpty())
                {
                    morph.morph = null;
                }
                else
                {
                    try
                    {
                        morph.morph = StringNbtReader.parse(text);
                    }
                    catch (Exception e)
                    {
                        return;
                    }
                }

                this.onPropertyChanged();
            });

            this.addColumn("Morph (SNBT)", morphField);

            GuiTrackpadElement posX = this.numberControl(morph.pos == null ? 0 : morph.pos.x, -10000, 10000, false, value -> { if (morph.pos == null) morph.pos = new javax.vecmath.Vector3f(); morph.pos.x = (float) value; this.onPropertyChanged(); });
            GuiTrackpadElement posY = this.numberControl(morph.pos == null ? 0 : morph.pos.y, -10000, 10000, false, value -> { if (morph.pos == null) morph.pos = new javax.vecmath.Vector3f(); morph.pos.y = (float) value; this.onPropertyChanged(); });
            GuiTrackpadElement posZ = this.numberControl(morph.pos == null ? 0 : morph.pos.z, -10000, 10000, false, value -> { if (morph.pos == null) morph.pos = new javax.vecmath.Vector3f(); morph.pos.z = (float) value; this.onPropertyChanged(); });

            this.addColumn("Position X / Y / Z", Elements.row(this.mc, 2, posX, posY, posZ));

            GuiTrackpadElement rotX = this.numberControl(morph.rot == null ? 0 : morph.rot.x, -360, 360, false, value -> { if (morph.rot == null) morph.rot = new javax.vecmath.Vector2f(); morph.rot.x = (float) value; this.onPropertyChanged(); });
            GuiTrackpadElement rotY = this.numberControl(morph.rot == null ? 0 : morph.rot.y, -360, 360, false, value -> { if (morph.rot == null) morph.rot = new javax.vecmath.Vector2f(); morph.rot.y = (float) value; this.onPropertyChanged(); });

            this.addColumn("Rotation pitch / yaw", Elements.row(this.mc, 2, rotX, rotY));
        }
        else if (component instanceof UIStackComponent stack)
        {
            GuiTextElement stackField = this.textControl(stack.stack == null || stack.stack.isEmpty() ? "" : stack.stack.writeNbt(new NbtCompound()).toString(), 100000, value ->
            {
                String text = value.trim();

                if (text.isEmpty())
                {
                    stack.stack = ItemStack.EMPTY;
                }
                else
                {
                    try
                    {
                        stack.stack = ItemStack.fromNbt(StringNbtReader.parse(text));
                    }
                    catch (Exception e)
                    {
                        return;
                    }
                }

                this.onPropertyChanged();
            });

            this.addColumn("Item stack (SNBT)", stackField);

            GuiButtonElement pick = new GuiButtonElement(this.mc, IKey.str("Pick item..."), b ->
            {
                MappetItemPicker.open(this.mc, stack.stack, picked ->
                {
                    stack.stack = picked == null ? ItemStack.EMPTY : picked.copy();
                    this.onPropertyChanged();
                    this.rebuildInspector();
                });
            });

            this.inspector.add(pick);
        }

        /* Reflected component fields */
        this.addHeader("Component");

        for (Field field : UIBuilderCatalog.editableFields(component))
        {
            this.addFieldControl(component, fresh, field, field.getName());
        }

        /* Callback code */
        this.addHeader("Callback");

        String callback = this.data == null || component.id.isEmpty() ? "" : this.data.getCallback(component.id);
        GuiTextEditor callbackEditor = new GuiTextEditor(this.mc, text ->
        {
            if (this.data != null && !component.id.isEmpty())
            {
                this.data.setCallback(component.id, text);
            }
        });

        callbackEditor.setText(callback);
        callbackEditor.background().flex().h(84);
        this.addColumn("JS callback code", callbackEditor);
    }

    private void addAxisControls(String axis, mchorse.mappet.api.ui.utils.UIUnit unit, boolean horizontal)
    {
        GuiTrackpadElement relative = this.numberControl(unit.value, -1000, 1000, false, value ->
        {
            unit.value = (float) value;
            this.onPropertyChanged();
        });

        GuiTrackpadElement offset = this.numberControl(unit.offset, -100000, 100000, true, value ->
        {
            unit.offset = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn(axis + " relative / pixels", Elements.row(this.mc, 2, relative, offset));
    }

    private void addSizeControls(String name, mchorse.mappet.api.ui.utils.UIUnit unit, boolean horizontal)
    {
        GuiTrackpadElement relative = this.numberControl(unit.value, -1000, 1000, false, value ->
        {
            unit.value = (float) value;
            this.onPropertyChanged();
        });

        GuiTrackpadElement offset = this.numberControl(unit.offset, -100000, 100000, true, value ->
        {
            unit.offset = (int) Math.round(value);
            this.onPropertyChanged();
        });

        this.addColumn(name + " relative / pixels", Elements.row(this.mc, 2, relative, offset));
    }

    private boolean idExists(String id, UIComponent ignore)
    {
        return this.idExists(this.data.ui.root, id, ignore);
    }

    private boolean idExists(UIComponent root, String id, UIComponent ignore)
    {
        if (root != ignore && id.equals(root.id))
        {
            return true;
        }

        if (root instanceof UIParentComponent parent)
        {
            for (UIComponent child : parent.getChildComponents())
            {
                if (this.idExists(child, id, ignore))
                {
                    return true;
                }
            }
        }

        return false;
    }

    private void addFieldControl(UIComponent component, UIComponent fresh, Field field, String label)
    {
        Class<?> type = field.getType();
        Object value = UIBuilderCatalog.getFieldValue(field, component);
        String caption = humanize(label);

        if (type == boolean.class || type == Boolean.class)
        {
            GuiToggleElement toggle = new GuiToggleElement(this.mc, IKey.str(caption), Boolean.TRUE.equals(value), b ->
            {
                UIBuilderCatalog.setFieldValue(field, component, b.isToggled());
                this.onPropertyChanged();
            });

            this.inspector.add(toggle);
        }
        else if (type.isEnum())
        {
            if (value == null)
            {
                return;
            }

            final Object[] constants = type.getEnumConstants();
            GuiCirculateElement cycle = new GuiCirculateElement(this.mc, c ->
            {
                Object picked = constants[Math.max(0, Math.min(constants.length - 1, c.getValue()))];

                UIBuilderCatalog.setFieldValue(field, component, picked);
                this.onPropertyChanged();
            });

            for (Object constant : constants)
            {
                cycle.addLabel(IKey.str(String.valueOf(constant)));
            }

            cycle.setValue(((Enum<?>) value).ordinal());
            this.addColumn(caption, cycle);
        }
        else if (UIBuilderCatalog.isColorField(field))
        {
            Integer color = value == null ? null : ((Number) value).intValue();
            GuiElement control = this.colorControl(color, type == Integer.class, picked ->
            {
                UIBuilderCatalog.setFieldValue(field, component, picked);
            });

            this.addColumn(caption, control);
        }
        else if (type == String.class)
        {
            GuiTextElement control = this.textControl(value == null ? "" : String.valueOf(value), 100000, input ->
            {
                UIBuilderCatalog.setFieldValue(field, component, input);
                this.onPropertyChanged();
            });

            if (isIconFieldName(label))
            {
                GuiIconElement pick = new GuiIconElement(this.mc, Icons.MORE, b -> this.openIconPicker(picked ->
                {
                    UIBuilderCatalog.setFieldValue(field, component, picked);
                    control.setText(picked);
                    this.onPropertyChanged();
                }));

                pick.tooltip(IKey.str("Pick icon..."));
                pick.flex().w(18);
                control.flex().w(1F, -20);
                this.addColumn(caption, Elements.row(this.mc, 2, control, pick));
            }
            else
            {
                this.addColumn(caption, control);
            }
        }
        else if (type == int.class || type == Integer.class)
        {
            if (type == Integer.class)
            {
                GuiTextElement control = this.textControl(value == null ? "" : String.valueOf(value), 20, input ->
                {
                    String trimmed = input.trim();

                    if (trimmed.isEmpty())
                    {
                        UIBuilderCatalog.setFieldValue(field, component, null);
                        this.onPropertyChanged();
                        return;
                    }

                    try
                    {
                        UIBuilderCatalog.setFieldValue(field, component, Integer.parseInt(trimmed));
                        this.onPropertyChanged();
                    }
                    catch (NumberFormatException e)
                    {}
                });

                this.addColumn(caption, control);
            }
            else
            {
                GuiTrackpadElement control = this.numberControl(((Number) value).doubleValue(), -100000000, 100000000, true, input ->
                {
                    UIBuilderCatalog.setFieldValue(field, component, (int) Math.round(input));
                    this.onPropertyChanged();
                });

                this.addColumn(caption, control);
            }
        }
        else if (type == double.class || type == Double.class || type == float.class || type == Float.class)
        {
            double initial = value == null ? 0 : ((Number) value).doubleValue();
            GuiTrackpadElement control = this.numberControl(initial, -100000000, 100000000, false, input ->
            {
                if (type == float.class || type == Float.class)
                {
                    UIBuilderCatalog.setFieldValue(field, component, (float) input);
                }
                else
                {
                    UIBuilderCatalog.setFieldValue(field, component, input);
                }

                this.onPropertyChanged();
            });

            this.addColumn(caption, control);
        }
        else if (type == List.class && this.isNestedStringListField(field))
        {
            List<?> list = value instanceof List<?> ? (List<?>) value : new ArrayList<Object>();
            StringBuilder sb = new StringBuilder();

            for (Object row : list)
            {
                if (!(row instanceof List<?> cells))
                {
                    continue;
                }

                if (sb.length() > 0)
                {
                    sb.append('\n');
                }

                for (int i = 0; i < cells.size(); i++)
                {
                    if (i > 0)
                    {
                        sb.append(" | ");
                    }

                    sb.append(String.valueOf(cells.get(i)));
                }
            }

            GuiTextEditor rowsEditor = new GuiTextEditor(this.mc, input ->
            {
                List<List<String>> rows = new ArrayList<List<String>>();

                for (String line : input.split("\\r?\\n"))
                {
                    if (line.trim().isEmpty())
                    {
                        continue;
                    }

                    List<String> cells = new ArrayList<String>();
                    String[] parts = line.split("\\|", -1);

                    for (String part : parts)
                    {
                        cells.add(part.trim());
                    }

                    rows.add(cells);
                }

                UIBuilderCatalog.setFieldValue(field, component, rows);
                this.onPropertyChanged();
            });

            rowsEditor.setText(sb.toString());
            rowsEditor.background().flex().h(96);
            this.addColumn(caption + " (lines, cells with |)", rowsEditor);
        }
        else if (type == List.class)
        {
            Class<?> itemType = UIBuilderCatalog.listItemType(field);
            List<?> list = value instanceof List<?> ? (List<?>) value : new ArrayList<Object>();
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < list.size(); i++)
            {
                if (i > 0)
                {
                    sb.append(", ");
                }

                sb.append(String.valueOf(list.get(i)));
            }

            GuiTextElement control = this.textControl(sb.toString(), 100000, input ->
            {
                List<Object> replacement = new ArrayList<Object>();
                String[] parts = input.split(",");

                for (String part : parts)
                {
                    String trimmed = part.trim();

                    if (trimmed.isEmpty())
                    {
                        continue;
                    }

                    if (itemType == String.class)
                    {
                        replacement.add(trimmed);
                    }
                    else
                    {
                        try
                        {
                            double number = Double.parseDouble(trimmed);

                            if (itemType == Integer.class)
                            {
                                replacement.add((int) Math.round(number));
                            }
                            else if (itemType == Float.class)
                            {
                                replacement.add((float) number);
                            }
                            else
                            {
                                replacement.add(number);
                            }
                        }
                        catch (NumberFormatException e)
                        {
                            return;
                        }
                    }
                }

                UIBuilderCatalog.setFieldValue(field, component, replacement);
                this.onPropertyChanged();
            });

            control.tooltip(IKey.str("Comma-separated values"));
            this.addColumn(caption, control);
        }
    }

    private boolean isNestedStringListField(Field field)
    {
        Type generic = field.getGenericType();

        if (!(generic instanceof ParameterizedType outer))
        {
            return false;
        }

        Type[] args = outer.getActualTypeArguments();

        if (args.length == 0 || !(args[0] instanceof ParameterizedType inner))
        {
            return false;
        }

        if (inner.getRawType() != List.class)
        {
            return false;
        }

        Type[] innerArgs = inner.getActualTypeArguments();

        return innerArgs.length > 0 && innerArgs[0] == String.class;
    }

    private void buildGraphicInspector(Graphic graphic)
    {
        this.addHeader(graphicName(graphic));

        this.addHeader("Graphic geometry");

        GuiTrackpadElement px = this.numberControl(graphic.pixels.x, -100000, 100000, true, value -> { graphic.pixels.x = (int) Math.round(value); this.graphicChanged(graphic); });
        GuiTrackpadElement py = this.numberControl(graphic.pixels.y, -100000, 100000, true, value -> { graphic.pixels.y = (int) Math.round(value); this.graphicChanged(graphic); });
        GuiTrackpadElement pw = this.numberControl(graphic.pixels.w, -100000, 100000, true, value -> { graphic.pixels.w = (int) Math.round(value); this.graphicChanged(graphic); });
        GuiTrackpadElement ph = this.numberControl(graphic.pixels.h, -100000, 100000, true, value -> { graphic.pixels.h = (int) Math.round(value); this.graphicChanged(graphic); });

        this.addColumn("Pixels X / Y / W / H", Elements.row(this.mc, 2, px, py, pw, ph));

        GuiTrackpadElement rx = this.numberControl(graphic.relativeX, -1000, 1000, false, value -> { graphic.relativeX = (float) value; this.graphicChanged(graphic); });
        GuiTrackpadElement ry = this.numberControl(graphic.relativeY, -1000, 1000, false, value -> { graphic.relativeY = (float) value; this.graphicChanged(graphic); });
        GuiTrackpadElement rw = this.numberControl(graphic.relativeW, -1000, 1000, false, value -> { graphic.relativeW = (float) value; this.graphicChanged(graphic); });
        GuiTrackpadElement rh = this.numberControl(graphic.relativeH, -1000, 1000, false, value -> { graphic.relativeH = (float) value; this.graphicChanged(graphic); });

        this.addColumn("Relative X / Y / W / H", Elements.row(this.mc, 2, rx, ry, rw, rh));

        GuiTrackpadElement ax = this.numberControl(graphic.anchorX, -10, 10, false, value -> { graphic.anchorX = (float) value; this.graphicChanged(graphic); });
        GuiTrackpadElement ay = this.numberControl(graphic.anchorY, -10, 10, false, value -> { graphic.anchorY = (float) value; this.graphicChanged(graphic); });

        this.addColumn("Anchor X / Y", Elements.row(this.mc, 2, ax, ay));

        GuiElement primary = this.colorControl(graphic.primary, false, color ->
        {
            if (color != null)
            {
                graphic.primary = color;
            }
        });

        this.addColumn("Primary color", primary);

        GuiToggleElement hover = new GuiToggleElement(this.mc, IKey.str("Hover only"), graphic.hover, b ->
        {
            graphic.hover = b.isToggled();
            this.graphicChanged(graphic);
        });

        this.inspector.add(hover);

        this.addHeader("Graphic properties");

        Class<?> cls = graphic.getClass();

        while (cls != null && cls != Graphic.class && cls != Object.class)
        {
            for (Field field : cls.getDeclaredFields())
            {
                int mod = field.getModifiers();

                if (Modifier.isStatic(mod) || Modifier.isFinal(mod) || Modifier.isTransient(mod) || field.isSynthetic() || !Modifier.isPublic(mod))
                {
                    continue;
                }

                if (this.addGraphicFieldControl(graphic, field, field.getName(), false))
                {
                    /* Added */
                }
            }

            cls = cls.getSuperclass();
        }
    }

    private boolean addGraphicFieldControl(Object owner, Field field, String label, boolean baseField)
    {
        Class<?> type = field.getType();
        Object value = UIBuilderCatalog.getFieldValue(field, owner);
        String caption = humanize(label);

        if (type == boolean.class || type == Boolean.class)
        {
            GuiToggleElement toggle = new GuiToggleElement(this.mc, IKey.str(caption), Boolean.TRUE.equals(value), b ->
            {
                UIBuilderCatalog.setFieldValue(field, owner, b.isToggled());
                this.graphicChanged(owner);
            });

            this.inspector.add(toggle);

            return true;
        }
        else if (type == int.class || type == Integer.class)
        {
            if (UIBuilderCatalog.isColorName(label))
            {
                Integer color = value == null ? null : ((Number) value).intValue();
                GuiElement control = this.colorControl(color, type == Integer.class, picked ->
                {
                    UIBuilderCatalog.setFieldValue(field, owner, picked);
                });

                this.addColumn(caption, control);

                return true;
            }

            double initial = value == null ? 0 : ((Number) value).doubleValue();
            GuiTrackpadElement control = this.numberControl(initial, -1000000, 1000000, true, input ->
            {
                UIBuilderCatalog.setFieldValue(field, owner, (int) Math.round(input));
                this.graphicChanged(owner);
            });

            this.addColumn(caption, control);

            return true;
        }
        else if (type == float.class || type == Float.class || type == double.class || type == Double.class)
        {
            double initial = value == null ? 0 : ((Number) value).doubleValue();
            GuiTrackpadElement control = this.numberControl(initial, -1000000, 1000000, false, input ->
            {
                if (type == float.class || type == Float.class)
                {
                    UIBuilderCatalog.setFieldValue(field, owner, (float) input);
                }
                else
                {
                    UIBuilderCatalog.setFieldValue(field, owner, input);
                }

                this.graphicChanged(owner);
            });

            this.addColumn(caption, control);

            return true;
        }
        else if (type == String.class)
        {
            GuiTextElement control = this.textControl(value == null ? "" : String.valueOf(value), 100000, input ->
            {
                UIBuilderCatalog.setFieldValue(field, owner, input);
                this.graphicChanged(owner);
            });

            if ((owner instanceof IconGraphic && "id".equals(label)) || isIconFieldName(label))
            {
                GuiIconElement pick = new GuiIconElement(this.mc, Icons.MORE, b -> this.openIconPicker(picked ->
                {
                    UIBuilderCatalog.setFieldValue(field, owner, picked);
                    control.setText(picked);
                    this.graphicChanged(owner);
                }));

                pick.tooltip(IKey.str("Pick icon..."));
                pick.flex().w(18);
                control.flex().w(1F, -20);
                this.addColumn(caption, Elements.row(this.mc, 2, control, pick));
            }
            else
            {
                this.addColumn(caption, control);
            }

            return true;
        }
        else if (type == ResourceLocation.class)
        {
            GuiTextElement control = this.textControl(value == null ? "" : value.toString(), 1000, input ->
            {
                String text = input.trim();

                UIBuilderCatalog.setFieldValue(field, owner, text.isEmpty() ? null : RLUtils.create(text));
                this.graphicChanged(owner);
            });

            this.addColumn(caption + " (texture id)", control);

            return true;
        }

        return false;
    }

    private void graphicChanged(Object owner)
    {
        if (owner instanceof Graphic)
        {
            this.preview.rebuild();
            this.refreshTree();
        }
    }
}
