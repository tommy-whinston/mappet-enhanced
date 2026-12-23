package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.ArrayList;
import java.util.List;

/** Editor for custom creative tabs stored in config/mappet/creative_tabs. */
public class GuiCreativeTabsPanel extends GuiMappetDashboardPanel<CreativeTabData>
{
    public GuiTextElement title;
    public GuiButtonElement icon;
    public GuiStringListElement blocks;
    public GuiButtonElement addBlock;
    public GuiButtonElement removeBlock;

    public GuiCreativeTabsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.MORE);

        this.title = new GuiTextElement(mc, 1000, (text) -> {
            if (this.data != null)
            {
                this.data.title = text;
            }
        });
        this.icon = new GuiButtonElement(mc, IKey.str(""), (b) -> this.openIconPicker());
        this.blocks = new GuiStringListElement(mc, (list) -> {});
        this.blocks.background();
        this.blocks.flex().h(160);
        this.addBlock = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.add_block"), (b) -> this.openBlockPicker());
        this.removeBlock = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.remove_block"), (b) -> this.removeSelectedBlock());

        GuiElement row = Elements.row(mc, 5, this.addBlock, this.removeBlock);

        GuiScrollElement scroll = this.createScrollEditor();
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tab_title")), this.title);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.icon")).marginTop(10), this.icon);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.blocks_title")).marginTop(10), this.blocks, row);

        this.editor.add(scroll);
        this.fill(null);
    }

    private void openIconPicker()
    {
        if (this.data == null)
        {
            return;
        }

        List<String> options = new ArrayList<String>(Mappet.customBlocks.getDefinitionIds());

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.blocks.icon_picker"),
            true, options, (value) -> {
                this.data.icon = value == null ? "" : value;
                this.updateIconButton();
            });

        overlay.set(this.data.icon);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void openBlockPicker()
    {
        if (this.data == null)
        {
            return;
        }

        List<String> options = new ArrayList<String>(Mappet.customBlocks.getDefinitionIds());

        options.removeAll(this.data.blocks);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.blocks.add_block"),
            false, options, (value) -> {
                if (value != null && !value.isEmpty() && !this.data.blocks.contains(value))
                {
                    this.data.blocks.add(value);
                    this.blocks.setList(new ArrayList<String>(this.data.blocks));
                    this.blocks.update();
                }
            });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void removeSelectedBlock()
    {
        if (this.data == null)
        {
            return;
        }

        String selected = this.blocks.getCurrentFirst();

        if (selected != null && this.data.blocks.remove(selected))
        {
            this.blocks.setList(new ArrayList<String>(this.data.blocks));
            this.blocks.update();
        }
    }

    private void updateIconButton()
    {
        String icon = this.data == null ? "" : this.data.icon;

        this.icon.label = IKey.format("mappet.gui.blocks.icon_button",
            icon == null || icon.isEmpty() ? I18n.translate("mappet.gui.blocks.icon_none") : icon);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.CREATIVE_TABS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.creative_tabs";
    }

    @Override
    protected void fillDefaultData(CreativeTabData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.title = slash >= 0 ? id.substring(slash + 1) : id;
    }

    @Override
    public void fill(CreativeTabData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.editor.setVisible(data != null);

        if (data != null)
        {
            this.title.setText(data.title == null ? "" : data.title);
            this.blocks.setList(new ArrayList<String>(data.blocks));
            this.blocks.update();
            this.updateIconButton();
        }

        this.resize();
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (!this.editor.isVisible())
        {
            int w = this.editor.area.w / 2;
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.blocks.tabs_info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
