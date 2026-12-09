package mchorse.mappet.api.scripts;

import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.manager.BaseManager;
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

public class ScriptManager extends BaseManager<Script>
{
    private final boolean compileEnabled;
    private final boolean restrictJavaTypes;

    public final Map<String, Object> objects = new HashMap<String, Object>();

    /** Definitions and JavaScript source loaded from disk once per reload/save. */
    private final Map<String, Script> scripts = new LinkedHashMap<String, Script>();
    /** Legacy metadata files were saved as {@code name.js.json}. */
    private boolean migratedJsMetadata;
    /** Only successfully compiled scripts are published here. */
    private final Map<String, Script> compiledScripts = new HashMap<String, Script>();
    /** Parsed import lists cached by script id and source code. */
    private final Map<String, CachedImports> importCache = new HashMap<String, CachedImports>();
    private int generation;
    private boolean deferUniqueInit;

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

    /** Factory bound to scripts as the {@code mappet} variable. */
    public ScriptFactory createScriptFactory()
    {
        return this.scriptFactory;
    }

    public Object eval(ScriptEngine engine, String code, DataContext context) throws ScriptException
    {
        ScriptEvent event = new ScriptEvent(context, "", "");
        engine.put("mappet", this.scriptFactory);
        event.prepareJSData(engine);
        engine.put("c", event);

        return engine.eval(code);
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

            if (current != null && current.unique == script.unique && current.code.equals(script.code))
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

        boolean compiledChanged = false;

        for (String rawId : ids)
        {
            String id = normalizeId(rawId);
            Script script = this.scripts.get(id);

            if (script == null)
            {
                if (this.compiledScripts.remove(id) != null)
                {
                    compiledChanged = true;
                }

                continue;
            }

            try
            {
                ScriptImportResolver.Result source = script.composeSource(this);
                Script previous = this.compiledScripts.get(id);

                if (previous != null && previous.isCompiled() && previous.unique == script.unique
                    && previous.getCompiledFingerprint() == Script.fingerprint(source))
                {
                    this.compiledScripts.put(id, previous);
                    continue;
                }

                script.clearCompiled();
                script.compile(this, source);
                this.compiledScripts.put(id, script);
                compiledChanged = true;
            }
            catch (Exception e)
            {
                this.compiledScripts.remove(id);
                compiledChanged = true;
                Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", id, e.getMessage());
            }
        }

        if (compiledChanged)
        {
            this.generation++;
        }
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

    /** Defers top-level initialization of unique scripts to the caller thread. */
    public void setDeferUniqueInit(boolean deferUniqueInit)
    {
        this.deferUniqueInit = deferUniqueInit;
    }

    boolean isDeferUniqueInit()
    {
        return this.deferUniqueInit;
    }

    /**
     * Initializes unique scripts that were compiled with deferred top-level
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

        this.migrateJsMetadata();
        this.recursiveFind(set, this.folder, "");
        this.recursiveFindJavaScript(set, this.folder, "");

        return set;
    }

    @Override
    protected Script createData(String id, NbtCompound tag)
    {
        Script script = new Script();

        if (tag != null)
        {
            script.deserializeNBT(tag);
        }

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

        Script script = super.load(id);
        File scriptFile = this.getScriptFile(id);

        if (scriptFile != null && scriptFile.isFile())
        {
            try
            {
                String code = FileUtils.readFileToString(scriptFile, Utils.getCharset());

                if (script == null)
                {
                    script = new Script();
                    script.setId(id);
                }

                script.code = normalizeCode(code);
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to read Mappet script {}", id, e);
                return null;
            }
        }

        return script;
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
        boolean unique = definitionTag.getBoolean("Unique");
        Script current = this.scripts.get(id);

        /* Editor synchronization sends every script on join. Nothing changed,
         * so do not rewrite the file or rebuild the script cache. */
        if (current != null && current.unique == unique && current.code.equals(code) && (!this.compileEnabled || this.compiledScripts.containsKey(id)))
        {
            return true;
        }

        NbtCompound metadataTag = definitionTag.copy();
        metadataTag.remove("Code");

        boolean metadataSaved = super.save(id, metadataTag);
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

        if (!metadataSaved || !sourceSaved)
        {
            return false;
        }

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

        return super.exists(name) || (scriptFile != null && scriptFile.exists());
    }

    @Override
    public boolean rename(String id, String newId)
    {
        id = normalizeId(id);
        newId = normalizeId(newId);

        File scriptFile = this.getScriptFile(id);
        boolean result = super.rename(id, newId);

        if (scriptFile != null && scriptFile.exists())
        {
            result = scriptFile.renameTo(this.getScriptFile(newId)) || result;
        }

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

        boolean result = super.delete(name);
        File scriptFile = this.getScriptFile(name);
        result = (scriptFile != null && scriptFile.delete()) || result;

        if (result)
        {
            this.scripts.remove(name);

            if (this.compileEnabled)
            {
                this.rebuildCompiledScripts();
            }
        }

        return result;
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
                this.recursiveFindJavaScript(set, file, prefix + name + "/");
            }
        }
    }

    @Override
    protected boolean isData(File file)
    {
        return file.getName().endsWith(".json") || file.getName().endsWith(".js");
    }

    public File getScriptFile(String id)
    {
        if (this.folder == null)
        {
            return null;
        }

        return new File(this.folder, normalizeId(id) + ".js");
    }

    private static String normalizeId(String id)
    {
        return id != null && id.endsWith(".js") ? id.substring(0, id.length() - 3) : id;
    }

    /**
     * Older builds appended {@code .js} to script IDs, which produced a
     * metadata file named {@code test.js.json} next to {@code test.js}. That
     * made the script show up twice. Merge such metadata into the canonical
     * {@code test.json} file.
     */
    private void migrateJsMetadata()
    {
        if (this.migratedJsMetadata || this.folder == null)
        {
            return;
        }

        this.migratedJsMetadata = true;
        this.migrateJsMetadata(this.folder);
    }

    private void migrateJsMetadata(File folder)
    {
        File[] files = folder.listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            if (file.isDirectory())
            {
                this.migrateJsMetadata(file);

                continue;
            }

            String name = file.getName();

            if (!name.endsWith(".js.json"))
            {
                continue;
            }

            String base = name.substring(0, name.length() - ".json".length());
            File target = new File(folder, normalizeId(base) + ".json");

            if (target.exists())
            {
                file.delete();
            }
            else
            {
                file.renameTo(target);
            }
        }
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
        Map<String, Script> nextCompiled = new HashMap<String, Script>();
        boolean changed = false;

        for (Map.Entry<String, Script> entry : this.scripts.entrySet())
        {
            String id = entry.getKey();
            Script definition = entry.getValue();

            try
            {
                ScriptImportResolver.Result source = definition.composeSource(this);
                Script previous = this.compiledScripts.get(id);

                if (previous != null && previous.isCompiled() && previous.unique == definition.unique && previous.getCompiledFingerprint() == Script.fingerprint(source))
                {
                    /* Source and imports are unchanged, so keep the live Nashorn
                     * context (including its global state and warm functions). */
                    nextCompiled.put(id, previous);
                    continue;
                }

                definition.clearCompiled();
                definition.compile(this, source);
                nextCompiled.put(id, definition);
                changed = true;
            }
            catch (Exception e)
            {
                /* A previously compiled script disappears from the cache when
                 * its new source fails, which the key set comparison catches. */
                Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", id, e.getMessage());
            }
        }

        changed |= !this.compiledScripts.keySet().equals(nextCompiled.keySet());

        this.compiledScripts.clear();
        this.compiledScripts.putAll(nextCompiled);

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
