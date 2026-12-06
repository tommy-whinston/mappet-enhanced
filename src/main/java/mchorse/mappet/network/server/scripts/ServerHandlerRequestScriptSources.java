package mchorse.mappet.network.server.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.Script;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketRequestScriptSources;
import mchorse.mappet.network.common.scripts.PacketScriptSources;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerRequestScriptSources extends ServerMessageHandler<PacketRequestScriptSources>
{
    @Override
    public void run(ServerPlayerEntity player, PacketRequestScriptSources message)
    {
        if (Mappet.scripts == null)
        {
            return;
        }

        NbtCompound root = new NbtCompound();
        NbtList list = new NbtList();

        for (Script script : Mappet.scripts.getDefinitions())
        {
            NbtCompound entry = new NbtCompound();

            entry.putString("Id", script.getId());
            entry.putString("Code", script.code);
            list.add(entry);
        }

        root.put("Scripts", list);
        Dispatcher.sendTo(new PacketScriptSources(root), player);
    }
}
