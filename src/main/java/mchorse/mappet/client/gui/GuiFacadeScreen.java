package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.gui.elements.GuiFacadeButtonElement;
import mchorse.mappet.client.gui.elements.GuiFacadeCubeElement;
import mchorse.mappet.client.gui.elements.GuiFacadeLabelElement;
import mchorse.mappet.client.gui.elements.GuiFacadePaletteElement;
import mchorse.mappet.client.gui.elements.GuiFacadeSectionElement;
import mchorse.mappet.client.gui.elements.GuiFacadeSwitchElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.client.gui.elements.GuiFacadeUi;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.client.gui.utils.overlays.GuiSoundOverlayPanel;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTexturePicker;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BlockHalf;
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

import java.util.Locale;

/**
 * Texture Block editor, laid out as a compact studio: draggable 3D cube
 * preview on the left, face material/source/sound/access sections on the
 * right, and apply buttons in the footer.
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
    private GuiTexturePicker texturePicker;

    private final GuiElement frame;
    private final GuiElement header;
    private final GuiElement left;
    private final GuiElement right;
    private final GuiElement footer;
    private final GuiElement materialRow;
    private final GuiElement sourceTop;
    private final GuiElement sourceBottom;

    private final GuiFacadeLabelElement headerTitle;
    private final GuiFacadeLabelElement materialNameLabel;
    private final GuiFacadeLabelElement materialIdLabel;
    private final GuiFacadeLabelElement dragHintLabel;
    private final GuiFacadeLabelElement selectedFaceLabel;
    private final GuiFacadeLabelElement soundHintLabel;
    private final GuiFacadeLabelElement statusLabel;

    private final GuiFacadeButtonElement formButton;
    private final GuiFacadeButtonElement soundHeaderButton;
    private final GuiFacadeButtonElement lockIconButton;
    private final GuiFacadeButtonElement closeIconButton;
    private final GuiFacadeButtonElement soundButton;
    private final GuiFacadeButtonElement playButton;
    private final GuiFacadeButtonElement textureButton;
    private final GuiFacadeButtonElement applyButton;
    private final GuiFacadeButtonElement applyAllButton;
    private final GuiFacadeButtonElement doneButton;
    private final GuiFacadeButtonElement[] sourceButtons = new GuiFacadeButtonElement[6];
    private final GuiFacadeSwitchElement lockSwitch;
    private final GuiFacadePaletteElement palette;
    private final GuiFacadeCubeElement cube;
    private final GuiFacadeSectionElement sectionMaterial;
    private final GuiFacadeSectionElement sectionSource;
    private final GuiFacadeSectionElement sectionSound;
    private final GuiFacadeSectionElement sectionAccess;

    private String status = "";
    private boolean loading;
    private boolean initialized;
    private boolean selectionPinned;
    private float uiScale = 1F;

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

        this.cube = new GuiFacadeCubeElement(mc, this::getTargetFaceData, this::selectTargetFace);
        this.cube.focusInitial(this.targetSide);

        this.palette = new GuiFacadePaletteElement(mc, () -> this.selectedState,
            () -> this.selectedTexture, this::selectPaletteBlock);

        this.textureButton = new GuiFacadeButtonElement(mc, IKey.lang("mappet.gui.facade.texture"),
            button -> this.openTexturePicker()).style(GuiFacadeButtonElement.Style.ACCENT).textScale(0.85F);
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));

        this.formButton = new GuiFacadeButtonElement(mc, this.formButtonLabel(FacadeForm.FULL),
            button -> this.openFormMenu()).style(GuiFacadeButtonElement.Style.GRAY).textScale(1.0F);
        this.formButton.tooltip(IKey.lang("mappet.gui.facade.form_tooltip"));

        this.soundHeaderButton = new GuiFacadeButtonElement(mc, this.soundHeaderLabel(),
            button -> this.openSoundOverlay()).style(GuiFacadeButtonElement.Style.GRAY).textScale(1.0F);
        this.soundHeaderButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));

        this.lockIconButton = new GuiFacadeButtonElement(mc, IKey.EMPTY,
            button -> this.applyLocked(!this.message.tag.getBoolean("Locked")))
            .style(GuiFacadeButtonElement.Style.ICON).iconScale(1.25F);
        this.lockIconButton.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));

        this.closeIconButton = new GuiFacadeButtonElement(mc, IKey.EMPTY, button -> this.closeScreen())
            .style(GuiFacadeButtonElement.Style.ICON).icon(Icons.CLOSE).iconScale(1.25F)
            .iconColors(0xffbbbbbb, 0xffffffff);
        this.closeIconButton.tooltip(IKey.lang("mappet.gui.facade.close_tooltip"));

        this.soundButton = new GuiFacadeButtonElement(mc, this.soundSectionLabel(),
            button -> this.openSoundOverlay()).style(GuiFacadeButtonElement.Style.ACCENT)
            .icon(Icons.SOUND).iconScale(1.0F).textScale(1.1F);
        this.soundButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));

        this.playButton = new GuiFacadeButtonElement(mc, IKey.EMPTY, button -> this.playSelectedSound())
            .icon(Icons.PLAY).iconScale(1.05F);
        this.playButton.tooltip(IKey.lang("mappet.gui.facade.sound_play_tooltip"));

        this.lockSwitch = new GuiFacadeSwitchElement(mc, IKey.lang("mappet.gui.facade.locked"),
            this.message.tag.getBoolean("Locked"), button -> this.applyLocked(button.isToggled()));
        this.lockSwitch.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));

        this.headerTitle = new GuiFacadeLabelElement(mc, () -> IKey.lang("mappet.gui.facade.title").get(),
            0xffffffff, 1.9F, true);
        this.materialNameLabel = new GuiFacadeLabelElement(mc, this::selectedMaterialName, 0xffffffff, 1.35F, true);
        this.materialIdLabel = new GuiFacadeLabelElement(mc, this::selectedMaterialId, 0xffb0b0b0, 1.0F, true);
        this.dragHintLabel = new GuiFacadeLabelElement(mc, () -> I18n.translate("mappet.gui.facade.drag_hint"),
            0xffd8d8d8, 0.95F, true);
        this.selectedFaceLabel = new GuiFacadeLabelElement(mc, this::selectedFaceText,
            0xffe0e0e0, 0.95F, true).align(1F);
        this.soundHintLabel = new GuiFacadeLabelElement(mc, () -> I18n.translate("mappet.gui.facade.sound_hint"),
            0xff9a9a9a, 0.85F, true);
        this.statusLabel = new GuiFacadeLabelElement(mc, () -> this.status, 0xffd8c080, 0.85F, true).align(0.5F);

        this.applyButton = new GuiFacadeButtonElement(mc, IKey.lang("mappet.gui.facade.apply"),
            button -> this.applyCurrentFace()).style(GuiFacadeButtonElement.Style.ACCENT).textScale(1.3F);
        this.applyAllButton = new GuiFacadeButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"),
            button -> this.applyAll()).style(GuiFacadeButtonElement.Style.GRAY).textScale(1.3F);
        this.doneButton = new GuiFacadeButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen())
            .style(GuiFacadeButtonElement.Style.GRAY).textScale(1.3F);

        this.sectionMaterial = new GuiFacadeSectionElement(mc, this::materialSectionTitle);
        this.sectionSource = new GuiFacadeSectionElement(mc, () -> I18n.translate("mappet.gui.facade.section_source"));
        this.sectionSound = new GuiFacadeSectionElement(mc, () -> I18n.translate("mappet.gui.facade.section_sound"));
        this.sectionAccess = new GuiFacadeSectionElement(mc, () -> I18n.translate("mappet.gui.facade.section_access"));

        this.frame = new GuiElement(mc);
        this.header = new GuiElement(mc);
        this.left = new GuiElement(mc);
        this.right = new GuiElement(mc);
        this.footer = new GuiElement(mc);
        this.materialRow = new GuiElement(mc);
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

        this.materialRow.add(this.blockSlot, this.materialPreview, this.materialNameLabel,
            this.materialIdLabel, this.textureButton);
        this.sectionMaterial.add(this.materialRow, this.palette);
        this.sectionSource.add(this.sourceTop, this.sourceBottom);
        this.sectionSound.add(this.soundButton, this.playButton, this.soundHintLabel);
        this.sectionAccess.add(this.lockSwitch);

        this.header.add(this.headerTitle, this.formButton, this.soundHeaderButton, this.lockIconButton, this.closeIconButton);
        this.left.add(this.cube, this.dragHintLabel, this.selectedFaceLabel);
        this.right.add(this.sectionMaterial, this.sectionSource, this.sectionSound, this.sectionAccess);
        this.footer.add(this.applyButton, this.applyAllButton, this.statusLabel, this.doneButton);

        this.frame.add(this.header, this.left, this.right, this.footer);
        this.root.add(this.frame);

        this.refreshLockVisuals();
        this.loadShape();
        this.loadTargetFace();
        this.status = "";
        this.layout();
    }

    private GuiFacadeButtonElement createSourceButton(Direction side)
    {
        GuiFacadeButtonElement button = new GuiFacadeButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side))
            .style(GuiFacadeButtonElement.Style.GRAY).textScale(1.0F);

        this.sourceButtons[side.getId()] = button;

        return button;
    }

    private void loadShape()
    {
        this.selectedForm = this.message.form == null ? FacadeForm.FULL : this.message.form;
        this.selectedFacing = this.message.facing == null ? Direction.NORTH : this.message.facing;
        this.selectedHalf = this.message.half == null ? BlockHalf.BOTTOM : this.message.half;
        this.updateFormButton();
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

    private IKey soundHeaderLabel()
    {
        return IKey.format("mappet.gui.facade.sound_button", this.selectedSound == null
            ? IKey.lang("mappet.gui.facade.sound.auto_short")
            : IKey.str(this.selectedSound.toString()));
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
        this.soundHeaderButton.label = this.soundHeaderLabel();
        this.syncPreview();
        this.status = I18n.translate("mappet.gui.facade.sound_changed", this.soundDisplayName());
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
            this.status = I18n.translate("mappet.gui.facade.no_space");
            return;
        }

        this.selectedForm = selected;
        this.updateFormButton();

        if (selected.usesFacing() && (old == null || !old.usesFacing()))
        {
            if (mc.player != null)
            {
                this.selectedFacing = mc.player.getHorizontalFacing();
                this.selectedHalf = BlockHalf.BOTTOM;
            }
        }

        this.updateShape();
        this.status = I18n.translate("mappet.gui.facade.form_changed",
            I18n.translate("mappet.gui.facade.form." + selectableForm(selected).asString()));
    }

    private void updateShape()
    {
        this.message.form = this.selectedForm;
        this.message.facing = this.selectedFacing;
        this.message.half = this.selectedHalf;
        this.syncPreview();
    }

    private void applyLocked(boolean locked)
    {
        this.lockSwitch.toggled(locked);
        this.message.tag.putBoolean("Locked", locked);
        this.refreshLockVisuals();
        this.syncPreview();
        this.status = I18n.translate(locked ? "mappet.gui.facade.locked_on" : "mappet.gui.facade.locked_off");
    }

    private void refreshLockVisuals()
    {
        boolean locked = this.message.tag.getBoolean("Locked");

        this.lockIconButton.icon = locked ? Icons.LOCKED : Icons.UNLOCKED;
        this.lockIconButton.iconColors(locked ? 0xffe04444 : 0xff555555, 0xffffffff);
    }

    private void updateSourceButtons()
    {
        boolean hasMaterial = this.selectedTexture != null || !this.selectedState.isAir();

        for (Direction side : Direction.values())
        {
            GuiFacadeButtonElement button = this.sourceButtons[side.getId()];

            if (button == null)
            {
                continue;
            }

            button.setEnabled(hasMaterial);
            button.style(side == this.sourceFace ? GuiFacadeButtonElement.Style.SELECTED : GuiFacadeButtonElement.Style.GRAY);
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

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.cube.setSelected(side);
        this.loadTargetFace();
        this.status = I18n.translate("mappet.gui.facade.target_selected", this.capitalize(this.faceName(side)));
    }

    private void selectPaletteBlock(BlockState state)
    {
        if (state == null)
        {
            return;
        }

        this.selectionPinned = true;
        this.selectedState = state;
        this.selectedTexture = null;
        this.refreshMaterial();
        this.writeCurrentFace();
        this.status = I18n.translate("mappet.gui.facade.applied", this.blockName(),
            this.capitalize(this.faceName(this.targetSide)));
    }

    private void selectSourceFace(Direction side)
    {
        this.selectionPinned = true;
        this.sourceFace = side;
        this.materialPreview.invalidate();
        this.updateSourceButtons();
        this.status = I18n.translate("mappet.gui.facade.source_selected", this.capitalize(this.faceName(side)));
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
        this.status = I18n.translate("mappet.gui.facade.block_selected", this.blockName());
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
        this.status = I18n.translate("mappet.gui.facade.texture_selected", this.textureName());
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
        this.refreshMaterial();
    }

    private void refreshMaterial()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() || this.selectedTexture != null
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.materialPreview.invalidate();

        boolean hasMaterial = this.selectedTexture != null || !this.selectedState.isAir();

        this.applyButton.setEnabled(hasMaterial);
        this.applyAllButton.setEnabled(hasMaterial);
        this.updateSourceButtons();
    }

    private void applyCurrentFace()
    {
        this.writeCurrentFace();
        this.status = I18n.translate("mappet.gui.facade.applied", this.blockName(),
            this.capitalize(this.faceName(this.targetSide)));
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
        this.status = I18n.translate("mappet.gui.facade.cleared");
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
        this.status = I18n.translate("mappet.gui.facade.applied_all", this.blockName());
    }

    private String materialSectionTitle()
    {
        return I18n.translate("mappet.gui.facade.section_material",
            this.faceName(this.targetSide).toUpperCase(Locale.ROOT)).toUpperCase(Locale.ROOT);
    }

    private String selectedMaterialName()
    {
        return this.blockName();
    }

    private String selectedMaterialId()
    {
        if (this.selectedTexture != null)
        {
            return this.selectedTexture.toString();
        }

        if (this.selectedState.isAir())
        {
            return "";
        }

        return Registries.BLOCK.getId(this.selectedState.getBlock()).toString();
    }

    private String selectedFaceText()
    {
        return I18n.translate("mappet.gui.facade.cube_selected", this.capitalize(this.faceName(this.targetSide)));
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

    private int px(float reference)
    {
        return Math.round(reference * this.uiScale);
    }

    @Override
    protected void viewportSet()
    {
        super.viewportSet();
        this.layout();
    }

    /** Lays out the studio in reference 880x510 coordinates scaled by the viewport. */
    private void layout()
    {
        float vw = this.viewport.w > 0 ? this.viewport.w : 960F;
        float vh = this.viewport.h > 0 ? this.viewport.h : 540F;
        float scale = Math.max(0.35F, Math.min(vw / 960F, vh / 540F));

        this.uiScale = scale;

        this.frame.flex().relative(this.viewport).xy(0.5F, 0.5F).w(this.px(880F)).h(this.px(510F)).anchor(0.5F, 0.5F);
        this.header.flex().relative(this.frame).xy(0, 0).w(1F).h(this.px(52F));
        this.left.flex().relative(this.frame).xy(this.px(14F), this.px(56F)).w(this.px(390F)).h(this.px(404F));
        this.right.flex().relative(this.frame).xy(this.px(420F), this.px(56F))
            .w(1F, -this.px(434F)).h(this.px(404F));
        this.footer.flex().relative(this.frame).xy(this.px(14F), this.px(466F))
            .w(1F, -this.px(28F)).h(this.px(36F));

        this.headerTitle.flex().relative(this.header).xy(this.px(14F), 0).w(this.px(420F)).h(1F);
        this.formButton.flex().relative(this.header).x(1F, -this.px(284F)).y(this.px(14F))
            .wh(this.px(96F), this.px(24F));
        this.soundHeaderButton.flex().relative(this.header).x(1F, -this.px(182F)).y(this.px(14F))
            .wh(this.px(104F), this.px(24F));
        this.lockIconButton.flex().relative(this.header).x(1F, -this.px(72F)).y(this.px(13F))
            .wh(this.px(26F), this.px(26F));
        this.closeIconButton.flex().relative(this.header).x(1F, -this.px(40F)).y(this.px(13F))
            .wh(this.px(26F), this.px(26F));

        this.cube.flex().relative(this.left).xy(0, 0).w(1F).h(1F, -this.px(28F));
        this.dragHintLabel.flex().relative(this.left).x(this.px(10F)).y(1F, -this.px(28F))
            .w(this.px(185F)).h(this.px(28F));
        this.selectedFaceLabel.flex().relative(this.left).x(1F, -this.px(190F)).y(1F, -this.px(28F))
            .w(this.px(180F)).h(this.px(28F));

        this.sectionMaterial.flex().relative(this.right).xy(0, 0).w(1F).h(this.px(123F));
        this.sectionSource.flex().relative(this.right).xy(0, this.px(129F)).w(1F).h(this.px(96F));
        this.sectionSound.flex().relative(this.right).xy(0, this.px(231F)).w(1F).h(this.px(86F));
        this.sectionAccess.flex().relative(this.right).xy(0, this.px(323F)).w(1F).h(this.px(62F));

        this.materialRow.flex().relative(this.sectionMaterial).xy(this.px(8F), this.px(35F))
            .w(1F, -this.px(16F)).h(this.px(44F));
        this.blockSlot.flex().relative(this.materialRow).xy(0, this.px(3F)).wh(this.px(38F), this.px(38F));
        this.materialPreview.flex().relative(this.materialRow).xy(this.px(42F), this.px(3F))
            .wh(this.px(38F), this.px(38F));
        this.materialNameLabel.flex().relative(this.materialRow).xy(this.px(88F), this.px(2F))
            .w(1F, -this.px(158F)).h(this.px(20F));
        this.materialIdLabel.flex().relative(this.materialRow).xy(this.px(88F), this.px(23F))
            .w(1F, -this.px(158F)).h(this.px(14F));
        this.textureButton.flex().relative(this.materialRow).x(1F, -this.px(64F)).y(this.px(10F))
            .wh(this.px(64F), this.px(24F));
        this.palette.flex().relative(this.sectionMaterial).xy(this.px(8F), this.px(85F))
            .w(1F, -this.px(16F)).h(this.px(30F));

        this.sourceTop.flex().relative(this.sectionSource).xy(this.px(8F), this.px(34F))
            .w(1F, -this.px(16F)).h(this.px(26F));
        this.sourceBottom.flex().relative(this.sectionSource).xy(this.px(8F), this.px(64F))
            .w(1F, -this.px(16F)).h(this.px(26F));

        this.layoutRowButtons(TOP_SIDES, this.sourceTop);
        this.layoutRowButtons(BOTTOM_SIDES, this.sourceBottom);

        this.soundButton.flex().relative(this.sectionSound).xy(this.px(8F), this.px(34F))
            .w(1F, -this.px(50F)).h(this.px(28F));
        this.playButton.flex().relative(this.sectionSound).x(1F, -this.px(36F)).y(this.px(34F))
            .wh(this.px(28F), this.px(28F));
        this.soundHintLabel.flex().relative(this.sectionSound).xy(this.px(10F), this.px(66F))
            .w(1F, -this.px(20F)).h(this.px(14F));

        this.lockSwitch.flex().relative(this.sectionAccess).xy(this.px(10F), this.px(33F))
            .w(1F, -this.px(20F)).h(this.px(24F));

        this.applyButton.flex().relative(this.footer).xy(0, this.px(2F)).wh(this.px(236F), this.px(32F));
        this.applyAllButton.flex().relative(this.footer).xy(this.px(244F), this.px(2F))
            .wh(this.px(236F), this.px(32F));
        this.statusLabel.flex().relative(this.footer).xy(this.px(488F), 0).w(this.px(236F)).h(1F);
        this.doneButton.flex().relative(this.footer).xy(this.px(732F), this.px(2F))
            .wh(this.px(120F), this.px(32F));

        this.headerTitle.setUiScale(scale);
        this.materialNameLabel.setUiScale(scale);
        this.materialIdLabel.setUiScale(scale);
        this.dragHintLabel.setUiScale(scale);
        this.selectedFaceLabel.setUiScale(scale);
        this.soundHintLabel.setUiScale(scale);
        this.statusLabel.setUiScale(scale);

        this.formButton.setUiScale(scale);
        this.soundHeaderButton.setUiScale(scale);
        this.lockIconButton.setUiScale(scale);
        this.closeIconButton.setUiScale(scale);
        this.soundButton.setUiScale(scale);
        this.playButton.setUiScale(scale);
        this.textureButton.setUiScale(scale);
        this.applyButton.setUiScale(scale);
        this.applyAllButton.setUiScale(scale);
        this.doneButton.setUiScale(scale);

        for (GuiFacadeButtonElement button : this.sourceButtons)
        {
            if (button != null)
            {
                button.setUiScale(scale);
            }
        }

        this.lockSwitch.setUiScale(scale);
        this.palette.setUiScale(scale);
        this.cube.setUiScale(scale);
        this.sectionMaterial.setUiScale(scale);
        this.sectionSource.setUiScale(scale);
        this.sectionSound.setUiScale(scale);
        this.sectionAccess.setUiScale(scale);
    }

    private void layoutRowButtons(Direction[] sides, GuiElement row)
    {
        for (int i = 0; i < sides.length; i++)
        {
            GuiFacadeButtonElement button = this.sourceButtons[sides[i].getId()];

            button.flex().relative(row).x(i / 3F).y(0).w(1F / 3F, i == 2 ? 0 : -this.px(4F)).h(1F);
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
        Dispatcher.sendToServer(new PacketEditFacade(this.message.pos, this.message.tag,
            this.message.form, this.message.facing, this.message.half, false));
        super.closeScreen();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(context);
        this.drawBackdrop(context);
        super.render(context, mouseX, mouseY, partialTicks);
    }

    private void drawBackdrop(DrawContext context)
    {
        int x = this.frame.area.x;
        int y = this.frame.area.y;
        int w = this.frame.area.w;
        int h = this.frame.area.h;

        if (w <= 0 || h <= 0)
        {
            return;
        }

        int glow = Math.max(3, Math.round(10F * this.uiScale));

        for (int d = glow; d >= 1; d--)
        {
            int alpha = Math.max(1, Math.round((1F - (float) d / (float) (glow + 1)) * 30F));

            context.fill(x - d, y - d, x + w + d, y + h + d, (alpha << 24) | 0xcc0000);
        }

        int border = Math.max(1, Math.round(2F * this.uiScale));

        context.fill(x - border, y - border, x + w + border, y + h + border, 0x47cc0000);
        context.fill(x, y, x + w, y + h, 0xff000000);

        int lx = this.left.area.x;
        int ly = this.left.area.y;
        int lw = this.left.area.w;
        int lh = this.left.area.h;

        if (lw > 0 && lh > 0)
        {
            int leftBorder = Math.max(1, Math.round(2F * this.uiScale));
            int caption = Math.max(12, Math.round(28F * this.uiScale));
            int line = Math.max(1, Math.round(2F * this.uiScale));

            GuiFacadeUi.border(context, lx, ly, lw, lh, leftBorder, 0xff14161a);
            context.fill(lx + leftBorder, ly + lh - caption, lx + lw - leftBorder,
                ly + lh - caption + line, 0xff14161a);
        }
    }
}
