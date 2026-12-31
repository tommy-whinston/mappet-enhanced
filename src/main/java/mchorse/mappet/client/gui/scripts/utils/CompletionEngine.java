package mchorse.mappet.client.gui.scripts.utils;

import mchorse.mappet.api.integration.ScriptExtensions;
import mchorse.mappet.client.gui.scripts.GuiDocumentationOverlayPanel;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocClass;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocMethod;
import mchorse.mappet.client.gui.scripts.utils.documentation.DocParameter;
import mchorse.mappet.client.gui.scripts.utils.documentation.Docs;

import java.lang.reflect.Method;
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
 * Autocomplete and signature help engine for the script editor.
 *
 * <p>Everything here is stateless from the editor's point of view: the
 * methods either inspect Java classes reflectively or work on the plain text
 * that is passed in. Cached reflection and documentation lookups are the only
 * shared state.</p>
 */
public final class CompletionEngine
{
    public static final int KIND_METHOD = 0;
    public static final int KIND_KEYWORD = 1;
    public static final int KIND_VALUE = 2;
    public static final int KIND_WORD = 3;
    public static final String JS_GLOBAL_OWNER = "JavaScript global";

    private static final String SERVER_EVENT = "mchorse.mappet.api.scripts.user.IScriptEvent";
    private static final String CLIENT_EVENT = "mchorse.mappet.api.scripts.client.user.IScriptEvent";
    private static final String SERVER_PLAYER = "mchorse.mappet.api.scripts.user.entities.IScriptPlayer";
    private static final String CLIENT_PLAYER = "mchorse.mappet.api.scripts.client.user.IScriptPlayer";
    private static final String SCRIPT_FACTORY = "mchorse.mappet.api.scripts.user.factory.IScriptFactory";
    private static final String CLIENT_SCRIPT_FACTORY = "mchorse.mappet.api.scripts.client.user.IScriptFactory";

    private static final Pattern SEGMENT_PATTERN = Pattern.compile("([A-Za-z_$][A-Za-z0-9_$]*)(?:\\([^()]*\\))?");

    private static final Map<String, Map<String, String>> typeReturns = new HashMap<String, Map<String, String>>();
    private static final Map<String, List<Completion>> typeCompletions = new HashMap<String, List<Completion>>();
    private static final Map<String, Map<String, List<Method>>> methodGroups = new HashMap<String, Map<String, List<Method>>>();
    private static final Map<String, DocMethod> completionDocMethods = new HashMap<String, DocMethod>();

    private CompletionEngine()
    {}

    public static final class Completion
    {
        public final String name;
        public final String arguments;
        public final String returns;
        public final String owner;
        public final int kind;
        public final int overloads;

        public Completion(String name, String arguments, String returns, String owner, int kind, int overloads)
        {
            this.name = name;
            this.arguments = arguments;
            this.returns = returns;
            this.owner = owner;
            this.kind = kind;
            this.overloads = overloads;
        }

        public boolean isMethod()
        {
            return this.kind == KIND_METHOD;
        }

        public String getArguments()
        {
            return this.isMethod() ? "(" + this.arguments + ")" : "";
        }
    }

    public static int getCompletionPriority(Completion completion)
    {
        if (completion.owner.equals(JS_GLOBAL_OWNER))
        {
            return 10;
        }

        if (completion.owner.equals("Mappet") || completion.owner.equals("Script event"))
        {
            return 0;
        }

        return getKindPriority(completion.kind) + 1;
    }

    public static int getKindPriority(int kind)
    {
        if (kind == KIND_KEYWORD)
        {
            return 0;
        }

        if (kind == KIND_METHOD)
        {
            return 1;
        }

        if (kind == KIND_VALUE)
        {
            return 2;
        }

        return 3;
    }

    public static int getKindColor(int kind)
    {
        if (kind == KIND_METHOD)
        {
            return 0xFF5B9BF8;
        }

        if (kind == KIND_KEYWORD)
        {
            return 0xFFB07CE8;
        }

        if (kind == KIND_VALUE)
        {
            return 0xFFE5A33D;
        }

        return 0xFF5EAED6;
    }

    public static String getKindLetter(int kind)
    {
        if (kind == KIND_METHOD)
        {
            return "M";
        }

        if (kind == KIND_KEYWORD)
        {
            return "K";
        }

        if (kind == KIND_VALUE)
        {
            return "V";
        }

        return "W";
    }

    private static String visibilityKey()
    {
        return (VoicechatCompat.isClientApiVisible() ? "1" : "0") + (VoicechatCompat.isServerApiVisible() ? "1" : "0");
    }

    public static DocMethod findDocMethod(boolean client, String owner, String name)
    {
        String key = (client ? "client:" : "server:") + visibilityKey() + ":" + owner + "#" + name;

        if (completionDocMethods.containsKey(key))
        {
            return completionDocMethods.get(key);
        }

        DocMethod method = null;

        try
        {
            Docs docs = GuiDocumentationOverlayPanel.getDocs(client);
            DocClass docClass = docs.getClass(owner);

            if (docClass != null)
            {
                method = docClass.getMethod(name);
            }
        }
        catch (Throwable ignored)
        {}

        completionDocMethods.put(key, method);

        return method;
    }

    public static DocMethod findDocMethodForCount(boolean client, String owner, String name, int count)
    {
        try
        {
            Docs docs = GuiDocumentationOverlayPanel.getDocs(client);
            DocClass docClass = docs.getClass(owner);

            if (docClass != null)
            {
                for (DocMethod method : docClass.methods)
                {
                    if (method.name.equals(name) && method.arguments.size() == count)
                    {
                        return method;
                    }
                }
            }
        }
        catch (Throwable ignored)
        {}

        return null;
    }

    public static String resolveChainType(String chain, boolean client, List<HighlightedTextLine> text, int cursorLine)
    {
        return resolveChainType(chain, client, text, cursorLine, new HashSet<String>());
    }

    private static String resolveChainType(String chain, boolean client, List<HighlightedTextLine> text, int cursorLine, Set<String> visited)
    {
        Matcher segmentMatcher = SEGMENT_PATTERN.matcher(chain);
        String type = null;
        int index = 0;

        while (segmentMatcher.find())
        {
            String name = segmentMatcher.group(1);

            if (index == 0)
            {
                if (name.equals("c"))
                {
                    type = client ? CLIENT_EVENT : SERVER_EVENT;
                }
                else if (name.equals("mappet"))
                {
                    type = client ? CLIENT_SCRIPT_FACTORY : SCRIPT_FACTORY;
                }
                else
                {
                    if (!visited.add(name))
                    {
                        return null;
                    }

                    String initializer = findVariableInitializer(name, text, cursorLine);

                    if (initializer == null)
                    {
                        type = ScriptExtensions.resolveType(name, client);
                    }
                    else
                    {
                        type = resolveChainType(initializer, client, text, cursorLine, visited);
                    }
                }
            }
            else
            {
                type = getReturnType(type, name, client);
            }

            if (type == null)
            {
                return null;
            }

            index += 1;
        }

        return index > 0 ? type : null;
    }

    private static String findVariableInitializer(String name, List<HighlightedTextLine> text, int cursorLine)
    {
        Pattern pattern = Pattern.compile("\\b(?:var|let|const)\\s+" + Pattern.quote(name) + "\\s*=\\s*([^;]+)");

        for (int i = Math.min(cursorLine, text.size() - 1); i >= 0; i--)
        {
            Matcher matcher = pattern.matcher(text.get(i).text);

            if (matcher.find())
            {
                return matcher.group(1).trim();
            }
        }

        return null;
    }

    public static String getReturnType(String type, String method)
    {
        return getReturnType(type, method, false);
    }

    public static String getReturnType(String type, String method, boolean client)
    {
        if (!VoicechatCompat.isApiVisibleForType(type, method))
        {
            return null;
        }

        /* Event subjects can be players or other entities. Player wrappers
         * extend entity wrappers, so suggesting player methods also keeps all
         * entity methods available. */
        if ((type.equals(CLIENT_EVENT) || type.equals(SERVER_EVENT))
            && (method.equals("getSubject") || method.equals("getObject")))
        {
            return type.equals(CLIENT_EVENT) ? CLIENT_PLAYER : SERVER_PLAYER;
        }

        Class<?> targetType = resolveClass(type);
        ScriptExtensions.TypeMethodEntry extension = ScriptExtensions.findTypeMethod(targetType, method, client);

        if (extension != null)
        {
            String result = extension.returnType().getName();

            return VoicechatCompat.isApiVisibleForType(result, null) ? result : null;
        }

        Map<String, String> returns = typeReturns.get(type);

        if (returns == null)
        {
            returns = new HashMap<String, String>();

            try
            {
                for (Method candidate : Class.forName(type).getMethods())
                {
                    Class<?> returnType = candidate.getReturnType();

                    if (candidate.getDeclaringClass() == Object.class || returnType == void.class || returnType == Object.class
                            || returnType.isPrimitive() || returnType.isArray())
                    {
                        continue;
                    }

                    returns.put(candidate.getName(), returnType.getName());
                }
            }
            catch (Throwable ignored)
            {}

            typeReturns.put(type, returns);
        }

        String result = returns.get(method);

        if (result != null && !VoicechatCompat.isApiVisibleForType(result, null))
        {
            return null;
        }

        return result;
    }

    public static List<Completion> getCompletionsForType(String type, boolean client)
    {
        if (!VoicechatCompat.isApiVisibleForType(type, null))
        {
            return new ArrayList<Completion>();
        }

        String key = (client ? "client:" : "server:") + visibilityKey() + ":" + ScriptExtensions.getTypeMethodsVersion() + ":" + type;
        List<Completion> completions = typeCompletions.get(key);

        if (completions != null)
        {
            return completions;
        }

        Map<String, List<Method>> groups = collectMethods(new String[] {type});

        completions = new ArrayList<Completion>();

        for (Map.Entry<String, List<Method>> entry : groups.entrySet())
        {
            if (!VoicechatCompat.isApiVisibleForType(type, entry.getKey()))
            {
                continue;
            }

            Method representative = getRepresentative(entry.getValue());

            completions.add(buildMethodCompletion(entry.getKey(), representative, countOverloads(entry.getValue()), client));
        }

        Class<?> targetType = resolveClass(type);
        Set<String> completionNames = new HashSet<String>();

        for (Completion completion : completions)
        {
            completionNames.add(completion.name);
        }

        for (ScriptExtensions.TypeMethodEntry entry : ScriptExtensions.getTypeMethods(targetType, client))
        {
            if (completionNames.contains(entry.method()) || !VoicechatCompat.isApiVisibleForType(type, entry.method()))
            {
                continue;
            }

            String owner = entry.ownerType().getSimpleName();
            DocMethod doc = findDocMethod(client, owner, entry.method());
            String arguments = buildRegisteredArguments(doc);

            completions.add(new Completion(entry.method(), arguments, getReturnName(entry.returnType()), owner, KIND_METHOD, 1));
            completionNames.add(entry.method());
        }

        typeCompletions.put(key, completions);

        return completions;
    }

    private static Class<?> resolveClass(String type)
    {
        if (type == null)
        {
            return null;
        }

        try
        {
            return Class.forName(type);
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static String buildRegisteredArguments(DocMethod doc)
    {
        if (doc == null)
        {
            return "";
        }

        StringBuilder builder = new StringBuilder();

        for (DocParameter parameter : doc.arguments)
        {
            if (builder.length() > 0)
            {
                builder.append(", ");
            }

            String type = parameter.getType();

            if (!type.isEmpty())
            {
                builder.append(type).append(' ');
            }

            builder.append(parameter.name);
        }

        return builder.toString();
    }

    public static Map<String, List<Method>> collectMethods(String[] classes)
    {
        Map<String, List<Method>> groups = new LinkedHashMap<String, List<Method>>();

        for (String name : classes)
        {
            try
            {
                for (Method method : Class.forName(name).getMethods())
                {
                    if (method.getDeclaringClass() == Object.class || method.isSynthetic() || method.isBridge())
                    {
                        continue;
                    }

                    List<Method> methods = groups.get(method.getName());

                    if (methods == null)
                    {
                        methods = new ArrayList<Method>();
                        groups.put(method.getName(), methods);
                    }

                    methods.add(method);
                }
            }
            catch (Throwable ignored)
            {}
        }

        return groups;
    }

    public static Method getRepresentative(List<Method> methods)
    {
        Method representative = methods.get(0);

        for (Method method : methods)
        {
            if (method.getParameterCount() < representative.getParameterCount())
            {
                representative = method;
            }
        }

        return representative;
    }

    public static int countOverloads(List<Method> methods)
    {
        Set<String> signatures = new HashSet<String>();

        for (Method method : methods)
        {
            StringBuilder signature = new StringBuilder(method.getName());

            for (Class<?> type : method.getParameterTypes())
            {
                signature.append(',').append(type.getName());
            }

            signatures.add(signature.toString());
        }

        return signatures.size();
    }

    public static Completion buildMethodCompletion(String name, Method method, int overloads, boolean client)
    {
        String owner = method.getDeclaringClass().getSimpleName();
        String arguments = buildArguments(method, owner, client);

        return new Completion(name, arguments, getReturnName(method.getReturnType()), owner, KIND_METHOD, overloads);
    }

    public static String buildArguments(Method method, String owner, boolean client)
    {
        DocMethod doc = findDocMethod(client, owner, method.getName());

        if (doc != null && doc.arguments.size() == method.getParameterCount())
        {
            StringBuilder builder = new StringBuilder();

            for (DocParameter parameter : doc.arguments)
            {
                if (builder.length() > 0)
                {
                    builder.append(", ");
                }

                String type = parameter.getType();

                if (!type.isEmpty())
                {
                    builder.append(type).append(' ');
                }

                builder.append(parameter.name);
            }

            return builder.toString();
        }

        Class<?>[] types = method.getParameterTypes();
        StringBuilder builder = new StringBuilder();

        for (Class<?> type : types)
        {
            if (builder.length() > 0)
            {
                builder.append(", ");
            }

            builder.append(getReturnName(type));
        }

        return builder.toString();
    }

    public static String getReturnName(Class<?> type)
    {
        if (type == void.class)
        {
            return null;
        }

        if (type.isArray())
        {
            String component = getReturnName(type.getComponentType());

            return component == null ? null : component + "[]";
        }

        return type.getSimpleName();
    }

    public static List<Method> getMethodsForName(String type, String name)
    {
        if (!VoicechatCompat.isApiVisibleForType(type, name))
        {
            return new ArrayList<Method>();
        }

        Map<String, List<Method>> groups = methodGroups.get(type);

        if (groups == null)
        {
            groups = collectMethods(new String[] {type});
            methodGroups.put(type, groups);
        }

        List<Method> methods = groups.get(name);

        return methods == null ? new ArrayList<Method>() : methods;
    }

    public static Method chooseMethod(List<Method> methods)
    {
        Method best = methods.get(0);

        for (Method method : methods)
        {
            if (method.getParameterCount() > best.getParameterCount())
            {
                best = method;
            }
        }

        return best;
    }

    /**
     * Picks the overload that best matches an argument count. A negative count
     * prefers the smallest overload (used when the call is not known yet).
     */
    public static Method chooseMethod(List<Method> methods, int argumentCount)
    {
        if (methods == null || methods.isEmpty())
        {
            return null;
        }

        if (argumentCount < 0)
        {
            return getRepresentative(methods);
        }

        Method smallestFitting = null;

        for (Method method : methods)
        {
            int count = method.getParameterCount();

            if (count == argumentCount)
            {
                return method;
            }

            if (count > argumentCount && (smallestFitting == null || count < smallestFitting.getParameterCount()))
            {
                smallestFitting = method;
            }
        }

        return smallestFitting != null ? smallestFitting : chooseMethod(methods);
    }

    /**
     * Counts the arguments of the call whose opening parenthesis is at the given
     * position, scanning masked code lines. Returns -1 when the closing
     * parenthesis was not found before the end of the script. Raw lines are used
     * only to tell an empty call from a single blanked string argument.
     */
    public static int countCallArguments(List<String> codeLines, List<String> rawLines, int openLine, int openOffset)
    {
        if (codeLines == null || openLine < 0 || openLine >= codeLines.size())
        {
            return -1;
        }

        int depth = 0;
        int commas = 0;
        int closeLine = -1;
        int closeOffset = -1;

        for (int line = openLine; line < codeLines.size() && closeLine < 0; line++)
        {
            String text = codeLines.get(line);
            int start = line == openLine ? Math.min(openOffset + 1, text.length()) : 0;

            for (int i = start; i < text.length(); i++)
            {
                char c = text.charAt(i);

                if (c == '(' || c == '[' || c == '{')
                {
                    depth += 1;
                }
                else if (c == ')' || c == ']' || c == '}')
                {
                    if (depth == 0 && c == ')')
                    {
                        closeLine = line;
                        closeOffset = i;
                        break;
                    }

                    depth -= 1;
                }
                else if (c == ',' && depth == 0)
                {
                    commas += 1;
                }
            }
        }

        if (closeLine < 0)
        {
            return -1;
        }

        if (commas > 0)
        {
            return commas + 1;
        }

        if (rawLines != null)
        {
            for (int line = openLine; line <= closeLine && line < rawLines.size(); line++)
            {
                String raw = rawLines.get(line);
                int start = line == openLine ? Math.min(openOffset + 1, raw.length()) : 0;
                int end = line == closeLine ? Math.min(closeOffset, raw.length()) : raw.length();

                for (int i = start; i < end; i++)
                {
                    if (!Character.isWhitespace(raw.charAt(i)))
                    {
                        return 1;
                    }
                }
            }
        }

        return 0;
    }

    public static List<String> getParameterLabels(Method method, String owner, boolean client)
    {
        List<String> labels = new ArrayList<String>();
        DocMethod doc = findDocMethodForCount(client, owner, method.getName(), method.getParameterCount());

        if (doc != null)
        {
            for (DocParameter parameter : doc.arguments)
            {
                String type = parameter.getType();

                labels.add(type.isEmpty() ? parameter.name : type + " " + parameter.name);
            }

            return labels;
        }

        for (Class<?> type : method.getParameterTypes())
        {
            String name = getReturnName(type);

            labels.add(name == null ? "?" : name);
        }

        return labels;
    }

    public static int[] findOpenParenthesis(List<String> lines, int lineIndex, int offset)
    {
        int depth = 0;

        for (int line = lineIndex; line >= 0; line--)
        {
            String text = lines.get(line);
            int index = line == lineIndex ? Math.min(offset, text.length()) - 1 : text.length() - 1;

            for (; index >= 0; index--)
            {
                char character = text.charAt(index);

                if (character == ')')
                {
                    depth += 1;
                }
                else if (character == '(')
                {
                    if (depth == 0)
                    {
                        return new int[] {line, index};
                    }

                    depth -= 1;
                }
            }
        }

        return null;
    }

    public static String getReceiverExpression(List<String> lines, int line, int dot)
    {
        String receiver = lines.get(line).substring(0, dot).trim();

        if (!receiver.isEmpty())
        {
            return receiver;
        }

        for (int i = line - 1; i >= 0; i--)
        {
            String text = lines.get(i).trim();

            if (text.isEmpty())
            {
                continue;
            }

            return text.startsWith(".") ? "" : text;
        }

        return "";
    }

    public static int countArguments(List<String> lines, int openLine, int openOffset, int cursorLine, int cursorOffset)
    {
        int parentheses = 0;
        int braces = 0;
        int brackets = 0;
        int arguments = 0;

        for (int line = openLine; line <= cursorLine; line++)
        {
            String text = lines.get(line);
            int start = line == openLine ? openOffset + 1 : 0;
            int end = line == cursorLine ? Math.min(cursorOffset, text.length()) : text.length();

            for (int i = start; i < end; i++)
            {
                char character = text.charAt(i);

                if (character == '(')
                {
                    parentheses += 1;
                }
                else if (character == ')' && parentheses > 0)
                {
                    parentheses -= 1;
                }
                else if (character == '{')
                {
                    braces += 1;
                }
                else if (character == '}' && braces > 0)
                {
                    braces -= 1;
                }
                else if (character == '[')
                {
                    brackets += 1;
                }
                else if (character == ']' && brackets > 0)
                {
                    brackets -= 1;
                }
                else if (character == ',' && parentheses == 0 && braces == 0 && brackets == 0)
                {
                    arguments += 1;
                }
            }
        }

        return arguments;
    }
}
