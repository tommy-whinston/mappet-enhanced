package mchorse.mappet.client.gui;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.elements.GuiFacadeFaceElement;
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

/** Visual McLib editor: large target faces, McLib inventory picker, large source faces. */
public class GuiFacadeScreen extends GuiBase
{
    private final PacketEditFacade message;
    private Direction targetSide = Direction.NORTH;
    private Direction sourceFace = Direction.NORTH;
    private BlockState selectedState = Blocks.STONE.getDefaultState();
    private final GuiSlotElement blockSlot;
    private final GuiInventoryElement inventory;
    private final GuiFacadeFaceElement targetCube;
    private final GuiFacadeFaceElement sourceCube;
    private String status = "";
    private boolean loading;

    public GuiFacadeScreen(PacketEditFacade message)
    {
        super();
        this.message = message;
        MinecraftClient mc = MinecraftClient.getInstance();

        this.blockSlot = new GuiSlotElement(mc, 0, this::selectStack);
        this.inventory = this.blockSlot.inventory;
        /* The picker is a popup owned by the slot. Keep it closed initially and use one stable size. */
        this.inventory.flex().wh(220, 150);

        this.targetCube = new GuiFacadeFaceElement(mc, this::getTargetFaceData, () -> this.targetSide, this::selectTargetFace);
        this.sourceCube = new GuiFacadeFaceElement(mc,
            side -> new TileFacade.FaceRenderData(this.selectedState, side), () -> this.sourceFace, this::selectSourceFace);

        GuiButtonElement applyAll = new GuiButtonElement(mc, IKey.lang("mappet.gui.facade.apply_all"), button -> this.applyAll());
        GuiButtonElement done = new GuiButtonElement(mc, IKey.lang("gui.done"), button -> this.closeScreen());

        GuiElement left = Elements.column(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.target_area")).background(), this.targetCube);
        GuiElement right = Elements.column(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.source_area")).background(), this.sourceCube);
        GuiElement centerTop = Elements.row(mc, 6,
            Elements.label(IKey.lang("mappet.gui.facade.choose_block")), this.blockSlot);
        GuiElement center = Elements.column(mc, 6, centerTop, applyAll, done);

        left.flex().w(300).h(1F);
        center.flex().w(220).h(100).anchorY(0.5F);
        right.flex().w(300).h(1F);
        /* Reserve a fixed box below each title; cells center inside it and cannot overlap text. */
        this.targetCube.flex().h(240).anchorY(0.5F);
        this.sourceCube.flex().h(240).anchorY(0.5F);

        GuiElement frame = Elements.row(mc, 16, left, center, right);
        frame.flex().relative(this.viewport).xy(0.5F, 0.5F).w(0.94F).h(0.82F).anchor(0.5F, 0.5F);
        this.root.add(frame);
        this.loadTargetFace();
    }

    private TileFacade.FaceRenderData getTargetFaceData(Direction side)
    {
        NbtCompound face = this.message.tag.getCompound(side.getName());
        BlockState state = net.minecraft.nbt.NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"));
        return new TileFacade.FaceRenderData(state, Direction.byId(face.getInt("SourceFace")));
    }

    private void selectTargetFace(Direction side)
    {
        this.targetSide = side;
        this.loadTargetFace();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.target_selected", side.getName());
    }

    private void selectSourceFace(Direction side)
    {
        this.sourceFace = side;
        this.writeCurrentFace();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.source_selected", side.getName());
    }

    private void selectStack(ItemStack stack)
    {
        if (this.loading || stack == null) return;

        if (stack.isEmpty())
        {
            this.clearCurrentFace();
            return;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem)) return;
        Block block = blockItem.getBlock();
        if (block == Blocks.AIR || block == Mappet.facadeBlock) return;

        this.selectedState = block.getDefaultState();
        this.writeCurrentFace();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.block_selected",
            Registries.BLOCK.getId(block).toString());
    }

    private void loadTargetFace()
    {
        TileFacade.FaceRenderData data = this.getTargetFaceData(this.targetSide);
        this.selectedState = data.state();
        this.sourceFace = data.sourceFace();
        this.loading = true;
        this.blockSlot.setStack(new ItemStack(this.selectedState.getBlock().asItem()));
        this.loading = false;
    }

    private void writeCurrentFace()
    {
        NbtCompound face = new NbtCompound();
        face.put("State", net.minecraft.nbt.NbtHelper.fromBlockState(this.selectedState));
        face.putInt("SourceFace", this.sourceFace.getId());
        this.message.tag.put(this.targetSide.getName(), face);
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
        this.syncPreview();
        this.status = net.minecraft.client.resource.language.I18n.translate("mappet.gui.facade.applied_all",
            Registries.BLOCK.getId(this.selectedState.getBlock()).toString());
    }

    @Override public boolean shouldPause() { return false; }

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
