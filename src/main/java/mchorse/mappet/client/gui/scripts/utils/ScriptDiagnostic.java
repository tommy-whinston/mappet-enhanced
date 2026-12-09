package mchorse.mappet.client.gui.scripts.utils;

/**
 * One parser/compiler diagnostic shown by the script editor.
 */
public class ScriptDiagnostic
{
    /**
     * One-based line number, as reported by Nashorn.
     */
    public final int line;

    /**
     * Zero-based column number, or {@code -1} when unknown.
     */
    public final int column;

    public final String message;

    public ScriptDiagnostic(int line, int column, String message)
    {
        this.line = line;
        this.column = column;
        this.message = message == null ? "" : message;
    }
}
