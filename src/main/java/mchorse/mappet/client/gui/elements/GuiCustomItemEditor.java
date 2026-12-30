package mchorse.mappet.client.gui.elements;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.ItemStateDefinition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.MappetItemPicker;
import mchorse.mappet.client.gui.utils.MappetTexturePicker;
import mchorse.mappet.client.gui.utils.overlays.GuiCreativeTabsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStatePropertyOverlay;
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
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/**
 * Tabbed editor for custom items in Mappet's native McLib style. Sections are
 * grouped into two-column panels instead of MCreator's full-width rows.
 */
public class GuiCustomItemEditor extends GuiElement
{
    private static final int TAB_DISPLAY = 0;
    private static final int TAB_PROPERTIES = 1;
    private static final int TAB_FOOD = 2;
    private static final int TAB_ADVANCED = 3;
    private static final int TAB_STATES = 4;
    private static final int TAB_TRIGGERS = 5;
    private static final int TAB_TOOL_ARMOR = 6;

    private static final String[] TAB_KEYS = {
        "mappet.gui.items.tab.display",
        "mappet.gui.items.tab.properties",
        "mappet.gui.items.tab.food",
        "mappet.gui.items.tab.advanced",
        "mappet.gui.items.tab.states",
        "mappet.gui.items.tab.triggers",
        "mappet.gui.items.tab.tool_armor"
    };

    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.items.trigger.use",
        "mappet.gui.items.trigger.use_block",
        "mappet.gui.items.trigger.crafted",
        "mappet.gui.items.trigger.hit",
        "mappet.gui.items.trigger.inventory_tick",
        "mappet.gui.items.trigger.held_tick",
        "mappet.gui.items.trigger.stop_using",
        "mappet.gui.items.trigger.finish_using",
        "mappet.gui.items.trigger.projectile",
        "mappet.gui.items.trigger.dropped",
        "mappet.gui.items.trigger.block_broken",
        "mappet.gui.items.trigger.swing"
    };
    private static final String[] TRIGGER_TIP_KEYS = {
        "mappet.gui.items.trigger_tip.use",
        "mappet.gui.items.trigger_tip.use_block",
        "mappet.gui.items.trigger_tip.crafted",
        "mappet.gui.items.trigger_tip.hit",
        "mappet.gui.items.trigger_tip.inventory_tick",
        "mappet.gui.items.trigger_tip.held_tick",
        "mappet.gui.items.trigger_tip.stop_using",
        "mappet.gui.items.trigger_tip.finish_using",
        "mappet.gui.items.trigger_tip.projectile",
        "mappet.gui.items.trigger_tip.dropped",
        "mappet.gui.items.trigger_tip.block_broken",
        "mappet.gui.items.trigger_tip.swing"
    };
    private static final String[][] TRIGGER_CHIPS = {
        {"x", "y", "z", "world", "entity", "player", "hand", "item", "state_*"},
        {"x", "y", "z", "world", "block", "face", "player", "hand", "item", "state_*"},
        {"world", "player", "item", "state_*"},
        {"x", "y", "z", "world", "entity", "player", "item", "state_*"},
        {"world", "entity", "player", "slot", "item", "state_*"},
        {"world", "entity", "player", "slot", "item", "state_*"},
        {"x", "y", "z", "world", "entity", "player", "time", "item", "state_*"},
        {"x", "y", "z", "world", "entity", "player", "item", "state_*"},
        {"x", "y", "z", "world", "entity", "player", "projectile", "item", "state_*"},
        {"x", "y", "z", "world", "player", "item", "state_*"},
        {"x", "y", "z", "world", "block", "player", "item", "state_*"},
        {"x", "y", "z", "world", "entity", "player", "item", "state_*"}
    };

    private CustomItemData data;
    private boolean editable;
    private boolean loading;
    private Runnable saveCallback;
    private NbtCompound lastSavedTag;
    private NbtCompound observedTag;
    private long lastChangeAt;
    private long lastCheckAt;
    private int activeTab = TAB_DISPLAY;
    private int defaultTab = TAB_DISPLAY;
    private final List<GuiPairRow> pairRows = new ArrayList<GuiPairRow>();
    private final List<GuiWrappedNote> notes = new ArrayList<GuiWrappedNote>();

    private final GuiElement frame;
    private final GuiLabel titleLabel;
    private final TabStrip tabs;
    private final GuiElement content;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];

    /* Display tab */
    private final GuiItemPreviewElement preview;
    private final GuiLabel previewItemId;
    private final GuiButtonElement textureButton;
    private final GuiButtonElement modelButton;
    private final GuiToggleElement glowToggle;
    private final GuiElement extraInfoList;
    private final GuiButtonElement addExtraInfoButton;

    /* Properties tab */
    private final GuiTextElement name;
    private final GuiButtonElement rarityButton;
    private final GuiButtonElement creativeTabButton;
    private final GuiButtonElement animationButton;
    private final GuiTrackpadElement maxStackSize;
    private final GuiTrackpadElement enchantability;
    private final GuiTrackpadElement destroySpeed;
    private final GuiTrackpadElement attackDamage;
    private final GuiTrackpadElement durability;
    private final GuiTrackpadElement useDuration;
    private final GuiToggleElement fireResistantToggle;
    private final GuiToggleElement canDestroyAnyBlockToggle;
    private final GuiToggleElement staysInCraftingGridToggle;
    private final GuiToggleElement damageOnCraftingToggle;
    private final GuiSlotElement containerSlot;
    private final GuiInventoryElement containerInventory;

    /* Food tab */
    private final GuiToggleElement foodToggle;
    private final GuiTrackpadElement nutrition;
    private final GuiTrackpadElement saturation;
    private final GuiSlotElement eatingResultSlot;
    private final GuiInventoryElement eatingResultInventory;
    private final GuiToggleElement meatToggle;
    private final GuiToggleElement alwaysEdibleToggle;

    /* Advanced tab */
    private final GuiToggleElement inventoryToggle;
    private final GuiTrackpadElement inventorySize;
    private final GuiTrackpadElement inventoryStackSize;
    private final GuiToggleElement musicDiscToggle;
    private final GuiButtonElement discSoundButton;
    private final GuiTextElement discDescription;
    private final GuiTrackpadElement discLength;
    private final GuiTrackpadElement discComparator;
    private final GuiToggleElement rangedToggle;
    private final GuiButtonElement projectileButton;
    private final GuiToggleElement rangedNoAmmoToggle;
    private final GuiToggleElement rangedContinuousToggle;
    private final GuiToggleElement rangedPowerToggle;
    private final GuiButtonElement ammoConditionButton;

    /* Fuel, compost, dispenser */
    private final GuiToggleElement fuelToggle;
    private final GuiTrackpadElement fuelBurnTime;
    private final GuiButtonElement fuelConditionButton;
    private final GuiTrackpadElement compostChance;
    private final GuiToggleElement dispenserToggle;
    private final GuiButtonElement dispenseConditionButton;
    private final GuiTriggerElement dispenseAction;

    /* Tool and armor tab */
    private final GuiButtonElement toolTypeButton;
    private final GuiButtonElement toolTierButton;
    private final GuiTrackpadElement attackSpeed;
    private final GuiLabel repairEmptyLabel;
    private final GuiElement repairList;
    private final GuiButtonElement addRepairButton;
    private final GuiButtonElement blockingModelButton;
    private final GuiButtonElement armorSlotButton;
    private final GuiTrackpadElement armorPoints;
    private final GuiTrackpadElement armorToughness;
    private final GuiTrackpadElement armorKnockback;
    private final GuiButtonElement armorTexture1Button;
    private final GuiButtonElement armorTexture2Button;

    /* States tab */
    private final GuiButtonElement addStatePropertyButton;
    private final GuiButtonElement addStateDefinitionButton;
    private final GuiElement statePropertiesList;
    private final GuiElement stateDefinitionsList;
    private final GuiLabel stateSummary;

    /* Triggers tab */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    public GuiCustomItemEditor(MinecraftClient mc)
    {
        super(mc);

        int header = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        /* Display */
        this.preview = new GuiItemPreviewElement(mc, this::previewStack);
        this.previewItemId = Elements.label(IKey.str("")).color(0x999999);
        this.textureButton = new GuiButtonElement(mc, this.textureLabel(), b -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.items.texture_tooltip"));
        this.modelButton = new GuiButtonElement(mc, this.modelLabel(), b -> this.openModelPicker(null));
        this.modelButton.tooltip(IKey.lang("mappet.gui.items.model_tooltip"));
        this.glowToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.items.glow"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.glow = b.isToggled();
            }
        });
        this.glowToggle.tooltip(IKey.lang("mappet.gui.items.glow_tooltip"));
        this.extraInfoList = new GuiElement(mc);
        this.extraInfoList.flex().column(4).vertical().stretch();
        this.addExtraInfoButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.items.extra_info_add"), b ->
        {
            if (this.data != null && this.editable)
            {
                this.data.extraInfo.add("");
                this.rebuildExtraInfoList();
            }
        });

        /* Properties */
        this.name = new GuiTextElement(mc, 128, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.name = text == null ? "" : text;
                this.updateTitle();
            }
        });
        this.rarityButton = new GuiButtonElement(mc, this.rarityLabel(), b -> this.openRarityMenu());
        this.creativeTabButton = new GuiButtonElement(mc, this.creativeTabLabel(), b -> this.openCreativeTabSelector());
        this.animationButton = new GuiButtonElement(mc, this.animationLabel(), b -> this.openAnimationMenu());
        this.maxStackSize = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.maxStackSize = clampInt(v, 1, 64);
            }
        });
        this.maxStackSize.limit(1, 64).integer();
        this.enchantability = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.enchantability = clampInt(v, 0, 1000);
            }
        });
        this.enchantability.limit(0, 1000).integer();
        this.destroySpeed = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.destroySpeed = Math.max(0D, Math.min(1000D, v));
            }
        });
        this.destroySpeed.limit(0, 1000);
        this.attackDamage = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.attackDamage = Math.max(0D, Math.min(2048D, v));
            }
        });
        this.attackDamage.limit(0, 2048);
        this.durability = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.durability = clampInt(v, 0, 1000000);
            }
        });
        this.durability.limit(0, 1000000).integer();
        this.useDuration = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.useDuration = clampInt(v, 0, 72000);
            }
        });
        this.useDuration.limit(0, 72000).integer();
        this.fireResistantToggle = toggle("mappet.gui.items.fire_resistant", b -> this.data.fireResistant = b);
        this.canDestroyAnyBlockToggle = toggle("mappet.gui.items.destroy_any", b -> this.data.canDestroyAnyBlock = b);
        this.staysInCraftingGridToggle = toggle("mappet.gui.items.stay_in_grid", b -> this.data.staysInCraftingGrid = b);
        this.damageOnCraftingToggle = toggle("mappet.gui.items.damage_on_crafting", b -> this.data.damageOnCrafting = b);
        this.containerSlot = new GuiSlotElement(mc, 0, this::pickContainerItem);
        this.containerInventory = this.containerSlot.inventory;
        this.containerInventory.flex().wh(220, 150);
        this.containerSlot.tooltip(IKey.lang("mappet.gui.items.container_tooltip"));

        /* Food */
        this.foodToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.items.is_food"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.isFood = b.isToggled();
                this.updateFoodControls();
            }
        });
        this.nutrition = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.nutrition = clampInt(v, 0, 20);
            }
        });
        this.nutrition.limit(0, 20).integer();
        this.saturation = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.saturation = Math.max(0D, Math.min(20D, v));
            }
        });
        this.saturation.limit(0, 20);
        this.eatingResultSlot = new GuiSlotElement(mc, 0, this::pickEatingResult);
        this.eatingResultInventory = this.eatingResultSlot.inventory;
        this.eatingResultInventory.flex().wh(220, 150);
        this.eatingResultSlot.tooltip(IKey.lang("mappet.gui.items.eating_result_tooltip"));
        this.meatToggle = toggle("mappet.gui.items.is_meat", b -> this.data.isMeat = b);
        this.alwaysEdibleToggle = toggle("mappet.gui.items.always_edible", b -> this.data.alwaysEdible = b);

        /* Advanced */
        this.inventoryToggle = toggle("mappet.gui.items.inventory_enabled", b ->
        {
            this.data.inventoryEnabled = b;

            if (this.data.inventoryEnabled && this.data.maxStackSize != 1)
            {
                // Keep container items single-stackable so the inventory is not shared between copies.
                this.data.maxStackSize = 1;
                this.maxStackSize.setValue(1);
            }

            this.updateAdvancedControls();
        });
        this.inventorySize = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.inventorySize = clampInt(v, 9, 54);
            }
        });
        this.inventorySize.limit(9, 54).integer();
        this.inventoryStackSize = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.inventoryStackSize = clampInt(v, 1, 64);
            }
        });
        this.inventoryStackSize.limit(1, 64).integer();
        this.musicDiscToggle = toggle("mappet.gui.items.is_music_disc", b -> this.data.isMusicDisc = b);
        this.discSoundButton = new GuiButtonElement(mc, this.discSoundLabel(), b -> this.openDiscSoundPicker());
        this.discDescription = new GuiTextElement(mc, 256, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.discDescription = text == null ? "" : text;
            }
        });
        this.discLength = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.discLength = clampInt(v, 0, 720000);
            }
        });
        this.discLength.limit(0, 720000).integer();
        this.discComparator = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.discComparator = clampInt(v, 0, 15);
            }
        });
        this.discComparator.limit(0, 15).integer();
        this.rangedToggle = toggle("mappet.gui.items.ranged_enabled", b -> this.data.rangedEnabled = b);
        this.projectileButton = new GuiButtonElement(mc, this.projectileLabel(), b -> this.openProjectilePicker());
        this.rangedNoAmmoToggle = toggle("mappet.gui.items.ranged_no_ammo", b -> this.data.rangedNoAmmo = b);
        this.rangedContinuousToggle = toggle("mappet.gui.items.ranged_continuous", b -> this.data.rangedContinuous = b);
        this.rangedPowerToggle = toggle("mappet.gui.items.ranged_power_time", b -> this.data.rangedPowerByUseTime = b);
        this.ammoConditionButton = new GuiButtonElement(mc, this.ammoConditionLabel(), b ->
            this.openConditionEditor(this.data == null ? null : this.data.ammoCondition));

        /* Fuel, compost and dispenser */
        this.fuelToggle = toggle("mappet.gui.items.fuel_enabled", b ->
        {
            this.data.fuelEnabled = b;
            this.updateAdvancedControls();
        });
        this.fuelBurnTime = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.fuelBurnTime = clampInt(v, 0, 1000000);
            }
        });
        this.fuelBurnTime.limit(0, 1000000).integer();
        this.fuelConditionButton = new GuiButtonElement(mc,
            this.conditionLabel(this.data == null ? null : this.data.fuelCondition, "mappet.gui.items.condition_button"),
            b -> this.openConditionEditor(this.data == null ? null : this.data.fuelCondition));
        this.compostChance = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.compostChance = Math.max(0D, Math.min(1D, v));
            }
        });
        this.compostChance.limit(0, 1);
        this.dispenserToggle = toggle("mappet.gui.items.dispenser_enabled", b ->
        {
            this.data.dispenserEnabled = b;
            this.updateAdvancedControls();
        });
        this.dispenseConditionButton = new GuiButtonElement(mc,
            this.conditionLabel(this.data == null ? null : this.data.dispenseCondition, "mappet.gui.items.condition_button"),
            b -> this.openConditionEditor(this.data == null ? null : this.data.dispenseCondition));
        this.dispenseAction = new GuiTriggerElement(mc).onClose(this::updateTriggerLabels);

        /* Tool and armor */
        this.toolTypeButton = new GuiButtonElement(mc, this.toolTypeLabel(), b -> this.openToolTypeMenu());
        this.toolTierButton = new GuiButtonElement(mc, this.toolTierLabel(), b -> this.openToolTierMenu());
        this.attackSpeed = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.attackSpeed = Math.max(0D, Math.min(10D, v));
            }
        });
        this.attackSpeed.limit(0, 10);
        this.repairEmptyLabel = Elements.label(IKey.lang("mappet.gui.items.repair_empty")).color(0x999999);
        this.repairList = new GuiElement(mc);
        this.repairList.flex().column(3).vertical().stretch();
        this.addRepairButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.items.repair_add"),
            b -> this.openRepairItemPicker());
        this.blockingModelButton = new GuiButtonElement(mc, this.blockingModelLabel(), b -> this.openBlockingModelMenu());
        this.armorSlotButton = new GuiButtonElement(mc, this.armorSlotLabel(), b -> this.openArmorSlotMenu());
        this.armorPoints = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.armorPoints = clampInt(v, 0, 100);
            }
        });
        this.armorPoints.limit(0, 100).integer();
        this.armorToughness = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.armorToughness = Math.max(0D, Math.min(100D, v));
            }
        });
        this.armorToughness.limit(0, 100);
        this.armorKnockback = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.armorKnockback = Math.max(0D, Math.min(10D, v));
            }
        });
        this.armorKnockback.limit(0, 10);
        this.armorTexture1Button = new GuiButtonElement(mc, this.armorTextureLabel(1),
            b -> this.openArmorTexturePicker(1));
        this.armorTexture2Button = new GuiButtonElement(mc, this.armorTextureLabel(2),
            b -> this.openArmorTexturePicker(2));

        /* States */
        this.addStatePropertyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.items.states.add_property"),
            b -> this.openStatePropertyOverlay());
        this.addStateDefinitionButton = new GuiButtonElement(mc,
            IKey.lang("mappet.gui.items.states.add_definition"), b -> this.addStateDefinition());
        this.statePropertiesList = new GuiElement(mc);
        this.statePropertiesList.flex().column(4).vertical().stretch();
        this.stateDefinitionsList = new GuiElement(mc);
        this.stateDefinitionsList.flex().column(4).vertical().stretch();
        this.stateSummary = Elements.label(IKey.str("")).color(0x999999);

        /* Triggers */
        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc).onClose(this::updateTriggerLabels);
        }

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.items.editor_title")).color(0xffffff);
        this.tabs = new TabStrip(mc, TAB_KEYS, this::selectTab);
        this.content = new GuiElement(mc);

        for (int i = 0; i < TAB_KEYS.length; i++)
        {
            this.tabScrolls[i] = this.createTabScroll();
            this.tabScrolls[i].setVisible(i == this.activeTab);
            this.content.add(this.tabScrolls[i]);
        }

        this.buildDisplayTab(header);
        this.buildPropertiesTab(header);
        this.buildFoodTab(header);
        this.buildAdvancedTab(header);
        this.buildStatesTab(header);
        this.buildTriggersTab(header);
        this.buildToolArmorTab(header);

        this.frame = new GuiElement(mc);
        this.frame.add(this.titleLabel, this.tabs, this.content);
        this.add(this.frame);
        this.rebuildStateLists();
        this.rebuildExtraInfoList();
        this.setVisible(false);
    }

    private interface ToggleConsumer
    {
        void accept(boolean value);
    }

    private GuiToggleElement toggle(String key, ToggleConsumer consumer)
    {
        return new GuiToggleElement(this.mc, IKey.lang(key), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                consumer.accept(b.isToggled());
            }
        });
    }

    private GuiScrollElement createTabScroll()
    {
        GuiScrollElement scroll = new GuiScrollElement(this.mc);

        scroll.flex().relative(this.content).wh(1F, 1F).column(5).vertical().stretch().scroll().padding(10);
        scroll.scroll.scrollSpeed *= 2;

        return scroll;
    }

    private GuiElement note(String key)
    {
        GuiWrappedNote note = new GuiWrappedNote(this.mc, I18n.translate(key));

        this.notes.add(note);

        return note;
    }

    /** Recomputes wrapped note heights from their actual column width. */
    private void updateNoteHeights()
    {
        for (GuiWrappedNote note : this.notes)
        {
            if (note.area.w > 0)
            {
                note.updateHeight(note.area.w);
            }
        }
    }

    /** Wrapped muted hint text that fits inside a column instead of clipping. */
    private class GuiWrappedNote extends GuiElement
    {
        private final String text;

        GuiWrappedNote(MinecraftClient mc, String text)
        {
            super(mc);

            this.text = text == null ? "" : text;
            this.flex().h(12);
        }

        void updateHeight(int width)
        {
            int lines = Math.max(1, GuiDraw.listFormattedStringToWidth(this.text,
                Math.max(20, width), this.font::getWidth).size());
            int height = lines * 10 + 2;

            if (this.flex().getH() != height)
            {
                this.flex().h(height);
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            if (this.area.w <= 0 || this.area.h <= 0)
            {
                return;
            }

            GuiDraw.drawMultiText(this.font, this.text, this.area.x, this.area.y, 0x999999,
                Math.max(20, this.area.w), 10);
        }
    }

    private GuiLabel textLabel(String key)
    {
        return Elements.label(IKey.lang(key)).color(0xbfc5cc);
    }

    private GuiElement column(String labelKey, GuiElement control)
    {
        return Elements.column(this.mc, 2, Elements.label(IKey.lang(labelKey)), control);
    }

    private GuiElement columnStack(GuiElement... children)
    {
        return Elements.column(this.mc, 8, children);
    }

    private GuiElement twoColumns(GuiElement left, GuiElement right)
    {
        return Elements.row(this.mc, 12, left, right);
    }

    private GuiElement groupBox(String titleKey, int header, GuiElement... children)
    {
        GuiPanel panel = new GuiPanel(this.mc, 0xD90B0E12, 0xFF2C333B);

        panel.flex().column(4).vertical().stretch().padding(8);

        if (titleKey != null && !titleKey.isEmpty())
        {
            panel.add(Elements.label(IKey.lang(titleKey)).color(0xffffff).background(header));
        }

        for (GuiElement child : children)
        {
            panel.add(child);
        }

        return panel;
    }

    /** Cell of an aligned row: the whole cell plus the box that gets the height filler. */
    private static class PairCell
    {
        final GuiElement element;
        final GuiElement stretchBox;

        PairCell(GuiElement element, GuiElement stretchBox)
        {
            this.element = element;
            this.stretchBox = stretchBox;
        }
    }

    private PairCell boxCell(GuiElement box)
    {
        return new PairCell(box, box);
    }

    private PairCell stackCell(GuiElement... boxes)
    {
        return new PairCell(this.columnStack(boxes), boxes[boxes.length - 1]);
    }

    private GuiElement pairRow(PairCell left, PairCell right)
    {
        GuiPairRow row = new GuiPairRow(this.mc, left, right);

        this.pairRows.add(row);

        return row;
    }

    private void refreshPairs()
    {
        for (GuiPairRow row : this.pairRows)
        {
            row.refresh();
        }
    }

    /** Row that keeps both group boxes the same height, adding an invisible filler inside the shorter one. */
    private class GuiPairRow extends GuiElement
    {
        private final PairCell left;
        private final PairCell right;
        private final GuiElement leftSpacer;
        private final GuiElement rightSpacer;

        GuiPairRow(MinecraftClient mc, PairCell left, PairCell right)
        {
            super(mc);

            this.left = left;
            this.right = right;
            this.leftSpacer = new GuiElement(mc);
            this.rightSpacer = new GuiElement(mc);
            this.leftSpacer.flex().h(0);
            this.rightSpacer.flex().h(0);
            left.stretchBox.add(this.leftSpacer);
            right.stretchBox.add(this.rightSpacer);
            this.add(left.element, right.element);
            this.flex().row(12);
            this.refresh();
        }

        void refresh()
        {
            int leftBase = this.left.element.flex().getH() - this.leftSpacer.flex().getH() - 4;
            int rightBase = this.right.element.flex().getH() - this.rightSpacer.flex().getH() - 4;
            int max = Math.max(leftBase, rightBase);

            this.leftSpacer.flex().h(Math.max(0, max - leftBase));
            this.rightSpacer.flex().h(Math.max(0, max - rightBase));
        }
    }

    private void buildDisplayTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_DISPLAY];

        this.preview.flex().h(170);
        this.textureButton.flex().h(20);
        this.modelButton.flex().h(20);
        this.glowToggle.flex().h(20);
        this.addExtraInfoButton.flex().h(20);

        GuiElement visual = this.groupBox("mappet.gui.items.section_visual", header,
            this.textLabel("mappet.gui.items.field.texture"),
            this.textureButton.marginTop(1),
            this.textLabel("mappet.gui.items.field.model").marginTop(3),
            this.modelButton.marginTop(1),
            this.note("mappet.gui.items.model_hint").marginTop(2)
        );

        GuiElement previewGroup = this.groupBox("mappet.gui.items.section_preview", header,
            this.preview.marginTop(1),
            this.previewItemId.marginTop(2)
        );

        GuiElement glow = this.groupBox("mappet.gui.items.section_glow", header,
            this.glowToggle.marginTop(1),
            this.note("mappet.gui.items.glow_hint").marginTop(2)
        );

        GuiElement extra = this.groupBox("mappet.gui.items.section_extra_info", header,
            this.extraInfoList.marginTop(1),
            this.addExtraInfoButton.marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(previewGroup), this.boxCell(visual)));
        scroll.add(this.pairRow(this.boxCell(glow), this.boxCell(extra)).marginTop(3));
    }

    private void buildPropertiesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_PROPERTIES];

        this.rarityButton.flex().h(20);
        this.creativeTabButton.flex().h(20);
        this.animationButton.flex().h(20);
        this.maxStackSize.flex().h(20);
        this.enchantability.flex().h(20);
        this.destroySpeed.flex().h(20);
        this.attackDamage.flex().h(20);
        this.durability.flex().h(20);
        this.useDuration.flex().h(20);
        this.containerSlot.flex().relative(scroll).wh(24, 24);

        GuiElement containerRow = new GuiElement(this.mc);
        containerRow.flex().h(24);
        this.containerSlot.flex().relative(containerRow).xy(0, 0).wh(24, 24);
        GuiLabel containerLabel = Elements.label(IKey.str("")).color(0xcccccc);
        containerLabel.flex().relative(containerRow).xy(30, 7).w(1F, -30).h(9);
        this.containerLabel = containerLabel;
        containerRow.add(this.containerSlot, containerLabel);

        GuiElement main = this.groupBox("mappet.gui.items.section_main", header,
            this.textLabel("mappet.gui.items.field.name"),
            this.name.marginTop(1),
            this.textLabel("mappet.gui.items.field.rarity").marginTop(3),
            this.rarityButton.marginTop(1),
            this.textLabel("mappet.gui.items.field.creative_tab").marginTop(3),
            this.creativeTabButton.marginTop(1),
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.max_stack", this.maxStackSize),
                this.column("mappet.gui.items.field.durability", this.durability)).marginTop(3),
            this.column("mappet.gui.items.field.enchantability", this.enchantability).marginTop(3)
        );

        GuiElement special = this.groupBox("mappet.gui.items.section_special", header,
            this.fireResistantToggle.marginTop(1),
            this.canDestroyAnyBlockToggle.marginTop(1),
            this.staysInCraftingGridToggle.marginTop(1),
            this.damageOnCraftingToggle.marginTop(1),
            this.note("mappet.gui.items.special_hint").marginTop(2)
        );

        GuiElement combatUsage = this.groupBox("mappet.gui.items.section_combat_usage", header,
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.attack_damage", this.attackDamage),
                this.column("mappet.gui.items.field.destroy_speed", this.destroySpeed)).marginTop(1),
            this.note("mappet.gui.items.combat_hint").marginTop(2),
            this.textLabel("mappet.gui.items.field.animation").marginTop(3),
            this.animationButton.marginTop(1),
            this.column("mappet.gui.items.field.use_duration", this.useDuration).marginTop(3),
            this.note("mappet.gui.items.usage_hint").marginTop(2)
        );

        GuiElement remainder = this.groupBox("mappet.gui.items.section_remainder", header,
            this.textLabel("mappet.gui.items.field.container_item"),
            containerRow.marginTop(1),
            this.note("mappet.gui.items.remainder_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(main), this.boxCell(combatUsage)));
        scroll.add(this.pairRow(this.boxCell(special), this.boxCell(remainder)).marginTop(3));
    }

    private void buildFoodTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_FOOD];

        this.nutrition.flex().h(20);
        this.saturation.flex().h(20);
        this.foodToggle.flex().h(20);
        this.meatToggle.flex().h(20);
        this.alwaysEdibleToggle.flex().h(20);
        this.eatingResultSlot.flex().relative(scroll).wh(24, 24);

        GuiElement resultRow = new GuiElement(this.mc);
        resultRow.flex().h(24);
        this.eatingResultSlot.flex().relative(resultRow).xy(0, 0).wh(24, 24);
        GuiLabel resultLabel = Elements.label(IKey.str("")).color(0xcccccc);
        resultLabel.flex().relative(resultRow).xy(30, 7).w(1F, -30).h(9);
        this.eatingResultLabel = resultLabel;
        resultRow.add(this.eatingResultSlot, resultLabel);

        GuiElement value = this.groupBox("mappet.gui.items.section_food_value", header,
            this.foodToggle.marginTop(1),
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.nutrition", this.nutrition),
                this.column("mappet.gui.items.field.saturation", this.saturation)).marginTop(3),
            this.note("mappet.gui.items.food_hint").marginTop(2)
        );

        GuiElement eating = this.groupBox("mappet.gui.items.section_eating", header,
            this.textLabel("mappet.gui.items.field.eating_result"),
            resultRow.marginTop(1),
            this.meatToggle.marginTop(3),
            this.alwaysEdibleToggle.marginTop(1),
            this.note("mappet.gui.items.eating_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(value), this.boxCell(eating)));
    }

    private void buildAdvancedTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_ADVANCED];

        this.inventoryToggle.flex().h(20);
        this.inventorySize.flex().h(20);
        this.inventoryStackSize.flex().h(20);
        this.musicDiscToggle.flex().h(20);
        this.discSoundButton.flex().h(20);
        this.discDescription.flex().h(20);
        this.discLength.flex().h(20);
        this.discComparator.flex().h(20);
        this.rangedToggle.flex().h(20);
        this.projectileButton.flex().h(20);
        this.rangedNoAmmoToggle.flex().h(20);
        this.rangedContinuousToggle.flex().h(20);
        this.rangedPowerToggle.flex().h(20);
        this.ammoConditionButton.flex().h(20);
        this.fuelToggle.flex().h(20);
        this.fuelBurnTime.flex().h(20);
        this.fuelConditionButton.flex().h(20);
        this.compostChance.flex().h(20);
        this.dispenserToggle.flex().h(20);
        this.dispenseConditionButton.flex().h(20);
        this.dispenseAction.flex().h(20);

        GuiElement inventory = this.groupBox("mappet.gui.items.section_inventory", header,
            this.inventoryToggle.marginTop(1),
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.inventory_size", this.inventorySize),
                this.column("mappet.gui.items.field.inventory_stack", this.inventoryStackSize)).marginTop(3),
            this.note("mappet.gui.items.inventory_hint").marginTop(2)
        );

        GuiElement disc = this.groupBox("mappet.gui.items.section_disc", header,
            this.musicDiscToggle.marginTop(1),
            this.textLabel("mappet.gui.items.field.disc_sound").marginTop(3),
            this.discSoundButton.marginTop(1),
            this.textLabel("mappet.gui.items.field.disc_description").marginTop(3),
            this.discDescription.marginTop(1),
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.disc_length", this.discLength),
                this.column("mappet.gui.items.field.disc_comparator", this.discComparator)).marginTop(3)
        );

        GuiElement ranged = this.groupBox("mappet.gui.items.section_ranged", header,
            this.rangedToggle.marginTop(1),
            this.textLabel("mappet.gui.items.field.projectile").marginTop(3),
            this.projectileButton.marginTop(1),
            this.rangedNoAmmoToggle.marginTop(3),
            this.rangedContinuousToggle.marginTop(1),
            this.rangedPowerToggle.marginTop(1),
            this.textLabel("mappet.gui.items.field.ammo_condition").marginTop(3),
            this.ammoConditionButton.marginTop(1),
            this.note("mappet.gui.items.ranged_hint").marginTop(2)
        );

        GuiElement fuel = this.groupBox("mappet.gui.items.section_fuel", header,
            this.fuelToggle.marginTop(1),
            this.column("mappet.gui.items.field.fuel_burn_time", this.fuelBurnTime).marginTop(3),
            this.textLabel("mappet.gui.items.field.fuel_condition").marginTop(3),
            this.fuelConditionButton.marginTop(1),
            this.note("mappet.gui.items.fuel_hint").marginTop(2)
        );

        GuiElement compost = this.groupBox("mappet.gui.items.section_compost", header,
            this.column("mappet.gui.items.field.compost_chance", this.compostChance).marginTop(1),
            this.note("mappet.gui.items.compost_hint").marginTop(2)
        );

        GuiElement dispenser = this.groupBox("mappet.gui.items.section_dispenser", header,
            this.dispenserToggle.marginTop(1),
            this.textLabel("mappet.gui.items.field.dispense_condition").marginTop(3),
            this.dispenseConditionButton.marginTop(1),
            this.textLabel("mappet.gui.items.field.dispense_action").marginTop(3),
            this.dispenseAction.marginTop(1),
            this.note("mappet.gui.items.dispenser_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.stackCell(inventory, disc), this.boxCell(ranged)));
        scroll.add(this.pairRow(this.stackCell(fuel, compost), this.boxCell(dispenser)).marginTop(3));
    }

    private void buildStatesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_STATES];

        this.addStatePropertyButton.flex().h(20);
        this.addStateDefinitionButton.flex().h(20);

        GuiElement properties = this.groupBox("mappet.gui.items.section_properties", header,
            this.note("mappet.gui.items.states.properties_hint").marginTop(1),
            this.statePropertiesList.marginTop(3),
            this.addStatePropertyButton.marginTop(3)
        );

        GuiElement definitions = this.groupBox("mappet.gui.items.section_definitions", header,
            this.note("mappet.gui.items.states.definitions_hint").marginTop(1),
            this.stateDefinitionsList.marginTop(3),
            this.addStateDefinitionButton.marginTop(3),
            this.stateSummary.marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(properties), this.boxCell(definitions)));
    }

    private void buildTriggersTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_TRIGGERS];
        final int columns = 4;

        this.updateTriggerLabels();
        scroll.add(this.note("mappet.gui.items.triggers_hint"));

        for (int start = 0; start < TRIGGER_LABELS.length; start += columns)
        {
            GuiElement row = new GuiElement(this.mc);

            row.flex().h(88);

            for (int col = 0; col < columns; col++)
            {
                int index = start + col;

                if (index >= TRIGGER_LABELS.length)
                {
                    break;
                }

                GuiEventCard card = new GuiEventCard(this.mc, index);

                card.flex().relative(row).x(col / (float) columns, 2).y(0)
                    .w(1F / columns, -6).h(88);
                row.add(card);
            }

            scroll.add(row.marginTop(start == 0 ? 3 : 6));
        }
    }

    private void buildToolArmorTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_TOOL_ARMOR];

        this.toolTypeButton.flex().h(20);
        this.toolTierButton.flex().h(20);
        this.attackSpeed.flex().h(20);
        this.addRepairButton.flex().h(20);
        this.blockingModelButton.flex().h(20);
        this.armorSlotButton.flex().h(20);
        this.armorPoints.flex().h(20);
        this.armorToughness.flex().h(20);
        this.armorKnockback.flex().h(20);
        this.armorTexture1Button.flex().h(20);
        this.armorTexture2Button.flex().h(20);

        GuiElement tool = this.groupBox("mappet.gui.items.section_tool", header,
            this.textLabel("mappet.gui.items.field.tool_type"),
            this.toolTypeButton.marginTop(1),
            this.textLabel("mappet.gui.items.field.tool_tier").marginTop(3),
            this.toolTierButton.marginTop(1),
            this.column("mappet.gui.items.field.attack_speed", this.attackSpeed).marginTop(3),
            this.textLabel("mappet.gui.items.field.repair_items").marginTop(3),
            this.repairEmptyLabel.marginTop(1),
            this.repairList.marginTop(1),
            this.addRepairButton.marginTop(2),
            this.note("mappet.gui.items.tool_hint").marginTop(2),
            this.textLabel("mappet.gui.items.field.blocking_model").marginTop(3),
            this.blockingModelButton.marginTop(1)
        );

        GuiElement armor = this.groupBox("mappet.gui.items.section_armor", header,
            this.textLabel("mappet.gui.items.field.armor_slot"),
            this.armorSlotButton.marginTop(1),
            Elements.row(this.mc, 6,
                this.column("mappet.gui.items.field.armor_points", this.armorPoints),
                this.column("mappet.gui.items.field.armor_toughness", this.armorToughness)).marginTop(3),
            this.column("mappet.gui.items.field.armor_knockback", this.armorKnockback).marginTop(3),
            this.textLabel("mappet.gui.items.field.armor_texture1").marginTop(3),
            this.armorTexture1Button.marginTop(1),
            this.textLabel("mappet.gui.items.field.armor_texture2").marginTop(3),
            this.armorTexture2Button.marginTop(1),
            this.note("mappet.gui.items.armor_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(tool), this.boxCell(armor)));
    }

    private void openToolMenu(String current, String[] options, String keyPrefix, java.util.function.Consumer<String> setter, Runnable updateLabel)
    {
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

        for (String option : options)
        {
            IKey label = IKey.lang(keyPrefix + option);
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    setter.accept(option);
                    updateLabel.run();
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

    private IKey toolTypeLabel()
    {
        String type = this.data == null ? "none" : CustomItemData.normalizeToolType(this.data.toolType);

        return IKey.format("mappet.gui.items.tool_type_button", I18n.translate("mappet.gui.items.tool_type." + type));
    }

    private void openToolTypeMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.openToolMenu(CustomItemData.normalizeToolType(this.data.toolType), CustomItemData.TOOL_TYPES,
            "mappet.gui.items.tool_type.", value -> this.data.toolType = value,
            () -> this.toolTypeButton.label = this.toolTypeLabel());
    }

    private IKey toolTierLabel()
    {
        String tier = this.data == null ? "WOOD" : CustomItemData.normalizeToolTier(this.data.toolTier);

        return IKey.format("mappet.gui.items.tool_tier_button", tier);
    }

    private void openToolTierMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.openToolMenu(CustomItemData.normalizeToolTier(this.data.toolTier), CustomItemData.TOOL_TIERS,
            "mappet.gui.items.tool_tier.", value -> this.data.toolTier = value,
            () -> this.toolTierButton.label = this.toolTierLabel());
    }

    private IKey blockingModelLabel()
    {
        String model = this.data == null ? "none" : CustomItemData.normalizeBlockingModel(this.data.blockingModel);

        return IKey.format("mappet.gui.items.blocking_button",
            I18n.translate("mappet.gui.items.blocking." + model));
    }

    private void openBlockingModelMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.openToolMenu(CustomItemData.normalizeBlockingModel(this.data.blockingModel), CustomItemData.BLOCKING_MODELS,
            "mappet.gui.items.blocking.", value -> this.data.blockingModel = value,
            () -> this.blockingModelButton.label = this.blockingModelLabel());
    }

    private IKey armorSlotLabel()
    {
        String slot = this.data == null ? "none" : CustomItemData.normalizeArmorSlot(this.data.armorSlot);

        return IKey.format("mappet.gui.items.armor_slot_button",
            I18n.translate("mappet.gui.items.armor_slot." + slot));
    }

    private void openArmorSlotMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.openToolMenu(CustomItemData.normalizeArmorSlot(this.data.armorSlot), CustomItemData.ARMOR_SLOTS,
            "mappet.gui.items.armor_slot.", value -> this.data.armorSlot = value,
            () -> this.armorSlotButton.label = this.armorSlotLabel());
    }

    private IKey armorTextureLabel(int layer)
    {
        String value = "";

        if (this.data != null)
        {
            value = layer == 1
                ? (this.data.armorTexture1 == null ? "" : this.data.armorTexture1)
                : (this.data.armorTexture2 == null ? "" : this.data.armorTexture2);
        }

        return IKey.format("mappet.gui.items.armor_texture_button", layer,
            value.isEmpty() ? I18n.translate("mappet.gui.items.armor_texture_none") : value);
    }

    private void openArmorTexturePicker(int layer)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String current = layer == 1
            ? (this.data.armorTexture1 == null ? "" : this.data.armorTexture1)
            : (this.data.armorTexture2 == null ? "" : this.data.armorTexture2);
        Identifier currentId = current.isEmpty() ? null : Identifier.tryParse(current);

        MappetTexturePicker.open(this.mc, currentId, texture ->
        {
            if (this.data != null)
            {
                String value = texture == null ? "" : texture.toString();

                if (layer == 1)
                {
                    this.data.armorTexture1 = value;
                    this.armorTexture1Button.label = this.armorTextureLabel(1);
                }
                else
                {
                    this.data.armorTexture2 = value;
                    this.armorTexture2Button.label = this.armorTextureLabel(2);
                }
            }
        });
    }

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

    private IKey textureLabel()
    {
        String texture = this.data == null || this.data.texture == null || this.data.texture.isEmpty()
            ? I18n.translate("mappet.gui.items.texture_default") : this.data.texture;

        return IKey.format("mappet.gui.items.texture_button", texture);
    }

    private IKey modelLabel()
    {
        if (this.data == null)
        {
            return IKey.format("mappet.gui.items.model_button", I18n.translate("mappet.gui.items.model_normal"));
        }

        if ("custom".equals(this.data.modelType) && this.data.model != null && !this.data.model.isEmpty())
        {
            return IKey.format("mappet.gui.items.model_button", CustomBlockTextures.modelPickerLabel(this.data.model));
        }

        return IKey.format("mappet.gui.items.model_button",
            I18n.translate("tool".equals(this.data.modelType) ? "mappet.gui.items.model_tool"
                : "mappet.gui.items.model_normal"));
    }

    private void openTexturePicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        Identifier current = this.data.texture == null || this.data.texture.isEmpty()
            ? null : Identifier.tryParse(this.data.texture);

        MappetTexturePicker.open(this.mc, current, texture ->
        {
            if (this.data != null)
            {
                this.data.texture = texture == null ? "" : texture.toString();
                this.textureButton.label = this.textureLabel();
            }
        });
    }

    private List<String> itemModels()
    {
        return CustomBlockTextures.getModels();
    }

    /** Opens the model picker for the item or for one of its visual states. */
    private void openModelPicker(ItemStateDefinition state)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String normal = I18n.translate("mappet.gui.items.model_normal");
        String tool = I18n.translate("mappet.gui.items.model_tool");
        List<String> labels = new ArrayList<String>();

        labels.add(normal);
        labels.add(tool);

        for (String model : this.itemModels())
        {
            labels.add(CustomBlockTextures.modelPickerLabel(model));
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.items.model_picker"), false, labels, value ->
        {
            if (value == null || value.isEmpty() || this.data == null)
            {
                return;
            }

            if (value.equals(normal))
            {
                if (state == null)
                {
                    this.data.modelType = "normal";
                    this.data.model = "";
                }
                else
                {
                    state.modelType = "normal";
                    state.model = "";
                }
            }
            else if (value.equals(tool))
            {
                if (state == null)
                {
                    this.data.modelType = "tool";
                    this.data.model = "";
                }
                else
                {
                    state.modelType = "tool";
                    state.model = "";
                }
            }
            else if (CustomBlockTextures.isModelPickerLabel(value))
            {
                String path = CustomBlockTextures.parseModelPickerLabel(value);

                if (state == null)
                {
                    this.data.modelType = "custom";
                    this.data.model = path;
                    this.modelButton.label = this.modelLabel();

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
                else
                {
                    state.modelType = "custom";
                    state.model = path;
                }
            }

            if (state == null)
            {
                this.modelButton.label = this.modelLabel();
            }
            else
            {
                this.rebuildStateLists();
            }
        });

        if (state == null)
        {
            if ("custom".equals(this.data.modelType) && this.data.model != null && !this.data.model.isEmpty())
            {
                overlay.set(CustomBlockTextures.modelPickerLabel(this.data.model));
            }
            else
            {
                overlay.set("tool".equals(this.data.modelType) ? tool : normal);
            }
        }
        else
        {
            String type = state.modelType == null || state.modelType.isEmpty() ? this.data.modelType : state.modelType;
            String model = state.model == null || state.model.isEmpty() ? "" : state.model;

            if ("custom".equals(type) && !model.isEmpty())
            {
                overlay.set(CustomBlockTextures.modelPickerLabel(model));
            }
            else
            {
                overlay.set("tool".equals(type) ? tool : normal);
            }
        }

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey rarityLabel()
    {
        String rarity = this.data == null ? "COMMON" : CustomItemData.normalizeRarity(this.data.rarity);

        return IKey.format("mappet.gui.items.rarity_button",
            I18n.translate("mappet.gui.items.rarity." + rarity.toLowerCase(Locale.ROOT)));
    }

    private void openRarityMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        String current = CustomItemData.normalizeRarity(this.data.rarity);

        for (String rarity : CustomItemData.RARITIES)
        {
            IKey label = IKey.lang("mappet.gui.items.rarity." + rarity.toLowerCase(Locale.ROOT));
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.rarity = rarity;
                    this.rarityButton.label = this.rarityLabel();
                }
            };

            if (rarity.equals(current))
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

    private IKey animationLabel()
    {
        String animation = this.data == null ? "none" : CustomItemData.normalizeAnimation(this.data.animation);

        return IKey.format("mappet.gui.items.animation_button",
            I18n.translate("mappet.gui.items.animation." + animation));
    }

    private void openAnimationMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        String current = CustomItemData.normalizeAnimation(this.data.animation);

        for (String animation : CustomItemData.ANIMATIONS)
        {
            IKey label = IKey.lang("mappet.gui.items.animation." + animation);
            Runnable action = () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.animation = animation;
                    this.animationButton.label = this.animationLabel();
                }
            };

            if (animation.equals(current))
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

    private IKey creativeTabLabel()
    {
        String summary = this.data == null ? "" : CustomContentHelper.creativeTabsSummary(this.data.creativeTabs);

        return IKey.str(I18n.translate("mappet.gui.items.creative_tab_button",
            summary.isEmpty() ? I18n.translate("mappet.gui.items.creative_tab_none") : summary));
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

    private void pickContainerItem(ItemStack stack)
    {
        if (this.data != null && this.editable)
        {
            this.data.containerItem = itemId(stack);
            this.updateItemSlotLabels();
        }
    }

    private void pickEatingResult(ItemStack stack)
    {
        if (this.data != null && this.editable)
        {
            this.data.eatingResult = itemId(stack);
            this.updateItemSlotLabels();
        }
    }

    private IKey discSoundLabel()
    {
        String sound = this.data == null || this.data.discSound == null || this.data.discSound.isEmpty()
            ? I18n.translate("mappet.gui.items.disc_sound_none") : this.data.discSound;

        return IKey.format("mappet.gui.items.disc_sound_button", sound);
    }

    private void openDiscSoundPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        Identifier current = this.data.discSound == null || this.data.discSound.isEmpty()
            ? null : Identifier.tryParse(this.data.discSound);
        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, sound ->
        {
            if (this.data != null)
            {
                this.data.discSound = sound == null ? "" : sound.toString();
                this.discSoundButton.label = this.discSoundLabel();
            }
        });

        overlay.set(current);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private IKey projectileLabel()
    {
        String projectile = this.data == null || this.data.projectile == null || this.data.projectile.isEmpty()
            ? "minecraft:arrow" : this.data.projectile;

        return IKey.format("mappet.gui.items.projectile_button", projectile);
    }

    private void openProjectilePicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (Identifier id : Registries.ENTITY_TYPE.getIds())
        {
            ids.add(id.toString());
        }

        Collections.sort(ids);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.items.projectile_picker"), true, ids, value ->
        {
            if (this.data != null && value != null && !value.isEmpty())
            {
                this.data.projectile = value;
                this.projectileButton.label = this.projectileLabel();
            }
        });

        overlay.set(this.data.projectile == null || this.data.projectile.isEmpty() ? "minecraft:arrow" : this.data.projectile);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey conditionLabel(Condition condition, String buttonKey)
    {
        String value;

        if (condition == null || condition.blocks.isEmpty())
        {
            value = I18n.translate("mappet.gui.items.condition_always");
        }
        else
        {
            value = I18n.translate("mappet.gui.items.condition_custom", condition.blocks.size());
        }

        return IKey.format(buttonKey, value);
    }

    private IKey ammoConditionLabel()
    {
        return this.conditionLabel(this.data == null ? null : this.data.ammoCondition,
            "mappet.gui.items.ammo_condition_button");
    }

    private void updateConditionButtons()
    {
        this.ammoConditionButton.label = this.ammoConditionLabel();
        this.fuelConditionButton.label = this.conditionLabel(
            this.data == null ? null : this.data.fuelCondition, "mappet.gui.items.condition_button");
        this.dispenseConditionButton.label = this.conditionLabel(
            this.data == null ? null : this.data.dispenseCondition, "mappet.gui.items.condition_button");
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
                GuiCustomItemEditor.this.updateConditionButtons();
            }
        };

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
    }

    private void addStateDefinition()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        ItemStateDefinition state = new ItemStateDefinition();

        state.label = I18n.translate("mappet.gui.items.states.default_label", this.data.stateDefinitions.size() + 1);
        this.data.stateDefinitions.add(state);
        this.rebuildStateLists();
    }

    private void openStatePropertyOverlay()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        if (this.data.stateProperties.size() >= StatePropertyData.MAX_PROPERTIES)
        {
            return;
        }

        GuiStatePropertyOverlay overlay = new GuiStatePropertyOverlay(this.mc, this.data.stateProperties, property ->
        {
            if (this.data != null)
            {
                this.data.stateProperties.add(property);
                this.rebuildStateLists();
            }
        }, IKey.lang("mappet.gui.items.states.add_property_title"));

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void rebuildStateLists()
    {
        if (this.statePropertiesList == null || this.stateDefinitionsList == null)
        {
            return;
        }

        this.statePropertiesList.removeAll();
        this.stateDefinitionsList.removeAll();

        if (this.data != null)
        {
            for (StatePropertyData property : this.data.stateProperties)
            {
                property.normalize();
                this.statePropertiesList.add(this.createPropertyCard(property));
            }

            if (this.data.stateProperties.isEmpty())
            {
                this.statePropertiesList.add(this.note("mappet.gui.items.states.no_properties").marginTop(2));
            }

            for (int i = 0; i < this.data.stateDefinitions.size(); i++)
            {
                this.stateDefinitionsList.add(this.createStateCard(this.data.stateDefinitions.get(i), i));
            }

            if (this.data.stateDefinitions.isEmpty())
            {
                this.stateDefinitionsList.add(this.note("mappet.gui.items.states.no_definitions").marginTop(2));
            }

            this.stateSummary.label = IKey.format("mappet.gui.items.states.summary",
                this.data.stateProperties.size(), this.data.stateDefinitions.size());
        }
        else
        {
            this.stateSummary.label = IKey.str("");
        }

        this.refreshPairs();
        this.resize();
    }

    private GuiElement createPropertyCard(StatePropertyData state)
    {
        GuiPanel card = new GuiPanel(this.mc, 0xFF0B0E12, 0xFF30363D);
        String title = state.getDisplayName();

        if (!title.equalsIgnoreCase(state.name))
        {
            title += " (" + state.name + ")";
        }

        title += " · " + state.type;
        title = this.mc.textRenderer.trimToWidth(title, 300);

        GuiLabel titleLabel = Elements.label(IKey.str(title)).color(0xffffff);
        GuiLabel summaryLabel = Elements.label(IKey.str(this.mc.textRenderer.trimToWidth(
            I18n.translate("mappet.gui.items.states.values") + ": " + state.describeValues(), 330))).color(0x999999);
        GuiLabel defaultLabel = Elements.label(IKey.lang("mappet.gui.items.states.default")).color(0xcccccc);
        GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
        {
            if (this.data != null)
            {
                this.data.stateProperties.remove(state);
                this.rebuildStateLists();
            }
        });

        remove.tooltip(IKey.lang("mappet.gui.items.states.remove_property"));
        card.flex().h(50);
        titleLabel.flex().relative(card).xy(6, 4).w(1F, -30).h(9);
        summaryLabel.flex().relative(card).xy(6, 14).w(1F, -12).h(9);
        defaultLabel.flex().relative(card).xy(6, 31).w(84, 9);
        remove.flex().relative(card).x(1F, -20).y(4).wh(16, 16);
        card.add(titleLabel, summaryLabel, defaultLabel, remove);

        if ("logic".equals(state.type))
        {
            GuiToggleElement toggle = new GuiToggleElement(this.mc,
                IKey.lang("mappet.gui.items.states.default_on"), b -> state.defaultValue = b.isToggled() ? "true" : "false");

            toggle.toggled("true".equals(state.defaultValue));
            toggle.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
            card.add(toggle);
        }
        else if ("integer".equals(state.type))
        {
            GuiTrackpadElement pad = new GuiTrackpadElement(this.mc, v ->
                state.defaultValue = String.valueOf(clampInt(v, state.min, state.max)));

            pad.limit(state.min, state.max).integer();

            try
            {
                pad.setValue(Integer.parseInt(state.defaultValue));
            }
            catch (Exception ignored)
            {
                pad.setValue(state.min);
            }

            pad.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
            card.add(pad);
        }
        else
        {
            GuiButtonElement button = new GuiButtonElement(this.mc,
                IKey.str(I18n.translate("mappet.gui.items.states.default_value", state.defaultValue)), b ->
            {
                List<String> values = state.getEnumValues();
                GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

                for (String value : values)
                {
                    menu.action(IKey.str(I18n.translate("mappet.gui.items.states.default_value", value)), () ->
                    {
                        state.defaultValue = value;
                        b.label = IKey.str(I18n.translate("mappet.gui.items.states.default_value", value));
                    });
                }

                GuiContext context = GuiBase.getCurrent();

                if (context != null && !context.hasContextMenu())
                {
                    context.setContextMenu(menu);
                }
            });

            button.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
            card.add(button);
        }

        return card;
    }

    private GuiElement createStateCard(ItemStateDefinition state, int index)
    {
        GuiPanel card = new GuiPanel(this.mc, 0xFF0B0E12, 0xFF30363D);
        GuiTextElement label = new GuiTextElement(this.mc, 64, text ->
        {
            if (state != null && text != null)
            {
                state.label = text;
            }
        });
        GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
        {
            if (this.data != null)
            {
                this.data.stateDefinitions.remove(state);
                this.rebuildStateLists();
            }
        });

        label.setText(state.label == null ? "" : state.label);
        label.flex().relative(card).xy(6, 4).w(1F, -30).h(20);
        remove.tooltip(IKey.lang("mappet.gui.items.states.remove_definition"));
        remove.flex().relative(card).x(1F, -22).y(6).wh(16, 16);

        GuiButtonElement texture = new GuiButtonElement(this.mc, stateTextureLabel(state), b ->
        {
            if (this.data == null || !this.editable)
            {
                return;
            }

            Identifier current = state.texture == null || state.texture.isEmpty() ? null : Identifier.tryParse(state.texture);

            MappetTexturePicker.open(this.mc, current, id ->
            {
                state.texture = id == null ? "" : id.toString();
                b.label = stateTextureLabel(state);
            });
        });
        GuiButtonElement model = new GuiButtonElement(this.mc, stateModelLabel(state), b -> this.openModelPicker(state));
        GuiButtonElement condition = new GuiButtonElement(this.mc, this.stateConditionLabel(state), b ->
        {
            if (this.data == null || !this.editable)
            {
                return;
            }

            GuiConditionOverlayPanel overlay = new GuiConditionOverlayPanel(this.mc, state.condition)
            {
                @Override
                public void onClose()
                {
                    super.onClose();
                    b.label = GuiCustomItemEditor.this.stateConditionLabel(state);
                }
            };

            GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
        });

        texture.flex().relative(card).xy(6, 28).w(0.5F, -9).h(20);
        model.flex().relative(card).x(0.5F, 3).y(28).w(0.5F, -9).h(20);
        condition.flex().relative(card).xy(6, 52).w(1F, -12).h(20);
        card.flex().h(78);
        card.add(label, remove, texture, model, condition);

        return card;
    }

    private IKey stateTextureLabel(ItemStateDefinition state)
    {
        String texture = state.texture == null || state.texture.isEmpty()
            ? I18n.translate("mappet.gui.items.states.inherit_texture") : state.texture;

        return IKey.format("mappet.gui.items.states.texture_button", texture);
    }

    private IKey stateModelLabel(ItemStateDefinition state)
    {
        String type = state.modelType == null || state.modelType.isEmpty()
            ? (this.data == null ? "normal" : this.data.modelType) : state.modelType;
        String value;

        if ("custom".equals(type) && state.model != null && !state.model.isEmpty())
        {
            value = CustomBlockTextures.modelPickerLabel(state.model);
        }
        else
        {
            value = I18n.translate("tool".equals(type) ? "mappet.gui.items.model_tool"
                : "mappet.gui.items.model_normal");
        }

        return IKey.format("mappet.gui.items.states.model_button", value);
    }

    private IKey stateConditionLabel(ItemStateDefinition state)
    {
        String value = state.condition == null || state.condition.blocks.isEmpty()
            ? I18n.translate("mappet.gui.items.states.condition_always")
            : I18n.translate("mappet.gui.items.states.condition_custom", state.condition.blocks.size());

        return IKey.format("mappet.gui.items.states.condition_button", value);
    }

    private void rebuildExtraInfoList()
    {
        if (this.extraInfoList == null)
        {
            return;
        }

        this.extraInfoList.removeAll();

        if (this.data != null)
        {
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

                remove.tooltip(IKey.lang("mappet.gui.items.extra_info_remove"));
                remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
                row.add(field, remove);
                this.extraInfoList.add(row);
            }
        }

        this.refreshPairs();
        this.resize();
    }

    private void updateTitle()
    {
        String title = this.data == null || this.data.name == null || this.data.name.isEmpty()
            ? (this.data == null ? "" : this.data.getId()) : this.data.name;

        this.titleLabel.label = IKey.format("mappet.gui.items.editor_title_named", title);

        String registryId = this.effectiveRegistryId();
        this.previewItemId.label = IKey.str(registryId.isEmpty() ? ""
            : mchorse.mappet.api.blocks.CustomContentHelper.customItemIdentifier(registryId).toString());
    }

    private void updateItemSlotLabels()
    {
        this.containerLabel.label = IKey.str(I18n.translate("mappet.gui.items.container_value",
            this.itemName(this.data == null ? "" : this.data.containerItem)));
        this.eatingResultLabel.label = IKey.str(I18n.translate("mappet.gui.items.eating_result_value",
            this.data == null || this.data.eatingResult == null || this.data.eatingResult.isEmpty()
                ? I18n.translate("mappet.gui.items.none") : this.itemName(this.data.eatingResult)));
    }

    private String itemName(String id)
    {
        if (id == null || id.isEmpty())
        {
            return I18n.translate("mappet.gui.items.none");
        }

        ItemStack stack = itemStackFor(id);

        return stack.isEmpty() ? id : stack.getName().getString();
    }

    private static String itemId(ItemStack stack)
    {
        return stack == null || stack.isEmpty() ? "" : Registries.ITEM.getId(stack.getItem()).toString();
    }

    private static ItemStack itemStackFor(String id)
    {
        if (id == null || id.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        Identifier location = Identifier.tryParse(id);

        if (location == null)
        {
            return ItemStack.EMPTY;
        }

        Item item = Registries.ITEM.get(location);

        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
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

    private void openRepairItemPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        MappetItemPicker.open(this.mc, ItemStack.EMPTY, stack ->
        {
            if (this.data == null || stack == null || stack.isEmpty())
            {
                return;
            }

            String value = Registries.ITEM.getId(stack.getItem()).toString();
            List<String> entries = this.repairEntries();

            if (!entries.contains(value))
            {
                entries.add(value);
                this.saveRepairEntries(entries);
                this.rebuildRepairList();
            }
        });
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
                ? I18n.translate("mappet.gui.items.repair_pick") : id)).color(0xffffff);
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
            remove.tooltip(IKey.lang("mappet.gui.items.repair_remove"));
            remove.flex().relative(row).x(1F, -18).y(2).wh(18, 18);
            row.add(slot, label, remove);
            this.repairList.add(row);
        }

        this.resize();
    }

    private void updateFoodControls()
    {
        boolean hasData = this.data != null && this.editable;
        boolean food = hasData && this.data.isFood;

        this.foodToggle.setEnabled(hasData);
        this.nutrition.setEnabled(food);
        this.saturation.setEnabled(food);
        this.eatingResultSlot.setEnabled(food);
        this.meatToggle.setEnabled(food);
        this.alwaysEdibleToggle.setEnabled(food);
    }

    private void updateAdvancedControls()
    {
        boolean hasData = this.data != null && this.editable;
        boolean inventory = hasData && this.data.inventoryEnabled;
        boolean disc = hasData && this.data.isMusicDisc;
        boolean ranged = hasData && this.data.rangedEnabled;
        boolean fuel = hasData && this.data.fuelEnabled;
        boolean dispenser = hasData && this.data.dispenserEnabled;

        this.inventoryToggle.setEnabled(hasData);
        this.maxStackSize.setEnabled(hasData && !inventory);
        this.inventorySize.setEnabled(inventory);
        this.inventoryStackSize.setEnabled(inventory);
        this.musicDiscToggle.setEnabled(hasData);
        this.discSoundButton.setEnabled(disc);
        this.discDescription.setEnabled(disc);
        this.discLength.setEnabled(disc);
        this.discComparator.setEnabled(disc);
        this.rangedToggle.setEnabled(hasData);
        this.projectileButton.setEnabled(ranged);
        this.rangedNoAmmoToggle.setEnabled(ranged);
        this.rangedContinuousToggle.setEnabled(ranged);
        this.rangedPowerToggle.setEnabled(ranged);
        this.ammoConditionButton.setEnabled(ranged);
        this.fuelToggle.setEnabled(hasData);
        this.fuelBurnTime.setEnabled(fuel);
        this.fuelConditionButton.setEnabled(fuel);
        this.compostChance.setEnabled(hasData);
        this.dispenserToggle.setEnabled(hasData);
        this.dispenseConditionButton.setEnabled(dispenser);
        this.dispenseAction.setEnabled(dispenser);
        this.dispenseAction.open.setEnabled(dispenser);
    }

    private String triggerSummary(Trigger trigger, String empty)
    {
        if (trigger == null || trigger.blocks.isEmpty())
        {
            return empty;
        }

        String summary = trigger.blocks.get(0).stringify();

        if (trigger.blocks.size() > 1)
        {
            summary = summary + " +" + (trigger.blocks.size() - 1);
        }

        return this.mc.textRenderer.trimToWidth(summary, 190);
    }

    private void updateTriggerLabels()
    {
        /* Trigger buttons update their own "Edit actions (N)" label. */
    }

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
            case 3 -> this.data.triggerHitEntity;
            case 4 -> this.data.triggerInventoryTick;
            case 5 -> this.data.triggerHeldTick;
            case 6 -> this.data.triggerStopUsing;
            case 7 -> this.data.triggerFinishUsing;
            case 8 -> this.data.triggerProjectileShot;
            case 9 -> this.data.triggerDropped;
            case 10 -> this.data.triggerBlockBroken;
            case 11 -> this.data.triggerSwing;
            default -> null;
        };
    }

    private void selectTab(int index)
    {
        if (index < 0 || index >= TAB_KEYS.length)
        {
            return;
        }

        this.activeTab = index;
        this.tabs.setActive(index);

        for (int i = 0; i < this.tabScrolls.length; i++)
        {
            this.tabScrolls[i].setVisible(i == index);

            if (i == index)
            {
                this.tabScrolls[i].scroll.scrollTo(0);
            }
        }
    }

    private static int clampInt(double value, int min, int max)
    {
        return Math.max(min, Math.min(max, (int) Math.round(value)));
    }

    public CustomItemData getData()
    {
        return this.data;
    }

    public void setSaveCallback(Runnable saveCallback)
    {
        this.saveCallback = saveCallback;
    }

    public void setData(CustomItemData data, boolean allowed)
    {
        boolean wasEmpty = this.data == null;

        this.data = data;
        this.editable = data != null && allowed;
        this.setVisible(data != null);
        this.setEnabled(this.editable);

        if (data == null)
        {
            this.resetSaveTracking();
            return;
        }

        this.loading = true;

        this.name.setText(data.name == null ? "" : data.name);
        this.rarityButton.label = this.rarityLabel();
        this.creativeTabButton.label = this.creativeTabLabel();
        this.animationButton.label = this.animationLabel();
        this.maxStackSize.setValue(data.inventoryEnabled ? 1 : data.maxStackSize);
        this.enchantability.setValue(data.enchantability);
        this.destroySpeed.setValue(data.destroySpeed);
        this.attackDamage.setValue(data.attackDamage);
        this.durability.setValue(data.durability);
        this.useDuration.setValue(data.useDuration);
        this.containerSlot.setStack(itemStackFor(data.containerItem));
        this.fireResistantToggle.toggled(data.fireResistant);
        this.canDestroyAnyBlockToggle.toggled(data.canDestroyAnyBlock);
        this.staysInCraftingGridToggle.toggled(data.staysInCraftingGrid);
        this.damageOnCraftingToggle.toggled(data.damageOnCrafting);

        this.toolTypeButton.label = this.toolTypeLabel();
        this.toolTierButton.label = this.toolTierLabel();
        this.attackSpeed.setValue(data.attackSpeed);
        this.rebuildRepairList();
        this.blockingModelButton.label = this.blockingModelLabel();
        this.armorSlotButton.label = this.armorSlotLabel();
        this.armorPoints.setValue(data.armorPoints);
        this.armorToughness.setValue(data.armorToughness);
        this.armorKnockback.setValue(data.armorKnockback);
        this.armorTexture1Button.label = this.armorTextureLabel(1);
        this.armorTexture2Button.label = this.armorTextureLabel(2);

        this.foodToggle.toggled(data.isFood);
        this.nutrition.setValue(data.nutrition);
        this.saturation.setValue(data.saturation);
        this.eatingResultSlot.setStack(itemStackFor(data.eatingResult));
        this.meatToggle.toggled(data.isMeat);
        this.alwaysEdibleToggle.toggled(data.alwaysEdible);

        this.inventoryToggle.toggled(data.inventoryEnabled);
        this.inventorySize.setValue(data.inventorySize);
        this.inventoryStackSize.setValue(data.inventoryStackSize);
        this.musicDiscToggle.toggled(data.isMusicDisc);
        this.discSoundButton.label = this.discSoundLabel();
        this.discDescription.setText(data.discDescription == null ? "" : data.discDescription);
        this.discLength.setValue(data.discLength);
        this.discComparator.setValue(data.discComparator);
        this.rangedToggle.toggled(data.rangedEnabled);
        this.projectileButton.label = this.projectileLabel();
        this.rangedNoAmmoToggle.toggled(data.rangedNoAmmo);
        this.rangedContinuousToggle.toggled(data.rangedContinuous);
        this.rangedPowerToggle.toggled(data.rangedPowerByUseTime);

        this.fuelToggle.toggled(data.fuelEnabled);
        this.fuelBurnTime.setValue(data.fuelBurnTime);
        this.compostChance.setValue(data.compostChance);
        this.dispenserToggle.toggled(data.dispenserEnabled);
        this.dispenseAction.set(data.triggerDispense);

        this.glowToggle.toggled(data.glow);
        this.textureButton.label = this.textureLabel();
        this.modelButton.label = this.modelLabel();

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updateTriggerLabels();
        this.updateTitle();
        this.updateConditionButtons();
        this.updateItemSlotLabels();
        this.updateAdvancedControls();
        this.updateFoodControls();
        this.rebuildStateLists();
        this.rebuildExtraInfoList();

        this.loading = false;

        if (wasEmpty)
        {
            this.selectTab(this.defaultTab);
        }

        if (this.area.w > 0 && this.area.h > 0)
        {
            this.resize();
        }

        this.resetSaveTracking();
    }

    public void setDefaultTab(int index)
    {
        if (index >= 0 && index < TAB_KEYS.length)
        {
            this.defaultTab = index;
        }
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
    public void resize()
    {
        super.resize();

        if (this.frame != null)
        {
            this.layout();
            this.frame.resize();
            this.updateNoteHeights();
            this.refreshPairs();
            this.frame.resize();
        }
    }

    private void layout()
    {
        this.frame.flex().relative(this).xy(0, 0).wh(1F, 1F);
        this.titleLabel.flex().relative(this.frame).xy(10, 6).w(1F, -20).h(9);
        this.tabs.flex().relative(this.frame).xy(8, 21).w(1F, -16).h(22);
        this.content.flex().relative(this.frame).xy(4, 47).w(1F, -8).h(1F, -51);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.data == null)
        {
            return;
        }

        this.autoSaveTick();
        this.drawPanel(context);
        super.draw(context);
    }

    private void drawPanel(GuiContext context)
    {
        int x = this.frame.area.x;
        int y = this.frame.area.y;
        int w = this.frame.area.w;
        int h = this.frame.area.h;

        if (w <= 0 || h <= 0)
        {
            return;
        }

        int primary = McLib.primaryColor.get() & 0xffffff;

        GuiDraw.drawDropShadow(x, y, x + w, y + h, 10, (0x44 << 24) | primary, primary);
        context.drawContext.fill(x, y, x + w, y + h, 0xff000000);
        GuiDraw.drawRect(x, y, x + w, y + 1, (0x88 << 24) | primary);
    }

    /* Labels for item slots */
    private GuiLabel containerLabel;
    private GuiLabel eatingResultLabel;

    /** Event card with variable chips and trigger button. */
    private class GuiEventCard extends GuiElement
    {
        private final int index;

        GuiEventCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiCustomItemEditor.this.triggerElements[index];

            this.tooltip(IKey.lang(TRIGGER_TIP_KEYS[index]));
            trigger.flex().relative(this).x(8).y(1F, -25).w(1F, -16).h(20);
            this.add(trigger);
        }

        private int chipColor(String chip)
        {
            return switch (chip)
            {
                case "x", "y", "z" -> 0xFF5B3E73;
                case "world" -> 0xFF2F6B46;
                case "block", "state_*" -> 0xFF475E36;
                case "player", "entity" -> 0xFF7A5128;
                case "hand", "face" -> 0xFF2B5F7A;
                case "item", "itemstack" -> 0xFF6A4C2E;
                case "slot", "time", "projectile" -> 0xFF3E5A6B;
                default -> 0xFF444C56;
            };
        }

        private void drawChips(GuiContext context, int startX, int startY, int maxWidth, int maxY)
        {
            String[] chips = TRIGGER_CHIPS[this.index];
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

                GuiDraw.drawRect(cx, cy, cx + cw, cy + 10, 0xFF11161C);
                GuiDraw.drawRect(cx + 1, cy + 1, cx + cw - 1, cy + 9, this.chipColor(chip));
                context.drawContext.drawTextWithShadow(this.font, chip, cx + 4, cy + 1, 0xfff0f0f0);
                cx += cw + 3;
            }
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
            int titleHeight = GuiDraw.drawMultiText(this.font, title, x + 8, y + 5, 0xffffff,
                Math.max(20, w - 16), 10);

            this.drawChips(context, x + 8, y + 5 + titleHeight + 3, w - 16, y + h - 28);
            super.draw(context);
        }
    }

    private static class GuiPanel extends GuiElement
    {
        private final int background;
        private final int border;

        GuiPanel(MinecraftClient mc, int background, int border)
        {
            super(mc);

            this.background = background;
            this.border = border;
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
                GuiDraw.drawRect(x, y, x + w, y + h, this.background);
                GuiDraw.drawRect(x, y, x + w, y + 1, this.border);
                GuiDraw.drawRect(x, y + h - 1, x + w, y + h, this.border);
                GuiDraw.drawRect(x, y, x + 1, y + h, this.border);
                GuiDraw.drawRect(x + w - 1, y, x + w, y + h, this.border);
            }

            super.draw(context);
        }
    }

    /** Bottom tab strip with a primary-color underline for the active tab. */
    private static class TabStrip extends GuiElement
    {
        private final String[] keys;
        private final IntConsumer callback;
        private int active;

        TabStrip(MinecraftClient mc, String[] keys, IntConsumer callback)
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
}
