package mchorse.mappet.client.gui.elements;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.BoundingBoxData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiCreativeTabsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mappet.client.renders.block.CustomModelBounds;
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
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Plant editor modeled after MCreator's Plant mod element (without world generation). */
public class GuiPlantEditor extends GuiElement
{
    private static final int TAB_DISPLAY = 0;
    private static final int TAB_HITBOX = 1;
    private static final int TAB_PROPERTIES = 2;
    private static final int TAB_ADVANCED = 3;
    private static final int TAB_TRIGGERS = 4;
    private static final String[] TAB_KEYS = {
        "mappet.gui.plants.tab.display",
        "mappet.gui.plants.tab.hitbox",
        "mappet.gui.plants.tab.properties",
        "mappet.gui.plants.tab.advanced",
        "mappet.gui.plants.tab.triggers"
    };
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.plants.trigger.interact",
        "mappet.gui.plants.trigger.place",
        "mappet.gui.plants.trigger.neighbor",
        "mappet.gui.plants.trigger.tick",
        "mappet.gui.plants.trigger.break",
        "mappet.gui.plants.trigger.explosion",
        "mappet.gui.plants.trigger.click",
        "mappet.gui.plants.trigger.collision",
        "mappet.gui.plants.trigger.placed_by",
        "mappet.gui.plants.trigger.walk",
        "mappet.gui.plants.trigger.projectile",
        "mappet.gui.plants.trigger.random"
    };
    private static final String[] ACTION_SOUNDS = {"break", "step", "place", "hit", "fall"};
    private static final String[] ACTION_KEYS = {
        "mappet.gui.blocks.action_sound.break",
        "mappet.gui.blocks.action_sound.step",
        "mappet.gui.blocks.action_sound.place",
        "mappet.gui.blocks.action_sound.hit",
        "mappet.gui.blocks.action_sound.fall"
    };
    private static final String[] BOX_TIPS = {
        "mappet.gui.blocks.box_tip.min_x", "mappet.gui.blocks.box_tip.min_y", "mappet.gui.blocks.box_tip.min_z",
        "mappet.gui.blocks.box_tip.max_x", "mappet.gui.blocks.box_tip.max_y", "mappet.gui.blocks.box_tip.max_z"
    };
    private static final String[] TINT_TYPES = {
        "No tint", "Grass", "Foliage", "Birch foliage", "Spruce foliage", "Default foliage",
        "Water", "Sky", "Fog", "Water fog"
    };

    private CustomBlockData data;
    private boolean editable;
    private boolean loading;
    private Runnable saveCallback;
    private NbtCompound lastSavedTag;
    private NbtCompound observedTag;
    private long lastChangeAt;
    private long lastCheckAt;
    private int activeTab = TAB_DISPLAY;
    private Identifier selectedSound;

    private final PlantTabStrip tabStrip;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];

    /* Display */
    private final GuiButtonElement plantTypeButton;
    private GuiTrackpadElement plantStages;
    private final GuiButtonElement soupEffectButton;
    private final GuiTrackpadElement soupDuration;
    private final GuiButtonElement modelButton;
    private final GuiButtonElement topTextureButton;
    private final GuiButtonElement bottomTextureButton;
    private final GuiFacadeTextureElement topPreview;
    private final GuiFacadeTextureElement bottomPreview;
    private final GuiButtonElement itemTextureButton;
    private final GuiButtonElement particleTextureButton;
    private final GuiButtonElement tintButton;
    private final GuiToggleElement itemTintToggle;
    private final GuiElement extraInfoList;
    private final GuiButtonElement addExtraInfoButton;

    /* Hitbox */
    private final GuiElement hitboxPreviewBox;
    private final GuiFacadeCubeElement hitboxCube;
    private final GuiToggleElement hitboxToggle;
    private final GuiToggleElement disableOffsetToggle;
    private final GuiElement boxesList;
    private final GuiButtonElement addBoxButton;
    private final GuiButtonElement hitboxFromModel;

    /* Properties */
    private final GuiTextElement name;
    private final GuiButtonElement creativeTabButton;
    private final GuiTrackpadElement hardness;
    private final GuiTrackpadElement resistance;
    private final GuiTrackpadElement slipperiness;
    private final GuiTrackpadElement speedFactor;
    private final GuiTrackpadElement jumpFactor;
    private final GuiTrackpadElement luminance;
    private final GuiToggleElement emissiveToggle;
    private final GuiToggleElement solidToggle;
    private final GuiToggleElement waterloggedToggle;
    private final GuiToggleElement boneMealToggle;
    private final GuiButtonElement boneMealConditionButton;
    private final GuiButtonElement boneMealSuccessButton;
    private final GuiTriggerElement bonemealTrigger;
    private final GuiSlotElement dropItemSlot;
    private final GuiLabel dropItemLabel;
    private final GuiTrackpadElement dropCount;
    private final GuiSlotElement creativePickSlot;
    private final GuiLabel creativePickLabel;
    private final GuiButtonElement dropConditionButton;
    private final GuiToggleElement dropsSelfToggle;
    private final GuiToggleElement unbreakableToggle;
    private final GuiToggleElement replaceableToggle;
    private final GuiButtonElement soundButton;
    private final GuiIconElement playButton;
    private final GuiButtonElement[] actionSoundButtons = new GuiButtonElement[ACTION_SOUNDS.length];

    /* Advanced */
    private final GuiToggleElement blockEntityToggle;
    private final GuiToggleElement randomTickToggle;
    private final GuiButtonElement mapColorButton;
    private final GuiTrackpadElement flammability;
    private final GuiTrackpadElement fireSpread;
    private final GuiButtonElement offsetButton;
    private final GuiLabel soilsEmptyLabel;
    private final GuiElement soilsList;
    private final GuiButtonElement addSoilButton;
    private final GuiButtonElement placeConditionButton;

    /* Triggers */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    public GuiPlantEditor(MinecraftClient mc)
    {
        super(mc);

        int header = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.tabStrip = new PlantTabStrip(mc, TAB_KEYS, this::selectTab);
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

        /* Display & type */
        this.plantTypeButton = new GuiButtonElement(mc, this.plantTypeLabel(), b ->
            this.openChoiceMenu(this.plantType(), new String[] {"single", "crop"},
                value -> IKey.lang("mappet.gui.plants.type." + value),
                value ->
                {
                    if (this.data == null || !this.editable)
                    {
                        return;
                    }

                    if ("crop".equals(value))
                    {
                        if (this.data.plantStages < 2)
                        {
                            this.data.plantStages = 4;
                        }
                    }
                    else
                    {
                        this.data.plantStages = 1;
                    }

                    b.label = this.plantTypeLabel();
                    this.plantStages.setValue(this.data.plantStages);
                    this.plantStages.setEnabled(this.data.plantStages > 1);
                }));
        this.plantStages = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.plantStages = clampInt(v, 1, 8);
                this.plantTypeButton.label = this.plantTypeLabel();
                this.plantStages.setEnabled(this.data.plantStages > 1);
            }
        });
        this.plantStages.limit(1, 8).integer();
        this.soupEffectButton = new GuiButtonElement(mc, this.soupEffectLabel(), b -> this.openSoupEffectPicker());
        this.soupDuration = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.plantSoupDuration = clampInt(v, 1, 100000);
            }
        });
        this.soupDuration.limit(1, 100000).integer();
        this.modelButton = new GuiButtonElement(mc, this.modelLabel(), b -> this.openModelPicker());
        this.topTextureButton = new GuiButtonElement(mc, this.textureLabel(true), b -> this.openTexturePicker(true));
        this.bottomTextureButton = new GuiButtonElement(mc, this.textureLabel(false), b -> this.openTexturePicker(false));
        this.topPreview = new GuiFacadeTextureElement(mc, () -> Blocks.AIR.getDefaultState(),
            () -> this.currentTextureId(true), () -> Direction.UP);
        this.bottomPreview = new GuiFacadeTextureElement(mc, () -> Blocks.AIR.getDefaultState(),
            () -> this.currentTextureId(false), () -> Direction.DOWN);
        this.itemTextureButton = new GuiButtonElement(mc, this.itemTextureLabel(), b -> this.openAuxTexturePicker("item"));
        this.particleTextureButton = new GuiButtonElement(mc, this.particleTextureLabel(), b -> this.openAuxTexturePicker("particle"));
        this.tintButton = new GuiButtonElement(mc, this.tintLabel(), b ->
            this.openChoiceMenu(this.data == null ? "No tint" : this.data.tintType, TINT_TYPES,
                value -> IKey.lang("mappet.gui.blocks.tint." + value.toLowerCase().replace(' ', '_')), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.tintType = value;
                        b.label = this.tintLabel();
                    }
                }));
        this.itemTintToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.item_tint"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.itemTint = b.isToggled();
            }
        });
        this.extraInfoList = new GuiElement(mc);
        this.extraInfoList.flex().column(3).vertical().stretch();
        this.addExtraInfoButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.add_extra_info"), b ->
        {
            if (this.data != null && this.editable)
            {
                this.data.extraInfo.add("");
                this.rebuildExtraInfoList();
            }
        });

        /* Hitbox */
        this.hitboxPreviewBox = new Panel(mc);
        this.hitboxCube = new GuiFacadeCubeElement(mc, (side, part) -> {}, () -> Collections.emptyList());
        this.hitboxCube.setBoxes(this::hitboxPreviewBoxes);
        this.hitboxCube.focusInitial(Direction.NORTH);
        this.hitboxPreviewBox.add(this.hitboxCube);

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.plants.hitbox_toggle"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.customHitbox = b.isToggled();

                if (this.data.customHitbox && this.data.boxes.isEmpty())
                {
                    this.data.boxes.add(new BoundingBoxData());
                    this.rebuildBoxesList();
                }

                this.updateHitboxControls();
            }
        });
        this.disableOffsetToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.plants.disable_offset"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.disableOffset = b.isToggled();
                this.invalidateHitboxPreview();
            }
        });
        this.boxesList = new GuiElement(mc);
        this.boxesList.flex().column(3).vertical().stretch();
        this.addBoxButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.plants.add_box"), b ->
        {
            if (this.data != null && this.editable)
            {
                this.data.boxes.add(new BoundingBoxData());
                this.data.customHitbox = true;
                this.hitboxToggle.toggled(true);
                this.updateHitboxControls();
                this.rebuildBoxesList();
            }
        });
        this.hitboxFromModel = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.hitbox_from_model"),
            b -> this.calculateHitboxFromModel());
        this.hitboxFromModel.tooltip(IKey.lang("mappet.gui.blocks.hitbox_from_model_tooltip"));

        /* Properties */
        this.name = new GuiTextElement(mc, 1000, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.name = text == null ? "" : text;
            }
        });
        this.creativeTabButton = new GuiButtonElement(mc, this.creativeTabLabel(), b -> this.openCreativeTabSelector());
        this.hardness = trackpad(0, 64000, false, v -> { if (this.data != null) this.data.hardness = Math.max(0D, v); });
        this.resistance = trackpad(0, 1000000, false, v -> { if (this.data != null) this.data.resistance = Math.max(0D, v); });
        this.slipperiness = trackpad(0.01, 5, false, v ->
        {
            if (this.data != null) this.data.slipperiness = Math.max(0.01D, Math.min(5D, v));
        });
        this.slipperiness.increment(0.05);
        this.speedFactor = trackpad(-1000, 1000, false, v ->
        {
            if (this.data != null) this.data.speedFactor = Math.max(-1000D, Math.min(1000D, v));
        });
        this.speedFactor.increment(0.05);
        this.jumpFactor = trackpad(-1000, 1000, false, v ->
        {
            if (this.data != null) this.data.jumpFactor = Math.max(-1000D, Math.min(1000D, v));
        });
        this.jumpFactor.increment(0.05);
        this.luminance = trackpad(0, 15, true, v -> { if (this.data != null) this.data.luminance = clampInt(v, 0, 15); });
        this.emissiveToggle = toggle("mappet.gui.blocks.emissive", value -> { if (this.data != null) this.data.emissiveRendering = value; });
        this.solidToggle = toggle("mappet.gui.plants.solid", value ->
        {
            if (this.data != null)
            {
                this.data.collidable = value;
                this.updateHitboxControls();
            }
        });
        this.waterloggedToggle = toggle("mappet.gui.plants.waterlogged", value -> { if (this.data != null) this.data.waterlogged = value; });
        this.boneMealToggle = toggle("mappet.gui.plants.bonemeal", value -> { if (this.data != null) this.data.boneMeal = value; });
        this.boneMealConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.boneMealCondition));
        this.boneMealSuccessButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.boneMealSuccessCondition));
        this.bonemealTrigger = new GuiTriggerElement(mc);
        this.dropItemSlot = new GuiSlotElement(mc, 0, stack ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.dropItem = stack == null || stack.isEmpty() ? ""
                    : Registries.ITEM.getId(stack.getItem()).toString();
                this.updateDropLabels();
            }
        });
        this.dropItemSlot.inventory.flex().wh(220, 150);
        this.dropItemSlot.context(() -> new GuiSimpleContextMenu(this.mc).action(Icons.REMOVE,
            IKey.lang("mappet.gui.blocks.reset_item"), () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.dropItem = "";
                    this.dropItemSlot.setStack(ItemStack.EMPTY);
                    this.updateDropLabels();
                }
            }));
        this.dropItemLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.dropCount = trackpad(0, 64, true, v -> { if (this.data != null) this.data.dropCount = clampInt(v, 0, 64); });
        this.creativePickSlot = new GuiSlotElement(mc, 0, stack ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.creativePickItem = stack == null || stack.isEmpty() ? ""
                    : Registries.ITEM.getId(stack.getItem()).toString();
                this.updateDropLabels();
            }
        });
        this.creativePickSlot.inventory.flex().wh(220, 150);
        this.creativePickSlot.context(() -> new GuiSimpleContextMenu(this.mc).action(Icons.REMOVE,
            IKey.lang("mappet.gui.blocks.reset_item"), () ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.creativePickItem = "";
                    this.creativePickSlot.setStack(ItemStack.EMPTY);
                    this.updateDropLabels();
                }
            }));
        this.creativePickLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.dropConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.dropCondition));
        this.dropsSelfToggle = toggle("mappet.gui.plants.drops_self", value -> { if (this.data != null) this.data.dropsSelf = value; });
        this.unbreakableToggle = toggle("mappet.gui.plants.unbreakable", value -> { if (this.data != null) this.data.unbreakable = value; });
        this.replaceableToggle = toggle("mappet.gui.plants.replaceable", value -> { if (this.data != null) this.data.replaceable = value; });
        this.soundButton = new GuiButtonElement(mc, this.soundLabel(), b -> this.openSoundOverlay());
        this.playButton = new GuiIconElement(mc, Icons.PLAY, b -> this.playSelectedSound());

        for (int i = 0; i < ACTION_SOUNDS.length; i++)
        {
            final int index = i;
            this.actionSoundButtons[i] = new GuiButtonElement(mc, IKey.str(""),
                b -> this.openActionSoundOverlay(index));
        }

        /* Advanced */
        this.blockEntityToggle = toggle("mappet.gui.plants.block_entity", value -> { if (this.data != null) this.data.blockEntity = value; });
        this.randomTickToggle = toggle("mappet.gui.plants.random_tick", value -> { if (this.data != null) this.data.randomTick = value; });
        this.mapColorButton = new GuiButtonElement(mc, this.mapColorLabel(), b -> this.openMapColorPicker());
        this.flammability = trackpad(0, 100, true, v ->
        {
            if (this.data != null) this.data.flammability = clampInt(v, 0, 100);
        });
        this.fireSpread = trackpad(0, 100, true, v ->
        {
            if (this.data != null) this.data.fireSpreadSpeed = clampInt(v, 0, 100);
        });
        this.offsetButton = new GuiButtonElement(mc, this.offsetLabel(), b ->
            this.openChoiceMenu(this.data == null ? "NONE" : this.data.randomOffset, new String[] {"NONE", "XZ", "XYZ"},
                IKey::str, value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.randomOffset = value;
                        b.label = this.offsetLabel();
                    }
                }));
        this.soilsEmptyLabel = Elements.label(IKey.lang("mappet.gui.plants.soils_empty")).color(0x999999);
        this.soilsList = new GuiElement(mc);
        this.soilsList.flex().column(3).vertical().stretch();
        this.addSoilButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.plants.add_soil"), b -> this.openSoilPicker());
        this.placeConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.placeCondition));

        /* Triggers */
        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc).onClose(this::updateTriggerLabels);
        }

        this.buildTabs(header);
        this.selectTab(TAB_DISPLAY);
        this.setVisible(false);
    }

    private GuiTrackpadElement trackpad(double min, double max, boolean integer,
        java.util.function.DoubleConsumer setter)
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

    private GuiToggleElement toggle(String key, java.util.function.Consumer<Boolean> setter)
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

    private void buildTabs(int header)
    {
        /* Display */
        GuiScrollElement display = this.tabScrolls[TAB_DISPLAY];
        this.plantTypeButton.flex().h(20);
        this.plantStages.flex().h(20);
        this.soupEffectButton.flex().h(20);
        this.soupDuration.flex().h(20);
        this.modelButton.flex().h(20);
        this.topTextureButton.flex().h(20);
        this.bottomTextureButton.flex().h(20);
        this.itemTextureButton.flex().h(20);
        this.particleTextureButton.flex().h(20);
        this.tintButton.flex().h(20);
        this.itemTintToggle.flex().h(20);
        this.addExtraInfoButton.flex().h(20);
        this.hitboxToggle.flex().h(20);
        this.disableOffsetToggle.flex().h(20);
        this.emissiveToggle.flex().h(20);
        this.solidToggle.flex().h(20);
        this.waterloggedToggle.flex().h(20);
        this.boneMealToggle.flex().h(20);
        this.dropsSelfToggle.flex().h(20);
        this.unbreakableToggle.flex().h(20);
        this.replaceableToggle.flex().h(20);
        this.blockEntityToggle.flex().h(20);
        this.randomTickToggle.flex().h(20);

        GuiElement texturesRow = new GuiElement(this.mc);
        texturesRow.flex().h(74);
        this.topPreview.flex().relative(texturesRow).xy(0, 0).wh(48, 48);
        this.topTextureButton.flex().relative(texturesRow).xy(0, 50).w(0.5F, -4).h(20);
        this.bottomPreview.flex().relative(texturesRow).x(0.5F, 4).y(0).wh(48, 48);
        this.bottomTextureButton.flex().relative(texturesRow).x(0.5F, 4).y(50).w(0.5F, -8).h(20);
        texturesRow.add(this.topPreview, this.topTextureButton, this.bottomPreview, this.bottomTextureButton);

        display.add(this.group("mappet.gui.plants.section_type", header,
            this.label("mappet.gui.plants.field.plant_type"),
            this.plantTypeButton,
            this.label("mappet.gui.plants.field.stages").marginTop(3),
            this.plantStages,
            this.label("mappet.gui.plants.field.soup_effect").marginTop(3),
            this.soupEffectButton,
            this.label("mappet.gui.plants.field.soup_duration").marginTop(3),
            this.soupDuration).marginTop(2));

        display.add(this.group("mappet.gui.plants.section_look", header,
            this.label("mappet.gui.plants.field.model"),
            this.modelButton,
            texturesRow.marginTop(3),
            this.label("mappet.gui.plants.field.item_texture").marginTop(3),
            this.itemTextureButton,
            this.label("mappet.gui.plants.field.particle_texture").marginTop(3),
            this.particleTextureButton,
            this.label("mappet.gui.plants.field.tint").marginTop(3),
            this.tintButton,
            this.itemTintToggle.marginTop(3),
            this.label("mappet.gui.plants.field.extra_info").marginTop(3),
            this.extraInfoList.marginTop(1),
            this.addExtraInfoButton.marginTop(2)).marginTop(6));

        /* Hitbox */
        GuiScrollElement hitbox = this.tabScrolls[TAB_HITBOX];
        this.hitboxToggle.flex().h(20);
        this.disableOffsetToggle.flex().h(20);
        this.addBoxButton.flex().h(20);
        this.hitboxFromModel.flex().h(20);
        this.hitboxPreviewBox.flex().h(170);
        this.hitboxCube.flex().relative(this.hitboxPreviewBox).xy(4, 4).w(1F, -8).h(1F, -8);

        hitbox.add(this.label("mappet.gui.blocks.section_hitbox_preview").marginTop(2));
        hitbox.add(this.hitboxPreviewBox.marginTop(2));
        hitbox.add(this.group("mappet.gui.plants.section_hitbox", header,
            this.hitboxToggle,
            this.disableOffsetToggle.marginTop(2),
            this.label("mappet.gui.plants.boxes_label").marginTop(6),
            this.boxesList.marginTop(1),
            this.addBoxButton.marginTop(3),
            this.hitboxFromModel.marginTop(2),
            this.label("mappet.gui.blocks.hitbox_hint").marginTop(4)).marginTop(6));

        /* Properties */
        GuiScrollElement properties = this.tabScrolls[TAB_PROPERTIES];
        this.name.flex().h(20);
        this.creativeTabButton.flex().h(20);
        this.boneMealConditionButton.flex().h(20);
        this.boneMealSuccessButton.flex().h(20);
        this.dropCount.flex().h(20);
        this.dropConditionButton.flex().h(20);
        this.unbreakableToggle.flex().h(20);
        this.replaceableToggle.flex().h(20);
        this.dropsSelfToggle.flex().h(20);
        this.soundButton.flex().h(20);
        this.playButton.flex().wh(20, 20);

        GuiElement dropRow = new GuiElement(this.mc);
        dropRow.flex().h(24);
        this.dropItemSlot.flex().relative(dropRow).xy(0, 0).wh(24, 24);
        this.dropItemLabel.flex().relative(dropRow).xy(30, 7).w(1F, -30).h(9);
        dropRow.add(this.dropItemSlot, this.dropItemLabel);

        GuiElement pickRow = new GuiElement(this.mc);
        pickRow.flex().h(24);
        this.creativePickSlot.flex().relative(pickRow).xy(0, 0).wh(24, 24);
        this.creativePickLabel.flex().relative(pickRow).xy(30, 7).w(1F, -30).h(9);
        pickRow.add(this.creativePickSlot, this.creativePickLabel);

        GuiElement soundRow = new GuiElement(this.mc);
        soundRow.flex().h(20);
        this.soundButton.flex().relative(soundRow).xy(0, 0).w(1F, -24).h(20);
        this.playButton.flex().relative(soundRow).x(1F, -20).y(0).wh(20, 20);
        soundRow.add(this.soundButton, this.playButton);

        properties.add(this.group("mappet.gui.plants.section_general", header,
            this.label("mappet.gui.plants.name"), this.name,
            this.label("mappet.gui.plants.creative_tabs").marginTop(3), this.creativeTabButton,
            this.twoColumn("mappet.gui.plants.hardness", this.hardness, "mappet.gui.plants.resistance", this.resistance),
            this.twoColumn("mappet.gui.plants.slipperiness", this.slipperiness, "mappet.gui.plants.speed", this.speedFactor),
            this.twoColumn("mappet.gui.plants.jump", this.jumpFactor, "mappet.gui.plants.luminance", this.luminance),
            this.emissiveToggle.marginTop(3), this.solidToggle.marginTop(1), this.waterloggedToggle.marginTop(1)));

        properties.add(this.group("mappet.gui.plants.section_bonemeal", header,
            this.boneMealToggle.marginTop(1),
            this.label("mappet.gui.plants.condition_use").marginTop(3), this.boneMealConditionButton,
            this.label("mappet.gui.plants.condition_success").marginTop(3), this.boneMealSuccessButton,
            this.label("mappet.gui.plants.trigger_bonemeal").marginTop(3), this.bonemealTrigger).marginTop(6));

        properties.add(this.group("mappet.gui.plants.section_drops", header,
            this.label("mappet.gui.plants.drop_item"), dropRow,
            this.label("mappet.gui.plants.drop_count").marginTop(2), this.dropCount,
            this.label("mappet.gui.plants.creative_pick").marginTop(3), pickRow,
            this.label("mappet.gui.plants.condition_drop").marginTop(3), this.dropConditionButton,
            this.dropsSelfToggle.marginTop(3), this.unbreakableToggle.marginTop(1), this.replaceableToggle.marginTop(1)).marginTop(6));

        GuiElement sounds = this.group("mappet.gui.plants.section_sound", header,
            this.label("mappet.gui.plants.sound"), soundRow,
            this.label("mappet.gui.plants.section_action_sounds").marginTop(3));

        for (GuiButtonElement button : this.actionSoundButtons)
        {
            button.flex().h(20);
            sounds.add(button.marginTop(2));
        }

        properties.add(sounds.marginTop(6));

        /* Advanced */
        GuiScrollElement advanced = this.tabScrolls[TAB_ADVANCED];
        this.blockEntityToggle.flex().h(20);
        this.randomTickToggle.flex().h(20);
        this.mapColorButton.flex().h(20);
        this.flammability.flex().h(20);
        this.fireSpread.flex().h(20);
        this.offsetButton.flex().h(20);
        this.addSoilButton.flex().h(20);
        this.placeConditionButton.flex().h(20);

        advanced.add(this.group("mappet.gui.plants.section_advanced", header,
            this.blockEntityToggle, this.randomTickToggle.marginTop(1),
            this.label("mappet.gui.plants.map_color").marginTop(3), this.mapColorButton,
            this.twoColumn("mappet.gui.plants.flammability", this.flammability,
                "mappet.gui.plants.fire_spread", this.fireSpread),
            this.label("mappet.gui.plants.random_offset").marginTop(3), this.offsetButton,
            this.label("mappet.gui.plants.soils").marginTop(3),
            this.soilsEmptyLabel.marginTop(1),
            this.soilsList.marginTop(1),
            this.addSoilButton.marginTop(2),
            this.label("mappet.gui.plants.condition_place").marginTop(3),
            this.placeConditionButton).marginTop(2));

        /* Triggers */
        GuiScrollElement triggers = this.tabScrolls[TAB_TRIGGERS];
        final int columns = 3;

        triggers.add(this.label("mappet.gui.blocks.triggers_hint"));

        for (int start = 0; start < TRIGGER_LABELS.length; start += columns)
        {
            GuiElement row = new GuiElement(this.mc);
            row.flex().h(62);

            for (int col = 0; col < columns; col++)
            {
                int index = start + col;

                if (index >= TRIGGER_LABELS.length)
                {
                    break;
                }

                TriggerCard card = new TriggerCard(this.mc, index);
                card.flex().relative(row).x(col / (float) columns, 2).y(0).w(1F / columns, -6).h(62);
                row.add(card);
            }

            triggers.add(row.marginTop(start == 0 ? 3 : 6));
        }
    }

    /** Trigger card with a wrapped title and an edit button at the bottom. */
    private class TriggerCard extends GuiElement
    {
        private final int index;

        TriggerCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiPlantEditor.this.triggerElements[index];
            trigger.flex().relative(this).x(6).y(1F, -24).w(1F, -12).h(20);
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
            GuiDraw.drawMultiText(this.font, title, x + 6, y + 5, 0xffffff, Math.max(20, w - 12), 10);
            super.draw(context);
        }
    }

    private GuiElement twoColumn(String leftKey, GuiElement left, String rightKey, GuiElement right)
    {
        left.flex().h(20);
        right.flex().h(20);
        return Elements.row(this.mc, 8,
            Elements.column(this.mc, 2, this.label(leftKey), left),
            Elements.column(this.mc, 2, this.label(rightKey), right)).marginTop(3);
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

    public void setSaveCallback(Runnable saveCallback)
    {
        this.saveCallback = saveCallback;
    }

    public void setData(CustomBlockData data, boolean editable)
    {
        this.data = data;
        this.editable = data != null && editable;
        this.setVisible(data != null);

        if (data == null)
        {
            return;
        }

        this.loading = true;
        this.selectedSound = data.sound == null || data.sound.isEmpty() ? null : Identifier.tryParse(data.sound);

        this.plantTypeButton.label = this.plantTypeLabel();
        this.plantStages.setValue(data.plantStages);
        this.plantStages.setEnabled(this.editable && data.plantStages > 1);
        this.soupEffectButton.label = this.soupEffectLabel();
        this.soupDuration.setValue(data.plantSoupDuration);
        this.modelButton.label = this.modelLabel();
        this.topTextureButton.label = this.textureLabel(true);
        this.bottomTextureButton.label = this.textureLabel(false);
        this.itemTextureButton.label = this.itemTextureLabel();
        this.particleTextureButton.label = this.particleTextureLabel();
        this.tintButton.label = this.tintLabel();
        this.itemTintToggle.toggled(data.itemTint);

        this.hitboxToggle.toggled(data.customHitbox);
        this.disableOffsetToggle.toggled(data.disableOffset);

        this.name.setText(data.name == null ? "" : data.name);
        this.creativeTabButton.label = this.creativeTabLabel();
        this.hardness.setValue(data.hardness);
        this.resistance.setValue(data.resistance);
        this.slipperiness.setValue(data.slipperiness);
        this.speedFactor.setValue(data.speedFactor);
        this.jumpFactor.setValue(data.jumpFactor);
        this.luminance.setValue(data.luminance);
        this.emissiveToggle.toggled(data.emissiveRendering);
        this.solidToggle.toggled(data.collidable);
        this.waterloggedToggle.toggled(data.waterlogged);
        this.boneMealToggle.toggled(data.boneMeal);
        this.bonemealTrigger.set(data.triggerBonemeal);
        this.dropItemSlot.setStack(itemStackFor(data.dropItem));
        this.dropCount.setValue(data.dropCount);
        this.creativePickSlot.setStack(itemStackFor(data.creativePickItem));
        this.dropsSelfToggle.toggled(data.dropsSelf);
        this.unbreakableToggle.toggled(data.unbreakable);
        this.replaceableToggle.toggled(data.replaceable);
        this.soundButton.label = this.soundLabel();

        for (int i = 0; i < this.actionSoundButtons.length; i++)
        {
            this.actionSoundButtons[i].label = this.actionSoundLabel(i);
        }

        this.blockEntityToggle.toggled(data.blockEntity);
        this.randomTickToggle.toggled(data.randomTick);
        this.mapColorButton.label = this.mapColorLabel();
        this.flammability.setValue(data.flammability);
        this.fireSpread.setValue(data.fireSpreadSpeed);
        this.offsetButton.label = this.offsetLabel();

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updateConditionButtons();
        this.updateDropLabels();
        this.updateTriggerLabels();
        this.rebuildExtraInfoList();
        this.rebuildBoxesList();
        this.rebuildSoilsList();
        this.updateHitboxControls();
        this.topPreview.invalidate();
        this.bottomPreview.invalidate();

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

    /* Labels and pickers */

    private String plantType()
    {
        return this.data != null && this.data.plantStages > 1 ? "crop" : "single";
    }

    private IKey plantTypeLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.plants.type_button",
            I18n.translate("mappet.gui.plants.type." + this.plantType())));
    }

    private IKey soupEffectLabel()
    {
        String value = this.data == null || this.data.plantSoupEffect == null || this.data.plantSoupEffect.isEmpty()
            ? I18n.translate("mappet.gui.blocks.plant_soup_effect_none") : this.data.plantSoupEffect;

        return IKey.str(I18n.translate("mappet.gui.plants.soup_effect_button", value));
    }

    private void openSoupEffectPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (StatusEffect effect : Registries.STATUS_EFFECT)
        {
            Identifier id = Registries.STATUS_EFFECT.getId(effect);

            if (id != null)
            {
                ids.add(id.toString());
            }
        }

        Collections.sort(ids);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.plants.soup_effect_picker"), true, ids, value ->
        {
            if (this.data != null)
            {
                this.data.plantSoupEffect = value == null ? "" : value;
                this.soupEffectButton.label = this.soupEffectLabel();
            }
        });

        overlay.set(this.data.plantSoupEffect == null ? "" : this.data.plantSoupEffect);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private IKey modelLabel()
    {
        String model = this.data == null || this.data.model == null ? "" : this.data.model;

        return IKey.str(I18n.translate("mappet.gui.plants.model_button",
            model.isEmpty() ? I18n.translate("mappet.gui.plants.model_cross") : model));
    }

    private void openModelPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<String> values = new ArrayList<String>();
        List<String> labels = new ArrayList<String>();

        values.add("");
        labels.add(I18n.translate("mappet.gui.plants.model_cross"));

        for (String model : CustomBlockTextures.getModels())
        {
            values.add(model);
            labels.add("JSON: " + model);
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.plants.model_picker"), false, labels, label ->
        {
            if (this.data == null)
            {
                return;
            }

            int index = labels.indexOf(label);
            this.data.model = index >= 0 ? values.get(index) : "";
            this.modelButton.label = this.modelLabel();
            this.updateHitboxControls();
        });

        String current = this.data.model == null ? "" : this.data.model;
        overlay.set(current.isEmpty() ? labels.get(0) : "JSON: " + current);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private String currentTexture(boolean top)
    {
        if (this.data == null)
        {
            return "";
        }

        if (!top)
        {
            return this.data.getTexture(Direction.DOWN);
        }

        Direction[] order = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

        for (Direction side : order)
        {
            String texture = this.data.getTexture(side);

            if (texture != null && !texture.isEmpty())
            {
                return texture;
            }
        }

        return "";
    }

    private Identifier currentTextureId(boolean top)
    {
        String texture = this.currentTexture(top);

        return texture == null || texture.isEmpty() ? null : Identifier.tryParse(texture);
    }

    private IKey textureLabel(boolean top)
    {
        String value = this.currentTexture(top);

        return IKey.str(I18n.translate("mappet.gui.plants.texture_button",
            I18n.translate(top ? "mappet.gui.plants.field.texture_top" : "mappet.gui.plants.field.texture_bottom"),
            value == null || value.isEmpty() ? I18n.translate("mappet.gui.plants.texture_none") : value));
    }

    private void openTexturePicker(boolean top)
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

            if (top)
            {
                for (Direction side : new Direction[] {Direction.UP, Direction.NORTH,
                    Direction.SOUTH, Direction.EAST, Direction.WEST})
                {
                    this.data.setTexture(side, value);
                    this.data.setBlockMaterial(side, "");
                }
            }
            else
            {
                this.data.setTexture(Direction.DOWN, value);
                this.data.setBlockMaterial(Direction.DOWN, "");
            }

            this.topTextureButton.label = this.textureLabel(true);
            this.bottomTextureButton.label = this.textureLabel(false);
            this.topPreview.invalidate();
            this.bottomPreview.invalidate();
        });

        overlay.set(this.currentTextureId(top));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private void openAuxTexturePicker(String kind)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        boolean item = "item".equals(kind);
        String current = item ? this.data.itemTexture : this.data.particleTexture;
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            if (this.data == null)
            {
                return;
            }

            String value = texture == null ? "" : texture.toString();

            if (item)
            {
                this.data.itemTexture = value;
                this.itemTextureButton.label = this.itemTextureLabel();
            }
            else
            {
                this.data.particleTexture = value;
                this.particleTextureButton.label = this.particleTextureLabel();
            }
        });

        overlay.set(current == null || current.isEmpty() ? null : Identifier.tryParse(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey itemTextureLabel()
    {
        String value = this.data == null || this.data.itemTexture == null ? "" : this.data.itemTexture;

        return IKey.str(I18n.translate("mappet.gui.plants.texture_button",
            I18n.translate("mappet.gui.plants.field.item_texture"),
            value.isEmpty() ? I18n.translate("mappet.gui.plants.texture_none") : value));
    }

    private IKey particleTextureLabel()
    {
        String value = this.data == null || this.data.particleTexture == null ? "" : this.data.particleTexture;

        return IKey.str(I18n.translate("mappet.gui.plants.texture_button",
            I18n.translate("mappet.gui.plants.field.particle_texture"),
            value.isEmpty() ? I18n.translate("mappet.gui.plants.texture_none") : value));
    }

    private IKey tintLabel()
    {
        String value = this.data == null || this.data.tintType == null ? "No tint" : this.data.tintType;
        String key = value.toLowerCase().replace(' ', '_');

        return IKey.str(I18n.translate("mappet.gui.plants.tint_button",
            I18n.translate("mappet.gui.blocks.tint." + key)));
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

    private void openChoiceMenu(String current, String[] options, java.util.function.Function<String, IKey> labeler,
        java.util.function.Consumer<String> setter)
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

    /* Hitbox */

    private void rebuildBoxesList()
    {
        this.boxesList.removeAll();

        if (this.data != null)
        {
            for (int i = 0; i < this.data.boxes.size(); i++)
            {
                final int index = i;
                final BoundingBoxData box = this.data.boxes.get(i);
                GuiElement row = new GuiElement(this.mc);
                GuiElement pads = new GuiElement(this.mc);
                GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
                {
                    if (this.data != null && index < this.data.boxes.size())
                    {
                        this.data.boxes.remove(index);
                        this.rebuildBoxesList();
                    }
                });

                row.flex().h(20);
                pads.flex().relative(row).xy(0, 0).w(1F, -44).h(20);

                for (int f = 0; f < 6; f++)
                {
                    GuiTrackpadElement pad = this.boxPad(box, f);

                    pad.tooltip(IKey.lang(BOX_TIPS[f]));
                    pad.flex().relative(pads).x(f / 6F).y(0).w(1F / 6F, f == 5 ? 0 : -2).h(20);
                    pad.setEnabled(this.editable);
                    pads.add(pad);
                }

                GuiButtonElement subtract = new GuiButtonElement(this.mc, IKey.str(box.subtract ? "-" : "+"), b ->
                {
                    if (this.data != null && this.editable)
                    {
                        box.subtract = !box.subtract;
                        this.rebuildBoxesList();
                    }
                });
                subtract.tooltip(IKey.lang("mappet.gui.blocks.box_subtract_tooltip"));
                subtract.color(box.subtract ? 0x7A2B2B : 0x22262B);
                subtract.textColor(0xffffff, true);
                subtract.flex().relative(row).x(1F, -40).y(1).wh(18, 18);
                subtract.setEnabled(this.editable);

                remove.tooltip(IKey.lang("mappet.gui.blocks.box_remove"));
                remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
                remove.setEnabled(this.editable);
                row.add(pads, subtract, remove);
                this.boxesList.add(row);
            }
        }

        this.invalidateHitboxPreview();
        this.resize();
    }

    private void invalidateHitboxPreview()
    {
        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }
    }

    private void updateHitboxControls()
    {
        boolean hasData = this.data != null;
        boolean hasModel = hasData && this.data.model != null && !this.data.model.trim().isEmpty();

        this.hitboxFromModel.setEnabled(this.editable && hasModel);
        this.addBoxButton.setEnabled(this.editable && hasData);
        this.disableOffsetToggle.setEnabled(this.editable && hasData && this.data.customHitbox);
        this.invalidateHitboxPreview();
    }

    private void calculateHitboxFromModel()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<CustomModelBounds.Bounds> modelBoxes = CustomModelBounds.computeBoxes(this.data.model);

        if (modelBoxes == null || modelBoxes.isEmpty())
        {
            return;
        }

        this.data.boxes.clear();

        for (CustomModelBounds.Bounds bounds : modelBoxes)
        {
            BoundingBoxData box = new BoundingBoxData();

            box.minX = bounds.minX();
            box.minY = bounds.minY();
            box.minZ = bounds.minZ();
            box.maxX = bounds.maxX();
            box.maxY = bounds.maxY();
            box.maxZ = bounds.maxZ();
            this.data.boxes.add(box);
        }

        this.data.customHitbox = true;
        this.hitboxToggle.toggled(true);
        this.updateHitboxControls();
        this.rebuildBoxesList();
    }

    private List<GuiFacadeCubeElement.PreviewBox> hitboxPreviewBoxes()
    {
        List<GuiFacadeCubeElement.PreviewBox> boxes = new ArrayList<GuiFacadeCubeElement.PreviewBox>();

        if (this.data == null)
        {
            return boxes;
        }

        VoxelShape shape = this.data.customHitbox
            ? CustomContentHelper.hitboxShape(this.data, null)
            : VoxelShapes.cuboid(5D / 16D, 0D, 5D / 16D, 11D / 16D, 10D / 16D, 11D / 16D);
        int color = this.data.customHitbox
            ? (this.data.collidable ? 0x66FF99 : 0xFF6B6B)
            : (this.data.collidable ? 0x66D9FF : 0xFF6B6B);

        for (net.minecraft.util.math.Box box : shape.getBoundingBoxes())
        {
            boxes.add(new GuiFacadeCubeElement.PreviewBox((float) box.minX, (float) box.minY,
                (float) box.minZ, (float) box.maxX, (float) box.maxY, (float) box.maxZ, color));
        }

        return boxes;
    }

    private GuiTrackpadElement boxPad(BoundingBoxData box, int field)
    {
        double value = switch (field)
        {
            case 0 -> box.minX;
            case 1 -> box.minY;
            case 2 -> box.minZ;
            case 3 -> box.maxX;
            case 4 -> box.maxY;
            default -> box.maxZ;
        };
        GuiTrackpadElement pad = new GuiTrackpadElement(this.mc, v ->
        {
            if (this.data == null || !this.editable)
            {
                return;
            }

            double clamped = Math.max(-1D, Math.min(2D, v));

            switch (field)
            {
                case 0 -> box.minX = clamped;
                case 1 -> box.minY = clamped;
                case 2 -> box.minZ = clamped;
                case 3 -> box.maxX = clamped;
                case 4 -> box.maxY = clamped;
                default -> box.maxZ = clamped;
            }

            this.invalidateHitboxPreview();
        });

        pad.limit(-1, 2);
        pad.setValue(value);

        return pad;
    }

    /* Properties */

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

    private void updateDropLabels()
    {
        String drop = this.data == null || this.data.dropItem == null || this.data.dropItem.isEmpty()
            ? I18n.translate("mappet.gui.blocks.self_block") : this.data.dropItem;
        this.dropItemLabel.label = IKey.str(I18n.translate("mappet.gui.blocks.drop_item_value", drop));

        String pick = this.data == null || this.data.creativePickItem == null || this.data.creativePickItem.isEmpty()
            ? I18n.translate("mappet.gui.blocks.self_block") : this.data.creativePickItem;
        this.creativePickLabel.label = IKey.str(I18n.translate("mappet.gui.blocks.creative_pick_value", pick));
    }

    private IKey creativeTabLabel()
    {
        String summary = this.data == null ? "" : CustomContentHelper.creativeTabsSummary(this.data.creativeTabs);

        return IKey.str(I18n.translate("mappet.gui.blocks.creative_tab_button",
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

    private void updateConditionButtons()
    {
        this.boneMealConditionButton.label = this.conditionLabel("mappet.gui.plants.condition_use",
            this.data == null ? null : this.data.boneMealCondition);
        this.boneMealSuccessButton.label = this.conditionLabel("mappet.gui.plants.condition_success",
            this.data == null ? null : this.data.boneMealSuccessCondition);
        this.dropConditionButton.label = this.conditionLabel("mappet.gui.plants.condition_drop",
            this.data == null ? null : this.data.dropCondition);
        this.placeConditionButton.label = this.conditionLabel("mappet.gui.plants.condition_place",
            this.data == null ? null : this.data.placeCondition);
    }

    private IKey conditionLabel(String key, Condition condition)
    {
        String value = condition == null || condition.blocks.isEmpty()
            ? I18n.translate("mappet.gui.blocks.condition_default")
            : I18n.translate("mappet.gui.blocks.condition_count", condition.blocks.size());

        return IKey.str(I18n.translate(key, value));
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
                GuiPlantEditor.this.updateConditionButtons();
            }
        };

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
    }

    /* Sounds */

    private String actionSound(int index)
    {
        if (this.data == null)
        {
            return "";
        }

        return switch (index)
        {
            case 0 -> this.data.soundBreak;
            case 1 -> this.data.soundStep;
            case 2 -> this.data.soundPlace;
            case 3 -> this.data.soundHit;
            default -> this.data.soundFall;
        };
    }

    private void setActionSound(int index, String value)
    {
        if (this.data == null)
        {
            return;
        }

        switch (index)
        {
            case 0 -> this.data.soundBreak = value;
            case 1 -> this.data.soundStep = value;
            case 2 -> this.data.soundPlace = value;
            case 3 -> this.data.soundHit = value;
            default -> this.data.soundFall = value;
        }
    }

    private IKey actionSoundLabel(int index)
    {
        String value = this.actionSound(index);

        return IKey.str(I18n.translate("mappet.gui.blocks.action_sound_button",
            I18n.translate(ACTION_KEYS[index]),
            value == null || value.isEmpty() ? I18n.translate("mappet.gui.blocks.sound_auto") : value));
    }

    private IKey soundLabel()
    {
        return IKey.str(I18n.translate("mappet.gui.blocks.sound_button",
            this.selectedSound == null ? I18n.translate("mappet.gui.blocks.sound_auto") : this.selectedSound.toString()));
    }

    private void openSoundOverlay()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, sound ->
        {
            this.selectedSound = sound;

            if (this.data != null)
            {
                this.data.sound = sound == null ? "" : sound.toString();
            }

            this.soundButton.label = this.soundLabel();
        });

        overlay.set(this.selectedSound);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void openActionSoundOverlay(int index)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, sound ->
        {
            this.setActionSound(index, sound == null ? "" : sound.toString());
            this.actionSoundButtons[index].label = this.actionSoundLabel(index);
        });

        String current = this.actionSound(index);
        overlay.set(current == null || current.isEmpty() ? null : Identifier.tryParse(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void playSelectedSound()
    {
        if (this.mc.player == null)
        {
            return;
        }

        if (this.selectedSound != null)
        {
            this.mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(this.selectedSound), 1F, 1F));
            return;
        }

        BlockSoundGroup group = BlockSoundGroup.GRASS;
        this.mc.getSoundManager().play(PositionedSoundInstance.master(group.getStepSound(),
            group.getPitch(), group.getVolume() * 0.6F));
    }

    /* Advanced */

    private IKey mapColorLabel()
    {
        String color = this.data == null || this.data.mapColor == null ? "default" : this.data.mapColor;

        return IKey.str(I18n.translate("mappet.gui.blocks.map_color_label_value",
            I18n.translate("mappet.gui.blocks.map_color." + color.toLowerCase())));
    }

    private void openMapColorPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String[] colors = {
            "default", "air", "grass", "sand", "cloth", "tnt", "ice", "iron", "foliage", "snow", "clay", "dirt",
            "stone", "water", "wood", "quartz", "adobe", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "silver", "cyan", "purple", "blue", "brown", "green", "red", "black", "gold", "diamond", "lapis",
            "emerald", "podzol", "netherrack", "white_terracotta", "orange_terracotta", "magenta_terracotta",
            "light_blue_terracotta", "yellow_terracotta", "lime_terracotta", "pink_terracotta", "gray_terracotta",
            "light_gray_terracotta", "cyan_terracotta", "purple_terracotta", "blue_terracotta", "brown_terracotta",
            "green_terracotta", "red_terracotta", "black_terracotta", "crimson_nylium", "crimson_stem",
            "crimson_hyphae", "warped_nylium", "warped_stem", "warped_hyphae", "warped_wart", "deepslate_gray",
            "raw_iron_pink", "lichen_green"
        };

        this.openChoiceMenu(this.data.mapColor, colors,
            value -> IKey.str(I18n.translate("mappet.gui.blocks.map_color." + value.toLowerCase())), value ->
            {
                if (this.data != null && this.editable)
                {
                    this.data.mapColor = value;
                    this.mapColorButton.label = this.mapColorLabel();
                }
            });
    }

    private IKey offsetLabel()
    {
        String value = this.data == null || this.data.randomOffset == null ? "NONE" : this.data.randomOffset;

        return IKey.str(I18n.translate("mappet.gui.blocks.offset_button", value));
    }

    private void rebuildSoilsList()
    {
        this.soilsList.removeAll();

        if (this.data == null)
        {
            return;
        }

        this.soilsEmptyLabel.setVisible(this.data.plantSoils.isEmpty());

        for (int i = 0; i < this.data.plantSoils.size(); i++)
        {
            final int index = i;
            GuiElement row = new GuiElement(this.mc);
            GuiLabel label = Elements.label(IKey.str(this.data.plantSoils.get(i))).color(0xffffff);
            GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
            {
                if (this.data != null && index < this.data.plantSoils.size())
                {
                    this.data.plantSoils.remove(index);
                    this.rebuildSoilsList();
                }
            });

            row.flex().h(18);
            label.flex().relative(row).xy(0, 4).w(1F, -22).h(9);
            remove.flex().relative(row).x(1F, -18).y(0).wh(18, 18);
            row.add(label, remove);
            this.soilsList.add(row);
        }

        this.resize();
    }

    private void openSoilPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (Block block : Registries.BLOCK)
        {
            if (block != Blocks.AIR)
            {
                ids.add(Registries.BLOCK.getId(block).toString());
            }
        }

        Collections.sort(ids);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.plants.soil_picker"), false, ids, value ->
        {
            if (this.data != null && value != null && !this.data.plantSoils.contains(value))
            {
                this.data.plantSoils.add(value);
                this.rebuildSoilsList();
            }
        });

        overlay.set("");
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    /* Triggers */

    private void updateTriggerLabels()
    {
        for (int i = 0; i < this.triggerElements.length; i++)
        {
            GuiTriggerElement element = this.triggerElements[i];

            if (element == null || element.open == null)
            {
                continue;
            }

            Trigger trigger = this.triggerFor(i);
            String summary;

            if (trigger == null || trigger.blocks.isEmpty())
            {
                summary = I18n.translate("mappet.gui.blocks.trigger_unset");
            }
            else
            {
                summary = trigger.blocks.get(0).stringify();

                if (trigger.blocks.size() > 1)
                {
                    summary = summary + " +" + (trigger.blocks.size() - 1);
                }

                summary = this.mc.textRenderer.trimToWidth(summary, 160);
            }

            element.open.label = IKey.str(I18n.translate("mappet.gui.blocks.trigger_call", summary));
        }
    }

    private Trigger triggerFor(int index)
    {
        if (this.data == null)
        {
            return null;
        }

        return switch (index)
        {
            case 0 -> this.data.triggerInteract;
            case 1 -> this.data.triggerPlace;
            case 2 -> this.data.triggerNeighborChanged;
            case 3 -> this.data.triggerTickUpdate;
            case 4 -> this.data.triggerBreak;
            case 5 -> this.data.triggerExplosion;
            case 6 -> this.data.triggerClick;
            case 7 -> this.data.triggerEntityCollision;
            case 8 -> this.data.triggerPlacedByEntity;
            case 9 -> this.data.triggerEntityWalk;
            case 10 -> this.data.triggerProjectileHit;
            case 11 -> this.data.triggerRandomTick;
            default -> null;
        };
    }

    /** Bottom tab strip with scaled titles and a primary-color underline. */
    private static class PlantTabStrip extends GuiElement
    {
        private final String[] keys;
        private final java.util.function.IntConsumer callback;
        private int active;

        PlantTabStrip(MinecraftClient mc, String[] keys, java.util.function.IntConsumer callback)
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
