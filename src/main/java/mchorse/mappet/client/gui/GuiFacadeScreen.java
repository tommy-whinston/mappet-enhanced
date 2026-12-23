package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.gui.elements.GuiFacadeCubeElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.client.gui.elements.GuiFacadeUi;
import mchorse.mappet.client.gui.triggers.GuiTriggerElement;
import mchorse.mappet.client.gui.utils.GuiVecPosElement;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.utils.NBTUtils;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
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
import mchorse.mclib.client.gui.framework.elements.input.GuiTexturePicker;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.resources.RLUtils;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Texture Block editor in the regular Mappet/McLib style: a draggable 3D cube
 * preview on the left (click a face to select it) and a compact form on the
 * right.
 */
public class GuiFacadeScreen extends GuiBase
{
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final Direction[] TOP_SIDES = {Direction.UP, Direction.DOWN, Direction.NORTH};
    private static final Direction[] BOTTOM_SIDES = {Direction.SOUTH, Direction.WEST, Direction.EAST};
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

    private final PacketEditFacade message;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private BlockState selectedState = Blocks.STONE.getDefaultState();
    private Identifier selectedTexture;
    private FacadeForm selectedForm = FacadeForm.FULL;
    private Identifier selectedSound;
    private Direction selectedFacing = Direction.NORTH;
    private BlockHalf selectedHalf = BlockHalf.BOTTOM;

    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;
    private final GuiFacadeTextureElement materialPreview;
    private final GuiFacadeCubeElement cube;
    private GuiTexturePicker texturePicker;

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
    private final GuiLabel[] triggerLabels = new GuiLabel[TRIGGER_KEYS.length];
    private final GuiTriggerElement[] triggerElements = new GuiTriggerElement[TRIGGER_KEYS.length];
    private final Trigger[] facadeTriggers = {
        new Trigger(), new Trigger(), new Trigger(), new Trigger(), new Trigger()
    };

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

        this.targetSide = this.message.targetSide == null ? Direction.NORTH : this.message.targetSide;

        MinecraftClient mc = MinecraftClient.getInstance();
        String sound = this.message.tag.getString("Sound");

        this.selectedSound = sound.isEmpty() ? null : Identifier.tryParse(sound);

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        /* The picker is a popup owned by the slot. Keep it closed initially and use one stable size. */
        this.inventory.flex().wh(220, 150);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));

        this.materialPreview = new GuiFacadeTextureElement(mc, () -> this.selectedState,
            () -> this.selectedTexture, () -> this.sourceFace);

        this.cube = new GuiFacadeCubeElement(mc, this::selectPreviewFace, this::previewParts);
        this.cube.focusInitial(this.targetSide);

        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            button -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));

        this.clearButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"),
            button -> this.clearCurrentFace());

        this.formButton = new GuiButtonElement(mc, this.formButtonLabel(FacadeForm.FULL),
            button -> this.openFormMenu());
        this.formButton.tooltip(IKey.lang("mappet.gui.facade.form_tooltip"));

        this.lockToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.locked"),
            button -> this.applyLocked(button.isToggled()));
        this.lockToggle.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));
        this.lockToggle.toggled(this.message.tag.getBoolean("Locked"));

        this.rotateToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.rotate_by_view"),
            button -> this.applyRotateByView(button.isToggled()));
        this.rotateToggle.tooltip(IKey.lang("mappet.gui.facade.rotate_by_view_tooltip"));
        this.rotateToggle.toggled(this.message.tag.getBoolean("RotateByView"));

        this.hitboxToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.hitbox_custom"),
            button -> this.onSettingsChanged());
        this.hitboxToggle.tooltip(IKey.lang("mappet.gui.facade.hitbox_custom_tooltip"));
        this.collidableToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.collidable"),
            button -> this.onSettingsChanged());
        this.collidableToggle.tooltip(IKey.lang("mappet.gui.facade.collidable_tooltip"));
        this.hitboxPos1 = new GuiVecPosElement(mc, pos -> this.onSettingsChanged());
        this.hitboxPos2 = new GuiVecPosElement(mc, pos -> this.onSettingsChanged());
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
        this.doneButton = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen());

        int headerBackground = 0x88000000 | (McLib.primaryColor.get() & 0xffffff);

        this.titleLabel = Elements.label(IKey.lang("mappet.gui.facade.title")).color(0xffffff);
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

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            this.triggerLabels[i] = Elements.label(IKey.lang(TRIGGER_LABELS[i])).color(0xcccccc);
            this.triggerElements[i] = new GuiTriggerElement(mc, this.facadeTriggers[i]);
            this.triggerElements[i].onClose(this::onSettingsChanged);
        }

        this.closeIcon = new GuiIconElement(mc, Icons.CLOSE, button -> this.closeScreen());
        this.closeIcon.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));

        this.frame = new GuiElement(mc);
        this.leftBox = new GuiElement(mc);
        this.right = new GuiElement(mc);
        this.eventsBox = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
        this.materialButtonsRow = new GuiElement(mc);
        this.sourceTop = new GuiElement(mc);
        this.sourceBottom = new GuiElement(mc);

        for (int i = 0; i < TOP_SIDES.length; i++)
        {
            this.sourceTop.add(this.createSourceButton(TOP_SIDES[i]));
        }

        for (int i = 0; i < BOTTOM_SIDES.length; i++)
        {
            this.sourceBottom.add(this.createSourceButton(BOTTOM_SIDES[i]));
        }

        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel, this.materialIdLabel);
        this.materialButtonsRow.add(this.textureButton, this.clearButton);

        this.right.add(this.formButton, this.materialHeader, this.materialRow, this.materialButtonsRow,
            this.sourceHeader, this.sourceTop, this.sourceBottom, this.soundHeader, this.soundButton,
            this.playButton, this.lockToggle, this.rotateToggle);
        this.eventsBox.add(this.eventsHeader);

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            this.eventsBox.add(this.triggerLabels[i], this.triggerElements[i]);
        }

        this.eventsBox.add(this.hitboxHeader, this.hitboxToggle, this.collidableToggle,
            this.hitboxPos1Label, this.hitboxPos1, this.hitboxPos2Label, this.hitboxPos2);
        this.leftBox.add(this.cube);
        this.frame.add(this.titleLabel, this.closeIcon, this.leftBox, this.right, this.eventsBox,
            this.applyButton, this.applyAllButton, this.doneButton);
        this.root.add(this.frame);

        this.loadShape();
        this.loadTargetFace();
        this.loadSettingsFromTag();
        this.layout();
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
        GuiButtonElement button = new GuiButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        this.sourceButtons[side.getId()] = button;

        return button;
    }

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
        this.updateRotateToggle();
    }

    private void loadSettingsFromTag()
    {
        this.loadingSettings = true;

        NbtCompound tag = this.message.tag;
        Vec3d pos1 = NBTUtils.vec3dFrom(tag.get("HitboxPos1"));
        Vec3d pos2 = NBTUtils.vec3dFrom(tag.get("HitboxPos2"));

        this.hitboxToggle.toggled(tag.getBoolean("CustomHitbox"));
        this.collidableToggle.toggled(!tag.contains("Collidable") || tag.getBoolean("Collidable"));
        this.hitboxPos1.set(this.sanitizeHitboxPoint(pos1, 0D));
        this.hitboxPos2.set(this.sanitizeHitboxPoint(pos2, 1D));

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            this.facadeTriggers[i].deserializeNBT(tag.getCompound(TRIGGER_KEYS[i]));
            this.triggerElements[i].set(this.facadeTriggers[i]);
        }

        this.loadingSettings = false;
    }

    private Vec3d sanitizeHitboxPoint(Vec3d point, double fallback)
    {
        if (point == null)
        {
            return new Vec3d(fallback, fallback, fallback);
        }

        return new Vec3d(Math.max(0D, Math.min(1D, point.x)),
            Math.max(0D, Math.min(1D, point.y)),
            Math.max(0D, Math.min(1D, point.z)));
    }

    private void writeSettingsToTag()
    {
        NbtCompound tag = this.message.tag;

        tag.putBoolean("CustomHitbox", this.hitboxToggle.isToggled());
        tag.putBoolean("Collidable", this.collidableToggle.isToggled());
        tag.put("HitboxPos1", NBTUtils.vec3dTo(this.hitboxPos1.get()));
        tag.put("HitboxPos2", NBTUtils.vec3dTo(this.hitboxPos2.get()));

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
        {
            tag.put(TRIGGER_KEYS[i], this.facadeTriggers[i].serializeNBT());
        }
    }

    private void onSettingsChanged()
    {
        if (this.loadingSettings)
        {
            return;
        }

        this.syncPreview();
    }

    private Direction horizontalByName(String name)
    {
        if (name == null || name.isEmpty())
        {
            return null;
        }

        for (Direction direction : HORIZONTAL)
        {
            if (direction.getName().equals(name))
            {
                return direction;
            }
        }

        return null;
    }

    /** Top and double slabs are not offered in the editor; existing ones display as a slab. */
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

    private String soundDisplayName()
    {
        return this.selectedSound == null
            ? I18n.translate("mappet.gui.facade.sound.auto")
            : this.selectedSound.toString();
    }

    private void setStatus(String text)
    {
        /* Action feedback is intentionally only visual (selected state/labels). */
    }

    private void updateMaterialHeader()
    {
        this.materialHeader.label = IKey.str(I18n.translate("mappet.gui.facade.material_face",
            this.capitalize(this.faceName(this.targetSide))));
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
        this.updateRotateToggle();

        Direction view = mc.player == null ? null : mc.player.getHorizontalFacing();

        if (selected.usesFacing() && (old == null || !old.usesFacing() || this.rotateToggle.isToggled()))
        {
            if (view != null)
            {
                this.selectedFacing = view;
                this.selectedHalf = BlockHalf.BOTTOM;
            }
        }

        if (this.rotateToggle.isToggled() && view != null && old != selected && !selected.usesFacing())
        {
            this.message.form = selected;
            this.message.facing = this.selectedFacing;
            this.message.half = this.selectedHalf;
            this.rotateFaceDataByView(view.getOpposite());
        }
        else
        {
            this.updateShape();
        }

        this.setStatus(I18n.translate("mappet.gui.facade.form_changed",
            I18n.translate("mappet.gui.facade.form." + selectableForm(selected).asString())));
    }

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
                        upperEdited ? this::getPartnerFaceData : this::getTargetFaceData, true, !upperEdited),
                    new GuiFacadeCubeElement.PreviewPart(upperTemplate, 0.5F,
                        upperEdited ? this::getTargetFaceData : this::getPartnerFaceData, true, upperEdited)
                );
            }
            catch (Exception ignored)
            {
                return List.of(new GuiFacadeCubeElement.PreviewPart(Blocks.STONE.getDefaultState(), 0F,
                    this::getTargetFaceData, false, true));
            }
        }

        return List.of(new GuiFacadeCubeElement.PreviewPart(this.previewTemplateState(), 0F,
            this::getTargetFaceData, this.selectedForm != FacadeForm.FULL, true));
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

    private void updateShape()
    {
        this.message.form = this.selectedForm;
        this.message.facing = this.selectedFacing;
        this.message.half = this.selectedHalf;
        this.cube.invalidate();
        this.syncPreview();
    }

    private void applyLocked(boolean locked)
    {
        this.lockToggle.toggled(locked);
        this.message.tag.putBoolean("Locked", locked);
        this.syncPreview();
        this.setStatus(I18n.translate(locked ? "mappet.gui.facade.locked_on" : "mappet.gui.facade.locked_off"));
    }

    private void applyRotateByView(boolean enabled)
    {
        this.message.tag.putBoolean("RotateByView", enabled);

        if (!enabled)
        {
            this.syncPreview();
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            Direction look = mc.player.getHorizontalFacing();

            if (!this.selectedForm.usesFacing())
            {
                this.rotateFaceDataByView(look.getOpposite());
                return;
            }

            this.selectedFacing = look;
            this.updateShape();
        }
        else
        {
            this.syncPreview();
        }
    }

    /** Rotates the four horizontal face materials of a form without a facing state to the target side. */
    private void rotateFaceDataByView(Direction target)
    {
        Direction current = this.selectedFacing != null && this.selectedFacing.getAxis().isHorizontal()
            ? this.selectedFacing : Direction.NORTH;
        int from = 0;
        int to = 0;

        for (int i = 0; i < HORIZONTAL.length; i++)
        {
            if (HORIZONTAL[i] == current)
            {
                from = i;
            }

            if (HORIZONTAL[i] == target)
            {
                to = i;
            }
        }

        int steps = (to - from + HORIZONTAL.length) % HORIZONTAL.length;
        NbtCompound old = this.message.tag;

        this.message.facing = target;
        this.selectedFacing = target;

        if (steps != 0)
        {
            NbtCompound rotated = old.copy();

            for (int i = 0; i < HORIZONTAL.length; i++)
            {
                Direction fromSide = HORIZONTAL[i];
                Direction toSide = HORIZONTAL[(i + steps) % HORIZONTAL.length];

                if (old.contains(fromSide.getName()))
                {
                    rotated.put(toSide.getName(), old.getCompound(fromSide.getName()).copy());
                }
            }

            rotated.putString("Facing", target.getName());
            this.message.tag = rotated;
        }
        else
        {
            old.putString("Facing", target.getName());
        }

        this.cube.invalidate();
        this.syncPreview();
        this.loadTargetFace();
    }

    private void updateRotateToggle()
    {
        this.rotateToggle.setEnabled(true);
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
        this.rotateToggle.toggled(partnerTag.getBoolean("RotateByView"));

        String sound = partnerTag.getString("Sound");

        this.selectedSound = sound.isEmpty() ? null : Identifier.tryParse(sound);
        this.soundButton.label = this.soundSectionLabel();
        this.loadSettingsFromTag();

        return true;
    }

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.cube.setSelected(side);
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
        this.setStatus(I18n.translate("mappet.gui.facade.block_selected", this.blockName()));
    }

    private void resetBlockSlot()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() || this.selectedTexture != null
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
    }

    private void openTexturePicker()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (this.texturePicker == null)
        {
            this.texturePicker = new GuiTexturePicker(mc, this::selectTexture);
            this.texturePicker.flex().relative(this.viewport).xy(0.5F, 0.5F).wh(0.62F, 0.78F).anchor(0.5F, 0.5F);
        }

        if (!this.texturePicker.hasParent())
        {
            this.root.add(this.texturePicker);
            this.root.resize();
        }

        this.texturePicker.fill(this.selectedTexture == null ? null : RLUtils.create(this.selectedTexture.toString()));
        this.texturePicker.resize();
    }

    private void selectTexture(mchorse.mclib.utils.resources.ResourceLocation location)
    {
        if (location == null)
        {
            return;
        }

        Identifier texture = location.toIdentifier();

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
        this.updateMaterialHeader();
        this.refreshMaterial();
    }

    private void refreshMaterial()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() || this.selectedTexture != null
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.materialPreview.invalidate();
        this.materialNameLabel.label = IKey.str(this.blockName());
        this.materialIdLabel.label = IKey.str(this.selectedTexture != null
            ? this.selectedTexture.toString()
            : this.selectedState.isAir() ? "" : Registries.BLOCK.getId(this.selectedState.getBlock()).toString());

        boolean hasMaterial = this.selectedTexture != null || !this.selectedState.isAir();

        this.applyButton.setEnabled(hasMaterial);
        this.applyAllButton.setEnabled(hasMaterial);
        this.updateSourceButtons();
    }

    private void applyCurrentFace()
    {
        this.writeCurrentFace();
        this.setStatus(I18n.translate("mappet.gui.facade.applied", this.blockName(),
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

    private void syncPreview()
    {
        this.writeSettingsToTag();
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
        this.setStatus(I18n.translate("mappet.gui.facade.applied_all", this.blockName()));
    }

    private String faceName(Direction side)
    {
        return I18n.translate("mappet.direction." + side.getName());
    }

    private String blockName()
    {
        if (this.selectedTexture != null)
        {
            return this.textureName();
        }

        if (this.selectedState.isAir())
        {
            return I18n.translate("mappet.gui.facade.empty");
        }

        String name = this.selectedState.getBlock().getName().getString();

        if (name == null || name.isEmpty())
        {
            name = Registries.BLOCK.getId(this.selectedState.getBlock()).toString();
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

    @Override
    protected void viewportSet()
    {
        super.viewportSet();
        this.layout();
    }

    /** Uses the whole viewport so all block settings, events and hitbox fields fit. */
    private void layout()
    {
        float vw = this.viewport.w > 0 ? this.viewport.w : 960F;
        float vh = this.viewport.h > 0 ? this.viewport.h : 540F;
        int panelW = Math.max(320, Math.round(vw));
        int panelH = Math.max(220, Math.round(vh));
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

        this.frame.flex().relative(this.viewport).xy(0, 0).wh(panelW, panelH);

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

        for (int i = 0; i < TRIGGER_KEYS.length; i++)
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
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        boolean result = super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);

        if (button == 0 && this.cube != null)
        {
            this.cube.drag((int) mouseX, (int) mouseY);
        }

        return result || (this.cube != null && this.cube.isDragging());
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

        int lx = this.leftBox.area.x;
        int ly = this.leftBox.area.y;
        int lw = this.leftBox.area.w;
        int lh = this.leftBox.area.h;

        if (lw > 0 && lh > 0)
        {
            context.fill(lx, ly, lx + lw, ly + lh, 0xff080808);
            GuiFacadeUi.border(context, lx, ly, lw, lh, 1, 0xff262626);
        }
    }
}
