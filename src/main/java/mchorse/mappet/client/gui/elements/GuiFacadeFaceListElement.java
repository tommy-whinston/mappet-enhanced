package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Two-dimensional list of the six facade faces.
 *
 * <p>Rows are deliberately used instead of a cube net: every face has its own
 * readable label and texture preview, and there is no way to confuse the
 * facade net with the source-block net.</p>
 */
public class GuiFacadeFaceListElement extends GuiElement
{
    private static final Direction[] FACES = {
        Direction.NORTH, Direction.EAST, Direction.SOUTH,
        Direction.WEST, Direction.UP, Direction.DOWN
    };

    private static final int GAP = 4;

    private record FacePreview(Sprite sprite, int tint, String name) {}

    private final Function<Direction, TileFacade.FaceRenderData> faces;
    private final Consumer<Direction> callback;
    private final FacePreview[] previews = new FacePreview[6];

    private Direction selected = Direction.NORTH;
    private boolean dirty = true;

    public GuiFacadeFaceListElement(MinecraftClient mc, Function<Direction, TileFacade.FaceRenderData> faces, Consumer<Direction> callback)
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

    private int rowHeight()
    {
        return Math.max(34, Math.min(58, (this.area.h - GAP * 5) / 6));
    }

    private int startY(int rowHeight)
    {
        int height = rowHeight * 6 + GAP * 5;

        return this.area.y + Math.max(0, (this.area.h - height) / 2);
    }

    private Direction getSideAt(int mouseX, int mouseY)
    {
        int rowHeight = this.rowHeight();
        int startY = this.startY(rowHeight);

        for (int i = 0; i < FACES.length; i++)
        {
            int y = startY + i * (rowHeight + GAP);

            if (mouseX >= this.area.x + 4 && mouseX < this.area.ex() - 4 && mouseY >= y && mouseY < y + rowHeight)
            {
                return FACES[i];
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

        context.drawContext.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), 0x44000000);

        int rowHeight = this.rowHeight();
        int startY = this.startY(rowHeight);
        Direction hovered = this.getSideAt(context.mouseX, context.mouseY);

        for (int i = 0; i < FACES.length; i++)
        {
            Direction side = FACES[i];
            int x = this.area.x + 4;
            int y = startY + i * (rowHeight + GAP);
            int width = this.area.w - 8;
            boolean active = side == this.selected;
            boolean hover = side == hovered;
            int background = active ? 0xcc3c1f52 : hover ? 0xcc2d2d2d : 0xaa1b1b1b;

            context.drawContext.fill(x, y, x + width, y + rowHeight, background);

            if (active)
            {
                context.drawContext.fill(x, y, x + 3, y + rowHeight, 0xffb65cff);
            }

            int border = active ? 0xffc57aff : hover ? 0xffd8d8d8 : 0xff555555;

            context.drawContext.drawBorder(x, y, width, rowHeight, border);

            int previewSize = rowHeight - 12;
            int previewX = x + 8;
            int previewY = y + 6;
            FacePreview preview = this.previews[side.getId()];

            context.drawContext.fill(previewX, previewY, previewX + previewSize, previewY + previewSize, 0xff101010);
            context.drawContext.drawBorder(previewX, previewY, previewSize, previewSize, 0xff444444);

            if (preview.sprite() != null)
            {
                float r = ((preview.tint() >> 16) & 255) / 255F;
                float g = ((preview.tint() >> 8) & 255) / 255F;
                float b = (preview.tint() & 255) / 255F;

                context.drawContext.setShaderColor(r, g, b, 1F);
                context.drawContext.drawSprite(previewX + 2, previewY + 2, 0, previewSize - 4, previewSize - 4, preview.sprite());
                context.drawContext.setShaderColor(1F, 1F, 1F, 1F);
            }
            else
            {
                String empty = "—";
                int textWidth = this.font.getWidth(empty);

                context.drawContext.drawTextWithShadow(this.font, empty,
                    previewX + (previewSize - textWidth) / 2, previewY + previewSize / 2 - 4, 0xff777777);
            }

            int textX = previewX + previewSize + 10;
            int maxWidth = x + width - textX - 8;
            String faceName = this.capitalize(I18n.translate("mappet.direction." + side.getName()));
            String material = preview.name().isEmpty() ? I18n.translate("mappet.gui.facade.empty") : preview.name();

            material = this.font.trimToWidth(material, Math.max(10, maxWidth));

            context.drawContext.drawTextWithShadow(this.font, faceName, textX, y + 7, active ? 0xffffff : 0xdddddd);
            context.drawContext.drawTextWithShadow(this.font, material, textX, y + 7 + 11, active ? 0xd8c0ff : 0x999999);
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
            Sprite sprite = null;
            int tint = 0xffffff;
            String name = "";

            if (state != null && !state.isAir())
            {
                Direction sourceFace = data.sourceFace() == null ? side : data.sourceFace();

                sprite = FacadeBakedModel.resolveFaceSprite(state, sourceFace, Random.create(42L));
                name = state.getBlock().getName().getString();

                if (mc.world != null)
                {
                    int color = mc.getBlockColors().getColor(state, mc.world, BlockPos.ORIGIN, 0);

                    if (color != -1)
                    {
                        tint = color & 0xffffff;
                    }
                }
            }

            this.previews[side.getId()] = new FacePreview(sprite, tint, name);
        }

        this.dirty = false;
    }
}
