package mchorse.mappet.client.scripts;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.api.scripts.ScriptManager;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.ui.UIContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import javax.script.ScriptException;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side registry of server-stored client scripts. The server sends a
 * snapshot on join and after every change; this class compiles the snapshot
 * with the normal Nashorn pipeline and runs each script's {@code main}.
 */
public final class ClientScriptManager
{
    private static final ClientScriptManager INSTANCE = new ClientScriptManager();

    private final Map<String, Script> scripts = new LinkedHashMap<String, Script>();
    private ScriptManager compiler = new ScriptManager(null, true, true, new ClientScriptFactory());
    private States states;
    private String statesScope;
    private int inlineCounter;

    private ClientScriptManager() {}

    public static ClientScriptManager get()
    {
        return INSTANCE;
    }

    /**
     * Selects the local states file for the server or world that is being
     * joined. States are personal to this client and are stored separately
     * for every server and singleplayer world.
     */
    public void useStatesScope(String scope)
    {
        this.useStatesScope(scope, null);
    }

    /**
     * Same as {@link #useStatesScope(String)}, but also moves a states file
     * from an older scope name. Used to migrate files that contained the
     * server address before it was hashed.
     */
    public void useStatesScope(String scope, String legacyScope)
    {
        String normalized = normalizeScope(scope);

        if (normalized.equals(this.statesScope) && this.states != null)
        {
            return;
        }

        this.saveStates();

        this.statesScope = normalized;
        this.states = null;

        if (legacyScope != null)
        {
            migrateScope(normalizeScope(legacyScope), normalized);
        }
    }

    private static void migrateScope(String legacyScope, String scope)
    {
        if (legacyScope.equals(scope))
        {
            return;
        }

        File folder = new File(CommonProxy.configFolder, "client_states");
        File legacy = new File(folder, legacyScope + ".json");
        File target = new File(folder, scope + ".json");

        if (!legacy.isFile() || target.isFile())
        {
            return;
        }

        try
        {
            Files.move(legacy.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Mappet.LOGGER.info("Migrated Mappet client states to the hashed server scope");
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to migrate Mappet client states", e);
        }
    }

    /** Client-local states for the current server or world. */
    public States getStates()
    {
        if (this.states == null)
        {
            File folder = new File(CommonProxy.configFolder, "client_states");
            File file = new File(folder, (this.statesScope == null ? "default" : this.statesScope) + ".json");

            folder.mkdirs();
            migrateLegacyStates(file);

            this.states = new States(file);
            this.states.load();
        }

        return this.states;
    }

    private static String normalizeScope(String scope)
    {
        if (scope == null || scope.isEmpty())
        {
            return "default";
        }

        String normalized = scope.replaceAll("[^a-zA-Z0-9._-]", "_");

        return normalized.length() > 100 ? normalized.substring(0, 100) : normalized;
    }

    /**
     * The old single client_states.json is moved into the first server/world
     * scope that is opened after this update, so existing state progress is
     * not lost.
     */
    private static void migrateLegacyStates(File target)
    {
        if (target.isFile())
        {
            return;
        }

        File legacy = new File(CommonProxy.configFolder, "client_states.json");

        if (!legacy.isFile())
        {
            return;
        }

        try
        {
            Files.copy(legacy.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(legacy.toPath(), new File(CommonProxy.configFolder, "client_states.legacy.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            Mappet.LOGGER.info("Migrated Mappet client states to {}", target.getName());
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to migrate Mappet client states", e);
        }
    }

    public void saveStates()
    {
        if (this.states != null)
        {
            this.states.save();
        }
    }

    public void receive(NbtCompound data)
    {
        this.scripts.clear();

        ScriptManager next = new ScriptManager(null, true, true, new ClientScriptFactory());
        NbtList list = data == null ? null : data.getList("Scripts", NbtElement.COMPOUND_TYPE);

        if (list != null)
        {
            for (int i = 0; i < list.size(); i++)
            {
                NbtCompound entry = list.getCompound(i);
                String id = entry.getString("Id");

                if (id.isEmpty())
                {
                    continue;
                }

                id = normalizeId(id);

                Script script = new Script();

                script.deserializeNBT(entry);
                script.setId(id);
                this.scripts.put(id, script);
                next.putInMemory(id, script);
            }
        }

        this.compiler = next;
        this.compiler.compileInMemory();

        Mappet.LOGGER.info("Received {} Mappet client script(s)", this.scripts.size());
    }

    public void execute(String id, String function, String code)
    {
        id = normalizeId(id);

        Script script = this.scripts.get(id);

        if (script == null && code != null)
        {
            script = new Script();
            script.setId(id);
            script.code = code;
            this.scripts.put(id, script);
        }

        if (script != null && code != null && !code.equals(script.code))
        {
            script.code = code;

            ScriptManager next = new ScriptManager(null, true, true, new ClientScriptFactory());

            for (Map.Entry<String, Script> entry : this.scripts.entrySet())
            {
                next.putInMemory(entry.getKey(), entry.getValue());
            }

            this.compiler = next;
            this.compiler.compileInMemory();
        }

        this.execute(id, function, null, null, true);
    }

    public void execute(String id, String function)
    {
        this.execute(id, function, (UIContext) null, (NbtCompound) null);
    }

    public void execute(String id, String function, UIContext uiContext)
    {
        this.execute(id, function, uiContext, null);
    }

    public void execute(String id, String function, NbtCompound data)
    {
        this.execute(id, function, null, data);
    }

    public void execute(String id, String function, UIContext uiContext, NbtCompound data)
    {
        this.execute(id, function, uiContext, data, false);
    }

    private void execute(String id, String function, UIContext uiContext, NbtCompound data, boolean reportErrors)
    {
        id = normalizeId(id);

        if (function == null || function.isEmpty())
        {
            function = "main";
        }

        Script script = this.compiler.getCompiledScript(id);

        if (script == null)
        {
            Mappet.LOGGER.warn("Client script '{}' is missing or failed to compile", id);
            Mappet.logClientWarn("Client script '" + id + "' is missing or failed to compile");

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, "Compilation failed, see client logs");
            }

            return;
        }

        try
        {
            script.executeWithEvent(function, new ClientScriptEvent(MinecraftClient.getInstance(), id, function, uiContext, data));
        }
        catch (NoSuchMethodException e)
        {
            /* Not every script needs a main; absence is not an error unless
             * the user explicitly runs this script from the dashboard. */
            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        catch (ScriptException e)
        {
            Mappet.LOGGER.error("Client script '{}' failed in {}: {}", id, function, e.getMessage());
            Mappet.logClientError("Client script '" + id + "' failed in " + function + ": " + e.getMessage());

            if (reportErrors)
            {
                String fileName = e.getFileName() == null ? id : e.getFileName();

                this.reportError("mappet.error.script.error", id, fileName, e.getLineNumber(), e.getColumnNumber(), e.getMessage());
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Client script '{}' failed in {}: {}", id, function, e.getMessage());
            Mappet.logClientError("Client script '" + id + "' failed in " + function + ": " + e.getMessage());

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        finally
        {
            /* States are cheap to persist; this also covers UI handlers. */
            this.saveStates();
        }
    }

    private void reportError(String key, Object... args)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            mc.player.sendMessage(Text.translatable(key, args), false);
        }
    }

    public void executeCommand(String id, String function, NbtCompound data)
    {
        this.execute(id, function, null, data, true);
    }

    public void executeInline(String code, NbtCompound data)
    {
        this.executeInline(code, data, false);
    }

    public void executeInlineCommand(String code)
    {
        this.executeInline(code, null, true);
    }

    private void executeInline(String code, NbtCompound data, boolean reportErrors)
    {
        if (code == null || code.isBlank())
        {
            return;
        }

        String id = "__inline_" + (this.inlineCounter++);
        Script script = new Script();

        script.setId(id);
        script.code = "function main(c)\n{\n" + code + "\n}";

        ScriptManager manager = new ScriptManager(null, true, true, new ClientScriptFactory());

        manager.putInMemory(id, script);
        manager.compileInMemory();

        Script compiled = manager.getCompiledScript(id);

        if (compiled == null)
        {
            Mappet.LOGGER.warn("Inline client script failed to compile");
            Mappet.logClientWarn("Inline client script failed to compile");

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, "Compilation failed, see client logs");
            }

            return;
        }

        try
        {
            compiled.executeWithEvent("main", new ClientScriptEvent(MinecraftClient.getInstance(), id, "main", null, data));
        }
        catch (NoSuchMethodException e)
        {
            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        catch (ScriptException e)
        {
            Mappet.LOGGER.error("Inline client script failed: {}", e.getMessage());
            Mappet.logClientError("Inline client script failed: " + e.getMessage());

            if (reportErrors)
            {
                String fileName = e.getFileName() == null ? id : e.getFileName();

                this.reportError("mappet.error.script.error", id, fileName, e.getLineNumber(), e.getColumnNumber(), e.getMessage());
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Inline client script failed: {}", e.getMessage());
            Mappet.logClientError("Inline client script failed: " + e.getMessage());

            if (reportErrors)
            {
                this.reportError("mappet.error.script.empty", id, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        finally
        {
            this.saveStates();
        }
    }

    public void runAll()
    {
        if (MinecraftClient.getInstance().player == null)
        {
            return;
        }

        for (String id : new ArrayList<String>(this.scripts.keySet()))
        {
            this.execute(id, "main");
        }
    }

    public Collection<String> getIds()
    {
        return new ArrayList<String>(this.scripts.keySet());
    }

    private static String normalizeId(String id)
    {
        return id != null && id.endsWith(".js") ? id.substring(0, id.length() - 3) : id;
    }

    public void reset()
    {
        this.saveStates();
        this.states = null;
        this.statesScope = null;
        this.scripts.clear();
        this.compiler = new ScriptManager(null, true, true, new ClientScriptFactory());
    }
}
