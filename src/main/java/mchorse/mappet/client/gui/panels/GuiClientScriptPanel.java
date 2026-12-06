package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side scripts panel.
 *
 * <p>For now it intentionally reuses the same content type and storage as the
 * server scripts panel. The panel exists as a separate dashboard tab so the
 * client-specific manager/API can be wired in later without redoing the UI.</p>
 */
public class GuiClientScriptPanel extends GuiScriptPanel
{
    public GuiClientScriptPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.CLIENT_SCRIPTS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.client_scripts";
    }

    @Override
    protected void runScript(GuiIconElement element)
    {
        if (this.data == null)
        {
            return;
        }

        this.save();
        this.save = false;

        ClientScriptManager.get().execute(this.data.getId(), "main", this.data.code);
        ClientScriptManager.get().flushStates();
    }
}
