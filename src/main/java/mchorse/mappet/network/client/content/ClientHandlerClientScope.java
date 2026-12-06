package mchorse.mappet.network.client.content;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.content.PacketClientScope;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerInfo;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientScope extends ClientMessageHandler<PacketClientScope>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientScope message)
    {
        ClientScriptManager.get().useStatesScope(resolveScope(message.world));
    }

    private static String resolveScope(String world)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (world == null || world.isEmpty())
        {
            world = "unknown";
        }

        if (client.getServer() != null)
        {
            return "singleplayer_" + world;
        }

        ServerInfo info = client.getCurrentServerEntry();
        String address = info != null && info.address != null ? info.address : "unknown";

        return "server_" + address + "_" + world;
    }
}
