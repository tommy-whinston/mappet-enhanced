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

import java.io.File;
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

    private ClientScriptManager() {}

    public static ClientScriptManager get()
    {
        return INSTANCE;
    }

    /** Client-local states, stored in config/mappet/client_states.json. */
    public States getStates()
    {
        if (this.states == null)
        {
            this.states = new States(new File(CommonProxy.configFolder, "client_states.json"));
            this.states.load();
        }

        return this.states;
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

        this.execute(id, function);
    }

    public void execute(String id, String function)
    {
        this.execute(id, function, (UIContext) null);
    }

    public void execute(String id, String function, UIContext uiContext)
    {
        if (function == null || function.isEmpty())
        {
            function = "main";
        }

        Script script = this.compiler.getCompiledScript(id);

        if (script == null)
        {
            Mappet.LOGGER.warn("Client script '{}' is missing or failed to compile", id);
            return;
        }

        try
        {
            script.executeWithEvent(function, new ClientScriptEvent(MinecraftClient.getInstance(), id, function, uiContext));
        }
        catch (NoSuchMethodException e)
        {
            /* Not every script needs a main; absence is not an error. */
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Client script '{}' failed in {}: {}", id, function, e.getMessage());
        }
        finally
        {
            /* States are cheap to persist; this also covers UI handlers. */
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

    public void reset()
    {
        this.saveStates();
        this.scripts.clear();
        this.compiler = new ScriptManager(null, true, true, new ClientScriptFactory());
    }
}
