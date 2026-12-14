package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fold state for the script editor: the currently folded ranges and the
 * cached set of foldable ranges computed from matching bracket pairs.
 */
public class Folding
{
    private final Map<Integer, Fold> folds = new HashMap<Integer, Fold>();
    private Map<Integer, Fold> foldable;

    public boolean isHidden(int line)
    {
        for (Fold fold : this.folds.values())
        {
            if (line >= fold.hideFrom && line <= fold.hideTo)
            {
                return true;
            }
        }

        return false;
    }

    public Fold get(int line)
    {
        return this.folds.get(line);
    }

    public Map<Integer, Fold> getFolds()
    {
        return this.folds;
    }

    public void clear()
    {
        this.folds.clear();
    }

    public void invalidate()
    {
        this.foldable = null;
    }

    public Map<Integer, Fold> getFoldableRanges(List<HighlightedTextLine> text, BracketMatcher brackets)
    {
        if (this.foldable != null)
        {
            return this.foldable;
        }

        Map<Integer, Fold> ranges = new HashMap<Integer, Fold>();

        for (BracketMatcher.BracketPair pair : brackets.getPairs(text))
        {
            if (pair.closeLine <= pair.openLine + 1)
            {
                continue;
            }

            String line = text.get(pair.openLine).text;
            String displayLine = line;

            if (pair.openColumn >= line.length() || line.charAt(pair.openColumn) != '{')
            {
                continue;
            }

            int display = pair.openLine;
            int hideFrom = pair.openLine + 1;
            int hideTo = pair.closeLine - 1;
            int prefix = 0;
            int endColumn = pair.openColumn;

            if (line.trim().equals("{"))
            {
                int previous = pair.openLine - 1;

                while (previous >= 0 && text.get(previous).text.trim().isEmpty())
                {
                    previous -= 1;
                }

                if (previous >= 0)
                {
                    String previousText = text.get(previous).text.trim();

                    if (!previousText.startsWith("//") && !previousText.startsWith("/*") && !previousText.startsWith("*"))
                    {
                        display = previous;
                        hideFrom = pair.openLine;
                        displayLine = text.get(previous).text;
                        endColumn = displayLine.length();
                    }
                }
            }
            else
            {
                String trimmed = line.trim();

                if (trimmed.startsWith("}"))
                {
                    int close = line.indexOf('}');
                    String after = line.substring(close + 1).trim();

                    if (isChainedKeyword(after))
                    {
                        prefix = close + 1;

                        while (prefix < line.length() && Character.isWhitespace(line.charAt(prefix)))
                        {
                            prefix += 1;
                        }
                    }
                }
            }

            endColumn = Math.min(endColumn, displayLine.length());

            while (endColumn > prefix && Character.isWhitespace(displayLine.charAt(endColumn - 1)))
            {
                endColumn -= 1;
            }

            if (hideTo < hideFrom)
            {
                continue;
            }

            Fold fold = new Fold(display, hideFrom, hideTo, prefix, endColumn, text.get(display));
            Fold current = ranges.get(display);

            if (current == null || hideTo > current.hideTo)
            {
                ranges.put(display, fold);
            }
        }

        this.foldable = ranges;

        return ranges;
    }

    public Fold fold(int line, List<HighlightedTextLine> text, BracketMatcher brackets)
    {
        Fold fold = this.getFoldableRanges(text, brackets).get(line);

        if (fold != null)
        {
            this.folds.put(line, fold);
        }

        return fold;
    }

    public void unfold(int line)
    {
        this.folds.remove(line);
    }

    public void rebind(List<HighlightedTextLine> text, BracketMatcher brackets)
    {
        List<HighlightedTextLine> anchors = new ArrayList<HighlightedTextLine>();

        for (Fold fold : this.folds.values())
        {
            anchors.add(fold.anchor);
        }

        brackets.invalidate();
        this.invalidate();

        if (anchors.isEmpty())
        {
            this.folds.clear();

            return;
        }

        Map<Integer, Fold> available = this.getFoldableRanges(text, brackets);
        Map<Integer, Fold> rebound = new HashMap<Integer, Fold>();

        for (HighlightedTextLine anchor : anchors)
        {
            int line = -1;

            for (int i = 0; i < text.size(); i++)
            {
                if (text.get(i) == anchor)
                {
                    line = i;

                    break;
                }
            }

            Fold fold = line < 0 ? null : available.get(line);

            if (fold != null)
            {
                rebound.put(line, fold);
            }
        }

        this.folds.clear();
        this.folds.putAll(rebound);
    }

    public boolean removeOverlapping(Set<Integer> lines)
    {
        return this.folds.entrySet().removeIf(entry ->
        {
            Fold fold = entry.getValue();

            for (Integer line : lines)
            {
                if (line >= fold.hideFrom && line <= fold.hideTo)
                {
                    return true;
                }
            }

            return false;
        });
    }

    public boolean removeOverlapping(int from, int to)
    {
        return this.folds.entrySet().removeIf(entry ->
            to >= entry.getValue().hideFrom && from <= entry.getValue().hideTo);
    }

    private static boolean isChainedKeyword(String after)
    {
        return after.startsWith("else") || after.startsWith("catch") || after.startsWith("finally")
                || after.startsWith("while") || after.startsWith("case") || after.startsWith("default");
    }

    public static class Fold
    {
        public final int displayLine;
        public final int hideFrom;
        public final int hideTo;
        public final int prefixLength;
        public final int endColumn;
        public final HighlightedTextLine anchor;

        public Fold(int displayLine, int hideFrom, int hideTo, int prefixLength, int endColumn, HighlightedTextLine anchor)
        {
            this.displayLine = displayLine;
            this.hideFrom = hideFrom;
            this.hideTo = hideTo;
            this.prefixLength = prefixLength;
            this.endColumn = endColumn;
            this.anchor = anchor;
        }
    }
}
