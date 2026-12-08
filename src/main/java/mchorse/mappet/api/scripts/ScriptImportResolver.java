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
 * Resolves Mappet script imports such as {@code import "player/script.js"},
 * {@code import ["a.js", "b.js"]} and multiple imports on one line.
 *
 * <p>Imports are inlined in dependency order. Import statements are replaced
 * with spaces, so line numbers in every script stay valid.</p>
 */
public final class ScriptImportResolver
{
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

    private static final class ScannedImport
    {
        private final List<String> paths;
        private final int start;
        private final int end;
        private final int line;

        private ScannedImport(List<String> paths, int start, int end, int line)
        {
            this.paths = paths;
            this.start = start;
            this.end = end;
            this.line = line;
        }
    }

    public static List<ImportStatement> parseImports(String code)
    {
        List<ImportStatement> imports = new ArrayList<ImportStatement>();

        if (code == null)
        {
            return imports;
        }

        for (ScannedImport statement : scanImports(code))
        {
            for (String path : statement.paths)
            {
                imports.add(new ImportStatement(path, normalizeId(path), statement.line));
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

        List<ScannedImport> imports = scanImports(code);

        if (imports.isEmpty())
        {
            return code;
        }

        char[] characters = code.toCharArray();

        for (ScannedImport statement : imports)
        {
            for (int i = statement.start; i < statement.end; i++)
            {
                if (characters[i] != '\n' && characters[i] != '\r')
                {
                    characters[i] = ' ';
                }
            }
        }

        return new String(characters);
    }

    private static List<ScannedImport> scanImports(String code)
    {
        List<ScannedImport> imports = new ArrayList<ScannedImport>();
        int length = code.length();
        int line = 0;
        int index = 0;
        boolean lineComment = false;
        boolean blockComment = false;
        char quote = '\0';
        char lastSignificant = '\0';
        boolean escape = false;

        while (index < length)
        {
            char character = code.charAt(index);
            char next = index + 1 < length ? code.charAt(index + 1) : '\0';

            if (character == '\n')
            {
                line += 1;
                lineComment = false;

                if (quote == '\0')
                {
                    lastSignificant = '\n';
                }

                index += 1;
                continue;
            }

            if (lineComment)
            {
                index += 1;
                continue;
            }

            if (blockComment)
            {
                if (character == '*' && next == '/')
                {
                    blockComment = false;
                    index += 2;
                }
                else
                {
                    index += 1;
                }

                continue;
            }

            if (quote != '\0')
            {
                if (escape)
                {
                    escape = false;
                }
                else if (character == '\\')
                {
                    escape = true;
                }
                else if (character == quote)
                {
                    quote = '\0';
                }

                index += 1;
                continue;
            }

            if (character == '/' && next == '/')
            {
                lineComment = true;
                index += 2;
                continue;
            }

            if (character == '/' && next == '*')
            {
                blockComment = true;
                index += 2;
                continue;
            }

            if (character == '\'' || character == '"' || character == '`')
            {
                quote = character;
                lastSignificant = 's';
                index += 1;
                continue;
            }

            if (canStartStatement(lastSignificant) && isImportKeyword(code, index))
            {
                ScannedImport statement = parseImport(code, index, line);

                if (statement != null)
                {
                    imports.add(statement);
                    line += countLines(code, index, statement.end);
                    lastSignificant = ';';
                    index = statement.end;
                    continue;
                }
            }

            if (!Character.isWhitespace(character))
            {
                lastSignificant = character;
            }

            index += 1;
        }

        return imports;
    }

    private static boolean canStartStatement(char character)
    {
        return character == '\0' || character == ';' || character == '{' || character == '}' || character == '\n';
    }

    private static boolean isImportKeyword(String code, int index)
    {
        if (!code.startsWith("import", index))
        {
            return false;
        }

        int next = index + 6;

        if (next >= code.length())
        {
            return false;
        }

        char character = code.charAt(next);

        return Character.isWhitespace(character) || character == '[' || character == '\'' || character == '"';
    }

    private static ScannedImport parseImport(String code, int start, int line)
    {
        int length = code.length();
        int index = skipSpaceAndComments(code, start + 6);

        if (index >= length)
        {
            return null;
        }

        List<String> paths = new ArrayList<String>();
        char character = code.charAt(index);

        if (character == '\'' || character == '"')
        {
            int[] cursor = {index};
            String path = readString(code, cursor);

            if (path == null)
            {
                return null;
            }

            paths.add(path);
            index = cursor[0];
        }
        else if (character == '[')
        {
            index += 1;

            while (true)
            {
                index = skipSpaceAndComments(code, index);

                if (index >= length)
                {
                    return null;
                }

                character = code.charAt(index);

                if (character == ']')
                {
                    index += 1;
                    break;
                }

                int[] cursor = {index};
                String path = readString(code, cursor);

                if (path == null)
                {
                    return null;
                }

                paths.add(path);
                index = skipSpaceAndComments(code, cursor[0]);

                if (index >= length)
                {
                    return null;
                }

                character = code.charAt(index);

                if (character == ',')
                {
                    index += 1;
                }
                else if (character == ']')
                {
                    index += 1;
                    break;
                }
                else
                {
                    return null;
                }
            }
        }
        else
        {
            return null;
        }

        index = skipSpaceAndComments(code, index);

        if (index < length && code.charAt(index) == ';')
        {
            index += 1;
        }

        return new ScannedImport(paths, start, index, line);
    }

    private static String readString(String code, int[] cursor)
    {
        int index = cursor[0];
        char quote = code.charAt(index);
        StringBuilder builder = new StringBuilder();

        index += 1;

        while (index < code.length())
        {
            char character = code.charAt(index);

            if (character == '\\' && index + 1 < code.length())
            {
                builder.append(code.charAt(index + 1));
                index += 2;
            }
            else if (character == quote)
            {
                cursor[0] = index + 1;

                return builder.toString();
            }
            else if (character == '\n' || character == '\r')
            {
                return null;
            }
            else
            {
                builder.append(character);
                index += 1;
            }
        }

        return null;
    }

    private static int skipSpaceAndComments(String code, int index)
    {
        int length = code.length();

        while (index < length)
        {
            char character = code.charAt(index);

            if (Character.isWhitespace(character))
            {
                index += 1;
                continue;
            }

            if (character == '/' && index + 1 < length)
            {
                char next = code.charAt(index + 1);

                if (next == '/')
                {
                    index += 2;

                    while (index < length && code.charAt(index) != '\n')
                    {
                        index += 1;
                    }

                    continue;
                }

                if (next == '*')
                {
                    index += 2;

                    while (index + 1 < length && !(code.charAt(index) == '*' && code.charAt(index + 1) == '/'))
                    {
                        index += 1;
                    }

                    index = Math.min(length, index + 2);
                    continue;
                }
            }

            break;
        }

        return index;
    }

    private static int countLines(String text, int start, int end)
    {
        int lines = 0;

        for (int i = start; i < end; i++)
        {
            if (text.charAt(i) == '\n')
            {
                lines += 1;
            }
        }

        return lines;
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

            /* Legacy script libraries are mutually recursive (for example
             * CommonLibrary <-> GameAllList). Include each script only once
             * instead of failing the whole compose step on a cycle. */
            if (stack.contains(statement.id))
            {
                continue;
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
