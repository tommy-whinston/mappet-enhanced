package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom armor items. */
public class GuiArmorPanel extends GuiCustomItemsPanel
{
    public GuiArmorPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.POSE);
        this.itemEditor.setDefaultTab(6);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.ARMOR;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.armor";
    }

    @Override
    protected List<String> filterNames(List<String> names)
    {
        List<String> filtered = new ArrayList<String>();

        for (String name : names)
        {
            CustomItemData data = Mappet.customItems == null ? null : Mappet.customItems.getDefinition(name);

            if (data != null && !"none".equals(CustomItemData.normalizeArmorSlot(data.armorSlot)))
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

        data.armorSlot = "head";
        data.modelType = "normal";
        data.maxStackSize = 1;
        data.armorPoints = 2;
        data.armorToughness = 0.0D;
        data.armorKnockback = 0.0D;
        data.durability = 100;
    }
}
