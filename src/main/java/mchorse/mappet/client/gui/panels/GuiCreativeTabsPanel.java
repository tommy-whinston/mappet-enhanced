package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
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
    public GuiSlotElement iconSlot;
    public GuiLabel iconLabel;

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

        this.iconSlot = new GuiSlotElement(mc, 0, this::pickIcon);
        this.iconSlot.inventory.flex().wh(220, 150);
        this.iconSlot.tooltip(IKey.lang("mappet.gui.blocks.icon_tooltip"));
        this.iconSlot.context(() -> new GuiSimpleContextMenu(this.mc).action(Icons.REMOVE,
            IKey.lang("mappet.gui.blocks.icon_reset"), () ->
            {
                if (this.data != null && this.allowed)
                {
                    this.data.icon = "";
                    this.updateIconButton();
                }
            }));

        this.iconLabel = Elements.label(IKey.str("")).color(0xffffff);

        GuiElement iconRow = new GuiElement(mc);
        iconRow.flex().h(24);
        this.iconSlot.flex().relative(iconRow).xy(0, 0).wh(24, 24);
        this.iconLabel.flex().relative(iconRow).xy(30, 7).w(1F, -30).h(9);
        iconRow.add(this.iconSlot, this.iconLabel);

        GuiScrollElement scroll = this.createScrollEditor();
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tab_title")), this.title);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.icon")).marginTop(10), iconRow.marginTop(4));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tabs_note")).marginTop(8));

        this.editor.add(scroll);
        this.fill(null);
    }

    private void pickIcon(ItemStack stack)
    {
        if (this.data == null || !this.allowed)
        {
            return;
        }

        if (stack == null || stack.isEmpty())
        {
            this.data.icon = "";
        }
        else
        {
            this.data.icon = Registries.ITEM.getId(stack.getItem()).toString();
        }

        this.updateIconButton();
    }

    /** Item stack shown by the icon slot, also supporting legacy icon formats. */
    private ItemStack iconStack()
    {
        String icon = this.data == null || this.data.icon == null ? "" : this.data.icon;

        if (icon.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        if (icon.startsWith("item:"))
        {
            CustomItemData item = CustomContentHelper.getItem(icon.substring("item:".length()));

            if (item != null)
            {
                if (item.armorSet && Mappet.customItems != null)
                {
                    List<CustomItemData> pieces = Mappet.customItems.getActiveArmorPieces(item);

                    if (!pieces.isEmpty())
                    {
                        return CustomContentHelper.stackForCustomItem(pieces.get(0).registryId);
                    }
                }

                return CustomContentHelper.stackForCustomItem(item.registryId);
            }
        }

        CustomBlockData block = CustomContentHelper.getBlock(icon);

        if (block != null)
        {
            return CustomContentHelper.stackFor(block.registryId);
        }

        Identifier id = Identifier.tryParse(icon);

        if (id != null)
        {
            Item item = Registries.ITEM.get(id);

            if (item != null && item != Items.AIR)
            {
                return new ItemStack(item);
            }
        }

        return ItemStack.EMPTY;
    }

    private IKey iconButtonLabel()
    {
        String icon = this.data == null || this.data.icon == null ? "" : this.data.icon;

        return IKey.format("mappet.gui.blocks.icon_button",
            icon.isEmpty() ? I18n.translate("mappet.gui.blocks.icon_none") : this.iconName(icon));
    }

    private String iconName(String icon)
    {
        if (icon.startsWith("item:"))
        {
            CustomItemData item = CustomContentHelper.getItem(icon.substring("item:".length()));

            if (item != null && item.name != null && !item.name.trim().isEmpty())
            {
                return item.name;
            }
        }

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
        this.iconSlot.setStack(this.iconStack());
        this.iconLabel.label = this.iconButtonLabel();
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
            this.updateIconButton();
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
