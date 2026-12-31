package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.client.gui.GuiUserInterface;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

/**
 * Client-local UI context. It mirrors the server UI lifecycle but executes
 * UI callbacks through {@link ClientScriptManager} instead of sending packets.
 */
public class ClientUIContext extends UIContext
{
    private boolean executing;

    public ClientUIContext(UI ui, ClientPlayerEntity player, String script, String function)
    {
        super(ui, player, script, function);
    }

    @Override
    public void sendKey(String action)
    {
        this.hotkey = action;
        this.sendToServer();
    }

    @Override
    public void sendContext(String action)
    {
        this.context = action;
        this.sendToServer();
    }

    @Override
    public void sendToServer()
    {
        this.dirty = null;
        this.handleScript(this.player);
        this.applyChanges();
        this.clearChanges();
        this.hotkey = "";
        this.context = "";
    }

    @Override
    public void sendToPlayer()
    {
        this.applyChanges();
    }

    @Override
    protected boolean handleScript(PlayerEntity player)
    {
        if (this.executing || this.script.isEmpty() || this.function.isEmpty())
        {
            return false;
        }

        this.executing = true;

        try
        {
            ClientScriptManager.get().execute(this.script, this.function, this);

            return true;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Client UI script '{}' failed in {}: {}", this.script, this.function, e.getMessage());
            Mappet.logClientError("Client UI script '" + this.script + "' failed in " + this.function + ": " + e.getMessage());

            return false;
        }
        finally
        {
            this.executing = false;
        }
    }

    private void applyChanges()
    {
        NbtCompound changes = this.compileChanges();

        if (changes.getKeys().isEmpty())
        {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen instanceof GuiUserInterface screen && screen.isLocal() && screen.getContext() == this)
        {
            screen.handleUIChanges(changes);
        }
    }

    @Override
    public void close()
    {
        if (this.closed)
        {
            return;
        }

        this.closed = true;
        this.last = "";
        this.handleScript(this.player);

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen instanceof GuiUserInterface screen && screen.isLocal() && screen.getContext() == this)
        {
            client.execute(() ->
            {
                if (client.currentScreen == screen)
                {
                    client.setScreen(null);
                }
            });
        }
    }
}
