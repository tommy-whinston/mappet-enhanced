package mchorse.mappet.client.gui.scripts;

import mchorse.mappet.client.gui.utils.GuiTextLabeledElement;
import mchorse.mappet.utils.MPEIcons;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.input.Keyboard;
import org.lwjgl.glfw.GLFW;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** Search and replace panel used by the script editor. */
public class GuiScriptSearchPanel extends GuiElement
{
    private static final int COLOR_ON = 0xFF00FF00;
    private static final int COLOR_OFF = 0xFF888888;

    private final GuiTextEditor code;
    private final GuiTextElement search;
    private final GuiTextElement replace;
    private final GuiIconElement regexIcon;
    private final GuiIconElement ignoreCaseIcon;
    private final GuiIconElement replaceAllIcon;
    private final GuiIconElement previousIcon;
    private final GuiIconElement nextIcon;
    private final GuiIconElement closeIcon;

    private String searchString = "";
    private String replaceString = "";
    private boolean regex;
    private boolean ignoreCase;
    private boolean replaceAll;
    private boolean dragging;
    private boolean invalidPattern;
    private int dragOffsetX;
    private int dragOffsetY;
    private int matchCount;
    private int currentMatch = -1;

    public GuiScriptSearchPanel(MinecraftClient mc, GuiTextEditor code)
    {
        super(mc);

        this.code = code;

        this.search = new GuiTextLabeledElement(mc, value -> this.searchString = value)
        {
            @Override
            public boolean keyTyped(GuiContext context)
            {
                if (context.keyCode == Keyboard.KEY_ESCAPE)
                {
                    GuiScriptSearchPanel.this.toggleSearch();

                    return true;
                }

                if (context.keyCode == Keyboard.KEY_RETURN)
                {
                    GuiScriptSearchPanel.this.search();

                    return true;
                }

                return super.keyTyped(context);
            }
        }.label(IKey.lang("mappet.gui.search"));

        this.search.field.setMaxStringLength(Integer.MAX_VALUE);

        this.replace = new GuiTextLabeledElement(mc, value -> this.replaceString = value)
        {
            @Override
            public boolean keyTyped(GuiContext context)
            {
                if (context.keyCode == Keyboard.KEY_ESCAPE)
                {
                    GuiScriptSearchPanel.this.toggleSearch();

                    return true;
                }

                if (context.keyCode == Keyboard.KEY_RETURN)
                {
                    GuiScriptSearchPanel.this.replace();

                    return true;
                }

                return super.keyTyped(context);
            }
        }.label(IKey.lang("mappet.gui.scripts.search.replace"));

        this.replace.field.setMaxStringLength(Integer.MAX_VALUE);

        GuiIconElement searchIcon = new GuiIconElement(mc, Icons.SEARCH, b -> this.search());
        searchIcon.tooltip(IKey.lang("mappet.gui.scripts.search.find"));

        GuiIconElement replaceIcon = new GuiIconElement(mc, Icons.REVERSE, b -> this.replace());
        replaceIcon.tooltip(IKey.lang("mappet.gui.scripts.search.replace"));

        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, b -> this.toggleSearch());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.scripts.search.close"));

        this.previousIcon = new GuiIconElement(mc, Icons.LEFTLOAD, b -> this.navigate(false));
        this.previousIcon.tooltip(IKey.lang("mappet.gui.scripts.search.previous"));

        this.nextIcon = new GuiIconElement(mc, Icons.RIGHTLOAD, b -> this.navigate(true));
        this.nextIcon.tooltip(IKey.lang("mappet.gui.scripts.search.next"));

        this.regexIcon = new GuiIconElement(mc, Icons.GRAPH, b ->
        {
            this.regex = !this.regex;
            this.updateToggle(b, this.regex);

            if (!this.searchString.isEmpty())
            {
                this.search();
            }
        }).iconColor(COLOR_OFF).hoverColor(COLOR_OFF);
        this.regexIcon.tooltip(IKey.lang("mappet.gui.scripts.search.regex"));

        this.ignoreCaseIcon = new GuiIconElement(mc, MPEIcons.KEY_CAPSLOCK, b ->
        {
            this.ignoreCase = !this.ignoreCase;
            this.updateToggle(b, this.ignoreCase);

            if (!this.searchString.isEmpty())
            {
                this.search();
            }
        }).iconColor(COLOR_OFF).hoverColor(COLOR_OFF);
        this.ignoreCaseIcon.tooltip(IKey.lang("mappet.gui.scripts.search.ignore_case"));

        this.replaceAllIcon = new GuiIconElement(mc, Icons.ALL_DIRECTIONS, b ->
        {
            this.replaceAll = !this.replaceAll;
            this.updateToggle(b, this.replaceAll);
        }).iconColor(COLOR_OFF).hoverColor(COLOR_OFF);
        this.replaceAllIcon.tooltip(IKey.lang("mappet.gui.scripts.search.replace_all"));

        GuiElement options = Elements.row(mc, 5, this.regexIcon, this.ignoreCaseIcon, this.replaceAllIcon);
        GuiElement searchRow = Elements.row(mc, 2, this.search, this.previousIcon, this.nextIcon, searchIcon);
        GuiElement replaceRow = Elements.row(mc, 2, this.replace, replaceIcon);

        this.closeIcon.flex().relative(this).anchorX(1F).x(1F, -4).y(3).wh(16, 16);
        options.flex().relative(this).x(5).y(25).w(1F, -10).h(18);
        searchRow.flex().relative(this).x(5).y(47).w(1F, -10).h(20);
        replaceRow.flex().relative(this).x(5).y(70).w(1F, -10).h(20);

        this.add(options, searchRow, replaceRow, this.closeIcon);
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (context.keyCode == Keyboard.KEY_ESCAPE)
        {
            this.toggleSearch();

            return true;
        }

        return super.keyTyped(context);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (context.mouseButton == 0 && this.area.isInside(context) && context.mouseY < this.area.y + 22)
        {
            if (super.mouseClicked(context))
            {
                return true;
            }

            this.dragging = true;
            this.dragOffsetX = context.mouseX - this.area.x;
            this.dragOffsetY = context.mouseY - this.area.y;

            return true;
        }

        return super.mouseClicked(context) || this.area.isInside(context);
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        this.dragging = false;
        super.mouseReleased(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        this.applyDrag(context);
        this.area.draw(0xEE202020);
        this.area.draw(0xFF555555, 1);
        GuiDraw.drawRect(this.area.x, this.area.y + 22, this.area.ex(), this.area.y + 23, 0xFF555555);
        GuiDraw.drawString(this.font, IKey.lang("mappet.gui.scripts.search.title").get(), this.area.x + 7, this.area.y + 6, 0xFFE0E0E0);

        String count = this.invalidPattern ? "!" : (this.matchCount == 0 ? "0/0" : (this.currentMatch + 1) + "/" + this.matchCount);
        GuiDraw.drawString(this.font, count, this.area.ex() - 42, this.area.y + 6, this.invalidPattern ? 0xFFFF7777 : 0xFFAAAAAA);

        super.draw(context);
    }

    public void toggleSearch()
    {
        boolean visible = !this.isVisible();

        this.setVisible(visible);
        this.code.setSearching(visible);

        if (visible)
        {
            GuiBase.getCurrent().focus(this.search);
            this.search.field.setCursorPositionEnd();
            this.search.field.setSelectionPos(0);
        }
        else
        {
            GuiBase.getCurrent().focus(this.code);
        }
    }

    private void applyDrag(GuiContext context)
    {
        if (!this.dragging)
        {
            return;
        }

        if (GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS)
        {
            this.dragging = false;

            return;
        }

        int x = context.mouseX - this.dragOffsetX;
        int y = context.mouseY - this.dragOffsetY;

        x = Math.max(this.code.area.x, Math.min(x, this.code.area.ex() - this.area.w));
        y = Math.max(this.code.area.y, Math.min(y, this.code.area.ey() - this.area.h));

        if (x != this.area.x || y != this.area.y)
        {
            this.flex().relative(this.code).anchor(0F, 0F).x(x - this.code.area.x).y(y - this.code.area.y);
            this.resize();
        }
    }

    private void navigate(boolean forward)
    {
        if (this.code.navigateSearch(forward))
        {
            this.updateMatchCount();
        }
    }

    private void updateMatchCount()
    {
        this.matchCount = this.code.countSearchMatches();
        this.currentMatch = this.code.getSearchMatchIndex();
    }

    private void search()
    {
        if (this.searchString.isEmpty())
        {
            this.code.setSearchPattern(null);
            this.matchCount = 0;
            this.currentMatch = -1;
            this.invalidPattern = false;

            return;
        }

        try
        {
            this.code.setSearchPattern(this.createPattern());
            this.code.setSearching(true);
            this.invalidPattern = false;
            this.matchCount = this.code.countSearchMatches();
            this.currentMatch = -1;

            if (this.matchCount > 0)
            {
                this.code.navigateSearch(true);
                this.updateMatchCount();
            }
        }
        catch (PatternSyntaxException ignored)
        {
            this.invalidPattern = true;
        }
    }

    private void replace()
    {
        if (this.searchString.isEmpty())
        {
            return;
        }

        try
        {
            Pattern pattern = this.createPattern();
            Matcher matcher = pattern.matcher(this.code.getText());
            String replaced = this.replaceAll ? matcher.replaceAll(this.replaceString) : matcher.replaceFirst(this.replaceString);

            if (replaced.equals(this.code.getText()))
            {
                return;
            }

            this.code.selectAll();
            this.code.pasteText(replaced);
            this.searchString = this.search.field.getText();
            this.replaceString = this.replace.field.getText();
            this.search();
        }
        catch (IllegalArgumentException ignored)
        {
            /* Do not alter the script if the current pattern is invalid. */
        }
    }

    private Pattern createPattern()
    {
        int flags = this.ignoreCase ? Pattern.CASE_INSENSITIVE : 0;

        return Pattern.compile(this.searchString, flags | (this.regex ? Pattern.MULTILINE : Pattern.LITERAL));
    }

    private void updateToggle(GuiIconElement icon, boolean enabled)
    {
        icon.iconColor(enabled ? COLOR_ON : COLOR_OFF);
        icon.hoverColor(enabled ? COLOR_ON : COLOR_OFF);
    }
}
