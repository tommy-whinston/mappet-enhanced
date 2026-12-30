package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom tool items. */
public class GuiToolsPanel extends GuiCustomItemsPanel
{
    public GuiToolsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.WRENCH);
        this.itemEditor.setDefaultTab(6);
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
    protected List<String> filterNames(List<String> names)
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
    protected void fillDefaultData(CustomItemData data)
    {
        super.fillDefaultData(data);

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
}
