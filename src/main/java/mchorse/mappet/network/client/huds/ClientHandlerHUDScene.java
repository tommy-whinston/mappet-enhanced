package mchorse.mappet.network.client.huds;

import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.utils.ContentFactory;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.network.common.huds.PacketHUDScene;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerHUDScene extends ClientMessageHandler<PacketHUDScene>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketHUDScene message)
    {
        if (message.tag == null)
        {
            if (message.id.isEmpty())
            {
                mchorse.mappet.client.scripts.ClientHudScenes.onServerClear();
                RenderingHandler.stage.scenes.keySet().removeIf(id ->
                    !mchorse.mappet.client.scripts.ClientHudScenes.isLocal(id));
            }
            else if (!mchorse.mappet.client.scripts.ClientHudScenes.onServerRemove(message.id))
            {
                RenderingHandler.stage.scenes.remove(message.id);
            }
        }
        else
        {
            HUDScene scene = (HUDScene) ContentFactory.create(ContentType.HUDS, message.id, message.tag);

            if (!mchorse.mappet.client.scripts.ClientHudScenes.onServerScene(message.id, scene))
            {
                RenderingHandler.stage.scenes.put(message.id, scene);
            }
        }
    }
}
