package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringSearchListElement;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.function.Consumer;

public class GuiStringFolderSearchListElement extends GuiStringSearchListElement
{
    public GuiStringFolderSearchListElement(MinecraftClient mc, Consumer<List<String>> callback)
    {
        super(mc, callback);
    }

    protected GuiListElement<String> createList(MinecraftClient mc, Consumer<List<String>> callback)
    {
        return new GuiStringFolderList(mc, callback);
    }
}
