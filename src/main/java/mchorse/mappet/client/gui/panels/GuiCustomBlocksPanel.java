package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiCustomBlockEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

/** Dashboard panel listing custom blocks; the selected block editor is shown on the right. */
public class GuiCustomBlocksPanel extends GuiMappetDashboardPanel<CustomBlockData>
{
    public GuiCustomBlockEditor blockEditor;

    public GuiCustomBlocksPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.BLOCK);
        this.blockEditor = new GuiCustomBlockEditor(mc);
        this.blockEditor.setSaveCallback(this::save);
        this.blockEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.blockEditor);
        this.fill(null);
    }

    @Override
    public void fill(CustomBlockData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.blockEditor.setData(data, allowed);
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
            CustomBlockData data = Mappet.customBlocks == null ? null : Mappet.customBlocks.getDefinition(name);

            if (data == null || CustomBlockForm.byName(data.form) != CustomBlockForm.PLANT)
            {
                filtered.add(name);
            }
        }

        return filtered;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.BLOCKS;
    }

    @Override
    public String getTitle()
    {
        return "mappet.gui.panels.blocks";
    }

    @Override
    protected void fillDefaultData(CustomBlockData data)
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

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.blocks.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
