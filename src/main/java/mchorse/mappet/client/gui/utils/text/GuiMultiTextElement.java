package mchorse.mappet.client.gui.utils.text;

import com.google.common.collect.ImmutableList;
import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.utils.text.undo.TextEditUndo;
import mchorse.mappet.client.gui.utils.text.utils.Cursor;
import mchorse.mappet.client.gui.utils.text.utils.StringGroup;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.IFocusedGuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.ITextColoring;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.MathUtils;
import mchorse.mclib.utils.undo.UndoManager;
import net.minecraft.client.MinecraftClient;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.SharedConstants;
import org.lwjgl.input.Keyboard;

import javax.vecmath.Vector2d;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class GuiMultiTextElement <T extends TextLine> extends GuiElement implements IFocusedGuiElement, ITextColoring
{
    public ScrollArea horizontal = new ScrollArea();

    public ScrollArea vertical = new ScrollArea();

    private int targetScrollX;
    private int targetScrollY;
    private boolean smoothScrollActive;

    private double smoothCaretX;
    private double smoothCaretY;
    private boolean smoothCaretInitialized;

    public Consumer<String> callback;

    /* Visual properties */
    private boolean background;

    protected int padding = 10;

    protected int lineHeight = 12;

    protected int textColor = 0xffffff;

    protected boolean textShadow;

    protected boolean wrapping;

    /* Editing */
    private boolean focused;

    private int dragging;

    protected List<T> text = new ArrayList<T>();

    public final Cursor cursor = new Cursor();

    public final Cursor selection = new Cursor(-1, 0);

    /* Last mouse position */
    private int lastMX;

    private int lastMY;

    private long lastClick;

    /* Callback update (to avoid joining a huge array of text every keystroke) */
    private long update;

    private long lastUpdate;

    private StringGroup lastGroup;

    private UndoManager<GuiMultiTextElement> undo;

    private int lastW;

    public static List<String> splitNewlineString(String string)
    {
        List<String> splits = new ArrayList<String>();
        StringBuilder builder = new StringBuilder();

        for (int i = 0, c = string.length(); i < c; i++)
        {
            char character = string.charAt(i);

            if (character == '\n')
            {
                splits.add(builder.toString());
                builder = new StringBuilder();
            }
            else
            {
                builder.append(character);
            }
        }

        splits.add(builder.toString());

        return splits;
    }

    public GuiMultiTextElement(MinecraftClient mc, Consumer<String> callback)
    {
        super(mc);

        this.callback = callback;

        this.horizontal.direction = ScrollDirection.HORIZONTAL;
        this.horizontal.cancelScrollEdge = true;
        this.horizontal.scrollSpeed = this.lineHeight * 2;
        this.vertical.cancelScrollEdge = true;
        this.vertical.scrollSpeed = this.lineHeight * 2;

        this.clear();
    }

    public GuiMultiTextElement<T> background()
    {
        return this.background(true);
    }

    public GuiMultiTextElement<T> background(boolean background)
    {
        this.background = background;

        return this;
    }

    public GuiMultiTextElement<T> padding(int padding)
    {
        this.padding = padding;

        return this;
    }

    public GuiMultiTextElement<T> lineHeight(int lineHeight)
    {
        this.lineHeight = lineHeight;

        return this;
    }

    public GuiMultiTextElement<T> wrap()
    {
        return this.wrap(!this.wrapping);
    }

    public GuiMultiTextElement<T> wrap(boolean wrapping)
    {
        this.wrapping = wrapping;

        return this;
    }

    @Override
    public void setColor(int textColor, boolean textShadow)
    {
        this.textColor = textColor;
        this.textShadow = textShadow;
    }

    public void setText(String text)
    {
        this.text.clear();

        for (String line : text.split("\n"))
        {
            this.text.add(this.createTextLine(line));
        }

        this.cursor.set(0, 0);
        this.selection.set(-1, 0);
        this.horizontal.scroll = 0;
        this.vertical.scroll = 0;
        this.targetScrollX = 0;
        this.targetScrollY = 0;
        this.smoothScrollActive = false;
        this.smoothCaretInitialized = false;
        this.undo = new UndoManager<GuiMultiTextElement>(100).simpleMerge();

        if (this.area.w > 0)
        {
            this.recalculateWrapping();
            this.recalculateSizes();
        }
    }

    protected T createTextLine(String line)
    {
        return (T) new TextLine(line);
    }

    public String getText()
    {
        return this.text.stream().map(t -> t.text).collect(Collectors.joining("\n"));
    }

    public List<T> getLines()
    {
        return this.text;
    }

    public int getWrappedWidth()
    {
        return this.area.w - this.padding * 3 - this.getShiftX();
    }

    /* Selection API */

    public boolean isSelected()
    {
        return !this.selection.isEmpty();
    }

    public void startSelecting()
    {
        this.selection.copy(this.cursor);
    }

    public void deselect()
    {
        this.selection.set(-1, 0);
    }

    public void swapSelection()
    {
        if (this.isSelected())
        {
            Cursor temp = new Cursor();

            temp.copy(this.selection);
            this.selection.copy(this.cursor);
            this.cursor.copy(temp);
        }
    }

    public void selectAll()
    {
        this.cursor.set(0, 0);

        this.startSelecting();
        this.cursor.line = this.text.size() - 1;
        this.moveCursorToLineEnd();
    }

    public String getSelectedText()
    {
        if (!this.isSelected())
        {
            return "";
        }

        return this.getText(this.cursor, this.selection);
    }

    public String getText(Cursor a, Cursor b)
    {
        StringJoiner joiner = new StringJoiner("\n");

        Cursor min = a.isThisLessTo(b) ? a : b;
        Cursor max = a.isThisLessTo(b) ? b : a;

        for (int i = min.line; i <= Math.min(max.line, this.text.size() - 1); i++)
        {
            String line = this.text.get(i).text;

            if (i == min.line && i == max.line)
            {
                joiner.add(line.substring(min.getOffset(line), max.getOffset(line)));
            }
            else if (i == min.line)
            {
                joiner.add(min.end(line));
            }
            else if (i == max.line)
            {
                joiner.add(max.start(line));
            }
            else
            {
                joiner.add(line);
            }
        }

        return joiner.toString();
    }

    public boolean selectGroup(int direction, boolean select)
    {
        List<Cursor> groups = this.findGroup(direction, this.cursor);

        if (groups.isEmpty())
        {
            return false;
        }

        Cursor min = groups.get(0);
        Cursor max = groups.get(1);

        if (select)
        {
            if (direction == 0)
            {
                this.cursor.offset = max.offset;
                this.selection.set(this.cursor.line, min.offset);
            }
            else
            {
                if (!this.isSelected())
                {
                    this.selection.copy(this.cursor);
                }

                this.cursor.offset = direction < 0 ? min.offset : max.offset;
            }
        }
        else
        {
            this.deselect();
            this.cursor.offset = direction < 0 ? min.offset : max.offset;
        }

        return true;
    }

    public int measureGroup(int direction, Cursor cursor)
    {
        if (direction == 0)
        {
            return 0;
        }

        List<Cursor> group = this.findGroup(direction, cursor);

        if (group.isEmpty())
        {
            return 0;
        }

        Cursor other = group.get(direction < 0 ? 0 : 1);

        return other.offset - cursor.offset;
    }

    /**
     * Find a group (two cursors) at given cursor
     */
    public List<Cursor> findGroup(int direction, Cursor cursor)
    {
        String line = this.text.get(cursor.line).text;

        if (line.isEmpty() || this.cursor.offset >= line.length() - 1)
        {
            return Collections.emptyList();
        }

        int offset = cursor.offset;
        int first = direction < 0 && offset > 0 ? offset - 1 : offset;

        String character = String.valueOf(line.charAt(first));
        StringGroup group = StringGroup.get(character);

        int min = offset;
        int max = offset;

        this.lastGroup = null;

        if (direction <= 0)
        {
            while (min > 0)
            {
                if (this.matchSelectGroup(group, String.valueOf(line.charAt(min - 1))))
                {
                    min -= 1;
                }
                else
                {
                    break;
                }
            }
        }

        this.lastGroup = null;

        if (direction >= 0)
        {
            while (max < line.length())
            {
                if (this.matchSelectGroup(group, String.valueOf(line.charAt(max))))
                {
                    max += 1;
                }
                else
                {
                    break;
                }
            }
        }

        return ImmutableList.of(new Cursor(cursor.line, min), new Cursor(cursor.line, max));
    }

    private boolean matchSelectGroup(StringGroup group, String character)
    {
        if (group.match(character))
        {
            return this.lastGroup == null;
        }

        if (group == StringGroup.SPACE)
        {
            if (this.lastGroup == null)
            {
                this.lastGroup = StringGroup.get(character);
            }

            return StringGroup.get(character) == this.lastGroup;
        }

        return false;
    }

    /**
     * Select only a textful &gt; :)
     */
    public boolean selectTextful(String text, boolean reverse)
    {
        this.deselect();

        List<String> splits = splitNewlineString(text);

        this.selection.copy(this.cursor);

        for (int i = 0; i < splits.size(); i++)
        {
            String line = this.text.get(this.selection.line).text;
            int l = splits.get(reverse ? splits.size() - (i + 1) : i).length();

            this.selection.offset += (reverse ? -l : l);

            if (i < splits.size() - 1)
            {
                if (reverse && this.selection.offset < 0)
                {
                    return false;
                }
                else if (!reverse && this.selection.offset + l < line.length())
                {
                    return false;
                }

                this.selection.line += reverse ? -1 : 1;
                this.selection.offset = reverse ? this.text.get(this.selection.line).text.length() : 0;
            }
        }

        return true;
    }

    public void checkSelection(boolean selecting)
    {
        if (selecting && !this.isSelected())
        {
            this.startSelecting();
        }
        else if (!selecting && this.isSelected())
        {
            this.deselect();
        }
    }

    /* Writing API */

    public void clear()
    {
        this.setText("");
    }

    protected void changedLine(int i)
    {
        this.calculateWrappedLine(this.text.get(i));
        this.recalculateSizes();
    }

    protected void changedLineAfter(int i)
    {
        while (i < this.text.size())
        {
            this.calculateWrappedLine(this.text.get(i));

            i += 1;
        }

        this.recalculateSizes();
    }

    public void writeNewLine()
    {
        if (!this.hasLine(this.cursor.line))
        {
            return;
        }

        String line = this.text.get(this.cursor.line).text;

        if (this.cursor.offset == 0 || line.isEmpty())
        {
            this.text.add(this.cursor.line, this.createTextLine(""));
        }
        else if (this.cursor.offset >= line.length())
        {
            this.text.add(this.cursor.line + 1, this.createTextLine(""));
        }
        else
        {
            this.text.get(this.cursor.line).set(this.cursor.start(line));
            this.text.add(this.cursor.line + 1, this.createTextLine(this.cursor.end(line)));
            this.moveCursorToLineStart();
        }

        this.changedLineAfter(this.cursor.line);

        this.cursor.line += 1;
        this.cursor.offset = 0;
    }

    public void writeCharacter(String character)
    {
        if (this.hasLine(this.cursor.line))
        {
            String line = this.text.get(this.cursor.line).text;
            int index = this.cursor.offset;

            if (index >= line.length())
            {
                line += character;
            }
            else if (index == 0)
            {
                line = character + line;
            }
            else
            {
                line = this.cursor.start(line) + character + this.cursor.end(line);
            }

            this.text.get(this.cursor.line).set(line);
            this.changedLine(this.cursor.line);
        }
    }

    public void writeString(String string)
    {
        List<String> splits = splitNewlineString(string);
        int size = splits.size();

        if (size == 1)
        {
            this.writeCharacter(string);
            this.cursor.offset += string.length();
        }
        else
        {
            int line = this.cursor.line;
            String remainder = this.cursor.end(this.text.get(line).text);

            this.text.get(line).set(this.cursor.start(this.text.get(line).text));

            for (int i = 0; i < size; i++)
            {
                if (i != 0 && i <= size - 1)
                {
                    this.cursor.line += 1;

                    this.moveCursorToLineStart();
                    this.text.add(this.cursor.line, this.createTextLine(""));
                }

                this.writeCharacter(splits.get(i));
            }

            this.cursor.offset = splits.get(size - 1).length();
            this.writeCharacter(remainder);
            this.changedLineAfter(line);
        }
    }

    public void pasteText(String text)
    {
        TextEditUndo undo = new TextEditUndo(this);

        this.deleteSelection();
        this.writeString(text);

        undo.ready().post(text, this.cursor, this.selection);
        this.undo.pushUndo(undo);
    }

    public String deleteCharacter()
    {
        if (this.hasLine(this.cursor.line))
        {
            String line = this.text.get(this.cursor.line).text;
            int index = Math.min(this.cursor.offset, line.length());

            if (line.isEmpty())
            {
                if (this.cursor.line > 0)
                {
                    this.text.remove(this.cursor.line);

                    this.cursor.line -= 1;

                    this.moveCursorToLineEnd();
                    this.changedLineAfter(this.cursor.line);

                    return "\n";
                }
            }
            else if (index >= line.length())
            {
                String deleted = line.substring(line.length() - 1);

                line = line.substring(0, line.length() - 1);
                this.text.get(this.cursor.line).set(line);
                this.moveCursorToLineEnd();

                this.changedLine(this.cursor.line);

                return deleted;
            }
            else if (index == 0)
            {
                if (this.cursor.line > 0)
                {
                    String text = this.text.remove(this.cursor.line).text;

                    this.cursor.line -= 1;

                    this.moveCursorToLineEnd();
                    this.text.get(this.cursor.line).text = this.text.get(this.cursor.line).text + text;
                    this.changedLineAfter(this.cursor.line);

                    return "\n";
                }
            }
            else
            {
                String deleted = line.substring(this.cursor.getOffset(line, -1), this.cursor.getOffset(line));

                line = this.cursor.start(line, -1) + this.cursor.end(line);
                this.text.get(this.cursor.line).text = line;
                this.moveCursor(-1, 0);
                this.changedLine(this.cursor.line);

                return deleted;
            }
        }

        return "";
    }

    public void deleteSelection()
    {
        if (!this.isSelected())
        {
            return;
        }

        Cursor min = this.getMin();
        Cursor max = this.getMax();

        if (min.line == max.line)
        {
            String line = this.text.get(min.line).text;

            if (min.offset <= 0 && max.offset >= line.length())
            {
                this.text.get(min.line).set("");
            }
            else
            {
                this.text.get(min.line).set(min.start(line) + max.end(line));
            }
        }
        else
        {
            String end = "";

            for (int i = max.line; i >= min.line; i--)
            {
                String line = this.text.get(i).text;

                if (i == max.line)
                {
                    end = max.end(line);
                    this.text.remove(i);
                }
                else if (i == min.line)
                {
                    this.text.get(i).set(min.start(line) + end);
                }
                else
                {
                    this.text.remove(i);
                }
            }
        }

        this.changedLineAfter(min.line);
        this.cursor.copy(min);
        this.deselect();
    }

    public boolean hasLine(int line)
    {
        return line >= 0 && line < this.text.size();
    }

    /**
     * Whether a line is hidden by a code fold. Other text elements leave this
     * as {@code false}.
     */
    protected boolean isLineHidden(int line)
    {
        return false;
    }

    protected int getNextVisibleLine(int line, int direction)
    {
        while (line >= 0 && line < this.text.size())
        {
            if (!this.isLineHidden(line))
            {
                return line;
            }

            line += direction;
        }

        return -1;
    }

    protected int getLastVisibleLine()
    {
        return this.getNextVisibleLine(this.text.size() - 1, -1);
    }

    public Cursor getMin()
    {
        return this.selection.isThisLessTo(this.cursor) ? this.selection : this.cursor;
    }

    public Cursor getMax()
    {
        return this.selection.isThisLessTo(this.cursor) ? this.cursor : this.selection;
    }

    /* Moving cursor API */

    public void moveCursor(int x, int y)
    {
        this.moveCursor(x, y, true);
    }

    public void moveCursor(int x, int y, boolean jumpLine)
    {
        if (!this.hasLine(this.cursor.line))
        {
            return;
        }

        String line = this.text.get(this.cursor.line).text;

        if (x != 0)
        {
            int nx = this.cursor.offset + (x > 0 ? 1 : -1);

            if (nx < 0)
            {
                if (jumpLine)
                {
                    int previous = this.getNextVisibleLine(this.cursor.line - 1, -1);

                    if (previous != -1)
                    {
                        this.cursor.line = previous;
                        this.moveCursorToLineEnd();
                    }
                }
                else
                {
                    this.moveCursorToLineStart();
                }
            }
            else if (nx > line.length())
            {
                if (jumpLine)
                {
                    int next = this.getNextVisibleLine(this.cursor.line + 1, 1);

                    if (next != -1)
                    {
                        this.cursor.line = next;
                        this.moveCursorToLineStart();
                    }
                }
                else
                {
                    this.moveCursorToLineEnd();
                }
            }
            else
            {
                this.cursor.offset = nx;
            }
        }

        if (y != 0)
        {
            int ny = this.getNextVisibleLine(this.cursor.line + (y > 0 ? 1 : -1), y > 0 ? 1 : -1);

            if (ny != -1)
            {
                this.cursor.line = ny;
                this.cursor.offset = MathUtils.clamp(this.cursor.offset, 0, this.text.get(this.cursor.line).text.length());
            }
        }
    }

    public void moveCursorToLineStart()
    {
        this.cursor.offset = 0;
    }

    public void moveCursorToLineEnd()
    {
        if (this.hasLine(this.cursor.line))
        {
            this.cursor.offset = this.text.get(this.cursor.line).text.length();
        }
    }

    public void moveCursorTo(Cursor cursor, int x, int y)
    {
        x -= this.area.x + this.padding;
        y -= this.area.y + this.padding;

        x += this.horizontal.scroll - this.getShiftX();
        y += this.vertical.scroll;

        /* Wrapped and unwrapped move to cursor require two different versions
         * of the same operation due to complexity of wrapped data structure */
        if (this.wrapping)
        {
            this.moveToCursorWrapped(cursor, x, y);
        }
        else
        {
            this.moveCursorToUnwrapped(cursor, x, y);
        }
    }

    private void moveToCursorWrapped(Cursor cursor, int x, int y)
    {
        if (this.text.isEmpty())
        {
            return;
        }

        T current = null;
        int line = y < 0 ? 0 : y / this.lineHeight;
        int l = 0;
        int s = 0;

        for (int i = 0, c = this.text.size(); i < c; i++)
        {
            if (this.isLineHidden(i))
            {
                continue;
            }

            T textLine = this.text.get(i);

            if (line >= l && line < l + textLine.getLines())
            {
                current = textLine;
                cursor.line = i;
                s = line - l;

                break;
            }

            l += textLine.getLines();
        }

        if (current == null)
        {
            int last = this.getLastVisibleLine();

            if (last < 0)
            {
                last = this.text.size() - 1;
            }

            current = this.text.get(last);
            cursor.line = last;
            s = current.getLines() - 1;
        }

        cursor.offset = 0;

        String lineText = current.text;

        if (current.wrappedLines != null)
        {
            for (int i = 0; i < s; i++)
            {
                cursor.offset += current.wrappedLines.get(i).length();
            }

            lineText = current.wrappedLines.get(s);
        }

        int w = 0;

        if (x > this.font.getWidth(lineText))
        {
            cursor.offset += lineText.length();

            return;
        }
        else if (x < 0)
        {
            return;
        }

        int i = 0;

        while (x > w)
        {
            w = this.font.getWidth(lineText.substring(0, i));

            cursor.offset += 1;
            i += 1;
        }

        if (cursor.offset > 0)
        {
            cursor.offset -= 2;
        }
    }

    private void moveCursorToUnwrapped(Cursor cursor, int x, int y)
    {
        int targetLine = -1;
        int top = 0;
        int target = Math.max(0, y);

        for (int i = 0; i < this.text.size(); i++)
        {
            if (this.isLineHidden(i))
            {
                continue;
            }

            T textLine = this.text.get(i);

            targetLine = i;

            if (target < top + textLine.getLines() * this.lineHeight)
            {
                break;
            }

            top += textLine.getLines() * this.lineHeight;
        }

        if (targetLine == -1)
        {
            targetLine = this.getLastVisibleLine();
        }

        cursor.line = Math.max(0, targetLine);

        String line = this.text.get(cursor.line).text;
        int w = this.font.getWidth(line);

        if (x <= 0)
        {
            this.moveCursorToLineStart();
        }
        else if (x > w)
        {
            this.moveCursorToLineEnd();
        }
        else
        {
            cursor.offset = 0;
            w = this.font.getWidth(cursor.start(line));

            while (x > w)
            {
                w = this.font.getWidth(cursor.start(line, 1));

                cursor.offset += 1;
            }

            if (cursor.offset > 0)
            {
                cursor.offset -= 1;
            }
        }
    }

    public void moveViewportToCursor()
    {
        if (!this.hasLine(this.cursor.line))
        {
            return;
        }

        Vector2d pos = this.getCursorPosition(this.cursor);

        pos.x += this.horizontal.scroll;
        pos.y += this.vertical.scroll;

        int w = 4;
        int h = this.lineHeight;

        this.horizontal.scrollIntoView((int) pos.x, w + this.padding * 2, this.getShiftX());
        this.vertical.scrollIntoView((int) pos.y, h + this.padding * 2, this.getShiftX());
    }

    /* Focusable */

    @Override
    public boolean isFocused()
    {
        return this.focused;
    }

    @Override
    public void focus(GuiContext context)
    {
        this.focused = true;

        Keyboard.enableRepeatEvents(true);
    }

    @Override
    public void unfocus(GuiContext context)
    {
        this.focused = false;

        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void selectAll(GuiContext context)
    {
        this.selectAll();
    }

    @Override
    public void unselect(GuiContext context)
    {
        this.deselect();
    }

    /* GUI input handling */

    @Override
    public void resize()
    {
        super.resize();

        if (this.lastW != this.area.w)
        {
            this.lastW = this.area.w;

            this.recalculateWrapping();
        }

        this.recalculateSizes();
        this.horizontal.clamp();
        this.vertical.clamp();
    }

    public void recalculate()
    {
        for (T textLine : this.text)
        {
            this.calculateWrappedLine(textLine);
        }

        this.recalculateSizes();
    }

    protected void recalculateWrapping()
    {
        if (this.wrapping)
        {
            for (T textLine : this.text)
            {
                this.calculateWrappedLine(textLine);
            }
        }
    }

    protected void calculateWrappedLine(T textLine)
    {
        if (this.wrapping)
        {
            textLine.calculateWrappedLines(this.font, this.getWrappedWidth());
        }
        else
        {
            textLine.resetWrapping();
        }
    }

    protected void recalculateSizes()
    {
        int w = 0;
        int h = 0;

        for (int i = 0; i < this.text.size(); i++)
        {
            T textLine = this.text.get(i);

            if (!this.wrapping)
            {
                w = Math.max(this.font.getWidth(textLine.text), w);
            }

            if (!this.isLineHidden(i))
            {
                h += textLine.getLines() * this.lineHeight;
            }
        }

        int offset = this.getShiftX();

        this.horizontal.copy(this.area);
        this.horizontal.x += offset;
        this.horizontal.w -= offset;
        this.horizontal.scrollSize = this.wrapping ? w : this.getHorizontalSize(w);

        this.vertical.copy(this.area);
        this.vertical.scrollSize = h - (this.lineHeight - this.font.fontHeight) + this.padding * 2;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (this.horizontal.mouseClicked(context) || this.vertical.mouseClicked(context))
        {
            return true;
        }

        boolean wasFocused = this.focused;
        boolean shift = mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown();

        this.focused = this.area.isInside(context);

        if (this.focused)
        {
            if (context.mouseButton == 0)
            {
                if (System.currentTimeMillis() < this.lastClick)
                {
                    this.selectGroup(0, true);
                    this.lastClick -= 500;
                }
                else
                {
                    if (!shift)
                    {
                        this.deselect();

                        this.dragging = 1;
                    }
                    else if (!this.isSelected())
                    {
                        this.startSelecting();
                    }

                    this.moveCursorTo(this.cursor, context.mouseX, context.mouseY);
                    this.lastClick = System.currentTimeMillis() + 200;
                }
            }
            else if (context.mouseButton == 2)
            {
                this.dragging = 3;
            }

            this.lastMX = context.mouseX;
            this.lastMY = context.mouseY;
        }

        if (wasFocused != this.focused)
        {
            context.focus(wasFocused ? null : this);
        }

        return this.focused;
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (super.mouseScrolled(context))
        {
            return true;
        }

        boolean shift = mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown();

        if (!this.isSmoothScrolling())
        {
            if (shift)
            {
                return this.horizontal.mouseScroll(context);
            }

            if (this.vertical.scrollSize < this.area.h)
            {
                return false;
            }

            return this.vertical.mouseScroll(context);
        }

        if (!this.area.isInside(context))
        {
            return false;
        }

        if (shift ? this.horizontal.scrollSize < this.area.w : this.vertical.scrollSize < this.area.h)
        {
            return false;
        }

        if (!this.smoothScrollActive)
        {
            this.targetScrollX = this.horizontal.scroll;
            this.targetScrollY = this.vertical.scroll;
        }

        int delta = (int) Math.copySign((shift ? this.horizontal : this.vertical).scrollSpeed, context.mouseWheel);

        if (shift)
        {
            this.targetScrollX = this.clampScroll(this.horizontal, this.targetScrollX + delta, true);
        }
        else
        {
            this.targetScrollY = this.clampScroll(this.vertical, this.targetScrollY + delta, false);
        }

        this.smoothScrollActive = true;

        return true;
    }

    private boolean isSmoothScrolling()
    {
        return Mappet.smoothAnimations != null && Mappet.smoothAnimations.get();
    }

    private float getSmoothFactor()
    {
        if (Mappet.smoothness == null)
        {
            return 0.35F;
        }

        /* 1 = snappy, 10 = soft and slow. */
        return Math.max(0.05F, Math.min(0.6F, 0.6F - (Mappet.smoothness.get() - 1F) * 0.045F));
    }

    private int clampScroll(ScrollArea area, int value, boolean horizontal)
    {
        int max = Math.max(0, area.scrollSize - (horizontal ? area.w : area.h));

        return Math.max(0, Math.min(value, max));
    }

    private int interpolateScroll(int current, int target, float factor)
    {
        int next = (int) Math.round(current + (target - current) * factor);

        return Math.abs(target - next) <= 1 ? target : next;
    }

    private void drawCursor(GuiContext context, int x, int y, int alpha)
    {
        if (!this.isSmoothScrolling())
        {
            this.smoothCaretX = x;
            this.smoothCaretY = y;
            this.smoothCaretInitialized = true;
        }
        else if (!this.smoothCaretInitialized)
        {
            this.smoothCaretX = x;
            this.smoothCaretY = y;
            this.smoothCaretInitialized = true;
        }
        else
        {
            float factor = this.getSmoothFactor();

            this.smoothCaretX += (x - this.smoothCaretX) * factor;
            this.smoothCaretY += (y - this.smoothCaretY) * factor;
        }

        int cx = (int) Math.round(this.smoothCaretX);
        int cy = (int) Math.round(this.smoothCaretY);

        GuiDraw.drawRect(cx, cy - 1, cx + 1, cy + this.font.fontHeight + 1, alpha + 0xffffff);
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        super.mouseReleased(context);

        this.horizontal.mouseReleased(context);
        this.vertical.mouseReleased(context);
        this.dragging = 0;
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (super.keyTyped(context))
        {
            return true;
        }

        if (!this.focused)
        {
            return false;
        }

        if (context.keyCode == Keyboard.KEY_ESCAPE)
        {
            context.unfocus();
            /* Unfocus, but let ESC continue to the overlay/screen so one
             * press closes it instead of requiring a second press. */
            return false;
        }

        boolean ctrl = mchorse.mclib.client.gui.utils.GuiUtils.isCtrlKeyDown();
        boolean shift = mchorse.mclib.client.gui.utils.GuiUtils.isShiftKeyDown();

        TextEditUndo undo = new TextEditUndo(this);

        if (this.handleKeys(context, undo, ctrl, shift))
        {
            this.moveViewportToCursor();
        }

        if (undo.ready)
        {
            this.undo.pushUndo(undo);
        }

        this.update = context.tick + 20;
        this.horizontal.clamp();
        this.vertical.clamp();

        return false;
    }

    /**
     * Handle multiline text editor keybinds
     */
    protected boolean handleKeys(GuiContext context, TextEditUndo undo, boolean ctrl, boolean shift)
    {
        /* Undo/redo */
        if (ctrl && context.keyCode == Keyboard.KEY_Z)
        {
            return this.undo.undo(this);
        }
        else if (ctrl && context.keyCode == Keyboard.KEY_Y)
        {
            return this.undo.redo(this);
        }
        /* Select all */
        else if (ctrl && context.keyCode == Keyboard.KEY_A)
        {
            this.selectAll();
        }
        /* Cursor and navigation */
        else if (context.keyCode == Keyboard.KEY_UP || context.keyCode == Keyboard.KEY_DOWN || context.keyCode == Keyboard.KEY_RIGHT || context.keyCode == Keyboard.KEY_LEFT)
        {
            int x = context.keyCode == Keyboard.KEY_RIGHT ? 1 : (context.keyCode == Keyboard.KEY_LEFT ? -1 : 0);
            int y = context.keyCode == Keyboard.KEY_UP ? -1 : (context.keyCode == Keyboard.KEY_DOWN ? 1 : 0);

            if (x != 0 && ctrl)
            {
                if (!this.selectGroup(x, shift))
                {
                    this.checkSelection(shift);
                    this.moveCursor(x, 0);
                }
            }
            else
            {
                this.checkSelection(shift);
                this.moveCursor(x, y);
            }

            return true;
        }
        else if (context.keyCode == Keyboard.KEY_HOME)
        {
            this.checkSelection(shift);
            this.moveCursorToLineStart();

            return true;
        }
        else if (context.keyCode == Keyboard.KEY_END)
        {
            this.checkSelection(shift);
            this.moveCursorToLineEnd();

            return true;
        }
        /* Copy, cut and paste */
        else if (ctrl && (context.keyCode == Keyboard.KEY_C || context.keyCode == Keyboard.KEY_X) && this.isSelected())
        {
            mchorse.mclib.client.gui.utils.GuiUtils.setClipboardString(this.getSelectedText());

            if (context.keyCode == Keyboard.KEY_X)
            {
                this.deleteSelection();
                this.deselect();

                undo.ready().post("", this.cursor, this.selection);
            }

            return context.keyCode == Keyboard.KEY_X;
        }
        else if (ctrl && context.keyCode == Keyboard.KEY_V)
        {
            String pasted = mchorse.mclib.client.gui.utils.GuiUtils.getClipboardString();

            this.deleteSelection();
            this.deselect();
            this.writeString(pasted);

            undo.ready().post(pasted, this.cursor, this.selection);

            return true;
        }
        else if (ctrl && context.keyCode == Keyboard.KEY_D)
        {
            this.deselect();
            String copy = this.text.get(this.cursor.line).text;
            this.moveCursorToLineEnd();
            this.writeNewLine();
            this.moveCursorToLineStart();

            this.writeString(copy);

            undo.ready().post(copy + "\n" + copy, this.cursor, this.selection);

            return true;
        }
        /* Text input */
        else if (context.keyCode == Keyboard.KEY_TAB)
        {
            this.keyTab(undo.ready());
            undo.post(undo.postText, this.cursor, this.selection);

            return true;
        }
        else if (ctrl && context.keyCode == Keyboard.KEY_SLASH)
        {
            this.toggleComments(undo);

            return true;
        }
        else if (context.keyCode == Keyboard.KEY_RETURN)
        {
            this.keyNewLine(undo.ready());
            undo.post(undo.postText, this.cursor, this.selection);

            return true;
        }
        else if (context.keyCode == Keyboard.KEY_BACK || context.keyCode == Keyboard.KEY_DELETE)
        {
            boolean delete = context.keyCode == Keyboard.KEY_DELETE;

            if (this.isSelected())
            {
                this.deleteSelection();
                this.deselect();
            }
            else
            {
                if (delete)
                {
                    int measure = ctrl ? Math.max(this.measureGroup(1, this.cursor), 1) : 1;

                    for (int i = 0; i < measure; i++)
                    {
                        this.moveCursor(1, 0);
                        undo.text = undo.text + this.deleteCharacter();
                    }
                }
                else
                {
                    this.keyBackspace(undo, ctrl);
                }
            }

            undo.ready().post("", this.cursor, this.selection);

            return true;
        }
        else if (SharedConstants.isValidChar(context.typedChar))
        {
            String character = this.getFromChar(context.typedChar);

            if (!character.isEmpty())
            {
                this.deleteSelection();
                this.deselect();
                this.writeCharacter(character);
                this.moveCursor(1, 0);

                undo.ready().post(character, this.cursor, this.selection);
            }

            return true;
        }

        return false;
    }

    protected String getFromChar(char typedChar)
    {
        return String.valueOf(typedChar);
    }

    protected void keyNewLine(TextEditUndo undo)
    {
        this.deleteSelection();
        this.deselect();
        this.writeNewLine();

        undo.postText += "\n";
    }

    protected void keyBackspace(TextEditUndo undo, boolean ctrl)
    {
        int measure = ctrl ? Math.max(Math.abs(this.measureGroup(-1, this.cursor)), 1) : 1;

        for (int i = 0; i < measure; i++)
        {
            undo.text = this.deleteCharacter() + undo.text;
        }
    }

    protected void keyTab(TextEditUndo undo)
    {
        undo.postText = "    ";

        this.deleteSelection();
        this.deselect();
        this.writeString(undo.postText);
    }

    private void toggleComments(TextEditUndo undo)
    {
        int startLine;
        int endLine;
        boolean selecting = this.isSelected();
        Cursor before = new Cursor();

        before.copy(this.cursor);

        if (selecting)
        {
            Cursor min = this.getMin();
            Cursor max = this.getMax();

            startLine = min.line;
            endLine = max.line;
        }
        else
        {
            startLine = this.cursor.line;
            endLine = this.cursor.line;
        }

        if (!this.hasLine(startLine) || !this.hasLine(endLine))
        {
            return;
        }

        List<String> oldLines = new ArrayList<String>();
        boolean anyCode = false;
        boolean allCommented = true;

        for (int i = startLine; i <= endLine; i++)
        {
            String line = this.text.get(i).text;

            oldLines.add(line);

            if (!line.trim().isEmpty())
            {
                anyCode = true;

                if (!line.startsWith("//", leadingWhitespace(line)))
                {
                    allCommented = false;
                }
            }
        }

        if (!anyCode)
        {
            return;
        }

        boolean uncomment = allCommented;
        List<String> newLines = new ArrayList<String>();

        for (String line : oldLines)
        {
            if (line.trim().isEmpty())
            {
                newLines.add(line);

                continue;
            }

            int indent = leadingWhitespace(line);

            if (uncomment)
            {
                newLines.add(line.substring(0, indent) + line.substring(indent + 2));
            }
            else
            {
                newLines.add(line.substring(0, indent) + "//" + line.substring(indent));
            }
        }

        String oldText = String.join("\n", oldLines);
        String newText = String.join("\n", newLines);

        if (oldText.equals(newText))
        {
            return;
        }

        Cursor start = new Cursor(startLine, 0);
        Cursor end = new Cursor(endLine, oldLines.get(oldLines.size() - 1).length());

        this.cursor.copy(end);
        this.selection.copy(start);
        this.deleteSelection();
        this.writeString(newText);

        if (selecting)
        {
            this.cursor.set(startLine + newLines.size() - 1, newLines.get(newLines.size() - 1).length());
            this.selection.copy(start);
        }
        else
        {
            String line = newLines.get(0);
            int indent = leadingWhitespace(line);
            int offset = before.offset;

            if (uncomment)
            {
                offset = offset >= indent + 2 ? offset - 2 : Math.min(offset, indent);
            }
            else if (offset >= indent)
            {
                offset += 2;
            }

            this.cursor.set(startLine, Math.max(0, Math.min(offset, line.length())));
            this.deselect();
        }

        undo.text = oldText;
        undo.cursor.copy(start);
        undo.selection.copy(end);
        undo.ready().post(newText, this.cursor, this.selection);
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

    @Override
    public void draw(GuiContext context)
    {
        this.handleLogic(context);

        if (this.background)
        {
            this.drawBackground();
        }

        super.draw(context);

        GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);

        int x = this.area.x + this.padding;
        int y = this.area.y + this.padding;

        Cursor min = this.getMin();
        Cursor max = this.getMax();

        if (this.isSelected())
        {
            this.drawSelectionBar(x, y, min, max);
        }

        for (int i = 0, ci = this.text.size(); i < ci; i++)
        {
            if (this.isLineHidden(i))
            {
                continue;
            }

            T textLine = this.text.get(i);
            String line = textLine.text;
            int newX = x - this.horizontal.scroll + this.getShiftX();
            int newY = y - this.vertical.scroll;

            if (newY > this.area.ey())
            {
                break;
            }

            boolean drawCursor = this.cursor.line == i && this.focused;
            int lines = textLine.getLines() - 1;

            if (newY + this.font.fontHeight + lines * this.lineHeight >= this.area.y)
            {
                this.drawLineBackground(line, i, newX, newY, textLine.getLines() * this.lineHeight);

                int cursorW = 0;
                int cursorA = 0;

                if (drawCursor)
                {
                    cursorW = line.isEmpty() ? 0 : this.font.getWidth(this.cursor.start(line));
                    cursorA = (int) (Math.sin((context.tick + context.partialTicks) / 2D) * 127.5 + 127.5) << 24;
                }

                if (textLine.wrappedLines == null)
                {
                    if (drawCursor)
                    {
                        this.drawCursor(context, newX + cursorW, newY, cursorA);
                    }

                    this.drawTextLine(line, i, 0, newX, newY);
                }
                else
                {
                    int wrappedW = 0;

                    for (int j = 0, cj = textLine.wrappedLines.size(); j < cj; j++)
                    {
                        String wrappedLine = textLine.wrappedLines.get(j);
                        int lineW = this.font.getWidth(wrappedLine);
                        int lineY = newY + j * this.lineHeight;

                        if (cursorW >= wrappedW && cursorW < wrappedW + lineW || this.cursor.offset >= textLine.text.length())
                        {
                            this.drawCursor(context, newX + cursorW - wrappedW, lineY, cursorA);
                        }

                        this.drawTextLine(wrappedLine, i, j, newX, lineY);
                        wrappedW += lineW;
                    }
                }
            }

            y += textLine.getLines() * this.lineHeight;
        }

        this.horizontal.drawScrollbar();
        this.vertical.drawScrollbar();

        this.drawForeground(context);

        GuiDraw.unscissor(context);
    }

    protected int getShiftX()
    {
        return 0;
    }

    protected int getHorizontalSize(int w)
    {
        return w + this.padding * 2 + this.getShiftX();
    }

    protected void drawLineBackground(String line, int i, int nx, int ny, int height)
    {}

    protected void drawTextLine(String line, int i, int j, int nx, int ny)
    {
        mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawString(this.font, line, nx, ny, this.textColor, this.textShadow);
    }

    protected void drawBackground()
    {
        this.area.draw(0xffa0a0a0);
        this.area.draw(0xff000000, 1);
    }

    protected void drawForeground(GuiContext context)
    {
    }

    /**
     * Handle dragging scrollbars and selecting text
     */
    private void handleLogic(GuiContext context)
    {
        if (this.update > this.lastUpdate)
        {
            this.lastUpdate = this.update;

            if (this.callback != null)
            {
                this.callback.accept(this.getText());
            }
        }

        if (this.dragging == 1 && (Math.abs(context.mouseX - this.lastMX) > 4 || Math.abs(context.mouseY - this.lastMY) > 4))
        {
            this.startSelecting();
            this.dragging = 2;
        }

        if (this.focused && this.dragging == 2)
        {
            this.moveCursorTo(this.cursor, context.mouseX, context.mouseY);
            this.moveViewportToCursor();
        }

        if (this.dragging == 3)
        {
            this.smoothScrollActive = false;
            this.horizontal.scroll += this.lastMX - context.mouseX;
            this.horizontal.clamp();

            this.vertical.scroll += this.lastMY - context.mouseY;
            this.vertical.clamp();

            this.lastMX = context.mouseX;
            this.lastMY = context.mouseY;
        }

        if (this.horizontal.dragging || this.vertical.dragging)
        {
            this.smoothScrollActive = false;
        }

        this.horizontal.drag(context);
        this.vertical.drag(context);

        if (this.smoothScrollActive && this.isSmoothScrolling())
        {
            float factor = this.getSmoothFactor();

            this.horizontal.scroll = this.interpolateScroll(this.horizontal.scroll, this.targetScrollX, factor);
            this.vertical.scroll = this.interpolateScroll(this.vertical.scroll, this.targetScrollY, factor);

            if (this.horizontal.scroll == this.targetScrollX && this.vertical.scroll == this.targetScrollY)
            {
                this.smoothScrollActive = false;
            }
        }
        else
        {
            this.targetScrollX = this.horizontal.scroll;
            this.targetScrollY = this.vertical.scroll;
        }
    }

    /**
     * Draw background text selection
     */
    private void drawSelectionBar(int x, int y, Cursor min, Cursor max)
    {
        Vector2d minPos = this.getCursorPosition(min);
        Vector2d maxPos = this.getCursorPosition(max);

        this.drawSelectionArea(x + (int) minPos.x, y + (int) minPos.y, x + (int) maxPos.x, y + (int) maxPos.y);
    }

    protected Vector2d getCursorPosition(Cursor cursor)
    {
        Vector2d pos = new Vector2d();

        if (this.wrapping)
        {
            this.getCusrorPositionWrapped(cursor, pos);
        }
        else
        {
            String line = this.text.get(cursor.line).text;
            int y = 0;

            for (int i = 0; i < cursor.line; i++)
            {
                if (!this.isLineHidden(i))
                {
                    y += this.lineHeight;
                }
            }

            pos.x = this.font.getWidth(cursor.start(line));
            pos.y = y;
        }

        pos.x = pos.x - this.horizontal.scroll + this.getShiftX();
        pos.y = pos.y - this.vertical.scroll;

        return pos;
    }

    private void getCusrorPositionWrapped(Cursor cursor, Vector2d pos)
    {
        int lines = 0;
        int offset = 0;

        for (int i = 0, c = this.text.size(); i < c; i++)
        {
            if (this.isLineHidden(i))
            {
                continue;
            }

            T textLine = this.text.get(i);
            int textLines = textLine.getLines();

            if (i == cursor.line)
            {
                if (textLine.wrappedLines == null)
                {
                    offset = this.font.getWidth(cursor.start(textLine.text));
                }
                else
                {
                    int textOffset = 0;

                    for (int j = 0; j < textLine.wrappedLines.size(); j++)
                    {
                        String wrappedLine = textLine.wrappedLines.get(j);

                        if (cursor.offset >= textOffset && cursor.offset < textOffset + wrappedLine.length())
                        {
                            offset = this.font.getWidth(wrappedLine.substring(0, cursor.offset - textOffset));

                            break;
                        }

                        lines += 1;
                        textOffset += wrappedLine.length();
                    }

                    if (cursor.offset >= textLine.text.length())
                    {
                        lines -= 1;
                        offset = this.font.getWidth(textLine.wrappedLines.get(textLine.wrappedLines.size() - 1));
                    }
                }

                break;
            }

            lines += textLines;
        }

        pos.x = offset;
        pos.y = lines * this.lineHeight;
    }

    private void drawSelectionArea(int x1, int y1, int x2, int y2)
    {
        final int selectionPad = 2;
        int color = ColorUtils.HALF_BLACK + McLib.primaryColor.get();

        boolean middle = y2 > y1 + this.lineHeight;
        boolean bottom = y2 > y1;

        int endX = bottom || middle ? this.area.ex() : x2 + selectionPad;
        int endY = bottom && !middle ? y2 : y1 + this.font.fontHeight;

        if (!bottom && !middle)
        {
            endY += selectionPad;
        }

        GuiDraw.drawRect(x1 - selectionPad, y1 - selectionPad, endX, endY, color);

        if (middle)
        {
            GuiDraw.drawRect(this.area.x, y1 + this.font.fontHeight, this.area.ex(), y2, color);
        }

        if (bottom)
        {
            GuiDraw.drawRect(this.area.x, y2, x2 + selectionPad, y2 + this.font.fontHeight + selectionPad, color);
        }
    }
}
