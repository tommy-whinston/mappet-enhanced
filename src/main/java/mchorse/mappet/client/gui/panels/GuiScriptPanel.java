package mchorse.mappet.client.gui.panels;

import mchorse.aperture.utils.APIcons;
import mchorse.blockbuster.utils.mclib.BBIcons;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptImportResolver;
import mchorse.mappet.api.scripts.ScriptRange;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.scripts.GuiDocumentationOverlayPanel;
import mchorse.mappet.client.gui.scripts.GuiRepl;
import mchorse.mappet.client.gui.scripts.GuiScriptTabs;
import mchorse.mappet.client.gui.scripts.GuiTextEditor;
import mchorse.mappet.client.gui.scripts.highlights.Highlighters;
import mchorse.mappet.client.gui.scripts.utils.GuiItemStackOverlayPanel;
import mchorse.mappet.client.gui.scripts.utils.GuiMorphOverlayPanel;
import mchorse.mappet.client.gui.scripts.utils.GuiScriptSoundOverlayPanel;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostic;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostics;
import mchorse.mappet.client.gui.scripts.utils.SyntaxStyle;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocClass;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocMethod;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.GuiMappetUtils;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.client.scripts.ClientScriptSources;
import mchorse.mappet.utils.MPIcons;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiContextMenu;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.input.color.GuiColorPicker;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.utils.Color;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.Direction;
import mchorse.mclib.utils.RayTracing;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.util.MMIcons;
import net.minecraft.client.MinecraftClient;

import javax.script.Compilable;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.input.Keyboard;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuiScriptPanel extends GuiMappetDashboardPanel<Script>
{
    public GuiIconElement toggleRepl;
    public GuiIconElement docs;
    public GuiIconElement run;
    public GuiIconElement format;
    public GuiIconElement side;
    public GuiScriptTabs tabs;
    public GuiTextEditor code;
    public GuiRepl repl;
    public GuiToggleElement unique;

    /**
     * Remembered scroll and cursor state per script.
     */
    private Map<String, EditorState> lastStates = new HashMap<String, EditorState>();
    private String pendingErrorScript;
    private int pendingErrorLine = -1;
    private boolean codeValid = true;

    /* Context menu stuff */

    public static GuiContextMenu createScriptContextMenu(MinecraftClient mc, GuiTextEditor editor)
    {
        return createScriptContextMenu(mc, editor, false);
    }

    public static GuiContextMenu createScriptContextMenu(MinecraftClient mc, GuiTextEditor editor, boolean client)
    {
        /* These GUI QoL features are getting out of hand... */
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc)
                .action(Icons.MORE, IKey.lang("mappet.gui.scripts.context.paste_client_script"), () -> openScriptPicker(editor, ContentType.CLIENT_SCRIPTS))
                .action(Icons.MORE, IKey.lang("mappet.gui.scripts.context.paste_server_script"), () -> openScriptPicker(editor, ContentType.SCRIPTS))
                .action(Icons.POSE, IKey.lang("mappet.gui.scripts.context.paste_morph"), () -> openMorphPicker(editor))
                .action(MMIcons.ITEM, IKey.lang("mappet.gui.scripts.context.paste_item"), () -> openItemPicker(editor))
                .action(Icons.BLOCK, IKey.lang("mappet.gui.scripts.context.paste_player_pos"), () -> pastePlayerPosition(editor))
                .action(Icons.LIMB, IKey.lang("mappet.gui.scripts.context.paste_player_rot"), () -> pastePlayerRotation(editor))
                .action(Icons.VISIBLE, IKey.lang("mappet.gui.scripts.context.paste_block_pos"), () -> pasteBlockPosition(editor))
                .action(Icons.SOUND, IKey.lang("mappet.gui.scripts.context.paste_sound"), () -> openSoundPicker(editor))
                .action(Icons.MATERIAL, IKey.lang("mappet.gui.scripts.context.paste_colorRGB"), () -> openColorPicker(editor, false))
                .action(Icons.MATERIAL, IKey.lang("mappet.gui.scripts.context.paste_colorARGB"), () -> openColorPicker(editor, true))
                .action(Icons.EDIT, IKey.lang("mappet.gui.scripts.context.format"), editor::formatCode);

        if (editor.getImportErrorScript() != null)
        {
            String script = editor.getImportErrorScript();
            int line = editor.getImportErrorLine();

            menu.action(Icons.SEARCH, IKey.format("mappet.gui.scripts.context.import_error", script, line), () -> openScriptAt(mc, script, line, client));
        }

        if (editor.isSelected())
        {
            setupDocumentation(editor, menu, client);
        }

        return menu;
    }

    private static void openScriptPicker(GuiTextEditor editor, ContentType type)
    {
        GuiMappetUtils.openPicker(type, null, (id) ->
        {
            if (id == null || id.isEmpty())
            {
                return;
            }

            String path = id.endsWith(".js") ? id : id + ".js";

            editor.pasteText(path);
        });
    }

    private static void openScriptAt(MinecraftClient mc, String id, int line, boolean client)
    {
        GuiMappetDashboard dashboard = GuiMappetDashboard.get(mc);
        GuiScriptPanel panel = client ? dashboard.clientScript : dashboard.script;

        if (panel == null)
        {
            return;
        }

        dashboard.panels.setPanel(panel);
        panel.pendingErrorScript = id;
        panel.pendingErrorLine = line;
        panel.pickData(id);
    }

    private static void setupDocumentation(GuiTextEditor editor, GuiSimpleContextMenu menu, boolean client)
    {
        String text = editor.getSelectedText().replaceAll("[^\\w\\d_]+", "");
        List<DocClass> searched = GuiDocumentationOverlayPanel.search(text, client);

        if (searched.isEmpty())
        {
            return;
        }

        for (DocClass docClass : searched)
        {
            menu.action(Icons.SEARCH, IKey.format("mappet.gui.scripts.context.docs", docClass.getName()), () ->
            {
                searchDocumentation(editor, docClass.getMethod(text), client);
            });
        }
    }

    private static void openMorphPicker(GuiTextEditor editor)
    {
        AbstractMorph morph = null;
        NbtCompound tag = readFromSelected(editor);

        if (editor.isSelected())
        {
            morph = MorphManager.INSTANCE.morphFromNBT(tag);
        }

        GuiOverlay.addOverlay(GuiBase.getCurrent(), new GuiMorphOverlayPanel(MinecraftClient.getInstance(), IKey.lang("mappet.gui.scripts.overlay.title_morph"), editor, morph), 240, 54);
    }

    private static void openItemPicker(GuiTextEditor editor)
    {
        ItemStack stack = ItemStack.EMPTY;
        NbtCompound tag = readFromSelected(editor);

        if (tag != null)
        {
            stack = ItemStack.fromNbt(tag);
        }

        GuiOverlay.addOverlay(GuiBase.getCurrent(), new GuiItemStackOverlayPanel(MinecraftClient.getInstance(), IKey.lang("mappet.gui.scripts.overlay.title_item"), editor, stack), 240, 54);
    }

    private static NbtCompound readFromSelected(GuiTextEditor editor)
    {
        if (editor.isSelected())
        {
            NbtCompound tag = null;

            try
            {
                tag = StringNbtReader.parse("{String:" + editor.getSelectedText() + "}");
                tag = StringNbtReader.parse(tag.getString("String"));
            }
            catch (Exception e)
            {
            }

            return tag;
        }

        return null;
    }

    private static void pastePlayerPosition(GuiTextEditor editor)
    {
        PlayerEntity player = MinecraftClient.getInstance().player;
        DecimalFormat format = GuiTrackpadElement.FORMAT;

        editor.pasteText(format.format(player.getX()) + ", " + format.format(player.getY()) + ", " + format.format(player.getZ()));
    }

    private static void pastePlayerRotation(GuiTextEditor editor)
    {
        PlayerEntity player = MinecraftClient.getInstance().player;
        DecimalFormat format = GuiTrackpadElement.FORMAT;

        editor.pasteText(format.format(player.getPitch()) + ",  " + format.format(player.getYaw()) + ", " + format.format(player.getHeadYaw()));
    }

    private static void pasteBlockPosition(GuiTextEditor editor)
    {
        PlayerEntity player = MinecraftClient.getInstance().player;
        DecimalFormat format = GuiTrackpadElement.FORMAT;
        HitResult result = RayTracing.rayTrace(player, 128, 0F);

        if (result instanceof net.minecraft.util.hit.BlockHitResult blockHit)
        {
            BlockPos pos = blockHit.getBlockPos();

            editor.pasteText(format.format(pos.getX()) + ", " + format.format(pos.getY()) + ", " + format.format(pos.getZ()));
        }
    }

    private static void openSoundPicker(GuiTextEditor editor)
    {
        GuiSoundOverlayPanel panel = new GuiScriptSoundOverlayPanel(MinecraftClient.getInstance(), editor);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 0.5F, 0.9F);
    }

    private static void openColorPicker(GuiTextEditor editor, boolean isArgb)
    {
        ValueInt valueInt = isArgb ? new ValueInt("color_picker", 0).colorAlpha() : new ValueInt("color_picker", 0).color();
        GuiOverlayPanel panel = new GuiOverlayPanel(MinecraftClient.getInstance(), IKey.lang("mappet.gui.scripts.context.paste_color" + (isArgb ? "A" : "") + "RGB")) {

            @Override
            public void onClose() {
                super.onClose();

                editor.pasteText(new Color(valueInt.get(), isArgb).stringify(isArgb).replaceAll("#", "0x"));
            }
        };
        GuiColorPicker picker = new GuiColorPicker(MinecraftClient.getInstance(), (color) -> valueInt.set(color));
        if (isArgb) {
            picker.editAlpha();
        }
        picker.markIgnored().flex().relative(panel.content).xy(0.5f, 0.5f).anchor(0.5f, 0.5f).wh(200, 85).bounds(panel.content, 2);

        panel.content.add(picker);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 200, 160);
    }

    private static void searchDocumentation(GuiTextEditor editor, DocMethod method, boolean client)
    {
        GuiDocumentationOverlayPanel panel = new GuiDocumentationOverlayPanel(MinecraftClient.getInstance(), method, client);

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 0.9F, 0.9F);
    }

    public GuiScriptPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.tabs = new GuiScriptTabs(mc, id ->
        {
            if (this.data == null || !id.equals(this.data.getId()))
            {
                this.pickData(id);
            }
        }, this::closeTab);

        this.namesList.setFileIcon(MMIcons.PROPERTIES);
        this.namesList.setFileExtension(".js");

        this.toggleRepl = new GuiIconElement(mc, MPIcons.REPL, (b) -> this.setRepl(!this.repl.isVisible()));
        this.toggleRepl.tooltip(IKey.lang("mappet.gui.scripts.repl.title"), Direction.LEFT);
        this.docs = new GuiIconElement(mc, Icons.HELP, this::openDocumentation);
        this.docs.tooltip(IKey.lang("mappet.gui.scripts.documentation.title"), Direction.LEFT);
        this.run = new GuiIconElement(mc, Icons.PLAY, this::runScript);
        this.run.tooltip(IKey.lang("mappet.gui.scripts.run"), Direction.LEFT);
        this.format = new GuiIconElement(mc, Icons.EDIT, (b) ->
        {
            if (this.data != null)
            {
                this.code.formatCode();
            }
        });
        this.format.tooltip(IKey.lang("mappet.gui.scripts.context.format"), Direction.LEFT);
        this.side = new GuiIconElement(mc, Icons.MOVE_LEFT, (b) ->
        {
            this.toggleSidebarSide();
            b.both(this.isSidebarLeft() ? Icons.MOVE_RIGHT : Icons.MOVE_LEFT);
        });
        this.side.tooltip(IKey.lang("mappet.gui.scripts.sidebar.side"), Direction.LEFT);

        this.iconBar.add(this.toggleRepl, this.docs, this.run, this.format, this.side);

        this.code = new GuiTextEditor(mc, null)
        {
            @Override
            public void unfocus(GuiContext context)
            {
                super.unfocus(context);

                GuiScriptPanel.this.save();
            }
        };
        this.code.setValidator(this::validateCode);
        this.code.setAutocompleteClient(this.isClientScripts());
        this.code.setImportResolver(this::resolveImport);
        this.code.autocompleteCallback = text ->
        {
            if (!this.code.isFocused())
            {
                this.save();
            }
        };
        this.code.background().context(() -> createScriptContextMenu(this.mc, this.code, this.isClientScripts()));
        this.code.keys().ignoreFocus().register(IKey.lang("mappet.gui.scripts.keys.word_wrap"), Keyboard.KEY_P, this::toggleWordWrap)
                .category(GuiMappetDashboardPanel.KEYS_CATEGORY)
                .held(Keyboard.KEY_LCONTROL);

        this.repl = new GuiRepl(mc, this.isClientScripts());


        this.unique = new GuiToggleElement(mc, IKey.lang("mappet.gui.npcs.meta.unique"), (b) -> this.data.unique = b.isToggled());

        GuiElement sideBarToggles = Elements.column(mc,2,this.unique);
        sideBarToggles.flex().relative(this.sidebar).x(10).y(1F, -10).w(1F, -20).anchorY(1F);

        this.names.flex().hTo(sideBarToggles.area, -5);

        this.tabs.flex().relative(this.editor).x(0).y(0).w(1F).h(20);
        this.code.flex().relative(this.editor).x(0).y(20).w(1F).h(1F, -20);
        this.repl.flex().relative(this.editor).x(0).y(20).w(1F).h(1F, -20);

        this.editor.add(this.tabs);
        this.editor.add(this.code);
        this.sidebar.prepend(sideBarToggles);
        this.add(this.repl);

        this.fill(null);
    }

    private void toggleWordWrap()
    {
        this.code.wrap();
        this.code.recalculate();
        this.code.horizontal.clamp();
        this.code.vertical.clamp();
    }

    private void openDocumentation(GuiIconElement element)
    {
        GuiDocumentationOverlayPanel panel = new GuiDocumentationOverlayPanel(this.mc, this.isClientScripts());

        GuiOverlay.addOverlay(GuiBase.getCurrent(), panel, 0.9F, 0.9F);
    }

    public void runCurrentScript()
    {
        this.runScript(null);
    }

    protected void runScript(GuiIconElement element)
    {
        this.validateCode();

        if (!this.codeValid)
        {
            return;
        }

        ClientPlayerEntity player = this.mc.player;

        this.save();

        player.networkHandler.sendCommand("mp script exec " + player.getUuid() + " " + this.data.getId());
    }

    @Override
    protected String normalizeName(String name)
    {
        return name.endsWith(".js") ? name.substring(0, name.length() - 3) : name;
    }

    public boolean isClientScripts()
    {
        return this.getType() == ContentType.CLIENT_SCRIPTS;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.SCRIPTS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.scripts";
    }

    @Override
    protected void fillDefaultData(Script data)
    {
        super.fillDefaultData(data);

        data.code = "function main(c)\n{\n    // Code...\n    var s = c.getSubject();\n}";
    }

    @Override
    public void fill(Script data, boolean allowed)
    {
        String last = this.data == null ? null : this.data.getId();

        if (last != null)
        {
            this.lastStates.put(last, new EditorState(this.code));
        }

        super.fill(data, allowed);

        if (data != null)
        {
            this.tabs.open(data.getId());
        }
        else
        {
            this.tabs.setCurrent(null);
        }

        this.editor.setVisible(data != null);
        this.unique.setVisible(data != null && allowed);
        this.updateButtons();

        if (data != null)
        {
            this.code.setHighlighter(Highlighters.readHighlighter(Highlighters.highlighterFile(data.getScriptExtension())));

            updateStyle();

            boolean changed = !this.code.getText().equals(data.code);

            if (changed)
            {
                this.code.setText(data.code);
                this.setRepl(false);
            }

            EditorState state = this.lastStates.get(data.getId());

            if (state != null && (changed || last == null || !last.equals(data.getId())))
            {
                state.apply(this.code);
            }

            this.unique.toggled(data.unique);
            this.validateCode();

            if (this.pendingErrorScript != null)
            {
                if (this.pendingErrorScript.equals(data.getId()))
                {
                    int line = Math.max(0, Math.min(this.pendingErrorLine - 1, this.code.getLines().size() - 1));

                    this.code.cursor.set(line, 0);
                    this.code.selection.set(-1, 0);
                    this.code.moveViewportToCursor();
                }

                this.pendingErrorScript = null;
                this.pendingErrorLine = -1;
            }
        }
    }

    @Override
    public void fillNames(List<String> names)
    {
        super.fillNames(names);

        if (this.tabs != null)
        {
            this.tabs.retain(names);
        }
    }

    private void closeTab(String id)
    {
        boolean active = this.data != null && id.equals(this.data.getId());
        String next = this.tabs.remove(id);

        if (active)
        {
            if (next != null)
            {
                this.pickData(next);
            }
            else
            {
                this.save();
                this.fill(null);
            }
        }
    }

    private void saveCurrentEditorState()
    {
        if (this.data != null)
        {
            this.lastStates.put(this.data.getId(), new EditorState(this.code));
        }
    }

    @Override
    public void disappear()
    {
        this.saveCurrentEditorState();

        super.disappear();
    }

    @Override
    public void close()
    {
        this.saveCurrentEditorState();

        super.close();
    }

    private void updateButtons()
    {
        this.run.setVisible(this.data != null && this.allowed && this.code.isVisible());
        this.format.setVisible(this.data != null && this.code.isVisible());
    }

    private void setRepl(boolean showRepl)
    {
        this.repl.setVisible(showRepl);
        this.code.setVisible(!showRepl);
        this.updateButtons();
    }

    @Override
    protected void preSave()
    {
        /* Save drafts even while the code doesn't compile yet. Otherwise
         * leaving the panel with an unfinished string/quote silently throws
         * away everything typed since the last successful validation. */
        this.data.code = this.code.getText();
    }

    private void validateCode()
    {
        this.code.clearImportError();

        try
        {
            ScriptEngine engine = this.isClientScripts() ? ScriptUtils.createClientEngine() : ScriptUtils.createEngine();
            ScriptImportResolver.Result imports = null;
            String source;

            if (this.canResolveImports())
            {
                imports = ScriptImportResolver.compose(this.data == null ? "" : this.data.getId(), this.code.getText(), this::resolveImport);
                source = imports.code;
            }
            else
            {
                source = ScriptImportResolver.stripImports(this.code.getText());
            }

            String current = this.data == null ? "" : this.data.getId();
            List<ScriptDiagnostic> diagnostics = ScriptDiagnostics.collect(source);
            List<ScriptDiagnostic> currentDiagnostics = new ArrayList<ScriptDiagnostic>();
            ScriptDiagnostic firstImported = null;
            String firstImportedScript = null;

            for (ScriptDiagnostic diagnostic : diagnostics)
            {
                ScriptRange range = imports == null ? null : this.findValidationRange(imports, diagnostic.line);

                if (range == null || range.script.equals(current))
                {
                    int line = range == null ? diagnostic.line : diagnostic.line - range.lineOffset;

                    currentDiagnostics.add(new ScriptDiagnostic(line, diagnostic.column, diagnostic.message));
                }
                else if (firstImported == null)
                {
                    firstImported = new ScriptDiagnostic(diagnostic.line - range.lineOffset, diagnostic.column, diagnostic.message);
                    firstImportedScript = range.script;
                }
            }

            if (!currentDiagnostics.isEmpty())
            {
                this.code.setDiagnostics(currentDiagnostics);
                this.codeValid = false;

                if (firstImported != null)
                {
                    this.code.setImportError(firstImportedScript, firstImported.line);
                }

                return;
            }

            if (firstImported != null)
            {
                this.code.setImportError(firstImportedScript, firstImported.line);
                this.code.setError(1, firstImported.column, firstImported.message + " (in " + firstImportedScript + ")");
                this.codeValid = false;

                return;
            }

            try
            {
                ((Compilable) engine).compile(source);
                this.code.clearError();
                this.codeValid = true;
            }
            catch (ScriptException e)
            {
                ScriptException mapped = imports == null ? e : this.mapValidationException(imports, e);

                this.code.setError(mapped.getLineNumber(), mapped.getColumnNumber(), mapped.getMessage());
                this.codeValid = false;
            }
        }
        catch (ScriptException e)
        {
            this.code.setError(e.getLineNumber(), e.getColumnNumber(), e.getMessage());
            this.codeValid = false;
        }
        catch (Throwable e)
        {
            this.code.clearError();
            this.codeValid = false;
        }
    }

    private ScriptRange findValidationRange(ScriptImportResolver.Result imports, int line)
    {
        for (int i = imports.ranges.size() - 1; i >= 0; i--)
        {
            ScriptRange range = imports.ranges.get(i);

            if (range.lineOffset <= line - 1)
            {
                return range;
            }
        }

        return null;
    }

    private ScriptException mapValidationException(ScriptImportResolver.Result imports, ScriptException e)
    {
        String current = this.data == null ? "" : this.data.getId();
        ScriptRange range = null;

        for (int i = imports.ranges.size() - 1; i >= 0; i--)
        {
            ScriptRange candidate = imports.ranges.get(i);

            if (candidate.lineOffset <= e.getLineNumber() - 1)
            {
                range = candidate;

                break;
            }
        }

        if (range == null)
        {
            return e;
        }

        int line = e.getLineNumber() - range.lineOffset;
        String message = e.getMessage();

        if (!range.script.equals(current))
        {
            this.code.setImportError(range.script, line);
            line = 1;
            message += " (in " + range.script + ")";
        }

        return new ScriptException(message, range.script, line, e.getColumnNumber());
    }

    private String resolveImport(String id)
    {
        Script script;

        if (this.isClientScripts())
        {
            script = ClientScriptManager.get().getCachedScript(id);
        }
        else
        {
            String code = ClientScriptSources.get(id);

            if (code != null)
            {
                return code;
            }

            script = Mappet.scripts == null ? null : Mappet.scripts.getCachedScript(id);
        }

        return script == null ? null : script.code;
    }

    private boolean canResolveImports()
    {
        return this.isClientScripts() || Mappet.scripts != null || ClientScriptSources.hasAny();
    }

    public void refreshImports()
    {
        this.code.refreshImports();
    }

    @Override
    public void open()
    {
        super.open();

        updateStyle();

        if (!this.isClientScripts() && this.mc != null && !this.mc.isIntegratedServerRunning())
        {
            ClientScriptSources.request();
        }
    }

    public void updateStyle() {
        SyntaxStyle style = Mappet.scriptEditorSyntaxStyle.get();

        if (this.code.getHighlighter().getStyle() != style)
        {
            this.code.getHighlighter().setStyle(style);
            this.code.resetHighlight();

            this.repl.repl.getHighlighter().setStyle(style);
            this.repl.repl.resetHighlight();
        }
    }

    public Script getData()
    {
        return this.data;
    }

    /**
     * Scroll and cursor snapshot used when switching between scripts.
     */
    private static class EditorState
    {
        private final int scrollX;
        private final int scrollY;
        private final int cursorLine;
        private final int cursorOffset;
        private final int selectionLine;
        private final int selectionOffset;

        EditorState(GuiTextEditor code)
        {
            this.scrollX = code.horizontal.scroll;
            this.scrollY = code.vertical.scroll;
            this.cursorLine = code.cursor.line;
            this.cursorOffset = code.cursor.offset;
            this.selectionLine = code.selection.line;
            this.selectionOffset = code.selection.offset;
        }

        void apply(GuiTextEditor code)
        {
            int lines = code.getLines().size();

            if (lines <= 0)
            {
                return;
            }

            int line = Math.max(0, Math.min(this.cursorLine, lines - 1));
            int offset = Math.max(0, Math.min(this.cursorOffset, code.getLines().get(line).text.length()));

            code.cursor.set(line, offset);

            if (this.selectionLine >= 0 && this.selectionLine < lines)
            {
                int selectionLine = this.selectionLine;
                int selectionOffset = Math.max(0, Math.min(this.selectionOffset, code.getLines().get(selectionLine).text.length()));

                code.selection.set(selectionLine, selectionOffset);
            }
            else
            {
                code.selection.set(-1, 0);
            }

            code.horizontal.scroll = this.scrollX;
            code.vertical.scroll = this.scrollY;
            code.horizontal.clamp();
            code.vertical.clamp();
        }
    }
}
