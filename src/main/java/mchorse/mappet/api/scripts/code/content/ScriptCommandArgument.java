package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.misc.commands.CustomCommandArgument;
import mchorse.mappet.api.scripts.user.content.IScriptCommandArgument;

import java.util.ArrayList;
import java.util.List;

/**
 * Script wrapper around a custom command argument.
 */
public class ScriptCommandArgument implements IScriptCommandArgument
{
    private final CustomCommandArgument argument;

    public ScriptCommandArgument(CustomCommandArgument argument)
    {
        this.argument = argument;
    }

    public CustomCommandArgument getArgument()
    {
        return this.argument;
    }

    @Override
    public String getName()
    {
        return this.argument.name == null ? "" : this.argument.name;
    }

    @Override
    public void setName(String name)
    {
        this.argument.name = name == null ? "" : name;
    }

    @Override
    public String getType()
    {
        return CustomCommandArgument.normalizeType(this.argument.type);
    }

    @Override
    public void setType(String type)
    {
        this.argument.type = CustomCommandArgument.normalizeType(type);
    }

    @Override
    public boolean isOptional()
    {
        return this.argument.optional;
    }

    @Override
    public void setOptional(boolean optional)
    {
        this.argument.optional = optional;
    }

    @Override
    public List<String> getChoices()
    {
        return this.argument.getChoicesList();
    }

    @Override
    public void setChoices(List<String> choices)
    {
        if (choices == null || choices.isEmpty())
        {
            this.argument.choices = "";
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (String choice : choices)
        {
            if (choice == null)
            {
                continue;
            }

            String value = choice.trim();

            if (value.isEmpty())
            {
                continue;
            }

            if (builder.length() > 0)
            {
                builder.append(',');
            }

            builder.append(value);
        }

        this.argument.choices = builder.toString();
    }

    @Override
    public String getDefaultValue()
    {
        return this.argument.defaultValue == null ? "" : this.argument.defaultValue;
    }

    @Override
    public void setDefaultValue(String defaultValue)
    {
        this.argument.defaultValue = defaultValue == null ? "" : defaultValue;
    }
}
