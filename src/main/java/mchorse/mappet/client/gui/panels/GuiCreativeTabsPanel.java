package mchorse.mappet.client.gui.panels;

import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

/** Editor for custom creative tabs stored in config/mappet/creative_tabs. */
public class GuiCreativeTabsPanel extends GuiMappetDashboardPanel<CreativeTabData>
{
    public GuiTextElement title;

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

        GuiScrollElement scroll = this.createScrollEditor();
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tab_title")), this.title);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tabs_note")).marginTop(8));

        this.editor.add(scroll);
        this.fill(null);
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
