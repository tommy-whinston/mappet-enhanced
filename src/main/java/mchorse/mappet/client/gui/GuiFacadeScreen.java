package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.gui.elements.GuiFacadeNetElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.client.gui.utils.overlays.GuiFacadeSoundOverlayPanel;
import mchorse.mappet.client.gui.utils.overlays.GuiOverlay;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mappet.utils.FacadeSound;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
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
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Texture Block editor.
 *
 * <p>The layout is intentionally a plain two-dimensional menu: a list of all
 * six faces on the left and a single face editor on the right. This avoids the
 * ambiguity of cube nets and does not require rotating a 3D preview.</p>
 */
public class GuiFacadeScreen extends GuiBase
{
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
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
    private FacadeSound selectedSound = FacadeSound.AUTO;
    private Direction selectedFacing = Direction.NORTH;
    private BlockHalf selectedHalf = BlockHalf.BOTTOM;
    private final GuiSlotElement blockSlot;
    private final GuiButtonElement formButton;
    private final GuiToggleElement lockToggle;
    private final GuiButtonElement soundButton;
    private GuiTexturePicker texturePicker;
    private final GuiButtonElement textureButton;
    private final GuiInventoryElement inventory;
    private final GuiFacadeNetElement faces;
    private final GuiFacadeTextureElement materialPreview;
    private final GuiButtonElement applyButton;
    private final GuiButtonElement applyAllButton;
    private final GuiButtonElement[] sourceButtons = new GuiButtonElement[6];
    private final GuiLabel selectedLabel;
    private final GuiLabel materialLabel;
    private String status = "";
    private boolean loading;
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

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        /* The picker is a popup owned by the slot. Keep it closed initially and use one stable size. */
        this.inventory.flex().wh(220, 150);

        this.faces = new GuiFacadeNetElement(mc, this::getTargetFaceData, this::selectTargetFace);
        this.materialPreview = new GuiFacadeTextureElement(mc, () -> this.selectedState, () -> this.selectedTexture, () -> this.sourceFace);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));
        this.textureButton = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.texture"), button -> this.openTexturePicker());
        this.textureButton.tooltip(IKey.lang("mappet.gui.facade.texture_tooltip"));

        this.formButton = new GuiButtonElement(mc, this.formButtonLabel(FacadeForm.FULL), button -> this.openFormMenu());
        this.formButton.tooltip(IKey.lang("mappet.gui.facade.form_tooltip"));

        this.lockToggle = new GuiToggleElement(mc, IKey.lang("mappet.gui.facade.locked"), button -> this.toggleLocked());
        this.lockToggle.tooltip(IKey.lang("mappet.gui.facade.locked_tooltip"));
        this.lockToggle.toggled(this.message.tag.getBoolean("Locked"));

        this.selectedSound = FacadeSound.byName(this.message.tag.getString("Sound"));
        this.soundButton = new GuiButtonElement(mc, this.soundButtonLabel(this.selectedSound), button -> this.openSoundOverlay());
        this.soundButton.tooltip(IKey.lang("mappet.gui.facade.sound_tooltip"));

        this.selectedLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.materialLabel = Elements.label(IKey.str("")).color(0xaaaaaa);
        this.selectedLabel.flex().h(20);

        GuiLabel facesLabel = Elements.label(IKey.lang("mappet.gui.facade.faces")).color(0x9a9a9a);
        GuiLabel sourceLabel = Elements.label(IKey.lang("mappet.gui.facade.source_area")).color(0x9a9a9a);

        GuiElement materialRow = new GuiElement(mc);

        materialRow.flex().h(56);
        this.blockSlot.flex().relative(materialRow).xy(0, 4).wh(48, 48);
        this.materialPreview.flex().relative(materialRow).xy(56, 0).wh(56, 56);
        this.materialLabel.flex().relative(materialRow).xy(120, 2).w(1F, -120).h(14);
        this.textureButton.flex().relative(materialRow).xy(120, 18).w(1F, -120).h(18);
        materialRow.add(this.blockSlot, this.materialPreview, this.materialLabel, this.textureButton);

        GuiElement sourceTop = new GuiElement(mc);
        GuiElement sourceBottom = new GuiElement(mc);

        sourceTop.flex().h(22);
        sourceBottom.flex().h(22);
        this.createSourceButton(sourceTop, Direction.UP, 0);
        this.createSourceButton(sourceTop, Direction.DOWN, 1);
        this.createSourceButton(sourceTop, Direction.NORTH, 2);
        this.createSourceButton(sourceBottom, Direction.SOUTH, 0);
        this.createSourceButton(sourceBottom, Direction.WEST, 1);
        this.createSourceButton(sourceBottom, Direction.EAST, 2);

        GuiButtonElement apply = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply"), button -> this.applyCurrentFace());
        GuiButtonElement clear = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"), button -> this.clearCurrentFace());
        GuiButtonElement applyAll = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"), button -> this.applyAll());
        GuiButtonElement done = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen());

        this.applyButton = apply;
        this.applyAllButton = applyAll;

        apply.color(0xff2f6b35);
        clear.color(0xff5a2e2e);

        GuiElement secondary = new GuiElement(mc);
        secondary.flex().h(20);
        clear.flex().relative(secondary).x(0).w(1F / 3F, -4).h(20);
        applyAll.flex().relative(secondary).x(1F / 3F).w(1F / 3F, -4).h(20);
        done.flex().relative(secondary).x(2F / 3F).w(1F / 3F, -4).h(20);
        secondary.add(clear, applyAll, done);

        GuiElement left = new GuiElement(mc);
        GuiElement right = new GuiElement(mc);
        GuiElement frame = new GuiElement(mc);

        facesLabel.flex().relative(left).xy(0, 0).w(1F).h(12);
        this.faces.flex().relative(left).xy(0, 12).w(1F).h(1F, -12);
        left.add(facesLabel, this.faces);

        this.selectedLabel.flex().relative(right).xy(0, 0).w(0.38F).h(20);
        this.formButton.flex().relative(right).x(0.38F).w(0.62F).h(20);
        materialRow.flex().relative(right).xy(0, 24).w(1F).h(56);
        sourceLabel.flex().relative(right).xy(0, 84).w(1F).h(12);
        sourceTop.flex().relative(right).xy(0, 98).w(1F).h(22);
        sourceBottom.flex().relative(right).xy(0, 122).w(1F).h(22);
        apply.flex().relative(right).xy(0, 148).w(1F).h(24);
        secondary.flex().relative(right).xy(0, 176).w(1F).h(20);
        this.lockToggle.flex().relative(right).xy(0, 202).w(1F).h(20);
        this.soundButton.flex().relative(right).xy(0, 226).w(1F).h(20);
        right.add(this.selectedLabel, this.formButton, materialRow, sourceLabel, sourceTop, sourceBottom, apply, secondary, this.lockToggle, this.soundButton);

        left.flex().relative(frame).xy(0, 0).w(0.5F).h(1F);
        right.flex().relative(frame).x(0.5F, 16).y(0.5F).w(0.46F, -16).h(250).anchorY(0.5F);

        frame.flex().relative(this.viewport).xy(0.5F, 0.5F).w(0.88F).h(0.82F).anchor(0.5F, 0.5F);
        frame.add(left, right);
        this.root.add(frame);

        this.loadShape();
        this.loadTargetFace();
        this.status = I18n.translate("mappet.gui.facade.hint");
    }

    private GuiButtonElement createSourceButton(GuiElement row, Direction side, int index)
    {
        GuiButtonElement button = new GuiButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        button.flex().relative(row).x(index / 3F).y(0).w(1F / 3F, -4).h(22);
        this.sourceButtons[side.getId()] = button;
        row.add(button);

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

    private IKey soundButtonLabel(FacadeSound sound)
    {
        return IKey.format("mappet.gui.facade.sound_button", IKey.lang("mappet.gui.facade.sound." + sound.asString()));
    }

    private void openSoundOverlay()
    {
        GuiContext context = GuiBase.getCurrent();

        if (context == null)
        {
            return;
        }

        GuiFacadeSoundOverlayPanel overlay = new GuiFacadeSoundOverlayPanel(MinecraftClient.getInstance(),
            this.selectedSound, this::setSound);

        GuiOverlay.addOverlay(context, overlay, 0.5F, 0.85F);
    }

    private void setSound(FacadeSound sound)
    {
        if (sound == null)
        {
            return;
        }

        this.selectedSound = sound;
        this.soundButton.label = this.soundButtonLabel(sound);
        this.message.tag.putString("Sound", sound.asString());
        this.syncPreview();
        this.status = I18n.translate("mappet.gui.facade.sound_changed",
            I18n.translate("mappet.gui.facade.sound." + sound.asString()));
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

    private void toggleLocked()
    {
        boolean locked = this.lockToggle.isToggled();

        this.message.tag.putBoolean("Locked", locked);
        this.syncPreview();
        this.status = I18n.translate(locked ? "mappet.gui.facade.locked_on" : "mappet.gui.facade.locked_off");
    }

    private void updateSourceButtons()
    {
        for (Direction side : Direction.values())
        {
            GuiButtonElement button = this.sourceButtons[side.getId()];

            if (button == null)
            {
                continue;
            }

            boolean selected = side == this.sourceFace;

            button.setEnabled(this.selectedTexture != null || !this.selectedState.isAir());
            button.color(selected ? 0xffa744d1 : 0xff2b2b2b);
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

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.loadTargetFace();
        this.status = I18n.translate("mappet.gui.facade.target_selected", this.capitalize(this.faceName(side)));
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
        this.faces.setSelected(this.targetSide);
        this.faces.invalidate();
        this.refreshMaterial();
    }

    private void refreshMaterial()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() || this.selectedTexture != null
            ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.materialLabel.label = IKey.str(this.selectedTexture != null
            ? I18n.translate("mappet.gui.facade.texture_label", this.textureName())
            : I18n.translate("mappet.gui.facade.block_label", this.blockName()));
        this.materialPreview.invalidate();
        this.applyButton.setEnabled(this.selectedTexture != null || !this.selectedState.isAir());
        this.applyAllButton.setEnabled(this.selectedTexture != null || !this.selectedState.isAir());
        this.updateSourceButtons();
        this.updateSelectedLabel();
    }

    private void updateSelectedLabel()
    {
        this.selectedLabel.label = IKey.str(this.capitalize(this.faceName(this.targetSide)));
    }

    private void applyCurrentFace()
    {
        this.writeCurrentFace();
        this.status = I18n.translate("mappet.gui.facade.applied", this.blockName(), this.capitalize(this.faceName(this.targetSide)));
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
        this.faces.invalidate();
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

        this.faces.invalidate();
        this.syncPreview();
        this.status = I18n.translate("mappet.gui.facade.applied_all", this.blockName());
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
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(context);

        String title = IKey.lang("mappet.gui.facade.title").get();

        GuiDraw.drawTextBackground(this.textRenderer, title, this.viewport.mx(this.textRenderer.getWidth(title)),
            this.viewport.y + 10, 0xffffff, ColorUtils.HALF_BLACK);
        super.render(context, mouseX, mouseY, partialTicks);

        if (!this.status.isEmpty())
        {
            GuiDraw.drawTextBackground(this.textRenderer, this.status,
                this.viewport.mx(this.textRenderer.getWidth(this.status)), this.viewport.y + this.viewport.h - 18,
                0xffcc66, ColorUtils.HALF_BLACK);
        }
    }
}
