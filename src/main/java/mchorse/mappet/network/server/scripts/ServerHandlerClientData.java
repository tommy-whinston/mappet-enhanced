package mchorse.mappet.network.server.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.common.scripts.PacketClientData;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientData extends ServerMessageHandler<PacketClientData>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientData message)
    {
        if (Mappet.settings == null)
        {
            return;
        }

        Trigger trigger = Mappet.settings.clientData;

        if (trigger == null || trigger.isEmpty())
        {
            return;
        }

        DataContext context = new DataContext(player);

        if (message.data != null)
        {
            context.parse(message.data);
            context.getValues().put("data", new ScriptNBTCompound(message.data));
        }

        trigger.trigger(context);
    }
}
