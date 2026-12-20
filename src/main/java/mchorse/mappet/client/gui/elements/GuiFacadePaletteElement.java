package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Row of quick material swatches for the selected facade face. */
public class GuiFacadePaletteElement extends GuiElement
{
    public static final Block[] BLOCKS = {
        Blocks.STONE, Blocks.OAK_PLANKS, Blocks.BRICKS, Blocks.SAND,
        Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.GLASS, Blocks.IRON_BLOCK
    };

    private record Preview(Sprite sprite, int tint) {}

    private final Supplier<BlockState> selectedState;
    private final Supplier<Identifier> selectedTexture;
    private final Consumer<BlockState> callback;
    private final Preview[] previews = new Preview[BLOCKS.length];

    private float uiScale = 1F;
    private boolean resolved;

    public GuiFacadePaletteElement(MinecraftClient mc, Supplier<BlockState> selectedState,
        Supplier<Identifier> selectedTexture, Consumer<BlockState> callback)
    {
        super(mc);

        this.selectedState = selectedState;
        this.selectedTexture = selectedTexture;
        this.callback = callback;
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    private int gap()
    {
        return Math.max(2, Math.round(4F * this.uiScale));
    }

    private int swatchWidth()
    {
        int gap = this.gap();
        return Math.max(8, (this.area.w - gap * (BLOCKS.length - 1)) / BLOCKS.length);
    }

    private int getIndexAt(int mouseX, int mouseY)
    {
        if (!this.area.isInside(mouseX, mouseY))
        {
            return -1;
        }

        int gap = this.gap();
        int swatch = this.swatchWidth();

        for (int i = 0; i < BLOCKS.length; i++)
        {
            int x = this.area.x + i * (swatch + gap);

            if (mouseX >= x && mouseX < x + swatch)
            {
                return i;
            }
        }

        return -1;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (context.mouseButton == 0)
        {
            int index = this.getIndexAt(context.mouseX, context.mouseY);

            if (index >= 0)
            {
                this.callback.accept(BLOCKS[index].getDefaultState());
                return true;
            }
        }

        return super.mouseClicked(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (!this.resolved)
        {
            this.resolve();
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        DrawContext draw = context.drawContext;
        int gap = this.gap();
        int swatch = this.swatchWidth();
        int border = Math.max(1, Math.round(2F * this.uiScale));
        int inset = border + Math.max(1, Math.round(2F * this.uiScale));
        int hovered = this.getIndexAt(context.mouseX, context.mouseY);
        BlockState state = this.selectedState.get();
        Identifier texture = this.selectedTexture.get();

        for (int i = 0; i < BLOCKS.length; i++)
        {
            int x = this.area.x + i * (swatch + gap);
            int y = this.area.y;
            boolean selected = texture == null && state != null && state.getBlock() == BLOCKS[i];
            boolean hover = i == hovered;
            int borderColor = selected ? 0xffe04444 : hover ? 0xffffffff : 0xff3a4048;

            draw.fill(x, y, x + swatch, y + this.area.h, 0xff111111);

            Preview preview = this.previews[i];

            if (preview != null && preview.sprite() != null)
            {
                int tint = preview.tint();

                draw.setShaderColor(((tint >> 16) & 255) / 255F, ((tint >> 8) & 255) / 255F,
                    (tint & 255) / 255F, 1F);
                draw.drawSprite(x + inset, y + inset, 0, Math.max(1, swatch - inset * 2),
                    Math.max(1, this.area.h - inset * 2), preview.sprite());
                draw.setShaderColor(1F, 1F, 1F, 1F);
            }

            if (selected)
            {
                draw.fill(x + border, y + border, x + swatch - border, y + this.area.h - border, 0x1ecc0000);
            }

            GuiFacadeUi.border(draw, x, y, swatch, this.area.h, border, borderColor);
        }
    }

    private void resolve()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        BlockPos pos = mc.player == null ? BlockPos.ORIGIN : mc.player.getBlockPos();

        for (int i = 0; i < BLOCKS.length; i++)
        {
            BlockState state = BLOCKS[i].getDefaultState();
            FacadeBakedModel.FaceTexture face = FacadeBakedModel.resolveFaceTexture(state, Direction.UP, Random.create(42L));
            int tint = 0xffffff;

            if (face != null && mc.world != null)
            {
                int color = FacadeBakedModel.resolveTintColor(state, face, mc.world, pos);

                if (color != -1)
                {
                    tint = color & 0xffffff;
                }
            }

            this.previews[i] = new Preview(face == null ? null : face.sprite(), tint);
        }

        this.resolved = true;
    }
}
