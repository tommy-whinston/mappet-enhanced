package mchorse.mappet.client.gui.elements;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiCreativeTabsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Tool editor modeled after MCreator's Tool mod element. */
public class GuiToolEditor extends GuiElement
{
    private static final int TAB_DISPLAY = 0;
    private static final int TAB_PROPERTIES = 1;
    private static final int TAB_TRIGGERS = 2;
    private static final String[] TAB_KEYS = {
        "mappet.gui.tools.tab.display",
        "mappet.gui.tools.tab.properties",
        "mappet.gui.tools.tab.triggers"
    };
    private static final String[] TOOL_TYPES = {"pickaxe", "axe", "shovel", "hoe", "sword", "shears"};
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.tools.trigger.use",
        "mappet.gui.tools.trigger.use_block",
        "mappet.gui.tools.trigger.crafted",
        "mappet.gui.tools.trigger.block_broken",
        "mappet.gui.tools.trigger.hit",
        "mappet.gui.tools.trigger.inventory_tick",
        "mappet.gui.tools.trigger.held_tick",
        "mappet.gui.tools.trigger.swing"
    };
    private static final String[] TRIGGER_TIP_KEYS = {
        "mappet.gui.items.trigger_tip.use",
        "mappet.gui.items.trigger_tip.use_block",
        "mappet.gui.items.trigger_tip.crafted",
        "mappet.gui.items.trigger_tip.block_broken",
        "mappet.gui.items.trigger_tip.hit",
        "mappet.gui.items.trigger_tip.inventory_tick",
        "mappet.gui.items.trigger_tip.held_tick",
        "mappet.gui.items.trigger_tip.swing"
    };
    private static final int TRIGGER_CARDS = 8;
    private static final String TRIGGER_UNSUPPORTED_KEY = "mappet.gui.tools.trigger.swing";
    private static final String[][] TRIGGER_CHIPS = {
        {"x", "y", "z", "world", "entity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack", "direction", "blockstate"},
        {"x", "y", "z", "world", "entity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack", "blockstate"},
        {"x", "y", "z", "world", "entity", "sourceentity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack", "slot"},
        {"x", "y", "z", "world", "entity", "itemstack", "slot"},
        {"x", "y", "z", "world", "entity", "itemstack"}
    };

    private static List<String> ALL_BLOCK_IDS;
    private static List<String> ALL_ITEM_IDS;

    private CustomItemData data;
    private boolean editable;
    private boolean loading;
    private Runnable saveCallback;
    private NbtCompound lastSavedTag;
    private NbtCompound observedTag;
    private long lastChangeAt;
    private long lastCheckAt;
    private int activeTab = TAB_DISPLAY;

    private final ToolTabStrip tabStrip;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];

    /* Display */
    private final GuiItemPreviewElement preview;
    private final GuiLabel previewItemId;
    private final GuiButtonElement modelButton;
    private final GuiButtonElement textureButton;
    private final GuiToggleElement glowToggle;
    private final GuiElement extraInfoList;
    private final GuiButtonElement addExtraInfoButton;

    /* Properties */
    private final GuiTextElement name;
    private final GuiButtonElement toolTypeButton;
    private final GuiButtonElement creativeTabButton;
    private final GuiButtonElement toolTierButton;
    private final GuiButtonElement dropConditionButton;
    private final GuiTrackpadElement destroySpeed;
    private final GuiTrackpadElement enchantability;
    private final GuiTrackpadElement attackDamage;
    private final GuiTrackpadElement attackSpeed;
    private final GuiTrackpadElement durability;
    private final GuiLabel repairEmptyLabel;
    private final GuiElement repairList;
    private final GuiButtonElement addRepairButton;
    private final GuiButtonElement blockingModelButton;
    private final GuiLabel effectiveEmptyLabel;
    private final GuiElement effectiveList;
    private final GuiButtonElement addEffectiveButton;
    private final GuiToggleElement fireResistantToggle;
    private final GuiToggleElement staysInCraftingGridToggle;
    private final GuiToggleElement damageOnCraftingToggle;

    /* Triggers */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    public GuiToolEditor(MinecraftClient mc)
    {
        super(mc);

        int header = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.tabStrip = new ToolTabStrip(mc, TAB_KEYS, this::selectTab);
        this.tabStrip.flex().relative(this).xy(4, 2).w(1F, -8).h(20);

        for (int i = 0; i < TAB_KEYS.length; i++)
        {
            this.tabScrolls[i] = new GuiScrollElement(mc);
            this.tabScrolls[i].flex().relative(this).xy(4, 26).w(1F, -8).h(1F, -30)
                .column(5).stretch().vertical().scroll().padding(10);
            this.tabScrolls[i].scroll.scrollSpeed *= 2;
            this.tabScrolls[i].setVisible(i == this.activeTab);
            this.add(this.tabScrolls[i]);
        }

        this.add(this.tabStrip);

        /* Display */
        this.preview = new GuiItemPreviewElement(mc, this::previewStack);
        this.previewItemId = Elements.label(IKey.str("")).color(0x999999);
        this.modelButton = new GuiButtonElement(mc, this.modelLabel(), b -> this.openModelPicker());
        this.textureButton = new GuiButtonElement(mc, this.textureLabel(), b -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.items.texture_tooltip"));
        this.glowToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.tools.glow"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.glow = b.isToggled();
            }
        });
        this.extraInfoList = new GuiElement(mc);
        this.extraInfoList.flex().column(3).vertical().stretch();
        this.addExtraInfoButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.tools.extra_add"), b ->
        {
            if (this.data != null && this.editable)
            {
                this.data.extraInfo.add("");
                this.rebuildExtraInfoList();
            }
        });

        /* Properties */
        this.name = new GuiTextElement(mc, 1000, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.name = text == null ? "" : text;
            }
        });
        this.toolTypeButton = new GuiButtonElement(mc, this.toolTypeLabel(), b ->
            this.openChoiceMenu(this.currentToolType(), TOOL_TYPES,
                value -> IKey.lang("mappet.gui.items.tool_type." + value), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.toolType = value;
                        b.label = this.toolTypeLabel();
                    }
                }));
        this.creativeTabButton = new GuiButtonElement(mc, this.creativeTabLabel(), b -> this.openCreativeTabSelector());
        this.toolTierButton = new GuiButtonElement(mc, this.toolTierLabel(), b ->
            this.openChoiceMenu(this.currentToolTier(), CustomItemData.TOOL_TIERS,
                value -> IKey.lang("mappet.gui.items.tool_tier." + value), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.toolTier = value;
                        b.label = this.toolTierLabel();
                    }
                }));
        this.dropConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.dropCondition));
        this.destroySpeed = trackpad(0, 1000, false, v ->
        {
            if (this.data != null) this.data.destroySpeed = Math.max(0D, v);
        });
        this.enchantability = trackpad(0, 1000, true, v ->
        {
            if (this.data != null) this.data.enchantability = clampInt(v, 0, 1000);
        });
        this.attackDamage = trackpad(-1000, 1000, false, v ->
        {
            if (this.data != null) this.data.attackDamage = Math.max(-1000D, Math.min(1000D, v));
        });
        this.attackSpeed = trackpad(0, 100, false, v ->
        {
            if (this.data != null) this.data.attackSpeed = Math.max(0D, Math.min(100D, v));
        });
        this.attackSpeed.increment(0.1);
        this.durability = trackpad(0, 1000000, true, v ->
        {
            if (this.data != null) this.data.durability = clampInt(v, 0, 1000000);
        });
        this.repairEmptyLabel = Elements.label(IKey.lang("mappet.gui.tools.repair_empty")).color(0x999999);
        this.repairList = new GuiElement(mc);
        this.repairList.flex().column(3).vertical().stretch();
        this.addRepairButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.tools.repair_add"),
            b -> this.openRepairItemPicker());
        this.blockingModelButton = new GuiButtonElement(mc, this.blockingModelLabel(), b ->
            this.openChoiceMenu(this.currentBlockingModel(), CustomItemData.BLOCKING_MODELS,
                value -> IKey.lang("mappet.gui.items.blocking." + value), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.blockingModel = value;
                        b.label = this.blockingModelLabel();
                    }
                }));
        this.effectiveEmptyLabel = Elements.label(IKey.lang("mappet.gui.tools.effective_empty")).color(0x999999);
        this.effectiveList = new GuiElement(mc);
        this.effectiveList.flex().column(3).vertical().stretch();
        this.addEffectiveButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.tools.effective_add"),
            b -> this.openEffectiveBlockPicker());
        this.fireResistantToggle = toggle("mappet.gui.tools.fire_resistant", value ->
        {
            if (this.data != null) this.data.fireResistant = value;
        });
        this.staysInCraftingGridToggle = toggle("mappet.gui.tools.stays_crafting", value ->
        {
            if (this.data != null) this.data.staysInCraftingGrid = value;
        });
        this.damageOnCraftingToggle = toggle("mappet.gui.tools.damage_crafting", value ->
        {
            if (this.data != null) this.data.damageOnCrafting = value;
        });

        /* Triggers */
        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc).onClose(this::updateTriggerLabels);
        }

        this.buildTabs(header);
        this.selectTab(TAB_DISPLAY);
        this.setVisible(false);
    }

    private GuiTrackpadElement trackpad(double min, double max, boolean integer, java.util.function.DoubleConsumer setter)
    {
        GuiTrackpadElement element = new GuiTrackpadElement(this.mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                setter.accept(v);
            }
        });

        element.limit(min, max);

        if (integer)
        {
            element.integer();
        }

        return element;
    }

    private GuiToggleElement toggle(String key, Consumer<Boolean> setter)
    {
        return new GuiToggleElement(this.mc, IKey.lang(key), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                setter.accept(b.isToggled());
            }
        });
    }

    private static int clampInt(double value, int min, int max)
    {
        return Math.max(min, Math.min(max, (int) Math.round(value)));
    }

    private GuiElement group(String titleKey, int header, GuiElement... children)
    {
        Panel panel = new Panel(this.mc);

        panel.flex().column(4).vertical().stretch().padding(8);
        panel.add(Elements.label(IKey.lang(titleKey)).color(0xffffff).background(header));

        for (GuiElement child : children)
        {
            panel.add(child);
        }

        return panel;
    }

    private GuiLabel label(String key)
    {
        return Elements.label(IKey.lang(key)).color(0xcccccc);
    }

    private GuiElement twoColumn(String leftKey, GuiElement left, String rightKey, GuiElement right)
    {
        left.flex().h(20);
        right.flex().h(20);
        return Elements.row(this.mc, 8,
            Elements.column(this.mc, 2, this.label(leftKey), left),
            Elements.column(this.mc, 2, this.label(rightKey), right)).marginTop(3);
    }

    private void buildTabs(int header)
    {
        /* Display */
        GuiScrollElement display = this.tabScrolls[TAB_DISPLAY];
        this.preview.flex().h(140);
        this.modelButton.flex().h(20);
        this.textureButton.flex().h(20);
        this.glowToggle.flex().h(20);
        this.addExtraInfoButton.flex().h(20);

        display.add(this.group("mappet.gui.tools.section_model", header,
            this.preview,
            this.previewItemId.marginTop(2),
            this.label("mappet.gui.tools.model").marginTop(3),
            this.modelButton,
            this.label("mappet.gui.tools.texture").marginTop(3),
            this.textureButton).marginTop(2));
        display.add(this.group("mappet.gui.tools.section_glow", header,
            this.glowToggle).marginTop(6));
        display.add(this.group("mappet.gui.tools.section_extra_info", header,
            this.extraInfoList,
            this.addExtraInfoButton.marginTop(2)).marginTop(6));

        /* Properties */
        GuiScrollElement properties = this.tabScrolls[TAB_PROPERTIES];
        this.name.flex().h(20);
        this.toolTypeButton.flex().h(20);
        this.creativeTabButton.flex().h(20);
        this.toolTierButton.flex().h(20);
        this.dropConditionButton.flex().h(20);
        this.destroySpeed.flex().h(20);
        this.enchantability.flex().h(20);
        this.attackDamage.flex().h(20);
        this.attackSpeed.flex().h(20);
        this.durability.flex().h(20);
        this.addRepairButton.flex().h(20);
        this.blockingModelButton.flex().h(20);
        this.addEffectiveButton.flex().h(20);
        this.fireResistantToggle.flex().h(20);
        this.staysInCraftingGridToggle.flex().h(20);
        this.damageOnCraftingToggle.flex().h(20);

        properties.add(this.group("mappet.gui.tools.section_general", header,
            this.label("mappet.gui.tools.name"), this.name,
            this.label("mappet.gui.tools.type").marginTop(3), this.toolTypeButton,
            this.label("mappet.gui.tools.creative_tabs").marginTop(3), this.creativeTabButton,
            this.label("mappet.gui.tools.tier").marginTop(3), this.toolTierButton,
            this.label("mappet.gui.tools.drop_condition").marginTop(3), this.dropConditionButton).marginTop(2));

        properties.add(this.group("mappet.gui.tools.section_stats", header,
            this.twoColumn("mappet.gui.tools.efficiency", this.destroySpeed,
                "mappet.gui.tools.enchantability", this.enchantability),
            this.twoColumn("mappet.gui.tools.attack_damage", this.attackDamage,
                "mappet.gui.tools.attack_speed", this.attackSpeed),
            this.label("mappet.gui.tools.durability").marginTop(3),
            this.durability).marginTop(6));

        properties.add(this.group("mappet.gui.tools.section_repair", header,
            this.repairEmptyLabel,
            this.repairList.marginTop(1),
            this.addRepairButton.marginTop(2)).marginTop(6));

        properties.add(this.group("mappet.gui.tools.section_blocking", header,
            this.blockingModelButton).marginTop(6));

        properties.add(this.group("mappet.gui.tools.section_effective", header,
            this.effectiveEmptyLabel,
            this.effectiveList.marginTop(1),
            this.addEffectiveButton.marginTop(2)).marginTop(6));

        properties.add(this.group("mappet.gui.tools.section_special", header,
            this.fireResistantToggle,
            this.staysInCraftingGridToggle.marginTop(1),
            this.damageOnCraftingToggle.marginTop(1)).marginTop(6));

        /* Triggers */
        GuiScrollElement triggers = this.tabScrolls[TAB_TRIGGERS];
        final int columns = 3;

        triggers.add(this.label("mappet.gui.items.triggers_hint"));

        for (int start = 0; start < TRIGGER_CARDS; start += columns)
        {
            GuiElement row = new GuiElement(this.mc);
            row.flex().h(88);

            for (int col = 0; col < columns; col++)
            {
                int index = start + col;

                if (index >= TRIGGER_CARDS)
                {
                    break;
                }

                GuiElement card = index < TRIGGER_LABELS.length
                    ? new TriggerCard(this.mc, index) : new UnsupportedCard(this.mc);
                card.flex().relative(row).x(col / (float) columns, 2).y(0).w(1F / columns, -6).h(88);
                row.add(card);
            }

            triggers.add(row.marginTop(start == 0 ? 3 : 6));
        }
    }

    private void selectTab(int index)
    {
        if (index < 0 || index >= TAB_KEYS.length)
        {
            return;
        }

        this.activeTab = index;
        this.tabStrip.setActive(index);

        for (int i = 0; i < TAB_KEYS.length; i++)
        {
            this.tabScrolls[i].setVisible(i == index);
        }

        this.tabScrolls[index].scroll.scrollTo(0);
        this.resize();
    }

    public GuiToolEditor setSaveCallback(Runnable saveCallback)
    {
        this.saveCallback = saveCallback;

        return this;
    }

    public void setData(CustomItemData data, boolean editable)
    {
        this.data = data;
        this.editable = data != null && editable;
        this.setVisible(data != null);

        if (data == null)
        {
            return;
        }

        this.loading = true;

        this.modelButton.label = this.modelLabel();
        this.textureButton.label = this.textureLabel();
        this.glowToggle.toggled(data.glow);
        this.name.setText(data.name == null ? "" : data.name);
        this.toolTypeButton.label = this.toolTypeLabel();
        this.creativeTabButton.label = this.creativeTabLabel();
        this.toolTierButton.label = this.toolTierLabel();
        this.destroySpeed.setValue(data.destroySpeed);
        this.enchantability.setValue(data.enchantability);
        this.attackDamage.setValue(data.attackDamage);
        this.attackSpeed.setValue(data.attackSpeed);
        this.durability.setValue(data.durability);
        this.blockingModelButton.label = this.blockingModelLabel();
        this.fireResistantToggle.toggled(data.fireResistant);
        this.staysInCraftingGridToggle.toggled(data.staysInCraftingGrid);
        this.damageOnCraftingToggle.toggled(data.damageOnCrafting);

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updateConditionButtons();
        this.updateTriggerLabels();
        this.updatePreviewInfo();
        this.rebuildExtraInfoList();
        this.rebuildRepairList();
        this.rebuildEffectiveList();

        this.loading = false;
        this.resetSaveTracking();
        this.selectTab(this.activeTab);
    }

    private void resetSaveTracking()
    {
        NbtCompound tag = this.data == null ? null : this.data.serializeNBT();

        this.observedTag = tag;
        this.lastSavedTag = tag;
        this.lastChangeAt = 0L;
        this.lastCheckAt = 0L;
    }

    private void autoSaveTick()
    {
        if (this.data == null || !this.editable || this.saveCallback == null)
        {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - this.lastCheckAt < 150L)
        {
            return;
        }

        this.lastCheckAt = now;
        NbtCompound current = this.data.serializeNBT();

        if (this.observedTag == null || !current.equals(this.observedTag))
        {
            this.observedTag = current;
            this.lastChangeAt = now;
            return;
        }

        if (this.lastSavedTag != null && !current.equals(this.lastSavedTag) && now - this.lastChangeAt >= 400L)
        {
            this.lastSavedTag = current;
            this.saveCallback.run();
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.data != null)
        {
            this.autoSaveTick();
            super.draw(context);
        }
    }

    /* Display */

    private String effectiveRegistryId()
    {
        if (this.data == null)
        {
            return "";
        }

        String id = this.data.registryId;

        if ((id == null || id.isEmpty()) && this.data.getId() != null && Mappet.customItems != null)
        {
            CustomItemData synced = Mappet.customItems.getDefinition(this.data.getId());

            if (synced != null && synced.registryId != null)
            {
                id = synced.registryId;
            }
        }

        return id == null ? "" : id;
    }

    private ItemStack previewStack()
    {
        String registryId = this.effectiveRegistryId();

        if (registryId.isEmpty() || Mappet.customItems == null)
        {
            return ItemStack.EMPTY;
        }

        Item item = Mappet.customItems.getItemInstance(registryId);

        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void updatePreviewInfo()
    {
        String registryId = this.effectiveRegistryId();
        this.previewItemId.label = IKey.str(registryId.isEmpty() ? ""
            : CustomContentHelper.customItemIdentifier(registryId).toString());
    }

    private IKey textureLabel()
    {
        String texture = this.data == null || this.data.texture == null || this.data.texture.isEmpty()
            ? I18n.translate("mappet.gui.items.texture_default") : this.data.texture;

        return IKey.str(I18n.translate("mappet.gui.tools.texture_button", texture));
    }

    private void openTexturePicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            if (this.data != null)
            {
                this.data.texture = texture == null ? "" : texture.toString();
                this.textureButton.label = this.textureLabel();
            }
        }, CustomBlockTextures.getAvailableForItems());
        Identifier current = this.data.texture == null || this.data.texture.isEmpty()
            ? null : Identifier.tryParse(this.data.texture);

        overlay.set(current);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private String modelLabelText()
    {
        if (this.data == null)
        {
            return I18n.translate("mappet.gui.tools.model_normal");
        }

        if ("custom".equals(this.data.modelType) && this.data.model != null && !this.data.model.isEmpty())
        {
            return "JSON: " + this.data.model;
        }

        return I18n.translate("tool".equals(this.data.modelType)
            ? "mappet.gui.tools.model_normal" : "mappet.gui.tools.model_flat");
    }

    private IKey modelLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.tools.model_button", this.modelLabelText()));
    }

    private void openModelPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String normal = I18n.translate("mappet.gui.tools.model_normal");
        String flat = I18n.translate("mappet.gui.tools.model_flat");
        List<String> labels = new ArrayList<String>();

        labels.add(normal);
        labels.add(flat);

        for (String model : CustomBlockTextures.getModels())
        {
            labels.add("JSON: " + model);
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.tools.model_picker"), false, labels, value ->
        {
            if (value == null || value.isEmpty() || this.data == null)
            {
                return;
            }

            if (value.equals(normal))
            {
                this.data.modelType = "tool";
                this.data.model = "";
            }
            else if (value.equals(flat))
            {
                this.data.modelType = "normal";
                this.data.model = "";
            }
            else if (value.startsWith("JSON: "))
            {
                String path = value.substring("JSON: ".length());
                this.data.modelType = "custom";
                this.data.model = path;

                if (this.data.texture == null || this.data.texture.isEmpty()
                    || CustomItemData.DEFAULT_TEXTURE.equals(this.data.texture))
                {
                    Identifier linked = CustomBlockTextures.getModelTexture(path);

                    if (linked != null)
                    {
                        this.data.texture = linked.toString();
                        this.textureButton.label = this.textureLabel();
                    }
                }
            }

            this.modelButton.label = this.modelLabel();
        });

        overlay.set(this.modelLabelText());
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void rebuildExtraInfoList()
    {
        this.extraInfoList.removeAll();

        if (this.data == null)
        {
            return;
        }

        for (int i = 0; i < this.data.extraInfo.size(); i++)
        {
            final int index = i;
            GuiElement row = new GuiElement(this.mc);
            GuiTextElement field = new GuiTextElement(this.mc, 256, text ->
            {
                if (this.data != null && index < this.data.extraInfo.size())
                {
                    this.data.extraInfo.set(index, text == null ? "" : text);
                }
            });

            row.flex().h(20);
            field.setText(this.data.extraInfo.get(i) == null ? "" : this.data.extraInfo.get(i));
            field.flex().relative(row).xy(0, 0).w(1F, -22).h(20);

            GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
            {
                if (this.data != null && index < this.data.extraInfo.size())
                {
                    this.data.extraInfo.remove(index);
                    this.rebuildExtraInfoList();
                }
            });

            remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
            row.add(field, remove);
            this.extraInfoList.add(row);
        }

        this.resize();
    }

    /* Properties */

    private String currentToolType()
    {
        return this.data == null ? "pickaxe" : CustomItemData.normalizeToolType(this.data.toolType);
    }

    private IKey toolTypeLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.tools.type_button",
            I18n.translate("mappet.gui.items.tool_type." + this.currentToolType())));
    }

    private String currentToolTier()
    {
        return this.data == null ? "WOOD" : CustomItemData.normalizeToolTier(this.data.toolTier);
    }

    private IKey toolTierLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.tools.tier_button",
            I18n.translate("mappet.gui.items.tool_tier." + this.currentToolTier())));
    }

    private String currentBlockingModel()
    {
        return this.data == null ? "none" : CustomItemData.normalizeBlockingModel(this.data.blockingModel);
    }

    private IKey blockingModelLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.tools.blocking_button",
            I18n.translate("mappet.gui.items.blocking." + this.currentBlockingModel())));
    }

    private IKey creativeTabLabel()
    {
        String summary = this.data == null ? "" : CustomContentHelper.creativeTabsSummary(this.data.creativeTabs);

        return IKey.str(I18n.translate("mappet.gui.tools.creative_tabs_button",
            summary.isEmpty() ? I18n.translate("mappet.gui.blocks.creative_tab_none") : summary));
    }

    private void openCreativeTabSelector()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiCreativeTabsOverlayPanel overlay = new GuiCreativeTabsOverlayPanel(this.mc, this.data.creativeTabs, tabs ->
        {
            if (this.data != null && this.editable)
            {
                this.data.creativeTabs.clear();
                this.data.creativeTabs.addAll(tabs);
                this.creativeTabButton.label = this.creativeTabLabel();
            }
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.42F, 0.72F);
    }

    private List<String> repairEntries()
    {
        List<String> entries = new ArrayList<String>();

        if (this.data == null || this.data.repairItems == null || this.data.repairItems.isEmpty())
        {
            return entries;
        }

        for (String raw : this.data.repairItems.split(",", -1))
        {
            entries.add(raw.trim());
        }

        return entries;
    }

    private void saveRepairEntries(List<String> entries)
    {
        if (this.data != null)
        {
            this.data.repairItems = String.join(",", entries);
        }
    }

    private static List<String> allItemIds()
    {
        if (ALL_ITEM_IDS == null)
        {
            List<String> ids = new ArrayList<String>();

            for (Item item : Registries.ITEM)
            {
                if (item != Items.AIR)
                {
                    ids.add(Registries.ITEM.getId(item).toString());
                }
            }

            Collections.sort(ids);
            ALL_ITEM_IDS = Collections.unmodifiableList(ids);
        }

        return ALL_ITEM_IDS;
    }

    private void openRepairItemPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.tools.repair_picker"), false, allItemIds(), value ->
        {
            if (this.data != null && value != null && !value.isEmpty())
            {
                List<String> entries = this.repairEntries();

                if (!entries.contains(value))
                {
                    entries.add(value);
                    this.saveRepairEntries(entries);
                    this.rebuildRepairList();
                }
            }
        });

        overlay.set("");
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void rebuildRepairList()
    {
        this.repairList.removeAll();

        if (this.data == null)
        {
            return;
        }

        List<String> entries = this.repairEntries();
        this.repairEmptyLabel.setVisible(entries.isEmpty());

        for (int i = 0; i < entries.size(); i++)
        {
            final int index = i;
            final String id = entries.get(i);
            GuiElement row = new GuiElement(this.mc);
            GuiSlotElement slot = new GuiSlotElement(this.mc, 0, stack ->
            {
                if (this.data == null || !this.editable)
                {
                    return;
                }

                List<String> current = this.repairEntries();

                if (index >= current.size())
                {
                    return;
                }

                String value = stack == null || stack.isEmpty() ? ""
                    : Registries.ITEM.getId(stack.getItem()).toString();

                if (value.isEmpty())
                {
                    current.remove(index);
                }
                else
                {
                    current.set(index, value);
                }

                this.saveRepairEntries(current);
                this.rebuildRepairList();
            });

            row.flex().h(24);
            slot.flex().relative(row).xy(0, 0).wh(24, 24);
            slot.inventory.flex().wh(220, 150);
            slot.setStack(itemStackFor(id));

            GuiLabel label = Elements.label(IKey.str(id.isEmpty()
                ? I18n.translate("mappet.gui.tools.repair_pick") : id)).color(0xffffff);
            label.flex().relative(row).xy(30, 7).w(1F, -50).h(9);

            GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
            {
                if (this.data != null && this.editable)
                {
                    List<String> current = this.repairEntries();

                    if (index < current.size())
                    {
                        current.remove(index);
                        this.saveRepairEntries(current);
                        this.rebuildRepairList();
                    }
                }
            });
            remove.tooltip(IKey.lang("mappet.gui.tools.repair_remove"));
            remove.flex().relative(row).x(1F, -18).y(2).wh(18, 18);
            row.add(slot, label, remove);
            this.repairList.add(row);
        }

        this.resize();
    }

    private void rebuildEffectiveList()
    {
        this.effectiveList.removeAll();

        if (this.data == null)
        {
            return;
        }

        this.effectiveEmptyLabel.setVisible(this.data.effectiveBlocks.isEmpty());

        for (int i = 0; i < this.data.effectiveBlocks.size(); i++)
        {
            final int index = i;
            final String id = this.data.effectiveBlocks.get(i);
            GuiElement row = new GuiElement(this.mc);
            GuiLabel label = Elements.label(IKey.str(blockDisplayName(id))).color(0xffffff);
            GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
            {
                if (this.data != null && this.editable && index < this.data.effectiveBlocks.size())
                {
                    this.data.effectiveBlocks.remove(index);
                    this.rebuildEffectiveList();
                }
            });

            row.flex().h(18);
            label.flex().relative(row).xy(0, 4).w(1F, -22).h(9);
            remove.flex().relative(row).x(1F, -18).y(0).wh(18, 18);
            row.add(label, remove);
            this.effectiveList.add(row);
        }

        this.resize();
    }

    private static String blockDisplayName(String id)
    {
        Identifier location = Identifier.tryParse(id);

        if (location == null)
        {
            return id;
        }

        Block block = Registries.BLOCK.get(location);

        if (block == null || block == Blocks.AIR)
        {
            return id;
        }

        return block.getName().getString() + " (" + id + ")";
    }

    private static List<String> allBlockIds()
    {
        if (ALL_BLOCK_IDS == null)
        {
            List<String> ids = new ArrayList<String>();

            for (Block block : Registries.BLOCK)
            {
                if (block != Blocks.AIR)
                {
                    ids.add(Registries.BLOCK.getId(block).toString());
                }
            }

            Collections.sort(ids);
            ALL_BLOCK_IDS = Collections.unmodifiableList(ids);
        }

        return ALL_BLOCK_IDS;
    }

    private void openEffectiveBlockPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.tools.effective_picker"), false, allBlockIds(), value ->
        {
            if (this.data != null && value != null && !value.isEmpty()
                && !this.data.effectiveBlocks.contains(value))
            {
                this.data.effectiveBlocks.add(value);
                this.rebuildEffectiveList();
            }
        });

        overlay.set("");
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private IKey conditionLabel(String key, Condition condition)
    {
        String value = condition == null || condition.blocks.isEmpty()
            ? I18n.translate("mappet.gui.blocks.condition_default")
            : I18n.translate("mappet.gui.blocks.condition_count", condition.blocks.size());

        return IKey.str(I18n.translate(key, value));
    }

    private void updateConditionButtons()
    {
        this.dropConditionButton.label = this.conditionLabel("mappet.gui.tools.drop_condition_button",
            this.data == null ? null : this.data.dropCondition);
    }

    private void openConditionEditor(Condition condition)
    {
        if (this.data == null || !this.editable || condition == null)
        {
            return;
        }

        GuiConditionOverlayPanel overlay = new GuiConditionOverlayPanel(this.mc, condition)
        {
            @Override
            public void onClose()
            {
                super.onClose();
                GuiToolEditor.this.updateConditionButtons();
            }
        };

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
    }

    private static ItemStack itemStackFor(String itemId)
    {
        if (itemId == null || itemId.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        Identifier id = Identifier.tryParse(itemId);

        if (id == null)
        {
            return ItemStack.EMPTY;
        }

        Item item = Registries.ITEM.get(id);

        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void openChoiceMenu(String current, String[] options, Function<String, IKey> labeler, Consumer<String> setter)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

        for (String option : options)
        {
            IKey label = labeler.apply(option);
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    setter.accept(option);
                }
            };

            if (option.equals(current))
            {
                menu.action(Icons.SAVED, label, action);
            }
            else
            {
                menu.action(label, action);
            }
        }

        GuiContext context = GuiBase.getCurrent();

        if (context != null && !context.hasContextMenu())
        {
            context.setContextMenu(menu);
        }
    }

    /* Triggers */

    private Trigger triggerFor(int index)
    {
        if (this.data == null)
        {
            return null;
        }

        return switch (index)
        {
            case 0 -> this.data.triggerUse;
            case 1 -> this.data.triggerUseOnBlock;
            case 2 -> this.data.triggerCrafted;
            case 3 -> this.data.triggerBlockBroken;
            case 4 -> this.data.triggerHitEntity;
            case 5 -> this.data.triggerInventoryTick;
            case 6 -> this.data.triggerHeldTick;
            case 7 -> this.data.triggerSwing;
            default -> null;
        };
    }

    private void updateTriggerLabels()
    {
        /* Trigger buttons update their own "Edit actions (N)" label. */
    }

    private static int chipColor(String chip)
    {
        switch (chip)
        {
            case "x":
            case "y":
            case "z":
                return 0xFF5B3E73;
            case "world":
                return 0xFF2F6B46;
            case "block":
            case "blockstate":
            case "state_*":
                return 0xFF475E36;
            case "player":
            case "entity":
            case "sourceentity":
                return 0xFF7A5128;
            case "hand":
            case "face":
            case "direction":
                return 0xFF2B5F7A;
            default:
                return 0xFF444C56;
        }
    }

    private void drawTriggerChips(GuiContext context, int index, int startX, int startY, int maxWidth, int maxY)
    {
        if (index < 0 || index >= TRIGGER_CHIPS.length)
        {
            return;
        }

        String[] chips = TRIGGER_CHIPS[index];
        int cx = startX;
        int cy = startY;

        for (String chip : chips)
        {
            int cw = this.font.getWidth(chip) + 8;

            if (cx + cw > startX + maxWidth)
            {
                cx = startX;
                cy += 11;
            }

            if (cy + 10 > maxY)
            {
                break;
            }

            int color = chipColor(chip);

            GuiDraw.drawRect(cx, cy, cx + cw, cy + 10, 0xFF11161C);
            GuiDraw.drawRect(cx + 1, cy + 1, cx + cw - 1, cy + 9, color);
            context.drawContext.drawTextWithShadow(this.font, chip, cx + 4, cy + 1, 0xfff0f0f0);
            cx += cw + 3;
        }
    }

    private class TriggerCard extends GuiElement
    {
        private final int index;

        TriggerCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiToolEditor.this.triggerElements[index];
            trigger.flex().relative(this).x(6).y(1F, -24).w(1F, -12).h(20);
            this.tooltip(IKey.lang(TRIGGER_TIP_KEYS[index]));
            this.add(trigger);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (w <= 0 || h <= 0)
            {
                return;
            }

            boolean hover = this.area.isInside(context);
            int primary = McLib.primaryColor.get() & 0xffffff;
            int border = hover ? (0xFF000000 | primary) : 0xFF2E353F;

            context.drawContext.fill(x, y, x + w, y + h, hover ? 0xFF141A21 : 0xFF0D1116);
            GuiDraw.drawRect(x, y, x + w, y + 1, border);
            GuiDraw.drawRect(x, y + h - 1, x + w, y + h, border);
            GuiDraw.drawRect(x, y, x + 1, y + h, border);
            GuiDraw.drawRect(x + w - 1, y, x + w, y + h, border);

            String title = I18n.translate(TRIGGER_LABELS[this.index]);
            int titleHeight = GuiDraw.drawMultiText(this.font, title, x + 6, y + 5, 0xffffff,
                Math.max(20, w - 12), 10);
            this.drawChips(context, x + 6, y + 5 + titleHeight + 3, w - 12, y + h - 27);
            super.draw(context);
        }

        private void drawChips(GuiContext context, int startX, int startY, int maxWidth, int maxY)
        {
            GuiToolEditor.this.drawTriggerChips(context, this.index, startX, startY, maxWidth, maxY);
        }
    }

    private class UnsupportedCard extends GuiElement
    {
        UnsupportedCard(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (w <= 0 || h <= 0)
            {
                return;
            }

            context.drawContext.fill(x, y, x + w, y + h, 0xFF090B0E);
            GuiDraw.drawRect(x, y, x + w, y + 1, 0xFF23272D);
            GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF23272D);
            GuiDraw.drawRect(x, y, x + 1, y + h, 0xFF23272D);
            GuiDraw.drawRect(x + w - 1, y, x + w, y + h, 0xFF23272D);

            String title = I18n.translate(TRIGGER_UNSUPPORTED_KEY);
            int titleHeight = GuiDraw.drawMultiText(this.font, title, x + 6, y + 5, 0xFF777777,
                Math.max(20, w - 12), 10);
            GuiToolEditor.this.drawTriggerChips(context, 7, x + 6, y + 5 + titleHeight + 3, w - 12, y + h - 19);
            context.drawContext.drawTextWithShadow(this.font, I18n.translate("mappet.gui.tools.trigger_unsupported"),
                x + 6, y + h - 15, 0xFF666666);
        }
    }

    /** Tab strip with scaled titles and a primary-color underline. */
    private static class ToolTabStrip extends GuiElement
    {
        private final String[] keys;
        private final java.util.function.IntConsumer callback;
        private int active;

        ToolTabStrip(MinecraftClient mc, String[] keys, java.util.function.IntConsumer callback)
        {
            super(mc);

            this.keys = keys;
            this.callback = callback;
        }

        void setActive(int active)
        {
            this.active = active;
        }

        private int tabWidth()
        {
            return Math.max(1, this.area.w / this.keys.length);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;
            int primary = McLib.primaryColor.get() & 0xffffff;

            GuiDraw.drawRect(x, y, x + w, y + h, 0xFF0C0E11);
            GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF2A2E35);

            int tabW = this.tabWidth();

            for (int i = 0; i < this.keys.length; i++)
            {
                int tx = x + i * tabW;
                int right = i == this.keys.length - 1 ? x + w : tx + tabW;
                boolean selected = i == this.active;
                boolean hover = context.mouseX >= tx && context.mouseX < right
                    && context.mouseY >= y && context.mouseY < y + h;

                if (selected)
                {
                    GuiDraw.drawRect(tx, y, right, y + h - 1, 0xFF1D1226);
                    GuiDraw.drawRect(tx, y + h - 3, right, y + h, primary);
                }
                else if (hover)
                {
                    GuiDraw.drawRect(tx, y, right, y + h - 1, 0xFF171A1F);
                }

                if (i > 0)
                {
                    GuiDraw.drawRect(tx, y + 5, tx + 1, y + h - 5, 0xFF22262C);
                }

                String label = I18n.translate(this.keys[i]);
                int available = Math.max(1, right - tx - 6);
                int labelWidth = Math.max(1, this.font.getWidth(label));
                float scale = Math.min(1F, available / (float) labelWidth);

                if (scale < 0.72F)
                {
                    label = this.font.trimToWidth(label, Math.max(1, (int) (available / 0.72F)));
                    labelWidth = Math.max(1, this.font.getWidth(label));
                    scale = Math.min(1F, available / (float) labelWidth);
                }

                int textWidth = Math.round(labelWidth * scale);
                int textX = tx + (right - tx - textWidth) / 2;
                int textY = y + Math.max(0, Math.round((h - 1 - this.font.fontHeight * scale) / 2F));
                int color = selected ? 0xFFFFFFFF : (hover ? 0xFFE6E8EB : 0xFF9AA0A6);

                GuiFacadeUi.drawText(context, this.font, label, textX, textY, color, selected, scale);
            }
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (this.area.isInside(context) && context.mouseButton == 0)
            {
                int index = (context.mouseX - this.area.x) / this.tabWidth();

                if (index >= 0 && index < this.keys.length)
                {
                    this.callback.accept(index);
                    return true;
                }
            }

            return false;
        }
    }

    private static class Panel extends GuiElement
    {
        Panel(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            int x = this.area.x;
            int y = this.area.y;
            int w = this.area.w;
            int h = this.area.h;

            if (w > 0 && h > 0)
            {
                GuiDraw.drawRect(x, y, x + w, y + h, 0xD90B0E12);
                GuiDraw.drawRect(x, y, x + w, y + 1, 0xFF2C333B);
                GuiDraw.drawRect(x, y + h - 1, x + w, y + h, 0xFF2C333B);
                GuiDraw.drawRect(x, y, x + 1, y + h, 0xFF2C333B);
                GuiDraw.drawRect(x + w - 1, y, x + w, y + h, 0xFF2C333B);
            }

            super.draw(context);
        }
    }
}
