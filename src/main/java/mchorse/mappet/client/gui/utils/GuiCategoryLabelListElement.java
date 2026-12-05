package mchorse.mappet.client.gui.utils;

import mchorse.mappet.compat.client.LegacyGlStateManager;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.function.Consumer;

/**
 * Label list with non-clickable category rows. Used to group global triggers
 * into folder-like sections without adding a separate tree widget.
 */
public class GuiCategoryLabelListElement extends GuiHoverLabelListElement<String>
{
    private static final String PREFIX = "\u0000mappet_category:";

    public GuiCategoryLabelListElement(MinecraftClient mc, Consumer<List<Label<String>>> callback)
    {
        super(mc, callback);
    }

    public void addCategory(String labelKey, String id)
    {
        this.add(IKey.lang(labelKey), PREFIX + id);
    }

    public boolean isCategory(String value)
    {
        return value != null && value.startsWith(PREFIX);
    }

    @Override
    protected void drawElementPart(Label<String> element, int i, int x, int y, boolean hover, boolean selected)
    {
        if (this.isCategory(element.value))
        {
            LegacyGlStateManager.color(1, 1, 1, 1);
            Icons.FOLDER.render(x, y);

            int color = 0xFFFFC94D;
            int textY = y + (this.scroll.scrollItemSize - this.font.fontHeight) / 2;

            GuiDraw.drawStringWithShadow(this.font, element.title.get(), x + 18, textY, color);

            return;
        }

        super.drawElementPart(element, i, x, y, hover, selected);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.scroll.isInside(context))
        {
            int index = this.scroll.getIndex(context.mouseX, context.mouseY);

            if (index >= 0 && index < this.list.size() && this.isCategory(this.list.get(index).value))
            {
                return true;
            }
        }

        return super.mouseClicked(context);
    }
}
