package mchorse.mappet.api.scripts.user.triggers.blocks;

public interface IScriptScriptTriggerBlock extends IScriptDataTriggerBlock
{
    String getFunction();

    void setFunction(String function);

    String getInlineCode();

    void setInlineCode(String code);

    boolean isInline();

    void setInline(boolean inline);
}
