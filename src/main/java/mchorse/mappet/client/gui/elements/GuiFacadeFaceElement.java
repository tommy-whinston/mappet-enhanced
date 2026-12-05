package mchorse.mappet.client.gui.elements;

import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Large clickable cube net. Every cell previews the actual baked sprite of that face. */
public class GuiFacadeFaceElement extends GuiElement
{
    private record FacePreview(Sprite sprite, int tint) {}

    private final Function<Direction, TileFacade.FaceRenderData> faces;
    private final Supplier<Direction> selected;
    private final Consumer<Direction> callback;

    public GuiFacadeFaceElement(MinecraftClient mc, Function<Direction, TileFacade.FaceRenderData> faces,
        Supplier<Direction> selected, Consumer<Direction> callback)
    {
        super(mc);
        this.faces = faces;
        this.selected = selected;
        this.callback = callback;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        Direction side = this.getSide(context.mouseX, context.mouseY);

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
        int cell = this.cell();
        Direction hovered = this.getSide(context.mouseX, context.mouseY);

        for (Direction side : Direction.values())
        {
            int x = this.cellX(side, cell);
            int y = this.cellY(side, cell);
            boolean active = side == this.selected.get();
            boolean hover = side == hovered;
            context.drawContext.fill(x, y, x + cell, y + cell, active ? 0xffa744d1 : hover ? 0xff5d3570 : 0xff171717);

            TileFacade.FaceRenderData data = this.faces.apply(side);
            FacePreview preview = this.getPreview(data.state(), data.sourceFace());

            if (preview.sprite() != null)
            {
                float r = ((preview.tint() >> 16) & 255) / 255F;
                float g = ((preview.tint() >> 8) & 255) / 255F;
                float b = (preview.tint() & 255) / 255F;
                context.drawContext.setShaderColor(r, g, b, 1F);
                context.drawContext.drawSprite(x + 5, y + 5, 0, cell - 10, cell - 10, preview.sprite());
                context.drawContext.setShaderColor(1F, 1F, 1F, 1F);
            }

            int border = active ? 0xffffd4ff : hover ? 0xffdb8cff : 0xff6b6b6b;
            int thickness = active ? 3 : hover ? 2 : 1;
            for (int i = 0; i < thickness; i++)
            {
                context.drawContext.drawBorder(x + i, y + i, cell - i * 2, cell - i * 2, border);
            }

            String label = side.getName().substring(0, 1).toUpperCase();
            context.drawContext.fill(x + 4, y + 4, x + 16, y + 16, 0xb0000000);
            context.drawContext.drawTextWithShadow(this.font, label, x + 6, y + 6, active ? 0xffff8cff : 0xffffff);
        }

        super.draw(context);
    }

    private FacePreview getPreview(BlockState state, Direction side)
    {
        if (state == null || state.isAir() || side == null) return new FacePreview(null, 0xffffff);
        BakedModel model = this.mc.getBlockRenderManager().getModel(state);
        BakedQuad quad = this.firstQuad(model, state, side);
        Sprite sprite = quad == null ? model.getParticleSprite() : quad.getSprite();
        int tint = 0xffffff;

        if (quad != null && quad.hasColor())
        {
            int color = this.mc.getBlockColors().getColor(state, this.mc.world, BlockPos.ORIGIN, quad.getColorIndex());
            if (color != -1) tint = color & 0xffffff;
        }

        return new FacePreview(sprite, tint);
    }

    private BakedQuad firstQuad(BakedModel model, BlockState state, Direction side)
    {
        List<BakedQuad> quads = model.getQuads(state, side, Random.create(42L));
        if (!quads.isEmpty()) return quads.get(0);

        for (BakedQuad quad : model.getQuads(state, null, Random.create(42L)))
        {
            if (quad.getFace() == side) return quad;
        }

        return null;
    }

    private Direction getSide(int mouseX, int mouseY)
    {
        int cell = this.cell();
        for (Direction side : Direction.values())
        {
            int x = this.cellX(side, cell);
            int y = this.cellY(side, cell);
            if (mouseX >= x && mouseX < x + cell && mouseY >= y && mouseY < y + cell) return side;
        }
        return null;
    }

    private int cell()
    {
        return Math.max(48, Math.min(this.area.w / 4, this.area.h / 3));
    }

    private int startX(int cell) { return this.area.x + (this.area.w - cell * 4) / 2; }
    private int startY(int cell) { return this.area.y + (this.area.h - cell * 3) / 2; }

    private int cellX(Direction side, int cell)
    {
        int column = switch (side)
        {
            case WEST -> 0;
            case NORTH, UP, DOWN -> 1;
            case EAST -> 2;
            case SOUTH -> 3;
        };
        return this.startX(cell) + column * cell;
    }

    private int cellY(Direction side, int cell)
    {
        return this.startY(cell) + (side == Direction.UP ? 0 : side == Direction.DOWN ? 2 : 1) * cell;
    }
}
