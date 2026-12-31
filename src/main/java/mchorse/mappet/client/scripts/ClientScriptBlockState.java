package mchorse.mappet.client.scripts;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.scripts.client.user.IScriptBlockState;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ClientScriptBlockState implements IScriptBlockState
{
    private final BlockState state;
    private final int meta;

    public ClientScriptBlockState(BlockState state)
    {
        this.state = state;
        this.meta = state.getBlock().getStateManager().getStates().indexOf(state);
    }

    /**
     * Parses a block state definition like {@code minecraft:oak_stairs[facing=east,half=top]}
     * or {@code mappet:custom/demo_lamp[lit=true,color=green,level=3]}.
     */
    public static IScriptBlockState parse(String definition)
    {
        if (definition == null)
        {
            return null;
        }

        String value = definition.trim();
        String properties = "";
        int bracket = value.indexOf('[');

        if (bracket >= 0 && value.endsWith("]"))
        {
            properties = value.substring(bracket + 1, value.length() - 1);
            value = value.substring(0, bracket).trim();
        }

        Identifier location = Identifier.tryParse(value);

        if (location == null)
        {
            return null;
        }

        Block block = Registries.BLOCK.get(location);

        if (block == null)
        {
            return null;
        }

        IScriptBlockState result = new ClientScriptBlockState(block.getDefaultState());

        if (!properties.isEmpty())
        {
            for (String part : properties.split(","))
            {
                int equals = part.indexOf('=');

                if (equals > 0)
                {
                    result = result.withState(part.substring(0, equals).trim(),
                        part.substring(equals + 1).trim());
                }
            }
        }

        return result;
    }

    @Override
    public BlockState getMinecraftBlockState()
    {
        return this.state;
    }

    @Override
    public String getBlockId()
    {
        return Registries.BLOCK.getId(this.state.getBlock()).toString();
    }

    @Override
    public int getMeta()
    {
        return this.meta;
    }

    @Override
    public String getCustomId()
    {
        if (this.state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            return data == null ? null : data.getId();
        }

        return null;
    }

    @Override
    public String getForm()
    {
        if (this.state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            return data == null || data.form == null || data.form.isEmpty() ? "full" : data.form;
        }

        return FacadeForm.of(this.state).asString();
    }

    @Override
    public IScriptBlockState withState(String property, String value)
    {
        if (property == null || value == null)
        {
            return this;
        }

        Property<?> prop = this.state.getBlock().getStateManager().getProperty(property);

        if (prop == null || !this.state.contains(prop))
        {
            return this;
        }

        Optional<?> parsed = prop.parse(value.trim());

        if (parsed.isEmpty())
        {
            return this;
        }

        return new ClientScriptBlockState(withProperty(this.state, prop, parsed.get()));
    }

    @Override
    public IScriptBlockState withStates(Map<String, Object> states)
    {
        IScriptBlockState result = this;

        if (states != null)
        {
            for (Map.Entry<String, Object> entry : states.entrySet())
            {
                if (entry.getKey() != null && entry.getValue() != null)
                {
                    result = result.withState(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }

        return result;
    }

    @Override
    public String getFacing()
    {
        return this.getState("facing");
    }

    @Override
    public IScriptBlockState setFacing(String facing)
    {
        return facing == null ? this : this.withState("facing", facing);
    }

    @Override
    public String getState(String property)
    {
        if (property == null)
        {
            return null;
        }

        Property<?> prop = this.state.getBlock().getStateManager().getProperty(property);

        if (prop == null || !this.state.contains(prop))
        {
            return null;
        }

        return propertyName(prop, this.state.get(prop));
    }

    @Override
    public Map<String, String> getStates()
    {
        Map<String, String> result = new LinkedHashMap<String, String>();

        for (Map.Entry<Property<?>, Comparable<?>> entry : this.state.getEntries().entrySet())
        {
            result.put(entry.getKey().getName(), propertyName(entry.getKey(), entry.getValue()));
        }

        return result;
    }

    @Override
    public boolean hasState(String property, String value)
    {
        if (property == null || value == null)
        {
            return false;
        }

        String current = this.getState(property);

        return current != null && current.equals(value.trim());
    }

    @Override
    public boolean isSameState(IScriptBlockState state, String... properties)
    {
        if (!(state instanceof ClientScriptBlockState other))
        {
            return false;
        }

        if (this.state.getBlock() != other.state.getBlock())
        {
            return false;
        }

        if (properties == null || properties.length == 0)
        {
            return this.state.equals(other.state);
        }

        for (String property : properties)
        {
            if (property == null)
            {
                continue;
            }

            String mine = this.getState(property);
            String theirs = other.getState(property);

            if (mine == null || !mine.equals(theirs))
            {
                return false;
            }
        }

        return true;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState withProperty(BlockState state, Property property, Object value)
    {
        return state.with(property, (Comparable) value);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static String propertyName(Property property, Comparable value)
    {
        return property.name(value);
    }

    @Override
    public boolean isSame(IScriptBlockState state)
    {
        return state != null
                && this.state.getBlock() == state.getMinecraftBlockState().getBlock()
                && this.meta == state.getMeta();
    }

    @Override
    public boolean isSameBlock(IScriptBlockState state)
    {
        return state != null && this.state.getBlock() == state.getMinecraftBlockState().getBlock();
    }

    @Override
    public boolean isOpaque()
    {
        return this.state.isOpaque();
    }

    @Override
    public boolean hasCollision(IScriptWorld world, int x, int y, int z)
    {
        return world != null
                && !this.state.getCollisionShape(world.getMinecraftWorld(), new BlockPos(x, y, z)).isEmpty();
    }

    @Override
    public boolean isAir()
    {
        return this.state.isAir();
    }
}
