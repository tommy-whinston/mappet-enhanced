package mchorse.mappet.client.gui.elements;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiVecPosElement;
import mchorse.mappet.client.gui.utils.overlays.GuiBlockTextureOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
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
import java.util.List;

/**
 * Embedded copy of the texture block editor GUI: draggable 3D preview on the
 * left, material/form/sound/lock controls in the middle, events and hitbox on
 * the right, apply/apply-all/done buttons at the bottom.
 */
public class GuiCustomBlockEditor extends GuiElement
{
    private static final Direction[] TOP_SIDES = {Direction.UP, Direction.DOWN, Direction.NORTH};
    private static final Direction[] BOTTOM_SIDES = {Direction.SOUTH, Direction.WEST, Direction.EAST};
    private static final FacadeForm[] SELECTABLE = {
        FacadeForm.FULL, FacadeForm.SLAB, FacadeForm.STAIRS,
        FacadeForm.FENCE, FacadeForm.FENCE_GATE, FacadeForm.WALL,
        FacadeForm.CHAIN, FacadeForm.BARS, FacadeForm.TRAPDOOR,
        FacadeForm.PRESSURE_PLATE, FacadeForm.BUTTON, FacadeForm.DOOR
    };
    private static final String[] TRIGGER_LABELS = {
        "mappet.gui.facade.trigger_place", "mappet.gui.facade.trigger_break",
        "mappet.gui.facade.trigger_interact", "mappet.gui.facade.trigger_click",
        "mappet.gui.facade.trigger_edit"
    };

    private static final int MIN_CONTENT_WIDTH = 920;

    private CustomBlockData data;
    private boolean loading;
    private boolean initialized;
    private boolean selectionPinned;
    private int contentWidth;
    private int scrollOffset;
    private boolean draggingScrollbar;
    private int scrollGrabOffset;
    private int scrollbarX;
    private int scrollbarY;
    private int scrollbarW;
    private int scrollbarH;
    private int scrollbarThumbW;
    private int scrollbarThumbX;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private Identifier selectedTexture;
    private BlockState selectedState = Blocks.AIR.getDefaultState();
    private String selectedBlockId = "";
    private Identifier selectedSound;
    private FacadeForm selectedForm = FacadeForm.FULL;

    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;
    private final GuiFacadeTextureElement materialPreview;
    private final GuiFacadeCubeElement cube;

    private final GuiElement frame;
    private final GuiElement leftBox;
    private final GuiElement right;
    private final GuiElement eventsBox;
    private final GuiElement materialRow;
    private final GuiElement materialButtonsRow;
    private final GuiElement sourceTop;
    private final GuiElement sourceBottom;

    private final GuiLabel titleLabel;
    private final GuiLabel materialHeader;
    private final GuiLabel materialNameLabel;
    private final GuiLabel materialIdLabel;
    private final GuiLabel sourceHeader;
    private final GuiLabel soundHeader;
    private final GuiLabel eventsHeader;
    private final GuiLabel hitboxHeader;
    private final GuiLabel hitboxPos1Label;
    private final GuiLabel hitboxPos2Label;
    private final GuiLabel[] triggerLabels = new GuiLabel[TRIGGER_LABELS.length];
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_LABELS.length];

    private final GuiIconElement closeIcon;
    private final GuiIconElement playButton;
    private final GuiButtonElement formButton;
    private final GuiButtonElement textureButton;
    private final GuiButtonElement clearButton;
    private final GuiButtonElement soundButton;
    private final GuiButtonElement applyButton;
    private final GuiButtonElement applyAllButton;
    private final GuiButtonElement doneButton;
    private final GuiButtonElement[] sourceButtons = new GuiButtonElement[6];
    private final GuiToggleElement lockToggle;
    private final GuiToggleElement rotateToggle;
    private final GuiToggleElement hitboxToggle;
    private final GuiToggleElement collidableToggle;
    private final GuiVecPosElement hitboxPos1;
    private final GuiVecPosElement hitboxPos2;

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

        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            button -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));

        this.clearButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"),
            button -> this.clearFace());

        this.formButton = new GuiButtonElement(mc, this.formButtonLabel(FacadeForm.FULL),
            button -> this.openFormMenu());
        this.formButton.tooltip(IKey.lang("mappet.gui.facade.form_tooltip"));

        this.lockToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.locked"), button -> {
            if (this.data != null && !this.loading)
            {
                this.data.locked = button.isToggled();
            }
        });
        this.lockToggle.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));

        this.rotateToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.rotate_by_view"), button -> {
            if (this.data != null && !this.loading)
            {
                this.data.rotateByView = button.isToggled();
            }
        });
        this.rotateToggle.tooltip(IKey.lang("mappet.gui.facade.rotate_by_view_tooltip"));

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"), button -> {
            if (this.data != null && !this.loading)
            {
                this.data.customHitbox = button.isToggled();
            }
        });
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));
        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.collidable"), button -> {
            if (this.data != null && !this.loading)
            {
                this.data.collidable = button.isToggled();
            }
        });
        this.collidableToggle.tooltip(IKey.lang("mappet.gui.facade.collidable_tooltip"));

        this.hitboxPos1 = new GuiVecPosElement(mc, pos -> {
            if (this.data != null && !this.loading)
            {
                this.data.hitboxPos1 = clamp(pos);
            }
        });
        this.hitboxPos2 = new GuiVecPosElement(mc, pos -> {
            if (this.data != null && !this.loading)
            {
                this.data.hitboxPos2 = clamp(pos);
            }
        });
        this.sanitizeHitbox(this.hitboxPos1);
        this.sanitizeHitbox(this.hitboxPos2);

        this.soundButton = new GuiButtonElement(mc, this.soundSectionLabel(), button -> this.openSoundOverlay());
        this.soundButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));

        this.playButton = new GuiIconElement(mc, Icons.PLAY, button -> this.playSelectedSound());
        this.playButton.tooltip(IKey.lang("mappet.gui.facade.sound_play_tooltip"));

        this.applyButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            button -> this.applyCurrentFace());
        this.applyAllButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            button -> this.applyAll());
        this.doneButton = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeDashboard());

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.blocks.editor_title")).color(0xffffff);
        this.materialHeader = Elements.label(IKey.str(""));
        this.materialHeader.background(headerBackground);
        this.sourceHeader = Elements.label(IKey.lang("mappet.gui.facade.source_area"));
        this.sourceHeader.background(headerBackground);
        this.soundHeader = Elements.label(IKey.lang("mappet.gui.facade.sound_section"));
        this.soundHeader.background(headerBackground);
        this.materialNameLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.materialIdLabel = Elements.label(IKey.str("")).color(0x999999);
        this.eventsHeader = Elements.label(IKey.lang("mappet.gui.facade.events_section"));
        this.eventsHeader.background(headerBackground);
        this.hitboxHeader = Elements.label(IKey.lang("mappet.gui.facade.hitbox_section"));
        this.hitboxHeader.background(headerBackground);
        this.hitboxPos1Label = Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos1")).color(0xcccccc);
        this.hitboxPos2Label = Elements.label(IKey.lang("mappet.gui.facade.hitbox_pos2")).color(0xcccccc);

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerLabels[i] = Elements.label(IKey.lang(TRIGGER_LABELS[i])).color(0xcccccc);
            this.triggerElements[i] = new GuiTriggerElement(mc);
        }

        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, button -> this.closeDashboard());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));

        this.frame = new GuiElement(mc);
        this.leftBox = new GuiElement(mc);
        this.right = new GuiElement(mc);
        this.eventsBox = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
        this.materialButtonsRow = new GuiElement(mc);
        this.sourceTop = new GuiElement(mc);
        this.sourceBottom = new GuiElement(mc);

        for (Direction side : TOP_SIDES)
        {
            this.sourceTop.add(this.createSourceButton(side));
        }

        for (Direction side : BOTTOM_SIDES)
        {
            this.sourceBottom.add(this.createSourceButton(side));
        }

        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel, this.materialIdLabel);
        this.materialButtonsRow.add(this.textureButton, this.clearButton);

        this.right.add(this.formButton, this.materialHeader, this.materialRow, this.materialButtonsRow,
            this.sourceHeader, this.sourceTop, this.sourceBottom, this.soundHeader, this.soundButton,
            this.playButton, this.lockToggle, this.rotateToggle);
        this.eventsBox.add(this.eventsHeader);

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.eventsBox.add(this.triggerLabels[i], this.triggerElements[i]);
        }

        this.eventsBox.add(this.hitboxHeader, this.hitboxToggle, this.collidableToggle,
            this.hitboxPos1Label, this.hitboxPos1, this.hitboxPos2Label, this.hitboxPos2);
        this.leftBox.add(this.cube);
        this.frame.add(this.titleLabel, this.closeIcon, this.leftBox, this.right, this.eventsBox,
            this.applyButton, this.applyAllButton, this.doneButton);
        this.add(this.frame);
        this.setVisible(false);
    }

    public CustomBlockData getData()
    {
        return this.data;
    }

    public void setData(CustomBlockData data, boolean allowed)
    {
        this.data = data;
        this.setVisible(data != null);
        this.setEnabled(data != null && allowed);

        if (data == null)
        {
            return;
        }

        this.loading = true;
        this.scrollOffset = 0;
        this.draggingScrollbar = false;
        this.initialized = false;
        this.selectionPinned = false;
        this.targetSide = Direction.NORTH;
        this.selectedForm = selectableForm(FacadeForm.byName(data.form == null ? "full" : data.form));
        this.selectedSound = data.sound == null || data.sound.isEmpty() ? null : Identifier.tryParse(data.sound);

        this.lockToggle.toggled(data.locked);
        this.rotateToggle.toggled(data.rotateByView);
        this.hitboxToggle.toggled(data.customHitbox);
        this.collidableToggle.toggled(data.collidable);
        this.hitboxPos1.set(clamp(data.hitboxPos1));
        this.hitboxPos2.set(clamp(data.hitboxPos2));

        this.triggerElements[0].set(data.triggerPlace);
        this.triggerElements[1].set(data.triggerBreak);
        this.triggerElements[2].set(data.triggerInteract);
        this.triggerElements[3].set(data.triggerClick);
        this.triggerElements[4].set(data.triggerEdit);

        this.updateFormButton();
        this.updateSoundButton();
        this.updateTitle();
        this.cube.setSelected(this.targetSide);
        this.cube.invalidate();
        this.loadTargetFace();
        this.loading = false;

        if (this.area.w > 0 && this.area.h > 0)
        {
            this.layout();
            this.frame.resize();
        }
    }

    private void updateTitle()
    {
        String name = this.data == null || this.data.name == null || this.data.name.isEmpty()
            ? (this.data == null ? "" : this.data.getId()) : this.data.name;

        this.titleLabel.label = IKey.format("mappet.gui.blocks.editor_title_named", name);
    }

    private void closeDashboard()
    {
        if (this.mc.currentScreen instanceof mchorse.mclib.client.gui.framework.GuiBase base)
        {
            base.closeThisScreen();
        }
        else if (this.mc.currentScreen != null)
        {
            this.mc.currentScreen.close();
        }
    }

    private static Vec3d clamp(Vec3d pos)
    {
        return new Vec3d(Math.max(0D, Math.min(1D, pos.x)),
            Math.max(0D, Math.min(1D, pos.y)),
            Math.max(0D, Math.min(1D, pos.z)));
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

    private GuiButtonElement createSourceButton(Direction side)
    {
        GuiButtonElement button = new GuiButtonElement(this.mc,
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        this.sourceButtons[side.getId()] = button;

        return button;
    }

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

    private IKey soundSectionLabel()
    {
        return this.selectedSound == null
            ? IKey.lang("mappet.gui.facade.sound.auto")
            : IKey.str(this.selectedSound.toString());
    }

    private void updateSoundButton()
    {
        this.soundButton.label = this.soundSectionLabel();
    }

    private String faceName(Direction side)
    {
        return I18n.translate("mappet.direction." + side.getName());
    }

    private String capitalize(String text)
    {
        if (text == null || text.isEmpty())
        {
            return text;
        }

        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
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
            return BlockFacade.template(BlockFacade.buildState(this.selectedForm, Direction.NORTH, BlockHalf.BOTTOM));
        }
        catch (Exception ignored)
        {
            return Blocks.STONE.getDefaultState();
        }
    }

    private List<GuiFacadeCubeElement.PreviewPart> previewParts()
    {
        FacadeForm form = selectableForm(this.selectedForm);

        if (form == FacadeForm.DOOR)
        {
            try
            {
                BlockState lowerFacade = BlockFacade.buildState(FacadeForm.DOOR, Direction.NORTH, BlockHalf.BOTTOM);
                BlockState lowerTemplate = BlockFacade.template(
                    lowerFacade.with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.LOWER));
                BlockState upperTemplate = BlockFacade.template(
                    lowerFacade.with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));

                return List.of(
                    new GuiFacadeCubeElement.PreviewPart(lowerTemplate, -0.5F, this::getPreviewFaceData, true, true),
                    new GuiFacadeCubeElement.PreviewPart(upperTemplate, 0.5F, this::getPreviewFaceData, true, true)
                );
            }
            catch (Exception ignored)
            {
            }
        }

        return List.of(new GuiFacadeCubeElement.PreviewPart(this.previewTemplateState(), 0F,
            this::getPreviewFaceData, form != FacadeForm.FULL, true));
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

        return new TileFacade.FaceRenderData(Blocks.STONE.getDefaultState(), null, side);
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
        this.cube.setSelected(this.targetSide);
        this.updateMaterialHeader();
        this.refreshMaterial();
    }

    private void updateMaterialHeader()
    {
        this.materialHeader.label = IKey.str(I18n.translate("mappet.gui.facade.material_face",
            this.capitalize(this.faceName(this.targetSide))));
    }

    private void refreshMaterial()
    {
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
        this.loading = false;
        this.materialPreview.invalidate();
        this.materialNameLabel.label = IKey.str(this.materialName());
        this.materialIdLabel.label = IKey.str(this.selectedTexture != null
            ? this.selectedTexture.toString()
            : this.selectedState.isAir() ? "" : String.valueOf(Registries.BLOCK.getId(this.selectedState.getBlock())));
        this.updateSourceButtons();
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
            button.color(selected ? primary : 0x555555);
            button.textColor(selected ? 0xffffff : 0xbfbfbf, true);
        }
    }

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.cube.setSelected(side);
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
        if (this.loading || stack == null)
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

        if (block == Blocks.AIR || block instanceof IFacadeBlock)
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
        GuiBlockTextureOverlayPanel overlay = new GuiBlockTextureOverlayPanel(MinecraftClient.getInstance(),
            texture -> {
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

    private void clearFace()
    {
        if (this.data == null)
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
        this.selectionPinned = true;
        this.writeFace(this.targetSide, this.selectedTexture, this.selectedState, this.selectedBlockId, this.sourceFace);
        this.cube.invalidate();
    }

    private void applyAll()
    {
        for (Direction side : Direction.values())
        {
            this.writeFace(side, this.selectedTexture, this.selectedState, this.selectedBlockId, this.sourceFace);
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

    private void openFormMenu()
    {
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(this.mc).shadow();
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

        this.selectedForm = selectableForm(form);

        if (this.data != null)
        {
            this.data.form = this.selectedForm.asString();
        }

        this.updateFormButton();
        this.cube.invalidate();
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

        if (this.data != null)
        {
            this.data.sound = sound == null ? "" : sound.toString();
        }

        this.soundButton.label = this.soundSectionLabel();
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

    private int maxScroll()
    {
        return Math.max(0, this.contentWidth - this.area.w);
    }

    private void clampScroll()
    {
        this.scrollOffset = Math.max(0, Math.min(this.maxScroll(), this.scrollOffset));
    }

    @Override
    public void resize()
    {
        super.resize();
        this.contentWidth = Math.max(this.area.w, MIN_CONTENT_WIDTH);
        this.clampScroll();

        if (this.frame != null)
        {
            this.layout();
            this.frame.resize();
        }
    }

    /** Same geometry as the fullscreen texture block editor. */
    private void layout()
    {
        this.contentWidth = Math.max(this.area.w, MIN_CONTENT_WIDTH);
        this.clampScroll();

        int panelW = this.contentWidth;
        int panelH = Math.max(220, this.area.h);
        int pad = 10;
        int gap = 10;
        int bodyY = 24;
        int footerY = panelH - 27;
        int bodyH = Math.max(120, footerY - bodyY - 6);
        int innerW = panelW - pad * 2;
        int columnsW = innerW - gap * 2;
        int leftW = Math.max(120, Math.round(columnsW * 0.35F));
        int rightW = Math.max(150, Math.round(columnsW * 0.32F));
        int eventsW = Math.max(140, columnsW - leftW - rightW);

        this.frame.flex().relative(this).xy(-this.scrollOffset, 0).wh(panelW, panelH);

        this.titleLabel.flex().relative(this.frame).xy(pad, 7).w(panelW - 60).h(9);
        this.closeIcon.flex().relative(this.frame).x(1F, -pad - 16).y(5).wh(16, 16);

        this.leftBox.flex().relative(this.frame).xy(pad, bodyY).wh(leftW, bodyH);
        this.right.flex().relative(this.frame).xy(pad + leftW + gap, bodyY).wh(rightW, bodyH);
        this.eventsBox.flex().relative(this.frame).xy(pad + leftW + rightW + gap * 2, bodyY).wh(eventsW, bodyH);

        this.cube.flex().relative(this.leftBox).xy(8, 8).w(1F, -16).h(1F, -16);

        this.formButton.flex().relative(this.right).xy(0, 0).w(1F).h(20);
        this.materialHeader.flex().relative(this.right).xy(0, 25).w(1F).h(9);
        this.materialRow.flex().relative(this.right).xy(0, 39).w(1F).h(24);
        this.blockSlot.flex().relative(this.materialRow).xy(0, 0).wh(24, 24);
        this.materialPreview.flex().relative(this.materialRow).xy(28, 0).wh(24, 24);
        this.materialNameLabel.flex().relative(this.materialRow).xy(58, 2).w(1F, -58).h(9);
        this.materialIdLabel.flex().relative(this.materialRow).xy(58, 13).w(1F, -58).h(9);
        this.materialButtonsRow.flex().relative(this.right).xy(0, 67).w(1F).h(20);
        this.textureButton.flex().relative(this.materialButtonsRow).xy(0, 0).w(0.56F, -2).h(20);
        this.clearButton.flex().relative(this.materialButtonsRow).x(0.56F, 2).y(0).w(0.44F, -2).h(20);

        this.sourceHeader.flex().relative(this.right).xy(0, 94).w(1F).h(9);
        this.sourceTop.flex().relative(this.right).xy(0, 108).w(1F).h(20);
        this.sourceBottom.flex().relative(this.right).xy(0, 131).w(1F).h(20);
        this.layoutRowButtons(TOP_SIDES, this.sourceTop);
        this.layoutRowButtons(BOTTOM_SIDES, this.sourceBottom);

        this.soundHeader.flex().relative(this.right).xy(0, 159).w(1F).h(9);
        this.soundButton.flex().relative(this.right).xy(0, 173).w(1F, -24).h(20);
        this.playButton.flex().relative(this.right).x(1F, -20).y(173).wh(20, 20);
        this.lockToggle.flex().relative(this.right).xy(0, 199).w(1F).h(14);
        this.rotateToggle.flex().relative(this.right).xy(0, 219).w(1F).h(14);

        this.eventsHeader.flex().relative(this.eventsBox).xy(0, 0).w(1F).h(10);

        int y = 14;

        for (int i = 0; i < TRIGGER_LABELS.length; i++)
        {
            this.triggerLabels[i].flex().relative(this.eventsBox).xy(0, y).w(1F).h(9);
            this.triggerElements[i].flex().relative(this.eventsBox).xy(0, y + 10).w(1F).h(20);
            y += 30;
        }

        y += 2;
        this.hitboxHeader.flex().relative(this.eventsBox).xy(0, y).w(1F).h(10);
        this.hitboxToggle.flex().relative(this.eventsBox).xy(0, y + 12).w(1F).h(14);
        this.collidableToggle.flex().relative(this.eventsBox).xy(0, y + 29).w(1F).h(14);
        this.hitboxPos1Label.flex().relative(this.eventsBox).xy(0, y + 47).w(1F).h(9);
        this.hitboxPos1.flex().relative(this.eventsBox).xy(0, y + 58).w(1F).h(20);
        this.hitboxPos2Label.flex().relative(this.eventsBox).xy(0, y + 81).w(1F).h(9);
        this.hitboxPos2.flex().relative(this.eventsBox).xy(0, y + 92).w(1F).h(20);

        int doneW = Math.max(70, Math.min(100, Math.round(innerW * 0.18F)));
        int footerGap = 6;
        int applyW = Math.max(50, (innerW - doneW - footerGap * 2) / 2);

        this.applyButton.flex().relative(this.frame).xy(pad, footerY).wh(applyW, 20);
        this.applyAllButton.flex().relative(this.frame).xy(pad + applyW + footerGap, footerY).wh(applyW, 20);
        this.doneButton.flex().relative(this.frame).xy(pad + innerW - doneW, footerY).wh(doneW, 20);
    }

    private void layoutRowButtons(Direction[] sides, GuiElement row)
    {
        for (int i = 0; i < sides.length; i++)
        {
            GuiButtonElement button = this.sourceButtons[sides[i].getId()];

            button.flex().relative(row).x(i / 3F).y(0).w(1F / 3F, i == 2 ? 0 : -4).h(1F);
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.data == null || !this.area.isInside(context))
        {
            return false;
        }

        this.updateScrollbarMetrics();

        if (this.maxScroll() > 0 && this.isOverScrollbar(context.mouseX, context.mouseY))
        {
            this.draggingScrollbar = true;

            if (context.mouseX >= this.scrollbarThumbX
                && context.mouseX <= this.scrollbarThumbX + this.scrollbarThumbW)
            {
                this.scrollGrabOffset = context.mouseX - this.scrollbarThumbX;
            }
            else
            {
                this.scrollGrabOffset = this.scrollbarThumbW / 2;
                this.updateScrollbarDrag(context.mouseX);
            }

            return true;
        }

        return super.mouseClicked(context);
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        if (this.draggingScrollbar)
        {
            this.draggingScrollbar = false;
            return;
        }

        super.mouseReleased(context);
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (this.data == null || !this.area.isInside(context))
        {
            return false;
        }

        if (super.mouseScrolled(context))
        {
            return true;
        }

        if (this.maxScroll() > 0 && context.mouseWheel != 0)
        {
            this.scrollOffset -= context.mouseWheel * 40;
            this.clampScroll();
            this.layout();
            this.frame.resize();

            return true;
        }

        return false;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.data == null)
        {
            return;
        }

        if (this.draggingScrollbar)
        {
            int mouseX = GuiBase.getCurrent() != null ? GuiBase.getCurrent().mouseX : context.mouseX;

            if (org.lwjgl.glfw.GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(),
                org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS)
            {
                this.updateScrollbarDrag(mouseX);
            }
            else
            {
                this.draggingScrollbar = false;
            }
        }

        if (this.cube.isDragging())
        {
            GuiContext current = GuiBase.getCurrent();

            if (current != null)
            {
                this.cube.drag(current.mouseX, current.mouseY);
            }
        }

        this.updateScrollbarMetrics();
        context.drawContext.enableScissor(this.area.x, this.area.y,
            this.area.x + this.area.w, this.area.y + this.area.h);
        this.drawPanel(context);
        super.draw(context);
        context.drawContext.disableScissor();
        this.drawScrollbar(context);
    }

    private void updateScrollbarMetrics()
    {
        int max = this.maxScroll();

        this.scrollbarX = this.area.x;
        this.scrollbarY = this.area.y + this.area.h - 7;
        this.scrollbarW = this.area.w;
        this.scrollbarH = 6;
        this.scrollbarThumbW = max <= 0 ? this.area.w
            : Math.max(28, Math.round(this.area.w * (this.area.w / (float) this.contentWidth)));
        this.scrollbarThumbX = max <= 0 ? this.area.x
            : this.area.x + Math.round((this.area.w - this.scrollbarThumbW) * (this.scrollOffset / (float) max));
    }

    private boolean isOverScrollbar(int mouseX, int mouseY)
    {
        return mouseX >= this.scrollbarX && mouseX <= this.scrollbarX + this.scrollbarW
            && mouseY >= this.scrollbarY && mouseY <= this.scrollbarY + this.scrollbarH + 2;
    }

    private void updateScrollbarDrag(int mouseX)
    {
        int max = this.maxScroll();
        int thumbMax = this.area.w - this.scrollbarThumbW;

        if (max <= 0 || thumbMax <= 0)
        {
            this.draggingScrollbar = false;
            return;
        }

        int thumb = Math.max(0, Math.min(thumbMax, mouseX - this.scrollGrabOffset - this.area.x));
        int newOffset = (int) Math.round((double) thumb / thumbMax * max);

        if (newOffset != this.scrollOffset)
        {
            this.scrollOffset = newOffset;
            this.layout();
            this.frame.resize();
        }
    }

    private void drawScrollbar(GuiContext context)
    {
        if (this.maxScroll() <= 0)
        {
            return;
        }

        context.drawContext.fill(this.scrollbarX, this.scrollbarY,
            this.scrollbarX + this.scrollbarW, this.scrollbarY + this.scrollbarH, 0x99101010);
        context.drawContext.fill(this.scrollbarThumbX, this.scrollbarY,
            this.scrollbarThumbX + this.scrollbarThumbW, this.scrollbarY + this.scrollbarH,
            0xff000000 | (McLib.primaryColor.get() & 0xffffff));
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

        int lx = this.leftBox.area.x;
        int ly = this.leftBox.area.y;
        int lw = this.leftBox.area.w;
        int lh = this.leftBox.area.h;

        if (lw > 0 && lh > 0)
        {
            context.drawContext.fill(lx, ly, lx + lw, ly + lh, 0xff080808);
            GuiFacadeUi.border(context.drawContext, lx, ly, lw, lh, 1, 0xff262626);
        }
    }
}
