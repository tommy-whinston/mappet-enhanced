package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Single, clearly labelled cube net for selecting a facade face.
 *
 * <p>Unlike the old two-net editor there is exactly one net here: the six cells
 * are the six faces of the block being edited. Each cell previews its current
 * texture, so a new user can see the whole block at a glance.</p>
 */
public class GuiFacadeNetElement extends GuiElement
{
    private static final Direction[] NET = {
        Direction.UP,
        Direction.WEST, Direction.NORTH, Direction.EAST,
        Direction.SOUTH,
        Direction.DOWN
    };

    private static final int[][] POSITIONS = {
        {1, 0},
        {0, 1}, {1, 1}, {2, 1},
        {1, 2},
        {1, 3}
    };

    private static final int PADDING = 8;
    private static final int GAP = 4;

    private record FacePreview(Sprite sprite, Identifier texture, int tint) {}

    private final Function<Direction, TileFacade.FaceRenderData> faces;
    private final Consumer<Direction> callback;
    private final FacePreview[] previews = new FacePreview[6];

    private Direction selected = Direction.NORTH;
    private boolean dirty = true;

    public GuiFacadeNetElement(MinecraftClient mc, Function<Direction, TileFacade.FaceRenderData> faces, Consumer<Direction> callback)
    {
        super(mc);

        this.faces = faces;
        this.callback = callback;
    }

    public void setSelected(Direction side)
    {
        this.selected = side == null ? Direction.NORTH : side;
    }

    public void invalidate()
    {
        this.dirty = true;
    }

    private int cellSize()
    {
        int horizontal = (this.area.w - PADDING * 2 - GAP * 2) / 3;
        int vertical = (this.area.h - PADDING * 2 - GAP * 3) / 4;

        return Math.max(24, Math.min(horizontal, vertical));
    }

    private int startX(int cell)
    {
        return this.area.x + (this.area.w - (cell * 3 + GAP * 2)) / 2;
    }

    private int startY(int cell)
    {
        return this.area.y + (this.area.h - (cell * 4 + GAP * 3)) / 2;
    }

    private Direction getSideAt(int mouseX, int mouseY)
    {
        int cell = this.cellSize();
        int startX = this.startX(cell);
        int startY = this.startY(cell);

        for (int i = 0; i < NET.length; i++)
        {
            int x = startX + POSITIONS[i][0] * (cell + GAP);
            int y = startY + POSITIONS[i][1] * (cell + GAP);

            if (mouseX >= x && mouseX < x + cell && mouseY >= y && mouseY < y + cell)
            {
                return NET[i];
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        Direction side = this.getSideAt(context.mouseX, context.mouseY);

        if (side != null && context.mouseButton == 0)
        {
            this.callback.accept(side);

            return true;
        }

        return super.mouseClicked(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.dirty)
        {
            this.refresh();
        }

        int cell = this.cellSize();
        int startX = this.startX(cell);
        int startY = this.startY(cell);
        Direction hovered = this.getSideAt(context.mouseX, context.mouseY);

        for (int i = 0; i < NET.length; i++)
        {
            Direction side = NET[i];
            int x = startX + POSITIONS[i][0] * (cell + GAP);
            int y = startY + POSITIONS[i][1] * (cell + GAP);
            boolean active = side == this.selected;
            boolean hover = side == hovered;
            FacePreview preview = this.previews[side.getId()];

            context.drawContext.fill(x, y, x + cell, y + cell, active ? 0xcc3c1f52 : hover ? 0xcc2d2d2d : 0xaa1b1b1b);

            if (preview.sprite() != null)
            {
                float r = ((preview.tint() >> 16) & 255) / 255F;
                float g = ((preview.tint() >> 8) & 255) / 255F;
                float b = (preview.tint() & 255) / 255F;

                context.drawContext.setShaderColor(r, g, b, 1F);
                context.drawContext.drawSprite(x + 4, y + 4, 0, cell - 8, cell - 15, preview.sprite());
                context.drawContext.setShaderColor(1F, 1F, 1F, 1F);
            }
            else if (preview.texture() != null)
            {
                FacadeTextures.Dimensions dimensions = FacadeTextures.dimensions(preview.texture());

                FacadeTextures.get(preview.texture());
                context.drawContext.drawTexture(preview.texture(), x + 4, y + 4, 0F, 0F, cell - 8, cell - 15,
                    dimensions.width(), dimensions.height());
            }
            else
            {
                String empty = "—";
                int textWidth = this.font.getWidth(empty);

                context.drawContext.drawTextWithShadow(this.font, empty, x + (cell - textWidth) / 2, y + (cell - 15) / 2, 0xff777777);
            }

            int labelY = y + cell - 12;

            context.drawContext.fill(x + 1, labelY, x + cell - 1, y + cell - 1, 0x99000000);

            String label = this.capitalize(I18n.translate("mappet.direction." + side.getName()));
            int labelWidth = this.font.getWidth(label);

            context.drawContext.drawTextWithShadow(this.font, label, x + (cell - labelWidth) / 2, labelY + 2, active ? 0xffffff : 0xcccccc);

            int border = active ? 0xffc57aff : hover ? 0xffd8d8d8 : 0xff555555;

            context.drawContext.drawBorder(x, y, cell, cell, border);

            if (active)
            {
                context.drawContext.drawBorder(x + 1, y + 1, cell - 2, cell - 2, border);
            }
        }

        super.draw(context);
    }

    private String capitalize(String text)
    {
        if (text == null || text.isEmpty())
        {
            return text;
        }

        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private void refresh()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData data = this.faces.apply(side);
            BlockState state = data == null ? null : data.state();
            Identifier texture = data == null ? null : data.texture();
            Sprite sprite = null;
            int tint = 0xffffff;

            if (texture == null && state != null && !state.isAir())
            {
                Direction sourceFace = data.sourceFace() == null ? side : data.sourceFace();
                FacadeBakedModel.FaceTexture faceTexture = FacadeBakedModel.resolveFaceTexture(state, sourceFace, Random.create(42L));

                if (faceTexture != null)
                {
                    sprite = faceTexture.sprite();

                    BlockPos pos = mc.world == null ? null : (mc.player != null ? mc.player.getBlockPos() : BlockPos.ORIGIN);
                    int color = FacadeBakedModel.resolveTintColor(state, faceTexture, mc.world, pos);

                    if (color != -1)
                    {
                        tint = color & 0xffffff;
                    }
                }
            }

            this.previews[side.getId()] = new FacePreview(sprite, texture, tint);
        }

        this.dirty = false;
    }
}
