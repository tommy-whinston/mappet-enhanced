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
import java.util.function.Predicate;

/**
 * Label list with non-clickable category rows. Used to group global triggers
 * into folder-like sections without adding a separate tree widget.
 */
public class GuiCategoryLabelListElement extends GuiHoverLabelListElement<String>
{
    private static final String PREFIX = "\u0000mappet_category:";
    private static final String NOTE_PREFIX = "\u0000mappet_note:";

    private Consumer<String> categoryClick;
    private Predicate<String> expanded = (id) -> false;

    public GuiCategoryLabelListElement(MinecraftClient mc, Consumer<List<Label<String>>> callback)
    {
        super(mc, callback);
    }

    public void addCategory(String labelKey, String id)
    {
        this.addCategory(IKey.lang(labelKey), id);
    }

    public void addCategory(IKey title, String id)
    {
        this.add(title, PREFIX + id);
    }

    public void setCategoryClick(Consumer<String> categoryClick)
    {
        this.categoryClick = categoryClick;
    }

    public void setExpanded(Predicate<String> expanded)
    {
        this.expanded = expanded;
    }

    public void updateCategory(IKey title, String id)
    {
        for (Label<String> label : this.getList())
        {
            if (this.isCategory(label.value) && this.getCategoryId(label.value).equals(id))
            {
                label.title = title;

                return;
            }
        }
    }

    private String getCategoryId(String value)
    {
        return value.substring(PREFIX.length());
    }

    public void addNote(String labelKey, String id)
    {
        this.add(IKey.lang(labelKey), NOTE_PREFIX + id);
    }

    public boolean isCategory(String value)
    {
        return value != null && value.startsWith(PREFIX);
    }

    public boolean isNote(String value)
    {
        return value != null && value.startsWith(NOTE_PREFIX);
    }

    @Override
    protected void drawElementPart(Label<String> element, int i, int x, int y, boolean hover, boolean selected)
    {
        int textY = y + (this.scroll.scrollItemSize - this.font.fontHeight) / 2;

        if (this.isCategory(element.value))
        {
            String id = this.getCategoryId(element.value);
            boolean open = this.expanded.test(id);

            LegacyGlStateManager.color(1, 1, 1, 1);
            Icons.FOLDER.render(x, y);
            GuiDraw.drawStringWithShadow(this.font, (open ? "▾ " : "▸ ") + element.title.get(), x + 18, textY, 0xFFFFC94D);

            return;
        }

        if (this.isNote(element.value))
        {
            GuiDraw.drawStringWithShadow(this.font, element.title.get(), x + 18, textY, 0xFF888888);

            return;
        }

        /* Indent event rows so they read as children of the folder above. */
        if (hover)
        {
            GuiHoverEffects.drawRow(x, y, this.scroll.w - 4, this.scroll.scrollItemSize);
        }

        GuiDraw.drawStringWithShadow(this.font, element.title.get(), x + 18, textY, hover ? 0xFFFFA0 : 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.scroll.isInside(context))
        {
            int index = this.scroll.getIndex(context.mouseX, context.mouseY);

            if (index >= 0 && index < this.list.size())
            {
                String value = this.list.get(index).value;

                if (this.isCategory(value))
                {
                    if (this.categoryClick != null)
                    {
                        this.categoryClick.accept(this.getCategoryId(value));
                    }

                    return true;
                }

                if (this.isNote(value))
                {
                    return true;
                }
            }
        }

        return super.mouseClicked(context);
    }
}
