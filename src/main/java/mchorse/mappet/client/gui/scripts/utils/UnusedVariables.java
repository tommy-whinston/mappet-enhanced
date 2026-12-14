package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Unused variable analysis for the script editor.
 *
 * <p>Works on the masked code lines from {@link CodeMasker}, so declarations
 * inside comments and strings are ignored. The result is cached until
 * {@link #invalidate()} is called.</p>
 */
public class UnusedVariables
{
    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final Pattern DECL_PATTERN = Pattern.compile("\\b(?:var|let|const)\\s+([^;]+)");

    private final Set<Integer> unusedLines = new HashSet<Integer>();
    private boolean dirty = true;

    public void invalidate()
    {
        this.dirty = true;
    }

    public boolean contains(int line)
    {
        return this.unusedLines.contains(line);
    }

    public void update(List<String> codeLines)
    {
        if (!this.dirty)
        {
            return;
        }

        this.dirty = false;

        Map<String, Integer> occurrences = new HashMap<String, Integer>();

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
     * Declared variable names mapped to the line where they were declared.
     * Used by the autocomplete to suggest local variables.
     */
    public Map<String, Integer> collectDeclared(List<String> codeLines)
    {
        Map<String, Integer> variables = new LinkedHashMap<String, Integer>();

        for (int i = 0; i < codeLines.size(); i++)
        {
            for (String name : getDeclaredNames(codeLines.get(i)))
            {
                variables.putIfAbsent(name, i);
            }
        }

        return variables;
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
}
