package mchorse.mappet.api.scripts.user.triggers.blocks;

public interface IScriptStateTriggerBlock extends IScriptStringTriggerBlock
{
    String getTarget();

    void setTarget(String target);

    /** Get entity selector used in "selector" target mode. */
    String getSelector();

    /** Set entity selector used in "selector" target mode. */
    void setSelector(String selector);

    Object getValue();

    void setValue(Object value);

    String getMode();

    void setMode(String mode);
}
