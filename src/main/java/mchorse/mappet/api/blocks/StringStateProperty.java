package mchorse.mappet.api.blocks;

import com.google.common.collect.ImmutableSet;
import net.minecraft.state.property.Property;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** A block state property with arbitrary string values (used for enum states). */
public class StringStateProperty extends Property<String>
{
    private final ImmutableSet<String> values;
    private final Map<String, String> byName = new LinkedHashMap<String, String>();

    public StringStateProperty(String name, Collection<String> allowedValues)
    {
        super(name, String.class);

        ImmutableSet.Builder<String> builder = ImmutableSet.builder();

        for (String value : allowedValues)
        {
            if (value != null && !value.isEmpty() && !this.byName.containsKey(value))
            {
                this.byName.put(value, value);
                builder.add(value);
            }
        }

        this.values = builder.build();
    }

    @Override
    public Collection<String> getValues()
    {
        return this.values;
    }

    @Override
    public String name(String value)
    {
        return value;
    }

    @Override
    public Optional<String> parse(String value)
    {
        return Optional.ofNullable(this.byName.get(value));
    }
}
