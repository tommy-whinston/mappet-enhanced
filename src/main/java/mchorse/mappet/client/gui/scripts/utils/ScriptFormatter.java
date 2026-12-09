package mchorse.mappet.client.gui.scripts.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Conservative re-indentation formatter for script code.
 *
 * <p>The formatter only changes leading whitespace and strips trailing spaces.
 * It deliberately avoids rewriting tokens or line contents, so strings,
 * comments, regular expressions and unusual but valid Nashorn code keep their
 * meaning.</p>
 */
public final class ScriptFormatter
{
    private static final int INDENT = 4;

    private static final Set<String> REGEX_PREFIX_WORDS = new HashSet<String>(Arrays.asList(
            "return", "case", "throw", "typeof", "delete", "void", "new", "in", "of", "instanceof",
            "yield", "await"
    ));

    private ScriptFormatter()
    {}

    public static String format(String source)
    {
        if (source == null || source.isEmpty())
        {
            return source == null ? "" : source;
        }

        String text = source.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = text.split("\n", -1);
        StringBuilder result = new StringBuilder(text.length() + 32);
        State state = new State();

        for (int i = 0; i < lines.length; i++)
        {
            String raw = lines[i];
            boolean startsPreserved = state.blockComment || state.template;
            int depth = state.depth;

            scan(raw, state);

            boolean endsPreserved = state.blockComment || state.template;

            if (startsPreserved)
            {
                result.append(raw);
            }
            else
            {
                String content = raw.substring(leadingWhitespace(raw));

                if (!endsPreserved)
                {
                    content = trimTrailing(content);
                }

                if (content.trim().isEmpty())
                {
                    result.append("");
                }
                else
                {
                    int closing = 0;

                    while (closing < content.length() && content.charAt(closing) == '}')
                    {
                        closing += 1;
                    }

                    int indent = Math.max(0, depth - closing);

                    for (int j = 0; j < indent * INDENT; j++)
                    {
                        result.append(' ');
                    }

                    result.append(content);
                }
            }

            if (i < lines.length - 1)
            {
                result.append('\n');
            }
        }

        return result.toString();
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

    private static String trimTrailing(String line)
    {
        int end = line.length();

        while (end > 0 && Character.isWhitespace(line.charAt(end - 1)))
        {
            end -= 1;
        }

        return line.substring(0, end);
    }

    private static void scan(String line, State state)
    {
        boolean canStartRegex = true;
        boolean string = false;
        char quote = '\0';
        boolean escaped = false;

        for (int i = 0; i < line.length(); i++)
        {
            char character = line.charAt(i);
            char next = i + 1 < line.length() ? line.charAt(i + 1) : '\0';

            if (state.blockComment)
            {
                if (character == '*' && next == '/')
                {
                    state.blockComment = false;
                    i += 1;
                }

                continue;
            }

            if (state.template)
            {
                if (escaped)
                {
                    escaped = false;
                }
                else if (character == '\\')
                {
                    escaped = true;
                }
                else if (character == '`')
                {
                    state.template = false;
                    canStartRegex = false;
                }

                continue;
            }

            if (string)
            {
                if (escaped)
                {
                    escaped = false;
                }
                else if (character == '\\')
                {
                    escaped = true;
                }
                else if (character == quote)
                {
                    string = false;
                    canStartRegex = false;
                }

                continue;
            }

            if (character == '/' && next == '/')
            {
                break;
            }

            if (character == '/' && next == '*')
            {
                state.blockComment = true;
                i += 1;
                continue;
            }

            if (character == '"' || character == '\'')
            {
                string = true;
                quote = character;
                escaped = false;
                continue;
            }

            if (character == '`')
            {
                state.template = true;
                escaped = false;
                continue;
            }

            if (character == '/' && canStartRegex)
            {
                int end = scanRegex(line, i);

                if (end >= 0)
                {
                    i = end - 1;
                    canStartRegex = false;

                    continue;
                }
            }

            if (character == '{')
            {
                state.depth += 1;
                canStartRegex = true;
            }
            else if (character == '}')
            {
                state.depth = Math.max(0, state.depth - 1);
                canStartRegex = false;
            }
            else if (character == '(' || character == '[' || character == ',' || character == ';'
                    || character == ':' || character == '?' || character == '=' || character == '!'
                    || character == '&' || character == '|' || character == '+' || character == '-'
                    || character == '*' || character == '%' || character == '^' || character == '~'
                    || character == '<' || character == '>')
            {
                canStartRegex = true;
            }
            else if (Character.isJavaIdentifierPart(character))
            {
                int start = i;

                while (i + 1 < line.length() && Character.isJavaIdentifierPart(line.charAt(i + 1)))
                {
                    i += 1;
                }

                canStartRegex = REGEX_PREFIX_WORDS.contains(line.substring(start, i + 1));
            }
            else if (!Character.isWhitespace(character))
            {
                canStartRegex = false;
            }
        }
    }

    /**
     * Scan a regular expression literal and return the index after its flags,
     * or -1 when this looks like a division instead.
     */
    private static int scanRegex(String line, int start)
    {
        boolean characterClass = false;
        boolean escaped = false;

        for (int i = start + 1; i < line.length(); i++)
        {
            char character = line.charAt(i);

            if (escaped)
            {
                escaped = false;
            }
            else if (character == '\\')
            {
                escaped = true;
            }
            else if (character == '[')
            {
                characterClass = true;
            }
            else if (character == ']')
            {
                characterClass = false;
            }
            else if (character == '/' && !characterClass)
            {
                int end = i + 1;

                while (end < line.length() && Character.isJavaIdentifierPart(line.charAt(end)))
                {
                    end += 1;
                }

                return end;
            }
        }

        return -1;
    }

    private static final class State
    {
        int depth;
        boolean blockComment;
        boolean template;
    }
}
