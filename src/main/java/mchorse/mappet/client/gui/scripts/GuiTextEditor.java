package mchorse.mappet.client.gui.scripts;

import mchorse.mappet.client.gui.scripts.highlights.Highlighters;
import mchorse.mappet.client.gui.scripts.utils.HighlightedTextLine;
import mchorse.mappet.client.gui.scripts.utils.SyntaxHighlighter;
import mchorse.mappet.client.gui.scripts.utils.SyntaxStyle;
import mchorse.mappet.client.gui.scripts.utils.TextLineNumber;
import mchorse.mappet.client.gui.scripts.utils.TextSegment;
import mchorse.mappet.client.gui.utils.text.GuiMultiTextElement;
import mchorse.mappet.client.gui.utils.text.undo.TextEditUndo;
import mchorse.mappet.client.gui.utils.text.utils.Cursor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

import javax.vecmath.Vector2d;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GuiTextEditor extends GuiMultiTextElement<HighlightedTextLine>
{
    private SyntaxHighlighter highlighter;
    private int placements;
    private boolean lines = true;

    private List<TextLineNumber> numbers = new ArrayList<TextLineNumber>(40);
    private int lineNumber = 0;

    private int errorLine = -1;
    private String errorMessage = "";

    private Runnable validator;
    private boolean validationDirty;

    private static final int AUTOCOMPLETE_ROWS = 8;

    private List<String> autocomplete = new ArrayList<String>();
    private String autocompletePrefix = "";
    private int autocompleteIndex;
    private int autocompleteScroll;
    private boolean autocompleteVisible;
    private int autocompleteX;
    private int autocompleteY;
    private int autocompleteWidth;
    private int autocompleteHeight;
    private boolean autocompleteClient;

    private static final String SERVER_EVENT = "mchorse.mappet.api.scripts.user.IScriptEvent";
    private static final String CLIENT_EVENT = "mchorse.mappet.api.scripts.client.user.IScriptEvent";
    private static final String SCRIPT_FACTORY = "mchorse.mappet.api.scripts.user.IScriptFactory";

    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final Pattern CHAIN_PATTERN = Pattern.compile("([A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*(?:\\([^()]*\\))?)*)$");
    private static final Pattern SEGMENT_PATTERN = Pattern.compile("([A-Za-z_$][A-Za-z0-9_$]*)(?:\\([^()]*\\))?");
    private static final Set<String> JS_KEYWORDS = new HashSet<String>(Arrays.asList(
            "var", "let", "const", "function", "return", "if", "else", "for", "each", "while",
            "do", "switch", "case", "break", "continue", "new", "delete", "typeof", "instanceof",
            "in", "of", "this", "true", "false", "null", "undefined", "try", "catch", "finally",
            "throw", "void", "yield", "class", "extends", "super"
    ));

    private static final String[] SERVER_API_CLASSES = {
            "mchorse.mappet.api.scripts.user.IScriptEvent",
            "mchorse.mappet.api.scripts.user.IScriptServer",
            "mchorse.mappet.api.scripts.user.IScriptWorld",
            "mchorse.mappet.api.scripts.user.IScriptFactory",
            "mchorse.mappet.api.scripts.user.entities.IScriptEntity",
            "mchorse.mappet.api.scripts.user.entities.IScriptPlayer",
            "mchorse.mappet.api.scripts.user.entities.IScriptNpc",
            "mchorse.mappet.api.scripts.user.mappet.IMappetStates",
            "mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder",
            "mchorse.mappet.api.scripts.user.mappet.IMappetUIContext",
            "mchorse.mappet.api.scripts.user.items.IScriptInventory",
            "mchorse.mappet.api.scripts.user.items.IScriptItemStack"
    };

    private static final String[] CLIENT_API_CLASSES = {
            "mchorse.mappet.api.scripts.client.user.IScriptClient",
            "mchorse.mappet.api.scripts.client.user.IScriptEvent",
            "mchorse.mappet.api.scripts.client.user.IScriptServer",
            "mchorse.mappet.api.scripts.client.user.IScriptWorld",
            "mchorse.mappet.api.scripts.client.user.IScriptPlayer",
            "mchorse.mappet.api.scripts.user.IScriptFactory",
            "mchorse.mappet.api.scripts.user.mappet.IMappetStates",
            "mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder",
            "mchorse.mappet.api.scripts.user.mappet.IMappetUIContext",
            "mchorse.mappet.api.scripts.user.items.IScriptInventory",
            "mchorse.mappet.api.scripts.user.items.IScriptItemStack"
    };

    private static Set<String> serverApiWords;
    private static Set<String> clientApiWords;
    private static Set<String> serverApiMethods;
    private static Set<String> clientApiMethods;
    private static final Map<String, Set<String>> typeMethods = new HashMap<String, Set<String>>();
    private static final Map<String, Map<String, String>> typeReturns = new HashMap<String, Map<String, String>>();

    public GuiTextEditor(MinecraftClient mc, Consumer<String> callback)
    {
        super(mc, callback);

        this.highlighter = Highlighters.readHighlighter(Highlighters.highlighterFile("js.json"));
    }

    public void setError(int line, String message)
    {
        this.errorLine = line > 0 ? line - 1 : -1;
        this.errorMessage = message == null ? "" : message;
    }

    public void clearError()
    {
        this.errorLine = -1;
        this.errorMessage = "";
    }

    public void setValidator(Runnable validator)
    {
        this.validator = validator;
    }

    public void setAutocompleteClient(boolean client)
    {
        this.autocompleteClient = client;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.validator != null && this.validationDirty)
        {
            this.validationDirty = false;
            this.validator.run();
        }

        super.draw(context);
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (!this.isFocused())
        {
            return super.keyTyped(context);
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

        if (prefix.isEmpty())
        {
            this.hideAutocomplete();

            return;
        }

        List<String> suggestions = this.collectSuggestions(prefix);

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

        String value = this.autocomplete.get(this.autocompleteIndex);
        String line = this.text.get(this.cursor.line).text;
        int start = Math.min(this.cursor.offset, line.length());
        int end = start;

        while (start > 0 && isWordChar(line.charAt(start - 1)))
        {
            start -= 1;
        }

        while (end < line.length() && isWordChar(line.charAt(end)))
        {
            end += 1;
        }

        String type = this.getAutocompleteType();
        boolean method = type != null ? getMethodsForType(type).contains(value) : this.isApiMethod(value);
        boolean hasParenthesis = end < line.length() && line.charAt(end) == '(';
        String insertion = method && !hasParenthesis ? value + "()" : value;

        this.selection.set(this.cursor.line, start);
        this.cursor.offset = end;
        this.pasteText(insertion);

        if (method && !hasParenthesis)
        {
            this.moveCursor(-1, 0);
        }

        this.hideAutocomplete();
    }

    private boolean isApiMethod(String value)
    {
        return getApiMethods(this.autocompleteClient).contains(value);
    }

    private void drawAutocomplete()
    {
        if (!this.autocompleteVisible || this.autocomplete.isEmpty() || !this.isFocused())
        {
            return;
        }

        Vector2d cursor = this.getCursorPosition(this.cursor);
        int rows = Math.min(AUTOCOMPLETE_ROWS, this.autocomplete.size());
        int width = 80;

        for (int i = this.autocompleteScroll; i < this.autocompleteScroll + rows; i++)
        {
            width = Math.max(width, this.font.getWidth(this.autocomplete.get(i)));
        }

        width += 10;

        int height = rows * this.lineHeight + 4;
        int x = this.area.x + this.padding + (int) cursor.x;
        int y = this.area.y + this.padding + (int) cursor.y + this.lineHeight;

        if (x + width > this.area.ex() - 2)
        {
            x = this.area.ex() - 2 - width;
        }

        if (y + height > this.area.ey() - 2)
        {
            y = this.area.y + this.padding + (int) cursor.y - height;
        }

        x = Math.max(this.area.x + 2, x);
        y = Math.max(this.area.y + 2, y);

        this.autocompleteX = x;
        this.autocompleteY = y;
        this.autocompleteWidth = width;
        this.autocompleteHeight = height;

        GuiDraw.drawRect(x, y, x + width, y + height, 0xF0101010);
        GuiDraw.drawRect(x, y, x + width, y + 1, 0xFFFFC94D);

        for (int i = 0; i < rows; i++)
        {
            int index = this.autocompleteScroll + i;
            int rowY = y + 2 + i * this.lineHeight;
            boolean selected = index == this.autocompleteIndex;

            if (selected)
            {
                GuiDraw.drawRect(x + 1, rowY, x + width - 1, rowY + this.lineHeight, 0xFF5A3A10);
            }

            GuiDraw.drawString(this.font, this.autocomplete.get(index), x + 5, rowY + 2, selected ? 0xFFFFFFFF : 0xFFCCCCCC, false);
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.autocompleteVisible && context.mouseButton == 0)
        {
            int row = (context.mouseY - (this.autocompleteY + 2)) / this.lineHeight;

            if (context.mouseX >= this.autocompleteX && context.mouseX < this.autocompleteX + this.autocompleteWidth
                    && context.mouseY >= this.autocompleteY && context.mouseY < this.autocompleteY + this.autocompleteHeight)
            {
                int index = this.autocompleteScroll + row;

                if (index >= 0 && index < this.autocomplete.size())
                {
                    this.autocompleteIndex = index;
                    this.applyAutocomplete();

                    return true;
                }
            }
        }

        if (this.autocompleteVisible)
        {
            this.hideAutocomplete();
        }

        return super.mouseClicked(context);
    }

    private String getAutocompletePrefix()
    {
        if (!this.hasLine(this.cursor.line))
        {
            return "";
        }

        String line = this.text.get(this.cursor.line).text;
        int index = Math.min(this.cursor.offset, line.length());
        int start = index;

        while (start > 0 && isWordChar(line.charAt(start - 1)))
        {
            start -= 1;
        }

        return line.substring(start, index);
    }

    private List<String> collectSuggestions(String prefix)
    {
        Set<String> words = new LinkedHashSet<String>();
        String type = this.getAutocompleteType();

        if (type != null)
        {
            words.addAll(getMethodsForType(type));
        }
        else
        {
            words.addAll(JS_KEYWORDS);
            words.addAll(getApiWords(this.autocompleteClient));

            if (this.autocompleteClient && IconRegistry.icons != null)
            {
                words.addAll(IconRegistry.icons.keySet());
            }

            for (HighlightedTextLine line : this.text)
            {
                Matcher matcher = WORD_PATTERN.matcher(line.text);

                while (matcher.find())
                {
                    words.add(matcher.group());
                }
            }
        }

        List<String> suggestions = new ArrayList<String>();

        for (String word : words)
        {
            if (!word.isEmpty() && !word.equals(prefix) && word.regionMatches(true, 0, prefix, 0, prefix.length()))
            {
                suggestions.add(word);
            }
        }

        Collections.sort(suggestions);

        return suggestions.size() > 100 ? suggestions.subList(0, 100) : suggestions;
    }

    private String getAutocompleteType()
    {
        String prefix = this.getAutocompletePrefix();

        if (!this.hasLine(this.cursor.line))
        {
            return null;
        }

        String line = this.text.get(this.cursor.line).text;
        int dot = Math.min(this.cursor.offset, line.length()) - prefix.length() - 1;

        if (dot < 0 || dot >= line.length() || line.charAt(dot) != '.')
        {
            return null;
        }

        String before = line.substring(0, dot);
        Matcher chainMatcher = CHAIN_PATTERN.matcher(before);
        String chain = null;

        while (chainMatcher.find())
        {
            chain = chainMatcher.group(1);
        }

        if (chain == null)
        {
            return null;
        }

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
                    type = SCRIPT_FACTORY;
                }
                else
                {
                    return null;
                }
            }
            else
            {
                type = getReturnType(type, name);

                if (type == null)
                {
                    return null;
                }
            }

            index += 1;
        }

        return index > 0 ? type : null;
    }

    private static Set<String> getMethodsForType(String type)
    {
        Set<String> methods = typeMethods.get(type);

        if (methods == null)
        {
            methods = new HashSet<String>();

            try
            {
                for (Method method : Class.forName(type).getMethods())
                {
                    if (method.getDeclaringClass() != Object.class)
                    {
                        methods.add(method.getName());
                    }
                }
            }
            catch (Throwable ignored)
            {}

            typeMethods.put(type, methods);
        }

        return methods;
    }

    private static String getReturnType(String type, String method)
    {
        Map<String, String> returns = typeReturns.get(type);

        if (returns == null)
        {
            returns = new HashMap<String, String>();

            try
            {
                for (Method candidate : Class.forName(type).getMethods())
                {
                    if (candidate.getDeclaringClass() != Object.class)
                    {
                        String returnType = candidate.getReturnType().getName();

                        if (returnType.startsWith("mchorse.mappet.api.scripts."))
                        {
                            returns.put(candidate.getName(), returnType);
                        }
                    }
                }
            }
            catch (Throwable ignored)
            {}

            typeReturns.put(type, returns);
        }

        return returns.get(method);
    }

    private static boolean isWordChar(char character)
    {
        return Character.isLetterOrDigit(character) || character == '_' || character == '$';
    }

    private static Set<String> getApiWords(boolean client)
    {
        if ((client ? clientApiWords : serverApiWords) == null)
        {
            Set<String> words = new HashSet<String>();
            Set<String> methods = new HashSet<String>();
            String[] classes = client ? CLIENT_API_CLASSES : SERVER_API_CLASSES;

            for (String name : classes)
            {
                try
                {
                    for (Method method : Class.forName(name).getMethods())
                    {
                        words.add(method.getName());
                        methods.add(method.getName());
                    }
                }
                catch (Throwable ignored)
                {}
            }

            if (client)
            {
                clientApiWords = words;
                clientApiMethods = methods;
            }
            else
            {
                serverApiWords = words;
                serverApiMethods = methods;
            }
        }

        return client ? clientApiWords : serverApiWords;
    }

    private static Set<String> getApiMethods(boolean client)
    {
        getApiWords(client);

        return client ? clientApiMethods : serverApiMethods;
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
        this.clearError();
        this.hideAutocomplete();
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
        this.invalidateBracketPairs();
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
        this.invalidateBracketPairs();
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
        }

        if (this.errorLine == i)
        {
            GuiDraw.drawRect(this.area.x + this.getShiftX(), ny - 1, this.area.ex(), ny + height - 1, 0x33FF0000);
            GuiDraw.drawRect(this.area.x + this.getShiftX(), ny + height - 2, this.area.ex(), ny + height, 0xFFFF4444);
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

            int x = this.area.x + 5 + this.placements - this.font.getWidth(label);

            if (this.lineNumber >= this.numbers.size())
            {
                this.numbers.add(new TextLineNumber());
            }

            this.numbers.get(this.lineNumber).set(label, x, ny);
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
            for (TextSegment segment : segments)
            {
                mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawString(this.font, segment.text, nx, ny, segment.color, this.highlighter.getStyle().shadow);

                nx += segment.width;
            }
        }
    }

    @Override
    protected int getShiftX()
    {
        return this.lines ? 10 + this.placements : 0;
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
            y += this.text.get(i).getLines() * this.lineHeight;
        }

        int color = 0x55000000 | (this.highlighter.getStyle().lineNumbers & 0xFFFFFF);
        List<Guide> guides = new ArrayList<Guide>();
        Map<Integer, List<BracketPair>> byOpenLine = new LinkedHashMap<Integer, List<BracketPair>>();

        for (BracketPair pair : this.bracketPairs)
        {
            if (pair.openLine == pair.closeLine || pair.openLine >= this.text.size() || pair.closeLine >= this.text.size())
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

        if (pair == null)
        {
            return;
        }

        this.drawBracketChar(nx, lineY, pair.openLine, pair.openColumn);
        this.drawBracketChar(nx, lineY, pair.closeLine, pair.closeColumn);
    }

    private void drawBracketChar(int nx, int[] lineY, int line, int column)
    {
        if (line < 0 || line >= this.text.size())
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

    @Override
    protected void drawForeground(GuiContext context)
    {
        this.drawBracketGuides();

        if (this.lines)
        {
            /* Draw line numbers background */
            int x = this.area.x + this.getShiftX();

            GuiDraw.drawRect(this.area.x, this.area.y, x, this.area.ey(), 0xff000000 + this.highlighter.getStyle().background);

            /* Draw cached line numbers */
            for (TextLineNumber number : this.numbers)
            {
                if (!number.draw)
                {
                    break;
                }

                mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawString(this.font, number.line, number.x, number.y, this.highlighter.getStyle().lineNumbers);
                number.draw = false;
            }

            this.lineNumber = 0;

            /* Draw shadow to the right of line numbers when scrolling */
            int a = (int) (Math.min(this.horizontal.scroll / 10F, 1F) * 0x44);

            if (a > 0)
            {
                GuiDraw.drawHorizontalGradientRect(x, this.area.y, x + 10, this.area.ey(), a << 24, 0);
            }
        }

        this.drawAutocomplete();
    }
}
