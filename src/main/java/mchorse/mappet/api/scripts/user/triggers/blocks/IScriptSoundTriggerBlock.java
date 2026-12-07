package mchorse.mappet.api.scripts.user.triggers.blocks;

public interface IScriptSoundTriggerBlock extends IScriptStringTriggerBlock
{
    String getTarget();

    void setTarget(String target);
}
