package mchorse.mappet.utils.rhino;

/**
 * Rhino rejects duplicate {@code const}/{@code let} declarations, while
 * Nashorn (and therefore existing Mappet maps) tolerated them. Top-level
 * declarations are commonly repeated by imported libraries, so the engine
 * rewrites {@code const} declarations and top-level {@code let} declarations
 * to {@code var} before compilation. Strings, comments and regular expressions
 * are left untouched.
 */
public final class RhinoSourceRewriter
{
    private RhinoSourceRewriter() {}

    public static String rewrite(String source)
    {
        if (source == null || (source.indexOf("const") < 0 && source.indexOf("let") < 0))
        {
            return source;
        }

        StringBuilder output = new StringBuilder(source.length());
        int length = source.length();
        int index = 0;
        int braceDepth = 0;
        int parenDepth = 0;
        char lastSignificant = '\0';

        while (index < length)
        {
            char character = source.charAt(index);
            char next = index + 1 < length ? source.charAt(index + 1) : '\0';

            if (character == '/' && next == '/')
            {
                output.append("//");
                index += 2;

                while (index < length && source.charAt(index) != '\n')
                {
                    output.append(source.charAt(index));
                    index += 1;
                }

                continue;
            }

            if (character == '/' && next == '*')
            {
                output.append("/*");
                index += 2;

                while (index + 1 < length && !(source.charAt(index) == '*' && source.charAt(index + 1) == '/'))
                {
                    output.append(source.charAt(index));
                    index += 1;
                }

                if (index + 1 < length)
                {
                    output.append("*/");
                    index += 2;
                }

                continue;
            }

            if (character == '\'' || character == '"' || character == '`')
            {
                index = copyString(source, index, output);
                lastSignificant = 's';
                continue;
            }

            if (character == '/')
            {
                if (canStartRegex(lastSignificant))
                {
                    index = copyRegex(source, index, output);
                    lastSignificant = 'r';
                    continue;
                }

                output.append(character);
                lastSignificant = character;
                index += 1;
                continue;
            }

            if (isIdentifierStart(character))
            {
                int start = index;

                while (index < length && isIdentifierPart(source.charAt(index)))
                {
                    index += 1;
                }

                String word = source.substring(start, index);
                boolean topLevel = braceDepth == 0 && parenDepth == 0;
                boolean convert = "const".equals(word) || ("let".equals(word) && topLevel);

                if (convert && lastSignificant != '.' && isDeclarationStart(source, index))
                {
                    output.append("var");
                }
                else
                {
                    output.append(word);
                }

                lastSignificant = word.charAt(word.length() - 1);
                continue;
            }

            output.append(character);

            if (character == '{')
            {
                braceDepth += 1;
            }
            else if (character == '}')
            {
                braceDepth = Math.max(0, braceDepth - 1);
            }
            else if (character == '(')
            {
                parenDepth += 1;
            }
            else if (character == ')')
            {
                parenDepth = Math.max(0, parenDepth - 1);
            }

            if (!Character.isWhitespace(character))
            {
                lastSignificant = character;
            }

            index += 1;
        }

        return output.toString();
    }

    private static int copyString(String source, int index, StringBuilder output)
    {
        char quote = source.charAt(index);
        int length = source.length();

        output.append(quote);
        index += 1;

        while (index < length)
        {
            char character = source.charAt(index);

            output.append(character);
            index += 1;

            if (character == '\\' && index < length)
            {
                output.append(source.charAt(index));
                index += 1;
            }
            else if (character == quote)
            {
                break;
            }
        }

        return index;
    }

    private static int copyRegex(String source, int index, StringBuilder output)
    {
        int length = source.length();
        boolean characterClass = false;

        output.append('/');
        index += 1;

        while (index < length)
        {
            char character = source.charAt(index);

            output.append(character);
            index += 1;

            if (character == '\\' && index < length)
            {
                output.append(source.charAt(index));
                index += 1;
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
                break;
            }
        }

        while (index < length && Character.isLetter(source.charAt(index)))
        {
            output.append(source.charAt(index));
            index += 1;
        }

        return index;
    }

    private static boolean canStartRegex(char lastSignificant)
    {
        return lastSignificant == '\0'
            || "([{=,:;!&|?+-*%^~<>/".indexOf(lastSignificant) >= 0;
    }

    private static boolean isDeclarationStart(String source, int index)
    {
        int length = source.length();

        while (index < length && Character.isWhitespace(source.charAt(index)))
        {
            index += 1;
        }

        if (index >= length)
        {
            return false;
        }

        char next = source.charAt(index);

        return Character.isJavaIdentifierStart(next) || next == '[' || next == '{';
    }

    private static boolean isIdentifierStart(char character)
    {
        return Character.isJavaIdentifierStart(character);
    }

    private static boolean isIdentifierPart(char character)
    {
        return Character.isJavaIdentifierPart(character);
    }
}
