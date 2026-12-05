package mchorse.mappet.client.gui.triggers.panels;

import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.triggers.GuiTriggerOverlayPanel;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

public class GuiClientScriptTriggerBlockPanel extends GuiScriptTriggerBlockPanel
{
    public GuiClientScriptTriggerBlockPanel(MinecraftClient mc, GuiTriggerOverlayPanel overlay, ClientScriptTriggerBlock block)
    {
        super(mc, overlay, block);
    }

    @Override
    protected IKey getLabel()
    {
        return IKey.lang("mappet.gui.overlays.client_script");
    }

    @Override
    protected ContentType getType()
    {
        return ContentType.CLIENT_SCRIPTS;
    }
}
