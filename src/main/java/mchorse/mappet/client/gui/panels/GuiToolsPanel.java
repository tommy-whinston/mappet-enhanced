package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiToolEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom tools; the selected tool editor is shown on the right. */
public class GuiToolsPanel extends GuiMappetDashboardPanel<CustomItemData>
{
    public GuiToolEditor toolEditor;

    public GuiToolsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.WRENCH);
        this.toolEditor = new GuiToolEditor(mc);
        this.toolEditor.setSaveCallback(this::save);
        this.toolEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.toolEditor);
        this.fill(null);
    }

    @Override
    public void fill(CustomItemData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.toolEditor.setData(data, allowed);
        this.save = data != null && allowed;
        this.resize();
    }

    @Override
    public void fillNames(List<String> names)
    {
        super.fillNames(this.filterNames(names));
    }

    private List<String> filterNames(List<String> names)
    {
        List<String> filtered = new ArrayList<String>();

        for (String name : names)
        {
            CustomItemData data = Mappet.customItems == null ? null : Mappet.customItems.getDefinition(name);

            if (data != null && !"none".equals(CustomItemData.normalizeToolType(data.toolType)))
            {
                filtered.add(name);
            }
        }

        return filtered;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.TOOLS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.tools";
    }

    @Override
    protected void fillDefaultData(CustomItemData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.name = slash >= 0 ? id.substring(slash + 1) : id;
        data.toolType = "pickaxe";
        data.toolTier = "WOOD";
        data.modelType = "tool";
        data.maxStackSize = 1;
        data.destroySpeed = 4.0D;
        data.attackDamage = 4.0D;
        data.attackSpeed = 1.0D;
        data.durability = 100;
        data.enchantability = 2;
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.data == null)
        {
            int w = Math.max(120, this.editor.area.w / 2);
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.tools.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
