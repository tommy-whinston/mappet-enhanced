package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Lazily computed matching bracket pairs for the script editor.
 *
 * <p>The scanner skips brackets inside line comments, block comments and
 * string literals, and pairs them with a stack. The result is cached until
 * {@link #invalidate()} is called.</p>
 */
public class BracketMatcher
{
    private List<BracketPair> pairs;

    public void invalidate()
    {
        this.pairs = null;
    }

    public List<BracketPair> getPairs(List<HighlightedTextLine> text)
    {
        if (this.pairs != null)
        {
            return this.pairs;
        }

        this.pairs = new ArrayList<BracketPair>();

        List<Bracket> stack = new ArrayList<Bracket>();
        boolean blockComment = false;
        char string = '\0';
        boolean escape = false;

        for (int i = 0; i < text.size(); i++)
        {
            String line = text.get(i).text;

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
                    this.pairs.add(new BracketPair(bracket.line, bracket.column, i, c));
                }
            }

            if (string != '`')
            {
                string = '\0';
            }

            escape = false;
        }

        return this.pairs;
    }

    public BracketPair findAtCursor(List<HighlightedTextLine> text, int line, int offset)
    {
        for (BracketPair pair : this.getPairs(text))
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

    public static class BracketPair
    {
        public final int openLine;
        public final int openColumn;
        public final int closeLine;
        public final int closeColumn;

        public BracketPair(int openLine, int openColumn, int closeLine, int closeColumn)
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
}
