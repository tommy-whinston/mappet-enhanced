package mchorse.mappet.client.gui.scripts.utils;

import org.openjdk.nashorn.internal.parser.Parser;
import org.openjdk.nashorn.internal.runtime.ErrorManager;
import org.openjdk.nashorn.internal.runtime.ParserException;
import org.openjdk.nashorn.internal.runtime.ScriptEnvironment;
import org.openjdk.nashorn.internal.runtime.Source;
import org.openjdk.nashorn.internal.runtime.options.Options;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Collects parser diagnostics from Nashorn's recovering parser.
 *
 * <p>Nashorn's normal compile path stops at the first syntax error. Its
 * internal parser can report several errors in one pass when given a
 * non-throwing {@link ErrorManager}. Mappet pins Nashorn 15.7, so this small
 * internal-API bridge is deliberate and version-specific.</p>
 */
public final class ScriptDiagnostics
{
    private static final int MAX_ERRORS = 100;

    private ScriptDiagnostics()
    {}

    public static List<ScriptDiagnostic> collect(String source)
    {
        List<ScriptDiagnostic> diagnostics = new ArrayList<ScriptDiagnostic>();
        final Set<String> seen = new LinkedHashSet<String>();

        if (source == null || source.isEmpty())
        {
            return diagnostics;
        }

        Options options = new Options("nashorn");

        options.set("language", "es6");
        options.set("scripting", true);

        PrintWriter sink = new PrintWriter(new StringWriter());
        ScriptEnvironment environment = new ScriptEnvironment(options, sink, sink);
        Source nashornSource = Source.sourceFor("script.js", source);
        ErrorManager errors = new ErrorManager()
        {
            @Override
            public void error(ParserException exception)
            {
                add(diagnostics, seen, exception.getLineNumber(), exception.getColumnNumber(), exception.getMessage());
            }

            @Override
            public void error(String message)
            {
                add(diagnostics, seen, 1, -1, message);
            }
        };

        try
        {
            new Parser(environment, nashornSource, errors).parse();
        }
        catch (Throwable error)
        {
            add(diagnostics, seen, 1, -1, error.getMessage() == null ? error.toString() : error.getMessage());
        }

        diagnostics.sort(Comparator.comparingInt((ScriptDiagnostic diagnostic) -> diagnostic.line)
                .thenComparingInt(diagnostic -> diagnostic.column));

        return diagnostics;
    }

    private static void add(List<ScriptDiagnostic> diagnostics, Set<String> seen, int line, int column, String raw)
    {
        if (diagnostics.size() >= MAX_ERRORS)
        {
            return;
        }

        if (line <= 0)
        {
            line = 1;
        }

        String message = cleanMessage(raw);
        String key = line + ":" + column + ":" + message;

        if (message.isEmpty() || !seen.add(key))
        {
            return;
        }

        diagnostics.add(new ScriptDiagnostic(line, column, message));
    }

    public static String cleanMessage(String message)
    {
        if (message == null)
        {
            return "";
        }

        String text = message.replace("\r\n", "\n").replace('\r', '\n');
        String first = "";

        for (String line : text.split("\n"))
        {
            line = line.trim();

            if (!line.isEmpty())
            {
                first = line;

                break;
            }
        }

        first = first.replaceFirst("^<eval>:\\d+:\\d+\\s*", "");
        first = first.replaceFirst("^[^\\s:]+:\\d+:\\d+\\s*", "");
        first = first.replaceFirst("\\s+in\\s+.+?\\s+at line number \\d+ at column number \\d+.*$", "");
        first = first.replaceFirst("\\s+at line number \\d+ at column number \\d+.*$", "");

        return first.trim();
    }
}
