package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.function.Supplier;

/** Small preview of the texture that will be applied to the selected face. */
public class GuiFacadeTextureElement extends GuiElement
{
    private final Supplier<BlockState> state;
    private final Supplier<Identifier> texture;
    private final Supplier<Direction> side;

    private Sprite sprite;
    private Identifier textureId;
    private int tint = 0xffffff;
    private boolean dirty = true;

    public GuiFacadeTextureElement(MinecraftClient mc, Supplier<BlockState> state, Supplier<Identifier> texture, Supplier<Direction> side)
    {
        super(mc);

        this.state = state;
        this.texture = texture;
        this.side = side;
    }

    public void invalidate()
    {
        this.dirty = true;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.dirty)
        {
            this.refresh();
        }

        int x = this.area.x;
        int y = this.area.y;
        int w = this.area.w;
        int h = this.area.h;

        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        context.drawContext.fill(x, y, x + w, y + h, 0xff101010);
        context.drawContext.drawBorder(x, y, w, h, 0xff555555);

        if (this.sprite == null && this.textureId == null)
        {
            String empty = "—";
            int textWidth = this.font.getWidth(empty);

            context.drawContext.drawTextWithShadow(this.font, empty, x + (w - textWidth) / 2, y + h / 2 - 4, 0xff777777);

            return;
        }

        if (this.textureId != null)
        {
            Identifier texture = FacadeTextures.resolve(this.textureId);
            FacadeTextures.Dimensions dimensions = FacadeTextures.dimensions(texture);

            FacadeTextures.get(texture);
            context.drawContext.drawTexture(texture, x + 3, y + 3, 0F, 0F, w - 6, h - 6,
                dimensions.width(), dimensions.height());

            return;
        }

        float r = ((this.tint >> 16) & 255) / 255F;
        float g = ((this.tint >> 8) & 255) / 255F;
        float b = (this.tint & 255) / 255F;

        context.drawContext.setShaderColor(r, g, b, 1F);
        context.drawContext.drawSprite(x + 3, y + 3, 0, w - 6, h - 6, this.sprite);
        context.drawContext.setShaderColor(1F, 1F, 1F, 1F);
    }

    private void refresh()
    {
        BlockState state = this.state.get();
        Direction side = this.side.get();
        MinecraftClient mc = MinecraftClient.getInstance();

        this.sprite = null;
        this.textureId = this.texture.get();
        this.tint = 0xffffff;

        if (this.textureId == null && state != null && !state.isAir())
        {
            FacadeBakedModel.FaceTexture faceTexture = FacadeBakedModel.resolveFaceTexture(state, side == null ? Direction.NORTH : side, Random.create(42L));

            if (faceTexture != null)
            {
                this.sprite = faceTexture.sprite();

                BlockPos pos = mc.world == null ? null : (mc.player != null ? mc.player.getBlockPos() : BlockPos.ORIGIN);
                int color = FacadeBakedModel.resolveTintColor(state, faceTexture, mc.world, pos);

                if (color != -1)
                {
                    this.tint = color & 0xffffff;
                }
            }
        }

        this.dirty = false;
    }
}
