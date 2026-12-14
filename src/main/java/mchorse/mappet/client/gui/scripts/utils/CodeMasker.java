package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Returns the script text with comments and string literals blanked out, so
 * declarations and usages inside them don't count as real code.
 *
 * <p>The result is cached until {@link #invalidate()} is called.</p>
 */
public class CodeMasker
{
    private List<String> lines;
    private boolean dirty = true;

    public void invalidate()
    {
        this.dirty = true;
    }

    public List<String> getLines(List<HighlightedTextLine> text)
    {
        if (!this.dirty && this.lines != null)
        {
            return this.lines;
        }

        List<String> lines = new ArrayList<String>();
        boolean blockComment = false;
        char string = '\0';
        boolean escape = false;

        for (HighlightedTextLine textLine : text)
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

        this.lines = lines;
        this.dirty = false;

        return lines;
    }
}
