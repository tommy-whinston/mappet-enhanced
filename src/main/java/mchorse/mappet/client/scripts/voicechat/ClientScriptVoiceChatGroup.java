package mchorse.mappet.client.scripts.voicechat;

import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChatGroup;
import mchorse.mappet.compat.voicechat.VoicechatGroupData;

public class ClientScriptVoiceChatGroup implements IScriptClientVoiceChatGroup
{
    private final VoicechatGroupData data;

    public ClientScriptVoiceChatGroup(VoicechatGroupData data)
    {
        this.data = data;
    }

    @Override
    public String getId()
    {
        return this.data.getIdString();
    }

    @Override
    public String getName()
    {
        return this.data.name() == null ? "" : this.data.name();
    }

    @Override
    public String getType()
    {
        return this.data.type() == null ? "normal" : this.data.type();
    }

    @Override
    public boolean hasPassword()
    {
        return this.data.hasPassword();
    }

    @Override
    public boolean isPersistent()
    {
        return this.data.persistent();
    }

    @Override
    public boolean isHidden()
    {
        return this.data.hidden();
    }
}
