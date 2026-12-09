package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.elements.GuiFacadeNetElement;
import mchorse.mappet.client.gui.elements.GuiFacadeTextureElement;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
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
    private final PacketEditFacade message;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private BlockState selectedState = Blocks.STONE.getDefaultState();
    private final GuiSlotElement blockSlot;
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

    public GuiFacadeScreen(PacketEditFacade message)
    {
        super();
        this.message = message;

        if (this.message.tag == null)
        {
            this.message.tag = new NbtCompound();
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        /* The picker is a popup owned by the slot. Keep it closed initially and use one stable size. */
        this.inventory.flex().wh(220, 150);

        this.faces = new GuiFacadeNetElement(mc, this::getTargetFaceData, this::selectTargetFace);
        this.materialPreview = new GuiFacadeTextureElement(mc, () -> this.selectedState, () -> this.sourceFace);
        this.blockSlot.tooltip(IKey.lang("mappet.gui.facade.block_tooltip"));

        this.selectedLabel = Elements.label(IKey.str("")).color(0xffffff);
        this.materialLabel = Elements.label(IKey.str("")).color(0xaaaaaa);
        this.selectedLabel.flex().h(20);

        GuiLabel facesLabel = Elements.label(IKey.lang("mappet.gui.facade.faces")).color(0x9a9a9a);
        GuiLabel sourceLabel = Elements.label(IKey.lang("mappet.gui.facade.source_area")).color(0x9a9a9a);

        GuiElement materialRow = new GuiElement(mc);

        materialRow.flex().h(64);
        this.blockSlot.flex().relative(materialRow).xy(0, 8).wh(48, 48);
        this.materialPreview.flex().relative(materialRow).xy(56, 0).wh(64, 64);
        this.materialLabel.flex().relative(materialRow).xy(128, 22).w(1F, -128).h(20);
        materialRow.add(this.blockSlot, this.materialPreview, this.materialLabel);

        GuiElement sourceTop = new GuiElement(mc);
        GuiElement sourceBottom = new GuiElement(mc);

        sourceTop.flex().h(24);
        sourceBottom.flex().h(24);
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

        this.selectedLabel.flex().relative(right).xy(0, 0).w(1F).h(20);
        materialRow.flex().relative(right).xy(0, 28).w(1F).h(64);
        sourceLabel.flex().relative(right).xy(0, 100).w(1F).h(12);
        sourceTop.flex().relative(right).xy(0, 116).w(1F).h(24);
        sourceBottom.flex().relative(right).xy(0, 144).w(1F).h(24);
        apply.flex().relative(right).xy(0, 176).w(1F).h(26);
        secondary.flex().relative(right).xy(0, 206).w(1F).h(20);
        right.add(this.selectedLabel, materialRow, sourceLabel, sourceTop, sourceBottom, apply, secondary);

        left.flex().relative(frame).xy(0, 0).w(0.5F).h(1F);
        right.flex().relative(frame).x(0.5F, 16).y(0.5F).w(0.46F, -16).h(240).anchorY(0.5F);

        frame.flex().relative(this.viewport).xy(0.5F, 0.5F).w(0.88F).h(0.82F).anchor(0.5F, 0.5F);
        frame.add(left, right);
        this.root.add(frame);

        this.loadTargetFace();
        this.status = I18n.translate("mappet.gui.facade.hint");
    }

    private GuiButtonElement createSourceButton(GuiElement row, Direction side, int index)
    {
        GuiButtonElement button = new GuiButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        button.flex().relative(row).x(index / 3F).y(0).w(1F / 3F, -4).h(24);
        this.sourceButtons[side.getId()] = button;
        row.add(button);

        return button;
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

            button.setEnabled(!this.selectedState.isAir());
            button.color(selected ? 0xffa744d1 : 0xff2b2b2b);
            button.textColor(selected ? 0xffffff : 0xbfbfbf, true);
        }
    }

    private TileFacade.FaceRenderData getTargetFaceData(Direction side)
    {
        NbtCompound face = this.message.tag.getCompound(side.getName());
        BlockState state = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));

        if (state == null || state.isAir())
        {
            state = Blocks.AIR.getDefaultState();
        }

        Direction sourceFace = Direction.byId(face.getInt("SourceFace"));

        return new TileFacade.FaceRenderData(state, sourceFace == null ? side : sourceFace);
    }

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.loadTargetFace();
        this.status = I18n.translate("mappet.gui.facade.target_selected", this.capitalize(this.faceName(side)));
    }

    private void selectSourceFace(Direction side)
    {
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

        if (block == Blocks.AIR || block == Mappet.facadeBlock)
        {
            this.resetBlockSlot();
            return;
        }

        this.selectedState = block.getDefaultState();
        this.refreshMaterial();
        this.status = I18n.translate("mappet.gui.facade.block_selected", this.blockName());
    }

    private void resetBlockSlot()
    {
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
    }

    private void loadTargetFace()
    {
        TileFacade.FaceRenderData data = this.getTargetFaceData(this.targetSide);

        /*
         * On the first open show the face exactly as it is stored. When the
         * user later switches to an empty face, keep the material that is
         * already selected so the same texture can be applied quickly.
         */
        if (!this.initialized || !data.state().isAir())
        {
            this.selectedState = data.state();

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
        this.blockSlot.setStack(this.selectedState.isAir() ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.materialLabel.label = IKey.str(I18n.translate("mappet.gui.facade.block_label", this.blockName()));
        this.materialPreview.invalidate();
        this.applyButton.setEnabled(!this.selectedState.isAir());
        this.applyAllButton.setEnabled(!this.selectedState.isAir());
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
        NbtCompound face = new NbtCompound();

        face.put("State", NbtHelper.fromBlockState(this.selectedState));
        face.putInt("SourceFace", this.sourceFace.getId());
        this.message.tag.put(this.targetSide.getName(), face);
        this.faces.invalidate();
        this.syncPreview();
    }

    private void syncPreview()
    {
        Dispatcher.sendToServer(new PacketEditFacade(this.message.pos, this.message.tag, false));

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world != null && mc.world.getBlockEntity(this.message.pos) instanceof TileFacade tile)
        {
            tile.apply(this.message.tag);
            mc.worldRenderer.scheduleBlockRender(this.message.pos.getX(), this.message.pos.getY(), this.message.pos.getZ());
        }
    }

    private void clearCurrentFace()
    {
        this.selectedState = Blocks.AIR.getDefaultState();
        this.refreshMaterial();
        this.writeCurrentFace();
        this.status = I18n.translate("mappet.gui.facade.cleared");
    }

    private void applyAll()
    {
        for (Direction side : Direction.values())
        {
            NbtCompound face = new NbtCompound();

            face.put("State", NbtHelper.fromBlockState(this.selectedState));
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
        Dispatcher.sendToServer(new PacketEditFacade(this.message.pos, this.message.tag, false));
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
