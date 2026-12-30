package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom plant blocks (form = plant). */
public class GuiPlantsPanel extends GuiCustomBlocksPanel
{
    public GuiPlantsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.FAVORITE);
    }

    @Override
    public ContentType getType()
    {
        return ContentType.PLANTS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.plants";
    }

    @Override
    protected List<String> filterNames(List<String> names)
    {
        List<String> filtered = new ArrayList<String>();

        for (String name : names)
        {
            CustomBlockData data = Mappet.customBlocks == null ? null : Mappet.customBlocks.getDefinition(name);

            if (data != null && CustomBlockForm.byName(data.form) == CustomBlockForm.PLANT)
            {
                filtered.add(name);
            }
        }

        return filtered;
    }

    @Override
    protected void fillDefaultData(CustomBlockData data)
    {
        super.fillDefaultData(data);

        data.form = "plant";
        data.plantStages = 1;
        data.plantSoupDuration = 100;
        data.transparent = true;
        data.renderType = "CUTOUT_MIPPED";
        data.lightOpacity = 0;
        data.collidable = false;
        data.gravity = false;
        data.boneMeal = true;
        data.randomTick = true;
    }
}
