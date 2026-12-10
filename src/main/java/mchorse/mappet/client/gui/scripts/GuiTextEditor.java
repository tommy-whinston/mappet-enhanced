package mchorse.mappet.client.gui.scripts;

import mchorse.mappet.api.scripts.ScriptImportResolver;
import mchorse.mappet.client.gui.scripts.highlights.Highlighters;
import mchorse.mappet.client.gui.scripts.utils.HighlightedTextLine;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostic;
import mchorse.mappet.client.gui.scripts.utils.ScriptDiagnostics;
import mchorse.mappet.client.gui.scripts.utils.ScriptFormatter;
import mchorse.mappet.client.gui.scripts.utils.SyntaxHighlighter;
import mchorse.mappet.client.gui.scripts.utils.SyntaxStyle;
import mchorse.mappet.client.gui.scripts.utils.TextLineNumber;
import mchorse.mappet.client.gui.scripts.utils.TextSegment;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocClass;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocMethod;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocParameter;
import mchorse.mappet.client.gui.scripts.utils.documentation.Docs;
import mchorse.mappet.client.gui.utils.text.GuiMultiTextElement;
import mchorse.mappet.client.gui.utils.text.undo.TextEditUndo;
import mchorse.mappet.client.gui.utils.text.utils.Cursor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

import javax.vecmath.Vector2d;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GuiTextEditor extends GuiMultiTextElement<HighlightedTextLine>
{
    private SyntaxHighlighter highlighter;
    private int placements;
    private boolean lines = true;

    private List<TextLineNumber> numbers = new ArrayList<TextLineNumber>(40);
    private int lineNumber = 0;

    private String importErrorScript;
    private int importErrorLine = -1;

    private final Map<Integer, List<ScriptDiagnostic>> diagnostics = new HashMap<Integer, List<ScriptDiagnostic>>();
    private final Map<Integer, Integer> diagnosticTops = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> diagnosticBottoms = new HashMap<Integer, Integer>();
    private final Map<Integer, int[]> diagnosticWaves = new HashMap<Integer, int[]>();


    private final Map<Integer, Fold> foldRanges = new HashMap<Integer, Fold>();
    private Map<Integer, Fold> foldableRanges;
    private final Map<Integer, Integer> foldArrowY = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> lineYs = new HashMap<Integer, Integer>();

    private int currentLineTop = -1;
    private int currentLineBottom = -1;

    private Runnable validator;
    private boolean validationDirty;

    /** Called after an autocomplete suggestion was inserted into the text. */
    public Consumer<String> autocompleteCallback;

    private static final int AUTOCOMPLETE_ROWS = 5;
    private static final int AUTOCOMPLETE_ROW_HEIGHT = 20;
    private static final int AUTOCOMPLETE_MIN_WIDTH = 154;

    private static final int KIND_METHOD = 0;
    private static final int KIND_KEYWORD = 1;
    private static final int KIND_VALUE = 2;
    private static final int KIND_WORD = 3;
    private static final String JS_GLOBAL_OWNER = "JavaScript global";

    private List<Completion> autocomplete = new ArrayList<Completion>();
    private String autocompletePrefix = "";
    private int autocompleteIndex;
    private int autocompleteScroll;
    private boolean autocompleteVisible;
    private int autocompleteX;
    private int autocompleteY;
    private int autocompleteWidth;
    private int autocompleteHeight;
    private boolean autocompleteClient;
    private Function<String, String> importResolver;

    private Set<Integer> unusedLines = new HashSet<Integer>();
    private boolean unusedDirty = true;

    private boolean pendingWrapInput;
    private char pendingWrapChar;
    private long pendingWrapUntil;
    private boolean searching;
    private Pattern searchPattern;
    private int activeSearchStart = -1;
    private List<String> codeLines;
    private boolean codeLinesDirty = true;

    private static final String SERVER_EVENT = "mchorse.mappet.api.scripts.user.IScriptEvent";
    private static final String CLIENT_EVENT = "mchorse.mappet.api.scripts.client.user.IScriptEvent";
    private static final String SERVER_PLAYER = "mchorse.mappet.api.scripts.user.entities.IScriptPlayer";
    private static final String CLIENT_PLAYER = "mchorse.mappet.api.scripts.client.user.IScriptPlayer";
    private static final String SCRIPT_FACTORY = "mchorse.mappet.api.scripts.user.factory.IScriptFactory";
    private static final String CLIENT_SCRIPT_FACTORY = "mchorse.mappet.api.scripts.client.user.IScriptFactory";

    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final Pattern ERROR_LOCATION_PATTERN = Pattern.compile("<eval>:(\\d+):(\\d+)");
    private static final Pattern DECL_PATTERN = Pattern.compile("\\b(?:var|let|const)\\s+([^;]+)");
    private static final Pattern CHAIN_PATTERN = Pattern.compile("([A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*(?:\\([^()]*\\))?)*)$");
    private static final Pattern SEGMENT_PATTERN = Pattern.compile("([A-Za-z_$][A-Za-z0-9_$]*)(?:\\([^()]*\\))?");
    private static final Set<String> JS_KEYWORDS = new HashSet<String>(Arrays.asList(
            "var", "let", "const", "function", "return", "if", "else", "for", "each", "while",
            "do", "switch", "case", "break", "continue", "new", "delete", "typeof", "instanceof",
            "in", "of", "this", "true", "false", "null", "undefined", "try", "catch", "finally",
            "throw", "void", "yield", "class", "extends", "super"
    ));

    private static final Set<String> JS_GLOBAL_METHODS = new HashSet<String>(Arrays.asList(
            "decodeURI", "decodeURIComponent", "encodeURI", "encodeURIComponent", "escape", "eval",
            "isFinite", "isNaN", "parseFloat", "parseInt", "print", "unescape"
    ));

    private static final Set<String> JS_MEMBER_METHODS = new HashSet<String>(Arrays.asList(
            "abs", "acos", "acosh", "add", "all", "allSettled", "any", "apply", "asinh", "assign",
            "atan", "atan2", "atanh", "at", "bind", "call", "catch", "cbrt", "ceil", "charAt",
            "charCodeAt", "clz32", "codePointAt", "concat", "copyWithin", "cos", "cosh", "create",
            "defineProperties", "defineProperty", "delete", "entries", "every", "exec", "exp", "expm1",
            "fill", "filter", "finally", "find", "findIndex", "findLast", "findLastIndex", "flat",
            "flatMap", "floor", "forEach", "freeze", "from", "fromEntries", "fround", "get", "getDate",
            "getDay", "getFullYear", "getHours", "getMilliseconds", "getMinutes", "getMonth",
            "getOwnPropertyDescriptor", "getOwnPropertyNames", "getOwnPropertySymbols", "getPrototypeOf",
            "getSeconds", "getTime", "getTimezoneOffset", "getUTCDate", "getUTCDay", "getUTCFullYear",
            "getUTCHours", "getUTCMilliseconds", "getUTCMinutes", "getUTCMonth", "getUTCSeconds", "group",
            "has", "hasOwn", "hasOwnProperty", "hypot", "imul", "includes", "indexOf", "is",
            "isExtensible", "isFrozen", "isInteger", "isPrototypeOf", "isSafeInteger", "isSealed",
            "isView", "join", "keys", "lastIndexOf", "localeCompare", "log", "log10", "log1p", "log2",
            "map", "match", "matchAll", "max", "min", "next", "normalize", "now", "padEnd", "padStart",
            "parse", "pop", "pow", "preventExtensions", "propertyIsEnumerable", "push", "race", "random",
            "reduce", "reduceRight", "reject", "repeat", "replace", "replaceAll", "resolve", "reverse",
            "round", "seal", "search", "set", "setDate", "setFullYear", "setHours", "setMilliseconds",
            "setMinutes", "setMonth", "setPrototypeOf", "setSeconds", "setTime", "setUTCDate",
            "setUTCFullYear", "setUTCHours", "setUTCMilliseconds", "setUTCMinutes", "setUTCMonth",
            "setUTCSeconds", "shift", "sign", "sin", "sinh", "slice", "some", "sort", "splice", "split",
            "sqrt", "startsWith", "stringify", "subarray", "substr", "substring", "tan", "tanh", "test",
            "then", "toDateString", "toExponential", "toFixed", "toISOString", "toJSON",
            "toLocaleDateString", "toLocaleLowerCase", "toLocaleString", "toLocaleTimeString",
            "toLocaleUpperCase", "toLowerCase", "toPrecision", "toString", "toTimeString", "toUpperCase",
            "toUTCString", "trim", "trimEnd", "trimLeft", "trimRight", "trimStart", "trunc", "unshift",
            "valueOf", "values"
    ));

    private static final Set<String> JS_GLOBAL_VALUES = new HashSet<String>(Arrays.asList(
            "Array", "ArrayBuffer", "Atomics", "BigInt", "BigInt64Array", "BigUint64Array", "Boolean",
            "DataView", "Date", "Error", "EvalError", "FinalizationRegistry", "Float32Array", "Float64Array",
            "Function", "Infinity", "Int16Array", "Int32Array", "Int8Array", "Intl", "JSON", "Map", "Math",
            "NaN", "Number", "Object", "Promise", "Proxy", "RangeError", "ReferenceError", "Reflect",
            "RegExp", "Set", "SharedArrayBuffer", "String", "Symbol", "SyntaxError", "TypeError",
            "URIError", "Uint16Array", "Uint32Array", "Uint8Array", "Uint8ClampedArray", "WeakMap",
            "WeakRef", "WeakSet", "globalThis", "undefined"
    ));

    private static final Set<String> JS_MEMBER_VALUES = new HashSet<String>(Arrays.asList(
            "constructor", "length", "name", "prototype", "size", "index", "input", "lastIndex", "source",
            "flags", "global", "ignoreCase", "multiline", "sticky", "unicode", "dotAll", "buffer",
            "byteLength", "byteOffset", "E", "LN10", "LN2", "LOG10E", "LOG2E", "PI", "SQRT1_2", "SQRT2",
            "EPSILON", "MAX_SAFE_INTEGER", "MAX_VALUE", "MIN_SAFE_INTEGER", "MIN_VALUE",
            "NEGATIVE_INFINITY", "POSITIVE_INFINITY"
    ));

    private static final Map<String, Map<String, String>> typeReturns = new HashMap<String, Map<String, String>>();
    private static final Map<String, List<Completion>> typeCompletions = new HashMap<String, List<Completion>>();
    private static final Map<String, Map<String, List<Method>>> methodGroups = new HashMap<String, Map<String, List<Method>>>();
    private static final Map<Boolean, Docs> completionDocs = new HashMap<Boolean, Docs>();
    private static final Map<String, DocMethod> completionDocMethods = new HashMap<String, DocMethod>();

    public GuiTextEditor(MinecraftClient mc, Consumer<String> callback)
    {
        super(mc, callback);

        this.highlighter = Highlighters.readHighlighter(Highlighters.highlighterFile("js.json"));
    }

    public void setError(int line, String message)
    {
        this.setError(line, -1, message);
    }

    public void setError(int line, int column, String message)
    {
        this.setDiagnostics(Arrays.asList(new ScriptDiagnostic(line, column, message)));
    }

    /**
     * Replace all editor diagnostics. Lines are mapped through the same
     * refinement used for the primary error, and messages from parser
     * recovery are cleaned before they are shown.
     */
    public void setDiagnostics(List<ScriptDiagnostic> diagnostics)
    {
        this.diagnostics.clear();

        if (diagnostics == null)
        {
            return;
        }

        for (ScriptDiagnostic diagnostic : diagnostics)
        {
            if (diagnostic == null || diagnostic.line <= 0)
            {
                continue;
            }

            int line = this.refineErrorLine(diagnostic.line - 1);
            int column = diagnostic.column;
            String raw = diagnostic.message == null ? "" : diagnostic.message;

            if (column < 0)
            {
                Matcher matcher = ERROR_LOCATION_PATTERN.matcher(raw);

                if (matcher.find())
                {
                    column = Integer.parseInt(matcher.group(2));
                }
            }

            String message = ScriptDiagnostics.cleanMessage(raw);

            if (message.isEmpty())
            {
                continue;
            }

            List<ScriptDiagnostic> lineDiagnostics = this.diagnostics.get(line);

            if (lineDiagnostics == null)
            {
                lineDiagnostics = new ArrayList<ScriptDiagnostic>();
                this.diagnostics.put(line, lineDiagnostics);
            }

            boolean duplicate = false;

            for (ScriptDiagnostic existing : lineDiagnostics)
            {
                if (existing.column == column && existing.message.equals(message))
                {
                    duplicate = true;

                    break;
                }
            }

            if (!duplicate)
            {
                lineDiagnostics.add(new ScriptDiagnostic(line + 1, column, message));
            }
        }

        if (this.foldRanges != null && !this.diagnostics.isEmpty())
        {
            boolean changed = this.foldRanges.entrySet().removeIf(entry ->
            {
                Fold fold = entry.getValue();

                for (Integer line : this.diagnostics.keySet())
                {
                    if (line >= fold.hideFrom && line <= fold.hideTo)
                    {
                        return true;
                    }
                }

                return false;
            });

            if (changed)
            {
                this.foldArrowY.clear();
                this.recalculateSizes();
                this.vertical.clamp();
            }
        }
    }

    /**
     * Nashorn points at the token where parsing failed, which is often the
     * closing brace after a dangling member access like a lone dot. Move the
     * highlight back to the incomplete line in that case.
     */
    private int refineErrorLine(int error)
    {
        if (this.text.isEmpty())
        {
            return error;
        }

        error = Math.max(0, Math.min(error, this.text.size() - 1));

        for (int i = error, checked = 0; i >= 0 && checked < 8; i--, checked++)
        {
            String text = this.text.get(i).text.trim();

            if (text.isEmpty() || text.startsWith("//"))
            {
                continue;
            }

            boolean danglingDot = text.equals(".")
                    || text.endsWith(".") && text.length() > 1 && !Character.isDigit(text.charAt(text.length() - 2));

            if (danglingDot && !this.hasMemberContinuation(i))
            {
                return i;
            }

            if (i != error)
            {
                break;
            }
        }

        return error;
    }

    private boolean hasMemberContinuation(int line)
    {
        for (int i = line + 1; i < this.text.size() && i <= line + 8; i++)
        {
            String text = this.text.get(i).text.trim();

            if (text.isEmpty() || text.startsWith("//"))
            {
                continue;
            }

            char first = text.charAt(0);

            return isWordChar(first) || first == '[';
        }

        return false;
    }

    public void clearError()
    {
        if (this.diagnostics != null)
        {
            this.diagnostics.clear();
        }
    }

    public void setImportError(String script, int line)
    {
        this.importErrorScript = script;
        this.importErrorLine = line;
    }

    public void clearImportError()
    {
        this.importErrorScript = null;
        this.importErrorLine = -1;
    }

    public String getImportErrorScript()
    {
        return this.importErrorScript;
    }

    public int getImportErrorLine()
    {
        return this.importErrorLine;
    }

    public void setValidator(Runnable validator)
    {
        this.validator = validator;
    }

    /**
     * Re-indent the whole document while preserving the cursor's logical
     * position. The operation goes through the regular paste path, so it is
     * undoable with Ctrl+Z.
     */
    public void formatCode()
    {
        if (!this.isVisible())
        {
            return;
        }

        String original = this.getText();
        String formatted = ScriptFormatter.format(original);

        if (formatted.equals(original))
        {
            return;
        }

        int line = this.cursor.line;
        int offset = this.cursor.offset;
        int oldIndent = this.text.isEmpty() ? 0 : leadingWhitespace(this.text.get(Math.max(0, Math.min(line, this.text.size() - 1))).text);

        this.selectAll();
        this.pasteText(formatted);
        this.deselect();

        if (!this.text.isEmpty())
        {
            line = Math.max(0, Math.min(line, this.text.size() - 1));

            String text = this.text.get(line).text;
            int newIndent = leadingWhitespace(text);

            offset = Math.max(newIndent, offset + newIndent - oldIndent);
            offset = Math.min(offset, text.length());
            this.cursor.set(line, offset);
            this.moveViewportToCursor();
        }

        this.horizontal.clamp();
        this.vertical.clamp();
    }

    public void setSearching(boolean searching)
    {
        this.searching = searching;

        if (!searching)
        {
            this.deselect();
        }
    }

    public boolean isSearching()
    {
        return this.searching;
    }

    public Pattern getSearchPattern()
    {
        return this.searchPattern;
    }

    public void setSearchPattern(Pattern pattern)
    {
        this.searchPattern = pattern;
        this.activeSearchStart = -1;
        this.deselect();
    }

    public int countSearchMatches()
    {
        return this.findSearchMatches().size();
    }

    public int getSearchMatchIndex()
    {
        List<SearchMatch> matches = this.findSearchMatches();

        for (int i = 0; i < matches.size(); i++)
        {
            if (matches.get(i).start == this.activeSearchStart)
            {
                return i;
            }
        }

        return -1;
    }

    public boolean navigateSearch(boolean forward)
    {
        List<SearchMatch> matches = this.findSearchMatches();

        if (matches.isEmpty())
        {
            this.activeSearchStart = -1;

            return false;
        }

        int current = this.getSearchMatchIndex();
        int index = current < 0
            ? (forward ? 0 : matches.size() - 1)
            : (current + (forward ? 1 : matches.size() - 1)) % matches.size();
        SearchMatch match = matches.get(index);
        int[] lineStarts = new int[this.text.size()];
        int offset = 0;

        for (int i = 0; i < this.text.size(); i++)
        {
            lineStarts[i] = offset;
            offset += this.text.get(i).text.length() + 1;
        }

        int startLine = this.findLine(lineStarts, match.start);
        int endLine = this.findLine(lineStarts, match.end);
        int startColumn = match.start - lineStarts[startLine];
        int endColumn = match.end - lineStarts[endLine];

        startColumn = Math.min(startColumn, this.text.get(startLine).text.length());
        endColumn = Math.min(endColumn, this.text.get(endLine).text.length());

        boolean unfolded = this.foldRanges.entrySet().removeIf(entry ->
            endLine >= entry.getValue().hideFrom && startLine <= entry.getValue().hideTo);

        if (unfolded)
        {
            this.foldArrowY.clear();
            this.recalculateSizes();
            this.vertical.clamp();
        }

        this.activeSearchStart = match.start;
        this.selection.set(startLine, startColumn);
        this.cursor.set(endLine, endColumn);
        this.moveViewportToCursor();

        return true;
    }

    private List<SearchMatch> findSearchMatches()
    {
        List<SearchMatch> matches = new ArrayList<SearchMatch>();

        if (this.searchPattern == null)
        {
            return matches;
        }

        Matcher matcher = this.searchPattern.matcher(this.getText());

        while (matcher.find())
        {
            if (matcher.start() != matcher.end())
            {
                matches.add(new SearchMatch(matcher.start(), matcher.end()));
            }
        }

        return matches;
    }

    private static class SearchMatch
    {
        private final int start;
        private final int end;

        private SearchMatch(int start, int end)
        {
            this.start = start;
            this.end = end;
        }
    }

    private void wrapSelection(String open, String close)
    {
        Cursor min = new Cursor(this.getMin().line, this.getMin().offset);
        Cursor max = new Cursor(this.getMax().line, this.getMax().offset);
        String selected = this.getSelectedText();

        this.pasteText(open + selected + close);

        int innerStart = min.offset + open.length();
        int innerEnd = max.offset + open.length();

        this.selection.set(min.line, innerStart);
        this.cursor.set(max.line, innerEnd);
        this.moveViewportToCursor();
    }

    private static String[] getWrapPair(char character)
    {
        if (character == '"')
        {
            return new String[] {"\"", "\""};
        }
        else if (character == '\'')
        {
            return new String[] {"'", "'"};
        }
        else if (character == '(' || character == ')')
        {
            return new String[] {"(", ")"};
        }
        else if (character == '[' || character == ']')
        {
            return new String[] {"[", "]"};
        }
        else if (character == '{' || character == '}')
        {
            return new String[] {"{", "}"};
        }
        else if (character == '`')
        {
            return new String[] {"`", "`"};
        }

        return null;
    }

    private static char getWrapKeyChar(int keyCode, boolean shift)
    {
        if (keyCode == Keyboard.KEY_APOSTROPHE)
        {
            return isNonLetterKey(keyCode) ? (shift ? '"' : '\'') : 0;
        }
        else if (keyCode == Keyboard.KEY_2)
        {
            return isNonLetterKey(keyCode) && shift ? '"' : 0;
        }
        else if (keyCode == Keyboard.KEY_9)
        {
            return isNonLetterKey(keyCode) && shift ? '(' : 0;
        }
        else if (keyCode == Keyboard.KEY_0)
        {
            return isNonLetterKey(keyCode) && shift ? ')' : 0;
        }
        else if (keyCode == Keyboard.KEY_LEFT_BRACKET)
        {
            return isNonLetterKey(keyCode) ? (shift ? '{' : '[') : 0;
        }
        else if (keyCode == Keyboard.KEY_RIGHT_BRACKET)
        {
            return isNonLetterKey(keyCode) ? (shift ? '}' : ']') : 0;
        }
        else if (keyCode == Keyboard.KEY_GRAVE)
        {
            return isNonLetterKey(keyCode) ? '`' : 0;
        }

        return 0;
    }

    private static boolean isNonLetterKey(int keyCode)
    {
        String name = Keyboard.getKeyName(keyCode);

        /* Some layouts don't expose a name for digit keys through GLFW. */
        return name == null || (name.length() == 1 && !Character.isLetter(name.charAt(0)));
    }

    /**
     * When the selected text is already surrounded by the same bracket or
     * quote, typing the closing character moves the caret after the closing
     * character instead of wrapping the selection a second time.
     */
    private boolean moveOutOfWrappedSelection(char typed)
    {
        char open;

        if (typed == ')')
        {
            open = '(';
        }
        else if (typed == ']')
        {
            open = '[';
        }
        else if (typed == '}')
        {
            open = '{';
        }
        else if (typed == '"' || typed == '\'')
        {
            open = typed;
        }
        else
        {
            return false;
        }

        Cursor min = this.getMin();
        Cursor max = this.getMax();

        if (!this.hasLine(min.line) || !this.hasLine(max.line))
        {
            return false;
        }

        String first = this.text.get(min.line).text;
        String last = this.text.get(max.line).text;

        if (min.offset <= 0 || max.offset >= last.length())
        {
            return false;
        }

        if (first.charAt(min.offset - 1) != open || last.charAt(max.offset) != typed)
        {
            return false;
        }

        this.selection.set(-1, 0);
        this.cursor.set(max.line, max.offset + 1);
        this.moveViewportToCursor();

        return true;
    }

    public void setAutocompleteClient(boolean client)
    {
        this.autocompleteClient = client;
    }

    public void setImportResolver(Function<String, String> resolver)
    {
        this.importResolver = resolver;
    }

    public void refreshImports()
    {
        this.validationDirty = true;
        this.hideAutocomplete();
    }

    @Override
    protected boolean isLineHidden(int line)
    {
        if (this.foldRanges == null)
        {
            return false;
        }

        for (Fold fold : this.foldRanges.values())
        {
            if (line >= fold.hideFrom && line <= fold.hideTo)
            {
                return true;
            }
        }

        return false;
    }

    private boolean handleFoldClick(GuiContext context)
    {
        if (this.lines && context.mouseX >= this.area.x + 2 && context.mouseX < this.area.x + 10)
        {
            for (Map.Entry<Integer, Integer> entry : this.foldArrowY.entrySet())
            {
                int y = entry.getValue();

                if (context.mouseY >= y && context.mouseY < y + 6)
                {
                    this.toggleFold(entry.getKey());

                    return true;
                }
            }
        }

        return false;
    }

    private void toggleFold(int line)
    {
        Fold existing = this.foldRanges.remove(line);

        if (existing == null)
        {
            Fold fold = this.getFoldableRanges().get(line);

            if (fold == null)
            {
                return;
            }

            this.foldRanges.put(line, fold);

            if (this.cursor.line >= fold.hideFrom && this.cursor.line <= fold.hideTo)
            {
                this.cursor.set(line, this.text.get(line).text.length());
            }

            if (this.selection.line >= fold.hideFrom && this.selection.line <= fold.hideTo)
            {
                this.selection.set(-1, 0);
            }
        }

        this.foldArrowY.clear();
        this.recalculateSizes();
        this.vertical.clamp();
    }

    private Map<Integer, Fold> getFoldableRanges()
    {
        if (this.foldableRanges != null)
        {
            return this.foldableRanges;
        }

        this.ensureBracketPairs();

        Map<Integer, Fold> ranges = new HashMap<Integer, Fold>();

        for (BracketPair pair : this.bracketPairs)
        {
            if (pair.closeLine <= pair.openLine + 1)
            {
                continue;
            }

            String line = this.text.get(pair.openLine).text;
            String displayLine = line;

            if (pair.openColumn >= line.length() || line.charAt(pair.openColumn) != '{')
            {
                continue;
            }

            int display = pair.openLine;
            int hideFrom = pair.openLine + 1;
            int hideTo = pair.closeLine - 1;
            int prefix = 0;
            int endColumn = pair.openColumn;

            if (line.trim().equals("{"))
            {
                int previous = pair.openLine - 1;

                while (previous >= 0 && this.text.get(previous).text.trim().isEmpty())
                {
                    previous -= 1;
                }

                if (previous >= 0)
                {
                    String previousText = this.text.get(previous).text.trim();

                    if (!previousText.startsWith("//") && !previousText.startsWith("/*") && !previousText.startsWith("*"))
                    {
                        display = previous;
                        hideFrom = pair.openLine;
                        displayLine = this.text.get(previous).text;
                        endColumn = displayLine.length();
                    }
                }
            }
            else
            {
                String trimmed = line.trim();

                if (trimmed.startsWith("}"))
                {
                    int close = line.indexOf('}');
                    String after = line.substring(close + 1).trim();

                    if (isChainedKeyword(after))
                    {
                        prefix = close + 1;

                        while (prefix < line.length() && Character.isWhitespace(line.charAt(prefix)))
                        {
                            prefix += 1;
                        }
                    }
                }
            }

            endColumn = Math.min(endColumn, displayLine.length());

            while (endColumn > prefix && Character.isWhitespace(displayLine.charAt(endColumn - 1)))
            {
                endColumn -= 1;
            }

            if (hideTo < hideFrom)
            {
                continue;
            }

            Fold fold = new Fold(display, hideFrom, hideTo, prefix, endColumn, this.text.get(display));
            Fold current = ranges.get(display);

            if (current == null || hideTo > current.hideTo)
            {
                ranges.put(display, fold);
            }
        }

        this.foldableRanges = ranges;

        return ranges;
    }

    private void drawFoldArrow(int x, int y, boolean folded, int color)
    {
        if (folded)
        {
            for (int row = 0; row < 5; row++)
            {
                int width = row == 0 || row == 4 ? 1 : (row == 1 || row == 3 ? 2 : 3);

                GuiDraw.drawRect(x, y + row, x + width, y + row + 1, color);
            }
        }
        else
        {
            for (int row = 0; row < 3; row++)
            {
                int width = 5 - row * 2;

                GuiDraw.drawRect(x + row, y + row, x + row + width, y + row + 1, color);
            }
        }
    }

    private void drawFoldArrows(GuiContext context)
    {
        boolean hover = context.mouseX >= this.area.x && context.mouseX < this.area.x + this.getShiftX();

        if (hover)
        {
            Map<Integer, Fold> foldable = this.getFoldableRanges();

            for (Map.Entry<Integer, Integer> entry : this.lineYs.entrySet())
            {
                if (!foldable.containsKey(entry.getKey()))
                {
                    continue;
                }

                Integer y = entry.getValue();
                boolean folded = this.foldRanges.containsKey(entry.getKey());
                int color = folded ? 0xFFD4D4D4 : 0xFF8A8A8A;

                this.drawFoldArrow(this.area.x + 3, y + 3, folded, color);
                this.foldArrowY.put(entry.getKey(), y + 3);
            }

            for (Integer start : this.foldRanges.keySet())
            {
                if (this.foldArrowY.containsKey(start))
                {
                    continue;
                }

                Integer y = this.lineYs.get(start);

                if (y != null)
                {
                    this.drawFoldArrow(this.area.x + 3, y + 3, true, 0xFFD4D4D4);
                    this.foldArrowY.put(start, y + 3);
                }
            }
        }
        else
        {
            for (Integer start : this.foldRanges.keySet())
            {
                Integer y = this.lineYs.get(start);

                if (y == null)
                {
                    continue;
                }

                this.drawFoldArrow(this.area.x + 3, y + 3, true, 0xFFD4D4D4);
                this.foldArrowY.put(start, y + 3);
            }
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        this.diagnosticTops.clear();
        this.diagnosticBottoms.clear();
        this.diagnosticWaves.clear();
        this.currentLineTop = -1;
        this.currentLineBottom = -1;
        this.lineYs.clear();
        this.foldArrowY.clear();

        if (this.unusedDirty)
        {
            this.unusedDirty = false;
            this.updateUnusedVariables();
        }

        if (this.validator != null && this.validationDirty)
        {
            this.validationDirty = false;
            this.validator.run();
        }

        super.draw(context);
        this.drawErrorTooltip(context);
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (!this.isFocused())
        {
            return super.keyTyped(context);
        }

        if (context.keyCode == Keyboard.KEY_SPACE && GuiUtils.isCtrlKeyDown())
        {
            this.updateAutocomplete();

            return true;
        }

        if (this.isSelected())
        {
            if (context.typedChar != 0)
            {
                if (this.pendingWrapInput && context.typedChar == this.pendingWrapChar && System.currentTimeMillis() <= this.pendingWrapUntil)
                {
                    this.pendingWrapInput = false;

                    return true;
                }

                this.pendingWrapInput = false;

                if (this.moveOutOfWrappedSelection(context.typedChar))
                {
                    return true;
                }

                String[] pair = getWrapPair(context.typedChar);

                if (pair != null)
                {
                    this.wrapSelection(pair[0], pair[1]);

                    return true;
                }
            }
            else
            {
                /* Some keyboard layouts/IMEs don't deliver the shifted
                 * character to charTyped, so fall back to the physical key. */
                boolean shift = mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown();
                char typed = getWrapKeyChar(context.keyCode, shift);

                if (typed != 0 && this.moveOutOfWrappedSelection(typed))
                {
                    this.pendingWrapInput = true;
                    this.pendingWrapChar = typed;
                    this.pendingWrapUntil = System.currentTimeMillis() + 250;

                    return true;
                }

                String[] pair = typed == 0 ? null : getWrapPair(typed);

                if (pair != null)
                {
                    this.wrapSelection(pair[0], pair[1]);
                    this.pendingWrapInput = true;
                    this.pendingWrapChar = typed;
                    this.pendingWrapUntil = System.currentTimeMillis() + 250;

                    return true;
                }
            }
        }

        if (this.autocompleteVisible)
        {
            int size = this.autocomplete.size();

            if (context.keyCode == Keyboard.KEY_UP)
            {
                this.autocompleteIndex = (this.autocompleteIndex - 1 + size) % size;
                this.ensureAutocompleteScroll();

                return true;
            }
            else if (context.keyCode == Keyboard.KEY_DOWN)
            {
                this.autocompleteIndex = (this.autocompleteIndex + 1) % size;
                this.ensureAutocompleteScroll();

                return true;
            }
            else if (context.keyCode == Keyboard.KEY_RETURN || context.keyCode == Keyboard.KEY_TAB)
            {
                this.applyAutocomplete();

                return true;
            }
            else if (context.keyCode == Keyboard.KEY_ESCAPE)
            {
                this.hideAutocomplete();

                return true;
            }
            else if (context.keyCode == Keyboard.KEY_LEFT || context.keyCode == Keyboard.KEY_RIGHT
                    || context.keyCode == Keyboard.KEY_HOME || context.keyCode == Keyboard.KEY_END)
            {
                this.hideAutocomplete();
            }
        }

        boolean handled = super.keyTyped(context);

        if (context.keyCode == Keyboard.KEY_BACK || context.keyCode == Keyboard.KEY_DELETE)
        {
            this.updateAutocomplete();
        }
        else if (isWordChar(context.typedChar) || context.typedChar == '.')
        {
            this.updateAutocomplete();
        }
        else if (context.typedChar != 0)
        {
            this.hideAutocomplete();
        }

        return handled;
    }

    private void updateAutocomplete()
    {
        String prefix = this.getAutocompletePrefix();

        if (prefix.isEmpty() && this.getAutocompleteType() == null && !this.isMemberAccess())
        {
            this.hideAutocomplete();

            return;
        }

        List<Completion> suggestions = this.collectSuggestions(prefix);

        if (suggestions.isEmpty())
        {
            this.hideAutocomplete();

            return;
        }

        if (!this.autocompleteVisible || !prefix.equals(this.autocompletePrefix))
        {
            this.autocompleteIndex = 0;
            this.autocompleteScroll = 0;
        }

        this.autocomplete = suggestions;
        this.autocompletePrefix = prefix;
        this.autocompleteVisible = true;
    }

    private void hideAutocomplete()
    {
        this.autocompleteVisible = false;
        this.autocompleteIndex = 0;
        this.autocompleteScroll = 0;
    }

    private void ensureAutocompleteScroll()
    {
        if (this.autocompleteIndex < this.autocompleteScroll)
        {
            this.autocompleteScroll = this.autocompleteIndex;
        }
        else if (this.autocompleteIndex >= this.autocompleteScroll + AUTOCOMPLETE_ROWS)
        {
            this.autocompleteScroll = this.autocompleteIndex - AUTOCOMPLETE_ROWS + 1;
        }
    }

    private void applyAutocomplete()
    {
        if (this.autocomplete.isEmpty() || this.autocompleteIndex < 0 || this.autocompleteIndex >= this.autocomplete.size())
        {
            this.hideAutocomplete();

            return;
        }

        Completion completion = this.autocomplete.get(this.autocompleteIndex);
        String line = this.text.get(this.cursor.line).text;
        int start = Math.max(0, Math.min(this.cursor.offset, line.length()));
        int end = start;

        while (start > 0 && isWordChar(line.charAt(start - 1)))
        {
            start -= 1;
        }

        while (end < line.length() && isWordChar(line.charAt(end)))
        {
            end += 1;
        }

        boolean hasParenthesis = end < line.length() && line.charAt(end) == '(';
        boolean addParenthesis = completion.isMethod() && !hasParenthesis;
        String insertion = completion.name + (addParenthesis ? "()" : "");

        this.selection.set(this.cursor.line, start);
        this.cursor.offset = end;
        this.pasteText(insertion);

        if (addParenthesis)
        {
            this.moveCursor(-1, 0);
        }
        else if (completion.isMethod() && hasParenthesis && end + 1 < line.length() && line.charAt(end + 1) == ')')
        {
            this.moveCursor(1, 0);
        }

        this.hideAutocomplete();

        if (this.autocompleteCallback != null)
        {
            this.autocompleteCallback.accept(this.getText());
        }
    }

    private void drawAutocomplete(GuiContext context)
    {
        if (!this.autocompleteVisible || this.autocomplete.isEmpty() || !this.isFocused())
        {
            return;
        }

        int size = this.autocomplete.size();
        int rows = Math.min(AUTOCOMPLETE_ROWS, size);
        int contentWidth = AUTOCOMPLETE_MIN_WIDTH;

        for (int i = 0; i < size; i++)
        {
            contentWidth = Math.max(contentWidth, this.getCompletionWidth(this.autocomplete.get(i)));
        }

        int room = Math.max(140, this.area.w - 12);
        int scrollbar = size > AUTOCOMPLETE_ROWS ? 6 : 0;
        int listWidth = Math.min(contentWidth + 10 + scrollbar, room);

        int height = rows * AUTOCOMPLETE_ROW_HEIGHT + 8;

        Vector2d cursor = this.getCursorPosition(this.cursor);
        int x = this.area.x + this.padding + (int) cursor.x + 4;
        int y = this.area.y + this.padding + (int) cursor.y + this.lineHeight + 2;

        if (x + listWidth > this.area.ex() - 4)
        {
            int left = this.area.x + this.padding + (int) cursor.x - listWidth - 4;

            x = left >= this.area.x + 4 ? left : this.area.ex() - 4 - listWidth;
        }

        x = Math.max(this.area.x + 4, x);

        if (y + height > this.area.ey() - 4)
        {
            int above = this.area.y + this.padding + (int) cursor.y - height - 2;

            y = above >= this.area.y + 4 ? above : this.area.ey() - 4 - height;
        }

        y = Math.max(this.area.y + 4, y);

        this.autocompleteX = x;
        this.autocompleteY = y;
        this.autocompleteWidth = listWidth;
        this.autocompleteHeight = height;

        GuiDraw.drawRect(x - 3, y - 3, x + listWidth + 3, y + height + 3, 0x20000000);
        GuiDraw.drawRect(x - 2, y - 2, x + listWidth + 2, y + height + 2, 0x40000000);
        GuiDraw.drawRect(x - 1, y - 1, x + listWidth + 1, y + height + 1, 0x60000000);

        GuiDraw.drawRect(x, y, x + listWidth, y + height, 0xF21A1C20);
        GuiDraw.drawRect(x, y, x + listWidth, y + 1, 0xFF4D5560);
        GuiDraw.drawRect(x, y + height - 1, x + listWidth, y + height, 0xFF101216);
        GuiDraw.drawRect(x, y, x + 1, y + height, 0xFF2A2E35);
        GuiDraw.drawRect(x + listWidth - 1, y, x + listWidth, y + height, 0xFF2A2E35);
        GuiDraw.drawHorizontalGradientRect(x + 1, y + 1, x + listWidth - 1, y + 2, 0xFF4E8DF5, 0xFFA46CF4);

        boolean hover = this.isInsideAutocomplete(context.mouseX, context.mouseY);

        for (int i = 0; i < rows; i++)
        {
            int index = this.autocompleteScroll + i;

            if (index >= size)
            {
                break;
            }

            Completion completion = this.autocomplete.get(index);
            int rowY = y + 4 + i * AUTOCOMPLETE_ROW_HEIGHT;
            boolean selected = index == this.autocompleteIndex;
            boolean rowHover = hover
                    && context.mouseX >= x && context.mouseX < x + listWidth
                    && context.mouseY >= rowY && context.mouseY < rowY + AUTOCOMPLETE_ROW_HEIGHT;

            if (selected)
            {
                GuiDraw.drawHorizontalGradientRect(x + 1, rowY, x + listWidth - 1, rowY + AUTOCOMPLETE_ROW_HEIGHT, 0xFF2E537F, 0xFF213C5C);
                GuiDraw.drawRect(x + 1, rowY, x + 3, rowY + AUTOCOMPLETE_ROW_HEIGHT, 0xFF66A9FF);
            }
            else if (rowHover)
            {
                GuiDraw.drawRect(x + 1, rowY, x + listWidth - 1, rowY + AUTOCOMPLETE_ROW_HEIGHT, 0x16FFFFFF);
            }

            int badgeColor = getKindColor(completion.kind);
            int badgeY = rowY + (AUTOCOMPLETE_ROW_HEIGHT - 12) / 2;

            GuiDraw.drawRect(x + 7, badgeY, x + 19, badgeY + 12, 0xFF101318);
            GuiDraw.drawRect(x + 8, badgeY + 1, x + 18, badgeY + 11, badgeColor);

            String badge = getKindLetter(completion.kind);

            GuiDraw.drawString(this.font, badge, x + 13 - this.font.getWidth(badge) / 2, badgeY + 2, 0xFF101318, false);

            int textX = x + 25;
            int textRight = x + listWidth - 9;
            int nameColor = selected ? 0xFFFFFFFF : (completion.kind == KIND_METHOD ? 0xFFDCE6F2 : getKindColor(completion.kind));
            int argumentColor = selected ? 0xFFD7E2F0 : 0xFF8E99A8;
            String arguments = completion.getArguments();
            String overloads = completion.overloads > 1 ? " +" + completion.overloads : "";
            int returnsWidth = completion.returns == null || completion.returns.isEmpty() ? 0 : this.font.getWidth(completion.returns);
            int returnX = textRight - returnsWidth;
            boolean showReturns = returnsWidth > 0 && returnX > textX + 60;
            int rightLimit = showReturns ? returnX - 8 : textRight;
            int nameWidth = this.font.getWidth(completion.name);
            int nameSpace = rightLimit - textX;

            if (nameSpace > 0)
            {
                if (nameWidth > nameSpace)
                {
                    GuiDraw.drawString(this.font, this.font.trimToWidth(completion.name, nameSpace), textX, rowY + 6, nameColor, false);
                }
                else
                {
                    GuiDraw.drawString(this.font, completion.name, textX, rowY + 6, nameColor, false);

                    int argumentX = textX + nameWidth;
                    int argumentSpace = rightLimit - argumentX;

                    if (!arguments.isEmpty() && argumentSpace > 0)
                    {
                        int argumentsWidth = this.font.getWidth(arguments);

                        if (argumentsWidth > argumentSpace)
                        {
                            GuiDraw.drawString(this.font, this.font.trimToWidth(arguments, argumentSpace), argumentX, rowY + 6, argumentColor, false);
                        }
                        else
                        {
                            GuiDraw.drawString(this.font, arguments, argumentX, rowY + 6, argumentColor, false);
                            argumentX += argumentsWidth;

                            if (!overloads.isEmpty() && argumentX + 2 + this.font.getWidth(overloads) <= rightLimit)
                            {
                                GuiDraw.drawString(this.font, overloads, argumentX + 2, rowY + 6, 0xFFE7B269, false);
                            }
                        }
                    }
                    else if (!overloads.isEmpty() && argumentX + this.font.getWidth(overloads) <= rightLimit)
                    {
                        GuiDraw.drawString(this.font, overloads, argumentX, rowY + 6, 0xFFE7B269, false);
                    }
                }
            }

            if (showReturns)
            {
                GuiDraw.drawString(this.font, completion.returns, returnX, rowY + 6, selected ? 0xFF9FC9F5 : 0xFF6F9ED0, false);
            }

            if (i < rows - 1)
            {
                GuiDraw.drawRect(x + 6, rowY + AUTOCOMPLETE_ROW_HEIGHT - 1, x + listWidth - 6, rowY + AUTOCOMPLETE_ROW_HEIGHT, 0x12FFFFFF);
            }
        }

        if (size > AUTOCOMPLETE_ROWS)
        {
            int trackX = x + listWidth - 4;
            int trackTop = y + 6;
            int trackBottom = y + height - 6;
            int trackHeight = trackBottom - trackTop;

            GuiDraw.drawRect(trackX, trackTop, trackX + 2, trackBottom, 0x22FFFFFF);

            int thumbHeight = Math.max(10, (int) (trackHeight * (float) AUTOCOMPLETE_ROWS / size));
            int thumbTop = trackTop + (int) ((trackHeight - thumbHeight) * (this.autocompleteScroll / (float) Math.max(1, size - AUTOCOMPLETE_ROWS)));

            GuiDraw.drawRect(trackX, thumbTop, trackX + 2, thumbTop + thumbHeight, 0xAA7FA8D8);
        }
    }

    private int getCompletionWidth(Completion completion)
    {
        int width = 25 + this.font.getWidth(completion.name);
        String arguments = completion.getArguments();

        if (!arguments.isEmpty())
        {
            width += this.font.getWidth(arguments) + 2;
        }

        if (completion.overloads > 1)
        {
            width += this.font.getWidth(" +" + completion.overloads) + 2;
        }

        if (completion.returns != null && !completion.returns.isEmpty())
        {
            width += this.font.getWidth(completion.returns) + 16;
        }

        return width;
    }

    private static DocMethod findDocMethod(boolean client, String owner, String name)
    {
        String key = (client ? "client:" : "server:") + owner + "#" + name;

        if (completionDocMethods.containsKey(key))
        {
            return completionDocMethods.get(key);
        }

        DocMethod method = null;

        try
        {
            Docs docs = completionDocs.get(client);

            if (docs == null)
            {
                docs = GuiDocumentationOverlayPanel.getDocs(client);
                completionDocs.put(client, docs);
            }

            DocClass docClass = docs.getClass(owner);

            if (docClass != null)
            {
                method = docClass.getMethod(name);
            }
        }
        catch (Throwable ignored)
        {}

        completionDocMethods.put(key, method);

        return method;
    }

    private static int getKindColor(int kind)
    {
        if (kind == KIND_METHOD)
        {
            return 0xFF5B9BF8;
        }

        if (kind == KIND_KEYWORD)
        {
            return 0xFFB07CE8;
        }

        if (kind == KIND_VALUE)
        {
            return 0xFFE5A33D;
        }

        return 0xFF5EAED6;
    }

    private static String getKindLetter(int kind)
    {
        if (kind == KIND_METHOD)
        {
            return "M";
        }

        if (kind == KIND_KEYWORD)
        {
            return "K";
        }

        if (kind == KIND_VALUE)
        {
            return "V";
        }

        return "W";
    }

    private boolean isInsideAutocomplete(int mouseX, int mouseY)
    {
        return this.autocompleteVisible
                && mouseX >= this.autocompleteX && mouseX < this.autocompleteX + this.autocompleteWidth
                && mouseY >= this.autocompleteY && mouseY < this.autocompleteY + this.autocompleteHeight;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.autocompleteVisible && context.mouseButton == 0 && this.isInsideAutocomplete(context.mouseX, context.mouseY))
        {
            if (context.mouseX < this.autocompleteX + this.autocompleteWidth)
            {
                int row = (context.mouseY - (this.autocompleteY + 4)) / AUTOCOMPLETE_ROW_HEIGHT;
                int rows = Math.min(AUTOCOMPLETE_ROWS, this.autocomplete.size());

                if (row >= 0 && row < rows && context.mouseY >= this.autocompleteY + 4)
                {
                    int index = this.autocompleteScroll + row;

                    if (index >= 0 && index < this.autocomplete.size())
                    {
                        this.autocompleteIndex = index;
                        this.applyAutocomplete();
                    }
                }
            }

            return true;
        }

        if (this.autocompleteVisible)
        {
            this.hideAutocomplete();
        }

        if (this.handleFoldClick(context))
        {
            return true;
        }

        boolean handled = super.mouseClicked(context);

        if (handled && this.isFocused())
        {
            this.updateAutocomplete();
        }

        return handled;
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (this.autocompleteVisible && this.isInsideAutocomplete(context.mouseX, context.mouseY))
        {
            int size = this.autocomplete.size();
            int maxScroll = Math.max(0, size - AUTOCOMPLETE_ROWS);

            if (size == 0)
            {
                return true;
            }

            if (context.mouseWheel > 0)
            {
                this.autocompleteIndex = Math.min(size - 1, this.autocompleteIndex + 1);
            }
            else if (context.mouseWheel < 0)
            {
                this.autocompleteIndex = Math.max(0, this.autocompleteIndex - 1);
            }

            this.ensureAutocompleteScroll();
            this.autocompleteScroll = Math.max(0, Math.min(maxScroll, this.autocompleteScroll));

            return true;
        }

        return super.mouseScrolled(context);
    }

    private String getAutocompletePrefix()
    {
        if (!this.hasLine(this.cursor.line))
        {
            return "";
        }

        String line = this.text.get(this.cursor.line).text;
        int index = Math.max(0, Math.min(this.cursor.offset, line.length()));
        int start = index;

        while (start > 0 && isWordChar(line.charAt(start - 1)))
        {
            start -= 1;
        }

        return line.substring(start, index);
    }

    private boolean isMemberAccess()
    {
        if (!this.hasLine(this.cursor.line))
        {
            return false;
        }

        String line = this.text.get(this.cursor.line).text;
        int start = Math.max(0, Math.min(this.cursor.offset, line.length()));

        while (start > 0 && isWordChar(line.charAt(start - 1)))
        {
            start -= 1;
        }

        return start > 0 && line.charAt(start - 1) == '.';
    }

    private List<Completion> collectSuggestions(String prefix)
    {
        String type = this.getAutocompleteType();
        Map<String, Completion> words = new LinkedHashMap<String, Completion>();

        if (type != null)
        {
            for (Completion completion : getCompletionsForType(type, this.autocompleteClient))
            {
                words.putIfAbsent(completion.name, completion);
            }
        }
        else
        {
            boolean member = this.isMemberAccess();

            if (member)
            {
                for (String method : JS_MEMBER_METHODS)
                {
                    words.putIfAbsent(method, new Completion(method, "", null, "JavaScript", KIND_METHOD, 1));
                }

                for (String value : JS_MEMBER_VALUES)
                {
                    words.putIfAbsent(value, new Completion(value, "", null, "JavaScript", KIND_VALUE, 1));
                }
            }
            else
            {
                for (String keyword : JS_KEYWORDS)
                {
                    words.putIfAbsent(keyword, new Completion(keyword, "", null, "JavaScript", KIND_KEYWORD, 1));
                }

                words.putIfAbsent("mappet", new Completion("mappet", "", null, "Mappet", KIND_VALUE, 1));
                words.putIfAbsent("c", new Completion("c", "", null, "Script event", KIND_VALUE, 1));

                for (String method : JS_GLOBAL_METHODS)
                {
                    words.putIfAbsent(method, new Completion(method, "", null, "JavaScript", KIND_METHOD, 1));
                }

                /* Built-in constructors and constants are kept at the bottom of
                 * the list so they don't push out keywords and local names. */
                for (String value : JS_GLOBAL_VALUES)
                {
                    words.putIfAbsent(value, new Completion(value, "", null, JS_GLOBAL_OWNER, KIND_VALUE, 1));
                }

                if (this.autocompleteClient && IconRegistry.icons != null)
                {
                    for (String icon : IconRegistry.icons.keySet())
                    {
                        words.putIfAbsent(icon, new Completion(icon, "", null, "Mappet icon", KIND_VALUE, 1));
                    }
                }

                for (String variable : this.collectDeclaredVariables().keySet())
                {
                    words.putIfAbsent(variable, new Completion(variable, "", null, "Local variable", KIND_VALUE, 1));
                }

                for (Completion completion : this.collectImportCompletions())
                {
                    words.putIfAbsent(completion.name, completion);
                }

                for (String line : this.getCodeLines())
                {
                    Matcher matcher = WORD_PATTERN.matcher(line);

                    while (matcher.find())
                    {
                        int start = matcher.start();

                        if (start > 0 && line.charAt(start - 1) == '.')
                        {
                            continue;
                        }

                        String word = matcher.group();

                        words.putIfAbsent(word, new Completion(word, "", null, "This script", KIND_WORD, 1));
                    }
                }
            }
        }

        List<Completion> suggestions = new ArrayList<Completion>();

        for (Completion completion : words.values())
        {
            if (!completion.name.regionMatches(true, 0, prefix, 0, prefix.length()))
            {
                continue;
            }

            suggestions.add(completion);
        }

        suggestions.sort(new Comparator<Completion>()
        {
            @Override
            public int compare(Completion a, Completion b)
            {
                boolean exactA = !prefix.isEmpty() && a.name.equalsIgnoreCase(prefix);
                boolean exactB = !prefix.isEmpty() && b.name.equalsIgnoreCase(prefix);

                if (exactA != exactB)
                {
                    return exactA ? -1 : 1;
                }

                boolean globalA = a.owner.equals(JS_GLOBAL_OWNER);
                boolean globalB = b.owner.equals(JS_GLOBAL_OWNER);

                if (globalA != globalB)
                {
                    return globalA ? 1 : -1;
                }

                boolean caseA = !prefix.isEmpty() && a.name.startsWith(prefix);
                boolean caseB = !prefix.isEmpty() && b.name.startsWith(prefix);

                if (caseA != caseB)
                {
                    return caseA ? -1 : 1;
                }

                int kindA = getCompletionPriority(a);
                int kindB = getCompletionPriority(b);

                if (kindA != kindB)
                {
                    return kindA - kindB;
                }

                return a.name.compareToIgnoreCase(b.name);
            }
        });

        return suggestions.size() > 100 ? new ArrayList<Completion>(suggestions.subList(0, 100)) : suggestions;
    }

    private static int getCompletionPriority(Completion completion)
    {
        if (completion.owner.equals(JS_GLOBAL_OWNER))
        {
            return 10;
        }

        if (completion.owner.equals("Mappet") || completion.owner.equals("Script event"))
        {
            return 0;
        }

        return getKindPriority(completion.kind) + 1;
    }

    private List<Completion> collectImportCompletions()
    {
        List<Completion> completions = new ArrayList<Completion>();

        if (this.importResolver == null)
        {
            return completions;
        }

        this.collectImportCompletions(this.getText(), new HashSet<String>(), completions);

        return completions;
    }

    private void collectImportCompletions(String code, Set<String> visited, List<Completion> completions)
    {
        for (ScriptImportResolver.ImportStatement statement : ScriptImportResolver.parseImports(code))
        {
            if (statement.id == null || !visited.add(statement.id))
            {
                continue;
            }

            String imported = this.importResolver.apply(statement.id);

            if (imported == null)
            {
                continue;
            }

            for (ScriptImportResolver.Symbol symbol : ScriptImportResolver.collectSymbols(imported, statement.id))
            {
                if (symbol.function)
                {
                    completions.add(new Completion(symbol.name, symbol.arguments, null, statement.id, KIND_METHOD, 1));
                }
                else
                {
                    completions.add(new Completion(symbol.name, "", null, statement.id, KIND_VALUE, 1));
                }
            }

            this.collectImportCompletions(imported, visited, completions);
        }
    }

    private static int getKindPriority(int kind)
    {
        if (kind == KIND_KEYWORD)
        {
            return 0;
        }

        if (kind == KIND_METHOD)
        {
            return 1;
        }

        if (kind == KIND_VALUE)
        {
            return 2;
        }

        return 3;
    }

    private String getAutocompleteType()
    {
        String prefix = this.getAutocompletePrefix();

        if (!this.hasLine(this.cursor.line))
        {
            return null;
        }

        String line = this.text.get(this.cursor.line).text;
        int dot = Math.max(0, Math.min(this.cursor.offset, line.length())) - prefix.length() - 1;

        if (dot < 0 || dot >= line.length() || line.charAt(dot) != '.')
        {
            return null;
        }

        Matcher chainMatcher = CHAIN_PATTERN.matcher(line.substring(0, dot));
        String chain = null;

        while (chainMatcher.find())
        {
            chain = chainMatcher.group(1);
        }

        return chain == null ? null : this.resolveChainType(chain, new HashSet<String>());
    }

    private String resolveChainType(String chain, Set<String> visited)
    {
        Matcher segmentMatcher = SEGMENT_PATTERN.matcher(chain);
        String type = null;
        int index = 0;

        while (segmentMatcher.find())
        {
            String name = segmentMatcher.group(1);

            if (index == 0)
            {
                if (name.equals("c"))
                {
                    type = this.autocompleteClient ? CLIENT_EVENT : SERVER_EVENT;
                }
                else if (name.equals("mappet"))
                {
                    type = this.autocompleteClient ? CLIENT_SCRIPT_FACTORY : SCRIPT_FACTORY;
                }
                else
                {
                    if (!visited.add(name))
                    {
                        return null;
                    }

                    String initializer = this.findVariableInitializer(name);

                    if (initializer == null)
                    {
                        return null;
                    }

                    type = this.resolveChainType(initializer, visited);
                }
            }
            else
            {
                type = getReturnType(type, name);
            }

            if (type == null)
            {
                return null;
            }

            index += 1;
        }

        return index > 0 ? type : null;
    }

    private String findVariableInitializer(String name)
    {
        Pattern pattern = Pattern.compile("\\b(?:var|let|const)\\s+" + Pattern.quote(name) + "\\s*=\\s*([^;]+)");

        for (int i = Math.min(this.cursor.line, this.text.size() - 1); i >= 0; i--)
        {
            Matcher matcher = pattern.matcher(this.text.get(i).text);

            if (matcher.find())
            {
                return matcher.group(1).trim();
            }
        }

        return null;
    }

    private static List<Completion> getCompletionsForType(String type, boolean client)
    {
        String key = (client ? "client:" : "server:") + type;
        List<Completion> completions = typeCompletions.get(key);

        if (completions != null)
        {
            return completions;
        }

        Map<String, List<Method>> groups = collectMethods(new String[] {type});

        completions = new ArrayList<Completion>();

        for (Map.Entry<String, List<Method>> entry : groups.entrySet())
        {
            Method representative = getRepresentative(entry.getValue());

            completions.add(buildMethodCompletion(entry.getKey(), representative, countOverloads(entry.getValue()), client));
        }

        typeCompletions.put(key, completions);

        return completions;
    }

    private static Map<String, List<Method>> collectMethods(String[] classes)
    {
        Map<String, List<Method>> groups = new LinkedHashMap<String, List<Method>>();

        for (String name : classes)
        {
            try
            {
                for (Method method : Class.forName(name).getMethods())
                {
                    if (method.getDeclaringClass() == Object.class || method.isSynthetic() || method.isBridge())
                    {
                        continue;
                    }

                    List<Method> methods = groups.get(method.getName());

                    if (methods == null)
                    {
                        methods = new ArrayList<Method>();
                        groups.put(method.getName(), methods);
                    }

                    methods.add(method);
                }
            }
            catch (Throwable ignored)
            {}
        }

        return groups;
    }

    private static Method getRepresentative(List<Method> methods)
    {
        Method representative = methods.get(0);

        for (Method method : methods)
        {
            if (method.getParameterCount() < representative.getParameterCount())
            {
                representative = method;
            }
        }

        return representative;
    }

    private static int countOverloads(List<Method> methods)
    {
        Set<String> signatures = new HashSet<String>();

        for (Method method : methods)
        {
            StringBuilder signature = new StringBuilder(method.getName());

            for (Class<?> type : method.getParameterTypes())
            {
                signature.append(',').append(type.getName());
            }

            signatures.add(signature.toString());
        }

        return signatures.size();
    }

    private static Completion buildMethodCompletion(String name, Method method, int overloads, boolean client)
    {
        String owner = method.getDeclaringClass().getSimpleName();
        String arguments = buildArguments(method, owner, client);

        return new Completion(name, arguments, getReturnName(method.getReturnType()), owner, KIND_METHOD, overloads);
    }

    private static String buildArguments(Method method, String owner, boolean client)
    {
        DocMethod doc = findDocMethod(client, owner, method.getName());

        if (doc != null && doc.arguments.size() == method.getParameterCount())
        {
            StringBuilder builder = new StringBuilder();

            for (DocParameter parameter : doc.arguments)
            {
                if (builder.length() > 0)
                {
                    builder.append(", ");
                }

                String type = parameter.getType();

                if (!type.isEmpty())
                {
                    builder.append(type).append(' ');
                }

                builder.append(parameter.name);
            }

            return builder.toString();
        }

        Class<?>[] types = method.getParameterTypes();
        StringBuilder builder = new StringBuilder();

        for (Class<?> type : types)
        {
            if (builder.length() > 0)
            {
                builder.append(", ");
            }

            builder.append(getReturnName(type));
        }

        return builder.toString();
    }

    private static String getReturnName(Class<?> type)
    {
        if (type == void.class)
        {
            return null;
        }

        if (type.isArray())
        {
            String component = getReturnName(type.getComponentType());

            return component == null ? null : component + "[]";
        }

        return type.getSimpleName();
    }

    private String getReturnType(String type, String method)
    {
        /* Event subjects can be players or other entities. Player wrappers
         * extend entity wrappers, so suggesting player methods also keeps all
         * entity methods available. */
        if ((type.equals(CLIENT_EVENT) || type.equals(SERVER_EVENT))
            && (method.equals("getSubject") || method.equals("getObject")))
        {
            return type.equals(CLIENT_EVENT) ? CLIENT_PLAYER : SERVER_PLAYER;
        }

        Map<String, String> returns = typeReturns.get(type);

        if (returns == null)
        {
            returns = new HashMap<String, String>();

            try
            {
                for (Method candidate : Class.forName(type).getMethods())
                {
                    Class<?> returnType = candidate.getReturnType();

                    if (candidate.getDeclaringClass() == Object.class || returnType == void.class || returnType == Object.class
                            || returnType.isPrimitive() || returnType.isArray())
                    {
                        continue;
                    }

                    returns.put(candidate.getName(), returnType.getName());
                }
            }
            catch (Throwable ignored)
            {}

            typeReturns.put(type, returns);
        }

        return returns.get(method);
    }

    private SignatureHelp getSignatureHelp()
    {
        if (!this.isFocused() || !this.hasLine(this.cursor.line))
        {
            return null;
        }

        List<String> codeLines = this.getCodeLines();

        if (this.cursor.line >= codeLines.size())
        {
            return null;
        }

        String line = codeLines.get(this.cursor.line);
        int offset = Math.max(0, Math.min(this.cursor.offset, line.length()));
        int[] open = findOpenParenthesis(codeLines, this.cursor.line, offset);

        if (open == null)
        {
            return null;
        }

        String openLine = codeLines.get(open[0]);
        int openOffset = open[1];
        int nameEnd = openOffset - 1;

        while (nameEnd >= 0 && Character.isWhitespace(openLine.charAt(nameEnd)))
        {
            nameEnd -= 1;
        }

        int nameStart = nameEnd;

        while (nameStart >= 0 && isWordChar(openLine.charAt(nameStart)))
        {
            nameStart -= 1;
        }

        if (nameEnd <= nameStart)
        {
            return null;
        }

        String name = openLine.substring(nameStart + 1, nameEnd + 1);
        int dot = nameStart;

        while (dot >= 0 && Character.isWhitespace(openLine.charAt(dot)))
        {
            dot -= 1;
        }

        if (dot < 0 || openLine.charAt(dot) != '.')
        {
            return null;
        }

        String receiver = getReceiverExpression(codeLines, open[0], dot);

        if (receiver.isEmpty())
        {
            return null;
        }

        Matcher chainMatcher = CHAIN_PATTERN.matcher(receiver);
        String chain = null;

        while (chainMatcher.find())
        {
            chain = chainMatcher.group(1);
        }

        if (chain == null)
        {
            return null;
        }

        String owner = this.resolveChainType(chain, new HashSet<String>());

        if (owner == null)
        {
            return null;
        }

        List<Method> methods = getMethodsForName(owner, name);

        if (methods.isEmpty())
        {
            return null;
        }

        int argument = countArguments(codeLines, open[0], openOffset, this.cursor.line, offset);
        Method method = chooseMethod(methods);

        if (method == null || method.getParameterCount() == 0)
        {
            return null;
        }

        String declaringOwner = method.getDeclaringClass().getSimpleName();
        List<String> parameters = getParameterLabels(method, declaringOwner, this.autocompleteClient);
        int current = argument < parameters.size() ? argument : -1;

        return new SignatureHelp(name, declaringOwner, parameters, current, countOverloads(methods), getReturnName(method.getReturnType()));
    }

    private static int[] findOpenParenthesis(List<String> lines, int lineIndex, int offset)
    {
        int depth = 0;

        for (int line = lineIndex; line >= 0; line--)
        {
            String text = lines.get(line);
            int index = line == lineIndex ? Math.min(offset, text.length()) - 1 : text.length() - 1;

            for (; index >= 0; index--)
            {
                char character = text.charAt(index);

                if (character == ')')
                {
                    depth += 1;
                }
                else if (character == '(')
                {
                    if (depth == 0)
                    {
                        return new int[] {line, index};
                    }

                    depth -= 1;
                }
            }
        }

        return null;
    }

    private static String getReceiverExpression(List<String> lines, int line, int dot)
    {
        String receiver = lines.get(line).substring(0, dot).trim();

        if (!receiver.isEmpty())
        {
            return receiver;
        }

        for (int i = line - 1; i >= 0; i--)
        {
            String text = lines.get(i).trim();

            if (text.isEmpty())
            {
                continue;
            }

            return text.startsWith(".") ? "" : text;
        }

        return "";
    }

    private static int countArguments(List<String> lines, int openLine, int openOffset, int cursorLine, int cursorOffset)
    {
        int parentheses = 0;
        int braces = 0;
        int brackets = 0;
        int arguments = 0;

        for (int line = openLine; line <= cursorLine; line++)
        {
            String text = lines.get(line);
            int start = line == openLine ? openOffset + 1 : 0;
            int end = line == cursorLine ? Math.min(cursorOffset, text.length()) : text.length();

            for (int i = start; i < end; i++)
            {
                char character = text.charAt(i);

                if (character == '(')
                {
                    parentheses += 1;
                }
                else if (character == ')' && parentheses > 0)
                {
                    parentheses -= 1;
                }
                else if (character == '{')
                {
                    braces += 1;
                }
                else if (character == '}' && braces > 0)
                {
                    braces -= 1;
                }
                else if (character == '[')
                {
                    brackets += 1;
                }
                else if (character == ']' && brackets > 0)
                {
                    brackets -= 1;
                }
                else if (character == ',' && parentheses == 0 && braces == 0 && brackets == 0)
                {
                    arguments += 1;
                }
            }
        }

        return arguments;
    }

    private static List<Method> getMethodsForName(String type, String name)
    {
        Map<String, List<Method>> groups = methodGroups.get(type);

        if (groups == null)
        {
            groups = collectMethods(new String[] {type});
            methodGroups.put(type, groups);
        }

        List<Method> methods = groups.get(name);

        return methods == null ? new ArrayList<Method>() : methods;
    }

    private static Method chooseMethod(List<Method> methods)
    {
        Method best = methods.get(0);

        for (Method method : methods)
        {
            if (method.getParameterCount() > best.getParameterCount())
            {
                best = method;
            }
        }

        return best;
    }

    private static List<String> getParameterLabels(Method method, String owner, boolean client)
    {
        List<String> labels = new ArrayList<String>();
        DocMethod doc = findDocMethodForCount(client, owner, method.getName(), method.getParameterCount());

        if (doc != null)
        {
            for (DocParameter parameter : doc.arguments)
            {
                String type = parameter.getType();

                labels.add(type.isEmpty() ? parameter.name : type + " " + parameter.name);
            }

            return labels;
        }

        for (Class<?> type : method.getParameterTypes())
        {
            String name = getReturnName(type);

            labels.add(name == null ? "?" : name);
        }

        return labels;
    }

    private static DocMethod findDocMethodForCount(boolean client, String owner, String name, int count)
    {
        try
        {
            Docs docs = completionDocs.get(client);

            if (docs == null)
            {
                docs = GuiDocumentationOverlayPanel.getDocs(client);
                completionDocs.put(client, docs);
            }

            DocClass docClass = docs.getClass(owner);

            if (docClass != null)
            {
                for (DocMethod method : docClass.methods)
                {
                    if (method.name.equals(name) && method.arguments.size() == count)
                    {
                        return method;
                    }
                }
            }
        }
        catch (Throwable ignored)
        {}

        return null;
    }

    private void drawSignatureHelp(GuiContext context)
    {
        if (!this.isFocused())
        {
            return;
        }

        SignatureHelp help = this.getSignatureHelp();

        if (help == null || help.parameters.isEmpty())
        {
            return;
        }

        String header = help.owner + "." + help.name;

        if (help.overloads > 1)
        {
            header += "  +" + (help.overloads - 1);
        }

        int room = Math.max(100, this.area.w - 8);
        int headerWidth = this.font.getWidth(header);
        int signatureWidth = 0;

        for (int i = 0; i < help.parameters.size(); i++)
        {
            if (i > 0)
            {
                signatureWidth += this.font.getWidth(", ");
            }

            signatureWidth += this.font.getWidth(help.parameters.get(i));
        }

        int width = Math.min(Math.max(headerWidth, signatureWidth) + 16, room);
        int height = 32;
        Vector2d cursor = this.getCursorPosition(this.cursor);
        int x = this.area.x + this.padding + (int) cursor.x;
        int y = this.area.y + this.padding + (int) cursor.y - height - 2;
        int below = this.area.y + this.padding + (int) cursor.y + this.lineHeight + 2;

        if (y < this.area.y + 4)
        {
            y = below;
        }

        if (x + width > this.area.ex() - 4)
        {
            x = this.area.ex() - 4 - width;
        }

        x = Math.max(this.area.x + 4, x);

        if (y + height > this.area.ey() - 4)
        {
            y = this.area.ey() - 4 - height;
        }

        y = Math.max(this.area.y + 4, y);

        GuiDraw.drawRect(x - 2, y - 2, x + width + 2, y + height + 2, 0x50000000);
        GuiDraw.drawRect(x, y, x + width, y + height, 0xF21A1C20);
        GuiDraw.drawRect(x, y, x + width, y + 1, 0xFF4D5560);
        GuiDraw.drawRect(x, y + height - 1, x + width, y + height, 0xFF101216);
        GuiDraw.drawHorizontalGradientRect(x + 1, y + 1, x + width - 1, y + 2, 0xFF4E8DF5, 0xFFA46CF4);

        GuiDraw.drawString(this.font, this.font.trimToWidth(header, width - 12), x + 6, y + 5, 0xFF7FB6E8, false);

        int textY = y + 17;
        int textX = x + 8;

        for (int i = 0; i < help.parameters.size(); i++)
        {
            if (i > 0)
            {
                String separator = ", ";

                GuiDraw.drawString(this.font, separator, textX, textY, 0xFFA7AFBA, false);
                textX += this.font.getWidth(separator);
            }

            String parameter = help.parameters.get(i);
            int parameterWidth = this.font.getWidth(parameter);
            boolean current = i == help.current;

            if (current)
            {
                GuiDraw.drawRect(textX - 2, textY - 2, textX + parameterWidth + 2, textY + 10, 0xFF2E537F);
            }

            GuiDraw.drawString(this.font, this.font.trimToWidth(parameter, Math.max(1, x + width - textX - 6)), textX, textY, current ? 0xFFFFFFFF : 0xFFA7AFBA, false);
            textX += parameterWidth;

            if (textX > x + width - 6)
            {
                break;
            }
        }
    }

    private static boolean isWordChar(char character)
    {
        return Character.isLetterOrDigit(character) || character == '_' || character == '$';
    }

    @Override
    protected HighlightedTextLine createTextLine(String line)
    {
        return new HighlightedTextLine(line);
    }

    public GuiTextEditor disableLines()
    {
        this.lines = false;

        return this;
    }

    public SyntaxHighlighter getHighlighter()
    {
        return this.highlighter;
    }

    public void setHighlighter(SyntaxHighlighter highlighter)
    {
        this.highlighter = highlighter;
    }

    public void resetHighlight()
    {
        for (HighlightedTextLine textLine : this.text)
        {
            textLine.resetSegments();
        }
    }

    @Override
    public void setText(String text)
    {
        super.setText(text);
        this.invalidateBracketPairs();

        if (this.foldRanges != null)
        {
            this.foldRanges.clear();
            this.foldArrowY.clear();
        }

        this.clearError();
        this.hideAutocomplete();
        this.unusedDirty = true;
        this.codeLinesDirty = true;
        this.validationDirty = true;

        /* It will be null before when it will get called from parent's constructor */
        this.resetHighlight();
    }

    @Override
    protected void recalculateSizes()
    {
        /* Calculate how many pixels will number lines will occupy horizontally */
        double power = Math.ceil(Math.log10(this.text.size() + 1));

        this.placements = (int) power * 6;

        super.recalculateSizes();
    }

    @Override
    protected void changedLine(int i)
    {
        this.clearError();
        this.rebindFoldRanges();
        this.unusedDirty = true;
        this.codeLinesDirty = true;
        this.validationDirty = true;

        String line = this.text.get(i).text;

        if (line.contains("/*") || line.contains("*/"))
        {
            this.changedLineAfter(i);
        }
        else
        {
            super.changedLine(i);
            this.text.get(i).resetSegments();
        }
    }

    @Override
    protected void changedLineAfter(int i)
    {
        this.clearError();
        this.rebindFoldRanges();
        this.unusedDirty = true;
        this.codeLinesDirty = true;
        this.validationDirty = true;
        super.changedLineAfter(i);

        while (i < this.text.size())
        {
            this.text.get(i).resetSegments();

            i += 1;
        }
    }

    /* Change input behavior */

    @Override
    protected String getFromChar(char typedChar)
    {
        if (
                this.wasDoubleInsert(typedChar, ')', '(') ||
                        this.wasDoubleInsert(typedChar, ']', '[') ||
                        this.wasDoubleInsert(typedChar, '}', '{') ||
                        this.wasDoubleInsert(typedChar, '"', '"') ||
                        this.wasDoubleInsert(typedChar, '\'', '\'')
        )
        {
            this.moveCursor(1, 0);

            return "";
        }

        if (typedChar == '(')
        {
            return "()";
        }
        else if (typedChar == '[')
        {
            return "[]";
        }
        else if (typedChar == '{')
        {
            return "{}";
        }
        else if (typedChar == '"')
        {
            return "\"\"";
        }
        else if (typedChar == '\'')
        {
            return "''";
        }

        return super.getFromChar(typedChar);
    }

    private boolean wasDoubleInsert(char input, char target, char supplementary)
    {
        if (input != target)
        {
            return false;
        }

        String line = this.text.get(this.cursor.line).text;

        return line.length() >= 2
                && this.cursor.offset > 0
                && this.cursor.offset < line.length()
                && line.charAt(this.cursor.offset) == target
                && line.charAt(this.cursor.offset - 1) == supplementary;
    }

    @Override
    protected void keyNewLine(TextEditUndo undo)
    {
        String line = this.text.get(this.cursor.line).text;
        boolean unwrap = line.length() >= 2
                && this.cursor.offset > 0
                && this.cursor.offset < line.length()
                && line.charAt(this.cursor.offset) == '}'
                && line.charAt(this.cursor.offset - 1) == '{';

        int indent = this.getIndent(line) + (unwrap ? 4 : 0);

        super.keyNewLine(undo);

        String margin = this.createIndent(indent);

        this.writeString(margin);
        this.cursor.offset = indent;

        undo.postText += margin;

        if (unwrap)
        {
            super.keyNewLine(undo);

            margin = this.createIndent(indent - 4);

            this.writeString(margin);
            this.cursor.line -= 1;
            this.cursor.offset = indent;

            undo.postText += margin;
        }
    }

    @Override
    protected void keyBackspace(TextEditUndo undo, boolean ctrl)
    {
        String line = this.text.get(this.cursor.line).text;

        line = this.cursor.start(line);

        if (!line.isEmpty() && line.trim().isEmpty())
        {
            int offset = 4 - line.length() % 4;

            this.startSelecting();
            this.cursor.offset -= offset;

            String deleted = this.getSelectedText();

            this.deleteSelection();
            this.deselect();

            undo.text = deleted;
        }
        else
        {
            super.keyBackspace(undo, ctrl);
        }
    }

    @Override
    protected void keyTab(TextEditUndo undo)
    {
        if (this.isSelected())
        {
            boolean shift = mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown();
            Cursor min = this.getMin();

            if (shift)
            {
                min.offset = Math.max(min.offset - 4, 0);
            }

            Cursor temp = new Cursor();
            List<String> splits = GuiMultiTextElement.splitNewlineString(this.getSelectedText());

            for (int i = 0; i < splits.size(); i++)
            {
                if (shift)
                {
                    int indent = this.getIndent(splits.get(i));

                    splits.set(i, splits.get(i).substring(Math.min(indent, 4)));
                }
                else
                {
                    splits.set(i, "    " + splits.get(i));
                }
            }

            String result = String.join("\n", splits);

            temp.copy(min);
            this.deleteSelection();
            this.writeString(result);
            this.getMin().set(min.line, splits.get(splits.size() - 1).length());
            min.copy(temp);

            if (!shift)
            {
                min.offset += 4;
            }

            undo.postText = result;
        }
        else if (mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown())
        {
            if (this.hasLine(this.cursor.line))
            {
                String line = this.text.get(this.cursor.line).text;
                int indent = this.getIndent(line);
                int remove = Math.min(indent, 4);

                if (remove > 0)
                {
                    this.text.get(this.cursor.line).set(line.substring(remove));
                    this.cursor.offset = Math.max(0, this.cursor.offset - remove);
                    this.changedLine(this.cursor.line);

                    undo.postText = "";
                }
            }
        }
        else
        {
            super.keyTab(undo);
        }
    }

    public int getIndent(int i)
    {
        if (this.hasLine(i))
        {
            return this.getIndent(this.text.get(i).text);
        }

        return 0;
    }

    public int getIndent(String line)
    {
        for (int j = 0; j < line.length(); j++)
        {
            char c = line.charAt(j);

            if (c != ' ')
            {
                return j;
            }
        }

        return line.length();
    }

    public String createIndent(int i)
    {
        StringBuilder builder = new StringBuilder();

        while (i > 0)
        {
            builder.append(' ');

            i -= 1;
        }

        return builder.toString();
    }

    /* Unused variable detection */

    private Map<String, Integer> collectDeclaredVariables()
    {
        Map<String, Integer> variables = new LinkedHashMap<String, Integer>();
        List<String> codeLines = this.getCodeLines();

        for (int i = 0; i < codeLines.size(); i++)
        {
            for (String name : getDeclaredNames(codeLines.get(i)))
            {
                variables.putIfAbsent(name, i);
            }
        }

        return variables;
    }

    private void updateUnusedVariables()
    {
        Map<String, Integer> occurrences = new HashMap<String, Integer>();
        List<String> codeLines = this.getCodeLines();

        for (String line : codeLines)
        {
            Matcher matcher = WORD_PATTERN.matcher(line);

            while (matcher.find())
            {
                String word = matcher.group();

                occurrences.put(word, occurrences.containsKey(word) ? occurrences.get(word) + 1 : 1);
            }
        }

        this.unusedLines.clear();

        for (int i = 0; i < codeLines.size(); i++)
        {
            for (String name : getDeclaredNames(codeLines.get(i)))
            {
                if (occurrences.containsKey(name) && occurrences.get(name) <= 1)
                {
                    this.unusedLines.add(i);
                }
            }
        }
    }

    /**
     * Return the script text with comments and string literals blanked out,
     * so declarations and usages inside them don't count as real code.
     */
    private List<String> getCodeLines()
    {
        if (!this.codeLinesDirty && this.codeLines != null)
        {
            return this.codeLines;
        }

        List<String> lines = new ArrayList<String>();
        boolean blockComment = false;
        char string = '\0';
        boolean escape = false;

        for (HighlightedTextLine textLine : this.text)
        {
            String line = textLine.text;
            StringBuilder builder = new StringBuilder(line.length());

            for (int i = 0; i < line.length(); i++)
            {
                char character = line.charAt(i);
                char next = i + 1 < line.length() ? line.charAt(i + 1) : '\0';

                if (blockComment)
                {
                    if (character == '*' && next == '/')
                    {
                        blockComment = false;
                        builder.append("  ");
                        i += 1;
                    }
                    else
                    {
                        builder.append(' ');
                    }

                    continue;
                }

                if (string != '\0')
                {
                    if (escape)
                    {
                        escape = false;
                    }
                    else if (character == '\\')
                    {
                        escape = true;
                    }
                    else if (character == string)
                    {
                        string = '\0';
                    }

                    builder.append(' ');

                    continue;
                }

                if (character == '/' && next == '/')
                {
                    while (builder.length() < line.length())
                    {
                        builder.append(' ');
                    }

                    break;
                }

                if (character == '/' && next == '*')
                {
                    blockComment = true;
                    builder.append("  ");
                    i += 1;

                    continue;
                }

                if (character == '\'' || character == '"' || character == '`')
                {
                    string = character;
                    builder.append(' ');

                    continue;
                }

                builder.append(character);
            }

            if (string != '`')
            {
                string = '\0';
            }

            escape = false;
            lines.add(builder.toString());
        }

        this.codeLines = lines;
        this.codeLinesDirty = false;

        return lines;
    }

    private static List<String> getDeclaredNames(String line)
    {
        List<String> names = new ArrayList<String>();
        Matcher matcher = DECL_PATTERN.matcher(line);

        while (matcher.find())
        {
            String declarations = matcher.group(1);
            int depth = 0;
            int start = 0;

            for (int i = 0; i <= declarations.length(); i++)
            {
                char character = i < declarations.length() ? declarations.charAt(i) : ';';

                if (character == '(' || character == '[' || character == '{')
                {
                    depth += 1;
                }
                else if (character == ')' || character == ']' || character == '}')
                {
                    depth = Math.max(0, depth - 1);
                }
                else if ((character == ',' || character == ';') && depth == 0)
                {
                    String part = declarations.substring(start, i).trim();
                    Matcher nameMatcher = WORD_PATTERN.matcher(part);

                    if (nameMatcher.find())
                    {
                        names.add(nameMatcher.group());
                    }

                    start = i + 1;
                }
            }
        }

        return names;
    }

    /* Replacing rendering */

    @Override
    protected void drawLineBackground(String line, int i, int nx, int ny, int height)
    {
        SyntaxStyle style = this.highlighter.getStyle();

        if (this.isFocused() && this.cursor.line == i)
        {
            int background = style.background & 0xFFFFFF;
            int r = background >> 16 & 0xFF;
            int g = background >> 8 & 0xFF;
            int b = background & 0xFF;
            int luminance = (r * 299 + g * 587 + b * 114) / 1000;
            int color = luminance < 128 ? 0x14FFFFFF : 0x12000000;

            GuiDraw.drawRect(this.area.x + this.getShiftX(), ny - 1, this.area.ex(), ny + height - 1, color);

            this.currentLineTop = ny;
            this.currentLineBottom = ny + height;
        }

        if (this.diagnostics.containsKey(i))
        {
            GuiDraw.drawRect(this.area.x + this.getShiftX(), ny - 1, this.area.ex(), ny + height - 1, 0x1AFF5555);

            int leading = leadingWhitespace(line);
            int start = Math.max(this.area.x + this.getShiftX(), nx + this.font.getWidth(line.substring(0, Math.min(leading, line.length()))));
            int end = Math.min(this.area.ex(), nx + this.font.getWidth(line));

            this.diagnosticTops.put(i, ny);
            this.diagnosticBottoms.put(i, ny + height);
            this.diagnosticWaves.put(i, new int[] {start, end});
        }

    }

    private static int brighten(int color, float amount)
    {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;

        r = (int) (r + (255 - r) * amount);
        g = (int) (g + (255 - g) * amount);
        b = (int) (b + (255 - b) * amount);

        return r << 16 | g << 8 | b;
    }

    private void drawErrorMarker(int x, int y)
    {
        for (int row = 0; row < 3; row++)
        {
            int width = row == 1 ? 3 : 1;
            int left = x - width / 2;

            GuiDraw.drawRect(left, y + row, left + width, y + row + 1, 0xFFFF5555);
        }
    }

    private void drawErrorTooltip(GuiContext context)
    {
        int mouseX = context.mouseX;
        int mouseY = context.mouseY;
        int hovered = -1;
        int lineTop = 0;
        int lineBottom = 0;

        for (Map.Entry<Integer, Integer> entry : this.diagnosticTops.entrySet())
        {
            int top = entry.getValue();
            int bottom = this.diagnosticBottoms.get(entry.getKey());

            if (mouseX >= this.area.x && mouseX < this.area.ex() && mouseY >= top && mouseY < bottom)
            {
                hovered = entry.getKey();
                lineTop = top;
                lineBottom = bottom;

                break;
            }
        }

        if (hovered < 0)
        {
            return;
        }

        if (this.autocompleteVisible && this.isInsideAutocomplete(mouseX, mouseY))
        {
            return;
        }

        List<ScriptDiagnostic> diagnostics = this.diagnostics.get(hovered);

        if (diagnostics == null || diagnostics.isEmpty())
        {
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (ScriptDiagnostic diagnostic : diagnostics)
        {
            if (builder.length() > 0)
            {
                builder.append('\n');
            }

            builder.append(diagnostic.message);
        }

        String message = builder.toString().trim();

        if (message.isEmpty())
        {
            return;
        }

        ScriptDiagnostic primary = diagnostics.get(0);
        String header = I18n.translate("mappet.gui.scripts.error.tooltip");
        String location = primary.column >= 0
                ? I18n.translate("mappet.gui.scripts.error.line_column", primary.line, primary.column)
                : I18n.translate("mappet.gui.scripts.error.line", primary.line);
        int maxWidth = Math.min(320, Math.max(120, this.area.w - 16));
        List<String> lines = GuiDraw.listFormattedStringToWidth(message, maxWidth - 12, this.font::getWidth);

        if (lines.size() > 8)
        {
            lines = new ArrayList<String>(lines.subList(0, 8));
            lines.add("...");
        }

        int width = Math.max(this.font.getWidth(header), this.font.getWidth(location));

        for (String line : lines)
        {
            width = Math.max(width, this.font.getWidth(line));
        }

        width = Math.min(maxWidth, width + 12);

        int locationHeight = this.font.fontHeight + 2;
        int height = 16 + locationHeight + lines.size() * this.font.fontHeight + 6;
        int x = mouseX + 12;

        if (x + width > this.area.ex() - 4)
        {
            x = mouseX - width - 12;
        }

        x = Math.max(this.area.x + 2, Math.min(x, this.area.ex() - width - 2));

        int y = lineBottom + 4;

        if (y + height > this.area.ey() - 4)
        {
            y = lineTop - height - 4;
        }

        y = Math.max(this.area.y + 2, Math.min(y, this.area.ey() - height - 2));

        GuiDraw.drawRect(x + 2, y + 2, x + width + 2, y + height + 2, 0x50000000);
        GuiDraw.drawRect(x, y, x + width, y + height, 0xF01E1E1E);
        GuiDraw.drawRect(x, y, x + 1, y + height, 0xFFFF5555);
        GuiDraw.drawRect(x, y, x + width, y + 1, 0xFF3C3C3C);

        GuiDraw.drawString(this.font, header, x + 6, y + 4, 0xFFFF6B6B, false);
        GuiDraw.drawString(this.font, location, x + 6, y + 15, 0xFFA7AFBA, false);

        int textY = y + 16 + locationHeight;

        for (String line : lines)
        {
            GuiDraw.drawString(this.font, line, x + 6, textY, 0xFFD4D4D4, false);
            textY += this.font.fontHeight;
        }
    }

    private static class SignatureHelp
    {
        private final String name;
        private final String owner;
        private final List<String> parameters;
        private final int current;
        private final int overloads;
        private final String returns;

        private SignatureHelp(String name, String owner, List<String> parameters, int current, int overloads, String returns)
        {
            this.name = name;
            this.owner = owner;
            this.parameters = parameters;
            this.current = current;
            this.overloads = overloads;
            this.returns = returns;
        }
    }

    private static class Completion
    {
        private final String name;
        private final String arguments;
        private final String returns;
        private final String owner;
        private final int kind;
        private final int overloads;

        private Completion(String name, String arguments, String returns, String owner, int kind, int overloads)
        {
            this.name = name;
            this.arguments = arguments;
            this.returns = returns;
            this.owner = owner;
            this.kind = kind;
            this.overloads = overloads;
        }

        private boolean isMethod()
        {
            return this.kind == KIND_METHOD;
        }

        private String getArguments()
        {
            return this.isMethod() ? "(" + this.arguments + ")" : "";
        }
    }

    private static boolean isChainedKeyword(String after)
    {
        return after.startsWith("else") || after.startsWith("catch") || after.startsWith("finally")
                || after.startsWith("while") || after.startsWith("case") || after.startsWith("default");
    }

    private static class Fold
    {
        private final int displayLine;
        private final int hideFrom;
        private final int hideTo;
        private final int prefixLength;
        private final int endColumn;
        private final HighlightedTextLine anchor;

        private Fold(int displayLine, int hideFrom, int hideTo, int prefixLength, int endColumn, HighlightedTextLine anchor)
        {
            this.displayLine = displayLine;
            this.hideFrom = hideFrom;
            this.hideTo = hideTo;
            this.prefixLength = prefixLength;
            this.endColumn = endColumn;
            this.anchor = anchor;
        }
    }

    private static class BracketPair
    {
        private final int openLine;
        private final int openColumn;
        private final int closeLine;
        private final int closeColumn;

        private BracketPair(int openLine, int openColumn, int closeLine, int closeColumn)
        {
            this.openLine = openLine;
            this.openColumn = openColumn;
            this.closeLine = closeLine;
            this.closeColumn = closeColumn;
        }
    }

    private static class Bracket
    {
        private final int line;
        private final int column;
        private final char character;

        private Bracket(int line, int column, char character)
        {
            this.line = line;
            this.column = column;
            this.character = character;
        }
    }

    private List<BracketPair> bracketPairs;

    private void invalidateBracketPairs()
    {
        this.bracketPairs = null;
        this.foldableRanges = null;
    }

    private void rebindFoldRanges()
    {
        List<HighlightedTextLine> anchors = new ArrayList<HighlightedTextLine>();

        if (this.foldRanges != null)
        {
            for (Fold fold : this.foldRanges.values())
            {
                anchors.add(fold.anchor);
            }
        }

        this.invalidateBracketPairs();

        if (this.foldRanges == null || anchors.isEmpty())
        {
            if (this.foldRanges != null)
            {
                this.foldRanges.clear();
                this.foldArrowY.clear();
            }

            return;
        }

        Map<Integer, Fold> available = this.getFoldableRanges();
        Map<Integer, Fold> rebound = new HashMap<Integer, Fold>();

        for (HighlightedTextLine anchor : anchors)
        {
            int line = -1;

            for (int i = 0; i < this.text.size(); i++)
            {
                if (this.text.get(i) == anchor)
                {
                    line = i;

                    break;
                }
            }

            Fold fold = line < 0 ? null : available.get(line);

            if (fold != null)
            {
                rebound.put(line, fold);
            }
        }

        this.foldRanges.clear();
        this.foldRanges.putAll(rebound);
        this.foldArrowY.clear();
    }

    private void ensureBracketPairs()
    {
        if (this.bracketPairs != null)
        {
            return;
        }

        this.bracketPairs = new ArrayList<BracketPair>();

        List<Bracket> stack = new ArrayList<Bracket>();
        boolean blockComment = false;
        char string = '\0';
        boolean escape = false;

        for (int i = 0; i < this.text.size(); i++)
        {
            String line = this.text.get(i).text;

            for (int c = 0; c < line.length(); c++)
            {
                char character = line.charAt(c);
                char next = c + 1 < line.length() ? line.charAt(c + 1) : '\0';

                if (blockComment)
                {
                    if (character == '*' && next == '/')
                    {
                        blockComment = false;
                        c += 1;
                    }

                    continue;
                }

                if (string != '\0')
                {
                    if (escape)
                    {
                        escape = false;
                    }
                    else if (character == '\\')
                    {
                        escape = true;
                    }
                    else if (character == string)
                    {
                        string = '\0';
                    }

                    continue;
                }

                if (character == '/' && next == '/')
                {
                    break;
                }

                if (character == '/' && next == '*')
                {
                    blockComment = true;
                    c += 1;

                    continue;
                }

                if (character == '\'' || character == '"' || character == '`')
                {
                    string = character;

                    continue;
                }

                if (character == '{' || character == '[' || character == '(')
                {
                    stack.add(new Bracket(i, c, character));
                }
                else if (character == '}' || character == ']' || character == ')')
                {
                    if (stack.isEmpty())
                    {
                        continue;
                    }

                    Bracket bracket = stack.get(stack.size() - 1);
                    boolean matches = bracket.character == '{' && character == '}'
                        || bracket.character == '[' && character == ']'
                        || bracket.character == '(' && character == ')';

                    if (!matches)
                    {
                        continue;
                    }

                    stack.remove(stack.size() - 1);
                    this.bracketPairs.add(new BracketPair(bracket.line, bracket.column, i, c));
                }
            }

            if (string != '`')
            {
                string = '\0';
            }

            escape = false;
        }
    }

    @Override
    protected void drawTextLine(String line, int i, int j, int nx, int ny)
    {
        /* Cache line number to be later rendered in drawForeground() */
        if (this.lines && j == 0)
        {
            String label = String.valueOf(i + 1);

            int x = this.area.x + this.getShiftX() - 5 - this.font.getWidth(label);

            if (this.lineNumber >= this.numbers.size())
            {
                this.numbers.add(new TextLineNumber());
            }

            TextLineNumber number = this.numbers.get(this.lineNumber);

            number.set(label, x, ny);
            number.index = i;
            this.lineNumber += 1;
        }

        /* Draw  */
        HighlightedTextLine textLine = this.text.get(i);

        if (textLine.segments == null)
        {
            textLine.setSegments(this.highlighter.parse(this.font, this.text, textLine.text, i));

            if (textLine.wrappedLines != null)
            {
                textLine.calculateWrappedSegments(this.font);
            }
        }

        List<TextSegment> segments = textLine.segments;

        if (textLine.wrappedSegments != null)
        {
            segments = j < textLine.wrappedSegments.size() ? textLine.wrappedSegments.get(j) : null;
        }

        if (segments != null)
        {
            Fold fold = this.foldRanges.get(i);
            int prefix = fold == null ? 0 : Math.min(fold.prefixLength, line.length());
            int end = fold == null ? line.length() : Math.min(fold.endColumn, line.length());
            int indent = fold != null && prefix > 0 ? leadingWhitespace(line) : 0;
            int drawX = nx + this.font.getWidth(line.substring(0, Math.min(indent, line.length())));
            int position = 0;

            for (TextSegment segment : segments)
            {
                String text = segment.text;
                int segmentStart = position;
                int segmentEnd = position + text.length();

                position = segmentEnd;

                int from = Math.max(segmentStart, prefix);
                int to = Math.min(segmentEnd, end);

                if (from < to)
                {
                    String part = text.substring(from - segmentStart, to - segmentStart);

                    GuiDraw.drawString(this.font, part, drawX, ny, segment.color, this.highlighter.getStyle().shadow);
                    drawX += this.font.getWidth(part);
                }
            }

            if (fold != null && j == textLine.getLines() - 1)
            {
                GuiDraw.drawString(this.font, " ...", drawX, ny, 0xFF9AA0A6, false);
            }

            if (this.unusedLines.contains(i))
            {
                GuiDraw.drawRect(this.area.x + this.getShiftX(), ny - 1, this.area.ex(), ny + this.lineHeight - 1, 0x66000000);
            }
        }
    }

    @Override
    protected int getShiftX()
    {
        return this.lines ? 16 + this.placements : 0;
    }

    @Override
    protected void drawBackground()
    {
        this.area.draw(0xff000000 + ColorUtils.multiplyColor(this.highlighter.getStyle().background, 0.8F));
    }

    private void drawBracketGuides()
    {
        this.ensureBracketPairs();

        if (this.bracketPairs.isEmpty() || this.text.isEmpty())
        {
            return;
        }

        int nx = this.area.x + this.padding - this.horizontal.scroll + this.getShiftX();
        int[] lineY = new int[this.text.size()];
        int y = this.area.y + this.padding - this.vertical.scroll;

        for (int i = 0; i < this.text.size(); i++)
        {
            lineY[i] = y;

            if (!this.isLineHidden(i))
            {
                y += this.text.get(i).getLines() * this.lineHeight;
            }
        }

        int color = 0x55000000 | (this.highlighter.getStyle().lineNumbers & 0xFFFFFF);
        List<Guide> guides = new ArrayList<Guide>();
        Map<Integer, List<BracketPair>> byOpenLine = new LinkedHashMap<Integer, List<BracketPair>>();

        for (BracketPair pair : this.bracketPairs)
        {
            if (pair.openLine == pair.closeLine || pair.openLine >= this.text.size() || pair.closeLine >= this.text.size()
                    || this.isLineHidden(pair.openLine) || this.isLineHidden(pair.closeLine))
            {
                continue;
            }

            List<BracketPair> pairs = byOpenLine.get(pair.openLine);

            if (pairs == null)
            {
                pairs = new ArrayList<BracketPair>();
                byOpenLine.put(pair.openLine, pairs);
            }

            pairs.add(pair);
        }

        for (Map.Entry<Integer, List<BracketPair>> entry : byOpenLine.entrySet())
        {
            int openLine = entry.getKey();
            int closeLine = openLine;
            int column = Integer.MAX_VALUE;

            /* Several brackets opening on the same line (like sendToClient({
             * ... })) get one guide under the leftmost bracket, not two
             * parallel lines shifted to the right. */
            for (BracketPair pair : entry.getValue())
            {
                column = Math.min(column, pair.openColumn);
                closeLine = Math.max(closeLine, pair.closeLine);
            }

            String line = this.text.get(openLine).text;
            int indent = leadingWhitespace(line);

            /* Brackets that sit at the start of a line anchor the guide to
             * their column. Brackets after code (getStates() {, foo({) use
             * the line indentation so the guide doesn't drift right. */
            int guideColumn = column == indent ? column : indent;
            int x = nx + this.font.getWidth(line.substring(0, Math.min(guideColumn, line.length())));
            int top = lineY[openLine] + 12;
            int bottom = lineY[closeLine] + this.lineHeight - 17;

            if (bottom > top)
            {
                guides.add(new Guide(x, top, bottom, openLine, closeLine));
            }
        }

        for (int i = 0; i < guides.size(); i++)
        {
            Guide guide = guides.get(i);
            boolean covered = false;

            for (int j = 0; j < guides.size(); j++)
            {
                if (i == j)
                {
                    continue;
                }

                Guide other = guides.get(j);

                if (other.x == guide.x
                    && other.openLine <= guide.openLine
                    && other.closeLine >= guide.closeLine
                    && (other.openLine < guide.openLine || other.closeLine > guide.closeLine || j < i))
                {
                    covered = true;

                    break;
                }
            }

            if (covered)
            {
                continue;
            }

            /* Right-angle caps make the guide connect to both braces: |- and |_ */
            GuiDraw.drawRect(guide.x + 1, guide.top, guide.x + 5, guide.top + 1, color);
            GuiDraw.drawRect(guide.x + 1, guide.bottom - 1, guide.x + 5, guide.bottom, color);
            GuiDraw.drawRect(guide.x, guide.top, guide.x + 1, guide.bottom, color);
        }

        this.drawBracketMatch(nx, lineY);
    }

    private void drawBracketMatch(int nx, int[] lineY)
    {
        BracketPair pair = this.findBracketPairAtCursor();

        if (pair == null || this.isLineHidden(pair.openLine) || this.isLineHidden(pair.closeLine))
        {
            return;
        }

        this.drawBracketChar(nx, lineY, pair.openLine, pair.openColumn);
        this.drawBracketChar(nx, lineY, pair.closeLine, pair.closeColumn);
    }

    private void drawBracketChar(int nx, int[] lineY, int line, int column)
    {
        if (line < 0 || line >= this.text.size() || this.isLineHidden(line))
        {
            return;
        }

        String text = this.text.get(line).text;

        if (column < 0 || column >= text.length())
        {
            return;
        }

        int x = nx + this.font.getWidth(text.substring(0, column));
        int w = this.font.getWidth(text.substring(column, column + 1));
        int y = lineY[line] + this.lineHeight - 2;

        GuiDraw.drawRect(x, y, x + w, y + 1, 0xFFFFD24A);
    }

    private BracketPair findBracketPairAtCursor()
    {
        this.ensureBracketPairs();

        int line = this.cursor.line;
        int offset = this.cursor.offset;

        for (BracketPair pair : this.bracketPairs)
        {
            if (pair.openLine == line && (offset == pair.openColumn || offset == pair.openColumn + 1))
            {
                return pair;
            }

            if (pair.closeLine == line && (offset == pair.closeColumn || offset == pair.closeColumn + 1))
            {
                return pair;
            }
        }

        return null;
    }

    private static int leadingWhitespace(String line)
    {
        int i = 0;

        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t'))
        {
            i += 1;
        }

        return i;
    }

    private static class Guide
    {
        private final int x;
        private final int top;
        private final int bottom;
        private final int openLine;
        private final int closeLine;

        private Guide(int x, int top, int bottom, int openLine, int closeLine)
        {
            this.x = x;
            this.top = top;
            this.bottom = bottom;
            this.openLine = openLine;
            this.closeLine = closeLine;
        }
    }

    private void drawSearchMatches()
    {
        if (!this.searching || this.searchPattern == null || this.text.isEmpty())
        {
            return;
        }

        String source = this.getText();
        Matcher matcher = this.searchPattern.matcher(source);
        int[] lineStarts = new int[this.text.size()];
        int offset = 0;

        for (int i = 0; i < this.text.size(); i++)
        {
            lineStarts[i] = offset;
            offset += this.text.get(i).text.length() + 1;
        }

        int[] lineYs = new int[this.text.size()];
        int y = this.area.y + this.padding - this.vertical.scroll;

        for (int i = 0; i < this.text.size(); i++)
        {
            lineYs[i] = y;

            if (!this.isLineHidden(i))
            {
                y += this.text.get(i).getLines() * this.lineHeight;
            }
        }

        while (matcher.find())
        {
            if (matcher.start() == matcher.end())
            {
                continue;
            }

            int startLine = this.findLine(lineStarts, matcher.start());
            int endLine = this.findLine(lineStarts, matcher.end() - 1);

            for (int line = startLine; line <= endLine; line++)
            {
                if (this.isLineHidden(line))
                {
                    continue;
                }

                String lineText = this.text.get(line).text;
                int start = line == startLine ? matcher.start() - lineStarts[line] : 0;
                int end = line == endLine ? matcher.end() - lineStarts[line] : lineText.length();

                start = Math.max(0, Math.min(start, lineText.length()));
                end = Math.max(start, Math.min(end, lineText.length()));

                this.drawSearchMatchLine(line, start, end, lineYs[line], matcher.start() == this.activeSearchStart);
            }
        }
    }

    private int findLine(int[] lineStarts, int offset)
    {
        int line = 0;

        while (line + 1 < lineStarts.length && lineStarts[line + 1] <= offset)
        {
            line += 1;
        }

        return line;
    }

    private void drawSearchMatchLine(int line, int start, int end, int y, boolean active)
    {
        if (start >= end)
        {
            return;
        }

        HighlightedTextLine textLine = this.text.get(line);
        List<String> wrapped = textLine.wrappedLines;
        int x = this.area.x + this.padding - this.horizontal.scroll + this.getShiftX();

        if (wrapped == null)
        {
            this.drawSearchMatchSegment(textLine.text, start, end, x, y, active);

            return;
        }

        int offset = 0;

        for (int i = 0; i < wrapped.size(); i++)
        {
            String segment = wrapped.get(i);
            int segmentEnd = offset + segment.length();
            int matchStart = Math.max(start, offset);
            int matchEnd = Math.min(end, segmentEnd);

            if (matchStart < matchEnd)
            {
                this.drawSearchMatchSegment(segment, matchStart - offset, matchEnd - offset, x, y + i * this.lineHeight, active);
            }

            offset = segmentEnd;
        }
    }

    private void drawSearchMatchSegment(String text, int start, int end, int x, int y, boolean active)
    {
        int left = x + this.font.getWidth(text.substring(0, start));
        int right = x + this.font.getWidth(text.substring(0, end));

        if (right > left)
        {
            GuiDraw.drawRect(left, y - 1, right, y + this.font.fontHeight + 1, active ? 0xAAFFB300 : 0x55FFD54F);
        }
    }

    @Override
    protected void drawForeground(GuiContext context)
    {
        this.drawBracketGuides();

        SyntaxStyle style = this.highlighter.getStyle();

        if (this.lines)
        {
            /* Draw line numbers background */
            int x = this.area.x + this.getShiftX();

            GuiDraw.drawRect(this.area.x, this.area.y, x, this.area.ey(), 0xff000000 + style.background);

            /* Draw cached line numbers */
            for (TextLineNumber number : this.numbers)
            {
                if (!number.draw)
                {
                    break;
                }

                int color = style.lineNumbers;

                if (this.diagnostics.containsKey(number.index))
                {
                    color = 0xFFFF6B6B;
                }
                else if (this.isFocused() && number.index == this.cursor.line)
                {
                    color = brighten(style.lineNumbers, 0.55F);
                }

                mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawString(this.font, number.line, number.x, number.y, color);
                this.lineYs.put(number.index, number.y);
                number.draw = false;
            }

            this.drawFoldArrows(context);

            if (this.isFocused() && this.currentLineTop >= 0)
            {
                int accent = 0xCC000000 | (style.secondary & 0xFFFFFF);

                GuiDraw.drawRect(x - 2, this.currentLineTop, x, this.currentLineBottom, accent);
            }

            for (Integer line : this.diagnosticTops.keySet())
            {
                this.drawErrorMarker(x - 3, this.diagnosticTops.get(line) + 4);
            }

            this.lineNumber = 0;

            /* Draw shadow to the right of line numbers when scrolling */
            int a = (int) (Math.min(this.horizontal.scroll / 10F, 1F) * 0x44);

            if (a > 0)
            {
                GuiDraw.drawHorizontalGradientRect(x, this.area.y, x + 10, this.area.ey(), a << 24, 0);
            }
        }

        for (Map.Entry<Integer, int[]> entry : this.diagnosticWaves.entrySet())
        {
            int[] wave = entry.getValue();
            int start = wave[0];
            int end = wave[1];
            int waveY = this.diagnosticBottoms.get(entry.getKey()) - 2;

            for (int waveX = start; waveX < end; waveX += 2)
            {
                int offset = ((waveX - start) / 2) % 2;

                GuiDraw.drawRect(waveX, waveY + offset, Math.min(waveX + 2, end), waveY + offset + 1, 0xFFFF5555);
            }
        }

        this.drawSearchMatches();
        this.drawSignatureHelp(context);
        this.drawAutocomplete(context);
    }
}
