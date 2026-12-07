package mchorse.mappet.api.scripts.user.triggers.blocks;

public interface IScriptStateTriggerBlock extends IScriptStringTriggerBlock
{
    String getTarget();

    void setTarget(String target);

    Object getValue();

    void setValue(Object value);

    String getMode();

    void setMode(String mode);
}
