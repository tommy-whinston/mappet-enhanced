package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiCustomItemEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

/** Dashboard panel listing custom items; the selected item editor is shown on the right. */
public class GuiCustomItemsPanel extends GuiMappetDashboardPanel<CustomItemData>
{
    public GuiCustomItemEditor itemEditor;

    public GuiCustomItemsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.MATERIAL);
        this.itemEditor = new GuiCustomItemEditor(mc);
        this.itemEditor.setSaveCallback(this::save);
        this.itemEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.itemEditor);
        this.fill(null);
    }

    @Override
    public void fill(CustomItemData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.itemEditor.setData(data, allowed);
        this.save = data != null && allowed;
        this.resize();
    }

    @Override
    public void fillNames(java.util.List<String> names)
    {
        super.fillNames(this.filterNames(names));
    }

    protected java.util.List<String> filterNames(java.util.List<String> names)
    {
        java.util.List<String> filtered = new java.util.ArrayList<String>();

        for (String name : names)
        {
            CustomItemData data = Mappet.customItems == null ? null : Mappet.customItems.getDefinition(name);

            if (data == null)
            {
                filtered.add(name);
                continue;
            }

            boolean tool = !"none".equals(CustomItemData.normalizeToolType(data.toolType));
            boolean armor = data.armorSet || !"none".equals(CustomItemData.normalizeArmorSlot(data.armorSlot));

            if (!tool && !armor)
            {
                filtered.add(name);
            }
        }

        return filtered;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.ITEMS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.items";
    }

    @Override
    protected void fillDefaultData(CustomItemData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.name = slash >= 0 ? id.substring(slash + 1) : id;
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.data == null)
        {
            int w = Math.max(120, this.editor.area.w / 2);
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.items.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
