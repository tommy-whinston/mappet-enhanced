package mchorse.mappet.client.gui.elements;

import mchorse.mappet.Mappet;
import mchorse.mappet.MappetClient;
import mchorse.mappet.api.blocks.BoundingBoxData;
import mchorse.mappet.api.blocks.CreativeTabData;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.StatePropertyData;
import mchorse.mappet.api.blocks.StatePropertyPresets;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.gui.conditions.GuiConditionOverlayPanel;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiCreativeTabsOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.mixins.BlockModelsAccessor;
import mchorse.mappet.client.gui.utils.overlays.GuiStatePropertyOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mappet.client.renders.block.CustomModelBounds;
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
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.WallShape;
import net.minecraft.state.property.Properties;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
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
    private static final int TAB_PROPERTIES = 1;
    private static final int TAB_ADVANCED = 2;
    private static final int TAB_STATES = 3;
    private static final int TAB_ENTITY = 4;
    private static final int TAB_BBOX = 5;
    private static final int TAB_TRIGGERS = 6;

    private static final String[] TAB_KEYS = {
        "mappet.gui.blocks.tab.display",
        "mappet.gui.blocks.tab.properties",
        "mappet.gui.blocks.tab.advanced",
        "mappet.gui.blocks.tab.states",
        "mappet.gui.blocks.tab.entity",
        "mappet.gui.blocks.tab.bbox",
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
    private static final String[][] TRIGGER_CHIPS = {
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "player", "state_*"},
        {"x", "y", "z", "world", "block", "player", "hand", "face", "state_*"},
        {"x", "y", "z", "world", "block", "player", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "player", "state_*"},
        {"x", "y", "z", "world", "block", "player", "state_*"},
        {"x", "y", "z", "world", "block", "player", "face", "state_*"},
        {"x", "y", "z", "world", "block", "player", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"},
        {"x", "y", "z", "world", "block", "state_*"}
    };
    private static final String[] MAP_COLORS = {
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
    private static final String[] TOOL_OPTIONS = {"Not specified", "pickaxe", "axe", "shovel", "hoe"};
    private static final String[] TIER_OPTIONS = {"NONE", "STONE", "IRON", "DIAMOND"};
    private static final String[] ACTION_SOUNDS = {"break", "step", "place", "hit", "fall", "open", "close"};
    private static final String[] BOX_TIPS = {
        "mappet.gui.blocks.box_tip.min_x", "mappet.gui.blocks.box_tip.min_y", "mappet.gui.blocks.box_tip.min_z",
        "mappet.gui.blocks.box_tip.max_x", "mappet.gui.blocks.box_tip.max_y", "mappet.gui.blocks.box_tip.max_z"
    };
    private static final String[] OFFSET_TYPES = {"NONE", "XZ", "XYZ"};
    private static final String[] PISTON_REACTIONS = {"NORMAL", "DESTROY", "BLOCK", "PUSH_ONLY", "IGNORE"};
    private static final String[] ROTATION_MODES = {"none", "y_player", "y_face", "du_player", "du_face", "log"};
    private static final String[] TRANSPARENCY_TYPES = {"SOLID", "CUTOUT", "CUTOUT_MIPPED", "TRANSLUCENT"};
    private static final String[] TINT_TYPES = {
        "No tint", "Grass", "Foliage", "Birch foliage", "Spruce foliage", "Default foliage",
        "Water", "Sky", "Fog", "Water fog"
    };

    private CustomBlockData data;
    private boolean editable;
    private boolean loading;
    private boolean initialized;
    private Runnable saveCallback;
    private NbtCompound lastSavedTag;
    private NbtCompound observedTag;
    private long lastChangeAt;
    private long lastCheckAt;
    private long lastReloadVersion;
    private Object lastPreviewModels;
    private boolean selectionPinned;
    private int activeTab = TAB_DISPLAY;
    private final List<GuiPairRow> pairRows = new ArrayList<GuiPairRow>();
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private int doorHalf = 0;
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
    private final GuiPanel hitboxPreviewBox;
    private final GuiFacadeCubeElement hitboxCube;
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
    private final GuiButtonElement copyBlockButton;
    private final GuiButtonElement modelButton;
    private final GuiButtonElement itemTextureButton;
    private final GuiButtonElement particleTextureButton;
    private final GuiToggleElement waterloggedToggle;
    private final GuiToggleElement bothSidesToggle;
    private final GuiToggleElement transparentToggle;
    private final GuiButtonElement transparencyButton;
    private final GuiToggleElement hideFluidToggle;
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
    private final GuiToggleElement disableOffsetToggle;
    private final GuiButtonElement hitboxFromModel;
    private final GuiElement boxesList;
    private final GuiButtonElement addBoxButton;

    /* Properties tab */
    private final GuiTextElement name;
    private final GuiButtonElement creativeTabButton;
    private final GuiTrackpadElement hardness;
    private final GuiTrackpadElement resistance;
    private final GuiTrackpadElement luminance;
    private final GuiTrackpadElement lightOpacity;
    private final GuiTrackpadElement slipperiness;
    private final GuiTrackpadElement speedFactor;
    private final GuiTrackpadElement jumpFactor;
    private final GuiToggleElement dropsSelfToggle;
    private final GuiToggleElement gravityToggle;
    private final GuiToggleElement replaceableToggle;
    private final GuiToggleElement unbreakableToggle;
    private final GuiTrackpadElement flammability;
    private final GuiTrackpadElement fireSpreadSpeed;
    private final GuiToggleElement climbableToggle;
    private final GuiToggleElement plantsToggle;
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
    private final GuiTrackpadElement plantStages;
    private final GuiButtonElement plantSoupEffectButton;
    private final GuiTrackpadElement plantSoupDuration;
    private final GuiButtonElement mapColorButton;
    private final GuiButtonElement materialButton;
    private final GuiButtonElement stripBlockButton;
    private final GuiButtonElement offsetButton;
    private final GuiButtonElement pistonButton;
    private final GuiToggleElement emissiveToggle;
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
    private final GuiToggleElement entityOpenGuiToggle;
    private final GuiTrackpadElement entityStackSize;
    private final GuiTextElement entityOutSlots;
    private final GuiTextElement entityInSlots;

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

        this.cube = new GuiFacadeCubeElement(mc, this::selectPreviewFace, this::previewParts);
        this.cube.focusInitial(this.targetSide);

        this.previewBox = new GuiPanel(mc, 0xFF060607, 0xFF262A30);
        this.previewBox.add(this.cube);
        this.hitboxCube = new GuiFacadeCubeElement(mc, (side, part) -> {}, this::hitboxPreviewParts);
        this.hitboxCube.setBoxes(this::hitboxPreviewBoxes);
        this.hitboxCube.focusInitial(Direction.NORTH);
        this.hitboxPreviewBox = new GuiPanel(mc, 0xFF060607, 0xFF262A30);
        this.hitboxPreviewBox.add(this.hitboxCube);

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
        this.copyBlockButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.copy_block"),
            b -> this.copyWholeBlock());
        this.copyBlockButton.tooltip(IKey.lang("mappet.gui.facade.copy_block_tooltip"));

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
        this.transparentToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.transparent"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.transparent = b.isToggled();
                this.updateRenderControls();
            }
        });
        this.transparentToggle.tooltip(IKey.lang("mappet.gui.blocks.transparent_tooltip"));
        this.transparencyButton = new GuiButtonElement(mc, IKey.str(""), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.renderType, TRANSPARENCY_TYPES,
                value -> IKey.str(I18n.translate("mappet.gui.blocks.transparency." + value.toLowerCase(Locale.ROOT))),
                value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.renderType = value;
                        this.updateTransparencyButton();
                    }
                }));
        this.transparencyButton.tooltip(IKey.lang("mappet.gui.blocks.transparency_tooltip"));
        this.hideFluidToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.hide_fluid"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.hideFluidTexture = b.isToggled();
            }
        });
        this.hideFluidToggle.tooltip(IKey.lang("mappet.gui.blocks.hide_fluid_tooltip"));
        this.rotationButton = new GuiButtonElement(mc, IKey.str(""), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.rotationMode, ROTATION_MODES,
                value -> IKey.lang("mappet.gui.blocks.rotation_" + value), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.rotationMode = value;
                        b.label = this.rotationLabel();
                        this.invalidatePreviews();
                        this.updateHitboxControls();
                    }
                }));
        this.rotationButton.tooltip(IKey.lang("mappet.gui.blocks.rotation_tooltip"));
        this.tiltToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.tilt"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.canTilt = b.isToggled();
                this.invalidatePreviews();
                this.updateHitboxControls();
            }
        });
        this.tiltToggle.tooltip(IKey.lang("mappet.gui.blocks.tilt_tooltip"));
        this.tintButton = new GuiButtonElement(mc, IKey.str(""), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.tintType, TINT_TYPES,
                value -> IKey.str(I18n.translate("mappet.gui.blocks.tint."
                    + value.toLowerCase().replace(' ', '_'))), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.tintType = value;
                        b.label = this.tintLabel();
                        this.invalidatePreviews();
                    }
                }));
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
            this.openChoiceMenu(this.data == null ? null : this.data.tool, TOOL_OPTIONS,
                option -> IKey.str(option), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.tool = value;
                        b.label = this.toolLabel();
                    }
                }));
        this.toolTierButton = new GuiButtonElement(mc, IKey.str(""), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.toolTier, TIER_OPTIONS,
                option -> IKey.str(option), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.toolTier = value;
                        b.label = this.tierLabel();
                    }
                }));

        /* Bounding box controls */
        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.collidable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.collidable = b.isToggled();
                this.invalidatePreviews();
            }
        });
        this.collidableToggle.tooltip(IKey.lang("mappet.gui.facade.collidable_tooltip"));
        this.disableOffsetToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.disable_offset"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.disableOffset = b.isToggled();
                this.invalidatePreviews();
            }
        });
        this.disableOffsetToggle.tooltip(IKey.lang("mappet.gui.blocks.disable_offset_tooltip"));

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.customHitbox = b.isToggled();

                if (this.data.customHitbox && this.data.boxes.isEmpty())
                {
                    this.data.boxes.add(new BoundingBoxData());
                    this.rebuildBoxesList();
                }

                this.updateHitboxControls();
                this.invalidatePreviews();
            }
        });
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));

        this.hitboxFromModel = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.hitbox_from_model"),
            b -> this.calculateHitboxFromModel());
        this.hitboxFromModel.tooltip(IKey.lang("mappet.gui.blocks.hitbox_from_model_tooltip"));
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
        this.creativeTabButton = new GuiButtonElement(mc, this.creativeTabLabel(), b -> this.openCreativeTabSelector());
        this.creativeTabButton.tooltip(IKey.lang("mappet.gui.blocks.creative_tab_tooltip"));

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
        this.flammability = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.flammability = clampInt(v, 0, 100);
            }
        });
        this.flammability.limit(0, 100).integer();
        this.fireSpreadSpeed = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.fireSpreadSpeed = clampInt(v, 0, 100);
            }
        });
        this.fireSpreadSpeed.limit(0, 100).integer();
        this.climbableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.climbable"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.climbable = b.isToggled();
            }
        });
        this.climbableToggle.tooltip(IKey.lang("mappet.gui.blocks.climbable_tooltip"));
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
        this.plantStages = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.plantStages = clampInt(v, 1, 8);
            }
        });
        this.plantStages.limit(1, 8).integer();
        this.plantSoupEffectButton = new GuiButtonElement(mc, this.plantSoupEffectLabel(),
            b -> this.openPlantSoupEffectPicker());
        this.plantSoupDuration = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.plantSoupDuration = clampInt(v, 1, 100000);
            }
        });
        this.plantSoupDuration.limit(1, 100000).integer();
        this.mapColorButton = new GuiButtonElement(mc, this.mapColorLabel(), b -> this.openMapColorPicker());
        this.materialButton = new GuiButtonElement(mc, this.materialLabel(), b -> this.openMaterialPicker());
        this.materialButton.tooltip(IKey.lang("mappet.gui.blocks.material_tooltip"));
        this.stripBlockButton = new GuiButtonElement(mc, this.stripBlockLabel(), b -> this.openStripBlockPicker());
        this.stripBlockButton.tooltip(IKey.lang("mappet.gui.blocks.strip_block_tooltip"));
        this.emissiveToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.emissive"), b ->
        {
            if (this.data != null && !this.loading)
            {
                this.data.emissiveRendering = b.isToggled();
            }
        });
        this.emissiveToggle.tooltip(IKey.lang("mappet.gui.blocks.emissive_tooltip"));
        this.pistonButton = new GuiButtonElement(mc, this.pistonLabel(), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.pistonReaction, PISTON_REACTIONS,
                value -> IKey.lang("mappet.gui.blocks.piston." + value.toLowerCase(Locale.ROOT)), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.pistonReaction = value;
                        b.label = this.pistonLabel();
                    }
                }));
        this.pistonButton.tooltip(IKey.lang("mappet.gui.blocks.piston_tooltip"));
        this.offsetButton = new GuiButtonElement(mc, IKey.str(""), b ->
            this.openChoiceMenu(this.data == null ? null : this.data.randomOffset, OFFSET_TYPES,
                option -> IKey.str(option), value ->
                {
                    if (this.data != null && this.editable)
                    {
                        this.data.randomOffset = value;
                        b.label = this.offsetLabel();
                    }
                }));
        this.offsetButton.tooltip(IKey.lang("mappet.gui.blocks.offset_tooltip"));
        this.placeConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.placeCondition));
        this.placeConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_place_tooltip"));
        this.boneMealConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.boneMealCondition));
        this.boneMealConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_bonemeal_tooltip"));
        this.dropConditionButton = new GuiButtonElement(mc, IKey.str(""),
            b -> this.openConditionEditor(this.data == null ? null : this.data.dropCondition));
        this.dropConditionButton.tooltip(IKey.lang("mappet.gui.blocks.condition_drop_tooltip"));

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
        this.entityOpenGuiToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.blocks.entity.open_gui"), b ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityOpenGui = b.isToggled();
            }
        });
        this.entityOpenGuiToggle.tooltip(IKey.lang("mappet.gui.blocks.entity.open_gui_tooltip"));
        this.entityStackSize = new GuiTrackpadElement(mc, v ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityStackSize = clampInt(v, 1, 64);
            }
        });
        this.entityStackSize.limit(1, 64).integer();
        this.entityOutSlots = new GuiTextElement(mc, 256, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityOutSlots = text == null ? "" : text;
            }
        });
        this.entityOutSlots.tooltip(IKey.lang("mappet.gui.blocks.entity.out_slots_tooltip"));
        this.entityInSlots = new GuiTextElement(mc, 256, text ->
        {
            if (this.data != null && !this.loading && this.editable)
            {
                this.data.entityInSlots = text == null ? "" : text;
            }
        });
        this.entityInSlots.tooltip(IKey.lang("mappet.gui.blocks.entity.in_slots_tooltip"));

        /* Triggers */
        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc).onClose(this::updateTriggerLabels);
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

    private GuiElement columnBox(GuiElement... children)
    {
        return Elements.column(this.mc, 4, children);
    }

    private GuiElement twoColumns(GuiElement left, GuiElement right)
    {
        return Elements.row(this.mc, 12, left, right);
    }

    private GuiElement buttonRow(GuiElement... buttons)
    {
        GuiElement row = new GuiElement(this.mc);

        row.flex().h(20);
        this.layoutEqual(row, 6, buttons);
        row.add(buttons);

        return row;
    }

    private GuiLabel textLabel(String key)
    {
        return Elements.label(IKey.lang(key)).color(0xbfc5cc);
    }

    /** Stacked column with spacing between group panels. */
    private GuiElement columnStack(GuiElement... children)
    {
        return Elements.column(this.mc, 8, children);
    }

    /** MCreator-style bordered group box with a colored title bar. */
    private GuiElement groupBox(String titleKey, int header, GuiElement... children)
    {
        GuiPanel panel = new GuiPanel(this.mc, 0xD90B0E12, 0xFF2C333B);

        panel.flex().column(4).vertical().stretch().padding(8);

        if (titleKey != null && !titleKey.isEmpty())
        {
            GuiLabel title = Elements.label(IKey.lang(titleKey)).color(0xffffff).background(header);

            panel.add(title);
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

        this.previewBox.flex().h(170);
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
        this.copyBlockButton.flex().h(20);

        this.sourceTop.flex().h(20);
        this.sourceBottom.flex().h(20);
        this.layoutRowButtons(TOP_SIDES, this.sourceTop);
        this.layoutRowButtons(BOTTOM_SIDES, this.sourceBottom);

        this.modelButton.flex().h(20);
        this.formButton.flex().h(20);
        this.itemTextureButton.flex().h(20);
        this.particleTextureButton.flex().h(20);
        this.rotationButton.flex().h(20);
        this.tintButton.flex().h(20);
        this.transparencyButton.flex().h(20);
        this.addExtraInfoButton.flex().h(20);

        GuiElement textures = this.groupBox("mappet.gui.blocks.section_visual", header,
            this.textLabel("mappet.gui.blocks.model"),
            this.modelButton.marginTop(1),
            this.previewBox.marginTop(3),
            this.selectedFaceLabel.marginTop(2),
            this.faceRow.marginTop(1),
            this.materialRow.marginTop(2),
            this.materialButtonsRow.marginTop(2),
            this.copyBlockButton.marginTop(2),
            this.textLabel("mappet.gui.blocks.section_texture_side").marginTop(3),
            this.sourceTop.marginTop(1),
            this.sourceBottom.marginTop(1)
        );
        GuiElement base = this.groupBox("mappet.gui.blocks.section_base", header,
            this.textLabel("mappet.gui.blocks.form_label"),
            this.formButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.item_texture").marginTop(3),
            this.itemTextureButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.particle_texture").marginTop(3),
            this.particleTextureButton.marginTop(1)
        );
        GuiElement rotation = this.groupBox("mappet.gui.blocks.section_appearance", header,
            this.textLabel("mappet.gui.blocks.rotation_label"),
            this.rotationButton.marginTop(1),
            this.tiltToggle.marginTop(2),
            this.waterloggedToggle.marginTop(1)
        );
        GuiElement render = this.groupBox("mappet.gui.blocks.section_render", header,
            this.transparentToggle.marginTop(1),
            this.textLabel("mappet.gui.blocks.transparency_type_label").marginTop(2),
            this.transparencyButton.marginTop(1),
            this.bothSidesToggle.marginTop(2),
            this.hideFluidToggle.marginTop(1),
            this.textLabel("mappet.gui.blocks.tint_label").marginTop(2),
            this.tintButton.marginTop(1),
            this.itemTintToggle.marginTop(2)
        );
        GuiElement extra = this.groupBox("mappet.gui.blocks.section_extra_info", header,
            this.extraInfoList.marginTop(1),
            this.addExtraInfoButton.marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(textures), this.stackCell(rotation, render)));
        scroll.add(this.pairRow(this.boxCell(base), this.boxCell(extra)).marginTop(3));
    }

    private IKey tintLabel()
    {
        String value = this.data == null || this.data.tintType == null ? "No tint" : this.data.tintType;
        String key = value.toLowerCase().replace(' ', '_');
        return IKey.str(I18n.translate("mappet.gui.blocks.tint_button", I18n.translate("mappet.gui.blocks.tint." + key)));
    }

    private IKey creativeTabLabel()
    {
        String summary = this.data == null ? "" : CustomContentHelper.creativeTabsSummary(this.data.creativeTabs);

        return IKey.str(I18n.translate("mappet.gui.blocks.creative_tab_button",
            summary.isEmpty() ? I18n.translate("mappet.gui.blocks.creative_tab_none") : summary));
    }

    private void updateCreativeTabButton()
    {
        this.creativeTabButton.label = this.creativeTabLabel();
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
                this.updateCreativeTabButton();
            }
        });

        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.42F, 0.72F);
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

        CustomBlockForm previous = CustomBlockForm.byName(this.data.form);
        boolean changed = previous != form;

        this.data.form = form.id;
        this.doorHalf = 0;

        if (changed && form.isDoor() && !previous.isDoor())
        {
            this.data.copyLowerDoorFacesToUpper();
        }

        if (changed && form != CustomBlockForm.FULL)
        {
            /* MCreator base-shape defaults. Applied on every form change of a
               non-full base (auto-save can already have registered a freshly
               created block, so registration state cannot gate these). */
            this.data.rotationMode = "none";
            this.rotationButton.label = this.rotationLabel();

            if (form.isPane())
            {
                this.data.bothSides = false;
                this.bothSidesToggle.toggled(false);
            }

            if (form.isPlant())
            {
                this.data.transparent = true;
                this.data.renderType = "CUTOUT_MIPPED";
                this.data.lightOpacity = 0;
                this.data.collidable = false;
                this.data.gravity = false;
                this.data.boneMeal = true;
                this.data.randomTick = true;
                this.collidableToggle.toggled(false);
                this.gravityToggle.toggled(false);
                this.boneMealToggle.toggled(true);
                this.randomTickToggle.toggled(true);
            }
            else if (form.isLeaves())
            {
                this.data.transparent = false;
                this.data.renderType = "SOLID";
                this.data.lightOpacity = 1;
            }
            else if (form.isPane())
            {
                this.data.renderType = "CUTOUT_MIPPED";
                this.data.lightOpacity = 0;
            }
            else
            {
                this.data.lightOpacity = 0;

                if (form.isWall() || form.isFence() || form.isTrapdoor() || form.isDoor()
                    || form.isFenceGate() || form.isEndRod() || form.isPressurePlate()
                    || form.isButton())
                {
                    this.data.transparent = true;

                    if (this.data.renderType == null || this.data.renderType.isEmpty())
                    {
                        this.data.renderType = "SOLID";
                    }
                }
            }

            /* MCreator clears gravity for base shapes that are not panes or
               leaves (the gravity checkbox is disabled for them). */
            if (form != CustomBlockForm.FULL && form != CustomBlockForm.PANE && form != CustomBlockForm.LEAVES)
            {
                this.data.gravity = false;
                this.gravityToggle.toggled(false);
            }

            this.lightOpacity.setValue(this.data.lightOpacity);
            this.transparentToggle.toggled(this.data.transparent);
        }

        this.formButton.label = this.formLabel();
        this.updateFormControls();
        this.updateMaterialLabel();
        this.invalidatePreviews();
    }

    private void openChoiceMenu(String current, String[] options,
        Function<String, IKey> labeler, Consumer<String> callback)
    {
        this.openChoiceMenu(current, java.util.Arrays.asList(options), labeler, callback);
    }

    private void openChoiceMenu(String current, List<String> options,
        Function<String, IKey> labeler, Consumer<String> callback)
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();

        for (String option : options)
        {
            IKey label = labeler.apply(option);
            Runnable action = () -> callback.accept(option);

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

        this.hitboxPreviewBox.flex().h(170);
        this.hitboxCube.flex().relative(this.hitboxPreviewBox).xy(4, 4).w(1F, -8).h(1F, -8);

        this.hitboxFromModel.flex().h(20);
        this.addBoxButton.flex().h(20);

        GuiElement collision = this.columnBox(
            header("mappet.gui.blocks.section_hitbox", header, false),
            this.note("mappet.gui.blocks.hitbox_hint").marginTop(1),
            this.collidableToggle.marginTop(3),
            this.hitboxToggle.marginTop(1),
            this.disableOffsetToggle.marginTop(1)
        );

        scroll.add(header("mappet.gui.blocks.section_hitbox_preview", header, false));
        scroll.add(this.hitboxPreviewBox.marginTop(2));
        scroll.add(collision.marginTop(4));
        scroll.add(header("mappet.gui.blocks.boxes_label", header, true));
        scroll.add(this.boxesList.marginTop(1));
        scroll.add(this.addBoxButton.marginTop(2));
        scroll.add(this.hitboxFromModel.marginTop(2));
    }

    private void buildStatesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_STATES];

        this.addStateButton.flex().h(20);
        this.addExistingStateButton.flex().h(20);

        GuiElement setup = this.columnBox(
            header("mappet.gui.blocks.section_states", header, false),
            this.note("mappet.gui.blocks.states.purpose").marginTop(1),
            this.note("mappet.gui.blocks.states.warning").marginTop(2),
            this.note("mappet.gui.blocks.states.warning2").marginTop(2),
            this.addStateButton.marginTop(6),
            this.addExistingStateButton.marginTop(3),
            this.stateCombinations.marginTop(4)
        );
        GuiElement list = this.columnBox(
            header("mappet.gui.blocks.section_state_list", header, false),
            this.statesList.marginTop(2)
        );

        scroll.add(this.twoColumns(setup, list));
    }

    private void buildEntityTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_ENTITY];

        GuiElement main = this.columnBox(
            header("mappet.gui.blocks.section_entity", header, false),
            this.entityEnabledToggle.marginTop(2)
        );
        GuiElement inventory = this.columnBox(
            header("mappet.gui.blocks.section_entity_inventory", header, false),
            this.entityInventoryToggle.marginTop(1),
            Elements.label(IKey.lang("mappet.gui.blocks.entity.slots")).marginTop(3),
            this.entitySlots,
            Elements.label(IKey.lang("mappet.gui.blocks.entity.stack_size")).marginTop(3),
            this.entityStackSize,
            this.entityComparatorToggle.marginTop(3),
            this.entityDropToggle.marginTop(1),
            this.entityOpenGuiToggle.marginTop(1),
            Elements.label(IKey.lang("mappet.gui.blocks.entity.out_slots")).marginTop(3),
            this.entityOutSlots,
            Elements.label(IKey.lang("mappet.gui.blocks.entity.in_slots")).marginTop(3),
            this.entityInSlots
        );

        this.entityStackSize.flex().h(20);
        this.entityOutSlots.flex().h(20);
        this.entityInSlots.flex().h(20);

        scroll.add(this.twoColumns(main, inventory));
        scroll.add(this.note("mappet.gui.blocks.entity.hint").marginTop(4));
        scroll.add(this.note("mappet.gui.blocks.entity.note").marginTop(2));
    }

    private void buildPropertiesTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_PROPERTIES];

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
        this.materialButton.flex().h(20);
        this.stripBlockButton.flex().h(20);
        this.creativeTabButton.flex().h(20);
        this.dropConditionButton.flex().h(20);

        GuiElement general = this.groupBox("mappet.gui.blocks.section_general_properties", header,
            this.textLabel("mappet.gui.blocks.name_in_game"),
            this.name.marginTop(1),
            this.textLabel("mappet.gui.blocks.creative_tab_label").marginTop(3),
            this.creativeTabButton.marginTop(1),
            Elements.row(this.mc, 6, hardnessCol, resistanceCol).marginTop(3),
            Elements.row(this.mc, 6, slipperinessCol, speedCol).marginTop(3),
            Elements.row(this.mc, 6, jumpCol, luminanceCol).marginTop(3),
            opacityCol.marginTop(3),
            this.textLabel("mappet.gui.blocks.material_label").marginTop(3),
            this.materialButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.strip_block_label").marginTop(3),
            this.stripBlockButton.marginTop(1),
            this.gravityToggle.marginTop(3),
            this.replaceableToggle.marginTop(1),
            this.unbreakableToggle.marginTop(1),
            this.emissiveToggle.marginTop(1),
            this.climbableToggle.marginTop(1),
            this.plantsToggle.marginTop(1)
        );

        GuiElement drops = this.groupBox("mappet.gui.blocks.section_item_properties", header,
            this.textLabel("mappet.gui.blocks.drop_item"),
            dropRow.marginTop(1),
            this.textLabel("mappet.gui.blocks.drop_count").marginTop(2),
            this.dropCount.marginTop(1),
            this.textLabel("mappet.gui.blocks.creative_pick_item").marginTop(3),
            pickRow.marginTop(1),
            this.requiresToolToggle.marginTop(3),
            this.textLabel("mappet.gui.blocks.harvest_tool").marginTop(2),
            this.toolButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.vanilla_tool_tier").marginTop(3),
            this.toolTierButton.marginTop(1),
            this.dropsSelfToggle.marginTop(3),
            this.textLabel("mappet.gui.blocks.condition_drop_label").marginTop(3),
            this.dropConditionButton.marginTop(1)
        );

        GuiElement actionSounds = this.columnBox();

        for (GuiButtonElement button : this.actionSoundButtons)
        {
            button.flex().h(20);
            actionSounds.add(button.marginTop(2));
        }

        GuiElement sounds = this.groupBox("mappet.gui.blocks.section_sound_properties", header,
            this.textLabel("mappet.gui.blocks.sound"),
            soundRow.marginTop(1),
            this.textLabel("mappet.gui.blocks.section_action_sounds").marginTop(3),
            actionSounds.marginTop(1)
        );

        scroll.add(this.pairRow(this.boxCell(general), this.stackCell(drops, sounds)));

        this.plantStages.flex().h(20);
        this.plantSoupEffectButton.flex().h(20);
        this.plantSoupDuration.flex().h(20);

        GuiElement plant = this.groupBox("mappet.gui.blocks.section_plant", header,
            Elements.row(this.mc, 6,
                this.column("mappet.gui.blocks.plant_stages_label", this.plantStages),
                this.column("mappet.gui.blocks.plant_soup_duration_label", this.plantSoupDuration)).marginTop(1),
            this.textLabel("mappet.gui.blocks.plant_soup_effect_label").marginTop(3),
            this.plantSoupEffectButton.marginTop(1),
            this.note("mappet.gui.blocks.plant_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(plant), this.boxCell(this.columnBox())).marginTop(3));
    }

    private void buildAdvancedTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_ADVANCED];

        this.placeConditionButton.flex().h(20);
        this.boneMealConditionButton.flex().h(20);
        this.mapColorButton.flex().h(20);
        this.offsetButton.flex().h(20);
        this.pistonButton.flex().h(20);

        GuiElement tickCol = this.column("mappet.gui.blocks.tick_rate_label", this.tickRate);
        GuiElement flammabilityCol = this.column("mappet.gui.blocks.flammability_label", this.flammability);
        GuiElement spreadCol = this.column("mappet.gui.blocks.fire_spread_label", this.fireSpreadSpeed);

        GuiElement advanced = this.groupBox("mappet.gui.blocks.section_advanced_block", header,
            tickCol.marginTop(1),
            this.randomTickToggle.marginTop(3),
            this.textLabel("mappet.gui.blocks.map_color_label").marginTop(3),
            this.mapColorButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.offset_label").marginTop(3),
            this.offsetButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.piston_reaction_label").marginTop(3),
            this.pistonButton.marginTop(1),
            Elements.row(this.mc, 6, flammabilityCol, spreadCol).marginTop(3),
            this.textLabel("mappet.gui.blocks.condition_place_label").marginTop(3),
            this.placeConditionButton.marginTop(1)
        );

        GuiElement redstone = this.groupBox("mappet.gui.blocks.section_redstone", header,
            this.emitsRedstoneToggle.marginTop(1),
            this.textLabel("mappet.gui.blocks.redstone_power").marginTop(3),
            this.redstonePower.marginTop(1),
            this.note("mappet.gui.blocks.redstone_hint").marginTop(2)
        );

        GuiElement boneMeal = this.groupBox("mappet.gui.blocks.section_bone_meal", header,
            this.boneMealToggle.marginTop(1),
            this.textLabel("mappet.gui.blocks.condition_bonemeal_label").marginTop(3),
            this.boneMealConditionButton.marginTop(1),
            this.note("mappet.gui.blocks.bone_meal_tooltip").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(advanced), this.stackCell(redstone, boneMeal)));
    }

    private IKey pistonLabel()
    {
        String value = this.data == null ? "NORMAL"
            : CustomBlockData.normalizePistonReaction(this.data.pistonReaction);

        return IKey.str(I18n.translate("mappet.gui.blocks.piston_button",
            I18n.translate("mappet.gui.blocks.piston." + value.toLowerCase(Locale.ROOT))));
    }

    private IKey materialLabel()
    {
        String value = this.data == null ? "ROCK" : CustomBlockData.normalizeMaterial(this.data.material);

        return IKey.str(I18n.translate("mappet.gui.blocks.material_button", value));
    }

    private IKey plantSoupEffectLabel()
    {
        String value = this.data == null || this.data.plantSoupEffect == null ? "" : this.data.plantSoupEffect;

        return IKey.str(I18n.translate("mappet.gui.blocks.plant_soup_effect_button",
            value.isEmpty() ? I18n.translate("mappet.gui.blocks.plant_soup_effect_none") : value));
    }

    private void openPlantSoupEffectPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (net.minecraft.entity.effect.StatusEffect effect : Registries.STATUS_EFFECT)
        {
            Identifier id = Registries.STATUS_EFFECT.getId(effect);

            if (id != null)
            {
                ids.add(id.toString());
            }
        }

        java.util.Collections.sort(ids);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.plant_soup_effect_picker"), true, ids, value ->
        {
            if (this.data != null)
            {
                this.data.plantSoupEffect = value == null ? "" : value;
                this.plantSoupEffectButton.label = this.plantSoupEffectLabel();
            }
        });

        overlay.set(this.data.plantSoupEffect == null ? "" : this.data.plantSoupEffect);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private IKey stripBlockLabel()
    {
        String value = this.data == null || this.data.stripBlock == null ? "" : this.data.stripBlock;

        return IKey.format("mappet.gui.blocks.strip_block_button",
            value.isEmpty() ? I18n.translate("mappet.gui.blocks.strip_block_none") : value);
    }

    private void openStripBlockPicker()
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

        java.util.Collections.sort(ids);

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.strip_block_picker"), true, ids, value ->
        {
            if (this.data != null)
            {
                this.data.stripBlock = value == null ? "" : value;
                this.stripBlockButton.label = this.stripBlockLabel();
            }
        });

        overlay.set(this.data.stripBlock == null ? "" : this.data.stripBlock);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void openMaterialPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.material_picker"), false,
            java.util.Arrays.asList(CustomBlockData.MATERIALS), value ->
        {
            if (this.data != null)
            {
                this.data.material = CustomBlockData.normalizeMaterial(value);
                this.materialButton.label = this.materialLabel();
            }
        });

        overlay.set(CustomBlockData.normalizeMaterial(this.data.material));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private IKey offsetLabel()
    {
        String value = this.data == null || this.data.randomOffset == null ? "NONE" : this.data.randomOffset;

        return IKey.str(I18n.translate("mappet.gui.blocks.offset_button", value));
    }

    private IKey mapColorLabel()
    {
        String color = this.data == null || this.data.mapColor == null ? "default" : this.data.mapColor;

        return IKey.str(I18n.translate("mappet.gui.blocks.map_color_label_value",
            I18n.translate("mappet.gui.blocks.map_color." + color.toLowerCase(Locale.ROOT))));
    }

    private void openMapColorPicker()
    {
        if (this.data == null || !this.editable)
        {
            return;
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.map_color_picker"), false, java.util.Arrays.asList(MAP_COLORS), value ->
        {
            if (this.data != null)
            {
                this.data.mapColor = value;
                this.mapColorButton.label = this.mapColorLabel();
            }
        });

        String current = this.data.mapColor == null ? "default" : this.data.mapColor.toLowerCase(Locale.ROOT);
        overlay.set(java.util.Arrays.asList(MAP_COLORS).contains(current) ? current : "default");
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void buildTriggersTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_TRIGGERS];
        final int columns = 4;

        this.updateTriggerLabels();
        scroll.add(this.note("mappet.gui.blocks.triggers_hint"));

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

            double clamped = Math.max(-1D, Math.min(2D, v));

            switch (field)
            {
                case 0: box.minX = clamped; break;
                case 1: box.minY = clamped; break;
                case 2: box.minZ = clamped; break;
                case 3: box.maxX = clamped; break;
                case 4: box.maxY = clamped; break;
                case 5: box.maxZ = clamped; break;
            }

            this.invalidatePreviews();
        });

        pad.limit(-1, 2);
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

                boolean fullShape = this.data != null
                    && CustomBlockForm.byName(this.data.form) == CustomBlockForm.FULL;

                row.flex().h(20);
                pads.flex().relative(row).xy(0, 0).w(1F, -44).h(20);

                for (int f = 0; f < 6; f++)
                {
                    GuiTrackpadElement pad = this.boxPad(box, f);

                    pad.tooltip(IKey.lang(BOX_TIPS[f]));
                    pad.flex().relative(pads).x(f / 6F).y(0).w(1F / 6F, f == 5 ? 0 : -2).h(20);
                    pad.setEnabled(this.editable && fullShape);
                    pads.add(pad);
                }

                GuiButtonElement subtract = new GuiButtonElement(this.mc,
                    IKey.str(box.subtract ? "-" : "+"), b ->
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
                subtract.setEnabled(this.editable && fullShape);

                remove.tooltip(IKey.lang("mappet.gui.blocks.box_remove"));
                remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
                remove.setEnabled(this.editable && fullShape);
                row.add(pads, subtract, remove);
                this.boxesList.add(row);
            }
        }

        this.resize();
        this.invalidatePreviews();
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

        this.refreshPairs();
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
        GuiLabel summaryLabel = Elements.label(IKey.str(this.mc.textRenderer.trimToWidth(summaryText, 330)))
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
        defaultLabel.flex().relative(card).xy(6, 31).w(84, 9);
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
            toggle.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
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

            pad.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
            card.add(pad);
        }
        else
        {
            GuiButtonElement button = new GuiButtonElement(this.mc,
                IKey.str(I18n.translate("mappet.gui.blocks.states.default_value", state.defaultValue)), b ->
                this.openChoiceMenu(state.defaultValue, state.getEnumValues(),
                    value -> IKey.str(I18n.translate("mappet.gui.blocks.states.default_value", value)), value ->
                    {
                        state.defaultValue = value;
                        b.label = IKey.str(I18n.translate("mappet.gui.blocks.states.default_value", value));
                    }));

            button.flex().relative(card).x(92).y(24).w(1F, -98).h(20);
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
        this.entityStackSize.setEnabled(inventory);
        this.entityComparatorToggle.setEnabled(inventory);
        this.entityDropToggle.setEnabled(inventory);
        this.entityOpenGuiToggle.setEnabled(inventory);
        this.entityOutSlots.setEnabled(inventory);
        this.entityInSlots.setEnabled(inventory);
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
            this.resetSaveTracking();
            return;
        }

        this.loading = true;
        this.initialized = false;
        this.selectionPinned = false;
        this.targetSide = Direction.NORTH;
        this.sourceFace = Direction.NORTH;
        this.doorHalf = 0;
        this.selectedSound = data.sound == null || data.sound.isEmpty() ? null : Identifier.tryParse(data.sound);

        this.name.setText(data.name == null ? "" : data.name);
        this.creativeTabButton.label = this.creativeTabLabel();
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
        this.gravityToggle.toggled(data.gravity);
        this.replaceableToggle.toggled(data.replaceable);
        this.unbreakableToggle.toggled(data.unbreakable);
        this.flammability.setValue(data.flammability);
        this.fireSpreadSpeed.setValue(data.fireSpreadSpeed);
        this.climbableToggle.toggled(data.climbable);
        this.plantsToggle.toggled(data.plantsCanStay);
        this.emitsRedstoneToggle.toggled(data.emitsRedstone);
        this.tickRate.setValue(data.tickRate);
        this.randomTickToggle.toggled(data.randomTick);
        this.boneMealToggle.toggled(data.boneMeal);
        this.plantStages.setValue(data.plantStages);
        this.plantSoupEffectButton.label = this.plantSoupEffectLabel();
        this.plantSoupDuration.setValue(data.plantSoupDuration);
        this.mapColorButton.label = this.mapColorLabel();
        this.materialButton.label = this.materialLabel();
        this.stripBlockButton.label = this.stripBlockLabel();
        this.offsetButton.label = this.offsetLabel();
        this.pistonButton.label = this.pistonLabel();
        this.emissiveToggle.toggled(data.emissiveRendering);
        this.hitboxToggle.toggled(data.customHitbox);
        this.collidableToggle.toggled(data.collidable);
        this.disableOffsetToggle.toggled(data.disableOffset);

        this.entityEnabledToggle.toggled(data.blockEntity);
        this.entityInventoryToggle.toggled(data.entityInventory);
        this.entityComparatorToggle.toggled(data.entityComparator);
        this.entityDropToggle.toggled(data.entityDropInventory);
        this.entityOpenGuiToggle.toggled(data.entityOpenGui);
        this.entitySlots.setValue(data.entitySlots);
        this.entityStackSize.setValue(data.entityStackSize);
        this.entityOutSlots.setText(data.entityOutSlots == null ? "" : data.entityOutSlots);
        this.entityInSlots.setText(data.entityInSlots == null ? "" : data.entityInSlots);

        for (int i = 0; i < this.triggerElements.length; i++)
        {
            this.triggerElements[i].set(this.triggerFor(i));
        }

        this.updateTriggerLabels();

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
        this.transparentToggle.toggled(data.transparent);
        this.hideFluidToggle.toggled(data.hideFluidTexture);
        this.updateConditionButtons();

        this.cube.setSelected(this.targetSide);
        this.invalidatePreviews();
        this.loadTargetFace();

        this.loading = false;

        this.updateFormControls();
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

        this.resetSaveTracking();
    }

    public void setSaveCallback(Runnable saveCallback)
    {
        this.saveCallback = saveCallback;
    }

    private void resetSaveTracking()
    {
        NbtCompound tag = this.data == null ? null : this.data.serializeNBT();

        this.observedTag = tag;
        this.lastSavedTag = tag;
        this.lastChangeAt = 0L;
        this.lastCheckAt = 0L;
    }

    /** Persists edits shortly after the user stops changing a field. */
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

        if (this.lastSavedTag != null && !current.equals(this.lastSavedTag)
            && now - this.lastChangeAt >= 400L)
        {
            this.lastSavedTag = current;
            this.saveCallback.run();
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

                summary = this.mc.textRenderer.trimToWidth(summary, 190);
            }

            element.open.label = IKey.str(I18n.translate("mappet.gui.blocks.trigger_call", summary));
        }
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
            case 4: return this.data.soundFall;
            case 5: return this.data.soundOpen;
            default: return this.data.soundClose;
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
            case 4: this.data.soundFall = value; break;
            case 5: this.data.soundOpen = value; break;
            default: this.data.soundClose = value; break;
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

    private void updateTransparencyButton()
    {
        String key = this.data == null ? "CUTOUT" : MappetClient.customBlockRenderLayerKey(this.data);

        this.transparencyButton.label = IKey.format("mappet.gui.blocks.transparency_button",
            I18n.translate("mappet.gui.blocks.transparency." + key.toLowerCase(Locale.ROOT)));
    }

    private void updateRenderControls()
    {
        boolean enabled = this.editable && this.data != null;
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);
        boolean leaves = form == CustomBlockForm.LEAVES;

        /* MCreator Leaves always render as cutout_mipped and lock the
           transparency controls; the fluid overlay toggle stays available. */
        this.transparentToggle.setEnabled(enabled && !leaves);
        this.transparencyButton.setEnabled(enabled && !leaves);
        this.hideFluidToggle.setEnabled(enabled);
        this.updateTransparencyButton();
    }

    private void updateFormControls()
    {
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);
        boolean full = form == CustomBlockForm.FULL;
        boolean enabled = this.data != null && this.editable;

        this.rotationButton.setEnabled(enabled && full);
        this.tiltToggle.setEnabled(enabled && full);
        this.gravityToggle.setEnabled(enabled
            && (full || form == CustomBlockForm.LEAVES || form == CustomBlockForm.PANE));
        this.waterloggedToggle.setEnabled(enabled && full);
        this.collidableToggle.setEnabled(enabled);
        this.hitboxToggle.setEnabled(enabled && full);
        this.bothSidesToggle.setEnabled(enabled && form != CustomBlockForm.PANE);

        if (this.data != null)
        {
            this.waterloggedToggle.toggled(full ? this.data.waterlogged : form.isWaterloggable());
            this.collidableToggle.toggled(this.data.collidable);
            this.hitboxToggle.toggled(full && this.data.customHitbox);
        }

        this.updateRenderControls();
        this.updateHitboxControls();
        this.rebuildBoxesList();
    }

    private void updateHitboxControls()
    {
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);
        boolean full = form == CustomBlockForm.FULL;
        boolean enabled = this.editable && this.data != null && full && this.data.customHitbox;

        boolean hasModel = this.data != null && this.data.model != null && !this.data.model.trim().isEmpty();

        this.hitboxFromModel.setEnabled(this.editable && this.data != null && full && hasModel);
        this.addBoxButton.setEnabled(this.editable && this.data != null && full);
        this.disableOffsetToggle.setEnabled(enabled);

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }
    }

    private void invalidatePreviews()
    {
        if (this.cube != null)
        {
            this.cube.invalidate();
        }

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }

        if (this.materialPreview != null)
        {
            this.materialPreview.invalidate();
        }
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

    private static int clampInt(double value, int min, int max)
    {
        return Math.max(min, Math.min(max, (int) Math.round(value)));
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
        if (this.isDoorForm())
        {
            String half = I18n.translate(this.usesUpperDoorHalf()
                ? "mappet.gui.blocks.door_half_upper" : "mappet.gui.blocks.door_half_lower");

            this.selectedFaceLabel.label = IKey.format("mappet.gui.blocks.face_selected_door",
                this.faceName(this.targetSide), half);
        }
        else
        {
            this.selectedFaceLabel.label = IKey.format("mappet.gui.blocks.face_selected", this.faceName(this.targetSide));
        }
    }

    private boolean isDoorForm()
    {
        return this.data != null && CustomBlockForm.byName(this.data.form).isDoor();
    }

    private boolean usesUpperDoorHalf()
    {
        return this.isDoorForm() && this.doorHalf == 1;
    }

    /** Switches the edited half when clicking the lower/upper part of a door in the preview. */
    private void selectPreviewFace(Direction side, int part)
    {
        if (this.isDoorForm())
        {
            int half = part == 1 ? 1 : 0;

            if (this.doorHalf != half)
            {
                this.doorHalf = half;
                this.invalidatePreviews();
            }
        }

        this.selectTargetFace(side);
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
                this.applyModelTexture(this.data.model);
                this.updateModelButton();
                this.updateHitboxControls();
                this.invalidatePreviews();
            }
        });

        overlay.set(this.data.model == null ? "" : this.data.model);
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.7F);
    }

    /**
     * Uses the texture that comes with a custom JSON model (Blockbench's
     * textures block or PNG next to the model) for all block faces, and
     * enables the cutout layer when that PNG has transparent pixels.
     */
    private void applyModelTexture(String model)
    {
        if (this.data == null || model == null || model.isEmpty())
        {
            return;
        }

        Identifier texture = CustomBlockTextures.getModelTexture(model);

        if (texture == null)
        {
            return;
        }

        boolean changed = false;
        String id = texture.toString();

        for (Direction side : Direction.values())
        {
            if (!id.equals(this.data.getTexture(side)) || !this.data.getBlockMaterial(side).isEmpty())
            {
                this.data.setTexture(side, id);
                this.data.setBlockMaterial(side, "");
                changed = true;
            }
        }

        this.ensureCutoutForTexture(texture);

        if (changed)
        {
            this.selectionPinned = false;
            this.initialized = false;
            this.loadTargetFace();
        }
    }

    private void ensureCutoutForTexture(Identifier texture)
    {
        if (this.data == null || texture == null)
        {
            return;
        }

        if (CustomBlockForm.byName(this.data.form) == CustomBlockForm.LEAVES)
        {
            return;
        }

        if ("SOLID".equalsIgnoreCase(this.data.renderType) && CustomBlockTextures.hasAlpha(texture))
        {
            this.data.renderType = "CUTOUT";
            this.updateTransparencyButton();
            this.updateRenderControls();
        }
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
        boolean upper = this.usesUpperDoorHalf();
        this.data.setTexture(this.targetSide, "", upper);
        this.data.setBlockMaterial(this.targetSide, "", upper);
        this.data.setSourceFace(this.targetSide, this.targetSide, upper);
        this.refreshMaterial();
        this.invalidatePreviews();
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
        this.ensureCutoutForTexture(this.selectedTexture);
        this.invalidatePreviews();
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

        this.ensureCutoutForTexture(this.selectedTexture);
        this.invalidatePreviews();
    }

    /** Copies the selected block's own top/bottom/side textures onto all six faces at once. */
    private void copyWholeBlock()
    {
        if (this.data == null || !this.editable || this.selectedTexture != null || this.selectedState == null
            || this.selectedState.isAir() || this.selectedBlockId == null || this.selectedBlockId.isEmpty())
        {
            return;
        }

        for (Direction side : Direction.values())
        {
            this.writeFace(side, null, this.selectedState, this.selectedBlockId, side);
        }

        this.invalidatePreviews();
    }

    private void writeFace(Direction side, Identifier texture, BlockState state, String blockId, Direction source)
    {
        this.writeFace(side, texture, state, blockId, source, this.usesUpperDoorHalf());
    }

    private void writeFace(Direction side, Identifier texture, BlockState state, String blockId, Direction source,
        boolean upper)
    {
        if (this.data == null)
        {
            return;
        }

        if (texture != null)
        {
            this.data.setTexture(side, texture.toString(), upper);
            this.data.setBlockMaterial(side, "", upper);
        }
        else if (state != null && !state.isAir())
        {
            this.data.setTexture(side, "", upper);
            this.data.setBlockMaterial(side, blockId, upper);
        }
        else
        {
            this.data.setTexture(side, "", upper);
            this.data.setBlockMaterial(side, "", upper);
        }

        this.data.setSourceFace(side, source, upper);
    }

    private Identifier getFaceTexture(Direction side)
    {
        return this.getFaceTexture(side, this.usesUpperDoorHalf());
    }

    private Identifier getFaceTexture(Direction side, boolean upper)
    {
        String value = this.data == null ? "" : this.data.getTexture(side, upper);

        return value == null || value.isEmpty() ? null : Identifier.tryParse(value);
    }

    private BlockState getFaceBlockState(Direction side)
    {
        return this.getFaceBlockState(side, this.usesUpperDoorHalf());
    }

    private BlockState getFaceBlockState(Direction side, boolean upper)
    {
        String value = this.data == null ? "" : this.data.getBlockMaterial(side, upper);

        return resolveBlockState(value);
    }

    private Direction getFaceSource(Direction side)
    {
        return this.getFaceSource(side, this.usesUpperDoorHalf());
    }

    private Direction getFaceSource(Direction side, boolean upper)
    {
        return this.data == null ? side : this.data.getSourceFace(side, upper);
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

    /** Registry id of the client-side synced definition, resolved by file id. */
    private String effectiveRegistryId()
    {
        if (this.data == null || Mappet.customBlocks == null)
        {
            return "";
        }

        String id = this.data.registryId == null ? "" : this.data.registryId;

        if (this.data.getId() != null)
        {
            CustomBlockData synced = Mappet.customBlocks.getDefinition(this.data.getId());

            if (synced != null && synced.registryId != null && !synced.registryId.isEmpty())
            {
                id = synced.registryId;
            }
        }

        return id;
    }

    private BlockCustom registeredBlock()
    {
        String registryId = this.effectiveRegistryId();

        return registryId.isEmpty() || Mappet.customBlocks == null ? null
            : Mappet.customBlocks.getBlockInstance(registryId);
    }

    private BlockState previewTemplateState()
    {
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);
        boolean customModel = this.data != null && this.data.model != null && !this.data.model.isEmpty();
        BlockCustom block = this.registeredBlock();

        if (block != null && (customModel || form.isEndRod()))
        {
            return block.getDefaultState();
        }

        if (form.isEndRod())
        {
            return Blocks.END_ROD.getDefaultState();
        }

        try
        {
            BlockState state = BlockFacade.template(BlockFacade.buildState(this.previewFacadeForm(),
                Direction.NORTH, BlockHalf.BOTTOM));

            /* Preview connecting shapes with all four arms attached, so posts,
               arms and their selected-face outlines are visible and connected. */
            if (form.isFence() || form.isPane())
            {
                return state.with(Properties.NORTH, true).with(Properties.EAST, true)
                    .with(Properties.SOUTH, true).with(Properties.WEST, true);
            }

            if (form.isWall())
            {
                return state.with(Properties.UP, true)
                    .with(Properties.NORTH_WALL_SHAPE, WallShape.LOW)
                    .with(Properties.EAST_WALL_SHAPE, WallShape.LOW)
                    .with(Properties.SOUTH_WALL_SHAPE, WallShape.LOW)
                    .with(Properties.WEST_WALL_SHAPE, WallShape.LOW);
            }

            return state;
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
            case STAIRS -> FacadeForm.STAIRS;
            case FENCE -> FacadeForm.FENCE;
            case WALL -> FacadeForm.WALL;
            case DOOR -> FacadeForm.DOOR;
            case TRAPDOOR -> FacadeForm.TRAPDOOR;
            case PANE -> FacadeForm.BARS;
            case FENCE_GATE -> FacadeForm.FENCE_GATE;
            case PRESSURE_PLATE -> FacadeForm.PRESSURE_PLATE;
            case BUTTON -> FacadeForm.BUTTON;
            default -> FacadeForm.FULL;
        };
    }

    private List<GuiFacadeCubeElement.PreviewPart> hitboxPreviewParts()
    {
        List<GuiFacadeCubeElement.PreviewPart> parts = this.previewParts();
        List<GuiFacadeCubeElement.PreviewPart> result = new ArrayList<GuiFacadeCubeElement.PreviewPart>(parts.size());

        for (GuiFacadeCubeElement.PreviewPart part : parts)
        {
            result.add(new GuiFacadeCubeElement.PreviewPart(part.templateState(), part.yOffset(), part.faces(),
                part.fallbackDominant(), false, part.tintType()));
        }

        return result;
    }

    private List<GuiFacadeCubeElement.PreviewBox> hitboxPreviewBoxes()
    {
        List<GuiFacadeCubeElement.PreviewBox> boxes = new ArrayList<GuiFacadeCubeElement.PreviewBox>();

        if (this.data == null)
        {
            return boxes;
        }

        CustomBlockForm form = CustomBlockForm.byName(this.data.form);
        int color = this.data.collidable ? 0x66FF99 : 0xFF6B6B;

        if (form == CustomBlockForm.FULL)
        {
            VoxelShape shape;

            if (this.data.customHitbox)
            {
                BlockCustom block = this.registeredBlock();
                BlockState state = block == null ? null : block.getDefaultState();

                shape = CustomContentHelper.hitboxShape(this.data, state);
            }
            else
            {
                shape = VoxelShapes.fullCube();
            }

            if (!shape.isEmpty())
            {
                for (net.minecraft.util.math.Box box : shape.getBoundingBoxes())
                {
                    boxes.add(new GuiFacadeCubeElement.PreviewBox((float) box.minX, (float) box.minY,
                        (float) box.minZ, (float) box.maxX, (float) box.maxY, (float) box.maxZ, color));
                }
            }

            return boxes;
        }

        try
        {
            BlockState state = this.previewTemplateState();
            VoxelShape shape = state.getCollisionShape(this.mc.world, BlockPos.ORIGIN);

            for (net.minecraft.util.math.Box box : shape.getBoundingBoxes())
            {
                boxes.add(new GuiFacadeCubeElement.PreviewBox((float) box.minX, (float) box.minY, (float) box.minZ,
                    (float) box.maxX, (float) box.maxY, (float) box.maxZ, this.data.collidable ? 0x66D9FF : 0xFF6B6B));
            }
        }
        catch (Exception ignored)
        {
        }

        return boxes;
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        CustomBlockForm form = this.data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(this.data.form);
        String tintType = this.data == null || this.data.tintType == null || "No tint".equals(this.data.tintType)
            ? null : this.data.tintType;
        BlockState state = this.previewTemplateState();

        /* Doors are two blocks tall: stack both halves and let clicks switch
           which half's faces are being edited. */
        if (form.isDoor() && state.contains(DoorBlock.HALF))
        {
            boolean upperEdited = this.usesUpperDoorHalf();
            BlockState lower = state.with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            BlockState upper = state.with(DoorBlock.HALF, DoubleBlockHalf.UPPER);

            return List.of(
                new GuiFacadeCubeElement.PreviewPart(lower, -0.5F, side -> this.getPreviewFaceData(side, false),
                    false, !upperEdited, tintType),
                new GuiFacadeCubeElement.PreviewPart(upper, 0.5F, side -> this.getPreviewFaceData(side, true),
                    false, upperEdited, tintType)
            );
        }

        return List.of(new GuiFacadeCubeElement.PreviewPart(state, 0F,
            side -> this.getPreviewFaceData(side, false), false, true, tintType));
    }

    private TileFacade.FaceRenderData getPreviewFaceData(Direction side, boolean upper)
    {
        Identifier texture = this.getFaceTexture(side, upper);
        Direction source = this.getFaceSource(side, upper);

        if (texture != null)
        {
            return new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), texture, source);
        }

        BlockState state = this.getFaceBlockState(side, upper);

        if (state != null && !state.isAir())
        {
            return new TileFacade.FaceRenderData(state, null, source);
        }

        /* Cleared faces and minecraft:air stay transparent in the preview. */
        return new TileFacade.FaceRenderData(Blocks.AIR.getDefaultState(), null, side);
    }

    private void loadTargetFace()
    {
        boolean upper = this.usesUpperDoorHalf();
        String texture = this.data == null ? "" : this.data.getTexture(this.targetSide, upper);
        String block = this.data == null ? "" : this.data.getBlockMaterial(this.targetSide, upper);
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

        if (this.copyBlockButton != null)
        {
            this.copyBlockButton.setEnabled(this.editable && this.selectedTexture == null
                && this.selectedState != null && !this.selectedState.isAir()
                && this.selectedBlockId != null && !this.selectedBlockId.isEmpty());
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

        long reloadVersion = MappetClient.getResourceReloadVersion();
        Object previewModels = null;

        try
        {
            previewModels = ((BlockModelsAccessor) this.mc.getBlockRenderManager().getModels()).mappet$getModels();
        }
        catch (Exception ignored)
        {
        }

        if (reloadVersion != this.lastReloadVersion
            || (previewModels != null && previewModels != this.lastPreviewModels))
        {
            this.lastReloadVersion = reloadVersion;

            if (previewModels != null)
            {
                this.lastPreviewModels = previewModels;
            }

            this.invalidatePreviews();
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

    /** Event card in the block triggers tab, with variable chips and trigger button. */
    private class GuiEventCard extends GuiElement
    {
        private final int index;

        GuiEventCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiCustomBlockEditor.this.triggerElements[index];

            this.tooltip(IKey.lang(TRIGGER_TIP_KEYS[index]));
            trigger.flex().relative(this).x(8).y(1F, -25).w(1F, -16).h(20);
            this.add(trigger);
        }

        private int chipColor(String chip)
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
                case "state_*":
                    return 0xFF475E36;
                case "player":
                    return 0xFF7A5128;
                case "hand":
                case "face":
                    return 0xFF2B5F7A;
                default:
                    return 0xFF444C56;
            }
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

                int color = this.chipColor(chip);

                GuiDraw.drawRect(cx, cy, cx + cw, cy + 10, 0xFF11161C);
                GuiDraw.drawRect(cx + 1, cy + 1, cx + cw - 1, cy + 9, color);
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

            this.drawChips(context, x + 8, y + 5 + titleHeight + 3, w - 16, y + h - 27);
            super.draw(context);
        }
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
