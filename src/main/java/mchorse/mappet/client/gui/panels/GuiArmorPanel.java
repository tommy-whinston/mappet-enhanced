package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.elements.GuiArmorEditor;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import java.util.ArrayList;
import java.util.List;

/** Dashboard panel listing custom armor items; the selected armor editor is shown on the right. */
public class GuiArmorPanel extends GuiMappetDashboardPanel<CustomItemData>
{
    public GuiArmorEditor armorEditor;

    public GuiArmorPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.namesList.setFileIcon(Icons.POSE);
        this.armorEditor = new GuiArmorEditor(mc);
        this.armorEditor.setSaveCallback(this::save);
        this.armorEditor.flex().relative(this.editor).xy(0, 0).wh(1F, 1F);
        this.editor.add(this.armorEditor);
        this.fill(null);
    }

    @Override
    public void fill(CustomItemData data, boolean allowed)
    {
        super.fill(data, allowed);

        this.armorEditor.setData(data, allowed);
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

            if (data != null && (data.armorSet || !"none".equals(CustomItemData.normalizeArmorSlot(data.armorSlot))))
            {
                filtered.add(name);
            }
        }

        return filtered;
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
    protected void fillDefaultData(CustomItemData data)
    {
        String id = data.getId();
        int slash = id.lastIndexOf('/');

        String base = slash >= 0 ? id.substring(slash + 1) : id;

        data.name = base;
        data.armorSet = true;
        data.armorSlot = "none";
        data.modelType = "normal";
        data.maxStackSize = 1;
        data.armorToughness = 0.0D;
        data.armorKnockback = 0.0D;
        data.durability = 100;
        data.enchantability = 9;

        for (int i = 0; i < 4; i++)
        {
            data.armorPieceEnabled[i] = true;
            data.armorPieceNames[i] = I18n.translate("mappet.gui.armor.default_name."
                + CustomItemData.ARMOR_PIECE_SLOTS[i], base);
            data.armorPiecePoints[i] = CustomItemData.DEFAULT_ARMOR_PIECE_POINTS[i];
            data.armorPieceTextures[i] = "";
            data.armorPieceGlow[i] = false;
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);

        if (this.data == null)
        {
            int w = Math.max(120, this.editor.area.w / 2);
            int x = this.editor.area.mx() - w / 2;

            GuiDraw.drawMultiText(this.font, I18n.translate("mappet.gui.armor.info.empty"), x, this.area.my(),
                0xffffff, w, 12, 0.5F, 0.5F);
        }
    }
}
