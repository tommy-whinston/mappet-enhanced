package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.function.Consumer;

/**
 * Generic list with a hover highlight for dashboard rows that only use the
 * default text renderer.
 */
public class GuiHoverListElement<T> extends GuiListElement<T>
{
    public GuiHoverListElement(MinecraftClient mc, Consumer<List<T>> callback)
    {
        super(mc, callback);
    }

    @Override
    protected void drawElementPart(T element, int i, int x, int y, boolean hover, boolean selected)
    {
        if (hover)
        {
            GuiHoverEffects.drawRow(x, y, this.scroll.w - 4, this.scroll.scrollItemSize);
        }

        super.drawElementPart(element, i, x, y, hover, selected);
    }
}
