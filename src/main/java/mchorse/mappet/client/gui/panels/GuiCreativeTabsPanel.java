package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Editor for custom creative tabs stored in config/mappet/creative_tabs. */
public class GuiCreativeTabsPanel extends GuiMappetDashboardPanel<CreativeTabData>
{
    public GuiTextElement title;
    public GuiButtonElement icon;
    public GuiStringListElement blockList;
    public GuiButtonElement addBlockButton;
    public GuiButtonElement removeBlockButton;

    private Map<String, String> blockLabels = new LinkedHashMap<String, String>();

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
        this.icon = new GuiButtonElement(mc, this.iconLabel(), (b) -> this.openIconPicker());
        this.icon.tooltip(IKey.lang("mappet.gui.blocks.icon_tooltip"));
        this.blockList = new GuiStringListElement(mc, (list) -> {});
        this.blockList.background();
        this.blockList.flex().h(120);
        this.addBlockButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.add_block"),
            (b) -> this.openBlockPicker());
        this.removeBlockButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.remove_block"),
            (b) -> this.removeSelectedBlock());
        GuiElement blockButtons = Elements.row(mc, 5, this.addBlockButton, this.removeBlockButton);

        GuiScrollElement scroll = this.createScrollEditor();
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tab_title")), this.title);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.icon")).marginTop(10), this.icon);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.blocks_title")).marginTop(10),
            this.blockList, blockButtons);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tabs_note")).marginTop(8));

        this.editor.add(scroll);
        this.fill(null);
    }

    private void openBlockPicker()
    {
        if (this.data == null || !this.allowed)
        {
            return;
        }

        List<String> labels = new ArrayList<String>();
        Map<String, String> labelToId = new LinkedHashMap<String, String>();

        if (Mappet.customBlocks != null)
        {
            for (String id : Mappet.customBlocks.getDefinitionIds())
            {
                if (this.data.blocks.contains(id))
                {
                    continue;
                }

                String label = this.iconOptionName(id);
                String unique = label;

                for (int suffix = 2; labelToId.containsKey(unique); suffix++)
                {
                    unique = label + " #" + suffix;
                }

                labelToId.put(unique, id);
                labels.add(unique);
            }
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.add_block"), false, labels, (value) -> {
                if (this.data != null && value != null)
                {
                    String id = labelToId.get(value);

                    if (id != null && !this.data.blocks.contains(id))
                    {
                        this.data.blocks.add(id);
                        this.rebuildBlocksList();
                    }
                }
            });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void removeSelectedBlock()
    {
        if (this.data == null || !this.allowed)
        {
            return;
        }

        String selected = this.blockList.getCurrentFirst();
        String id = selected == null ? null : this.blockLabels.get(selected);

        if (id != null && this.data.blocks.remove(id))
        {
            this.rebuildBlocksList();
        }
    }

    private void rebuildBlocksList()
    {
        List<String> labels = new ArrayList<String>();
        Map<String, String> map = new LinkedHashMap<String, String>();

        if (this.data != null)
        {
            for (String id : this.data.blocks)
            {
                String label = this.iconOptionName(id);
                String unique = label;

                for (int suffix = 2; map.containsKey(unique); suffix++)
                {
                    unique = label + " #" + suffix;
                }

                map.put(unique, id);
                labels.add(unique);
            }
        }

        this.blockLabels = map;
        this.blockList.setList(new ArrayList<String>(labels));
        this.blockList.update();
    }

    private void openIconPicker()
    {
        if (this.data == null || !this.allowed)
        {
            return;
        }

        List<String> ids = Mappet.customBlocks == null
            ? new ArrayList<String>() : new ArrayList<String>(Mappet.customBlocks.getDefinitionIds());
        Map<String, String> labelToId = new LinkedHashMap<String, String>();
        Map<String, String> idToLabel = new HashMap<String, String>();

        for (String id : ids)
        {
            String label = this.iconOptionName(id);
            String unique = label;

            for (int suffix = 2; labelToId.containsKey(unique); suffix++)
            {
                unique = label + " #" + suffix;
            }

            labelToId.put(unique, id);
            idToLabel.put(id, unique);
        }

        List<String> labels = new ArrayList<String>(labelToId.keySet());
        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.icon_picker"), true, labels, (value) -> {
                if (this.data != null)
                {
                    String id = value == null ? "" : labelToId.getOrDefault(value, "");

                    this.data.icon = id;

                    if (!id.isEmpty() && this.data.blocks.isEmpty())
                    {
                        CustomBlockData block = CustomContentHelper.getBlock(id);

                        if (block != null && (block.creativeTab == null || block.creativeTab.isEmpty()
                            || block.creativeTab.equals(this.data.registryId)))
                        {
                            this.data.blocks.add(id);
                            this.rebuildBlocksList();
                        }
                    }

                    this.updateIconButton();
                }
            });

        overlay.set(idToLabel.getOrDefault(this.data.icon == null ? "" : this.data.icon, ""));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private String iconOptionName(String id)
    {
        CustomBlockData block = CustomContentHelper.getBlock(id);

        if (block != null && block.name != null && !block.name.trim().isEmpty() && !block.name.equals(id))
        {
            return block.name + " (" + id + ")";
        }

        return id;
    }

    private IKey iconLabel()
    {
        String icon = this.data == null || this.data.icon == null ? "" : this.data.icon;

        return IKey.format("mappet.gui.blocks.icon_button",
            icon.isEmpty() ? I18n.translate("mappet.gui.blocks.icon_none") : this.iconName(icon));
    }

    private String iconName(String icon)
    {
        CustomBlockData block = CustomContentHelper.getBlock(icon);

        if (block != null && block.name != null && !block.name.trim().isEmpty())
        {
            return block.name;
        }

        Identifier id = Identifier.tryParse(icon);

        if (id != null)
        {
            Item item = Registries.ITEM.get(id);

            if (item != null && item != Items.AIR)
            {
                return new ItemStack(item).getName().getString();
            }
        }

        return icon;
    }

    private void updateIconButton()
    {
        this.icon.label = this.iconLabel();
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

            if (Mappet.customBlocks != null)
            {
                data.blocks.clear();

                for (CustomBlockData block : Mappet.customBlocks.getDefinitions())
                {
                    if (block != null && data.registryId != null && data.registryId.equals(block.creativeTab))
                    {
                        data.blocks.add(block.getId());
                    }
                }
            }

            data.syncBlocks = true;

            this.updateIconButton();
            this.rebuildBlocksList();
        }
        else
        {
            this.rebuildBlocksList();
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
