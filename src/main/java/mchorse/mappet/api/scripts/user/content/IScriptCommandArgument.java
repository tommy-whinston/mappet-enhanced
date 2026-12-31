package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around one argument of a custom chat command.
 */
public interface IScriptCommandArgument
{
    String getName();

    void setName(String name);

    String getType();

    void setType(String type);

    boolean isOptional();

    void setOptional(boolean optional);

    List<String> getChoices();

    void setChoices(List<String> choices);

    String getDefaultValue();

    void setDefaultValue(String defaultValue);
}
