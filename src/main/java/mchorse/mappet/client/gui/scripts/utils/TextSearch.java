package mchorse.mappet.client.gui.scripts.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Search state for the script editor: the pattern, the active match and the
 * match list.
 *
 * <p>Kept separate from {@link mchorse.mappet.client.gui.scripts.GuiTextEditor}
 * so the navigation logic can be read (and tested) without a GUI.</p>
 */
public class TextSearch
{
    private boolean searching;
    private Pattern pattern;
    private int activeStart = -1;

    public boolean isSearching()
    {
        return this.searching;
    }

    public void setSearching(boolean searching)
    {
        this.searching = searching;
    }

    public Pattern getPattern()
    {
        return this.pattern;
    }

    public void setPattern(Pattern pattern)
    {
        this.pattern = pattern;
        this.activeStart = -1;
    }

    public int getActiveStart()
    {
        return this.activeStart;
    }

    public List<SearchMatch> getMatches(String source)
    {
        List<SearchMatch> matches = new ArrayList<SearchMatch>();

        if (this.pattern == null)
        {
            return matches;
        }

        Matcher matcher = this.pattern.matcher(source);

        while (matcher.find())
        {
            if (matcher.start() != matcher.end())
            {
                matches.add(new SearchMatch(matcher.start(), matcher.end()));
            }
        }

        return matches;
    }

    public int getIndex(List<SearchMatch> matches)
    {
        for (int i = 0; i < matches.size(); i++)
        {
            if (matches.get(i).start == this.activeStart)
            {
                return i;
            }
        }

        return -1;
    }

    /**
     * Move to the next (or previous) match and return it, or null when the
     * pattern has no matches. Wraps around the ends of the document.
     */
    public SearchMatch navigate(List<SearchMatch> matches, boolean forward)
    {
        if (matches.isEmpty())
        {
            this.activeStart = -1;

            return null;
        }

        int current = this.getIndex(matches);
        int index = current < 0
            ? (forward ? 0 : matches.size() - 1)
            : (current + (forward ? 1 : matches.size() - 1)) % matches.size();
        SearchMatch match = matches.get(index);

        this.activeStart = match.start;

        return match;
    }

    public static int findLine(int[] lineStarts, int offset)
    {
        int line = 0;

        while (line + 1 < lineStarts.length && lineStarts[line + 1] <= offset)
        {
            line += 1;
        }

        return line;
    }

    public static class SearchMatch
    {
        public final int start;
        public final int end;

        public SearchMatch(int start, int end)
        {
            this.start = start;
            this.end = end;
        }
    }
}
