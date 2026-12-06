package mchorse.mappet.network.client.content;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.content.PacketClientScope;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerInfo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientScope extends ClientMessageHandler<PacketClientScope>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientScope message)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        String world = message.world == null || message.world.isEmpty() ? "unknown" : message.world;

        if (client.getServer() != null)
        {
            ClientScriptManager.get().useStatesScope("singleplayer_" + world);

            return;
        }

        ServerInfo info = client.getCurrentServerEntry();
        String address = info != null && info.address != null ? info.address : "unknown";
        String plain = "server_" + address + "_" + world;
        String hashed = "server_" + hash(address + "|" + world);

        ClientScriptManager.get().useStatesScope(hashed, plain);
    }

    private static String hash(String value)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < 12; i++)
            {
                builder.append(String.format("%02x", bytes[i]));
            }

            return builder.toString();
        }
        catch (Exception e)
        {
            return Integer.toHexString(value.hashCode());
        }
    }
}
