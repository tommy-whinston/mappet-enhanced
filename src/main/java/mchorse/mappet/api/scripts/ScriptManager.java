package mchorse.mappet.api.scripts;

import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.manager.BaseManager;
import mchorse.mappet.utils.ScriptUtils;
import mchorse.mappet.utils.Utils;
import mchorse.mappet.utils.rhino.MappetRhinoEngine;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Formatting;
import org.apache.commons.io.FileUtils;

import javax.script.Bindings;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
    private int generation;
    /**
     * REPL engines, keyed by the UUID of whoever opened the REPL rather than by
     * the entity itself: keying by entity kept the whole player object (and its
     * world and connection) alive for as long as the server ran.
     */
    private final Map<UUID, ScriptEngine> repls = new HashMap<UUID, ScriptEngine>();
    private String replOutput = "";

    /** Stands in for the console/server REPL, which has no player UUID. */
    private static final UUID SERVER_REPL = new UUID(0L, 0L);

    /** Safety valve so a busy server cannot accumulate engines without bound. */
    private static final int MAX_REPLS = 32;

    /* Single shared factory: ScriptFactory is stateless apart from a Random,
     * so there is no need to allocate one per eval()/REPL call. */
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

    /** Creates the Rhino engine used for this manager's scripts. */
    public ScriptEngine createEngine()
    {
        return this.restrictJavaTypes ? ScriptUtils.createClientEngine() : ScriptUtils.createEngine();
    }

    /** Factory bound to scripts as the {@code mappet} variable. */
    public ScriptFactory createScriptFactory()
    {
        return this.scriptFactory;
    }

    /**
     * Execute a REPL code that came from a player
     */
    public String executeRepl(Object key, String code) throws ScriptException
    {
        UUID id = replKey(key);
        ScriptEngine engine = this.repls.get(id);

        this.replOutput = "";

        if (engine == null)
        {
            if (this.repls.size() >= MAX_REPLS)
            {
                this.repls.clear();
            }

            engine = ScriptUtils.createEngine();

            engine.put("____manager____", this);
            engine.put("mappet", this.scriptFactory);

            ScriptEvent event = new ScriptEvent(this.prepareContext(key), "", "");
            engine.put("c", event);
            engine.put("s", event.getSubject());

            engine.eval("var __p__ = print; print = function(message) { ____manager____.replPrint(message); __p__(message); };");

            this.repls.put(id, engine);
        }

        Object object = engine.eval(code);

        if (this.replOutput.isEmpty())
        {
            this.replPrint(object);
        }

        return this.replOutput;
    }

    /**
     * Map a REPL owner to a stable identity that does not hold on to game
     * objects.
     */
    private static UUID replKey(Object key)
    {
        return key instanceof Entity ? ((Entity) key).getUuid() : SERVER_REPL;
    }

    /**
     * Drops the REPL engine of a player, which must happen when they leave:
     * otherwise the engine and everything it captured stay in memory until the
     * server restarts.
     */
    public void removeRepl(UUID id)
    {
        if (id != null)
        {
            this.repls.remove(id);
        }
    }

    public void clearRepls()
    {
        this.repls.clear();
    }

    public Object eval(ScriptEngine engine, String code, DataContext context) throws ScriptException
    {
        ScriptEvent event = new ScriptEvent(context, "", "");
        engine.put("mappet", this.scriptFactory);
        event.prepareJSData(engine);
        engine.put("c", event);

        return engine.eval(code);
    }

    /**
     * Execute a compiled inline trigger script in a fresh scope while reusing
     * an existing Rhino engine. This avoids creating a complete engine and its
     * standard objects for every trigger execution.
     */
    public Object eval(MappetRhinoEngine engine, CompiledScript compiled, DataContext context) throws ScriptException
    {
        Bindings bindings = engine.createBindings();
        bindings.put("mappet", this.scriptFactory);

        ScriptEvent event = new ScriptEvent(context, "", "");

        return engine.evalCompiledFresh(compiled, bindings, () ->
        {
            event.prepareJSData(engine);
            engine.put("c", event);
        });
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

    public void replPrint(Object object)
    {
        if (object == null || ScriptUtils.isUndefined(object))
        {
            object = Formatting.GRAY + "undefined";
        }

        this.replOutput += object.toString() + "\n";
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
     *
     * <p>Changed sources are compiled in parallel, but unique scripts' top
     * level code is evaluated sequentially on the calling thread afterwards.
     * Top level script code is allowed to touch Mappet/Minecraft state and
     * must not run concurrently.</p>
     */
    private synchronized void rebuildCompiledScripts()
    {
        Map<String, Script> nextCompiled = new HashMap<String, Script>();
        List<ScriptJob> pending = new ArrayList<ScriptJob>();

        for (Map.Entry<String, Script> entry : new ArrayList<Map.Entry<String, Script>>(this.scripts.entrySet()))
        {
            String id = entry.getKey();
            Script definition = entry.getValue();

            try
            {
                ScriptImportResolver.Result source = definition.composeSource(this);
                Script previous = this.compiledScripts.get(id);

                if (previous != null && previous.isCompiled() && previous.isInitialized() && previous.unique == definition.unique && previous.getCompiledFingerprint() == Script.fingerprint(source))
                {
                    /* Source and imports are unchanged, so keep the live Rhino
                     * context (including its global state and warm functions). */
                    nextCompiled.put(id, previous);
                    continue;
                }

                definition.clearCompiled();
                pending.add(new ScriptJob(id, definition, source));
            }
            catch (Exception e)
            {
                /* A previously compiled script disappears from the cache when
                 * its new source fails, which the key set comparison catches. */
                Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", id, e.getMessage());
            }
        }

        if (!pending.isEmpty())
        {
            boolean changed = false;
            List<ScriptJob> prepared = new ArrayList<ScriptJob>();
            int threads = Math.min(4, Math.max(1, Runtime.getRuntime().availableProcessors() - 1));

            if (pending.size() > 1 && threads > 1)
            {
                ExecutorService executor = Executors.newFixedThreadPool(threads, runnable ->
                {
                    Thread thread = new Thread(runnable, "Mappet Script Compiler");

                    thread.setDaemon(true);

                    return thread;
                });
                List<Callable<Boolean>> tasks = new ArrayList<Callable<Boolean>>(pending.size());

                for (ScriptJob job : pending)
                {
                    tasks.add(() ->
                    {
                        try
                        {
                            job.script.prepare(this, job.source);

                            return Boolean.TRUE;
                        }
                        catch (Exception e)
                        {
                            Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", job.id, e.getMessage());

                            return Boolean.FALSE;
                        }
                    });
                }

                try
                {
                    List<Future<Boolean>> results = executor.invokeAll(tasks);

                    for (int i = 0; i < results.size(); i++)
                    {
                        try
                        {
                            if (results.get(i).get())
                            {
                                prepared.add(pending.get(i));
                            }
                        }
                        catch (Exception e)
                        {
                            Mappet.LOGGER.error("Mappet script compilation failed: {}", e.getMessage());
                        }
                    }
                }
                catch (InterruptedException e)
                {
                    Thread.currentThread().interrupt();
                    Mappet.LOGGER.error("Mappet script compilation was interrupted");
                }
                finally
                {
                    executor.shutdown();
                }
            }
            else
            {
                for (ScriptJob job : pending)
                {
                    try
                    {
                        job.script.prepare(this, job.source);
                        prepared.add(job);
                    }
                    catch (Exception e)
                    {
                        Mappet.LOGGER.error("Mappet script '{}' was not compiled: {}", job.id, e.getMessage());
                    }
                }
            }

            /* Top level code of unique scripts must run on the server/client
             * thread, in the original definition order. */
            for (ScriptJob job : prepared)
            {
                try
                {
                    job.script.initialize();
                    nextCompiled.put(job.id, job.script);
                    changed = true;
                }
                catch (Exception e)
                {
                    job.script.clearCompiled();
                    Mappet.LOGGER.error("Mappet script '{}' was not initialized: {}", job.id, e.getMessage());
                }
            }

            changed |= !this.compiledScripts.keySet().equals(nextCompiled.keySet());

            this.compiledScripts.clear();
            this.compiledScripts.putAll(nextCompiled);

            if (changed)
            {
                this.generation++;
            }

            return;
        }

        boolean changed = !this.compiledScripts.keySet().equals(nextCompiled.keySet());

        this.compiledScripts.clear();
        this.compiledScripts.putAll(nextCompiled);

        if (changed)
        {
            this.generation++;
        }
    }

    private static final class ScriptJob
    {
        private final String id;
        private final Script script;
        private final ScriptImportResolver.Result source;

        private ScriptJob(String id, Script script, ScriptImportResolver.Result source)
        {
            this.id = id;
            this.script = script;
            this.source = source;
        }
    }
}
