package mchorse.mappet.client.gui.huds;

import mchorse.mappet.api.huds.HUDMorph;
import mchorse.mappet.client.gui.utils.GuiHoverListElement;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.function.Consumer;

public class GuiHUDMorphListElement extends GuiHoverListElement<HUDMorph>
{
    public GuiHUDMorphListElement(MinecraftClient mc, Consumer<List<HUDMorph>> callback)
    {
        super(mc, callback);
    }

    @Override
    protected String elementToString(HUDMorph element)
    {
        return element.morph.isEmpty() ? "-" : element.morph.get().getDisplayName();
    }
}
