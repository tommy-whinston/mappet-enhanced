package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.client.user.IScriptEvent;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.triggers.IScriptTriggerFactory;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.mclib.client.gui.utils.IconRegistry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Script factory exposed as {@code mappet} to client scripts. It inherits the
 * common helpers and adds a client-event overload for {@code createUI}.
 */
public class ClientScriptFactory extends ScriptFactory
{
    private static final Map<String, Object> OBJECTS = new HashMap<String, Object>();

    public static void clearObjects()
    {
        OBJECTS.clear();
    }

    @Override
    public Object get(String key)
    {
        return OBJECTS.get(key);
    }

    @Override
    public void set(String key, Object object)
    {
        OBJECTS.put(key, object);
    }

    @Override
    public MappetLogger getLogger()
    {
        return Mappet.clientLogger != null ? Mappet.clientLogger : Mappet.logger;
    }

    private static UnsupportedOperationException unavailable(String method)
    {
        return new UnsupportedOperationException(method + " is not available in client scripts");
    }

    @Override
    public IScriptBlockState createBlockState(String blockId, int meta)
    {
        if (blockId == null || blockId.isEmpty())
        {
            return null;
        }

        net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(blockId);

        if (id == null)
        {
            return null;
        }

        net.minecraft.block.Block block = net.minecraft.registry.Registries.BLOCK.get(id);

        if (block == null)
        {
            return null;
        }

        java.util.List<net.minecraft.block.BlockState> states = block.getStateManager().getStates();
        net.minecraft.block.BlockState state = meta >= 0 && meta < states.size() ? states.get(meta) : block.getDefaultState();

        return mchorse.mappet.api.scripts.code.blocks.ScriptBlockState.create(state);
    }

    @Override
    public IScriptBlockState createBlockState(String blockId)
    {
        return mchorse.mappet.api.scripts.code.blocks.ScriptBlockState.parse(blockId);
    }

    public int getKeyCode(String name)
    {
        return ClientScriptInput.getKeyCode(name);
    }

    public String getKeyName(int keyCode)
    {
        return ClientScriptInput.getKeyName(keyCode);
    }

    @Override
    public IScriptTriggerFactory getTriggerFactory()
    {
        throw unavailable("getTriggerFactory");
    }

    @Override
    public IScriptConditionFactory getConditionFactory()
    {
        throw unavailable("getConditionFactory");
    }

    @Override
    public IScriptWorld getMappetWorld(World world)
    {
        throw unavailable("getMappetWorld");
    }

    @Override
    public IScriptServer getMappetServer(MinecraftServer server)
    {
        throw unavailable("getMappetServer");
    }

    @Override
    public IScriptTileEntity getMappetTileEntity(BlockEntity tileEntity)
    {
        throw unavailable("getMappetTileEntity");
    }

    @Override
    public IScriptInventory getMappetInventory(Inventory inventory)
    {
        throw unavailable("getMappetInventory");
    }

    @Override
    public IScriptEntity getMappetEntity(Entity minecraftEntity)
    {
        throw unavailable("getMappetEntity");
    }

    public IMappetUIBuilder createUI(IScriptEvent event, String function)
    {
        return new MappetUIBuilder(new UI(), event.getScript(), function == null ? "" : function);
    }

    /** IDs of all registered client icons, sorted alphabetically. */
    public List<String> getIcons()
    {
        if (IconRegistry.icons == null)
        {
            return new ArrayList<String>();
        }

        List<String> icons = new ArrayList<String>(IconRegistry.icons.keySet());

        Collections.sort(icons);

        return icons;
    }
}
