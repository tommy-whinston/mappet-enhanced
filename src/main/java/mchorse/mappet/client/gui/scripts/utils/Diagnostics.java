package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostics state for the script editor: parser/compiler messages grouped
 * by line, with the same line refinement and message cleanup that the editor
 * used to do inline.
 */
public class Diagnostics
{
    private static final Pattern ERROR_LOCATION_PATTERN = Pattern.compile("<eval>:(\\d+):(\\d+)");

    private final Map<Integer, List<ScriptDiagnostic>> byLine = new HashMap<Integer, List<ScriptDiagnostic>>();

    public void setDiagnostics(List<ScriptDiagnostic> diagnostics, List<HighlightedTextLine> text)
    {
        this.byLine.clear();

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

            int line = this.refineErrorLine(text, diagnostic.line - 1);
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

            List<ScriptDiagnostic> lineDiagnostics = this.byLine.get(line);

            if (lineDiagnostics == null)
            {
                lineDiagnostics = new ArrayList<ScriptDiagnostic>();
                this.byLine.put(line, lineDiagnostics);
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
    }

    /**
     * Nashorn points at the token where parsing failed, which is often the
     * closing brace after a dangling member access like a lone dot. Move the
     * highlight back to the incomplete line in that case.
     */
    private int refineErrorLine(List<HighlightedTextLine> lines, int error)
    {
        if (lines.isEmpty())
        {
            return error;
        }

        error = Math.max(0, Math.min(error, lines.size() - 1));

        for (int i = error, checked = 0; i >= 0 && checked < 8; i--, checked++)
        {
            String text = lines.get(i).text.trim();

            if (text.isEmpty() || text.startsWith("//"))
            {
                continue;
            }

            boolean danglingDot = text.equals(".")
                    || text.endsWith(".") && text.length() > 1 && !Character.isDigit(text.charAt(text.length() - 2));

            if (danglingDot && !this.hasMemberContinuation(lines, i))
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

    private boolean hasMemberContinuation(List<HighlightedTextLine> lines, int line)
    {
        for (int i = line + 1; i < lines.size() && i <= line + 8; i++)
        {
            String text = lines.get(i).text.trim();

            if (text.isEmpty() || text.startsWith("//"))
            {
                continue;
            }

            char first = text.charAt(0);

            return isWordChar(first) || first == '[';
        }

        return false;
    }

    private static boolean isWordChar(char character)
    {
        return Character.isLetterOrDigit(character) || character == '_' || character == '$';
    }

    public boolean has(int line)
    {
        return this.byLine.containsKey(line);
    }

    public List<ScriptDiagnostic> get(int line)
    {
        return this.byLine.get(line);
    }

    public Set<Integer> getLines()
    {
        return this.byLine.keySet();
    }

    public boolean isEmpty()
    {
        return this.byLine.isEmpty();
    }

    public void clear()
    {
        this.byLine.clear();
    }
}
