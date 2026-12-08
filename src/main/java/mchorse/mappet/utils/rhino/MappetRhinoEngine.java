package mchorse.mappet.utils.rhino;

import org.mozilla.javascript.BaseFunction;
import org.mozilla.javascript.Callable;
import org.mozilla.javascript.ClassShutter;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.RhinoException;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;
import org.mozilla.javascript.Undefined;
import org.mozilla.javascript.WrapFactory;
import org.mozilla.javascript.lc.type.TypeInfo;
import org.mozilla.javascript.lc.type.TypeInfoFactory;

import javax.script.AbstractScriptEngine;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import javax.script.SimpleBindings;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Mappet's Rhino based script engine.
 *
 * <p>Rhino replaces the Nashorn engine that Mappet used before. The wrapper
 * keeps the {@link ScriptEngine} contract used by the rest of the mod, so the
 * scripting pipeline (compiled scripts, bindings, REPL, NBT conversion and
 * callbacks) does not have to know which JavaScript runtime it talks to.</p>
 *
 * <p>Several Mappet specific additions are installed in every scope:</p>
 *
 * <ul>
 *     <li>{@code Java.type()} is emulated through Rhino's {@code Packages}
 *     object, because Mappet's public scripting API documents and uses it.</li>
 *     <li>Java collections are wrapped so that Nashorn's non-standard
 *     {@code for each (... in collection)} iterates values instead of the
 *     collection's methods. Rhino's own {@code for each} only iterates the
 *     properties of Java objects.</li>
 *     <li>Duplicate {@code const}/{@code let} declarations and shadowing of
 *     built-ins such as {@code String} are rewritten/isolated to match
 *     Nashorn's tolerant behavior (see {@link RhinoSourceRewriter}).</li>
 * </ul>
 */
@SuppressWarnings("deprecation")
public class MappetRhinoEngine extends AbstractScriptEngine implements Compilable, Invocable
{
    public static final String ENGINE_NAME = "Mappet Rhino";
    public static final String ENGINE_VERSION = "1.9.2";

    private static final String DEFAULT_FILENAME = "eval";
    private static final String PRELUDE = String.join("\n",
        "var Java = {",
        "    type: function(name) {",
        "        name = String(name);",
        "",
        "        var primitives = {",
        "            'boolean': 'java.lang.Boolean',",
        "            'byte': 'java.lang.Byte',",
        "            'char': 'java.lang.Character',",
        "            'short': 'java.lang.Short',",
        "            'int': 'java.lang.Integer',",
        "            'long': 'java.lang.Long',",
        "            'float': 'java.lang.Float',",
        "            'double': 'java.lang.Double'",
        "        };",
        "",
        "        if (primitives[name]) {",
        "            name = primitives[name];",
        "        }",
        "",
        "        var parts = name.split('.');",
        "        var target = Packages;",
        "",
        "        for (var i = 0; i < parts.length; i++) {",
        "            target = target[parts[i]];",
        "        }",
        "",
        "        if (typeof target !== 'function') {",
        "            throw new Error('Class not found: ' + name);",
        "        }",
        "",
        "        return target;",
        "    }",
        "};"
    );

    private static final ThreadLocal<MappetRhinoEngine> CURRENT = new ThreadLocal<MappetRhinoEngine>();
    private static final Map<Object, MappetRhinoEngine> FUNCTION_ENGINES = Collections.synchronizedMap(new WeakHashMap<Object, MappetRhinoEngine>());
    private static final ScriptEngineFactory FACTORY = new RhinoEngineFactory();
    private static final ContextFactory SERVER_FACTORY = new RhinoContextFactory(false);
    private static final ContextFactory CLIENT_FACTORY = new RhinoContextFactory(true);
    private static final WrapFactory COLLECTION_WRAPPER = new CollectionWrapFactory();

    private final ContextFactory contextFactory;
    private final boolean restricted;
    private Scriptable standardScope;
    private Scriptable scope;
    private Bindings bindings;
    private Bindings lastEvalBindings;
    private boolean bindingsDirty = true;

    public MappetRhinoEngine()
    {
        this(false);
    }

    public MappetRhinoEngine(boolean restricted)
    {
        this.restricted = restricted;
        this.contextFactory = restricted ? CLIENT_FACTORY : SERVER_FACTORY;
        this.bindings = new SimpleBindings();
        this.getContext().setBindings(this.bindings, ScriptContext.ENGINE_SCOPE);
    }

    /* Engine accessors */

    public static MappetRhinoEngine getCurrentEngine()
    {
        return CURRENT.get();
    }

    public static MappetRhinoEngine findEngine(Object function)
    {
        return function == null ? null : FUNCTION_ENGINES.get(function);
    }

    public boolean isRestricted()
    {
        return this.restricted;
    }

    @Override
    public ScriptEngineFactory getFactory()
    {
        return FACTORY;
    }

    @Override
    public Bindings createBindings()
    {
        return new SimpleBindings();
    }

    @Override
    public Bindings getBindings(int scope)
    {
        if (scope == ScriptContext.ENGINE_SCOPE)
        {
            return this.bindings;
        }

        return super.getBindings(scope);
    }

    @Override
    public void setBindings(Bindings bindings, int scope)
    {
        if (scope != ScriptContext.ENGINE_SCOPE)
        {
            super.setBindings(bindings, scope);
            return;
        }

        if (bindings == null)
        {
            throw new IllegalArgumentException("Bindings cannot be null");
        }

        if (bindings == this.lastEvalBindings)
        {
            super.setBindings(bindings, scope);
            return;
        }

        this.bindings = bindings;
        this.scope = null;
        this.lastEvalBindings = null;
        this.bindingsDirty = true;
        super.setBindings(bindings, scope);
    }

    @Override
    public void put(String key, Object value)
    {
        this.bindings.put(key, value);
        this.bindingsDirty = true;
    }

    @Override
    public Object get(String key)
    {
        try
        {
            return this.withContext(cx ->
            {
                Scriptable current = this.ensureScope(cx);

                this.syncBindings(cx, current);

                Object value = ScriptableObject.getProperty(current, key);

                if (value == Scriptable.NOT_FOUND)
                {
                    return this.bindings.get(key);
                }

                this.registerFunction(value);

                return toJava(value);
            });
        }
        catch (ScriptException e)
        {
            return this.bindings.get(key);
        }
    }

    /* Evaluation */

    @Override
    public Object eval(String script, ScriptContext context) throws ScriptException
    {
        Bindings target = context == null ? this.bindings : context.getBindings(ScriptContext.ENGINE_SCOPE);

        if (target == null)
        {
            target = this.bindings;
        }

        boolean fresh = target != this.bindings && target != this.lastEvalBindings;

        return this.evalInternal(script, target, fresh);
    }

    @Override
    public Object eval(Reader reader, ScriptContext context) throws ScriptException
    {
        return this.eval(read(reader), context);
    }

    private Object evalInternal(String source, Bindings targetBindings, boolean fresh) throws ScriptException
    {
        return this.withContext(cx ->
        {
            Scriptable target;

            if (fresh)
            {
                target = this.createScope(cx, targetBindings);
                this.installScope(targetBindings, target);
            }
            else
            {
                target = this.ensureScope(cx);
                this.syncBindings(cx, target);
            }

            Object result = cx.evaluateString(target, RhinoSourceRewriter.rewrite(source), this.getFilename(), 1, null);

            return toJava(result);
        });
    }

    Object evalCompiled(Script script, Bindings targetBindings, boolean fresh) throws ScriptException
    {
        return this.withContext(cx ->
        {
            Scriptable target;

            if (fresh)
            {
                target = this.createScope(cx, targetBindings == null ? this.bindings : targetBindings);
                this.installScope(targetBindings == null ? this.bindings : targetBindings, target);
            }
            else
            {
                target = this.ensureScope(cx);
                this.syncBindings(cx, target);
            }

            Object result = script.exec(cx, target);

            return toJava(result);
        });
    }

    /**
     * Execute a compiled script in a brand new scope while reusing this
     * engine's standard objects. The initializer runs after the fresh scope
     * is installed, so NBT payload conversion can create its JS objects in
     * that same scope.
     *
     * <p>This is used by inline trigger blocks: creating a Rhino engine and
     * all standard objects for every trigger execution was noticeably more
     * expensive than reusing the engine.</p>
     */
    public Object evalCompiledFresh(CompiledScript compiled, Bindings bindings, Runnable prepare) throws ScriptException
    {
        if (!(compiled instanceof MappetCompiledScript))
        {
            throw new ScriptException("Compiled script was not created by the Mappet Rhino engine");
        }

        MappetCompiledScript script = (MappetCompiledScript) compiled;
        Bindings targetBindings = bindings == null ? this.bindings : bindings;

        return this.withContext(cx ->
        {
            Scriptable target = this.createScope(cx, targetBindings);

            this.installScope(targetBindings, target);

            if (prepare != null)
            {
                prepare.run();
            }

            this.syncBindings(cx, target);

            return toJava(script.exec(cx, target));
        });
    }

    /* Compilation */

    @Override
    public CompiledScript compile(String script) throws ScriptException
    {
        String filename = this.getFilename();
        String source = RhinoSourceRewriter.rewrite(script);

        return this.withContext(cx ->
        {
            /* Compilation does not need a JavaScript scope. Unique scripts
             * create it when their source is evaluated, while non-unique
             * scripts create it lazily on their first execution. */
            return new MappetCompiledScript(this, cx.compileString(source, filename, 1, null), filename);
        });
    }

    @Override
    public CompiledScript compile(Reader script) throws ScriptException
    {
        return this.compile(read(script));
    }

    private static String read(Reader reader) throws ScriptException
    {
        StringBuilder builder = new StringBuilder();
        char[] buffer = new char[4096];

        try
        {
            int count;

            while ((count = reader.read(buffer)) >= 0)
            {
                builder.append(buffer, 0, count);
            }
        }
        catch (IOException e)
        {
            throw new ScriptException(e);
        }

        return builder.toString();
    }

    /* Invocation */

    @Override
    public Object invokeFunction(String name, Object... args) throws ScriptException, NoSuchMethodException
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            Scriptable target = this.ensureScope(cx);

            this.syncBindings(cx, target);

            Object function = ScriptableObject.getProperty(target, name);

            if (function == Scriptable.NOT_FOUND)
            {
                throw new NoSuchMethodException(name);
            }

            if (!(function instanceof Callable))
            {
                throw new ScriptException("\"" + name + "\" is not a function");
            }

            return this.call(cx, target, (Callable) function, args);
        }
        catch (RhinoException e)
        {
            throw toScriptException(e);
        }
        finally
        {
            leave(previous);
        }
    }

    @Override
    public Object invokeMethod(Object thiz, String name, Object... args) throws ScriptException, NoSuchMethodException
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            Scriptable target = this.ensureScope(cx);
            Scriptable thisObject = Context.toObject(thiz, target);

            this.syncBindings(cx, target);

            Object function = ScriptableObject.getProperty(thisObject, name);

            if (function == Scriptable.NOT_FOUND)
            {
                throw new NoSuchMethodException(name);
            }

            if (!(function instanceof Callable))
            {
                throw new ScriptException("\"" + name + "\" is not a function");
            }

            return this.call(cx, target, thisObject, (Callable) function, args);
        }
        catch (RhinoException e)
        {
            throw toScriptException(e);
        }
        finally
        {
            leave(previous);
        }
    }

    @Override
    public <T> T getInterface(Class<T> clasz)
    {
        return null;
    }

    @Override
    public <T> T getInterface(Object thiz, Class<T> clasz)
    {
        return null;
    }

    /**
     * Call a JavaScript function outside of a regular script execution
     * (scheduled callbacks and UI callbacks use this path).
     */
    public Object callFunction(Object function, Object... args) throws ScriptException
    {
        if (!(function instanceof Callable))
        {
            throw new ScriptException("Given object is not a JavaScript function");
        }

        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            Scriptable target = this.ensureScope(cx);
            Scriptable parent = function instanceof Scriptable ? ((Scriptable) function).getParentScope() : null;
            Scriptable callScope = parent == null ? target : parent;

            if (callScope == target)
            {
                this.syncBindings(cx, target);
            }

            this.registerFunction(function);

            return this.call(cx, callScope, callScope, (Callable) function, args);
        }
        catch (RhinoException e)
        {
            throw toScriptException(e);
        }
        finally
        {
            leave(previous);
        }
    }

    private Object call(Context cx, Scriptable scope, Callable function, Object... args) throws ScriptException
    {
        return this.call(cx, scope, scope, function, args);
    }

    private Object call(Context cx, Scriptable scope, Scriptable thisObject, Callable function, Object... args) throws ScriptException
    {
        Object[] converted = new Object[args.length];

        for (int i = 0; i < args.length; i++)
        {
            converted[i] = Context.javaToJS(args[i], scope);
        }

        try
        {
            Object result = function.call(cx, scope, thisObject, converted);

            return toJava(result);
        }
        catch (RhinoException e)
        {
            throw toScriptException(e);
        }
    }

    /* JavaScript object helpers (used by ScriptNbtJS and ScriptFactory) */

    public Scriptable newObject()
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            return cx.newObject(this.ensureScope(cx));
        }
        finally
        {
            leave(previous);
        }
    }

    /**
     * Run a JavaScript object construction callback inside a single Rhino
     * context. NBT payload conversion uses this to avoid entering a new
     * context for every compound key.
     */
    public <T> T build(JSBuilder<T> builder)
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            return builder.build(cx, this.ensureScope(cx));
        }
        finally
        {
            leave(previous);
        }
    }

    @FunctionalInterface
    public interface JSBuilder<T>
    {
        T build(Context cx, Scriptable scope);
    }

    public Scriptable newArray(int length)
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            return cx.newArray(this.ensureScope(cx), length);
        }
        finally
        {
            leave(previous);
        }
    }

    public void putProperty(Object object, String key, Object value)
    {
        if (!(object instanceof Scriptable))
        {
            return;
        }

        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            Scriptable target = this.ensureScope(cx);

            ScriptableObject.putProperty((Scriptable) object, key, Context.javaToJS(value, target));
        }
        finally
        {
            leave(previous);
        }
    }

    public void putIndex(Object object, int index, Object value)
    {
        if (!(object instanceof Scriptable))
        {
            return;
        }

        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            Scriptable target = this.ensureScope(cx);

            ScriptableObject.putProperty((Scriptable) object, index, Context.javaToJS(value, target));
        }
        finally
        {
            leave(previous);
        }
    }

    /* Internal scope management */

    private Scriptable ensureScope(Context cx)
    {
        if (this.scope == null)
        {
            this.scope = this.createScope(cx, this.bindings);
        }

        return this.scope;
    }

    private Scriptable createScope(Context cx, Map<String, Object> values)
    {
        /* Scripts get their own child scope. The standard globals (String,
         * Math, JSON, ...) live in the parent scope, so a script may declare
         * `var String = Java.type(...)` like it could with Nashorn. */
        Scriptable parent = this.standardScope;

        if (parent == null)
        {
            parent = cx.initStandardObjects();

            ScriptableObject.putProperty(parent, "print", new PrintFunction(false));
            ScriptableObject.putProperty(parent, "printErr", new PrintFunction(true));

            cx.evaluateString(parent, PRELUDE, "<mappet>", 1, null);

            this.standardScope = parent;
        }

        Scriptable scope = cx.newObject(parent);

        for (Map.Entry<String, Object> entry : values.entrySet())
        {
            if (entry.getKey() != null)
            {
                try
                {
                    ScriptableObject.putProperty(scope, entry.getKey(), Context.javaToJS(entry.getValue(), scope));
                }
                catch (RuntimeException e)
                {
                    /* A host object that the client sandbox does not expose
                     * should not prevent the rest of the script from running. */
                }
            }
        }

        this.bindingsDirty = false;

        return scope;
    }

    private void installScope(Bindings bindings, Scriptable scope)
    {
        this.scope = scope;
        this.bindings = bindings;
        this.lastEvalBindings = bindings;
        this.bindingsDirty = false;
        this.getContext().setBindings(bindings, ScriptContext.ENGINE_SCOPE);
    }

    private void syncBindings(Context cx, Scriptable scope)
    {
        if (!this.bindingsDirty)
        {
            return;
        }

        for (Map.Entry<String, Object> entry : this.bindings.entrySet())
        {
            if (entry.getKey() != null)
            {
                try
                {
                    ScriptableObject.putProperty(scope, entry.getKey(), Context.javaToJS(entry.getValue(), scope));
                }
                catch (RuntimeException e)
                {
                    /* Ignore bindings that the client sandbox hides. */
                }
            }
        }

        this.bindingsDirty = false;
    }

    private String getFilename()
    {
        Object filename = this.bindings.get(ScriptEngine.FILENAME);

        return filename instanceof String ? (String) filename : DEFAULT_FILENAME;
    }

    private MappetRhinoEngine enter()
    {
        MappetRhinoEngine previous = CURRENT.get();

        CURRENT.set(this);

        return previous;
    }

    private static void leave(MappetRhinoEngine previous)
    {
        if (previous == null)
        {
            CURRENT.remove();
        }
        else
        {
            CURRENT.set(previous);
        }
    }

    private void registerFunction(Object value)
    {
        if (value instanceof Callable)
        {
            FUNCTION_ENGINES.put(value, this);
        }
    }

    private <T> T withContext(ContextAction<T> action) throws ScriptException
    {
        MappetRhinoEngine previous = this.enter();

        try (Context cx = this.contextFactory.enterContext())
        {
            return action.run(cx);
        }
        catch (RhinoException e)
        {
            throw toScriptException(e);
        }
        finally
        {
            leave(previous);
        }
    }

    private static Object toJava(Object value)
    {
        return value == Undefined.instance ? null : Context.jsToJava(value, Object.class);
    }

    private static ScriptException toScriptException(RhinoException e)
    {
        int line = e.lineNumber();
        int column = e.columnNumber();
        String message = e.details() == null ? e.getMessage() : e.details();
        ScriptException exception = new ScriptException(message, e.sourceName() == null ? DEFAULT_FILENAME : e.sourceName(), line, column);

        exception.initCause(e);

        return exception;
    }

    @FunctionalInterface
    private interface ContextAction<T>
    {
        T run(Context cx) throws ScriptException;
    }

    /* JavaScript helpers */

    static final class MappetCompiledScript extends CompiledScript
    {
        private final MappetRhinoEngine engine;
        private final Script script;
        private final String filename;

        MappetCompiledScript(MappetRhinoEngine engine, Script script, String filename)
        {
            this.engine = engine;
            this.script = script;
            this.filename = filename;
        }

        @Override
        public Object eval() throws ScriptException
        {
            return this.engine.evalCompiled(this.script, null, false);
        }

        @Override
        public Object eval(Bindings bindings) throws ScriptException
        {
            return this.engine.evalCompiled(this.script, bindings, true);
        }

        @Override
        public Object eval(ScriptContext context) throws ScriptException
        {
            Bindings target = context == null ? null : context.getBindings(ScriptContext.ENGINE_SCOPE);
            boolean fresh = context != this.engine.getContext() && target != this.engine.getBindings(ScriptContext.ENGINE_SCOPE) && target != this.engine.lastEvalBindings;

            return this.engine.evalCompiled(this.script, target, fresh);
        }

        @Override
        public ScriptEngine getEngine()
        {
            return this.engine;
        }

        Object exec(Context cx, Scriptable scope)
        {
            return this.script.exec(cx, scope);
        }

        public String getFilename()
        {
            return this.filename;
        }
    }

    private static final class PrintFunction extends BaseFunction
    {
        private final boolean error;

        PrintFunction(boolean error)
        {
            this.error = error;
        }

        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args)
        {
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < args.length; i++)
            {
                if (i > 0)
                {
                    builder.append(' ');
                }

                builder.append(Context.toString(args[i]));
            }

            if (this.error)
            {
                System.err.println(builder);
            }
            else
            {
                System.out.println(builder);
            }

            return Undefined.instance;
        }
    }

    /* Rhino configuration */

    private static final class RhinoContextFactory extends ContextFactory
    {
        private final boolean restricted;

        RhinoContextFactory(boolean restricted)
        {
            this.restricted = restricted;
        }

        @Override
        protected void onContextCreated(Context cx)
        {
            cx.setLanguageVersion(Context.VERSION_ES6);
            cx.setOptimizationLevel(9);
            cx.setGeneratingDebug(true);
            cx.setWrapFactory(COLLECTION_WRAPPER);

            if (this.restricted)
            {
                cx.setClassShutter(Sandbox.INSTANCE);
            }
        }
    }

    /**
     * Rhino's native {@code for each} enumerates Java members for collections.
     * Nashorn, on the other hand, iterated collection values. These wrappers
     * expose collection values as numeric properties so existing Mappet maps
     * keep working without source transformations.
     */
    private static final class CollectionWrapFactory extends WrapFactory
    {
        @Override
        public Object wrap(Context cx, Scriptable scope, Object obj, TypeInfo staticType)
        {
            if (isCollection(obj))
            {
                return new CollectionJavaObject(scope, obj, staticType == null ? TypeInfo.OBJECT : staticType);
            }

            return super.wrap(cx, scope, obj, staticType);
        }

        @Override
        public Object wrap(Context cx, Scriptable scope, Object obj, Class<?> staticType)
        {
            if (isCollection(obj))
            {
                return new CollectionJavaObject(scope, obj, TypeInfoFactory.GLOBAL.create(staticType == null ? Object.class : staticType));
            }

            return super.wrap(cx, scope, obj, staticType);
        }

        private static boolean isCollection(Object object)
        {
            return object instanceof Map || object instanceof Set || (object instanceof Iterable && !(object instanceof CharSequence));
        }
    }

    private static final class CollectionJavaObject extends NativeJavaObject
    {
        /** Lazily materialized values for Set/Map/Iterable iteration. */
        private Object[] values;

        CollectionJavaObject(Scriptable scope, Object javaObject, TypeInfo staticType)
        {
            super(scope, javaObject, staticType);
        }

        private void ensureValues()
        {
            if (this.values != null)
            {
                return;
            }

            List<Object> values = new ArrayList<Object>();
            Object object = this.javaObject;

            if (object instanceof Map)
            {
                values.addAll(((Map<?, ?>) object).values());
            }
            else if (object instanceof Iterable)
            {
                for (Object value : (Iterable<?>) object)
                {
                    values.add(value);
                }
            }

            this.values = values.toArray();
        }

        private int size()
        {
            Object object = this.javaObject;

            if (object instanceof Collection)
            {
                return ((Collection<?>) object).size();
            }

            if (object instanceof Map)
            {
                return ((Map<?, ?>) object).size();
            }

            this.ensureValues();

            return this.values.length;
        }

        @Override
        public Object[] getIds()
        {
            Object[] ids = new Object[this.size()];

            for (int i = 0; i < ids.length; i++)
            {
                ids[i] = i;
            }

            return ids;
        }

        @Override
        public Object get(int index, Scriptable start)
        {
            Object object = this.javaObject;

            /* Lists can be read by index directly, so normal for each loops
             * do not need to copy the whole collection first. */
            if (object instanceof List)
            {
                List<?> list = (List<?>) object;

                if (index >= 0 && index < list.size())
                {
                    return Context.javaToJS(list.get(index), start);
                }

                return super.get(index, start);
            }

            this.ensureValues();

            if (index >= 0 && index < this.values.length)
            {
                return Context.javaToJS(this.values[index], start);
            }

            return super.get(index, start);
        }

        @Override
        public boolean has(int index, Scriptable start)
        {
            return index >= 0 && index < this.size();
        }
    }

    /**
     * Client scripts may only reach Minecraft, Mojang and Mappet classes plus
     * the JDK types that regularly cross the API boundary. Everything else
     * (files, processes, reflection, class loaders, ...) stays hidden.
     */
    private static final class Sandbox implements ClassShutter
    {
        static final Sandbox INSTANCE = new Sandbox();

        private static final Set<String> ALLOWED = new LinkedHashSet<String>(Arrays.asList(
            "java.lang.String", "java.lang.Boolean", "java.lang.Byte", "java.lang.Short",
            "java.lang.Integer", "java.lang.Long", "java.lang.Float", "java.lang.Double",
            "java.lang.Character", "java.lang.Number", "java.lang.CharSequence",
            "java.lang.Iterable", "java.lang.Comparable",
            "java.util.Collection", "java.util.List", "java.util.Set", "java.util.Map",
            "java.util.SortedMap", "java.util.SortedSet", "java.util.NavigableMap",
            "java.util.NavigableSet", "java.util.Queue", "java.util.Deque",
            "java.util.ArrayList", "java.util.LinkedList", "java.util.HashMap",
            "java.util.LinkedHashMap", "java.util.TreeMap", "java.util.HashSet",
            "java.util.LinkedHashSet", "java.util.TreeSet", "java.util.Iterator",
            "java.util.ListIterator", "java.util.UUID", "java.util.Optional",
            "java.util.OptionalInt", "java.util.OptionalLong", "java.util.OptionalDouble",
            "java.util.Map$Entry", "java.util.AbstractMap$SimpleEntry",
            "java.util.AbstractMap$SimpleImmutableEntry",
            "java.util.function.Consumer", "java.util.function.Function",
            "java.util.function.Predicate", "java.util.function.Supplier",
            "java.util.function.BiConsumer", "java.util.function.BiFunction",
            "java.util.function.UnaryOperator", "java.util.function.BinaryOperator"
        ));

        @Override
        public boolean visibleToScripts(String name)
        {
            if (name == null)
            {
                return false;
            }

            if (name.startsWith("net.minecraft.") || name.startsWith("com.mojang.") || name.startsWith("mchorse."))
            {
                return true;
            }

            return ALLOWED.contains(name)
                || name.startsWith("jdk.proxy")
                || name.startsWith("com.sun.proxy")
                || name.startsWith("java.util.function.")
                || name.startsWith("java.util.Collections$")
                || name.startsWith("java.util.ImmutableCollections$")
                || name.startsWith("java.util.Arrays$")
                || name.startsWith("java.util.HashMap$")
                || name.startsWith("java.util.LinkedHashMap$")
                || name.startsWith("java.util.TreeMap$")
                || name.startsWith("java.util.HashSet$")
                || name.startsWith("java.util.LinkedHashSet$")
                || name.startsWith("java.util.TreeSet$")
                || name.startsWith("java.util.ArrayList$")
                || name.startsWith("java.util.LinkedList$");
        }
    }

    /* ScriptEngineFactory */

    private static final class RhinoEngineFactory implements ScriptEngineFactory
    {
        @Override
        public String getEngineName()
        {
            return ENGINE_NAME;
        }

        @Override
        public String getEngineVersion()
        {
            return ENGINE_VERSION;
        }

        @Override
        public List<String> getExtensions()
        {
            return Collections.singletonList("js");
        }

        @Override
        public List<String> getMimeTypes()
        {
            return Arrays.asList("application/javascript", "text/javascript", "application/ecmascript", "text/ecmascript");
        }

        @Override
        public List<String> getNames()
        {
            return Arrays.asList("rhino", "mappet-rhino", "javascript");
        }

        @Override
        public String getLanguageName()
        {
            return "JavaScript";
        }

        @Override
        public String getLanguageVersion()
        {
            return "ES6";
        }

        @Override
        public Object getParameter(String key)
        {
            if (ScriptEngine.ENGINE.equals(key)) return this.getEngineName();
            if (ScriptEngine.ENGINE_VERSION.equals(key)) return this.getEngineVersion();
            if (ScriptEngine.NAME.equals(key)) return this.getNames().get(0);
            if (ScriptEngine.LANGUAGE.equals(key)) return this.getLanguageName();
            if (ScriptEngine.LANGUAGE_VERSION.equals(key)) return this.getLanguageVersion();

            return null;
        }

        @Override
        public String getMethodCallSyntax(String obj, String method, String... args)
        {
            return obj + "." + method + "(" + String.join(", ", args) + ")";
        }

        @Override
        public String getOutputStatement(String toDisplay)
        {
            return "print(" + toDisplay + ")";
        }

        @Override
        public String getProgram(String... statements)
        {
            return String.join("\n", statements);
        }

        @Override
        public ScriptEngine getScriptEngine()
        {
            return new MappetRhinoEngine();
        }
    }
}
