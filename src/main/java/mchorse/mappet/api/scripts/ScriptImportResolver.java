package mchorse.mappet.api.scripts;

import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves Mappet script imports such as {@code import "player/script.js"}.
 *
 * <p>Imports are inlined in dependency order. Import statements are replaced
 * with blank lines, so line numbers in every script stay valid.</p>
 */
public final class ScriptImportResolver
{
    private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+([\"'])([^\"']+)\\1\\s*;?\\s*(?://.*)?$");
    private static final Pattern FUNCTION = Pattern.compile("\\bfunction\\s+([A-Za-z_$][A-Za-z0-9_$]*)\\s*\\(([^)]*)\\)");
    private static final Pattern VARIABLE = Pattern.compile("\\b(?:var|let|const)\\s+([A-Za-z_$][A-Za-z0-9_$]*)");

    private ScriptImportResolver()
    {}

    public static final class ImportStatement
    {
        public final String path;
        public final String id;
        public final int line;

        public ImportStatement(String path, String id, int line)
        {
            this.path = path;
            this.id = id;
            this.line = line;
        }
    }

    public static final class Symbol
    {
        public final String name;
        public final String arguments;
        public final boolean function;
        public final String source;

        public Symbol(String name, String arguments, boolean function, String source)
        {
            this.name = name;
            this.arguments = arguments;
            this.function = function;
            this.source = source;
        }
    }

    public static final class Result
    {
        public String code = "";
        public final List<ScriptRange> ranges = new ArrayList<ScriptRange>();
        public final Set<String> scripts = new LinkedHashSet<String>();
    }

    public static List<ImportStatement> parseImports(String code)
    {
        List<ImportStatement> imports = new ArrayList<ImportStatement>();

        if (code == null)
        {
            return imports;
        }

        String[] lines = code.split("\n", -1);

        for (int i = 0; i < lines.length; i++)
        {
            Matcher matcher = IMPORT.matcher(lines[i]);

            if (matcher.matches())
            {
                String path = matcher.group(2).trim();

                imports.add(new ImportStatement(path, normalizeId(path), i));
            }
        }

        return imports;
    }

    public static String stripImports(String code)
    {
        if (code == null)
        {
            return "";
        }

        String[] lines = code.split("\n", -1);

        for (int i = 0; i < lines.length; i++)
        {
            if (IMPORT.matcher(lines[i]).matches())
            {
                lines[i] = "";
            }
        }

        return String.join("\n", lines);
    }

    public static String normalizeId(String path)
    {
        if (path == null)
        {
            return null;
        }

        path = path.replace('\\', '/').trim();

        while (path.startsWith("./"))
        {
            path = path.substring(2);
        }

        while (path.startsWith("/"))
        {
            path = path.substring(1);
        }

        if (path.endsWith(".js"))
        {
            path = path.substring(0, path.length() - 3);
        }

        if (path.isEmpty() || path.contains("..") || path.contains(":"))
        {
            return null;
        }

        return path;
    }

    public static Result compose(String rootId, String rootCode, Function<String, String> loader) throws ScriptException
    {
        Result result = new Result();
        Set<String> visited = new LinkedHashSet<String>();
        StringBuilder source = new StringBuilder(0);

        append(rootId, rootCode, loader, visited, new LinkedHashSet<String>(), source, result);

        result.code = source.toString();

        return result;
    }

    private static void append(String scriptId, String code, Function<String, String> loader, Set<String> visited, Set<String> stack, StringBuilder source, Result result) throws ScriptException
    {
        if (!stack.add(scriptId))
        {
            throw new ScriptException("Circular import: " + scriptId);
        }

        for (ImportStatement statement : parseImports(code))
        {
            if (statement.id == null)
            {
                throw new ScriptException("Invalid import path: " + statement.path, scriptId, statement.line + 1);
            }

            if (statement.id.equals(scriptId) || visited.contains(statement.id))
            {
                continue;
            }

            if (stack.contains(statement.id))
            {
                throw new ScriptException("Circular import: " + statement.id, scriptId, statement.line + 1);
            }

            String imported = loader.apply(statement.id);

            if (imported == null)
            {
                throw new ScriptException("Missing imported script: " + statement.id, scriptId, statement.line + 1);
            }

            append(statement.id, imported, loader, visited, stack, source, result);
        }

        stack.remove(scriptId);

        if (!visited.add(scriptId))
        {
            return;
        }

        int line = countLines(source.toString());

        result.ranges.add(new ScriptRange(line, scriptId));
        result.scripts.add(scriptId);
        source.append(stripImports(code));

        if (!code.endsWith("\n"))
        {
            source.append('\n');
        }
    }

    private static int countLines(String text)
    {
        int lines = 0;

        for (int i = 0; i < text.length(); i++)
        {
            if (text.charAt(i) == '\n')
            {
                lines += 1;
            }
        }

        return lines;
    }

    public static List<Symbol> collectSymbols(String code, String source)
    {
        Map<String, Symbol> symbols = new LinkedHashMap<String, Symbol>();

        if (code == null)
        {
            return new ArrayList<Symbol>();
        }

        String clean = sanitize(code);
        Matcher functions = FUNCTION.matcher(clean);

        while (functions.find())
        {
            if (depthAt(clean, functions.start()) != 0)
            {
                continue;
            }

            String name = functions.group(1);

            symbols.put("f:" + name, new Symbol(name, functions.group(2).trim(), true, source));
        }

        Matcher variables = VARIABLE.matcher(clean);

        while (variables.find())
        {
            if (depthAt(clean, variables.start()) != 0)
            {
                continue;
            }

            String name = variables.group(1);

            symbols.putIfAbsent("v:" + name, new Symbol(name, "", false, source));
        }

        return new ArrayList<Symbol>(symbols.values());
    }

    private static String sanitize(String code)
    {
        StringBuilder builder = new StringBuilder(code.length());
        boolean blockComment = false;
        char string = '\0';
        boolean escape = false;

        for (int i = 0; i < code.length(); i++)
        {
            char character = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : '\0';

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
                    builder.append(character == '\n' ? '\n' : ' ');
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

                builder.append(character == '\n' ? '\n' : ' ');

                continue;
            }

            if (character == '/' && next == '/')
            {
                while (i < code.length() && code.charAt(i) != '\n')
                {
                    builder.append(' ');
                    i += 1;
                }

                if (i < code.length())
                {
                    builder.append('\n');
                }

                continue;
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

        return builder.toString();
    }

    private static int depthAt(String code, int index)
    {
        int depth = 0;

        for (int i = 0; i < index; i++)
        {
            char character = code.charAt(i);

            if (character == '{')
            {
                depth += 1;
            }
            else if (character == '}')
            {
                depth = Math.max(0, depth - 1);
            }
        }

        return depth;
    }
}
