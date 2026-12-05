package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.list.GuiLabelListElement;
import mchorse.mclib.client.gui.utils.Label;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.function.Consumer;

/**
 * Label list with a hover highlight. Used by dashboard panels where rows are
 * clickable but the default list only changes the text color.
 */
public class GuiHoverLabelListElement<T> extends GuiLabelListElement<T>
{
    public GuiHoverLabelListElement(MinecraftClient mc, Consumer<List<Label<T>>> callback)
    {
        super(mc, callback);
    }

    @Override
    protected void drawElementPart(Label<T> element, int i, int x, int y, boolean hover, boolean selected)
    {
        if (hover)
        {
            GuiHoverEffects.drawRow(x, y, this.scroll.w - 4, this.scroll.scrollItemSize);
        }

        super.drawElementPart(element, i, x, y, hover, selected);
    }
}
