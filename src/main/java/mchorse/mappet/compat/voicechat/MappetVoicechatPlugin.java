package mchorse.mappet.compat.voicechat;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import mchorse.mappet.Mappet;
import mchorse.mappet.client.compat.voicechat.VoicechatClientEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Optional Simple Voice Chat bridge.
 *
 * <p>Simple Voice Chat loads this class through its Fabric {@code voicechat}
 * entrypoint only when the mod is installed, so none of the SVC API types are
 * touched when the mod is absent.</p>
 */
public class MappetVoicechatPlugin implements VoicechatPlugin
{
    private static volatile VoicechatServerApi serverApi;

    public static VoicechatServerApi getServerApi()
    {
        return serverApi;
    }

    @Override
    public String getPluginId()
    {
        return Mappet.MOD_ID;
    }

    @Override
    public void initialize(VoicechatApi api)
    {
        if (api instanceof VoicechatServerApi server)
        {
            serverApi = server;
        }

        Mappet.LOGGER.info("Simple Voice Chat integration enabled");
    }

    @Override
    public void registerEvents(EventRegistration registration)
    {
        VoicechatServerEvents.register(registration);

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            VoicechatClientEvents.register(registration);
        }
    }
}
