package mchorse.mappet.client.gui.elements;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiCreativeTabsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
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
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Armor editor modeled after MCreator's Armor mod element (four pieces in one entry). */
public class GuiArmorEditor extends GuiElement
{
    private static final int TAB_DISPLAY = 0;
    private static final int TAB_PROPERTIES = 1;
    private static final int TAB_TRIGGERS = 2;
    private static final String[] TAB_KEYS = {
        "mappet.gui.armor.tab.display",
        "mappet.gui.armor.tab.properties",
        "mappet.gui.armor.tab.triggers"
    };
    private static final String[] PIECES = {"head", "chest", "legs", "feet"};
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.armor.trigger.helmet",
        "mappet.gui.armor.trigger.chestplate",
        "mappet.gui.armor.trigger.leggings",
        "mappet.gui.armor.trigger.boots"
    };
    private static final String[][] TRIGGER_CHIPS = {
        {"x", "y", "z", "world", "entity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack"},
        {"x", "y", "z", "world", "entity", "itemstack"}
    };

    private static List<String> ALL_ITEM_IDS;

    private CustomItemData data;
    private boolean editable;
    private boolean loading;
    private String selectedSlot = "head";
    private Runnable saveCallback;
    private NbtCompound lastSavedTag;
    private NbtCompound observedTag;
    private long lastChangeAt;
    private long lastCheckAt;
    private int activeTab = TAB_DISPLAY;

    private final ArmorTabStrip tabStrip;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];

    /* Display: armor set (MCreator style, four pieces) */
    private GuiElement setPanel;
    private final GuiElement[] setAdvancedCards = new GuiElement[4];
    private final GuiItemPreviewElement[] setPreviews = new GuiItemPreviewElement[4];
    private final GuiToggleElement[] setEnableToggles = new GuiToggleElement[4];
    private final GuiTextElement[] setNames = new GuiTextElement[4];
    private final GuiButtonElement[] setAdvancedButtons = new GuiButtonElement[4];
    private final GuiElement[] setAdvancedBoxes = new GuiElement[4];
    private final GuiButtonElement[] setTextureButtons = new GuiButtonElement[4];
    private final GuiToggleElement[] setGlowToggles = new GuiToggleElement[4];
    private final boolean[] setAdvancedExpanded = new boolean[4];

    /* Display: legacy single armor piece */
    private GuiElement legacyPanel;
    private final GuiButtonElement[] pieceButtons = new GuiButtonElement[PIECES.length];
    private final GuiItemPreviewElement legacyPreview;
    private final GuiLabel legacyPreviewItemId;
    private final GuiToggleElement legacyEnableToggle;
    private final GuiLabel legacyNameLabel;
    private final GuiTextElement legacyName;
    private final GuiButtonElement legacyAdvancedButton;
    private final GuiElement legacyAdvancedBox;
    private GuiElement legacyAdvancedHost;
    private GuiElement generalGroup;
    private final GuiButtonElement legacyModelButton;
    private final GuiButtonElement legacyTextureButton;
    private final GuiToggleElement legacyGlowToggle;
    private boolean legacyAdvancedExpanded;
    private GuiLabel legacyPieceTitleLabel;

    /* Properties */
    private final GuiButtonElement armorTexture1Button;
    private final GuiButtonElement armorTexture2Button;
    private final GuiFacadeTextureElement layer1Preview;
    private final GuiFacadeTextureElement layer2Preview;
    private final GuiButtonElement creativeTabButton;
    private final GuiButtonElement equipSoundButton;
    private final GuiIconElement playEquipSoundButton;
    private final GuiTrackpadElement durability;
    private final GuiTrackpadElement armorPoints;
    private final GuiLabel absorptionLabel;
    private final GuiElement legacyAbsorptionBox;
    private final GuiElement setAbsorptionBox;
    private final GuiTrackpadElement[] setArmorPoints = new GuiTrackpadElement[4];
    private final GuiTrackpadElement enchantability;
    private final GuiTrackpadElement armorToughness;
    private final GuiTrackpadElement armorKnockback;
    private final GuiLabel repairEmptyLabel;
    private final GuiElement repairList;
    private final GuiButtonElement addRepairButton;

    /* Triggers */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    public GuiArmorEditor(MinecraftClient mc)
    {
        super(mc);

        int header = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.tabStrip = new ArmorTabStrip(mc, TAB_KEYS, this::selectTab);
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

        /* Display: armor set pieces */
        for (int i = 0; i < 4; i++)
        {
            final int index = i;
            String slotKey = PIECES[i];

            this.setPreviews[i] = new GuiItemPreviewElement(mc, () -> this.setPiecePreviewStack(index));
            this.setEnableToggles[i] = new GuiToggleElement(mc, IKey.lang("mappet.gui.armor.enable." + slotKey), b ->
            {
                if (this.data != null && !this.loading && this.editable && this.data.armorSet)
                {
                    this.data.armorPieceEnabled[index] = b.isToggled();
                }
            });
            this.setNames[i] = new GuiTextElement(mc, 1000, text ->
            {
                if (this.data != null && !this.loading && this.editable && this.data.armorSet)
                {
                    this.data.armorPieceNames[index] = text == null ? "" : text;
                }
            });
            this.setAdvancedButtons[i] = new GuiButtonElement(mc, this.setAdvancedLabel(index),
                b -> this.toggleSetAdvanced(index));
            this.setTextureButtons[i] = new GuiButtonElement(mc, this.setPieceTextureLabel(index),
                b -> this.openPieceTexturePicker(index));
            this.setGlowToggles[i] = new GuiToggleElement(mc, IKey.lang("mappet.gui.armor.glow"), b ->
            {
                if (this.data != null && !this.loading && this.editable && this.data.armorSet)
                {
                    this.data.armorPieceGlow[index] = b.isToggled();
                }
            });
            this.setArmorPoints[i] = trackpad(0, 100, true, v ->
            {
                if (this.data != null) this.data.armorPiecePoints[index] = clampInt(v, 0, 100);
            });
        }

        /* Display: legacy single piece controls */
        for (int i = 0; i < PIECES.length; i++)
        {
            final String slot = PIECES[i];
            this.pieceButtons[i] = new GuiButtonElement(mc, IKey.lang("mappet.gui.armor.piece." + slot),
                b -> this.selectLegacyPiece(slot));
        }

        this.legacyPreview = new GuiItemPreviewElement(mc, this::previewStack);
        this.legacyPreviewItemId = Elements.label(IKey.str("")).color(0x999999);
        this.legacyEnableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.armor.enable.head"), b ->
        {
            if (this.data == null || this.loading || !this.editable || this.data.armorSet)
            {
                return;
            }

            this.data.armorSlot = b.isToggled() ? this.selectedSlot : "none";
            this.updatePieceLabels();
        });
        this.legacyNameLabel = Elements.label(IKey.lang("mappet.gui.armor.name.head")).color(0xcccccc);
        this.legacyName = new GuiTextElement(mc, 1000, text ->
        {
            if (this.data != null && !this.loading && this.editable && !this.data.armorSet)
            {
                this.data.name = text == null ? "" : text;
            }
        });
        this.legacyAdvancedButton = new GuiButtonElement(mc, this.legacyAdvancedLabel(), b -> this.toggleLegacyAdvanced());
        this.legacyAdvancedBox = new GuiElement(mc);
        this.legacyModelButton = new GuiButtonElement(mc, this.legacyModelLabel(), b -> this.openModelPicker());
        this.legacyTextureButton = new GuiButtonElement(mc, this.legacyTextureLabel(), b -> this.openTexturePicker());
        this.legacyGlowToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.armor.glow"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.glow = b.isToggled();
            }
        });

        /* Properties */
        this.armorTexture1Button = new GuiButtonElement(mc, this.armorTextureLabel(1),
            b -> this.openArmorTexturePicker(1));
        this.armorTexture2Button = new GuiButtonElement(mc, this.armorTextureLabel(2),
            b -> this.openArmorTexturePicker(2));
        this.layer1Preview = new GuiFacadeTextureElement(mc, () -> Blocks.AIR.getDefaultState(),
            () -> this.armorTextureId(1), () -> Direction.UP);
        this.layer2Preview = new GuiFacadeTextureElement(mc, () -> Blocks.AIR.getDefaultState(),
            () -> this.armorTextureId(2), () -> Direction.UP);
        this.creativeTabButton = new GuiButtonElement(mc, this.creativeTabLabel(), b -> this.openCreativeTabSelector());
        this.equipSoundButton = new GuiButtonElement(mc, this.equipSoundLabel(), b -> this.openEquipSoundPicker());
        this.playEquipSoundButton = new GuiIconElement(mc, Icons.PLAY, b -> this.playEquipSound());
        this.durability = trackpad(0, 1000000, true, v ->
        {
            if (this.data != null) this.data.durability = clampInt(v, 0, 1000000);
        });
        this.armorPoints = trackpad(0, 100, true, v ->
        {
            if (this.data != null) this.data.armorPoints = clampInt(v, 0, 100);
        });
        this.absorptionLabel = Elements.label(IKey.str(I18n.translate("mappet.gui.armor.absorption", "")))
            .color(0xcccccc);
        this.legacyAbsorptionBox = new GuiElement(mc);
        this.legacyAbsorptionBox.flex().column(3).vertical().stretch();
        this.legacyAbsorptionBox.add(this.absorptionLabel, this.armorPoints.marginTop(1));
        this.setAbsorptionBox = new GuiElement(mc);
        this.setAbsorptionBox.flex().column(3).vertical().stretch();
        this.enchantability = trackpad(0, 1000, true, v ->
        {
            if (this.data != null) this.data.enchantability = clampInt(v, 0, 1000);
        });
        this.armorToughness = trackpad(0, 100, false, v ->
        {
            if (this.data != null) this.data.armorToughness = Math.max(0D, Math.min(100D, v));
        });
        this.armorToughness.increment(0.1);
        this.armorKnockback = trackpad(0, 10, false, v ->
        {
            if (this.data != null) this.data.armorKnockback = Math.max(0D, Math.min(10D, v));
        });
        this.armorKnockback.increment(0.05);
        this.repairEmptyLabel = Elements.label(IKey.lang("mappet.gui.armor.repair_empty")).color(0x999999);
        this.repairList = new GuiElement(mc);
        this.repairList.flex().column(3).vertical().stretch();
        this.addRepairButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.armor.repair_add"),
            b -> this.openRepairItemPicker());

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

    private static int clampInt(double value, int min, int max)
    {
        return Math.max(min, Math.min(max, (int) Math.round(value)));
    }

    private GuiElement group(GuiElement title, GuiElement... children)
    {
        Panel panel = new Panel(this.mc);

        panel.flex().column(4).vertical().stretch().padding(8);
        panel.add(title);

        for (GuiElement child : children)
        {
            panel.add(child);
        }

        return panel;
    }

    private GuiElement group(String titleKey, int header, GuiElement... children)
    {
        return this.group(Elements.label(IKey.lang(titleKey)).color(0xffffff).background(header), children);
    }

    private GuiLabel label(String key)
    {
        return Elements.label(IKey.lang(key)).color(0xcccccc);
    }

    private void buildTabs(int header)
    {
        /* Display: armor set */
        GuiScrollElement display = this.tabScrolls[TAB_DISPLAY];
        this.setPanel = new GuiElement(this.mc);
        this.setPanel.flex().column(5).vertical().stretch();

        for (int i = 0; i < 4; i++)
        {
            Panel card = new Panel(this.mc);
            card.flex().column(4).vertical().stretch().padding(8);

            GuiElement head = new GuiElement(this.mc);
            head.flex().h(84);

            this.setPreviews[i].flex().relative(head).xy(0, 0).wh(72, 72);
            this.setEnableToggles[i].flex().relative(head).xy(80, 0).w(1F, -80).h(20);

            GuiLabel nameLabel = Elements.label(IKey.lang("mappet.gui.armor.name." + PIECES[i]))
                .color(0xcccccc);
            nameLabel.flex().relative(head).xy(80, 24).w(1F, -80).h(9);

            this.setNames[i].flex().relative(head).xy(80, 36).w(1F, -80).h(20);
            this.setAdvancedButtons[i].flex().relative(head).xy(80, 62).w(1F, -80).h(20);

            head.add(this.setPreviews[i], this.setEnableToggles[i], nameLabel, this.setNames[i],
                this.setAdvancedButtons[i]);
            card.add(head);

            GuiElement adv = new GuiElement(this.mc);
            adv.flex().column(4).vertical().stretch();
            this.setTextureButtons[i].flex().h(20);
            this.setGlowToggles[i].flex().h(20);

            GuiLabel texLabel = Elements.label(IKey.lang("mappet.gui.armor.field.texture"))
                .color(0xcccccc);
            texLabel.flex().h(9);
            adv.add(texLabel, this.setTextureButtons[i], this.setGlowToggles[i].marginTop(2));
            this.setAdvancedBoxes[i] = adv;
            this.setAdvancedCards[i] = card;

            this.setPanel.add(card.marginTop(i == 0 ? 2 : 6));
        }

        /* Display: legacy single armor piece */
        this.legacyPanel = new GuiElement(this.mc);
        this.legacyPanel.flex().column(5).vertical().stretch();

        for (GuiButtonElement button : this.pieceButtons)
        {
            button.flex().h(20);
        }

        GuiElement pieceRow = new GuiElement(this.mc);
        pieceRow.flex().h(20);

        for (int i = 0; i < PIECES.length; i++)
        {
            this.pieceButtons[i].flex().relative(pieceRow).x(i / (float) PIECES.length, 1).y(0)
                .w(1F / PIECES.length, -4).h(20);
            pieceRow.add(this.pieceButtons[i]);
        }

        this.legacyPanel.add(this.group("mappet.gui.armor.section_piece_type", header, pieceRow).marginTop(2));

        this.legacyPreview.flex().h(120);
        this.legacyNameLabel.flex().h(9);
        this.legacyName.flex().h(20);
        this.legacyEnableToggle.flex().h(20);
        this.legacyAdvancedButton.flex().h(20);
        this.legacyModelButton.flex().h(20);
        this.legacyTextureButton.flex().h(20);
        this.legacyGlowToggle.flex().h(20);

        this.legacyAdvancedBox.flex().column(4).vertical().stretch();
        this.legacyAdvancedBox.add(this.label("mappet.gui.armor.model"), this.legacyModelButton,
            this.label("mappet.gui.armor.field.texture").marginTop(3), this.legacyTextureButton,
            this.legacyGlowToggle.marginTop(3));

        this.legacyPieceTitleLabel = Elements.label(IKey.str(I18n.translate("mappet.gui.armor.section_piece",
            I18n.translate("mappet.gui.armor.piece.head")))).color(0xffffff).background(header);

        GuiElement legacyPiece = this.group(this.legacyPieceTitleLabel,
            this.legacyPreview,
            this.legacyPreviewItemId.marginTop(2),
            this.legacyNameLabel.marginTop(4),
            this.legacyName.marginTop(1),
            this.legacyEnableToggle.marginTop(4),
            this.legacyAdvancedButton.marginTop(4));
        this.legacyAdvancedHost = legacyPiece;
        this.legacyPanel.add(legacyPiece.marginTop(6));

        /* Properties */
        GuiScrollElement properties = this.tabScrolls[TAB_PROPERTIES];
        this.armorTexture1Button.flex().h(20);
        this.armorTexture2Button.flex().h(20);
        this.layer1Preview.flex().wh(48, 48);
        this.layer2Preview.flex().wh(48, 48);
        this.creativeTabButton.flex().h(20);
        this.equipSoundButton.flex().h(20);
        this.playEquipSoundButton.flex().wh(20, 20);
        this.durability.flex().h(20);
        this.armorPoints.flex().h(20);
        this.enchantability.flex().h(20);
        this.armorToughness.flex().h(20);
        this.armorKnockback.flex().h(20);
        this.addRepairButton.flex().h(20);

        GuiElement soundRow = new GuiElement(this.mc);
        soundRow.flex().h(20);
        this.equipSoundButton.flex().relative(soundRow).xy(0, 0).w(1F, -24).h(20);
        this.playEquipSoundButton.flex().relative(soundRow).x(1F, -20).y(0).wh(20, 20);
        soundRow.add(this.equipSoundButton, this.playEquipSoundButton);

        GuiElement previewRow = new GuiElement(this.mc);
        previewRow.flex().h(64);
        this.layer1Preview.flex().relative(previewRow).xy(0, 0).wh(48, 48);
        this.layer2Preview.flex().relative(previewRow).x(0.5F, 4).y(0).wh(48, 48);

        GuiElement layer1Label = Elements.label(IKey.lang("mappet.gui.armor.layer_preview1")).color(0x999999);
        GuiElement layer2Label = Elements.label(IKey.lang("mappet.gui.armor.layer_preview2")).color(0x999999);
        layer1Label.flex().relative(previewRow).xy(0, 50).w(0.5F, -8).h(9);
        layer2Label.flex().relative(previewRow).x(0.5F, 4).y(50).w(0.5F, -8).h(9);
        previewRow.add(this.layer1Preview, this.layer2Preview, layer1Label, layer2Label);

        /* Armor set absorption fields row */
        GuiElement absorptionRow = new GuiElement(this.mc);
        absorptionRow.flex().h(34);

        for (int i = 0; i < 4; i++)
        {
            GuiLabel pieceLabel = Elements.label(IKey.lang("mappet.gui.armor.piece." + PIECES[i])).color(0x999999);
            pieceLabel.flex().relative(absorptionRow).x(i / 4F, 2).y(0).w(1F / 4F, -4).h(9);
            this.setArmorPoints[i].flex().relative(absorptionRow).x(i / 4F, 2).y(12).w(1F / 4F, -4).h(20);
            absorptionRow.add(pieceLabel, this.setArmorPoints[i]);
        }

        this.setAbsorptionBox.add(this.label("mappet.gui.armor.absorption_all").marginTop(3),
            absorptionRow.marginTop(1));

        properties.add(this.group("mappet.gui.armor.section_layers", header,
            previewRow,
            this.label("mappet.gui.armor.layer1").marginTop(3), this.armorTexture1Button,
            this.label("mappet.gui.armor.layer2").marginTop(3), this.armorTexture2Button).marginTop(2));

        GuiElement general = this.group("mappet.gui.armor.section_general", header,
            this.label("mappet.gui.armor.creative_tabs"), this.creativeTabButton,
            this.label("mappet.gui.armor.equip_sound").marginTop(3), soundRow,
            this.label("mappet.gui.armor.durability").marginTop(3), this.durability,
            this.label("mappet.gui.armor.enchantability").marginTop(3), this.enchantability,
            this.label("mappet.gui.armor.toughness").marginTop(3), this.armorToughness,
            this.label("mappet.gui.armor.knockback").marginTop(3), this.armorKnockback).marginTop(6);
        this.generalGroup = general;
        properties.add(general);

        properties.add(this.group("mappet.gui.armor.section_repair", header,
            this.repairEmptyLabel,
            this.repairList.marginTop(1),
            this.addRepairButton.marginTop(2)).marginTop(6));

        /* Triggers */
        GuiScrollElement triggers = this.tabScrolls[TAB_TRIGGERS];
        final int columns = 4;

        triggers.add(this.label("mappet.gui.armor.triggers_hint"));

        for (int start = 0; start < TRIGGER_LABELS.length; start += columns)
        {
            GuiElement row = new GuiElement(this.mc);
            row.flex().h(92);

            for (int col = 0; col < columns; col++)
            {
                int index = start + col;

                if (index >= TRIGGER_LABELS.length)
                {
                    break;
                }

                TriggerCard card = new TriggerCard(this.mc, index);
                card.flex().relative(row).x(col / (float) columns, 2).y(0).w(1F / columns, -4).h(92);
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

    public GuiArmorEditor setSaveCallback(Runnable saveCallback)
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

        boolean isSet = data.armorSet;
        GuiScrollElement display = this.tabScrolls[TAB_DISPLAY];

        if (isSet)
        {
            if (this.legacyPanel.hasParent())
            {
                this.legacyPanel.removeFromParent();
            }

            if (!this.setPanel.hasParent())
            {
                display.add(this.setPanel);
            }

            this.setPanel.setVisible(true);
            this.legacyPanel.setVisible(false);
        }
        else
        {
            if (this.setPanel.hasParent())
            {
                this.setPanel.removeFromParent();
            }

            if (!this.legacyPanel.hasParent())
            {
                display.add(this.legacyPanel);
            }

            this.legacyPanel.setVisible(true);
            this.setPanel.setVisible(false);
        }

        if (this.legacyAbsorptionBox.hasParent())
        {
            this.legacyAbsorptionBox.removeFromParent();
        }

        if (this.setAbsorptionBox.hasParent())
        {
            this.setAbsorptionBox.removeFromParent();
        }

        GuiElement activeAbsorption = isSet ? this.setAbsorptionBox : this.legacyAbsorptionBox;
        activeAbsorption.setVisible(true);
        this.generalGroup.add(activeAbsorption.marginTop(3));

        this.armorTexture1Button.label = this.armorTextureLabel(1);
        this.armorTexture2Button.label = this.armorTextureLabel(2);
        this.creativeTabButton.label = this.creativeTabLabel();
        this.equipSoundButton.label = this.equipSoundLabel();
        this.durability.setValue(data.durability);
        this.enchantability.setValue(data.enchantability);
        this.armorToughness.setValue(data.armorToughness);
        this.armorKnockback.setValue(data.armorKnockback);

        if (isSet)
        {
            for (int i = 0; i < 4; i++)
            {
                this.setEnableToggles[i].toggled(data.armorPieceEnabled[i]);
                this.setNames[i].setText(data.armorPieceNames[i] == null ? "" : data.armorPieceNames[i]);
                this.setArmorPoints[i].setValue(data.armorPiecePoints[i]);
                this.setGlowToggles[i].toggled(data.armorPieceGlow[i]);
                this.setTextureButtons[i].label = this.setPieceTextureLabel(i);
                this.syncSetAdvancedBox(i);
                this.setAdvancedButtons[i].label = this.setAdvancedLabel(i);
            }
        }
        else
        {
            String slot = CustomItemData.normalizeArmorSlot(data.armorSlot);
            boolean enabled = !"none".equals(slot);
            this.selectedSlot = enabled ? slot : "head";
            this.legacyEnableToggle.toggled(enabled);
            this.legacyName.setText(data.name == null ? "" : data.name);
            this.legacyModelButton.label = this.legacyModelLabel();
            this.legacyTextureButton.label = this.legacyTextureLabel();
            this.legacyGlowToggle.toggled(data.glow);
            this.syncLegacyAdvancedBox();
            this.legacyAdvancedButton.label = this.legacyAdvancedLabel();
            this.armorPoints.setValue(data.armorPoints);
        }

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updatePieceLabels();
        this.updatePreviewInfo();
        this.updateTriggerLabels();
        this.rebuildRepairList();
        this.layer1Preview.invalidate();
        this.layer2Preview.invalidate();

        this.loading = false;
        this.resetSaveTracking();
        this.selectTab(this.activeTab);
    }

    /* Armor set display helpers */

    private String effectivePieceRegistryId(int index)
    {
        if (this.data == null)
        {
            return "";
        }

        String id = this.data.armorPieceRegistryIds[index];

        if (this.data.armorSet && (id == null || id.isEmpty()) && this.data.getId() != null
            && Mappet.customItems != null)
        {
            CustomItemData synced = Mappet.customItems.getDefinition(this.data.getId());

            if (synced != null && synced.armorSet)
            {
                id = synced.armorPieceRegistryIds[index];
            }
        }

        return id == null ? "" : id;
    }

    private ItemStack setPiecePreviewStack(int index)
    {
        String pieceId = this.effectivePieceRegistryId(index);

        if (pieceId.isEmpty() || Mappet.customItems == null)
        {
            return ItemStack.EMPTY;
        }

        Item item = Mappet.customItems.getItemInstance(pieceId);

        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private String setPieceTexture(int index)
    {
        if (this.data == null || this.data.armorPieceTextures[index] == null)
        {
            return "";
        }

        return this.data.armorPieceTextures[index];
    }

    private IKey setPieceTextureLabel(int index)
    {
        String value = this.setPieceTexture(index);

        return IKey.str(I18n.translate("mappet.gui.armor.texture_button",
            value.isEmpty() ? I18n.translate("mappet.gui.items.texture_default") : value));
    }

    private void openPieceTexturePicker(int index)
    {
        if (this.data == null || !this.editable || !this.data.armorSet)
        {
            return;
        }

        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            if (this.data != null)
            {
                this.data.armorPieceTextures[index] = texture == null ? "" : texture.toString();
                this.setTextureButtons[index].label = this.setPieceTextureLabel(index);
            }
        }, CustomBlockTextures.getAvailableForItems());
        String current = this.setPieceTexture(index);

        overlay.set(current.isEmpty() ? null : Identifier.tryParse(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey setAdvancedLabel(int index)
    {
        return IKey.str(I18n.translate("mappet.gui.armor.advanced_button",
            I18n.translate("mappet.gui.armor.advanced." + PIECES[index]),
            I18n.translate(this.setAdvancedExpanded[index] ? "mappet.gui.armor.advanced_collapse"
                : "mappet.gui.armor.advanced_expand")));
    }

    private void toggleSetAdvanced(int index)
    {
        this.setAdvancedExpanded[index] = !this.setAdvancedExpanded[index];
        this.syncSetAdvancedBox(index);
        this.setAdvancedButtons[index].label = this.setAdvancedLabel(index);
        this.resize();
    }

    private void syncSetAdvancedBox(int index)
    {
        GuiElement box = this.setAdvancedBoxes[index];
        GuiElement card = this.setAdvancedCards[index];

        if (box == null || card == null)
        {
            return;
        }

        boolean show = this.setAdvancedExpanded[index];
        box.setVisible(show);

        if (show && !box.hasParent())
        {
            card.add(box.marginTop(2));
        }
        else if (!show && box.hasParent())
        {
            box.removeFromParent();
        }
    }

    private void syncLegacyAdvancedBox()
    {
        boolean show = this.legacyAdvancedExpanded;
        this.legacyAdvancedBox.setVisible(show);

        if (show && !this.legacyAdvancedBox.hasParent() && this.legacyAdvancedHost != null)
        {
            this.legacyAdvancedHost.add(this.legacyAdvancedBox.marginTop(2));
        }
        else if (!show && this.legacyAdvancedBox.hasParent())
        {
            this.legacyAdvancedBox.removeFromParent();
        }
    }

    /* Legacy single-piece display helpers */

    private void updatePieceLabels()
    {
        String slot = this.selectedSlot;
        int primary = McLib.primaryColor.get() & 0xffffff;

        for (int i = 0; i < PIECES.length; i++)
        {
            boolean active = PIECES[i].equals(slot);
            this.pieceButtons[i].color(active ? primary : 0x22262B);
            this.pieceButtons[i].textColor(active ? 0xffffff : 0xdddddd, true);
        }

        if (this.legacyPieceTitleLabel != null)
        {
            this.legacyPieceTitleLabel.label = IKey.str(I18n.translate("mappet.gui.armor.section_piece",
                I18n.translate("mappet.gui.armor.piece." + slot)));
        }

        this.legacyEnableToggle.label(IKey.lang("mappet.gui.armor.enable." + slot));
        this.legacyNameLabel.label = IKey.lang("mappet.gui.armor.name." + slot);
        this.legacyAdvancedButton.label = this.legacyAdvancedLabel();
        this.absorptionLabel.label = IKey.str(I18n.translate("mappet.gui.armor.absorption",
            I18n.translate("mappet.gui.armor.piece." + slot).toLowerCase()));
        this.resize();
    }

    private void selectLegacyPiece(String slot)
    {
        if (this.data == null || !this.editable || this.data.armorSet)
        {
            return;
        }

        this.selectedSlot = slot;
        this.data.armorSlot = slot;
        this.legacyEnableToggle.toggled(true);
        this.updatePieceLabels();
    }

    private IKey legacyAdvancedLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.armor.advanced_button",
            I18n.translate("mappet.gui.armor.advanced." + this.selectedSlot),
            I18n.translate(this.legacyAdvancedExpanded ? "mappet.gui.armor.advanced_collapse"
                : "mappet.gui.armor.advanced_expand")));
    }

    private void toggleLegacyAdvanced()
    {
        this.legacyAdvancedExpanded = !this.legacyAdvancedExpanded;
        this.syncLegacyAdvancedBox();
        this.legacyAdvancedButton.label = this.legacyAdvancedLabel();
        this.resize();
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

    /* Legacy preview helpers */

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
        this.legacyPreviewItemId.label = IKey.str(registryId.isEmpty() ? ""
            : CustomContentHelper.customItemIdentifier(registryId).toString());
    }

    private String legacyModelLabelText()
    {
        if (this.data == null)
        {
            return I18n.translate("mappet.gui.armor.model_normal");
        }

        if ("custom".equals(this.data.modelType) && this.data.model != null && !this.data.model.isEmpty())
        {
            return "JSON: " + this.data.model;
        }

        return I18n.translate("tool".equals(this.data.modelType)
            ? "mappet.gui.armor.model_normal" : "mappet.gui.armor.model_flat");
    }

    private IKey legacyModelLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.armor.model_button", this.legacyModelLabelText()));
    }

    private void openModelPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String normal = I18n.translate("mappet.gui.armor.model_normal");
        String flat = I18n.translate("mappet.gui.armor.model_flat");
        List<String> labels = new ArrayList<String>();

        labels.add(normal);
        labels.add(flat);

        for (String model : CustomBlockTextures.getModels())
        {
            labels.add("JSON: " + model);
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.armor.model_picker"), false, labels, value ->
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
                        this.legacyTextureButton.label = this.legacyTextureLabel();
                    }
                }
            }

            this.legacyModelButton.label = this.legacyModelLabel();
        });

        overlay.set(this.legacyModelLabelText());
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private IKey legacyTextureLabel()
    {
        String texture = this.data == null || this.data.texture == null || this.data.texture.isEmpty()
            ? I18n.translate("mappet.gui.items.texture_default") : this.data.texture;

        return IKey.str(I18n.translate("mappet.gui.armor.texture_button", texture));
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
                this.legacyTextureButton.label = this.legacyTextureLabel();
            }
        }, CustomBlockTextures.getAvailableForItems());
        Identifier current = this.data.texture == null || this.data.texture.isEmpty()
            ? null : Identifier.tryParse(this.data.texture);

        overlay.set(current);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    /* Properties */

    private String armorTexture(int layer)
    {
        if (this.data == null)
        {
            return "";
        }

        String value = layer == 1 ? this.data.armorTexture1 : this.data.armorTexture2;

        return value == null ? "" : value;
    }

    private Identifier armorTextureId(int layer)
    {
        String value = this.armorTexture(layer);

        return value.isEmpty() ? null : Identifier.tryParse(value);
    }

    private IKey armorTextureLabel(int layer)
    {
        String value = this.armorTexture(layer);

        return IKey.str(I18n.translate("mappet.gui.armor.layer_button", layer,
            value.isEmpty() ? I18n.translate("mappet.gui.armor.layer_none") : value));
    }

    private void openArmorTexturePicker(int layer)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            if (this.data == null)
            {
                return;
            }

            String value = texture == null ? "" : texture.toString();

            if (layer == 1)
            {
                this.data.armorTexture1 = value;
                this.armorTexture1Button.label = this.armorTextureLabel(1);
                this.layer1Preview.invalidate();
            }
            else
            {
                this.data.armorTexture2 = value;
                this.armorTexture2Button.label = this.armorTextureLabel(2);
                this.layer2Preview.invalidate();
            }
        }, CustomBlockTextures.getArmorTextures());

        overlay.set(this.armorTextureId(layer));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey creativeTabLabel()
    {
        String summary = this.data == null ? "" : CustomContentHelper.creativeTabsSummary(this.data.creativeTabs);

        return IKey.str(I18n.translate("mappet.gui.armor.creative_tabs_button",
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

    private IKey equipSoundLabel()
    {
        String value = this.data == null || this.data.equipSound == null ? "" : this.data.equipSound;

        return IKey.str(I18n.translate("mappet.gui.armor.equip_sound_button",
            value.isEmpty() ? I18n.translate("mappet.gui.armor.equip_sound_default") : value));
    }

    private void openEquipSoundPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, sound ->
        {
            if (this.data != null)
            {
                this.data.equipSound = sound == null ? "" : sound.toString();
                this.equipSoundButton.label = this.equipSoundLabel();
            }
        });

        String current = this.data.equipSound;
        overlay.set(current == null || current.isEmpty() ? null : Identifier.tryParse(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void playEquipSound()
    {
        if (this.mc.player == null)
        {
            return;
        }

        Identifier id = this.armorSoundId();
        SoundEvent sound = id == null ? SoundEvents.ITEM_ARMOR_EQUIP_GENERIC : Registries.SOUND_EVENT.get(id);

        if (sound == null)
        {
            sound = SoundEvents.ITEM_ARMOR_EQUIP_GENERIC;
        }

        this.mc.getSoundManager().play(PositionedSoundInstance.master(sound, 1F, 1F));
    }

    private Identifier armorSoundId()
    {
        if (this.data == null || this.data.equipSound == null || this.data.equipSound.isEmpty())
        {
            return null;
        }

        return Identifier.tryParse(this.data.equipSound);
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
            IKey.lang("mappet.gui.armor.repair_picker"), false, allItemIds(), value ->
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
                ? I18n.translate("mappet.gui.armor.repair_pick") : id)).color(0xffffff);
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
            remove.tooltip(IKey.lang("mappet.gui.armor.repair_remove"));
            remove.flex().relative(row).x(1F, -18).y(2).wh(18, 18);
            row.add(slot, label, remove);
            this.repairList.add(row);
        }

        this.resize();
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

    /* Triggers */

    private Trigger triggerFor(int index)
    {
        if (this.data == null)
        {
            return null;
        }

        return switch (index)
        {
            case 0 -> this.data.triggerHelmetTick;
            case 1 -> this.data.triggerChestplateTick;
            case 2 -> this.data.triggerLeggingsTick;
            case 3 -> this.data.triggerBootsTick;
            default -> null;
        };
    }

    private void updateTriggerLabels()
    {
        /* Trigger buttons update their own "Edit actions (N)" label. */
    }

    private class TriggerCard extends GuiElement
    {
        private final int index;

        TriggerCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiArmorEditor.this.triggerElements[index];
            trigger.flex().relative(this).x(6).y(1F, -24).w(1F, -12).h(20);
            this.tooltip(IKey.lang("mappet.gui.armor.trigger_tip"));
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
            GuiArmorEditor.this.drawTriggerChips(context, this.index, x + 6, y + 5 + titleHeight + 3,
                w - 12, y + h - 27);
            super.draw(context);
        }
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

    /** Tab strip with scaled titles and a primary-color underline. */
    private static class ArmorTabStrip extends GuiElement
    {
        private final String[] keys;
        private final java.util.function.IntConsumer callback;
        private int active;

        ArmorTabStrip(MinecraftClient mc, String[] keys, java.util.function.IntConsumer callback)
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
