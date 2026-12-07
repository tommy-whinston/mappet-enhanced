package mchorse.mappet.api.scripts.user.triggers.blocks;

public interface IScriptItemTriggerBlock extends IScriptTriggerBlock
{
    String getTarget();

    void setTarget(String target);

    String getMode();

    void setMode(String mode);
}
