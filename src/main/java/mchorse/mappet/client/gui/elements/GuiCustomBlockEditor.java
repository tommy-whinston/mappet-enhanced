package mchorse.mappet.client.gui.elements;

import mchorse.mappet.api.blocks.BoundingBoxData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.blocks.StatePropertyPresets;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiVecPosElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStatePropertyOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * Tabbed editor for custom blocks in Mappet's native McLib style.
 *
 * <p>Only options backed by the custom block runtime are exposed: visual
 * preview and face materials, custom hitbox/collision, custom block states,
 * general block properties, redstone output, block entity inventory and
 * block triggers. The dashboard sidebar provides the block list and
 * auto-saves changes.</p>
 */
public class GuiCustomBlockEditor extends GuiElement
{
    private static final Direction[] TOP_SIDES = {Direction.UP, Direction.DOWN, Direction.NORTH};
    private static final Direction[] BOTTOM_SIDES = {Direction.SOUTH, Direction.WEST, Direction.EAST};
    private static final Direction[] FACE_ORDER = {
        Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private static final int TAB_DISPLAY = 0;
    private static final int TAB_BBOX = 1;
    private static final int TAB_STATES = 2;
    private static final int TAB_PROPERTIES = 3;
    private static final int TAB_ADVANCED = 4;
    private static final int TAB_ENTITY = 5;
    private static final int TAB_TRIGGERS = 6;

    private static final String[] TAB_KEYS = {
        "mappet.gui.blocks.tab.display",
        "mappet.gui.blocks.tab.bbox",
        "mappet.gui.blocks.tab.states",
        "mappet.gui.blocks.tab.properties",
        "mappet.gui.blocks.tab.advanced",
        "mappet.gui.blocks.tab.entity",
        "mappet.gui.blocks.tab.triggers"
    };
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.blocks.trigger.place",
        "mappet.gui.blocks.trigger.break_block",
        "mappet.gui.blocks.trigger.interact",
        "mappet.gui.blocks.trigger.start_destroy",
        "mappet.gui.blocks.trigger.neighbor",
        "mappet.gui.blocks.trigger.tick",
        "mappet.gui.blocks.trigger.explosion",
        "mappet.gui.blocks.trigger.collision",
        "mappet.gui.blocks.trigger.walk",
        "mappet.gui.blocks.trigger.projectile",
        "mappet.gui.blocks.trigger.placed_by",
        "mappet.gui.blocks.trigger.redstone_on",
        "mappet.gui.blocks.trigger.redstone_off",
        "mappet.gui.blocks.trigger.random",
        "mappet.gui.blocks.trigger.bonemeal"
    };
    private static final String[] TRIGGER_TIP_KEYS = {
        "mappet.gui.blocks.trigger_tip.place",
        "mappet.gui.blocks.trigger_tip.break_block",
        "mappet.gui.blocks.trigger_tip.interact",
        "mappet.gui.blocks.trigger_tip.start_destroy",
        "mappet.gui.blocks.trigger_tip.neighbor",
        "mappet.gui.blocks.trigger_tip.tick",
        "mappet.gui.blocks.trigger_tip.explosion",
        "mappet.gui.blocks.trigger_tip.collision",
        "mappet.gui.blocks.trigger_tip.walk",
        "mappet.gui.blocks.trigger_tip.projectile",
        "mappet.gui.blocks.trigger_tip.placed_by",
        "mappet.gui.blocks.trigger_tip.redstone_on",
        "mappet.gui.blocks.trigger_tip.redstone_off",
        "mappet.gui.blocks.trigger_tip.random",
        "mappet.gui.blocks.trigger_tip.bonemeal"
    };
    private static final String[] MAP_COLORS = {
        "default", "stone_gray", "grass_green", "wood_brown",
        "sand_yellow", "metal_blue", "red", "black"
    };
    private static final String[] TOOL_OPTIONS = {"Not specified", "pickaxe", "axe", "shovel", "hoe"};
    private static final String[] TIER_OPTIONS = {"NONE", "STONE", "IRON", "DIAMOND"};
    private static final String[] ACTION_SOUNDS = {"break", "step", "place", "hit", "fall"};
    private static final String[] BOX_TIPS = {
        "mappet.gui.blocks.box_tip.min_x", "mappet.gui.blocks.box_tip.min_y", "mappet.gui.blocks.box_tip.min_z",
        "mappet.gui.blocks.box_tip.max_x", "mappet.gui.blocks.box_tip.max_y", "mappet.gui.blocks.box_tip.max_z"
    };
    private static final String[] AI_PATH_TYPES = {"DEFAULT", "OPEN", "WALKABLE", "BLOCKED"};
    private static final String[] OFFSET_TYPES = {"NONE", "XZ", "XYZ"};
    private static final String[] ROTATION_MODES = {"none", "y_player", "y_face", "du_player", "du_face", "log"};
    private static final String[] TINT_TYPES = {
        "No tint", "Grass", "Foliage", "Birch foliage", "Spruce foliage", "Default foliage",
        "Water", "Sky", "Fog", "Water fog"
    };
    private static final String[] BEACON_COLORS = {
        "none", "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };

    private CustomBlockData data;
    private boolean editable;
    private boolean loading;
    private boolean initialized;
    private boolean selectionPinned;
    private int activeTab = TAB_DISPLAY;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private Identifier selectedTexture;
    private BlockState selectedState = Blocks.AIR.getDefaultState();
    private String selectedBlockId = "";
    private Identifier selectedSound;

    private final GuiElement frame;
    private final GuiLabel titleLabel;
    private final TabStrip tabs;
    private final GuiElement content;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];

    /* Display tab */
    private final GuiPanel previewBox;
    private final GuiFacadeCubeElement cube;
    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;
    private final GuiFacadeTextureElement materialPreview;
    private final GuiElement faceRow;
    private final GuiElement materialRow;
    private final GuiElement materialButtonsRow;
    private final GuiElement sourceTop;
    private final GuiElement sourceBottom;
    private final GuiLabel materialNameLabel;
    private final GuiLabel materialIdLabel;
    private final GuiLabel selectedFaceLabel;
    private final GuiButtonElement[] faceButtons = new GuiButtonElement[6];
    private final GuiButtonElement[] sourceButtons = new GuiButtonElement[6];
    private final GuiButtonElement textureButton;
    private final GuiButtonElement clearButton;
    private final GuiButtonElement applyButton;
    private final GuiButtonElement applyAllButton;
    private final GuiButtonElement modelButton;
    private final GuiButtonElement itemTextureButton;
    private final GuiButtonElement particleTextureButton;
    private final GuiToggleElement waterloggedToggle;
    private final GuiToggleElement bothSidesToggle;
    private final GuiButtonElement rotationButton;
    private final GuiToggleElement tiltToggle;
    private final GuiButtonElement tintButton;
    private final GuiToggleElement itemTintToggle;
    private final GuiButtonElement formButton;

    /* Extra property pickers */
    private final GuiSlotElement dropItemSlot;
    private final GuiSlotElement creativePickSlot;
    private final GuiLabel dropItemLabel;
    private final GuiLabel creativePickLabel;
    private final GuiTrackpadElement dropCount;
    private final GuiToggleElement requiresToolToggle;
    private final GuiButtonElement toolButton;
    private final GuiButtonElement toolTierButton;

    /* Bounding box tab */
    private final GuiToggleElement hitboxToggle;
    private final GuiToggleElement collidableToggle;
    private final GuiVecPosElement hitboxPos1;
    private final GuiVecPosElement hitboxPos2;
    private final GuiButtonElement hitboxReset;
    private final GuiElement boxesList;
    private final GuiButtonElement addBoxButton;

    /* Properties tab */
    private final GuiTextElement name;
    private final GuiTrackpadElement hardness;
    private final GuiTrackpadElement resistance;
    private final GuiTrackpadElement luminance;
    private final GuiTrackpadElement lightOpacity;
    private final GuiTrackpadElement slipperiness;
    private final GuiTrackpadElement speedFactor;
    private final GuiTrackpadElement jumpFactor;
    private final GuiToggleElement dropsSelfToggle;
    private final GuiToggleElement useLootTableToggle;
    private final GuiToggleElement gravityToggle;
    private final GuiToggleElement replaceableToggle;
    private final GuiToggleElement unbreakableToggle;
    private final GuiToggleElement burnableToggle;
    private final GuiToggleElement climbableToggle;
    private final GuiToggleElement plantsToggle;
    private final GuiTrackpadElement fireSpreadSpeed;
    private final GuiButtonElement soundButton;
    private final GuiIconElement playButton;
    private final GuiButtonElement[] actionSoundButtons = new GuiButtonElement[ACTION_SOUNDS.length];
    private final GuiElement extraInfoList;
    private final GuiButtonElement addExtraInfoButton;

    /* Advanced tab */
    private final GuiToggleElement emitsRedstoneToggle;
    private final GuiTrackpadElement redstonePower;
    private final GuiTrackpadElement tickRate;
    private final GuiToggleElement randomTickToggle;
    private final GuiToggleElement boneMealToggle;
    private final GuiButtonElement mapColorButton;
    private final GuiButtonElement aiPathButton;
    private final GuiButtonElement offsetButton;
    private final GuiTrackpadElement enchantmentPower;
    private final GuiButtonElement beaconColorButton;
    private final GuiButtonElement placeConditionButton;
    private final GuiButtonElement boneMealConditionButton;
    private final GuiButtonElement dropConditionButton;

    /* Block states tab */
    private final GuiButtonElement addStateButton;
    private final GuiButtonElement addExistingStateButton;
    private final GuiElement statesList;
    private final GuiLabel stateCombinations;

    /* Block entity tab */
    private final GuiToggleElement entityEnabledToggle;
    private final GuiToggleElement entityInventoryToggle;
    private final GuiTrackpadElement entitySlots;
    private final GuiToggleElement entityComparatorToggle;
    private final GuiToggleElement entityDropToggle;
    private final GuiToggleElement entityEnergyToggle;
    private final GuiTrackpadElement entityEnergyCapacity;
    private final GuiTrackpadElement entityEnergyStored;
    private final GuiToggleElement entityFluidToggle;
    private final GuiTrackpadElement entityFluidCapacity;
    private final GuiTrackpadElement entityFluidStored;

    /* Triggers tab */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    public GuiCustomBlockEditor(MinecraftClient mc)
    {
        super(mc);

        int headerBackground = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        this.inventory.flex().wh(220, 150);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));

        this.materialPreview = new GuiFacadeTextureElement(mc,
            () -> this.selectedState, () -> this.selectedTexture, () -> this.targetSide);

        this.cube = new GuiFacadeCubeElement(mc, (side, part) -> this.selectTargetFace(side),
            this::previewParts);
        this.cube.focusInitial(this.targetSide);

        this.previewBox = new GuiPanel(mc, 0xFF060607, 0xFF262A30);
        this.previewBox.add(this.cube);

        this.faceRow = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
        this.materialButtonsRow = new GuiElement(mc);
        this.sourceTop = new GuiElement(mc);
        this.sourceBottom = new GuiElement(mc);

        for (Direction side : FACE_ORDER)
        {
            final Direction current = side;
            GuiButtonElement button = new GuiButtonElement(mc,
                IKey.lang("mappet.gui.blocks.face." + side.getName()),
                b -> this.selectTargetFace(current));

            this.faceButtons[side.getId()] = button;
            this.faceRow.add(button);
        }

        for (Direction side : TOP_SIDES)
        {
            this.sourceTop.add(this.createSourceButton(side));
        }

        for (Direction side : BOTTOM_SIDES)
        {
            this.sourceBottom.add(this.createSourceButton(side));
        }

        this.materialNameLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.materialIdLabel = Elements.label(IKey.str("")).color(0x999999);
        this.selectedFaceLabel = Elements.label(IKey.str("")).color(0xcccccc);

        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel,
            this.materialIdLabel);

        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            b -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));
        this.clearButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"),
            b -> this.clearFace());
        this.applyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            b -> this.applyCurrentFace());
        this.applyAllButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            b -> this.applyAll());

        this.materialButtonsRow.add(this.textureButton, this.clearButton, this.applyButton,
            this.applyAllButton);

        this.modelButton = new GuiButtonElement(mc, IKey.str(""), b -> this.openModelPicker());
        this.modelButton.tooltip(IKey.lang("mappet.gui.blocks.model_tooltip"));
        this.itemTextureButton = new GuiButtonElement(mc, IKey.str(""), b -> this.openAuxTexturePicker("item"));
        this.itemTextureButton.tooltip(IKey.lang("mappet.gui.blocks.item_texture_tooltip"));
        this.particleTextureButton = new GuiButtonElement(mc, IKey.str(""), b -> this.openAuxTexturePicker("particle"));
        this.particleTextureButton.tooltip(IKey.lang("mappet.gui.blocks.particle_texture_tooltip"));
        this.waterloggedToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.waterlogged"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.waterlogged = b.isToggled();
            }
        });
        this.waterloggedToggle.tooltip(IKey.lang("mappet.gui.blocks.waterlogged_tooltip"));
        this.bothSidesToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.both_sides"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.bothSides = b.isToggled();
            }
        });
        this.bothSidesToggle.tooltip(IKey.lang("mappet.gui.blocks.both_sides_tooltip"));
        this.rotationButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.rotationMode = nextOption(ROTATION_MODES, this.data.rotationMode);
                b.label = this.rotationLabel();
            }
        });
        this.rotationButton.tooltip(IKey.lang("mappet.gui.blocks.rotation_tooltip"));
        this.tiltToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.tilt"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.canTilt = b.isToggled();
            }
        });
        this.tiltToggle.tooltip(IKey.lang("mappet.gui.blocks.tilt_tooltip"));
        this.tintButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.tintType = nextOption(TINT_TYPES, this.data.tintType);
                b.label = this.tintLabel();
            }
        });
        this.tintButton.tooltip(IKey.lang("mappet.gui.blocks.tint_tooltip"));
        this.itemTintToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.item_tint"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.itemTint = b.isToggled();
            }
        });
        this.itemTintToggle.tooltip(IKey.lang("mappet.gui.blocks.item_tint_tooltip"));
        this.formButton = new GuiButtonElement(mc, this.formLabel(), b -> this.openFormMenu());
        this.formButton.tooltip(IKey.lang("mappet.gui.blocks.form_tooltip"));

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
        this.dropItemLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.creativePickLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.dropCount = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.dropCount = clampInt(v, 0, 64);
            }
        });
        this.dropCount.limit(0, 64).integer();
        this.requiresToolToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.requires_tool"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.requiresTool = b.isToggled();
                this.updateDropControls();
            }
        });
        this.toolButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.tool = nextOption(TOOL_OPTIONS, this.data.tool);
                b.label = this.toolLabel();
            }
        });
        this.toolTierButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.toolTier = nextOption(TIER_OPTIONS, this.data.toolTier);
                b.label = this.tierLabel();
            }
        });

        /* Bounding box controls */
        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.collidable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.collidable = b.isToggled();
            }
        });
        this.collidableToggle.tooltip(IKey.lang("mappet.gui.facade.collidable_tooltip"));

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.customHitbox = b.isToggled();
                this.updateHitboxControls();
            }
        });
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));

        this.hitboxPos1 = new GuiVecPosElement(mc, pos ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.hitboxPos1 = clamp(pos);
            }
        });
        this.hitboxPos2 = new GuiVecPosElement(mc, pos ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.hitboxPos2 = clamp(pos);
            }
        });
        this.sanitizeHitbox(this.hitboxPos1);
        this.sanitizeHitbox(this.hitboxPos2);

        this.hitboxReset = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.hitbox_reset"),
            b -> this.resetHitbox());
        this.boxesList = new GuiElement(mc);
        this.boxesList.flex().column(3).vertical().stretch();
        this.addBoxButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.box_add"), b ->
        {
            if (this.data != null && this.editable)
            {
                this.data.boxes.add(new BoundingBoxData());
                this.data.customHitbox = true;
                this.hitboxToggle.toggled(true);
                this.rebuildBoxesList();
            }
        });

        /* Properties controls */
        this.name = new GuiTextElement(mc, 1000, text ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.name = text;
                this.updateTitle();
            }
        });
        this.name.tooltip(IKey.lang("mappet.gui.blocks.name_tooltip"));

        this.hardness = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.hardness = Math.max(0D, v);
            }
        });
        this.hardness.limit(0, 64000);

        this.resistance = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.resistance = Math.max(0D, v);
            }
        });
        this.resistance.limit(0, 1000000);

        this.luminance = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.luminance = clampInt(v, 0, 15);
            }
        });
        this.luminance.limit(0, 15).integer();

        this.lightOpacity = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.lightOpacity = clampInt(v, 0, 15);
            }
        });
        this.lightOpacity.limit(0, 15).integer();

        this.slipperiness = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.slipperiness = Math.max(0.01D, Math.min(5D, v));
            }
        });
        this.slipperiness.limit(0.01, 5);
        this.slipperiness.increment(0.05);

        this.speedFactor = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.speedFactor = Math.max(-1000D, Math.min(1000D, v));
            }
        });
        this.speedFactor.limit(-1000, 1000);
        this.speedFactor.increment(0.05);

        this.jumpFactor = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.jumpFactor = Math.max(-1000D, Math.min(1000D, v));
            }
        });
        this.jumpFactor.limit(-1000, 1000);
        this.jumpFactor.increment(0.05);

        this.dropsSelfToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.drops_self"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.dropsSelf = b.isToggled();
            }
        });
        this.useLootTableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.use_loot_table"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.useLootTable = b.isToggled();
            }
        });
        this.useLootTableToggle.tooltip(IKey.lang("mappet.gui.blocks.use_loot_table_tooltip"));
        this.gravityToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.gravity"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.gravity = b.isToggled();
            }
        });
        this.gravityToggle.tooltip(IKey.lang("mappet.gui.blocks.gravity_tooltip"));
        this.replaceableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.replaceable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.replaceable = b.isToggled();
            }
        });
        this.replaceableToggle.tooltip(IKey.lang("mappet.gui.blocks.replaceable_tooltip"));
        this.unbreakableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.unbreakable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.unbreakable = b.isToggled();
            }
        });
        this.unbreakableToggle.tooltip(IKey.lang("mappet.gui.blocks.unbreakable_tooltip"));
        this.burnableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.burnable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.burnable = b.isToggled();
            }
        });
        this.burnableToggle.tooltip(IKey.lang("mappet.gui.blocks.burnable_tooltip"));
        this.climbableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.climbable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.climbable = b.isToggled();
            }
        });
        this.climbableToggle.tooltip(IKey.lang("mappet.gui.blocks.climbable_tooltip"));
        this.fireSpreadSpeed = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.fireSpreadSpeed = clampInt(v, 0, 100);
            }
        });
        this.fireSpreadSpeed.limit(0, 100).integer();
        this.fireSpreadSpeed.tooltip(IKey.lang("mappet.gui.blocks.fire_spread_tooltip"));
        this.plantsToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.plants"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.plantsCanStay = b.isToggled();
            }
        });
        this.plantsToggle.tooltip(IKey.lang("mappet.gui.blocks.plants_tooltip"));

        this.soundButton = new GuiButtonElement(mc, IKey.str(""), b -> this.openSoundOverlay());
        this.soundButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));
        this.playButton = new GuiIconElement(mc, Icons.PLAY, b -> this.playSelectedSound());
        this.playButton.tooltip(IKey.lang("mappet.gui.facade.sound_play_tooltip"));

        for (int i = 0; i < ACTION_SOUNDS.length; i++)
        {
            final int index = i;

            this.actionSoundButtons[i] = new GuiButtonElement(mc, IKey.str(""),
                b -> this.openActionSoundOverlay(index));
        }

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

        /* Advanced controls */
        this.emitsRedstoneToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.emits_redstone"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.emitsRedstone = b.isToggled();
                this.updateRedstoneControls();
            }
        });
        this.emitsRedstoneToggle.tooltip(IKey.lang("mappet.gui.blocks.emits_redstone_tooltip"));

        this.redstonePower = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.redstonePower = clampInt(v, 0, 15);
            }
        });
        this.redstonePower.limit(0, 15).integer();
        this.redstonePower.tooltip(IKey.lang("mappet.gui.blocks.redstone_power_tooltip"));

        this.tickRate = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.tickRate = clampInt(v, 0, 100000);
            }
        });
        this.tickRate.limit(0, 100000).integer();
        this.tickRate.tooltip(IKey.lang("mappet.gui.blocks.tick_rate_tooltip"));
        this.randomTickToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.random_tick"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.randomTick = b.isToggled();
            }
        });
        this.randomTickToggle.tooltip(IKey.lang("mappet.gui.blocks.random_tick_tooltip"));
        this.boneMealToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.bone_meal"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.boneMeal = b.isToggled();
            }
        });
        this.boneMealToggle.tooltip(IKey.lang("mappet.gui.blocks.bone_meal_tooltip"));
        this.mapColorButton = new GuiButtonElement(mc, this.mapColorLabel(), b ->
        {
            if (this.data != null && !this.loading)
            {
                int index = 0;

                for (int i = 0; i < MAP_COLORS.length; i++)
                {
                    if (MAP_COLORS[i].equals(this.data.mapColor))
                    {
                        index = i;
                        break;
                    }
                }

                this.data.mapColor = MAP_COLORS[(index + 1) % MAP_COLORS.length];
                b.label = this.mapColorLabel();
            }
        });
        this.aiPathButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.aiPathNodeType = nextOption(AI_PATH_TYPES, this.data.aiPathNodeType);
                b.label = this.aiPathLabel();
            }
        });
        this.aiPathButton.tooltip(IKey.lang("mappet.gui.blocks.ai_path_tooltip"));
        this.offsetButton = new GuiButtonElement(mc, IKey.str(""), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.randomOffset = nextOption(OFFSET_TYPES, this.data.randomOffset);
                b.label = this.offsetLabel();
            }
        });
        this.offsetButton.tooltip(IKey.lang("mappet.gui.blocks.offset_tooltip"));
        this.enchantmentPower = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.enchantmentPower = clampInt(v, 0, 15);
            }
        });
        this.enchantmentPower.limit(0, 15).integer();
        this.enchantmentPower.tooltip(IKey.lang("mappet.gui.blocks.enchantment_power_tooltip"));
        this.beaconColorButton = new GuiButtonElement(mc, this.beaconColorLabel(), b -> this.openBeaconColorMenu());
        this.beaconColorButton.tooltip(IKey.lang("mappet.gui.blocks.beacon_color_tooltip"));
        this.placeConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.placeCondition));
        this.placeConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_place_tooltip"));
        this.boneMealConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.boneMealCondition));
        this.boneMealConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_bonemeal_tooltip"));
        this.dropConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.dropCondition));
        this.dropConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_drop_tooltip"));

        this.entityEnergyToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.energy"), b -> { if (this.data != null && !this.loading && this.editable) { this.data.entityEnergy = b.isToggled(); this.updateEntityControls(); } });
        this.entityEnergyCapacity = new GuiTrackpadElement(mc, v -> { if (this.data != null && !this.loading && this.editable) this.data.energyCapacity = clampInt(v, 0, 100000000); });
        this.entityEnergyCapacity.limit(0, 100000000).integer();
        this.entityEnergyStored = new GuiTrackpadElement(mc, v -> { if (this.data != null && !this.loading && this.editable) this.data.energyStored = clampInt(v, 0, this.data.energyCapacity); });
        this.entityEnergyStored.limit(0, 100000000).integer();
        this.entityFluidToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.fluid"), b -> { if (this.data != null && !this.loading && this.editable) { this.data.entityFluid = b.isToggled(); this.updateEntityControls(); } });
        this.entityFluidCapacity = new GuiTrackpadElement(mc, v -> { if (this.data != null && !this.loading && this.editable) this.data.fluidCapacity = clampInt(v, 0, 1000000); });
        this.entityFluidCapacity.limit(0, 1000000).integer();
        this.entityFluidStored = new GuiTrackpadElement(mc, v -> { if (this.data != null && !this.loading && this.editable) this.data.fluidStored = clampInt(v, 0, this.data.fluidCapacity); });
        this.entityFluidStored.limit(0, 1000000).integer();

        /* Block states controls */
        this.addStateButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.states.add"),
            b -> this.openStatePropertyOverlay());
        this.addExistingStateButton = new GuiButtonElement(mc,
            IKey.lang("mappet.gui.blocks.states.add_existing"), b -> this.openExistingStatePicker());
        this.stateCombinations = Elements.label(IKey.str("")).color(0xcccccc);
        this.statesList = new GuiElement(mc);
        this.statesList.flex().column(4).vertical().stretch();

        /* Block entity controls */
        this.entityEnabledToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.enable"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.blockEntity = b.isToggled();
                this.updateEntityControls();
            }
        });
        this.entityInventoryToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.inventory"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityInventory = b.isToggled();
                this.updateEntityControls();
            }
        });
        this.entitySlots = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entitySlots = clampInt(v, 1, 54);
            }
        });
        this.entitySlots.limit(1, 54).integer();
        this.entityComparatorToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.comparator"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityComparator = b.isToggled();
            }
        });
        this.entityDropToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.drop_inventory"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityDropInventory = b.isToggled();
            }
        });

        /* Triggers */
        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc);
        }

        /* Frame and tabs */
        this.titleLabel = Elements.label(IKey.lang("mappet.gui.blocks.editor_title")).color(0xffffff);
        this.tabs = new TabStrip(mc, TAB_KEYS, this::selectTab);
        this.content = new GuiElement(mc);

        for (int i = 0; i < TAB_KEYS.length; i++)
        {
            this.tabScrolls[i] = this.createTabScroll();
            this.tabScrolls[i].setVisible(i == this.activeTab);
            this.content.add(this.tabScrolls[i]);
        }

        this.buildDisplayTab(headerBackground);
        this.buildBboxTab(headerBackground);
        this.buildStatesTab(headerBackground);
        this.buildPropertiesTab(headerBackground);
        this.buildAdvancedTab(headerBackground);
        this.buildEntityTab(headerBackground);
        this.buildTriggersTab(headerBackground);

        this.frame = new GuiElement(mc);
        this.frame.add(this.titleLabel, this.tabs, this.content);
        this.add(this.frame);
        this.rebuildStatesList();
        this.setVisible(false);
    }

    private GuiLabel header(String key, int background, boolean topMargin)
    {
        GuiLabel label = Elements.label(IKey.lang(key)).background(background);

        if (topMargin)
        {
            label.marginTop(6);
        }

        return label;
    }

    private GuiLabel note(String key)
    {
        return Elements.label(IKey.lang(key)).color(0x999999);
    }

    private GuiElement column(String labelKey, GuiElement control)
    {
        return Elements.column(this.mc, 2, Elements.label(IKey.lang(labelKey)), control);
    }

    private GuiScrollElement createTabScroll()
    {
        GuiScrollElement scroll = new GuiScrollElement(this.mc);

        scroll.flex().relative(this.content).wh(1F, 1F).column(5).vertical().stretch().scroll().padding(10);
        scroll.scroll.scrollSpeed *= 2;

        return scroll;
    }

    private void buildDisplayTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_DISPLAY];

        /* Layout rows manually to keep the compact Mappet look. */
        this.previewBox.flex().h(148);
        this.cube.flex().relative(this.previewBox).xy(4, 4).w(1F, -8).h(1F, -8);

        this.faceRow.flex().h(18);
        this.layoutEqual(this.faceRow, 3, this.faceButtons[Direction.UP.getId()],
            this.faceButtons[Direction.DOWN.getId()], this.faceButtons[Direction.NORTH.getId()],
            this.faceButtons[Direction.SOUTH.getId()], this.faceButtons[Direction.WEST.getId()],
            this.faceButtons[Direction.EAST.getId()]);

        this.materialRow.flex().h(24);
        this.blockSlot.flex().relative(this.materialRow).xy(0, 0).wh(24, 24);
        this.materialPreview.flex().relative(this.materialRow).xy(28, 0).wh(24, 24);
        this.materialNameLabel.flex().relative(this.materialRow).xy(58, 2).w(1F, -62).h(9);
        this.materialIdLabel.flex().relative(this.materialRow).xy(58, 13).w(1F, -62).h(9);

        this.materialButtonsRow.flex().h(20);
        this.layoutEqual(this.materialButtonsRow, 4, this.textureButton, this.clearButton,
            this.applyButton, this.applyAllButton);

        this.sourceTop.flex().h(20);
        this.sourceBottom.flex().h(20);
        this.layoutRowButtons(TOP_SIDES, this.sourceTop);
        this.layoutRowButtons(BOTTOM_SIDES, this.sourceBottom);

        this.modelButton.flex().h(20);
        this.formButton.flex().h(20);
        this.itemTextureButton.flex().h(20);
        this.particleTextureButton.flex().h(20);

        scroll.add(header("mappet.gui.blocks.section_visual", header, false));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.model")));
        scroll.add(this.modelButton);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.form_label")).marginTop(4));
        scroll.add(this.formButton.marginTop(1));
        scroll.add(this.itemTextureButton.marginTop(4));
        scroll.add(this.particleTextureButton);
        scroll.add(this.previewBox);
        scroll.add(this.faceRow);
        scroll.add(this.selectedFaceLabel);
        scroll.add(this.materialRow);
        scroll.add(this.materialButtonsRow);
        scroll.add(header("mappet.gui.blocks.section_texture_side", header, true));
        scroll.add(this.sourceTop);
        scroll.add(this.sourceBottom);
        scroll.add(this.waterloggedToggle.marginTop(4));
        scroll.add(this.bothSidesToggle);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.rotation_label")).marginTop(4));
        this.rotationButton.flex().h(20);
        scroll.add(this.rotationButton.marginTop(1));
        scroll.add(this.tiltToggle.marginTop(2));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tint_label")).marginTop(4));
        this.tintButton.flex().h(20);
        scroll.add(this.tintButton.marginTop(1));
        scroll.add(this.itemTintToggle.marginTop(2));
    }

    private IKey tintLabel()
    {
        String value = this.data == null || this.data.tintType == null ? "No tint" : this.data.tintType;
        String key = value.toLowerCase().replace(' ', '_');
        return IKey.str(I18n.translate("mappet.gui.blocks.tint_button", I18n.translate("mappet.gui.blocks.tint." + key)));
    }

    private IKey rotationLabel()
    {
        String value = this.data == null || this.data.rotationMode == null ? "none" : this.data.rotationMode;

        return IKey.str(I18n.translate("mappet.gui.blocks.rotation_button",
            I18n.translate("mappet.gui.blocks.rotation_" + value)));
    }

    private IKey formLabel()
    {
        String value = this.data == null || this.data.form == null ? "full" : CustomBlockForm.byName(this.data.form).id;

        return IKey.str(I18n.translate("mappet.gui.blocks.form_button",
            I18n.translate("mappet.gui.blocks.form." + value)));
    }

    private void openFormMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        CustomBlockForm current = CustomBlockForm.byName(this.data.form);

        for (CustomBlockForm form : CustomBlockForm.values())
        {
            IKey label = IKey.lang("mappet.gui.blocks.form." + form.id);
            Runnable action = () -> this.setForm(form);

            if (form == current)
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

    private void setForm(CustomBlockForm form)
    {
        if (this.data == null || !this.editable || form == null)
        {
            return;
        }

        this.data.form = form.id;
        this.formButton.label = this.formLabel();
        this.cube.invalidate();
    }

    private IKey beaconColorLabel()
    {
        String value = this.data == null || this.data.beaconColor == null
            ? "none" : this.data.beaconColor.toLowerCase(Locale.ROOT);

        if (!this.isBeaconColor(value))
        {
            value = "none";
        }

        return IKey.str(I18n.translate("mappet.gui.blocks.beacon_color_button",
            I18n.translate("mappet.gui.blocks.beacon_color." + value)));
    }

    private boolean isBeaconColor(String value)
    {
        for (String color : BEACON_COLORS)
        {
            if (color.equals(value))
            {
                return true;
            }
        }

        return false;
    }

    private void openBeaconColorMenu()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
        String current = this.data.beaconColor == null ? "none" : this.data.beaconColor.toLowerCase(Locale.ROOT);

        for (String key : BEACON_COLORS)
        {
            IKey label = IKey.lang("mappet.gui.blocks.beacon_color." + key);
            Runnable action = () -> this.setBeaconColor(key);

            if (key.equals(current))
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

    private void setBeaconColor(String key)
    {
        if (this.data == null || !this.editable || key == null)
        {
            return;
        }

        this.data.beaconColor = key;
        this.beaconColorButton.label = this.beaconColorLabel();
    }

    private IKey conditionButtonLabel(String key, Condition condition)
    {
        String value = condition == null || condition.blocks.isEmpty()
            ? I18n.translate("mappet.gui.blocks.condition_default")
            : I18n.translate("mappet.gui.blocks.condition_count", condition.blocks.size());

        return IKey.str(I18n.translate(key, value));
    }

    private void updateConditionButtons()
    {
        this.placeConditionButton.label = this.conditionButtonLabel("mappet.gui.blocks.condition_place",
            this.data == null ? null : this.data.placeCondition);
        this.boneMealConditionButton.label = this.conditionButtonLabel("mappet.gui.blocks.condition_bonemeal",
            this.data == null ? null : this.data.boneMealCondition);
        this.dropConditionButton.label = this.conditionButtonLabel("mappet.gui.blocks.condition_drop",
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
                GuiCustomBlockEditor.this.updateConditionButtons();
            }
        };

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
    }

    private void buildBboxTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_BBOX];
        GuiElement pos1Row = Elements.row(this.mc, 0, this.hitboxPos1);
        GuiElement pos2Row = Elements.row(this.mc, 0, this.hitboxPos2);

        this.hitboxReset.flex().h(20);

        scroll.add(header("mappet.gui.blocks.section_hitbox", header, false));
        scroll.add(this.note("mappet.gui.blocks.hitbox_hint"));
        scroll.add(this.collidableToggle);
        scroll.add(this.hitboxToggle);
        scroll.add(Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos1")).marginTop(5));
        scroll.add(pos1Row);
        scroll.add(Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos2")).marginTop(3));
        scroll.add(pos2Row);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.boxes_label")).marginTop(5));
        scroll.add(this.boxesList);
        this.addBoxButton.flex().h(20);
        scroll.add(this.addBoxButton.marginTop(2));
        scroll.add(this.hitboxReset.marginTop(5));
    }

    private void buildStatesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_STATES];
        GuiElement toolbar = new GuiElement(this.mc);

        toolbar.flex().h(20);
        this.addStateButton.flex().relative(toolbar).xy(0, 0).w(0.5F, -2).h(20);
        this.addExistingStateButton.flex().relative(toolbar).x(0.5F, 2).y(0).w(0.5F, -2).h(20);
        toolbar.add(this.addStateButton, this.addExistingStateButton);

        scroll.add(header("mappet.gui.blocks.section_states", header, false));
        scroll.add(this.note("mappet.gui.blocks.states.warning"));
        scroll.add(this.note("mappet.gui.blocks.states.warning2"));
        scroll.add(toolbar.marginTop(3));
        scroll.add(this.stateCombinations.marginTop(1));
        scroll.add(this.statesList.marginTop(1));
    }

    private void buildEntityTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_ENTITY];

        scroll.add(header("mappet.gui.blocks.section_entity", header, false));
        scroll.add(this.note("mappet.gui.blocks.entity.hint"));
        scroll.add(this.entityEnabledToggle.marginTop(2));
        scroll.add(this.entityInventoryToggle.marginTop(3));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.entity.slots")).marginTop(4));
        scroll.add(this.entitySlots);
        scroll.add(this.entityComparatorToggle.marginTop(3));
        scroll.add(this.entityDropToggle.marginTop(1));
        scroll.add(this.entityEnergyToggle.marginTop(3));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.entity.energy_capacity")).marginTop(2));
        scroll.add(this.entityEnergyCapacity);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.entity.energy_stored")).marginTop(2));
        scroll.add(this.entityEnergyStored);
        scroll.add(this.entityFluidToggle.marginTop(3));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.entity.fluid_capacity")).marginTop(2));
        scroll.add(this.entityFluidCapacity);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.entity.fluid_stored")).marginTop(2));
        scroll.add(this.entityFluidStored);
        scroll.add(this.note("mappet.gui.blocks.entity.note").marginTop(3));
    }

    private void buildPropertiesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_PROPERTIES];

        this.fireSpreadSpeed.flex().h(20);

        GuiElement hardnessCol = this.column("mappet.gui.blocks.hardness_label", this.hardness);
        GuiElement resistanceCol = this.column("mappet.gui.blocks.resistance_label", this.resistance);
        GuiElement luminanceCol = this.column("mappet.gui.blocks.luminance_label", this.luminance);
        GuiElement opacityCol = this.column("mappet.gui.blocks.light_opacity_label", this.lightOpacity);
        GuiElement slipperinessCol = this.column("mappet.gui.blocks.slipperiness_label", this.slipperiness);
        GuiElement speedCol = this.column("mappet.gui.blocks.speed_factor_label", this.speedFactor);
        GuiElement jumpCol = this.column("mappet.gui.blocks.jump_factor_label", this.jumpFactor);

        GuiElement soundRow = new GuiElement(this.mc);
        soundRow.flex().h(20);
        this.soundButton.flex().relative(soundRow).xy(0, 0).w(1F, -24).h(20);
        this.playButton.flex().relative(soundRow).x(1F, -20).y(0).wh(20, 20);
        soundRow.add(this.soundButton, this.playButton);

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

        this.dropCount.flex().h(20);
        this.toolButton.flex().h(20);
        this.toolTierButton.flex().h(20);

        scroll.add(header("mappet.gui.blocks.section_properties", header, false));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.name_in_game")));
        scroll.add(this.name);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.drop_item")).marginTop(3));
        scroll.add(dropRow);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.drop_count")).marginTop(2));
        scroll.add(this.dropCount);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.creative_pick_item")).marginTop(3));
        scroll.add(pickRow);
        scroll.add(this.requiresToolToggle.marginTop(3));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.harvest_tool")).marginTop(2));
        scroll.add(this.toolButton);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.vanilla_tool_tier")).marginTop(3));
        scroll.add(this.toolTierButton);
        scroll.add(this.dropsSelfToggle.marginTop(3));
        scroll.add(this.useLootTableToggle);
        scroll.add(Elements.row(this.mc, 6, hardnessCol, resistanceCol).marginTop(3));
        scroll.add(Elements.row(this.mc, 6, luminanceCol, opacityCol));
        scroll.add(Elements.row(this.mc, 6, slipperinessCol, speedCol, jumpCol));
        scroll.add(this.gravityToggle.marginTop(3));
        scroll.add(this.replaceableToggle);
        scroll.add(this.unbreakableToggle);
        scroll.add(this.burnableToggle);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.fire_spread_label")).marginTop(3));
        scroll.add(this.fireSpreadSpeed);
        scroll.add(this.climbableToggle.marginTop(2));
        scroll.add(this.plantsToggle);
        scroll.add(header("mappet.gui.blocks.section_sound", header, true));
        scroll.add(soundRow);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.section_action_sounds")).marginTop(4));

        for (GuiButtonElement button : this.actionSoundButtons)
        {
            button.flex().h(20);
            scroll.add(button);
        }

        this.addExtraInfoButton.flex().h(20);
        scroll.add(header("mappet.gui.blocks.section_extra_info", header, true));
        scroll.add(this.extraInfoList);
        scroll.add(this.addExtraInfoButton);
    }

    private void buildAdvancedTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_ADVANCED];

        scroll.add(header("mappet.gui.blocks.section_redstone", header, false));
        scroll.add(this.emitsRedstoneToggle);
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.redstone_power")).marginTop(4));
        scroll.add(this.redstonePower);
        scroll.add(this.note("mappet.gui.blocks.redstone_hint").marginTop(2));
        scroll.add(header("mappet.gui.blocks.section_advanced", header, true));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.tick_rate_label")).marginTop(2));
        scroll.add(this.tickRate);
        scroll.add(this.randomTickToggle.marginTop(3));
        scroll.add(this.boneMealToggle.marginTop(1));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.map_color_label")).marginTop(4));
        scroll.add(this.mapColorButton.marginTop(1));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.ai_path_label")).marginTop(4));
        scroll.add(this.aiPathButton.marginTop(1));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.offset_label")).marginTop(4));
        scroll.add(this.offsetButton.marginTop(1));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.enchantment_power_label")).marginTop(4));
        scroll.add(this.enchantmentPower.marginTop(1));
        scroll.add(Elements.label(IKey.lang("mappet.gui.blocks.beacon_color_label")).marginTop(4));
        scroll.add(this.beaconColorButton.marginTop(1));
        scroll.add(header("mappet.gui.blocks.section_conditions", header, true));
        this.placeConditionButton.flex().h(20);
        this.boneMealConditionButton.flex().h(20);
        this.dropConditionButton.flex().h(20);
        scroll.add(this.placeConditionButton);
        scroll.add(this.boneMealConditionButton.marginTop(2));
        scroll.add(this.dropConditionButton.marginTop(2));
    }

    private IKey offsetLabel()
    {
        String value = this.data == null || this.data.randomOffset == null ? "NONE" : this.data.randomOffset;

        return IKey.str(I18n.translate("mappet.gui.blocks.offset_button", value));
    }

    private IKey aiPathLabel()
    {
        String value = this.data == null || this.data.aiPathNodeType == null ? "DEFAULT" : this.data.aiPathNodeType;

        return IKey.str(I18n.translate("mappet.gui.blocks.ai_path_button", value));
    }

    private IKey mapColorLabel()
    {
        String color = this.data == null || this.data.mapColor == null ? "default" : this.data.mapColor;

        return IKey.str(I18n.translate("mappet.gui.blocks.map_color_label_value",
            I18n.translate("mappet.gui.blocks.map_color." + color)));
    }

    private void buildTriggersTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_TRIGGERS];

        scroll.add(header("mappet.gui.blocks.section_triggers", header, false));
        scroll.add(this.note("mappet.gui.blocks.triggers_hint"));

        for (int start = 0; start < TRIGGER_LABELS.length; start += 3)
        {
            GuiElement row = new GuiElement(this.mc);
            int count = Math.min(3, TRIGGER_LABELS.length - start);

            row.flex().h(30);

            for (int col = 0; col < count; col++)
            {
                int index = start + col;
                float x = col / 3F;
                int inset = col == 2 ? -6 : -8;
                GuiLabel label = Elements.label(IKey.lang(TRIGGER_LABELS[index])).color(0xcccccc);

                label.tooltip(IKey.lang(TRIGGER_TIP_KEYS[index]));
                label.flex().relative(row).x(x, 3).y(0).w(1F / 3F, inset).h(9);
                this.triggerElements[index].flex().relative(row).x(x, 3).y(10)
                    .w(1F / 3F, inset).h(20);
                row.add(label, this.triggerElements[index]);
            }

            scroll.add(row.marginTop(start == 0 ? 4 : 3));
        }
    }

    private GuiTrackpadElement boxPad(BoundingBoxData box, int field)
    {
        double value = 0D;

        switch (field)
        {
            case 0: value = box.minX; break;
            case 1: value = box.minY; break;
            case 2: value = box.minZ; break;
            case 3: value = box.maxX; break;
            case 4: value = box.maxY; break;
            case 5: value = box.maxZ; break;
        }

        GuiTrackpadElement pad = new GuiTrackpadElement(this.mc, v ->
        {
            if (this.data == null || !this.editable)
            {
                return;
            }

            double clamped = Math.max(0D, Math.min(1D, v));

            switch (field)
            {
                case 0: box.minX = clamped; break;
                case 1: box.minY = clamped; break;
                case 2: box.minZ = clamped; break;
                case 3: box.maxX = clamped; break;
                case 4: box.maxY = clamped; break;
                case 5: box.maxZ = clamped; break;
            }
        });

        pad.limit(0, 1);
        pad.increment(0.05);
        pad.setValue(value);

        return pad;
    }

    private void rebuildBoxesList()
    {
        if (this.boxesList == null)
        {
            return;
        }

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
                pads.flex().relative(row).xy(0, 0).w(1F, -22).h(20);

                for (int f = 0; f < 6; f++)
                {
                    GuiTrackpadElement pad = this.boxPad(box, f);

                    pad.tooltip(IKey.lang(BOX_TIPS[f]));
                    pad.flex().relative(pads).x(f / 6F).y(0).w(1F / 6F, f == 5 ? 0 : -2).h(20);
                    pads.add(pad);
                }

                remove.tooltip(IKey.lang("mappet.gui.blocks.box_remove"));
                remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
                row.add(pads, remove);
                this.boxesList.add(row);
            }
        }

        this.resize();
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
                        this.data.extraInfo.set(index, text);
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

                remove.tooltip(IKey.lang("mappet.gui.blocks.remove_extra_info"));
                remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
                row.add(field, remove);
                this.extraInfoList.add(row);
            }
        }

        this.resize();
    }

    private int stateCombinationCount()
    {
        int result = 1;

        if (this.data != null)
        {
            for (StatePropertyData state : this.data.states)
            {
                result *= Math.max(1, state.getValueCount());

                if (result > StatePropertyData.MAX_COMBINATIONS)
                {
                    return result;
                }
            }
        }

        return result;
    }

    private boolean canAddState(StatePropertyData property)
    {
        if (this.data == null || this.data.states.size() >= StatePropertyData.MAX_PROPERTIES
            || "waterlogged".equals(property.name))
        {
            return false;
        }

        return this.stateCombinationCount() <= StatePropertyData.MAX_COMBINATIONS / Math.max(1, property.getValueCount());
    }

    private void rebuildStatesList()
    {
        if (this.statesList == null)
        {
            return;
        }

        this.statesList.removeAll();

        if (this.data == null || this.data.states.isEmpty())
        {
            GuiLabel empty = Elements.label(IKey.lang("mappet.gui.blocks.states.empty")).color(0x888888);

            empty.marginTop(3);
            empty.marginBottom(3);
            this.statesList.add(empty);
            this.stateCombinations.label = IKey.str("");
        }
        else
        {
            for (StatePropertyData state : this.data.states)
            {
                state.normalize();
                this.statesList.add(this.createStateCard(state));
            }

            int combinations = this.stateCombinationCount();

            this.stateCombinations.label = IKey.format("mappet.gui.blocks.states.combinations", combinations);
        }

        this.resize();
    }

    private GuiElement createStateCard(StatePropertyData state)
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
        String summaryText = I18n.translate("mappet.gui.blocks.states.values") + ": " + state.describeValues();
        GuiLabel summaryLabel = Elements.label(IKey.str(this.mc.textRenderer.trimToWidth(summaryText, 420)))
            .color(0x999999);
        GuiLabel defaultLabel = Elements.label(IKey.lang("mappet.gui.blocks.states.default")).color(0xcccccc);
        GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
        {
            if (this.data != null)
            {
                this.data.states.remove(state);
                this.rebuildStatesList();
            }
        });

        remove.tooltip(IKey.lang("mappet.gui.blocks.states.remove"));
        card.flex().h(50);
        titleLabel.flex().relative(card).xy(6, 4).w(1F, -30).h(9);
        summaryLabel.flex().relative(card).xy(6, 14).w(1F, -12).h(9);
        defaultLabel.flex().relative(card).xy(6, 31).w(68, 9);
        remove.flex().relative(card).x(1F, -20).y(4).wh(16, 16);
        card.add(titleLabel, summaryLabel, defaultLabel, remove);

        if ("logic".equals(state.type))
        {
            GuiToggleElement toggle = new GuiToggleElement(this.mc,
                IKey.lang("mappet.gui.blocks.states.default_on"), b ->
            {
                state.defaultValue = b.isToggled() ? "true" : "false";
            });

            toggle.toggled("true".equals(state.defaultValue));
            toggle.flex().relative(card).x(74).y(24).w(1F, -80).h(20);
            card.add(toggle);
        }
        else if ("integer".equals(state.type))
        {
            GuiTrackpadElement pad = new GuiTrackpadElement(this.mc, v ->
            {
                state.defaultValue = String.valueOf(clampInt(v, state.min, state.max));
            });

            pad.limit(state.min, state.max).integer();

            try
            {
                pad.setValue(Integer.parseInt(state.defaultValue));
            }
            catch (Exception ignored)
            {
                pad.setValue(state.min);
            }

            pad.flex().relative(card).x(74).y(24).w(1F, -80).h(20);
            card.add(pad);
        }
        else
        {
            GuiButtonElement button = new GuiButtonElement(this.mc,
                IKey.str(I18n.translate("mappet.gui.blocks.states.default_value", state.defaultValue)), b ->
            {
                List<String> values = state.getEnumValues();

                if (!values.isEmpty())
                {
                    int index = values.indexOf(state.defaultValue);

                    state.defaultValue = values.get((index + 1) % values.size());
                    b.label = IKey.str(I18n.translate("mappet.gui.blocks.states.default_value",
                        state.defaultValue));
                }
            });

            button.flex().relative(card).x(74).y(24).w(1F, -80).h(20);
            card.add(button);
        }

        return card;
    }

    private void openStatePropertyOverlay()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStatePropertyOverlay overlay = new GuiStatePropertyOverlay(this.mc, this.data.states, property ->
        {
            if (this.data != null && this.canAddState(property))
            {
                this.data.states.add(property);
                this.rebuildStatesList();
            }
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.55F, 0.72F);
    }

    private void openExistingStatePicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        Map<String, StatePropertyData> options = new LinkedHashMap<String, StatePropertyData>();

        for (StatePropertyData preset : StatePropertyPresets.get())
        {
            boolean used = false;

            for (StatePropertyData current : this.data.states)
            {
                if (current.name.equals(preset.name))
                {
                    used = true;
                    break;
                }
            }

            if (used || "waterlogged".equals(preset.name) || !this.canAddState(preset))
            {
                continue;
            }

            String key = preset.getDisplayName();

            if (!key.equalsIgnoreCase(preset.name))
            {
                key += " (" + preset.name + ")";
            }

            options.putIfAbsent(key, preset);
        }

        if (options.isEmpty())
        {
            return;
        }

        final GuiStringOverlayPanel[] holder = new GuiStringOverlayPanel[1];

        holder[0] = new GuiStringOverlayPanel(this.mc, IKey.lang("mappet.gui.blocks.states.add_existing_title"),
            false, new ArrayList<String>(options.keySet()), label ->
        {
            StatePropertyData preset = options.get(label);

            if (preset != null && this.data != null && this.editable && this.canAddState(preset))
            {
                this.data.states.add(preset.copy());
                this.rebuildStatesList();
            }

            if (holder[0] != null)
            {
                holder[0].close();
            }
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), holder[0], 0.5F, 0.7F);
    }

    private void updateEntityControls()
    {
        boolean hasData = this.data != null && this.editable;
        boolean enabled = hasData && this.data.blockEntity;
        boolean inventory = enabled && this.data.entityInventory;

        this.entityEnabledToggle.setEnabled(hasData);
        this.entityInventoryToggle.setEnabled(enabled);
        this.entitySlots.setEnabled(inventory);
        this.entityComparatorToggle.setEnabled(inventory);
        this.entityDropToggle.setEnabled(inventory);
        boolean energy = enabled && this.data.entityEnergy;
        boolean fluid = enabled && this.data.entityFluid;
        this.entityEnergyToggle.setEnabled(enabled);
        this.entityEnergyCapacity.setEnabled(energy);
        this.entityEnergyStored.setEnabled(energy);
        this.entityFluidToggle.setEnabled(enabled);
        this.entityFluidCapacity.setEnabled(fluid);
        this.entityFluidStored.setEnabled(fluid);
    }

    private void layoutEqual(GuiElement row, int gap, GuiElement... items)
    {
        int count = items.length;

        for (int i = 0; i < count; i++)
        {
            items[i].flex().relative(row).x(i / (float) count).y(0)
                .w(1F / count, i == count - 1 ? 0 : -gap).h(1F);
        }
    }

    private void layoutRowButtons(Direction[] sides, GuiElement row)
    {
        for (int i = 0; i < sides.length; i++)
        {
            GuiButtonElement button = this.sourceButtons[sides[i].getId()];

            button.flex().relative(row).x(i / 3F).y(0).w(1F / 3F, i == 2 ? 0 : -4).h(1F);
        }
    }

    public CustomBlockData getData()
    {
        return this.data;
    }

    public void setData(CustomBlockData data, boolean allowed)
    {
        boolean wasEmpty = this.data == null;

        this.data = data;
        this.editable = data != null && allowed;
        this.setVisible(data != null);
        this.setEnabled(this.editable);

        if (data == null)
        {
            return;
        }

        this.loading = true;
        this.initialized = false;
        this.selectionPinned = false;
        this.targetSide = Direction.NORTH;
        this.sourceFace = Direction.NORTH;
        this.selectedSound = data.sound == null || data.sound.isEmpty() ? null : Identifier.tryParse(data.sound);

        this.name.setText(data.name == null ? "" : data.name);
        this.dropCount.setValue(data.dropCount);
        this.requiresToolToggle.toggled(data.requiresTool);
        this.toolButton.label = this.toolLabel();
        this.toolTierButton.label = this.tierLabel();
        this.dropItemSlot.setStack(itemStackFor(data.dropItem));
        this.creativePickSlot.setStack(itemStackFor(data.creativePickItem));
        this.hardness.setValue(data.hardness);
        this.resistance.setValue(data.resistance);
        this.luminance.setValue(data.luminance);
        this.lightOpacity.setValue(data.lightOpacity);
        this.slipperiness.setValue(data.slipperiness);
        this.speedFactor.setValue(data.speedFactor);
        this.jumpFactor.setValue(data.jumpFactor);
        this.redstonePower.setValue(data.redstonePower);

        this.dropsSelfToggle.toggled(data.dropsSelf);
        this.useLootTableToggle.toggled(data.useLootTable);
        this.gravityToggle.toggled(data.gravity);
        this.replaceableToggle.toggled(data.replaceable);
        this.unbreakableToggle.toggled(data.unbreakable);
        this.burnableToggle.toggled(data.burnable);
        this.climbableToggle.toggled(data.climbable);
        this.fireSpreadSpeed.setValue(data.fireSpreadSpeed);
        this.plantsToggle.toggled(data.plantsCanStay);
        this.emitsRedstoneToggle.toggled(data.emitsRedstone);
        this.tickRate.setValue(data.tickRate);
        this.randomTickToggle.toggled(data.randomTick);
        this.boneMealToggle.toggled(data.boneMeal);
        this.mapColorButton.label = this.mapColorLabel();
        this.aiPathButton.label = this.aiPathLabel();
        this.offsetButton.label = this.offsetLabel();
        this.enchantmentPower.setValue(data.enchantmentPower);
        this.beaconColorButton.label = this.beaconColorLabel();
        this.hitboxToggle.toggled(data.customHitbox);
        this.collidableToggle.toggled(data.collidable);
        this.hitboxPos1.set(clamp(data.hitboxPos1));
        this.hitboxPos2.set(clamp(data.hitboxPos2));

        this.entityEnabledToggle.toggled(data.blockEntity);
        this.entityInventoryToggle.toggled(data.entityInventory);
        this.entityComparatorToggle.toggled(data.entityComparator);
        this.entityDropToggle.toggled(data.entityDropInventory);
        this.entityEnergyToggle.toggled(data.entityEnergy);
        this.entityEnergyCapacity.setValue(data.energyCapacity);
        this.entityEnergyStored.setValue(Math.min(data.energyStored, data.energyCapacity));
        this.entityFluidToggle.toggled(data.entityFluid);
        this.entityFluidCapacity.setValue(data.fluidCapacity);
        this.entityFluidStored.setValue(Math.min(data.fluidStored, data.fluidCapacity));
        this.entitySlots.setValue(data.entitySlots);

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updateTitle();
        this.updateModelButton();
        this.updateAuxTextureButtons();
        this.updateDropLabels();
        this.updateSoundButton();
        this.updateActionSoundButtons();
        this.updateFaceButtons();
        this.tintButton.label = this.tintLabel();
        this.itemTintToggle.toggled(data.itemTint);
        this.tiltToggle.toggled(data.canTilt);
        this.rotationButton.label = this.rotationLabel();
        this.formButton.label = this.formLabel();
        this.waterloggedToggle.toggled(data.waterlogged);
        this.bothSidesToggle.toggled(data.bothSides);
        this.updateConditionButtons();

        this.cube.setSelected(this.targetSide);
        this.cube.invalidate();
        this.loadTargetFace();

        this.loading = false;

        this.updateHitboxControls();
        this.updateRedstoneControls();
        this.updateEntityControls();
        this.updateDropControls();
        this.updateSourceButtons();
        this.rebuildStatesList();
        this.rebuildExtraInfoList();
        this.rebuildBoxesList();

        if (wasEmpty)
        {
            this.selectTab(TAB_DISPLAY);
        }

        if (this.area.w > 0 && this.area.h > 0)
        {
            this.resize();
        }
    }

    private Trigger triggerFor(int index)
    {
        if (this.data == null)
        {
            return null;
        }

        switch (index)
        {
            case 0: return this.data.triggerPlace;
            case 1: return this.data.triggerBreak;
            case 2: return this.data.triggerInteract;
            case 3: return this.data.triggerClick;
            case 4: return this.data.triggerNeighborChanged;
            case 5: return this.data.triggerTickUpdate;
            case 6: return this.data.triggerExplosion;
            case 7: return this.data.triggerEntityCollision;
            case 8: return this.data.triggerEntityWalk;
            case 9: return this.data.triggerProjectileHit;
            case 10: return this.data.triggerPlacedByEntity;
            case 11: return this.data.triggerRedstoneOn;
            case 12: return this.data.triggerRedstoneOff;
            case 13: return this.data.triggerRandomTick;
            case 14: return this.data.triggerBonemeal;
            default: return null;
        }
    }

    private void updateTitle()
    {
        String name = this.data == null || this.data.name == null || this.data.name.isEmpty()
            ? (this.data == null ? "" : this.data.getId()) : this.data.name;

        this.titleLabel.label = IKey.format("mappet.gui.blocks.editor_title_named", name);
    }

    private void updateModelButton()
    {
        String model = this.data == null || this.data.model == null ? "" : this.data.model;

        this.modelButton.label = IKey.format("mappet.gui.blocks.model_button",
            model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model") : model);
    }

    private static String nextOption(String[] options, String current)
    {
        for (int i = 0; i < options.length; i++)
        {
            if (options[i].equals(current))
            {
                return options[(i + 1) % options.length];
            }
        }

        return options[0];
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

        net.minecraft.item.Item item = Registries.ITEM.get(id);

        return item == null || item == net.minecraft.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void updateAuxTextureButtons()
    {
        String item = this.data == null || this.data.itemTexture == null ? "" : this.data.itemTexture;
        String particle = this.data == null || this.data.particleTexture == null ? "" : this.data.particleTexture;

        this.itemTextureButton.label = IKey.str(I18n.translate("mappet.gui.blocks.item_texture_label",
            item.isEmpty() ? I18n.translate("mappet.gui.blocks.texture_none") : item));
        this.particleTextureButton.label = IKey.str(I18n.translate("mappet.gui.blocks.particle_texture_label",
            particle.isEmpty() ? I18n.translate("mappet.gui.blocks.texture_none") : particle));
    }

    private void openAuxTexturePicker(String kind)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        String current = "item".equals(kind) ? this.data.itemTexture : this.data.particleTexture;
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            if (this.data == null)
            {
                return;
            }

            String value = texture == null ? "" : texture.toString();

            if ("item".equals(kind))
            {
                this.data.itemTexture = value;
            }
            else
            {
                this.data.particleTexture = value;
            }

            this.updateAuxTextureButtons();
        });

        overlay.set(current == null || current.isEmpty() ? null : Identifier.tryParse(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private IKey toolLabel()
    {
        String tool = this.data == null || this.data.tool == null ? "Not specified" : this.data.tool;

        return IKey.str(I18n.translate("mappet.gui.blocks.tool_button", tool));
    }

    private IKey tierLabel()
    {
        String tier = this.data == null || this.data.toolTier == null ? "NONE" : this.data.toolTier;

        return IKey.str(I18n.translate("mappet.gui.blocks.tier_button", tier));
    }

    private void updateDropLabels()
    {
        this.dropItemLabel.label = IKey.str(I18n.translate("mappet.gui.blocks.drop_item_value",
            this.dropItemName(this.data == null ? "" : this.data.dropItem)));
        this.creativePickLabel.label = IKey.str(I18n.translate("mappet.gui.blocks.creative_pick_value",
            this.dropItemName(this.data == null ? "" : this.data.creativePickItem)));
    }

    private String dropItemName(String itemId)
    {
        if (itemId == null || itemId.isEmpty())
        {
            return I18n.translate("mappet.gui.blocks.self_block");
        }

        Identifier id = Identifier.tryParse(itemId);

        if (id == null)
        {
            return itemId;
        }

        net.minecraft.item.Item item = Registries.ITEM.get(id);

        if (item == null || item == net.minecraft.item.Items.AIR)
        {
            return I18n.translate("mappet.gui.blocks.self_block");
        }

        return new ItemStack(item).getName().getString();
    }

    private void updateDropControls()
    {
        boolean editable = this.data != null && this.editable;
        boolean tool = editable && this.data.requiresTool;

        this.dropItemSlot.setEnabled(editable);
        this.dropCount.setEnabled(editable);
        this.creativePickSlot.setEnabled(editable);
        this.requiresToolToggle.setEnabled(editable);
        this.toolButton.setEnabled(tool);
        this.toolTierButton.setEnabled(tool);
    }

    private void updateSoundButton()
    {
        this.soundButton.label = IKey.format("mappet.gui.blocks.sound_button",
            this.selectedSound == null ? I18n.translate("mappet.gui.blocks.sound_auto")
                : this.selectedSound.toString());
    }

    private String actionSound(int index)
    {
        if (this.data == null)
        {
            return "";
        }

        switch (index)
        {
            case 0: return this.data.soundBreak;
            case 1: return this.data.soundStep;
            case 2: return this.data.soundPlace;
            case 3: return this.data.soundHit;
            default: return this.data.soundFall;
        }
    }

    private void setActionSound(int index, String value)
    {
        if (this.data == null)
        {
            return;
        }

        switch (index)
        {
            case 0: this.data.soundBreak = value; break;
            case 1: this.data.soundStep = value; break;
            case 2: this.data.soundPlace = value; break;
            case 3: this.data.soundHit = value; break;
            default: this.data.soundFall = value; break;
        }
    }

    private void updateActionSoundButtons()
    {
        for (int i = 0; i < ACTION_SOUNDS.length; i++)
        {
            String value = this.actionSound(i);

            this.actionSoundButtons[i].label = IKey.str(I18n.translate("mappet.gui.blocks.action_sound_button",
                I18n.translate("mappet.gui.blocks.action_sound." + ACTION_SOUNDS[i]),
                value == null || value.isEmpty() ? I18n.translate("mappet.gui.blocks.sound_auto") : value));
        }
    }

    private void openActionSoundOverlay(int index)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        Identifier current = Identifier.tryParse(this.actionSound(index));
        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, sound ->
        {
            this.setActionSound(index, sound == null ? "" : sound.toString());
            this.updateActionSoundButtons();
        });

        overlay.set(current);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void updateHitboxControls()
    {
        boolean enabled = this.editable && this.data != null && this.data.customHitbox;

        this.setVecEnabled(this.hitboxPos1, enabled);
        this.setVecEnabled(this.hitboxPos2, enabled);
        this.hitboxReset.setEnabled(enabled);
    }

    private void setVecEnabled(GuiVecPosElement vec, boolean enabled)
    {
        vec.setEnabled(enabled);
        vec.x.setEnabled(enabled);
        vec.y.setEnabled(enabled);
        vec.z.setEnabled(enabled);
    }

    private void updateRedstoneControls()
    {
        this.redstonePower.setEnabled(this.editable && this.data != null && this.data.emitsRedstone);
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

    private static Vec3d clamp(Vec3d pos)
    {
        return new Vec3d(clamp01(pos.x), clamp01(pos.y), clamp01(pos.z));
    }

    private static double clamp01(double value)
    {
        return Math.max(0D, Math.min(1D, value));
    }

    private static int clampInt(double value, int min, int max)
    {
        return Math.max(min, Math.min(max, (int) Math.round(value)));
    }

    private void sanitizeHitbox(GuiVecPosElement element)
    {
        element.clamp(Vec3d.ZERO, new Vec3d(1, 1, 1));
        element.x.normal = 0.05;
        element.x.increment = 0.05;
        element.y.normal = 0.05;
        element.y.increment = 0.05;
        element.z.normal = 0.05;
        element.z.increment = 0.05;
        element.context(null);
    }

    private void resetHitbox()
    {
        if (this.data == null)
        {
            return;
        }

        this.data.hitboxPos1 = Vec3d.ZERO;
        this.data.hitboxPos2 = new Vec3d(1, 1, 1);
        this.hitboxPos1.set(this.data.hitboxPos1);
        this.hitboxPos2.set(this.data.hitboxPos2);
    }

    private GuiButtonElement createSourceButton(Direction side)
    {
        GuiButtonElement button = new GuiButtonElement(this.mc,
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        button.tooltip(IKey.lang("mappet.gui.blocks.source_face_tooltip"));
        this.sourceButtons[side.getId()] = button;

        return button;
    }

    private String faceName(Direction side)
    {
        return I18n.translate("mappet.gui.blocks.face." + side.getName());
    }

    private String materialName()
    {
        if (this.selectedTexture != null)
        {
            String path = this.selectedTexture.getPath();
            int slash = path.lastIndexOf('/');

            return slash >= 0 ? path.substring(slash + 1) : path;
        }

        if (this.selectedState.isAir())
        {
            return I18n.translate("mappet.gui.facade.empty");
        }

        String name = this.selectedState.getBlock().getName().getString();

        if (name == null || name.isEmpty())
        {
            name = String.valueOf(Registries.BLOCK.getId(this.selectedState.getBlock()));
        }

        return name;
    }

    private void updateMaterialLabel()
    {
        this.selectedFaceLabel.label = IKey.format("mappet.gui.blocks.face_selected", this.faceName(this.targetSide));
    }

    private void updateFaceButtons()
    {
        int primary = McLib.primaryColor.get() & 0xffffff;

        for (Direction side : FACE_ORDER)
        {
            GuiButtonElement button = this.faceButtons[side.getId()];

            if (button == null)
            {
                continue;
            }

            boolean selected = side == this.targetSide;

            button.color(selected ? primary : 0x22262B);
            button.textColor(selected ? 0xffffff : 0xbbbbbb, true);
        }
    }

    private void updateSourceButtons()
    {
        boolean hasMaterial = this.selectedTexture != null || !this.selectedState.isAir();
        int primary = McLib.primaryColor.get() & 0xffffff;

        for (Direction side : Direction.values())
        {
            GuiButtonElement button = this.sourceButtons[side.getId()];

            if (button == null)
            {
                continue;
            }

            boolean selected = side == this.sourceFace;

            button.setEnabled(this.editable && hasMaterial);
            button.color(selected ? primary : 0x33373D);
            button.textColor(selected ? 0xffffff : 0xbfbfbf, true);
        }
    }

    private void selectTargetFace(Direction side)
    {
        if (side == null)
        {
            return;
        }

        this.targetSide = side;
        this.cube.setSelected(side);
        this.updateFaceButtons();
        this.loadTargetFace();
    }

    private void selectSourceFace(Direction side)
    {
        this.selectionPinned = true;
        this.sourceFace = side;
        this.updateSourceButtons();
    }

    private void selectStack(ItemStack stack)
    {
        if (this.loading || stack == null || !this.editable)
        {
            return;
        }

        if (stack.isEmpty())
        {
            this.selectedTexture = null;
            this.selectedState = Blocks.AIR.getDefaultState();
            this.selectedBlockId = "";
            this.refreshMaterial();
            return;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem))
        {
            this.refreshMaterial();
            return;
        }

        Block block = blockItem.getBlock();

        if (block == Blocks.AIR)
        {
            this.selectedTexture = null;
            this.selectedState = Blocks.AIR.getDefaultState();
            this.selectedBlockId = "";
            this.refreshMaterial();
            return;
        }

        if (block instanceof mchorse.mappet.blocks.IFacadeBlock)
        {
            this.refreshMaterial();
            return;
        }

        Identifier id = Registries.BLOCK.getId(block);

        this.selectionPinned = true;
        this.selectedTexture = null;
        this.selectedState = block.getDefaultState();
        this.selectedBlockId = id == null ? "" : id.toString();
        this.refreshMaterial();
    }

    private void openTexturePicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(this.mc, texture ->
        {
            this.selectionPinned = true;

            if (texture == null)
            {
                this.selectedTexture = null;
                this.selectedState = Blocks.AIR.getDefaultState();
                this.selectedBlockId = "";
            }
            else
            {
                this.selectedTexture = texture;
                this.selectedState = Blocks.AIR.getDefaultState();
                this.selectedBlockId = "";
            }

            this.refreshMaterial();
        });

        overlay.set(this.selectedTexture);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.8F);
    }

    private void openModelPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.model_picker"), true, CustomBlockTextures.getModels(), value ->
        {
            if (this.data != null)
            {
                this.data.model = value == null ? "" : value;
                this.updateModelButton();
            }
        });

        overlay.set(this.data.model == null ? "" : this.data.model);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    private void openSoundOverlay()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(this.mc, this::setSound);

        overlay.set(this.selectedSound);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.85F);
    }

    private void setSound(Identifier sound)
    {
        this.selectedSound = sound;

        if (this.data != null)
        {
            this.data.sound = sound == null ? "" : sound.toString();
        }

        this.updateSoundButton();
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

        BlockState material = this.selectedTexture == null && !this.selectedState.isAir()
            ? this.selectedState : Blocks.STONE.getDefaultState();
        BlockSoundGroup group = material.getSoundGroup();

        this.mc.getSoundManager().play(PositionedSoundInstance.master(group.getStepSound(),
            group.getPitch(), group.getVolume() * 0.6F));
    }

    private void clearFace()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.selectedTexture = null;
        this.selectedState = Blocks.AIR.getDefaultState();
        this.selectedBlockId = "";
        this.sourceFace = this.targetSide;
        this.selectionPinned = true;
        this.data.setTexture(this.targetSide, "");
        this.data.setBlockMaterial(this.targetSide, "");
        this.data.setSourceFace(this.targetSide, this.targetSide);
        this.refreshMaterial();
        this.cube.invalidate();
    }

    private void applyCurrentFace()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        this.selectionPinned = true;
        this.writeFace(this.targetSide, this.selectedTexture, this.selectedState, this.selectedBlockId,
            this.sourceFace);
        this.cube.invalidate();
    }

    private void applyAll()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        for (Direction side : Direction.values())
        {
            this.writeFace(side, this.selectedTexture, this.selectedState, this.selectedBlockId,
                this.sourceFace);
        }

        this.cube.invalidate();
    }

    private void writeFace(Direction side, Identifier texture, BlockState state, String blockId, Direction source)
    {
        if (this.data == null)
        {
            return;
        }

        if (texture != null)
        {
            this.data.setTexture(side, texture.toString());
            this.data.setBlockMaterial(side, "");
        }
        else if (state != null && !state.isAir())
        {
            this.data.setTexture(side, "");
            this.data.setBlockMaterial(side, blockId);
        }
        else
        {
            this.data.setTexture(side, "");
            this.data.setBlockMaterial(side, "");
        }

        this.data.setSourceFace(side, source);
    }

    private Identifier getFaceTexture(Direction side)
    {
        String value = this.data == null ? "" : this.data.getTexture(side);

        return value == null || value.isEmpty() ? null : Identifier.tryParse(value);
    }

    private BlockState getFaceBlockState(Direction side)
    {
        String value = this.data == null ? "" : this.data.getBlockMaterial(side);

        return resolveBlockState(value);
    }

    private Direction getFaceSource(Direction side)
    {
        return this.data == null ? side : this.data.getSourceFace(side);
    }

    private static BlockState resolveBlockState(String blockId)
    {
        if (blockId == null || blockId.isEmpty())
        {
            return Blocks.AIR.getDefaultState();
        }

        Identifier id = Identifier.tryParse(blockId);

        if (id == null)
        {
            return Blocks.AIR.getDefaultState();
        }

        Block block = Registries.BLOCK.get(id);

        return block == null ? Blocks.AIR.getDefaultState() : block.getDefaultState();
    }

    private BlockState previewTemplateState()
    {
        try
        {
            return BlockFacade.template(BlockFacade.buildState(this.previewFacadeForm(),
                Direction.NORTH, BlockHalf.BOTTOM));
        }
        catch (Exception ignored)
        {
            return Blocks.STONE.getDefaultState();
        }
    }

    private FacadeForm previewFacadeForm()
    {
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);

        return switch (form)
        {
            case SLAB -> FacadeForm.SLAB;
            case SLAB_TOP -> FacadeForm.SLAB_TOP;
            case SLAB_DOUBLE -> FacadeForm.SLAB_DOUBLE;
            case STAIRS -> FacadeForm.STAIRS;
            case FENCE -> FacadeForm.FENCE;
            case WALL -> FacadeForm.WALL;
            case DOOR -> FacadeForm.DOOR;
            default -> FacadeForm.FULL;
        };
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        return List.of(new GuiFacadeCubeElement.PreviewPart(this.previewTemplateState(), 0F,
            this::getPreviewFaceData, false, true));
    }

    private TileFacade.FaceRenderData getPreviewFaceData(Direction side)
    {
        Identifier texture = this.getFaceTexture(side);
        Direction source = this.getFaceSource(side);

        if (texture != null)
        {
            return new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), texture, source);
        }

        BlockState state = this.getFaceBlockState(side);

        if (state != null && !state.isAir())
        {
            return new TileFacade.FaceRenderData(state, null, source);
        }

        /* Cleared faces and minecraft:air stay transparent in the preview. */
        return new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), null, side);
    }

    private void loadTargetFace()
    {
        String texture = this.data == null ? "" : this.data.getTexture(this.targetSide);
        String block = this.data == null ? "" : this.data.getBlockMaterial(this.targetSide);
        boolean hasFace = (texture != null && !texture.isEmpty()) || (block != null && !block.isEmpty());

        if (!this.selectionPinned && (!this.initialized || hasFace))
        {
            if (texture != null && !texture.isEmpty())
            {
                this.selectedTexture = Identifier.tryParse(texture);
                this.selectedState = Blocks.AIR.getDefaultState();
                this.selectedBlockId = "";
            }
            else
            {
                this.selectedTexture = null;
                this.selectedBlockId = block == null ? "" : block;
                this.selectedState = resolveBlockState(this.selectedBlockId);
            }

            this.sourceFace = this.getFaceSource(this.targetSide);
        }

        this.initialized = true;
        this.updateMaterialLabel();
        this.updateFaceButtons();
        this.refreshMaterial();
    }

    private void refreshMaterial()
    {
        boolean wasLoading = this.loading;

        this.loading = true;

        ItemStack stack = ItemStack.EMPTY;

        if (this.selectedTexture == null && this.selectedState != null && !this.selectedState.isAir())
        {
            ItemStack candidate = new ItemStack(this.selectedState.getBlock().asItem());

            if (!candidate.isEmpty())
            {
                stack = candidate;
            }
            else
            {
                Identifier id = Registries.BLOCK.getId(this.selectedState.getBlock());
                net.minecraft.item.Item item = id == null ? null : Registries.ITEM.get(id);

                if (item != null && item != net.minecraft.item.Items.AIR)
                {
                    stack = new ItemStack(item);
                }
            }
        }

        this.blockSlot.setStack(stack);
        this.materialPreview.invalidate();
        this.materialNameLabel.label = IKey.str(this.materialName());
        this.materialIdLabel.label = IKey.str(this.selectedTexture != null
            ? this.selectedTexture.toString()
            : this.selectedState.isAir() ? "" : String.valueOf(Registries.BLOCK.getId(this.selectedState.getBlock())));
        this.loading = wasLoading;
        this.updateSourceButtons();
    }

    @Override
    public void resize()
    {
        super.resize();

        if (this.frame != null)
        {
            this.layout();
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

        if (this.cube.isDragging())
        {
            GuiContext current = GuiBase.getCurrent();

            if (current != null)
            {
                this.cube.drag(current.mouseX, current.mouseY);
            }
        }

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

    /** Simple dark panel used behind the 3D preview. */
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
