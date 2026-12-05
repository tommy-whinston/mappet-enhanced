package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.scripts.PacketClientScriptExec;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientScriptExec extends ClientMessageHandler<PacketClientScriptExec>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientScriptExec message)
    {
        if (message.inline)
        {
            ClientScriptManager.get().executeInlineCommand(message.code);
        }
        else
        {
            ClientScriptManager.get().executeCommand(message.id, message.function, message.data);
        }
    }
}
