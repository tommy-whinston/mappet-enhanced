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

import java.nio.charset.StandardCharsets;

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
            /* NBT strings are limited to 65535 bytes by their 16-bit length
             * prefix, so large scripts must travel as a byte array. */
            entry.putByteArray("Code", script.code.getBytes(StandardCharsets.UTF_8));
            list.add(entry);
        }

        root.put("Scripts", list);
        Dispatcher.sendTo(new PacketScriptSources(root), player);
    }
}
