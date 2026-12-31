package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.client.gui.GuiUserInterface;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Opens and closes Mappet UIs entirely on the client. */
public final class ClientUI
{
    private ClientUI() {}

    public static void open(ClientPlayerEntity player, IMappetUIBuilder builder, String defaultScript, String defaultFunction)
    {
        open(player, builder, defaultScript, defaultFunction, true);
    }

    public static boolean open(ClientPlayerEntity player, IMappetUIBuilder builder, String defaultScript, String defaultFunction, boolean defaultData)
    {
        if (!(builder instanceof MappetUIBuilder) || player == null)
        {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            return false;
        }

        MappetUIBuilder mappetBuilder = (MappetUIBuilder) builder;
        UI ui = mappetBuilder.getUI();
        String script = mappetBuilder.getScript() == null || mappetBuilder.getScript().isEmpty() ? defaultScript : mappetBuilder.getScript();
        String function = mappetBuilder.getFunction() == null || mappetBuilder.getFunction().isEmpty() ? defaultFunction : mappetBuilder.getFunction();

        if (function == null || function.isEmpty())
        {
            function = "main";
        }

        ClientUIContext context = new ClientUIContext(ui, player, script == null ? "" : script, function);

        if (defaultData)
        {
            context.populateDefaultData();
        }

        context.clearChanges();

        /* Client scripts can run from the network thread (for example when
         * executed by a server command), so screen changes must happen on
         * the render thread. */
        client.execute(() ->
        {
            if (client.world != null)
            {
                client.setScreen(new GuiUserInterface(client, ui, context, true));
            }
        });

        return true;
    }

    public static void close()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen instanceof GuiUserInterface screen && screen.isLocal())
        {
            client.execute(() -> client.setScreen(null));
        }
    }

    public static UIContext getUIContext()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen instanceof GuiUserInterface screen && screen.isLocal())
        {
            return screen.getContext();
        }

        return null;
    }
}
