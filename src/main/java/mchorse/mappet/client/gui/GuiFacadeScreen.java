package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.elements.GuiFacadePreview;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.Direction;

/**
 * Texture Block editor.
 *
 * <p>The UI is deliberately split into three steps: choose the facade face on
 * the rotatable 3D preview, choose the block whose texture is copied, and
 * choose the side of that block. Six explicit side buttons make the source
 * face unambiguous, unlike the old two-cube-net layout.</p>
 */
public class GuiFacadeScreen extends GuiBase
{
    private final PacketEditFacade message;
    private Direction targetSide = Direction.SOUTH;
    private Direction sourceFace = Direction.NORTH;
    private BlockState selectedState = Blocks.STONE.getDefaultState();
    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;
    private final GuiFacadePreview preview;
    private final GuiButtonElement[] sourceButtons = new GuiButtonElement[6];
    private String status = "";
    private boolean loading;
    private boolean initialized;

    public GuiFacadeScreen(PacketEditFacade message)
    {
        super();
        this.message = message;
        MinecraftClient mc = MinecraftClient.getInstance();

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        /* The picker is a popup owned by the slot. Keep it closed initially and use one stable size. */
        this.inventory.flex().wh(220, 150);

        this.preview = new GuiFacadePreview(mc, this::getTargetFaceData, this::selectTargetFace);

        GuiElement target = Elements.column(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.target_area")).background(),
            this.preview,
            Elements.label(IKey.lang("mappet.gui.facade.rotate_hint")));
        GuiElement material = Elements.column(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.choose_block")).background(),
            this.blockSlot);
        GuiElement sourceTop = Elements.row(mc, 4,
            this.createSourceButton(Direction.UP),
            this.createSourceButton(Direction.DOWN),
            this.createSourceButton(Direction.NORTH));
        GuiElement sourceBottom = Elements.row(mc, 4,
            this.createSourceButton(Direction.SOUTH),
            this.createSourceButton(Direction.WEST),
            this.createSourceButton(Direction.EAST));
        GuiElement source = Elements.column(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.source_area")).background(),
            sourceTop,
            sourceBottom);

        GuiButtonElement clear = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.clear_face"), button -> this.clearCurrentFace());
        GuiButtonElement applyAll = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"), button -> this.applyAll());
        GuiButtonElement done = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen());
        GuiElement actions = Elements.column(mc, 4, clear, applyAll, done);

        clear.flex().w(1F);
        applyAll.flex().w(1F);
        done.flex().w(1F);

        GuiElement right = Elements.column(mc, 8, material, source, actions);

        target.flex().w(0.55F).h(1F);
        this.preview.flex().w(1F).h(1F, -58);
        this.blockSlot.flex().wh(40, 40);
        right.flex().w(0.42F).h(240).anchorY(0.5F);

        GuiElement frame = Elements.row(mc, 10, target, right);
        frame.flex().relative(this.viewport).xy(0.5F, 0.5F).w(0.94F).h(0.88F).anchor(0.5F, 0.5F);
        this.root.add(frame);
        this.loadTargetFace();
        this.status = IKey.lang("mappet.gui.facade.hint").get();
    }

    private GuiButtonElement createSourceButton(Direction side)
    {
        GuiButtonElement button = new GuiButtonElement(MinecraftClient.getInstance(),
            IKey.lang("mappet.direction." + side.getName()), clicked -> this.selectSourceFace(side));

        button.flex().w(78).h(20);
        this.sourceButtons[side.getId()] = button;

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

            button.color(selected ? 0xffa744d1 : 0xff2b2b2b);
            button.textColor(selected ? 0xffffff : 0xbfbfbf, true);
        }
    }

    private TileFacade.FaceRenderData getTargetFaceData(Direction side)
    {
        NbtCompound face = this.message.tag.getCompound(side.getName());
        BlockState state = net.minecraft.nbt.NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));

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
        this.preview.setSelected(side);
        this.loadTargetFace();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.target_selected", side.getName());
    }

    private void selectSourceFace(Direction side)
    {
        this.sourceFace = side;
        this.writeCurrentFace();
        this.updateSourceButtons();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.source_selected", side.getName());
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
        this.writeCurrentFace();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.block_selected",
            Registries.BLOCK.getId(block).toString());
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
         * already in the slot so the same texture can be applied quickly to
         * several faces.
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
        this.loading = true;
        this.blockSlot.setStack(this.selectedState.isAir() ? ItemStack.EMPTY : new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
        this.preview.setSelected(this.targetSide);
        this.preview.invalidate();
        this.updateSourceButtons();
    }

    private void writeCurrentFace()
    {
        NbtCompound face = new NbtCompound();

        face.put("State", net.minecraft.nbt.NbtHelper.fromBlockState(this.selectedState));
        face.putInt("SourceFace", this.sourceFace.getId());
        this.message.tag.put(this.targetSide.getName(), face);
        this.preview.invalidate();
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
        this.writeCurrentFace();
        this.loading = true;
        this.blockSlot.setStack(ItemStack.EMPTY);
        this.loading = false;
        this.status = IKey.lang("mappet.gui.facade.cleared").get();
    }

    private void applyAll()
    {
        for (Direction side : Direction.values())
        {
            NbtCompound face = new NbtCompound();

            face.put("State", net.minecraft.nbt.NbtHelper.fromBlockState(this.selectedState));
            face.putInt("SourceFace", this.sourceFace.getId());
            this.message.tag.put(side.getName(), face);
        }

        this.preview.invalidate();
        this.syncPreview();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.applied_all",
            Registries.BLOCK.getId(this.selectedState.getBlock()).toString());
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
