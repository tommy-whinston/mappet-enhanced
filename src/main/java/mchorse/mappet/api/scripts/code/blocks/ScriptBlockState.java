package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ScriptBlockState implements IScriptBlockState
{
    private static final Map<BlockState, ScriptBlockState> CACHE = new IdentityHashMap<BlockState, ScriptBlockState>();

    public static ScriptBlockState AIR = new ScriptBlockState(Blocks.AIR.getDefaultState());
    public static BlockPos.Mutable BLOCK_POS = new BlockPos.Mutable();

    private final BlockState state;
    private final int meta;
    private final String blockId;

    public static IScriptBlockState create(BlockState state)
    {
        if (state == null || state == Blocks.AIR.getDefaultState())
        {
            return AIR;
        }

        ScriptBlockState cached = CACHE.get(state);

        if (cached == null)
        {
            cached = new ScriptBlockState(state);
            CACHE.put(state, cached);
        }

        return cached;
    }

    private ScriptBlockState(BlockState state)
    {
        this.state = state;
        this.meta = state.getBlock().getStateManager().getStates().indexOf(state);

        Identifier id = Registries.BLOCK.getId(state.getBlock());

        this.blockId = id == null ? "" : id.toString();
    }

    @Override
    public BlockState getMinecraftBlockState()
    {
        return this.state;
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

    private String getFacingProperty()
    {
        if (this.state == null)
        {
            return null;
        }

        for (String name : new String[] {"facing", "horizontal_facing"})
        {
            Property<?> property = this.state.getBlock().getStateManager().getProperty(name);

            if (property != null && this.state.contains(property))
            {
                return name;
            }
        }

        return null;
    }

    @Override
    public String getFacing()
    {
        String property = this.getFacingProperty();

        return property == null ? null : this.getState(property);
    }

    @Override
    public IScriptBlockState setFacing(String facing)
    {
        if (facing == null)
        {
            return this;
        }

        String property = this.getFacingProperty();

        if (property == null)
        {
            return this;
        }

        if (this.getState(property) != null && facing.equalsIgnoreCase(this.getState(property)))
        {
            return this;
        }

        return this.withState(property, facing);
    }

    @Override
    public String getState(String property)
    {
        if (this.state == null || property == null)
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

        if (this.state != null)
        {
            for (Map.Entry<Property<?>, Comparable<?>> entry : this.state.getEntries().entrySet())
            {
                result.put(entry.getKey().getName(), propertyName(entry.getKey(), entry.getValue()));
            }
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
        if (!(state instanceof ScriptBlockState other) || this.state == null || other.state == null)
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
    private static String propertyName(Property property, Comparable value)
    {
        return property.name(value);
    }

    /**
     * Parses a block state definition like {@code minecraft:oak_stairs[facing=east,half=top]}
     * or {@code mappet:custom/demo_lamp[lit=true,color=green,level=3]}.
     */
    public static IScriptBlockState parse(String definition)
    {
        if (definition == null)
        {
            return AIR;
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
            return AIR;
        }

        Block block = Registries.BLOCK.get(location);

        if (block == null)
        {
            return AIR;
        }

        BlockState state = block.getDefaultState();
        IScriptBlockState result = ScriptBlockState.create(state);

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
    public IScriptBlockState withState(String property, String value)
    {
        if (this.state == null || property == null || value == null)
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

        return ScriptBlockState.create(withProperty(this.state, prop, parsed.get()));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState withProperty(BlockState state, Property property, Object value)
    {
        return state.with(property, (Comparable) value);
    }

    @Override
    public String getBlockId()
    {
        return this.blockId;
    }

    @Override
    public boolean isSame(IScriptBlockState state)
    {
        if (!(state instanceof ScriptBlockState otherState))
        {
            return false;
        }

        return this.state == otherState.state ||
                (this.state.getBlock() == otherState.state.getBlock() && this.meta == otherState.meta);
    }

    @Override
    public boolean isSameBlock(IScriptBlockState state)
    {
        return state instanceof ScriptBlockState otherState && this.state.getBlock() == otherState.state.getBlock();
    }

    @Override
    public boolean isOpaque()
    {
        return this.state.isOpaque();
    }

    @Override
    public boolean hasCollision(IScriptWorld world, int x, int y, int z)
    {
        return !this.state.getCollisionShape(world.getMinecraftWorld(), BLOCK_POS.set(x, y, z)).isEmpty();
    }

    @Override
    public boolean isAir()
    {
        return this.state.getBlock() == Blocks.AIR;
    }
}