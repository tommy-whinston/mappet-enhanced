package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/** Multi-select picker for assigning custom blocks/items to creative tabs. */
public class GuiCreativeTabsOverlayPanel extends GuiOverlayPanel
{
    private final List<CustomContentHelper.CreativeTabOption> options = CustomContentHelper.getSelectableCreativeTabs();
    private final Set<String> selected = new LinkedHashSet<String>();
    private final Consumer<List<String>> callback;

    private final GuiTextElement search;
    private final GuiScrollElement list;
    private final GuiButtonElement confirm;
    private String query = "";

    public GuiCreativeTabsOverlayPanel(MinecraftClient mc, Collection<String> initial, Consumer<List<String>> callback)
    {
        super(mc, IKey.lang("mappet.gui.creative_tabs.picker_title"));

        this.title.flex().w(1F, -40);
        this.callback = callback;

        if (initial != null)
        {
            for (String id : initial)
            {
                if (id != null && !id.isEmpty())
                {
                    this.selected.add(id);
                }
            }
        }

        GuiLabel filterLabel = Elements.label(IKey.lang("mappet.gui.creative_tabs.filter")).color(0xcccccc);

        filterLabel.flex().relative(this.content).xy(0, 0).w(1F).h(9);
        this.search = new GuiTextElement(mc, 128, text ->
        {
            this.query = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
            this.rebuild();
        });
        this.search.flex().relative(this.content).xy(0, 12).w(1F).h(20);

        this.list = new GuiScrollElement(mc);
        this.list.flex().relative(this.content).xy(0, 38).w(1F).h(1F, -66)
            .column(2).vertical().stretch().scroll().padding(4);
        this.list.scroll.scrollSpeed *= 2;

        this.confirm = new GuiButtonElement(mc, IKey.lang("mappet.gui.creative_tabs.apply"), b -> this.submit());
        this.confirm.flex().relative(this.content).x(0).y(1F, -24).w(1F).h(20);

        this.content.add(filterLabel, this.search, this.list, this.confirm);
        this.rebuild();
    }

    private void rebuild()
    {
        this.list.removeAll();

        for (CustomContentHelper.CreativeTabOption option : this.options)
        {
            if (!this.query.isEmpty())
            {
                String label = option.label() == null ? "" : option.label().toLowerCase(Locale.ROOT);
                String id = option.id() == null ? "" : option.id().toLowerCase(Locale.ROOT);

                if (!label.contains(this.query) && !id.contains(this.query))
                {
                    continue;
                }
            }

            GuiElement row = new GuiElement(this.mc);
            GuiToggleElement toggle = new GuiToggleElement(this.mc, IKey.str(option.label()), b ->
            {
                if (b.isToggled())
                {
                    this.selected.add(option.id());
                }
                else
                {
                    this.selected.remove(option.id());
                }
            });

            toggle.tooltip(IKey.str(option.id()));
            toggle.toggled(this.selected.contains(option.id()));
            row.flex().h(16);
            /* Leave room for the scrollbar on the right so it doesn't overlap switches. */
            toggle.flex().relative(row).xy(0, 0).w(1F, -16).h(16);
            row.add(toggle);
            this.list.add(row);
        }

        this.list.scroll.scrollTo(0);
        this.resize();
    }

    private void submit()
    {
        List<String> result = new ArrayList<String>();

        for (CustomContentHelper.CreativeTabOption option : this.options)
        {
            if (this.selected.contains(option.id()))
            {
                result.add(option.id());
            }
        }

        if (this.callback != null)
        {
            this.callback.accept(result);
        }

        this.close();
    }
}
