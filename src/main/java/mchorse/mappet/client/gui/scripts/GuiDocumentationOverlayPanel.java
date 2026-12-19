package mchorse.mappet.client.gui.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocClass;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocDelegate;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocEntry;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocList;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocMethod;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocMerger;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocPackage;
import mchorse.mappet.client.gui.scripts.utils.documentation.Docs;
import mchorse.mappet.client.gui.utils.GuiHoverEffects;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlayPanel;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiSearchListElement;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GuiDocumentationOverlayPanel extends GuiOverlayPanel
{
    private static final Map<Boolean, Docs> DOCS = new HashMap<>();
    private static final Map<Boolean, DocEntry> TOPS = new HashMap<>();
    private static final Map<Boolean, String> LAST_PAGE = new HashMap<>();
    private static final Map<Boolean, Integer> LAST_SCROLL = new HashMap<>();
    private static final Map<Boolean, Boolean> LAST_VOICECHAT_VISIBILITY = new HashMap<>();

    private final boolean client;
    private DocEntry entry;
    private DocEntry current;

    public GuiDocEntrySearchList list;
    public GuiScrollElement documentation;
    public GuiIconElement javadocs;

    public static List<DocClass> search(String text)
    {
        return search(text, false);
    }

    public static List<DocClass> search(String text, boolean client)
    {
        List<DocClass> list = new ArrayList<DocClass>();

        for (DocClass docClass : getDocs(client).classes)
        {
            if (docClass.getMethod(text) != null)
            {
                list.add(docClass);
            }
        }

        return list;
    }

    public static Docs getDocs()
    {
        return getDocs(false);
    }

    public static Docs getDocs(boolean client)
    {
        parseDocs(client);

        return DOCS.get(client);
    }

    private static void parseDocs(boolean client)
    {
        /* Update the docs data only if it's in dev environment */
        final boolean dev = FabricLoader.getInstance().isDevelopmentEnvironment();
        Docs docs = DOCS.get(client);
        boolean voicechatVisible = client ? VoicechatCompat.isClientApiVisible() : VoicechatCompat.isServerApiVisible();
        Boolean lastVisibility = LAST_VOICECHAT_VISIBILITY.get(client);

        if (dev || docs == null || lastVisibility == null || lastVisibility != voicechatVisible)
        {
            LAST_VOICECHAT_VISIBILITY.put(client, voicechatVisible);
            docs = DocMerger.getMergedDocs(client ? "/assets/mappet/docs_client.json" : "/assets/mappet/docs_server.json", client);

            if (client)
            {
                if (docs == null)
                {
                    docs = new Docs();
                }

                /* Schematics stay server-only; states are client-local. */
                docs.remove("IMappetSchematic");
                stripInternalDocumentation(docs);
                stripVoicechatDocumentation(docs, true);

                DocList top = new DocList();
                DocList scripting = new DocList();
                DocList ui = new DocList();
                DocPackage scriptingPackage = docs.getPackage("mchorse.mappet.api.scripts.client.user");
                DocPackage uiPackage = docs.getPackage("mchorse.mappet.api.ui.components");

                top.name = "";
                top.doc = "";

                scripting.name = "Scripting API";
                scripting.doc = scriptingPackage == null ? "" : scriptingPackage.doc;
                scripting.parent = top;

                ui.name = "UI API";
                ui.doc = uiPackage == null ? "" : uiPackage.doc;
                ui.parent = top;

                for (DocClass docClass : docs.classes)
                {
                    docClass.setup();

                    if (docClass.name.contains("ui.components") || docClass.name.endsWith("Graphic") ||
                        docClass.name.endsWith("IMappetUIBuilder") || docClass.name.endsWith("IMappetUIContext"))
                    {
                        docClass.source = "Mappet";
                        docClass.parent = ui;
                        ui.entries.add(docClass);
                    }
                    else
                    {
                        docClass.source = "Mappet Client";
                        docClass.parent = scripting;
                        scripting.entries.add(docClass);
                    }
                }

                top.entries.add(scripting);
                top.entries.add(ui);

                DOCS.put(true, docs);
                TOPS.put(true, top);

                return;
            }

            /* Documentation is an editor aid. A missing or malformed asset
               must never make the script editor unusable. */
            if (docs == null)
            {
                docs = new Docs();
                DOCS.put(false, docs);
                TOPS.put(false, new DocList());

                return;
            }

            stripInternalDocumentation(docs);
            stripVoicechatDocumentation(docs, false);
            Map<String, DocList> docLists = new HashMap<>();
            DocList topPackage = new DocList();
            DocList scripting = new DocList();
            DocList entities = new DocList();
            DocList nbt = new DocList();
            DocList items = new DocList();
            DocList blocks = new DocList();
            DocList ui = new DocList();
            docLists.put("topPackage", topPackage);
            docLists.put("scripting", scripting);
            docLists.put("entities", entities);
            docLists.put("nbt", nbt);
            docLists.put("items", items);
            docLists.put("blocks", blocks);
            docLists.put("ui", ui);
            mixinsHook();
            /* Place for mixins */

            topPackage.doc = docs.getPackage("mchorse.mappet.api.scripts.user.mappet").doc;
            scripting.name = "Scripting API";
            scripting.doc = docs.getPackage("mchorse.mappet.api.scripts.user").doc;
            scripting.parent = topPackage;

            ui.name = "UI API";
            ui.doc = docs.getPackage("mchorse.mappet.api.ui.components").doc;
            ui.parent = topPackage;

            boolean useNewStructure = Mappet.scriptDocsNewStructure.get();

            List<DocPackage> extraPackages = docs.packages.stream()
                    .filter(docPackage -> docPackage.name.startsWith("extra"))
                    .collect(Collectors.toList());

            List<DocList> extraDocLists = new ArrayList<>();

            for (DocPackage docPackage : extraPackages)
            {
                String firstPackage = docPackage.name.substring(0, docPackage.name.indexOf("."));
                DocList extra = new DocList();
                extra.name = docPackage.name.substring(docPackage.name.lastIndexOf(".") + 1);
                extra.doc = docPackage.doc;
                extra.parent = firstPackage.equals("extraScripting") ? scripting : firstPackage.equals("extraUI") ? ui : topPackage;
                extra.source = docPackage.source;
                ((DocList)extra.parent).entries.add(extra);
                extraDocLists.add(extra);
            }

            if (useNewStructure)
            {
                entities.name = "/ Entities";
                entities.doc = docs.getPackage("mchorse.mappet.api.scripts.user.entities").doc;
                entities.parent = scripting;
                scripting.entries.add(entities);

                nbt.name = "/ NBT";
                nbt.doc = docs.getPackage("mchorse.mappet.api.scripts.user.nbt").doc;
                nbt.parent = scripting;
                scripting.entries.add(nbt);

                items.name = "/ Items";
                items.doc = docs.getPackage("mchorse.mappet.api.scripts.user.items").doc;
                items.parent = scripting;
                scripting.entries.add(items);

                blocks.name = "/ Blocks";
                blocks.doc = docs.getPackage("mchorse.mappet.api.scripts.user.blocks").doc;
                blocks.parent = scripting;
                scripting.entries.add(blocks);
            }

            for (DocClass docClass : docs.classes)
            {
                docClass.setup();
                if (docClass.name.startsWith("extra"))
                {
                    String packages = docClass.name.substring(docClass.name.indexOf(".") + 1, docClass.name.lastIndexOf("."));
                    try
                    {
                        List<DocList> lists = extraDocLists.stream()
                                .filter(docList -> docList.name.equals(packages))
                                .collect(Collectors.toList());

                        DocList list = lists.get(0);
                        if (list != null)
                        {
                            list.entries.add(docClass);
                            docClass.parent = list;
                        }
                    }
                    catch (Exception e)
                    {
                        mchorse.mappet.Mappet.LOGGER.warn("Could not group extra documentation class {}", docClass.name, e);
                    }
                }
                else if (docClass.name.contains("ui.components") || docClass.name.endsWith("Graphic"))
                {
                    ui.entries.add(docClass);
                    docClass.parent = ui;
                }
                else if (useNewStructure)
                {
                    List<Callable<Boolean>> functions = new ArrayList<>();
                    boolean added = false;
                    functions.add(() -> addWithNewStructure(input -> input.name.contains("entities"), docClass, docLists.get("entities")));
                    functions.add(() -> addWithNewStructure(input -> input.name.contains("nbt"), docClass, docLists.get("nbt")));
                    functions.add(() -> addWithNewStructure(input -> input.name.contains("items"), docClass, docLists.get("items")));
                    functions.add(() -> addWithNewStructure(input -> input.name.contains("blocks"), docClass, docLists.get("blocks")));
                    mixinsHook();
                    /* Place for mixins */
                    functions.add(() -> addWithNewStructure(input -> !input.name.endsWith("Graphic"), docClass, docLists.get("scripting")));

                    for (Callable<Boolean> function : functions)
                    {
                        if (added) break;
                        try
                        {
                            added = function.call();
                        }
                        catch (Exception e)
                        {
                            throw new RuntimeException(e);
                        }
                    }
                }
                else if (!docClass.name.endsWith("Graphic"))
                {
                    scripting.entries.add(docClass);
                    docClass.parent = scripting;
                }
            }

            topPackage.entries.add(scripting);
            topPackage.entries.add(ui);

            DOCS.put(false, docs);
            TOPS.put(false, topPackage);
        }
    }

    private static void stripInternalDocumentation(Docs docs)
    {
        docs.classes.removeIf(docClass -> docClass.name.startsWith("mchorse.mappet.client.gui.utils.graphics."));
        docs.packages.removeIf(docPackage -> docPackage.name.startsWith("mchorse.mappet.client.gui.utils.graphics"));

        docs.copyMethods("UILabelBaseComponent", "UIButtonComponent", "UILabelComponent", "UITextComponent", "UITextareaComponent", "UITextboxComponent", "UIToggleComponent");
        docs.remove("UIParentComponent");
        docs.remove("UILabelBaseComponent");
    }

    private static void stripVoicechatDocumentation(Docs docs, boolean client)
    {
        if (client)
        {
            if (VoicechatCompat.isClientApiVisible())
            {
                return;
            }

            docs.remove("IScriptClientVoiceChat");
            docs.remove("IScriptClientVoiceChatGroup");
            docs.removeMethod("IScriptClient", "getVoiceChat");
            docs.removeMethod("IScriptPlayer", "getVoiceChat");
            docs.packages.removeIf(docPackage -> docPackage.name.equals("mchorse.mappet.api.scripts.client.user.voicechat"));

            return;
        }

        if (VoicechatCompat.isServerApiVisible())
        {
            return;
        }

        docs.remove("IScriptVoiceChat");
        docs.remove("IScriptVoiceChatPlayer");
        docs.remove("IScriptVoiceChatGroup");
        docs.removeMethod("IScriptServer", "getVoiceChat");
        docs.removeMethod("IScriptPlayer", "getVoiceChat");
        docs.packages.removeIf(docPackage -> docPackage.name.equals("mchorse.mappet.api.scripts.user.voicechat"));
    }

    public static void mixinsHook()
    {}

    public static boolean addWithNewStructure(Function<DocClass, Boolean> predicate, DocClass docClass, DocList list)
    {
        if (!predicate.apply(docClass)) return false;

        list.entries.add(docClass);
        docClass.parent = list;
        return true;
    }

    public GuiDocumentationOverlayPanel(MinecraftClient mc)
    {
        this(mc, null, false);
    }

    public GuiDocumentationOverlayPanel(MinecraftClient mc, boolean client)
    {
        this(mc, null, client);
    }

    public GuiDocumentationOverlayPanel(MinecraftClient mc, DocEntry entry)
    {
        this(mc, entry, false);
    }

    public GuiDocumentationOverlayPanel(MinecraftClient mc, DocEntry entry, boolean client)
    {
        super(mc, IKey.lang("mappet.gui.scripts.documentation.title"));

        this.client = client;
        this.list = new GuiDocEntrySearchList(mc, (l) -> this.pick(l.get(0)));
        this.list.label(IKey.lang("mappet.gui.search"));
        this.documentation = new GuiScrollElement(mc);

        this.list.flex().relative(this.content).w(240).h(1F);
        this.documentation.flex().relative(this.content).x(240).w(1F, -240).h(1F).column(4).vertical().stretch().scroll().padding(10);

        this.content.add(this.list, this.documentation);
        this.javadocs = new GuiIconElement(mc, Icons.SERVER, (b) -> this.openJavadocs());
        this.javadocs.tooltip(IKey.lang("mappet.gui.scripts.documentation.javadocs")).flex().wh(16, 16);

        this.icons.flex().row(0).reverse().resize().width(32).height(16);
        this.icons.addAfter(this.close, this.javadocs);
        this.setupDocs(entry);
    }

    private void pick(DocEntry entryIn)
    {
        boolean isMethod = entryIn instanceof DocMethod;

        entryIn = entryIn.getEntry();
        List<DocEntry> entries = entryIn.getEntries();
        boolean wasSame = this.list.list.getList().size() >= 2 && this.list.list.getList().get(1).parent == entryIn.parent;

        /* If the list isn't the same or if the current item got double-clicked
         * to enter into the section */
        if (this.entry == entryIn || !wasSame)
        {
            this.list.list.clear();

            if (entryIn.parent != null)
            {
                this.list.list.add(new DocDelegate(entryIn.parent));
            }

            this.list.list.add(entries);
            this.list.list.sort();

            if (isMethod)
            {
                this.list.list.setCurrentScroll(entryIn);
            }
        }

        this.fill(entryIn);
    }

    private void fill(DocEntry entryIn)
    {
        this.current = entryIn;

        if (!(entryIn instanceof DocMethod))
        {
            this.entry = entryIn;
        }

        this.documentation.scroll.scrollTo(0);
        this.documentation.removeAll();
        entryIn.fillIn(this.mc, this.documentation);

        this.resize();
    }

    private void setupDocs(DocEntry in)
    {
        parseDocs(this.client);

        DocEntry top = TOPS.get(this.client);
        boolean restore = in == null;

        if (in != null)
        {
            this.entry = in;
        }
        else
        {
            String last = LAST_PAGE.get(this.client);
            DocEntry saved = last == null ? null : findEntry(top, last);

            this.entry = saved == null ? top : saved;
        }

        this.pick(this.entry);

        if (restore)
        {
            this.documentation.resize();
            this.documentation.scroll.scrollTo(LAST_SCROLL.getOrDefault(this.client, 0));
        }
    }

    private static DocEntry findEntry(DocEntry root, String key)
    {
        if (root == null || root instanceof DocMethod)
        {
            return null;
        }

        int hash = key.indexOf('#');

        if (hash >= 0)
        {
            DocEntry parent = findEntry(root, key.substring(0, hash));

            if (parent instanceof DocClass)
            {
                String method = key.substring(hash + 1);

                for (DocMethod candidate : ((DocClass) parent).methods)
                {
                    if (candidate.name.equals(method))
                    {
                        return candidate;
                    }
                }
            }

            return parent;
        }

        if (key.equals(root.name))
        {
            return root;
        }

        for (DocEntry child : root.getEntries())
        {
            DocEntry found = findEntry(child, key);

            if (found != null)
            {
                return found;
            }
        }

        return null;
    }

    @Override
    public void onClose()
    {
        DocEntry page = this.current != null ? this.current : this.entry;

        if (page instanceof DocMethod)
        {
            DocMethod method = (DocMethod) page;

            if (method.parent != null)
            {
                LAST_PAGE.put(this.client, method.parent.name + "#" + method.name);
            }
        }
        else if (page != null)
        {
            LAST_PAGE.put(this.client, page.name);
        }

        LAST_SCROLL.put(this.client, this.documentation.scroll.scroll);

        super.onClose();
    }

    private void openJavadocs()
    {
        GuiUtils.openWebLink(I18n.translate("mappet.gui.scripts.documentation.javadocs_url"));
    }

    public static class GuiDocEntrySearchList extends GuiSearchListElement<DocEntry>
    {

        public GuiDocEntrySearchList(MinecraftClient mc, Consumer<List<DocEntry>> callback)
        {
            super(mc, callback);
        }

        @Override
        protected GuiListElement<DocEntry> createList(MinecraftClient minecraft, Consumer<List<DocEntry>> consumer)
        {
            return new GuiDocEntryList(minecraft, consumer);
        }
    }

    public static class GuiDocEntryList extends GuiListElement<DocEntry>
    {
        public GuiDocEntryList(MinecraftClient mc, Consumer<List<DocEntry>> callback)
        {
            super(mc, callback);

            this.scroll.scrollItemSize = 16;
            this.scroll.scrollSpeed *= 2;
        }

        @Override
        protected void drawElementPart(DocEntry element, int i, int x, int y, boolean hover, boolean selected)
        {
            if (hover)
            {
                GuiHoverEffects.drawRow(x, y, this.scroll.w, this.scroll.scrollItemSize);
            }

            super.drawElementPart(element, i, x, y, hover, selected);
        }

        @Override
        protected boolean sortElements()
        {
            this.list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));

            return true;
        }

        @Override
        protected String elementToString(DocEntry element)
        {
            return element.getName();
        }
    }
}
