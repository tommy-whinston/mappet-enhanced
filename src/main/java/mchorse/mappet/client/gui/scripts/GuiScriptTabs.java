package mchorse.mappet.client.gui.scripts;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/**
 * Simple VS Code-like tab strip for recently visited scripts.
 */
public class GuiScriptTabs extends GuiElement
{
    private static final int TAB_WIDTH = 120;

    private final Consumer<String> callback;
    private final Consumer<String> closeCallback;
    private final List<String> tabs = new ArrayList<String>();

    private String current;
    private int scroll;

    public GuiScriptTabs(MinecraftClient mc, Consumer<String> callback, Consumer<String> closeCallback)
    {
        super(mc);

        this.callback = callback;
        this.closeCallback = closeCallback;
    }

    public void open(String id)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        if (!this.tabs.contains(id))
        {
            this.tabs.add(id);
        }

        this.current = id;
        this.ensureVisible(id);
    }

    public void setCurrent(String id)
    {
        this.current = id;
        this.ensureVisible(id);
    }

    public void retain(Collection<String> names)
    {
        if (names == null || names.isEmpty())
        {
            return;
        }

        boolean changed = this.tabs.retainAll(names);

        if (changed && this.current != null && !this.tabs.contains(this.current))
        {
            this.current = this.tabs.isEmpty() ? null : this.tabs.get(0);
        }

        this.clampScroll();
    }

    public String remove(String id)
    {
        int index = this.tabs.indexOf(id);

        if (index < 0)
        {
            return this.current;
        }

        boolean active = id.equals(this.current);

        this.tabs.remove(index);

        if (active)
        {
            if (this.tabs.isEmpty())
            {
                this.current = null;
            }
            else
            {
                this.current = this.tabs.get(Math.min(index, this.tabs.size() - 1));
            }
        }

        this.clampScroll();

        return this.current;
    }

    private void ensureVisible(String id)
    {
        int index = this.tabs.indexOf(id);

        if (index < 0)
        {
            return;
        }

        if (this.area.w <= 0)
        {
            this.scroll = 0;

            return;
        }

        int left = 0;

        for (int i = 0; i < index; i++)
        {
            left += this.getTabWidth(this.tabs.get(i)) + 1;
        }

        int right = left + this.getTabWidth(id);

        if (left < this.scroll)
        {
            this.scroll = left;
        }
        else if (right > this.scroll + Math.max(1, this.area.w))
        {
            this.scroll = right - this.area.w;
        }

        this.clampScroll();
    }

    private void clampScroll()
    {
        int total = 0;

        for (String tab : this.tabs)
        {
            total += this.getTabWidth(tab) + 1;
        }

        int max = Math.max(0, total - this.area.w);
        this.scroll = Math.max(0, Math.min(this.scroll, max));
    }

    private int getTabWidth(String id)
    {
        return TAB_WIDTH;
    }

    private String getLabel(String id)
    {
        String label = id;
        int slash = label.lastIndexOf('/');

        if (slash >= 0)
        {
            label = label.substring(slash + 1);
        }

        if (label.endsWith(".js"))
        {
            label = label.substring(0, label.length() - 3);
        }

        String extension = ".js";
        int max = TAB_WIDTH - 26;

        if (this.font.getWidth(label + extension) <= max)
        {
            return label + extension;
        }

        int available = max - this.font.getWidth("..." + extension);

        label = this.font.trimToWidth(label, Math.max(1, available));

        return label + "..." + extension;
    }

    @Override
    public void draw(GuiContext context)
    {
        this.clampScroll();

        GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.ey(), 0xFF17191D);
        GuiDraw.drawRect(this.area.x, this.area.ey() - 1, this.area.ex(), this.area.ey(), 0xFF2A2E35);

        GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);

        int x = this.area.x - this.scroll;
        int mouseX = context.mouseX;
        int mouseY = context.mouseY;

        for (String tab : this.tabs)
        {
            int width = this.getTabWidth(tab);
            boolean active = tab.equals(this.current);
            boolean hover = mouseX >= x && mouseX < x + width && mouseY >= this.area.y && mouseY < this.area.ey();

            if (x + width >= this.area.x && x <= this.area.ex())
            {
                GuiDraw.drawRect(x, this.area.y, x + width, this.area.ey() - 1, active ? 0xFF2D333B : hover ? 0xFF24282E : 0xFF1C1F24);

                if (active)
                {
                    GuiDraw.drawRect(x, this.area.ey() - 3, x + width, this.area.ey() - 1, 0xFF4E8DF5);
                }

                GuiDraw.drawRect(x + width, this.area.y + 4, x + width + 1, this.area.ey() - 4, 0xFF2A2E35);

                String label = this.getLabel(tab);
                boolean closeHover = mouseX >= x + width - 13 && mouseX < x + width && hover;

                GuiDraw.drawString(this.font, label, x + 7, this.area.y + 6, active ? 0xFFFFFFFF : 0xFF9AA0A6, false);
                GuiDraw.drawString(this.font, "x", x + width - 12, this.area.y + 6, closeHover || active ? 0xFFFFFFFF : 0xFF6F757D, false);
            }

            x += width + 1;
        }

        GuiDraw.unscissor(context);

        super.draw(context);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.area.isInside(context) && context.mouseButton == 0)
        {
            int x = this.area.x - this.scroll;

            for (String tab : this.tabs)
            {
                int width = this.getTabWidth(tab);

                if (context.mouseX >= x && context.mouseX < x + width)
                {
                    if (context.mouseX >= x + width - 13)
                    {
                        this.closeCallback.accept(tab);
                    }
                    else
                    {
                        this.callback.accept(tab);
                    }

                    return true;
                }

                x += width + 1;
            }

            return true;
        }

        return super.mouseClicked(context);
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (this.area.isInside(context))
        {
            int total = 0;

            for (String tab : this.tabs)
            {
                total += this.getTabWidth(tab) + 1;
            }

            if (total > this.area.w)
            {
                this.scroll -= context.mouseWheel * 16;
                this.clampScroll();

                return true;
            }
        }

        return super.mouseScrolled(context);
    }
}
