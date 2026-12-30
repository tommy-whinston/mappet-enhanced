package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiPlantEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom plants (blocks with the plant form). */
public class GuiPlantsPanel extends GuiMappetDashboardPanel<CustomBlockData>
{
    public GuiPlantEditor plantEditor;

    public GuiPlantsPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.FAVORITE);
        this.plantEditor = new GuiPlantEditor(mc);
        this.plantEditor.setSaveCallback(this::save);
        this.plantEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.plantEditor);
        this.fill(null);
    }

    @Override
    public void fill(CustomBlockData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.plantEditor.setData(data, allowed);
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
            CustomBlockData data = Mappet.customBlocks == null ? null : Mappet.customBlocks.getDefinition(name);

            if (data != null && CustomBlockForm.byName(data.form) == CustomBlockForm.PLANT)
            {
                filtered.add(name);
            }
        }

        return filtered;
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
    protected void fillDefaultData(CustomBlockData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        data.name = slash >= 0 ? id.substring(slash + 1) : id;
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

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.data == null)
        {
            int w = Math.max(120, this.editor.area.w / 2);
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.blocks.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
