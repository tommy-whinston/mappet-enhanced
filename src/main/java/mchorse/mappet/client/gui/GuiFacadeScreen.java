package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.BoundingBoxData;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.gui.elements.GuiFacadeCubeElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.client.gui.elements.GuiFacadeUi;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.MappetTexturePicker;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiStringOverlayPanel;
import mchorse.mappet.client.renders.block.CustomBlockTextures;
import mchorse.mappet.client.renders.block.CustomModelBounds;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mappet.utils.FacadeHitbox;
import mchorse.mappet.utils.FacadeRotation;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Fullscreen texture block editor. Uses the same tabbed, grouped layout as the
 * custom block and item editors so all three editors share one visual language.
 */
public class GuiFacadeScreen extends GuiBase
{
    private static final Direction[] TOP_SIDES = {Direction.UP, Direction.DOWN, Direction.NORTH};
    private static final Direction[] BOTTOM_SIDES = {Direction.SOUTH, Direction.WEST, Direction.EAST};
    private static final Direction[] FACE_ORDER = {
        Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };
    private static final FacadeForm[] SELECTABLE = {
        FacadeForm.FULL, FacadeForm.SLAB, FacadeForm.STAIRS,
        FacadeForm.FENCE, FacadeForm.FENCE_GATE, FacadeForm.WALL,
        FacadeForm.CHAIN, FacadeForm.BARS, FacadeForm.TRAPDOOR,
        FacadeForm.PRESSURE_PLATE, FacadeForm.BUTTON, FacadeForm.DOOR
    };
    private static final String[] TRIGGER_KEYS = {
        "TriggerPlace", "TriggerBreak", "TriggerInteract", "TriggerClick", "TriggerEdit"
    };
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.facade.trigger_place", "mappet.gui.facade.trigger_break",
        "mappet.gui.facade.trigger_interact", "mappet.gui.facade.trigger_click",
        "mappet.gui.facade.trigger_edit"
    };
    private static final String[] TRIGGER_TIP_KEYS = {
        "mappet.gui.facade.trigger_tip_place", "mappet.gui.facade.trigger_tip_break",
        "mappet.gui.facade.trigger_tip_interact", "mappet.gui.facade.trigger_tip_click",
        "mappet.gui.facade.trigger_tip_edit"
    };
    private static final String[][] TRIGGER_CHIPS = {
        {"x", "y", "z", "world", "block", "form", "player", "hand", "face"},
        {"x", "y", "z", "world", "block", "form", "player", "hand", "face"},
        {"x", "y", "z", "world", "block", "form", "player", "hand", "face"},
        {"x", "y", "z", "world", "block", "form", "player", "hand"},
        {"x", "y", "z", "world", "block", "form", "player"}
    };
    private static final String[] ROTATION_MODES = FacadeRotation.MODES;
    private static final String[] BOX_TIPS = {
        "mappet.gui.blocks.box_tip.min_x", "mappet.gui.blocks.box_tip.min_y", "mappet.gui.blocks.box_tip.min_z",
        "mappet.gui.blocks.box_tip.max_x", "mappet.gui.blocks.box_tip.max_y", "mappet.gui.blocks.box_tip.max_z"
    };

    private static final int TAB_DISPLAY = 0;
    private static final int TAB_EVENTS = 1;
    private static final int TAB_HITBOX = 2;
    private static final String[] TAB_KEYS = {
        "mappet.gui.facade.tab.display",
        "mappet.gui.facade.tab.events",
        "mappet.gui.facade.tab.hitbox"
    };

    private final MinecraftClient mc;
    private final PacketEditFacade message;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private BlockState selectedState = Blocks.STONE.getDefaultState();
    private Identifier selectedTexture;
    private FacadeForm selectedForm = FacadeForm.FULL;
    private Identifier selectedSound;
    private Direction selectedFacing = Direction.NORTH;
    private BlockHalf selectedHalf = BlockHalf.BOTTOM;

    private int activeTab = TAB_DISPLAY;
    private final List<GuiPairRow> pairRows = new ArrayList<GuiPairRow>();
    private final List<GuiWrappedNote> notes = new ArrayList<GuiWrappedNote>();

    /* Frame and tabs */
    private final FrameElement frame;
    private final GuiLabel titleLabel;
    private final TabStrip tabs;
    private final GuiElement content;
    private final GuiScrollElement[] tabScrolls = new GuiScrollElement[TAB_KEYS.length];
    private final GuiIconElement closeIcon;
    private final GuiButtonElement doneButton;
    private final GuiLabel statusLabel;

    /* Display tab */
    private final GuiPanel previewBox;
    private final GuiPanel hitboxPreviewBox;
    private final GuiFacadeCubeElement cube;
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
    private final GuiButtonElement formButton;
    private final GuiButtonElement rotationButton;
    private final GuiButtonElement soundButton;
    private final GuiIconElement playButton;
    private final GuiToggleElement lockToggle;

    /* Hitbox tab */
    private final GuiToggleElement hitboxToggle;
    private final GuiToggleElement collidableToggle;
    private final GuiButtonElement hitboxFromModel;
    private final GuiElement boxesList;
    private final GuiButtonElement addBoxButton;
    private final List<BoundingBoxData> hitboxBoxes = new ArrayList<BoundingBoxData>();

    /* Events tab */
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_KEYS.length];
    private final Trigger[] facadeTriggers = {
        new Trigger(), new Trigger(), new Trigger(), new Trigger(), new Trigger()
    };

    private boolean loading;
    private boolean loadingSettings;
    private boolean initialized;
    private boolean selectionPinned;

    public GuiFacadeScreen(PacketEditFacade message)
    {
        super();
        this.message = message;

        if (this.message.tag == null)
        {
            this.message.tag = new NbtCompound();
        }

        if (!this.message.tag.contains("RotationMode"))
        {
            this.message.tag.putString("RotationMode", this.message.tag.getBoolean("RotateByView")
                ? FacadeRotation.Y_PLAYER : FacadeRotation.NONE);
            this.message.tag.remove("RotateByView");
        }

        this.targetSide = this.message.targetSide == null ? Direction.NORTH : this.message.targetSide;

        MinecraftClient mc = MinecraftClient.getInstance();
        String sound = this.message.tag.getString("Sound");
        this.selectedSound = sound.isEmpty() ? null : Identifier.tryParse(sound);

        int headerBackground = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.mc = mc;

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        this.inventory.flex().wh(220, 150);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));

        this.materialPreview = new GuiFacadeTextureElement(mc, () -> this.selectedState,
            () -> this.selectedTexture, () -> this.sourceFace);

        this.cube = new GuiFacadeCubeElement(mc, this::selectPreviewFace, this::previewParts);
        this.cube.focusInitial(this.targetSide);
        this.hitboxCube = new GuiFacadeCubeElement(mc, (side, part) -> {}, this::hitboxPreviewParts);
        this.hitboxCube.setBoxes(this::hitboxPreviewBoxes);
        this.hitboxCube.focusInitial(Direction.NORTH);

        this.previewBox = new GuiPanel(mc, 0xFF060607, 0xFF262A30);
        this.previewBox.add(this.cube);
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
        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel, this.materialIdLabel);

        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            button -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));
        this.clearButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"),
            button -> this.clearCurrentFace());
        this.applyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            button -> this.applyCurrentFace());
        this.applyAllButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            button -> this.applyAll());
        this.copyBlockButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.copy_block"),
            button -> this.copyBlockTexture());
        this.copyBlockButton.tooltip(IKey.lang("mappet.gui.facade.copy_block_tooltip"));
        this.materialButtonsRow.add(this.textureButton, this.clearButton, this.applyButton, this.applyAllButton);

        this.modelButton = new GuiButtonElement(mc, this.modelButtonLabel(),
            button -> this.openModelPicker());
        this.modelButton.tooltip(IKey.lang("mappet.gui.blocks.model_tooltip"));

        this.formButton = new GuiButtonElement(mc, this.formButtonLabel(FacadeForm.FULL),
            button -> this.openFormMenu());
        this.formButton.tooltip(IKey.lang("mappet.gui.facade.form_tooltip"));

        this.rotationButton = new GuiButtonElement(mc, this.rotationLabel(),
            button -> this.openRotationMenu());
        this.rotationButton.tooltip(IKey.lang("mappet.gui.facade.rotation_tooltip"));

        this.lockToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.locked"),
            button -> this.applyLocked(button.isToggled()));
        this.lockToggle.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));
        this.lockToggle.toggled(this.message.tag.getBoolean("Locked"));

        this.soundButton = new GuiButtonElement(mc, this.soundSectionLabel(), button -> this.openSoundOverlay());
        this.soundButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));
        this.playButton = new GuiIconElement(mc, Icons.PLAY, button -> this.playSelectedSound());
        this.playButton.tooltip(IKey.lang("mappet.gui.facade.sound_play_tooltip"));

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"),
            button ->
            {
                if (this.loadingSettings)
                {
                    return;
                }

                if (button.isToggled() && this.hitboxBoxes.isEmpty())
                {
                    this.hitboxBoxes.add(new BoundingBoxData());
                    this.rebuildBoxesList();
                }

                this.updateHitboxControls();
                this.onSettingsChanged();
            });
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));
        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.collidable"),
            button ->
            {
                this.updateHitboxControls();
                this.onSettingsChanged();
            });
        this.collidableToggle.tooltip(IKey.lang("mappet.gui.facade.collidable_tooltip"));
        this.hitboxFromModel = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.hitbox_from_model"),
            button -> this.calculateHitboxFromModel());
        this.hitboxFromModel.tooltip(IKey.lang("mappet.gui.blocks.hitbox_from_model_tooltip"));
        this.boxesList = new GuiElement(mc);
        this.boxesList.flex().column(3).vertical().stretch();
        this.addBoxButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.blocks.box_add"), button ->
        {
            this.hitboxBoxes.add(new BoundingBoxData());
            this.hitboxToggle.toggled(true);
            this.updateHitboxControls();
            this.rebuildBoxesList();
            this.onSettingsChanged();
        });

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            this.triggerElements[i] = new GuiTriggerElement(mc).onClose(() ->
            {
                this.updateTriggerLabels();
                this.onSettingsChanged();
            });
            this.triggerElements[i].set(this.facadeTriggers[i]);
        }

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.facade.title")).color(0xffffff);
        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, button -> this.closeScreen());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));
        this.tabs = new TabStrip(mc, TAB_KEYS, this::selectTab);
        this.content = new GuiElement(mc);

        for (int i = 0; i < TAB_KEYS.length; i++)
        {
            this.tabScrolls[i] = this.createTabScroll();
            this.tabScrolls[i].setVisible(i == this.activeTab);
            this.content.add(this.tabScrolls[i]);
        }

        this.buildDisplayTab(headerBackground);
        this.buildEventsTab(headerBackground);
        this.buildHitboxTab(headerBackground);

        this.doneButton = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen());
        this.statusLabel = Elements.label(IKey.lang("mappet.gui.facade.footer_hint")).color(0x999999);

        this.frame = new FrameElement(mc);
        this.frame.add(this.titleLabel, this.closeIcon, this.tabs, this.content, this.statusLabel, this.doneButton);
        this.root.add(this.frame);

        this.loadShape();
        this.loadSettingsFromTag();
        this.loadTargetFace();
        this.updateTriggerLabels();
        this.layout();
        this.selectTab(TAB_DISPLAY);
    }

    /* Building blocks of the editor layout */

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

    private GuiElement columnStack(GuiElement... children)
    {
        return Elements.column(this.mc, 8, children);
    }

    /** Bordered group box with a colored title bar, matching the block/item editors. */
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

    private void buildDisplayTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_DISPLAY];

        this.previewBox.flex().h(190);
        this.cube.flex().relative(this.previewBox).xy(4, 4).w(1F, -8).h(1F, -8);

        this.selectedFaceLabel.flex().h(9);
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

        this.formButton.flex().h(20);
        this.rotationButton.flex().h(20);

        GuiElement soundRow = new GuiElement(this.mc);

        soundRow.flex().h(20);
        this.soundButton.flex().relative(soundRow).xy(0, 0).w(1F, -24).h(20);
        this.playButton.flex().relative(soundRow).x(1F, -20).y(0).wh(20, 20);
        soundRow.add(this.soundButton, this.playButton);

        GuiElement previewGroup = this.groupBox("mappet.gui.facade.section_preview", header,
            this.previewBox.marginTop(2),
            this.note("mappet.gui.facade.rotate_hint").marginTop(2)
        );

        GuiElement materialGroup = this.groupBox("mappet.gui.facade.section_material", header,
            this.selectedFaceLabel.marginTop(1),
            this.faceRow.marginTop(1),
            this.materialRow.marginTop(2),
            this.materialButtonsRow.marginTop(2),
            this.copyBlockButton.marginTop(2),
            this.note("mappet.gui.facade.copy_block_hint").marginTop(2),
            this.textLabel("mappet.gui.blocks.section_texture_side").marginTop(3),
            this.sourceTop.marginTop(1),
            this.sourceBottom.marginTop(1)
        );

        GuiElement shapeGroup = this.groupBox("mappet.gui.facade.section_shape", header,
            this.textLabel("mappet.gui.blocks.model"),
            this.modelButton.marginTop(1),
            this.textLabel("mappet.gui.facade.form_label").marginTop(3),
            this.formButton.marginTop(1),
            this.textLabel("mappet.gui.blocks.rotation_label").marginTop(3),
            this.rotationButton.marginTop(1),
            this.note("mappet.gui.facade.rotation_hint").marginTop(2),
            this.lockToggle.marginTop(3)
        );

        GuiElement soundGroup = this.groupBox("mappet.gui.facade.section_sound", header,
            soundRow.marginTop(1),
            this.note("mappet.gui.facade.sound_hint").marginTop(2)
        );

        scroll.add(this.pairRow(this.boxCell(previewGroup), this.boxCell(materialGroup)));
        scroll.add(this.pairRow(this.boxCell(shapeGroup), this.boxCell(soundGroup)).marginTop(3));
    }

    private void buildEventsTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_EVENTS];
        final int columns = 3;

        this.updateTriggerLabels();
        scroll.add(this.note("mappet.gui.facade.events_hint"));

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

                GuiEventCard card = new GuiEventCard(this.mc, index);

                card.flex().relative(row).x(col / (float) columns, 2).y(0)
                    .w(1F / columns, -6).h(92);
                row.add(card);
            }

            scroll.add(row.marginTop(start == 0 ? 3 : 6));
        }
    }

    private void buildHitboxTab(int header)
    {
        GuiScrollElement scroll = this.tabScrolls[TAB_HITBOX];

        this.hitboxPreviewBox.flex().h(190);
        this.hitboxCube.flex().relative(this.hitboxPreviewBox).xy(4, 4).w(1F, -8).h(1F, -8);
        this.hitboxFromModel.flex().h(20);
        this.addBoxButton.flex().h(20);

        GuiElement previewGroup = this.groupBox("mappet.gui.facade.section_hitbox_preview", header,
            this.hitboxPreviewBox.marginTop(2),
            this.note("mappet.gui.facade.hitbox_preview_hint").marginTop(2)
        );

        GuiElement collisionGroup = this.groupBox("mappet.gui.facade.section_hitbox", header,
            this.note("mappet.gui.blocks.hitbox_hint").marginTop(1),
            this.collidableToggle.marginTop(3),
            this.hitboxToggle.marginTop(1)
        );

        GuiElement boxesGroup = this.groupBox("mappet.gui.blocks.boxes_label", header,
            this.boxesList.marginTop(1),
            this.addBoxButton.marginTop(2),
            this.hitboxFromModel.marginTop(2)
        );

        scroll.add(previewGroup);
        scroll.add(collisionGroup.marginTop(3));
        scroll.add(boxesGroup.marginTop(3));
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

    private void updateTriggerLabels()
    {
        /* Trigger buttons update their own "Edit actions (N)" label. */
    }

    private GuiButtonElement createSourceButton(Direction side)
    {
        GuiButtonElement button = new GuiButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.gui.blocks.face." + side.getName()), clicked -> this.selectSourceFace(side));

        this.sourceButtons[side.getId()] = button;

        return button;
    }

    /* Loading and saving */

    private void loadShape()
    {
        this.selectedForm = this.message.form == null ? FacadeForm.FULL : this.message.form;
        this.selectedFacing = this.message.facing == null ? Direction.NORTH : this.message.facing;
        this.selectedHalf = this.message.half == null ? BlockHalf.BOTTOM : this.message.half;

        if (!this.selectedForm.usesFacing())
        {
            Direction stored = this.horizontalByName(this.message.tag.getString("Facing"));

            if (stored != null)
            {
                this.selectedFacing = stored;
            }
        }

        this.message.facing = this.selectedFacing;
        this.updateFormButton();
        this.rotationButton.label = this.rotationLabel();
    }

    private Direction horizontalByName(String name)
    {
        if (name == null || name.isEmpty())
        {
            return null;
        }

        for (Direction direction : Direction.values())
        {
            if (direction.getAxis().isHorizontal() && direction.getName().equals(name))
            {
                return direction;
            }
        }

        return null;
    }

    private void loadSettingsFromTag()
    {
        this.loadingSettings = true;

        NbtCompound tag = this.message.tag;

        this.lockToggle.toggled(tag.getBoolean("Locked"));
        this.hitboxToggle.toggled(tag.getBoolean("CustomHitbox"));
        this.collidableToggle.toggled(!tag.contains("Collidable") || tag.getBoolean("Collidable"));
        this.hitboxBoxes.clear();
        this.hitboxBoxes.addAll(FacadeHitbox.readBoxes(tag));

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            this.facadeTriggers[i].deserializeNBT(tag.getCompound(TRIGGER_KEYS[i]));
            this.triggerElements[i].set(this.facadeTriggers[i]);
        }

        this.updateHitboxControls();
        this.rebuildBoxesList();
        this.loadingSettings = false;

        if (this.modelButton != null)
        {
            this.modelButton.label = this.modelButtonLabel();
        }
    }

    private void writeSettingsToTag()
    {
        NbtCompound tag = this.message.tag;

        tag.putBoolean("CustomHitbox", this.hitboxToggle.isToggled());
        tag.putBoolean("Collidable", this.collidableToggle.isToggled());
        FacadeHitbox.writeBoxes(tag, this.hitboxBoxes);

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            tag.put(TRIGGER_KEYS[i], this.facadeTriggers[i].serializeNBT());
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

            this.onSettingsChanged();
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

        for (int i = 0; i < this.hitboxBoxes.size(); i++)
        {
            final int index = i;
            final BoundingBoxData box = this.hitboxBoxes.get(i);
            GuiElement row = new GuiElement(this.mc);
            GuiElement pads = new GuiElement(this.mc);
            GuiIconElement remove = new GuiIconElement(this.mc, Icons.REMOVE, b ->
            {
                if (index < this.hitboxBoxes.size())
                {
                    this.hitboxBoxes.remove(index);
                    this.rebuildBoxesList();
                    this.onSettingsChanged();
                }
            });

            row.flex().h(20);
            pads.flex().relative(row).xy(0, 0).w(1F, -44).h(20);

            for (int f = 0; f < 6; f++)
            {
                GuiTrackpadElement pad = this.boxPad(box, f);

                pad.tooltip(IKey.lang(BOX_TIPS[f]));
                pad.flex().relative(pads).x(f / 6F).y(0).w(1F / 6F, f == 5 ? 0 : -2).h(20);
                pads.add(pad);
            }

            GuiButtonElement subtract = new GuiButtonElement(this.mc,
                IKey.str(box.subtract ? "-" : "+"), b ->
            {
                box.subtract = !box.subtract;
                this.rebuildBoxesList();
                this.onSettingsChanged();
            });
            subtract.tooltip(IKey.lang("mappet.gui.blocks.box_subtract_tooltip"));
            subtract.color(box.subtract ? 0x7A2B2B : 0x22262B);
            subtract.textColor(0xffffff, true);
            subtract.flex().relative(row).x(1F, -40).y(1).wh(18, 18);

            remove.tooltip(IKey.lang("mappet.gui.blocks.box_remove"));
            remove.flex().relative(row).x(1F, -18).y(1).wh(18, 18);
            row.add(pads, subtract, remove);
            this.boxesList.add(row);
        }

        if (!this.loadingSettings)
        {
            this.root.resize();
        }

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }
    }

    private void calculateHitboxFromModel()
    {
        String model = this.message.tag.getString("Model");
        List<CustomModelBounds.Bounds> modelBoxes = CustomModelBounds.computeBoxes(model);

        if (modelBoxes == null || modelBoxes.isEmpty())
        {
            return;
        }

        this.hitboxBoxes.clear();

        for (CustomModelBounds.Bounds bounds : modelBoxes)
        {
            BoundingBoxData box = new BoundingBoxData();

            box.minX = bounds.minX();
            box.minY = bounds.minY();
            box.minZ = bounds.minZ();
            box.maxX = bounds.maxX();
            box.maxY = bounds.maxY();
            box.maxZ = bounds.maxZ();
            this.hitboxBoxes.add(box);
        }

        this.hitboxToggle.toggled(true);
        this.updateHitboxControls();
        this.rebuildBoxesList();
        this.onSettingsChanged();
    }

    private void updateHitboxControls()
    {
        String model = this.message.tag.getString("Model");
        boolean hasModel = model != null && !model.trim().isEmpty();

        if (this.hitboxFromModel != null)
        {
            this.hitboxFromModel.setEnabled(hasModel);
        }

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }
    }

    private void onSettingsChanged()
    {
        if (this.loadingSettings)
        {
            return;
        }

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }

        this.syncPreview();
    }

    private void applyLocked(boolean locked)
    {
        this.lockToggle.toggled(locked);
        this.message.tag.putBoolean("Locked", locked);
        this.syncPreview();
        this.setStatus(I18n.translate(locked ? "mappet.gui.facade.locked_on" : "mappet.gui.facade.locked_off"));
    }

    /* Shape and rotation */

    private static FacadeForm selectableForm(FacadeForm form)
    {
        if (form == null)
        {
            return FacadeForm.FULL;
        }

        return form == FacadeForm.SLAB_TOP || form == FacadeForm.SLAB_DOUBLE ? FacadeForm.SLAB : form;
    }

    private IKey formButtonLabel(FacadeForm form)
    {
        FacadeForm selectable = selectableForm(form);

        return IKey.format("mappet.gui.facade.form_button", IKey.lang("mappet.gui.facade.form." + selectable.asString()));
    }

    private void updateFormButton()
    {
        this.formButton.label = this.formButtonLabel(this.selectedForm);
    }

    private IKey modelButtonLabel()
    {
        String model = this.message.tag.getString("Model");

        return IKey.format("mappet.gui.blocks.model_button",
            model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model")
                : CustomBlockTextures.modelPickerLabel(model));
    }

    private void openModelPicker()
    {
        List<String> labels = new ArrayList<String>();

        for (String model : CustomBlockTextures.getModels())
        {
            labels.add(CustomBlockTextures.modelPickerLabel(model));
        }

        GuiStringOverlayPanel overlay = new GuiStringOverlayPanel(this.mc,
            IKey.lang("mappet.gui.blocks.model_picker"), true, labels, value ->
        {
            String model;

            if (value == null || value.isEmpty())
            {
                model = "";
            }
            else if (CustomBlockTextures.isModelPickerLabel(value))
            {
                model = CustomBlockTextures.parseModelPickerLabel(value);
            }
            else
            {
                model = value;
            }

            if (model.isEmpty())
            {
                this.message.tag.remove("Model");
            }
            else
            {
                this.message.tag.putString("Model", model);
                this.applyModelTexture(model);
            }

            this.modelButton.label = this.modelButtonLabel();
            this.updateHitboxControls();
            this.cube.invalidate();
            this.syncPreview();
            this.setStatus(I18n.translate("mappet.gui.blocks.model_button",
                model.isEmpty() ? I18n.translate("mappet.gui.blocks.no_model")
                    : CustomBlockTextures.modelPickerLabel(model)));
        });

        String current = this.message.tag.getString("Model");

        overlay.set(current.isEmpty() ? "" : CustomBlockTextures.modelPickerLabel(current));
        GuiOverlay.addOverlay(GuiBase.getCurrent(), overlay, 0.5F, 0.75F);
    }

    private void applyModelTexture(String model)
    {
        Identifier texture = CustomBlockTextures.getModelTexture(model);

        if (texture == null)
        {
            return;
        }

        for (Direction side : Direction.values())
        {
            NbtCompound existing = this.message.tag.getCompound(side.getName());
            NbtCompound face = new NbtCompound();

            face.putString("Texture", texture.toString());
            face.putInt("SourceFace", existing.contains("SourceFace") ? existing.getInt("SourceFace") : side.getId());
            this.message.tag.put(side.getName(), face);
        }

        this.selectedTexture = texture;
        this.selectedState = Blocks.AIR.getDefaultState();
        this.selectionPinned = true;
        this.refreshMaterial();
    }

    private String currentRotationMode()
    {
        String mode = this.message.tag.getString("RotationMode");

        if (mode.isEmpty() && this.message.tag.getBoolean("RotateByView"))
        {
            mode = FacadeRotation.Y_PLAYER;
        }

        return FacadeRotation.normalize(mode);
    }

    private IKey rotationLabel()
    {
        String value = this.currentRotationMode();

        return IKey.str(I18n.translate("mappet.gui.blocks.rotation_button",
            I18n.translate("mappet.gui.blocks.rotation_" + value)));
    }

    private void openRotationMenu()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc).shadow();
        String current = this.currentRotationMode();

        for (String mode : ROTATION_MODES)
        {
            IKey label = IKey.lang("mappet.gui.blocks.rotation_" + mode);
            Runnable action = () -> this.setRotationMode(mode);

            if (mode.equals(current))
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

    private void setRotationMode(String value)
    {
        String mode = FacadeRotation.normalize(value);

        this.message.tag.putString("RotationMode", mode);
        this.message.tag.remove("RotateByView");
        this.rotationButton.label = this.rotationLabel();
        this.syncPreview();
    }

    private void openFormMenu()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc).shadow();
        FacadeForm current = selectableForm(this.selectedForm);

        for (FacadeForm form : SELECTABLE)
        {
            IKey label = IKey.lang("mappet.gui.facade.form." + form.asString());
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

    private void setForm(FacadeForm form)
    {
        if (form == null)
        {
            return;
        }

        FacadeForm old = this.selectedForm;
        FacadeForm selected = form == FacadeForm.SLAB && (old == FacadeForm.SLAB_TOP || old == FacadeForm.SLAB_DOUBLE)
            ? old : form;
        MinecraftClient mc = MinecraftClient.getInstance();

        if (selected == FacadeForm.DOOR && old != FacadeForm.DOOR && mc.world != null
            && !FacadeBlockSupport.canPlaceDoor(mc.world, this.message.pos))
        {
            this.setStatus(I18n.translate("mappet.gui.facade.no_space"));
            return;
        }

        this.selectedForm = selected;
        this.updateFormButton();

        Direction view = mc.player == null ? null : mc.player.getHorizontalFacing();

        if (selected.usesFacing() && (old == null || !old.usesFacing()) && view != null)
        {
            this.selectedFacing = view;
            this.selectedHalf = BlockHalf.BOTTOM;
        }

        this.updateShape();
        this.setStatus(I18n.translate("mappet.gui.facade.form_changed",
            I18n.translate("mappet.gui.facade.form." + selectableForm(selected).asString())));
    }

    private void updateShape()
    {
        this.message.form = this.selectedForm;
        this.message.facing = this.selectedFacing;
        this.message.half = this.selectedHalf;
        this.cube.invalidate();
        this.syncPreview();
    }

    /* Sound */

    private IKey soundSectionLabel()
    {
        return this.selectedSound == null
            ? IKey.lang("mappet.gui.facade.sound.auto")
            : IKey.str(this.selectedSound.toString());
    }

    private String soundDisplayName()
    {
        return this.selectedSound == null
            ? I18n.translate("mappet.gui.facade.sound.auto")
            : this.selectedSound.toString();
    }

    private void openSoundOverlay()
    {
        GuiContext context = GuiBase.getCurrent();

        if (context == null)
        {
            return;
        }

        GuiSoundOverlayPanel overlay = new GuiSoundOverlayPanel(MinecraftClient.getInstance(), this::setSound);

        overlay.set(this.selectedSound);
        GuiOverlay.addOverlay(context, overlay, 0.5F, 0.85F);
    }

    private void setSound(Identifier sound)
    {
        this.selectedSound = sound;

        if (sound == null)
        {
            this.message.tag.remove("Sound");
        }
        else
        {
            this.message.tag.putString("Sound", sound.toString());
        }

        this.soundButton.label = this.soundSectionLabel();
        this.syncPreview();
        this.setStatus(I18n.translate("mappet.gui.facade.sound_changed", this.soundDisplayName()));
    }

    private void playSelectedSound()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return;
        }

        if (this.selectedSound != null)
        {
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(this.selectedSound), 1F, 1F));
            return;
        }

        BlockState material = null;

        if (this.selectedTexture == null && !this.selectedState.isAir())
        {
            material = this.selectedState;
        }

        if (material == null || material.isAir())
        {
            material = TileFacade.getDominantMaterial(this.message.tag);
        }

        if (material == null || material.isAir())
        {
            return;
        }

        BlockSoundGroup group = material.getSoundGroup();

        mc.getSoundManager().play(PositionedSoundInstance.master(group.getStepSound(),
            group.getPitch(), group.getVolume() * 0.6F));
    }

    /* Preview */

    private BlockState previewTemplateState()
    {
        try
        {
            return BlockFacade.template(BlockFacade.buildState(this.selectedForm, this.selectedFacing, this.selectedHalf));
        }
        catch (Exception ignored)
        {
            return Blocks.STONE.getDefaultState();
        }
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        String model = this.message.tag.getString("Model");
        Direction[] reference = mchorse.mappet.utils.FacadeRotation.referenceMapping(this.message.tag);
        Direction rotationFront = reference[Direction.NORTH.getId()];
        Direction rotationUp = reference[Direction.UP.getId()];

        if (this.selectedForm == FacadeForm.DOOR)
        {
            try
            {
                BlockState lowerFacade = BlockFacade.buildState(FacadeForm.DOOR, this.selectedFacing, this.selectedHalf);
                BlockState lowerTemplate = BlockFacade.template(lowerFacade.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                BlockState upperTemplate = BlockFacade.template(lowerFacade.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
                boolean upperEdited = this.editingUpperDoorHalf();

                return List.of(
                    new GuiFacadeCubeElement.PreviewPart(lowerTemplate, -0.5F,
                        upperEdited ? this::getPartnerFaceData : this::getTargetFaceData, true, !upperEdited,
                        null, model, FacadeForm.DOOR, rotationFront, rotationUp),
                    new GuiFacadeCubeElement.PreviewPart(upperTemplate, 0.5F,
                        upperEdited ? this::getTargetFaceData : this::getPartnerFaceData, true, upperEdited,
                        null, model, FacadeForm.DOOR, rotationFront, rotationUp)
                );
            }
            catch (Exception ignored)
            {
                return List.of(new GuiFacadeCubeElement.PreviewPart(Blocks.STONE.getDefaultState(), 0F,
                    this::getTargetFaceData, false, true, null, model, FacadeForm.DOOR, rotationFront, rotationUp));
            }
        }

        return List.of(new GuiFacadeCubeElement.PreviewPart(this.previewTemplateState(), 0F,
            this::getTargetFaceData, this.selectedForm != FacadeForm.FULL, true, null, model, this.selectedForm,
            rotationFront, rotationUp));
    }

    private List<GuiFacadeCubeElement.PreviewPart> hitboxPreviewParts()
    {
        List<GuiFacadeCubeElement.PreviewPart> parts = this.previewParts();
        List<GuiFacadeCubeElement.PreviewPart> result = new ArrayList<GuiFacadeCubeElement.PreviewPart>(parts.size());

        for (GuiFacadeCubeElement.PreviewPart part : parts)
        {
            result.add(new GuiFacadeCubeElement.PreviewPart(part.templateState(), part.yOffset(), part.faces(),
                part.fallbackDominant(), false, part.tintType(), part.model(), part.form(),
                part.rotationFront(), part.rotationUp()));
        }

        return result;
    }

    private List<GuiFacadeCubeElement.PreviewBox> hitboxPreviewBoxes()
    {
        List<GuiFacadeCubeElement.PreviewBox> boxes = new ArrayList<GuiFacadeCubeElement.PreviewBox>();

        if (this.hitboxToggle.isToggled())
        {
            Direction[] reference = FacadeRotation.referenceMapping(this.message.tag);
            Direction front = reference[Direction.NORTH.getId()];
            Direction up = reference[Direction.UP.getId()];
            int[] rotation = FacadeRotation.rotationParams(this.previewTemplateState(), this.selectedForm);
            VoxelShape shape = FacadeHitbox.shape(this.hitboxBoxes, rotation[0], rotation[1], front, up);

            if (!shape.isEmpty())
            {
                int color = this.collidableToggle.isToggled() ? 0x66FF99 : 0xFF6B6B;

                for (Box box : shape.getBoundingBoxes())
                {
                    boxes.add(new GuiFacadeCubeElement.PreviewBox((float) box.minX, (float) box.minY,
                        (float) box.minZ, (float) box.maxX, (float) box.maxY, (float) box.maxZ, color));
                }
            }

            return boxes;
        }

        if (!this.collidableToggle.isToggled())
        {
            return boxes;
        }

        try
        {
            BlockState state = this.previewTemplateState();
            VoxelShape shape = state.getCollisionShape(this.mc.world, BlockPos.ORIGIN);
            int color = 0x66FF99;

            for (Box box : shape.getBoundingBoxes())
            {
                boxes.add(new GuiFacadeCubeElement.PreviewBox((float) box.minX, (float) box.minY, (float) box.minZ,
                    (float) box.maxX, (float) box.maxY, (float) box.maxZ, color));
            }
        }
        catch (Exception ignored)
        {
        }

        return boxes;
    }

    private boolean editingUpperDoorHalf()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world != null)
        {
            BlockState state = mc.world.getBlockState(this.message.pos);

            if (state.getBlock() == Mappet.facadeDoorBlock)
            {
                return state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
            }
        }

        return false;
    }

    private TileFacade.FaceRenderData getPartnerFaceData(Direction side)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world != null)
        {
            BlockState state = mc.world.getBlockState(this.message.pos);

            if (state.getBlock() == Mappet.facadeDoorBlock)
            {
                BlockPos partnerPos = FacadeBlockSupport.doorPartner(state, this.message.pos);

                if (mc.world.getBlockEntity(partnerPos) instanceof TileFacade partner)
                {
                    Object renderData = partner.getRenderData();

                    if (renderData instanceof TileFacade.FacadeRenderData facadeData)
                    {
                        TileFacade.FaceRenderData face = facadeData.faces()[side.getId()];

                        if (face != null)
                        {
                            return face;
                        }
                    }

                    BlockState partnerState = partner.getMaterial(side);

                    return new TileFacade.FaceRenderData(partnerState == null ? Blocks.AIR.getDefaultState() : partnerState,
                        partner.getTexture(side), partner.getSourceFace(side));
                }
            }
        }

        return this.getTargetFaceData(side);
    }

    private TileFacade.FaceRenderData getTargetFaceData(Direction side)
    {
        NbtCompound face = this.message.tag.getCompound(side.getName());
        BlockState state = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));
        Identifier texture = face.contains("Texture") ? Identifier.tryParse(face.getString("Texture")) : null;

        if (state == null || state.isAir())
        {
            state = Blocks.AIR.getDefaultState();
        }

        Direction sourceFace = Direction.byId(face.getInt("SourceFace"));

        return new TileFacade.FaceRenderData(state, texture, sourceFace == null ? side : sourceFace);
    }

    private void selectPreviewFace(Direction side, int part)
    {
        if (this.selectedForm == FacadeForm.DOOR)
        {
            boolean upper = part == 1;

            if (upper != this.editingUpperDoorHalf() && this.switchDoorHalf(upper))
            {
                this.targetSide = side;
                this.cube.setSelected(side);
                this.cube.invalidate();
                this.loadTargetFace();
                this.setStatus(I18n.translate("mappet.gui.facade.target_selected", this.capitalize(this.faceName(side))));
                return;
            }
        }

        this.selectTargetFace(side);
    }

    private boolean switchDoorHalf(boolean upper)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null)
        {
            return false;
        }

        BlockState state = mc.world.getBlockState(this.message.pos);

        if (state.getBlock() != Mappet.facadeDoorBlock)
        {
            return false;
        }

        BlockPos partnerPos = FacadeBlockSupport.doorPartner(state, this.message.pos);
        BlockState partnerState = mc.world.getBlockState(partnerPos);

        if (partnerState.getBlock() != Mappet.facadeDoorBlock
            || (partnerState.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER) != upper
            || !(mc.world.getBlockEntity(partnerPos) instanceof TileFacade partner))
        {
            return false;
        }

        NbtCompound partnerTag = partner.writeFacadeNbt(new NbtCompound());

        this.message.pos = partnerPos;
        this.message.tag = partnerTag;
        this.lockToggle.toggled(partnerTag.getBoolean("Locked"));
        this.rotationButton.label = this.rotationLabel();

        String sound = partnerTag.getString("Sound");

        this.selectedSound = sound.isEmpty() ? null : Identifier.tryParse(sound);
        this.soundButton.label = this.soundSectionLabel();
        this.loadSettingsFromTag();

        return true;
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
        this.setStatus(I18n.translate("mappet.gui.facade.target_selected", this.capitalize(this.faceName(side))));
    }

    private void selectSourceFace(Direction side)
    {
        this.selectionPinned = true;
        this.sourceFace = side;
        this.materialPreview.invalidate();
        this.updateSourceButtons();
        this.setStatus(I18n.translate("mappet.gui.facade.source_selected", this.capitalize(this.faceName(side))));
    }

    /* Material selection and editing */

    private String faceName(Direction side)
    {
        return I18n.translate("mappet.gui.blocks.face." + side.getName());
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

            button.setEnabled(hasMaterial);
            button.color(selected ? primary : 0x33373D);
            button.textColor(selected ? 0xffffff : 0xbfbfbf, true);
        }
    }

    private void selectStack(ItemStack stack)
    {
        if (this.loading || stack == null)
        {
            return;
        }

        if (stack.isEmpty())
        {
            this.clearCurrentFace();
            return;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem))
        {
            this.resetBlockSlot();
            return;
        }

        Block block = blockItem.getBlock();

        if (block == Blocks.AIR || block instanceof IFacadeBlock)
        {
            this.resetBlockSlot();
            return;
        }

        this.selectionPinned = true;
        this.selectedState = block.getDefaultState();
        this.selectedTexture = null;
        this.refreshMaterial();
        this.setStatus(I18n.translate("mappet.gui.facade.block_selected", this.blockName(this.selectedTexture, this.selectedState)));
    }

    private void resetBlockSlot()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedTexture != null || this.selectedState.isAir()
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
    }

    private void openTexturePicker()
    {
        MappetTexturePicker.open(MinecraftClient.getInstance(), this.selectedTexture, this::selectTexture);
    }

    private void selectTexture(Identifier texture)
    {
        if (texture == null)
        {
            return;
        }

        this.selectionPinned = true;
        this.selectedTexture = texture;
        this.selectedState = Blocks.AIR.getDefaultState();
        this.refreshMaterial();
        this.setStatus(I18n.translate("mappet.gui.facade.texture_selected", this.textureName()));
    }

    private void loadTargetFace()
    {
        TileFacade.FaceRenderData data = this.getTargetFaceData(this.targetSide);

        /*
         * On the first open show the face exactly as it is stored. Once the
         * user picks a block, texture or source face, or applies/clears a face,
         * keep that choice while switching faces so the same material can be
         * applied to several faces without picking it again. Switching to an
         * empty face before that also keeps the current material.
         */
        if (!this.selectionPinned && (!this.initialized || !data.state().isAir() || data.texture() != null))
        {
            this.selectedState = data.state();
            this.selectedTexture = data.texture();

            if (data.sourceFace() != null)
            {
                this.sourceFace = data.sourceFace();
            }
        }

        this.initialized = true;
        this.cube.setSelected(this.targetSide);
        this.updateMaterialLabel();
        this.updateFaceButtons();
        this.refreshMaterial();
    }

    private void refreshMaterial()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() || this.selectedTexture != null
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.materialPreview.invalidate();
        this.materialNameLabel.label = IKey.str(this.blockName(this.selectedTexture, this.selectedState));
        this.materialIdLabel.label = IKey.str(this.selectedTexture != null
            ? this.selectedTexture.toString()
            : this.selectedState.isAir() ? "" : Registries.BLOCK.getId(this.selectedState.getBlock()).toString());

        boolean hasMaterial = this.selectedTexture != null || !this.selectedState.isAir();

        this.applyButton.setEnabled(hasMaterial);
        this.applyAllButton.setEnabled(hasMaterial);
        this.copyBlockButton.setEnabled(this.selectedTexture == null && !this.selectedState.isAir());
        this.updateSourceButtons();
    }

    private void applyCurrentFace()
    {
        this.writeCurrentFace();
        this.setStatus(I18n.translate("mappet.gui.facade.applied", this.blockName(this.selectedTexture, this.selectedState),
            this.capitalize(this.faceName(this.targetSide))));
    }

    private void writeCurrentFace()
    {
        this.selectionPinned = true;
        NbtCompound face = new NbtCompound();

        if (this.selectedTexture != null)
        {
            face.putString("Texture", this.selectedTexture.toString());
        }
        else
        {
            face.put("State", NbtHelper.fromBlockState(this.selectedState));
        }

        face.putInt("SourceFace", this.sourceFace.getId());
        this.message.tag.put(this.targetSide.getName(), face);
        this.cube.invalidate();
        this.syncPreview();
    }

    private void clearCurrentFace()
    {
        this.selectedState = Blocks.AIR.getDefaultState();
        this.selectedTexture = null;
        this.refreshMaterial();
        this.writeCurrentFace();
        this.setStatus(I18n.translate("mappet.gui.facade.cleared"));
    }

    private void applyAll()
    {
        for (Direction side : Direction.values())
        {
            NbtCompound face = new NbtCompound();

            if (this.selectedTexture != null)
            {
                face.putString("Texture", this.selectedTexture.toString());
            }
            else
            {
                face.put("State", NbtHelper.fromBlockState(this.selectedState));
            }

            face.putInt("SourceFace", this.sourceFace.getId());
            this.message.tag.put(side.getName(), face);
        }

        this.cube.invalidate();
        this.syncPreview();
        this.setStatus(I18n.translate("mappet.gui.facade.applied_all", this.blockName(this.selectedTexture, this.selectedState)));
    }

    /** Copies all six faces of the selected block, keeping its own top/bottom/side mapping. */
    private void copyBlockTexture()
    {
        if (this.selectedTexture != null || this.selectedState == null || this.selectedState.isAir())
        {
            return;
        }

        this.selectionPinned = true;

        for (Direction side : Direction.values())
        {
            NbtCompound face = new NbtCompound();

            face.put("State", NbtHelper.fromBlockState(this.selectedState));
            face.putInt("SourceFace", side.getId());
            this.message.tag.put(side.getName(), face);
        }

        FacadeRotation.resetReference(this.message.tag);
        this.cube.invalidate();
        this.syncPreview();
        this.setStatus(I18n.translate("mappet.gui.facade.copied_block", this.blockName(this.selectedTexture, this.selectedState)));
    }

    private void syncPreview()
    {
        this.writeSettingsToTag();

        if (this.cube != null)
        {
            this.cube.invalidate();
        }

        if (this.hitboxCube != null)
        {
            this.hitboxCube.invalidate();
        }

        Dispatcher.sendToServer(new PacketEditFacade(this.message.pos, this.message.tag,
            this.message.form, this.message.facing, this.message.half, false));

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world != null)
        {
            boolean newDoor = this.message.form == FacadeForm.DOOR
                && FacadeForm.of(mc.world.getBlockState(this.message.pos)) != FacadeForm.DOOR;
            boolean applied = FacadeBlockSupport.applyEditorForm(mc.world, this.message.pos, this.message.form,
                this.message.facing, this.message.half);

            if (mc.world.getBlockEntity(this.message.pos) instanceof TileFacade tile)
            {
                tile.apply(this.message.tag);

                if (newDoor && applied)
                {
                    FacadeBlockSupport.copyFacadeDataToPartner(mc.world, this.message.pos, this.message.tag);
                }
            }

            mc.worldRenderer.scheduleBlockRenders(this.message.pos.getX(), this.message.pos.getY(), this.message.pos.getZ(),
                this.message.pos.getX(), this.message.pos.getY(), this.message.pos.getZ());

            BlockState state = mc.world.getBlockState(this.message.pos);

            if (state.getBlock() == Mappet.facadeDoorBlock)
            {
                BlockPos partner = FacadeBlockSupport.doorPartner(state, this.message.pos);
                mc.worldRenderer.scheduleBlockRenders(partner.getX(), partner.getY(), partner.getZ(),
                    partner.getX(), partner.getY(), partner.getZ());
            }
        }
    }

    private String blockName(Identifier texture, BlockState state)
    {
        if (texture != null)
        {
            String path = texture.getPath();
            int slash = path.lastIndexOf('/');

            return slash >= 0 ? path.substring(slash + 1) : path;
        }

        if (state == null || state.isAir())
        {
            return I18n.translate("mappet.gui.facade.empty");
        }

        String name = state.getBlock().getName().getString();

        if (name == null || name.isEmpty())
        {
            name = Registries.BLOCK.getId(state.getBlock()).toString();
        }

        return name;
    }

    private String textureName()
    {
        if (this.selectedTexture == null)
        {
            return I18n.translate("mappet.gui.facade.empty");
        }

        String path = this.selectedTexture.getPath();
        int slash = path.lastIndexOf('/');

        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private String capitalize(String text)
    {
        if (text == null || text.isEmpty())
        {
            return text;
        }

        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private void setStatus(String text)
    {
        if (this.statusLabel != null)
        {
            this.statusLabel.label = IKey.str(text);
        }
    }

    /* Layout and rendering */

    @Override
    protected void viewportSet()
    {
        super.viewportSet();
        this.layout();
        this.refreshPairs();
    }

    private void layout()
    {
        this.frame.flex().relative(this.viewport).xy(10, 10).w(1F, -20).h(1F, -20);
        this.titleLabel.flex().relative(this.frame).xy(10, 6).w(1F, -46).h(9);
        this.closeIcon.flex().relative(this.frame).x(1F, -10 - 16).y(5).wh(16, 16);
        this.tabs.flex().relative(this.frame).xy(8, 21).w(1F, -16).h(22);
        this.content.flex().relative(this.frame).xy(4, 47).w(1F, -8).h(1F, -75);
        this.doneButton.flex().relative(this.frame).x(1F, -10 - 90).y(1F, -26).wh(90, 20);
        this.statusLabel.flex().relative(this.frame).x(10).y(1F, -22).w(1F, -130).h(9);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        boolean result = super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        boolean dragging = false;

        if (button == 0 || button == 1)
        {
            if (this.cube != null)
            {
                this.cube.drag((int) mouseX, (int) mouseY);
                dragging |= this.cube.isDragging();
            }

            if (this.hitboxCube != null)
            {
                this.hitboxCube.drag((int) mouseX, (int) mouseY);
                dragging |= this.hitboxCube.isDragging();
            }
        }

        return result || dragging;
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        this.writeSettingsToTag();
        Dispatcher.sendToServer(new PacketEditFacade(this.message.pos, this.message.tag,
            this.message.form, this.message.facing, this.message.half, false));
        super.closeScreen();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(context);
        GuiDraw.bindDrawContext(context);
        this.drawPanel(context);
        super.render(context, mouseX, mouseY, partialTicks);
    }

    private void drawPanel(DrawContext context)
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
        context.fill(x, y, x + w, y + h, 0xff000000);
        GuiDraw.drawRect(x, y, x + w, y + 1, (0x88 << 24) | primary);
        GuiDraw.drawRect(x + 4, y + h - 29, x + w - 4, y + h - 28, 0xFF1C2026);
    }

    /** Frame element that keeps paired group boxes equal in height after resizing. */
    private class FrameElement extends GuiElement
    {
        FrameElement(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void resize()
        {
            super.resize();
            GuiFacadeScreen.this.updateNoteHeights();
            GuiFacadeScreen.this.refreshPairs();
            super.resize();
        }
    }

    /** Event card in the block events tab, with variable chips and trigger button. */
    private class GuiEventCard extends GuiElement
    {
        private final int index;

        GuiEventCard(MinecraftClient mc, int index)
        {
            super(mc);

            this.index = index;

            GuiTriggerElement trigger = GuiFacadeScreen.this.triggerElements[index];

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
                case "form":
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
                context.drawContext.drawTextWithShadow(this.font, chip, cx + 4, cy + 1, 0xFFF0F0F0);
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

    /** Simple dark panel used behind the 3D preview and inside group boxes. */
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
