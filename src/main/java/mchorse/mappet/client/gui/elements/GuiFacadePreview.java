package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Interactive 3D preview for the Texture Block editor.
 *
 * <p>Drag to orbit the block, scroll to zoom. Clicking a face selects it.
 * A wireframe is always drawn so empty (air) faces remain visible and
 * clickable.</p>
 */
public class GuiFacadePreview extends GuiModelRenderer
{
    private static final int[][] EDGES = {
        {0, 1}, {1, 2}, {2, 3}, {3, 0},
        {4, 5}, {5, 6}, {6, 7}, {7, 4},
        {0, 4}, {1, 5}, {2, 6}, {3, 7}
    };

    private static final float[][] CUBE_VERTICES = {
        {-0.5F, -0.5F, -0.5F}, {0.5F, -0.5F, -0.5F}, {0.5F, 0.5F, -0.5F}, {-0.5F, 0.5F, -0.5F},
        {-0.5F, -0.5F, 0.5F}, {0.5F, -0.5F, 0.5F}, {0.5F, 0.5F, 0.5F}, {-0.5F, 0.5F, 0.5F}
    };

    private final Function<Direction, TileFacade.FaceRenderData> faces;
    private final Consumer<Direction> callback;
    private final Sprite[] sprites = new Sprite[6];
    private final int[] tints = new int[6];

    private Direction selected = Direction.SOUTH;
    private boolean dirty = true;
    private boolean pressed;
    private int pressX;
    private int pressY;

    private final Matrix4f lastProjection = new Matrix4f();
    private final Matrix4f lastView = new Matrix4f();
    private final Matrix4f lastModel = new Matrix4f();

    public GuiFacadePreview(MinecraftClient mc, Function<Direction, TileFacade.FaceRenderData> faces, Consumer<Direction> callback)
    {
        super(mc);

        this.faces = faces;
        this.callback = callback;

        this.setPosition(0, 0, 0);
        this.setScale(2.4F);
        this.setRotation(-28F, 22F);
    }

    public void setSelected(Direction side)
    {
        this.selected = side == null ? Direction.NORTH : side;
    }

    public void invalidate()
    {
        this.dirty = true;
    }

    @Override
    protected void drawGround()
    {
        /* No grass/ground plane in the editor preview. */
    }

    @Override
    protected void drawUserModel(GuiContext context)
    {
        if (this.dirty)
        {
            this.refresh();
        }

        /*
         * GuiModelRenderer already applies the orbit camera to RenderSystem's
         * model-view matrix. The DrawContext matrix stack belongs to the 2D
         * GUI, so using it here would offset the cube by the screen position
         * of the editor. A local stack keeps the cube at the world origin.
         */
        MatrixStack matrices = new MatrixStack();
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f model = new Matrix4f(entry.getPositionMatrix());

        this.lastModel.set(model);
        this.lastView.set(RenderSystem.getModelViewMatrix());
        this.lastProjection.set(RenderSystem.getProjectionMatrix());

        VertexConsumerProvider.Immediate consumers = this.mc.getBufferBuilders().getEntityVertexConsumers();

        for (Direction side : Direction.values())
        {
            Sprite sprite = this.sprites[side.getId()];

            if (sprite == null)
            {
                continue;
            }

            VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(sprite.getAtlasId()));
            int tint = this.tints[side.getId()];

            this.drawFace(buffer, entry, side, sprite,
                ((tint >> 16) & 255) / 255F,
                ((tint >> 8) & 255) / 255F,
                (tint & 255) / 255F);
        }

        consumers.draw();

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        Direction hovered = this.pickFace(context.mouseX, context.mouseY);

        RenderSystem.lineWidth(2F);
        this.drawCubeEdges(lines, entry);

        RenderSystem.lineWidth(3F);
        this.drawFaceEdges(lines, entry, this.selected, 0.72F, 0.32F, 1F, 1F);

        if (hovered != null && hovered != this.selected)
        {
            this.drawFaceEdges(lines, entry, hovered, 1F, 1F, 1F, 0.85F);
        }

        RenderSystem.lineWidth(1F);
        consumers.draw();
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

            if (state != null && !state.isAir())
            {
                Direction sourceFace = data.sourceFace() == null ? side : data.sourceFace();
                sprite = FacadeBakedModel.resolveFaceSprite(state, sourceFace, Random.create(42L));

                if (mc.world != null)
                {
                    int color = mc.getBlockColors().getColor(state, mc.world, BlockPos.ORIGIN, 0);

                    if (color != -1)
                    {
                        tint = color & 0xffffff;
                    }
                }
            }

            this.sprites[side.getId()] = sprite;
            this.tints[side.getId()] = tint;
        }

        this.dirty = false;
    }

    private void drawFace(VertexConsumer buffer, MatrixStack.Entry entry, Direction side, Sprite sprite, float r, float g, float b)
    {
        float u0 = sprite.getMinU();
        float uSpan = sprite.getMaxU() - u0;
        float v0 = sprite.getMinV();
        float vSpan = sprite.getMaxV() - v0;
        float[] v = faceVertices(side);
        float nx = side.getOffsetX();
        float ny = side.getOffsetY();
        float nz = side.getOffsetZ();

        this.vertex(buffer, entry, v, 0, u0, uSpan, v0, vSpan, side, r, g, b, nx, ny, nz);
        this.vertex(buffer, entry, v, 3, u0, uSpan, v0, vSpan, side, r, g, b, nx, ny, nz);
        this.vertex(buffer, entry, v, 6, u0, uSpan, v0, vSpan, side, r, g, b, nx, ny, nz);
        this.vertex(buffer, entry, v, 9, u0, uSpan, v0, vSpan, side, r, g, b, nx, ny, nz);
    }

    private void vertex(VertexConsumer buffer, MatrixStack.Entry entry, float[] vertices, int offset, float u0, float uSpan, float v0, float vSpan, Direction side, float r, float g, float b, float nx, float ny, float nz)
    {
        float x = vertices[offset];
        float y = vertices[offset + 1];
        float z = vertices[offset + 2];
        float[] uv = faceUV(side, x, y, z);

        buffer.vertex(entry.getPositionMatrix(), x, y, z)
            .color(r, g, b, 1F)
            .texture(u0 + uv[0] * uSpan, v0 + uv[1] * vSpan)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
            .normal(entry.getNormalMatrix(), nx, ny, nz)
            .next();
    }

    /**
     * Same UV projection Indigo uses for {@code spriteBake(..., BAKE_LOCK_UV)},
     * so the preview matches the texture orientation of the real facade.
     */
    private static float[] faceUV(Direction side, float x, float y, float z)
    {
        float px = x + 0.5F;
        float py = y + 0.5F;
        float pz = z + 0.5F;

        return switch (side)
        {
            case EAST -> new float[] {1F - pz, 1F - py};
            case WEST -> new float[] {pz, 1F - py};
            case NORTH -> new float[] {1F - px, 1F - py};
            case SOUTH -> new float[] {px, 1F - py};
            case DOWN -> new float[] {px, 1F - pz};
            case UP -> new float[] {px, pz};
        };
    }

    private void drawCubeEdges(VertexConsumer buffer, MatrixStack.Entry entry)
    {
        for (int[] edge : EDGES)
        {
            float[] a = CUBE_VERTICES[edge[0]];
            float[] b = CUBE_VERTICES[edge[1]];

            this.line(buffer, entry, a[0] * 1.002F, a[1] * 1.002F, a[2] * 1.002F,
                b[0] * 1.002F, b[1] * 1.002F, b[2] * 1.002F, 0.55F, 0.55F, 0.62F, 0.9F);
        }
    }

    private void drawFaceEdges(VertexConsumer buffer, MatrixStack.Entry entry, Direction side, float r, float g, float b, float a)
    {
        float[] v = faceVertices(side);
        float nx = side.getOffsetX() * 0.003F;
        float ny = side.getOffsetY() * 0.003F;
        float nz = side.getOffsetZ() * 0.003F;

        this.line(buffer, entry, v[0] + nx, v[1] + ny, v[2] + nz, v[3] + nx, v[4] + ny, v[5] + nz, r, g, b, a);
        this.line(buffer, entry, v[3] + nx, v[4] + ny, v[5] + nz, v[6] + nx, v[7] + ny, v[8] + nz, r, g, b, a);
        this.line(buffer, entry, v[6] + nx, v[7] + ny, v[8] + nz, v[9] + nx, v[10] + ny, v[11] + nz, r, g, b, a);
        this.line(buffer, entry, v[9] + nx, v[10] + ny, v[11] + nz, v[0] + nx, v[1] + ny, v[2] + nz, r, g, b, a);
    }

    private void line(VertexConsumer buffer, MatrixStack.Entry entry, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a)
    {
        buffer.vertex(entry.getPositionMatrix(), x1, y1, z1).color(r, g, b, a).normal(entry.getNormalMatrix(), 0, 1, 0).next();
        buffer.vertex(entry.getPositionMatrix(), x2, y2, z2).color(r, g, b, a).normal(entry.getNormalMatrix(), 0, 1, 0).next();
    }

    private static float[] faceVertices(Direction side)
    {
        /*
         * Mirrors Fabric's QuadEmitter.square() + uvUnitSquare() order, so
         * the preview maps sprites exactly like FacadeBakedModel does.
         */
        switch (side)
        {
            case UP:
                return new float[] {-0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F};
            case DOWN:
                return new float[] {-0.5F, -0.5F, 0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F};
            case NORTH:
                return new float[] {0.5F, 0.5F, -0.5F, 0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F};
            case SOUTH:
                return new float[] {-0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F};
            case WEST:
                return new float[] {-0.5F, 0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F};
            case EAST:
                return new float[] {0.5F, 0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F};
            default:
                return new float[12];
        }
    }

    private Direction pickFace(int mouseX, int mouseY)
    {
        if (this.area == null || !this.area.isInside(mouseX, mouseY))
        {
            return null;
        }

        float ndcX = (mouseX - this.area.x) / (float) this.area.w * 2F - 1F;
        float ndcY = 1F - (mouseY - this.area.y) / (float) this.area.h * 2F;
        Matrix4f inverse = new Matrix4f(this.lastProjection)
            .mul(this.lastView)
            .mul(this.lastModel)
            .invert();

        Vector4f near = inverse.transform(new Vector4f(ndcX, ndcY, -1F, 1F));
        Vector4f far = inverse.transform(new Vector4f(ndcX, ndcY, 1F, 1F));

        if (near.w == 0F || far.w == 0F)
        {
            return null;
        }

        near.div(near.w);
        far.div(far.w);

        Vector3f origin = new Vector3f(near.x, near.y, near.z);
        Vector3f direction = new Vector3f(far.x - near.x, far.y - near.y, far.z - near.z).normalize();

        float tMin = -Float.MAX_VALUE;
        float tMax = Float.MAX_VALUE;
        int axis = -1;
        int sign = 0;

        for (int i = 0; i < 3; i++)
        {
            float o = i == 0 ? origin.x : i == 1 ? origin.y : origin.z;
            float d = i == 0 ? direction.x : i == 1 ? direction.y : direction.z;

            if (Math.abs(d) < 1.0E-6F)
            {
                if (o < -0.5F || o > 0.5F)
                {
                    return null;
                }

                continue;
            }

            float t1 = (-0.5F - o) / d;
            float t2 = (0.5F - o) / d;

            if (t1 > t2)
            {
                float temp = t1;
                t1 = t2;
                t2 = temp;
            }

            if (t1 > tMin)
            {
                tMin = t1;
                axis = i;
                sign = d > 0F ? -1 : 1;
            }

            if (t2 < tMax)
            {
                tMax = t2;
            }

            if (tMin > tMax)
            {
                return null;
            }
        }

        if (tMax < 0F || axis < 0)
        {
            return null;
        }

        if (axis == 0)
        {
            return sign < 0 ? Direction.WEST : Direction.EAST;
        }
        else if (axis == 1)
        {
            return sign < 0 ? Direction.DOWN : Direction.UP;
        }

        return sign < 0 ? Direction.NORTH : Direction.SOUTH;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (this.area.isInside(context) && context.mouseButton == 0)
        {
            this.pressed = true;
            this.pressX = context.mouseX;
            this.pressY = context.mouseY;
        }
        else
        {
            this.pressed = false;
        }

        return super.mouseClicked(context);
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        boolean click = this.pressed && Math.abs(context.mouseX - this.pressX) + Math.abs(context.mouseY - this.pressY) < 6;

        this.pressed = false;
        super.mouseReleased(context);

        if (click)
        {
            Direction face = this.pickFace(context.mouseX, context.mouseY);

            if (face != null && this.callback != null)
            {
                this.callback.accept(face);
            }
        }
    }
}
