package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockSync;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.RuntimeCustomBlocks;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.content.IScriptCustomBlock;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Script implementation for custom block definitions.
 */
public class ScriptCustomBlock implements IScriptCustomBlock
{
    public static final List<String> TRIGGER_TYPES = Collections.unmodifiableList(Arrays.asList(
        "place", "break", "interact", "click", "edit", "tick_update", "random_tick", "neighbor_changed",
        "explosion", "entity_collision", "entity_walk", "projectile_hit", "placed_by_entity",
        "redstone_on", "redstone_off", "bonemeal"
    ));

    private CustomBlockData data;

    public ScriptCustomBlock(CustomBlockData data)
    {
        this.data = data;
    }

    public CustomBlockData getData()
    {
        return this.data;
    }

    public static Trigger getTrigger(CustomBlockData data, String type)
    {
        if (data == null || type == null)
        {
            return null;
        }

        return switch (type.trim().toLowerCase(Locale.ROOT))
        {
            case "place" -> data.triggerPlace;
            case "break" -> data.triggerBreak;
            case "interact" -> data.triggerInteract;
            case "click" -> data.triggerClick;
            case "edit" -> data.triggerEdit;
            case "tick_update" -> data.triggerTickUpdate;
            case "random_tick" -> data.triggerRandomTick;
            case "neighbor_changed" -> data.triggerNeighborChanged;
            case "explosion" -> data.triggerExplosion;
            case "entity_collision" -> data.triggerEntityCollision;
            case "entity_walk" -> data.triggerEntityWalk;
            case "projectile_hit" -> data.triggerProjectileHit;
            case "placed_by_entity" -> data.triggerPlacedByEntity;
            case "redstone_on" -> data.triggerRedstoneOn;
            case "redstone_off" -> data.triggerRedstoneOff;
            case "bonemeal" -> data.triggerBonemeal;
            default -> null;
        };
    }

    @Override
    public String getId()
    {
        return this.data.getId();
    }

    @Override
    public String getRegistryId()
    {
        return this.data.registryId == null ? "" : this.data.registryId;
    }

    @Override
    public String getBlockId()
    {
        if (this.data.registryId == null || this.data.registryId.isEmpty())
        {
            return "";
        }

        return CustomContentHelper.registryIdentifier(this.data.registryId).toString();
    }

    @Override
    public String getItemId()
    {
        if (Mappet.customBlocks != null)
        {
            net.minecraft.item.Item item = Mappet.customBlocks.getItemInstance(this.data.registryId);

            if (item != null)
            {
                Identifier id = Registries.ITEM.getId(item);

                if (id != null)
                {
                    return id.toString();
                }
            }
        }

        return this.getBlockId();
    }

    @Override
    public String getName()
    {
        return this.data.name == null ? "" : this.data.name;
    }

    @Override
    public String getForm()
    {
        return this.data.form == null || this.data.form.isEmpty() ? "full" : this.data.form;
    }

    @Override
    public List<String> getStateProperties()
    {
        Set<String> names = new LinkedHashSet<String>();

        for (StatePropertyData property : this.data.states)
        {
            if (property != null)
            {
                property.normalize();
                names.add(property.name);
            }
        }

        net.minecraft.block.Block block = this.getBlockInstance(false);

        if (block != null)
        {
            for (Property<?> property : block.getStateManager().getProperties())
            {
                names.add(property.getName());
            }
        }

        return new ArrayList<String>(names);
    }

    private net.minecraft.block.Block getBlockInstance(boolean create)
    {
        if (Mappet.customBlocks == null || this.data.registryId == null || this.data.registryId.isEmpty())
        {
            return null;
        }

        net.minecraft.block.Block block = Mappet.customBlocks.getBlockInstance(this.data.registryId);

        if (block == null)
        {
            block = Registries.BLOCK.getOrEmpty(CustomContentHelper.registryIdentifier(this.data.registryId)).orElse(null);
        }

        if (block == null && create)
        {
            block = RuntimeCustomBlocks.ensureRegistered(this.data);
        }

        return block;
    }

    @Override
    public IScriptBlockState getDefaultState()
    {
        net.minecraft.block.Block block = this.getBlockInstance(true);

        return block == null ? ScriptBlockState.AIR : ScriptBlockState.create(block.getDefaultState());
    }

    @Override
    public IScriptBlockState createState(Map<String, Object> states)
    {
        net.minecraft.block.Block block = this.getBlockInstance(true);

        if (block == null)
        {
            return ScriptBlockState.AIR;
        }

        BlockState state = block.getDefaultState();

        if (states != null)
        {
            for (Map.Entry<String, Object> entry : states.entrySet())
            {
                state = this.applyState(state, entry.getKey(), entry.getValue());
            }
        }

        return ScriptBlockState.create(state);
    }

    @Override
    public IScriptBlockState createState(String properties)
    {
        net.minecraft.block.Block block = this.getBlockInstance(true);

        if (block == null)
        {
            return ScriptBlockState.AIR;
        }

        BlockState state = block.getDefaultState();

        if (properties != null && !properties.trim().isEmpty())
        {
            String raw = properties.trim();

            if (raw.startsWith("[") && raw.endsWith("]"))
            {
                raw = raw.substring(1, raw.length() - 1);
            }

            for (String part : raw.split(","))
            {
                int equals = part.indexOf('=');

                if (equals > 0)
                {
                    state = this.applyState(state, part.substring(0, equals).trim(), part.substring(equals + 1).trim());
                }
            }
        }

        return ScriptBlockState.create(state);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private BlockState applyState(BlockState state, String key, Object value)
    {
        if (key == null || value == null)
        {
            return state;
        }

        Property property = state.getBlock().getStateManager().getProperty(key.trim());

        if (property == null)
        {
            return state;
        }

        String raw = value instanceof Boolean bool ? (bool ? "true" : "false")
            : value instanceof Number number
                ? (number.doubleValue() == Math.rint(number.doubleValue())
                    ? String.valueOf((long) number.doubleValue()) : String.valueOf(number))
                : String.valueOf(value).trim();

        Optional<?> parsed = property.parse(raw);

        if (parsed.isEmpty() && !raw.equals(raw.toLowerCase(Locale.ROOT)))
        {
            parsed = property.parse(raw.toLowerCase(Locale.ROOT));
        }

        if (parsed.isPresent())
        {
            state = state.with(property, (Comparable) parsed.get());
        }

        return state;
    }

    @Override
    public boolean isRegistered()
    {
        return Mappet.customBlocks != null && Mappet.customBlocks.isRegistered(this.data.registryId);
    }

    @Override
    public List<String> getTriggerTypes()
    {
        return new ArrayList<String>(TRIGGER_TYPES);
    }

    @Override
    public IScriptTrigger getTrigger(String type)
    {
        Trigger trigger = getTrigger(this.data, type);

        return trigger == null ? null : new ScriptTrigger(trigger);
    }

    @Override
    public List<String> getTags()
    {
        return new ArrayList<String>(this.data.blockTags);
    }

    @Override
    public void setTags(List<String> tags)
    {
        this.data.blockTags.clear();

        if (tags != null)
        {
            for (String tag : tags)
            {
                this.addTag(tag);
            }
        }
    }

    @Override
    public void addTag(String tag)
    {
        if (tag == null)
        {
            return;
        }

        String value = tag.trim();

        if (!value.isEmpty() && !this.data.blockTags.contains(value))
        {
            this.data.blockTags.add(value);
        }
    }

    @Override
    public boolean save()
    {
        if (Mappet.customBlocks == null || this.data.getId() == null)
        {
            return false;
        }

        boolean result = Mappet.customBlocks.save(this.data.getId(), this.data.serializeNBT());

        if (result)
        {
            CustomBlockData updated = Mappet.customBlocks.getDefinition(this.data.getId());

            if (updated != null)
            {
                this.data = updated;
            }

            RuntimeCustomBlocks.ensureRegistered(this.data);
            CustomBlockSync.broadcast();
        }

        return result;
    }

    @Override
    public boolean delete()
    {
        if (Mappet.customBlocks == null || this.data.getId() == null)
        {
            return false;
        }

        boolean result = Mappet.customBlocks.delete(this.data.getId());

        if (result)
        {
            CustomBlockSync.broadcast();
        }

        return result;
    }
}
