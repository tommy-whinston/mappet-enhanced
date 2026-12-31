package mchorse.mappet.api.scripts;

import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.integration.ScriptExtensions;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.events.RegisterScriptVariablesEvent;
import mchorse.mappet.api.utils.manager.FolderManager;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.Utils;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.FileUtils;

import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ScriptManager extends FolderManager<Script>
{
    private final boolean compileEnabled;
    private final boolean restrictJavaTypes;

    public final Map<String, Object> objects = new HashMap<String, Object>();

    /** Definitions and JavaScript source loaded from disk once per reload/save. */
    private final Map<String, Script> scripts = new LinkedHashMap<String, Script>();
    /** Only successfully compiled scripts are published here. */
    private final Map<String, Script> compiledScripts = new HashMap<String, Script>();
    /** Parsed import lists cached by script id and source code. */
    private final Map<String, CachedImports> importCache = new HashMap<String, CachedImports>();
    private int generation;
    private boolean deferInit;

    /* Single shared factory: ScriptFactory is stateless apart from a Random,
     * so there is no need to allocate one per eval() call. */
    private final ScriptFactory scriptFactory;

    public ScriptManager(File folder)
    {
        this(folder, true, false);
    }

    public ScriptManager(File folder, boolean compileEnabled, boolean restrictJavaTypes)
    {
        this(folder, compileEnabled, restrictJavaTypes, new ScriptFactory());
    }

    public ScriptManager(File folder, boolean compileEnabled, boolean restrictJavaTypes, ScriptFactory scriptFactory)
    {
        super(folder);

        this.compileEnabled = compileEnabled;
        this.restrictJavaTypes = restrictJavaTypes;
        this.scriptFactory = scriptFactory == null ? new ScriptFactory() : scriptFactory;
    }

    /** Creates the Nashorn engine used for this manager's scripts. */
    public ScriptEngine createEngine()
    {
        return this.restrictJavaTypes ? ScriptUtils.createClientEngine() : ScriptUtils.createEngine();
    }

    public boolean isRestricted()
    {
        return this.restrictJavaTypes;
    }

    /** Factory bound to scripts as the {@code mappet} variable. */
    public ScriptFactory createScriptFactory()
    {
        return this.scriptFactory;
    }

    public Object eval(ScriptEngine engine, String code, DataContext context) throws ScriptException
    {
        ScriptEvent event = new ScriptEvent(context, "", "");
        synchronized (Mappet.EVENT_BUS)
        {
            Mappet.EVENT_BUS.post(new RegisterScriptVariablesEvent(engine));
        }
        ScriptExtensions.inject(engine, this.restrictJavaTypes);
        engine.put("mappet", this.scriptFactory);
        event.prepareJSData(engine);
        engine.put("c", event);

        javax.script.ScriptEngine previous = mchorse.mappet.utils.ScriptUtils.currentEngine();

        mchorse.mappet.utils.ScriptUtils.setCurrentEngine(engine);

        try
        {
            return engine.eval(code);
        }
        finally
        {
            mchorse.mappet.utils.ScriptUtils.setCurrentEngine(previous);
        }
    }

    public DataContext prepareContext(Object key)
    {
        DataContext context;

        if (key instanceof ServerPlayerEntity)
        {
            context = new DataContext((ServerPlayerEntity) key);
        }
        else if (key instanceof MinecraftServer)
        {
            context = new DataContext((MinecraftServer) key);
        }
        else if (key instanceof MobEntity)
        {
            context = new DataContext((MobEntity) key);
        }
        else
        {
            MinecraftServer server = Mappet.server;
            context = new DataContext(server);
        }

        return context;
    }

    /**
     * Execute given script
     */
    public Object execute(String id, String function, DataContext context) throws ScriptException, NoSuchMethodException
    {
        Script script = this.getScript(id);

        return script == null ? null : script.execute(function, context);
    }

    public Object execute(String id, String function, DataContext context, Object... args) throws ScriptException, NoSuchMethodException
    {
        Script script = this.getScript(id);

        return script == null ? null : script.execute(function, context, args);
    }

    /** Fast path for trigger blocks which already resolved a compiled Script. */
    public Object execute(Script script, String function, DataContext context) throws ScriptException, NoSuchMethodException
    {
        return script == null ? null : script.execute(function, context);
    }

    /** Fast path for trigger blocks which already resolved a compiled Script. */
    public Object execute(Script script, String function, DataContext context, Object... args) throws ScriptException, NoSuchMethodException
    {
        return script == null ? null : script.execute(function, context, args);
    }

    public int getGeneration()
    {
        return this.generation;
    }

    private Script getScript(String id)
    {
        return this.compiledScripts.get(normalizeId(id));
    }

    /** Returns a definition whose source is already cached in memory. */
    public Script getCachedScript(String id)
    {
        return this.scripts.get(normalizeId(id));
    }

    /** Adds a definition received from the server without touching disks. */
    public void putInMemory(String id, Script script)
    {
        this.scripts.put(normalizeId(id), script);
    }

    /** Replaces all in-memory definitions and rebuilds only what changed. */
    public void replaceInMemory(Collection<Script> definitions)
    {
        Collection<Script> copy = new ArrayList<Script>(definitions);

        this.scripts.clear();

        for (Script script : copy)
        {
            String id = normalizeId(script.getId());

            if (id != null && !id.isEmpty())
            {
                this.scripts.put(id, script);
            }
        }

        if (this.compileEnabled)
        {
            this.rebuildCompiledScripts();
        }
    }

    /**
     * Applies a new in-memory snapshot and returns scripts that need to be
     * (re)compiled, including dependents of changed imports.
     */
    public Set<String> applyInMemory(Collection<Script> definitions)
    {
        Map<String, Script> next = new LinkedHashMap<String, Script>();
        Set<String> changed = new LinkedHashSet<String>();

        for (Script script : definitions)
        {
            String id = normalizeId(script.getId());

            if (id == null || id.isEmpty())
            {
                continue;
            }

            Script current = this.scripts.get(id);

            if (current != null && current.code.equals(script.code))
            {
                next.put(id, current);
            }
            else
            {
                next.put(id, script);
                changed.add(id);
            }
        }

        for (String id : this.scripts.keySet())
        {
            if (!next.containsKey(id))
            {
                changed.add(id);
            }
        }

        this.scripts.clear();
        this.scripts.putAll(next);

        if (!this.compileEnabled || changed.isEmpty())
        {
            return changed;
        }

        Map<String, Set<String>> dependents = new HashMap<String, Set<String>>();

        for (Map.Entry<String, Script> entry : next.entrySet())
        {
            for (String imported : this.getImportIds(entry.getKey(), entry.getValue()))
            {
                Set<String> ids = dependents.get(imported);

                if (ids == null)
                {
                    ids = new LinkedHashSet<String>();
                    dependents.put(imported, ids);
                }

                ids.add(entry.getKey());
            }
        }

        Set<String> toCompile = new LinkedHashSet<String>(changed);
        Deque<String> queue = new ArrayDeque<String>(changed);

        while (!queue.isEmpty())
        {
            String id = queue.poll();
            Set<String> ids = dependents.get(id);

            if (ids == null)
            {
                continue;
            }

            for (String dependent : ids)
            {
                if (toCompile.add(dependent))
                {
                    queue.add(dependent);
                }
            }
        }

        return toCompile;
    }

    private Set<String> getImportIds(String id, Script script)
    {
        CachedImports cached = this.importCache.get(id);

        if (cached != null && cached.code.equals(script.code))
        {
            return cached.ids;
        }

        Set<String> ids = new LinkedHashSet<String>();

        for (ScriptImportResolver.ImportStatement statement : ScriptImportResolver.parseImports(script.code))
        {
            if (statement.id != null)
            {
                ids.add(statement.id);
            }
        }

        this.importCache.put(id, new CachedImports(script.code, ids));

        return ids;
    }

    /** Compiles the given in-memory scripts and their current dependencies. */
    public void compileScripts(Collection<String> ids)
    {
        if (!this.compileEnabled || ids.isEmpty())
        {
            return;
        }

        Map<String, Script> next = new HashMap<String, Script>(this.compiledScripts);
        boolean changed = false;

        for (String rawId : ids)
        {
            String id = normalizeId(rawId);
            Script script = this.scripts.get(id);

            if (script == null)
            {
                if (next.remove(id) != null)
                {
                    changed = true;
                }

                continue;
            }

            changed |= this.compileOne(id, script, next, next);
        }

        this.commitCompiled(next, changed);
    }

    /** Replaces definitions without compiling or analyzing dependencies. */
    public void setInMemory(Collection<Script> definitions)
    {
        this.scripts.clear();
        this.compiledScripts.clear();

        for (Script script : definitions)
        {
            String id = normalizeId(script.getId());

            if (id != null && !id.isEmpty())
            {
                this.scripts.put(id, script);
            }
        }
    }

    /** Merges scripts compiled by another manager (used by parallel preload). */
    public void adoptCompiled(Map<String, Script> compiled)
    {
        this.compiledScripts.putAll(compiled);

        if (!compiled.isEmpty())
        {
            this.generation++;
        }
    }

    /** Copy of the successfully compiled scripts. */
    public Map<String, Script> getCompiledScripts()
    {
        return new HashMap<String, Script>(this.compiledScripts);
    }

    /**
     * Applies a new in-memory snapshot while preserving unchanged script
     * objects and recompiling only changed scripts and their dependents.
     */
    public void replaceInMemoryIncremental(Collection<Script> definitions)
    {
        this.compileScripts(this.applyInMemory(definitions));
    }

    /** Defers top-level initialization of scripts to the caller thread. */
    public void setDeferInit(boolean deferInit)
    {
        this.deferInit = deferInit;
    }

    boolean isDeferInit()
    {
        return this.deferInit;
    }

    /**
     * Initializes scripts that were compiled with deferred top-level
     * execution. Must be called on the thread that is allowed to run scripts.
     */
    public Set<String> initializeDeferred()
    {
        Set<String> failed = new LinkedHashSet<String>();

        /* Iterate definitions rather than the compiled map so top-level code
         * still runs in the same order as it was defined. */
        for (Map.Entry<String, Script> entry : this.scripts.entrySet())
        {
            Script compiled = this.compiledScripts.get(entry.getKey());

            if (compiled != null && !compiled.initializeDeferred())
            {
                failed.add(entry.getKey());
            }
        }

        for (String id : failed)
        {
            this.compiledScripts.remove(id);
        }

        if (!failed.isEmpty())
        {
            this.generation++;
        }

        return failed;
    }

    /** Recompiles changed in-memory definitions (used by the client runtime). */
    public void compileInMemory()
    {
        this.rebuildCompiledScripts();
    }

    /** Returns a successfully compiled script, or null if compilation failed. */
    public Script getCompiledScript(String id)
    {
        return id == null ? null : this.compiledScripts.get(normalizeId(id));
    }

    /** Snapshot of all loaded definitions for synchronization. */
    public Collection<Script> getDefinitions()
    {
        return new ArrayList<Script>(this.scripts.values());
    }

    @Override
    public Collection<String> getKeys()
    {
        if (this.folder == null)
        {
            return Collections.emptySet();
        }

        Set<String> set = new LinkedHashSet<String>();

        this.recursiveFindJavaScript(set, this.folder, "");

        return set;
    }

    @Override
    public Script create(String id, NbtCompound tag)
    {
        Script script = new Script();

        if (tag != null)
        {
            script.deserializeNBT(tag);
        }

        script.setId(id);

        return script;
    }

    /* Custom implementation of base manager to support .js files */

    @Override
    public Script load(String id)
    {
        id = normalizeId(id);

        Script cached = this.scripts.get(id);

        if (cached != null)
        {
            return cached;
        }

        Script script = this.loadFromDisk(id);

        if (script != null)
        {
            this.scripts.put(id, script);
        }

        return script;
    }

    private Script loadFromDisk(String id)
    {
        if (id == null || id.endsWith("/"))
        {
            return null;
        }

        File scriptFile = this.getScriptFile(id);

        if (scriptFile == null || !scriptFile.isFile())
        {
            return null;
        }

        try
        {
            String code = FileUtils.readFileToString(scriptFile, Utils.getCharset());
            Script script = new Script();

            script.setId(id);
            script.code = normalizeCode(code);

            return script;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Failed to read Mappet script {}", id, e);

            return null;
        }
    }

    private static String normalizeCode(String code)
    {
        return code.replace("\t", "    ").replace("\r", "");
    }

    @Override
    public boolean save(String id, NbtCompound tag)
    {
        id = normalizeId(id);

        NbtCompound definitionTag = tag.copy();
        String code = normalizeCode(new String(definitionTag.getByteArray("Code"), StandardCharsets.UTF_8));
        Script current = this.scripts.get(id);

        /* Editor synchronization sends every script on join. Nothing changed,
         * so do not rewrite the file or rebuild the script cache. */
        if (current != null && current.code.equals(code) && (!this.compileEnabled || this.compiledScripts.containsKey(id)))
        {
            return true;
        }

        boolean sourceSaved = false;

        try
        {
            FileUtils.writeStringToFile(this.getScriptFile(id), code, Utils.getCharset());
            sourceSaved = true;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Failed to write Mappet script {}", id, e);
        }

        if (!sourceSaved)
        {
            return false;
        }

        /* .js is the only script storage now. */
        Script script = this.create(id, definitionTag);
        script.code = code;
        this.scripts.put(id, script);

        if (this.compileEnabled)
        {
            this.rebuildCompiledScripts();
        }

        return true;
    }

    /* Custom implementation of folder manager to support .js files */

    @Override
    public boolean exists(String name)
    {
        name = normalizeId(name);

        File scriptFile = this.getScriptFile(name);

        return scriptFile != null && scriptFile.exists();
    }

    @Override
    public boolean rename(String id, String newId)
    {
        id = normalizeId(id);
        newId = normalizeId(newId);

        File scriptFile = this.getScriptFile(id);

        if (scriptFile == null || !scriptFile.exists())
        {
            return false;
        }

        boolean result = scriptFile.renameTo(this.getScriptFile(newId));

        if (result)
        {
            Script script = this.scripts.remove(id);

            if (script != null)
            {
                script.setId(newId);
                script.clearCompiled();
                this.scripts.put(newId, script);
            }

            if (this.compileEnabled)
            {
                this.rebuildCompiledScripts();
            }
        }

        return result;
    }

    @Override
    public boolean delete(String name)
    {
        name = normalizeId(name);

        File scriptFile = this.getScriptFile(name);

        if (scriptFile == null || !scriptFile.delete())
        {
            return false;
        }

        this.scripts.remove(name);

        if (this.compileEnabled)
        {
            this.rebuildCompiledScripts();
        }

        return true;
    }

    private void recursiveFindJavaScript(Set<String> set, File folder, String prefix)
    {
        File[] files = folder.listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            String name = file.getName();

            if (file.isFile() && name.endsWith(".js"))
            {
                set.add(prefix + name.substring(0, name.length() - 3));
            }
            else if (file.isDirectory())
            {
                File[] children = file.listFiles();

                if (children == null || children.length == 0)
                {
                    set.add(prefix + name + "/");
                }
                else
                {
                    this.recursiveFindJavaScript(set, file, prefix + name + "/");
                }
            }
        }
    }

    public File getScriptFile(String id)
    {
        return this.getFile(normalizeId(id));
    }

    @Override
    protected String getExtension()
    {
        return ".js";
    }

    private static String normalizeId(String id)
    {
        return id != null && id.endsWith(".js") ? id.substring(0, id.length() - 3) : id;
    }

    public void initiateAllScripts()
    {
        this.scripts.clear();

        for (String id : this.getKeys())
        {
            /* Empty folders are exposed as folder markers by getKeys(). */
            if (id.endsWith("/"))
            {
                continue;
            }

            Script script = this.loadFromDisk(id);

            if (script != null)
            {
                this.scripts.put(id, script);
            }
        }

        if (this.compileEnabled)
        {
            this.rebuildCompiledScripts();
        }
    }

    /**
     * Loads script definitions without compiling or executing them. Used by the
     * server-side storage for client scripts: the server only distributes the
     * source, while the client does the compilation and execution.
     */
    public void loadDefinitions()
    {
        this.scripts.clear();

        for (String id : this.getKeys())
        {
            /* Empty folders are exposed as folder markers by getKeys(). */
            if (id.endsWith("/"))
            {
                continue;
            }

            Script script = this.loadFromDisk(id);

            if (script != null)
            {
                this.scripts.put(id, script);
            }
        }
    }

    /**
     * Rebuilds the executable cache entirely from in-memory definitions.
     * Scripts with syntax/library errors are logged and deliberately omitted.
     */
    private void rebuildCompiledScripts()
    {
        Map<String, Script> next = new HashMap<String, Script>();
        boolean changed = false;

        for (Map.Entry<String, Script> entry : this.scripts.entrySet())
        {
            changed |= this.compileOne(entry.getKey(), entry.getValue(), this.compiledScripts, next);
        }

        this.commitCompiled(next, changed);
    }

    /**
     * Compiles a single definition into the target cache. Returns true when the
     * script was recompiled or failed, false when the previous compiled script
     * can be reused as-is.
     */
    private boolean compileOne(String id, Script definition, Map<String, Script> previousMap, Map<String, Script> target)
    {
        try
        {
            ScriptImportResolver.Result source = definition.composeSource(this);
            Script previous = previousMap.get(id);

            if (previous != null && previous.isCompiled()
                && previous.getCompiledFingerprint() == Script.fingerprint(source))
            {
                target.put(id, previous);
                return false;
            }

            definition.clearCompiled();
            definition.compile(this, source);
            target.put(id, definition);
            return true;
        }
        catch (Exception e)
        {
            /* A previously compiled script disappears from the cache when
             * its new source fails. */
            target.remove(id);
            Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", id, e.getMessage());
            return true;
        }
    }

    /** Publishes a new compiled cache and bumps the generation when it changed. */
    private void commitCompiled(Map<String, Script> next, boolean changed)
    {
        changed |= !this.compiledScripts.keySet().equals(next.keySet());

        this.compiledScripts.clear();
        this.compiledScripts.putAll(next);

        if (changed)
        {
            this.generation++;
        }
    }

    private static final class CachedImports
    {
        private final String code;
        private final Set<String> ids;

        private CachedImports(String code, Set<String> ids)
        {
            this.code = code;
            this.ids = ids;
        }
    }
}
