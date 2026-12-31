package mchorse.mappet.api.scripts.code.entities;

import mchorse.mappet.api.scripts.user.entities.IScriptAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier;

public class ScriptAttributeModifier implements IScriptAttributeModifier
{
    private final EntityAttributeModifier modifier;

    public ScriptAttributeModifier(EntityAttributeModifier modifier)
    {
        this.modifier = modifier;
    }

    @Override
    public String getUuid()
    {
        return this.modifier.getId().toString();
    }

    @Override
    public String getName()
    {
        return this.modifier.getName();
    }

    @Override
    public double getValue()
    {
        return this.modifier.getValue();
    }

    @Override
    public String getOperation()
    {
        switch (this.modifier.getOperation())
        {
            case ADDITION:
                return "add";
            case MULTIPLY_BASE:
                return "multiply_base";
            case MULTIPLY_TOTAL:
                return "multiply_total";
            default:
                return this.modifier.getOperation().name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
