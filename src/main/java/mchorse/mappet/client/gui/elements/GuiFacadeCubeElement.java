package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Draggable 3D cube preview of the texture block being edited.
 *
 * <p>The cube is projected orthographically (so every rotated face is a
 * parallelogram) and face textures are drawn through an affine matrix, using
 * the regular DrawContext batching. Clicking a visible face selects it, while
 * dragging rotates the cube.</p>
 */
public class GuiFacadeCubeElement extends GuiElement
{
    private static final float[][] VERTICES = new float[6][12];
    private static final float[][] NORMALS = new float[6][3];
    private static final float[] SHADING = new float[6];

    private static final float DEFAULT_ROT_X = 22F;
    private static final float DEFAULT_ROT_Y = -35F;
    private static final float DRAG_SENSITIVITY = 0.55F;
    private static final float CLICK_THRESHOLD = 6F;

    private record FacePreview(Sprite sprite, Identifier texture, int tint) {}

    private record ProjectedFace(Direction side, float depth, float[] points) {}

    static
    {
        /* Local axes: +X east, +Y up, +Z north (front of the preview). */
        define(Direction.UP, 1.12F, 0F, 1F, 0F, -1F, 1F, -1F, 1F, 1F, -1F, 1F, 1F, 1F, -1F, 1F, 1F);
        define(Direction.DOWN, 0.55F, 0F, -1F, 0F, -1F, -1F, 1F, 1F, -1F, 1F, 1F, -1F, -1F, -1F, -1F, -1F);
        define(Direction.NORTH, 0.92F, 0F, 0F, 1F, -1F, 1F, 1F, 1F, 1F, 1F, 1F, -1F, 1F, -1F, -1F, 1F);
        define(Direction.SOUTH, 0.78F, 0F, 0F, -1F, 1F, 1F, -1F, -1F, 1F, -1F, -1F, -1F, -1F, 1F, -1F, -1F);
        define(Direction.WEST, 0.82F, -1F, 0F, 0F, -1F, 1F, -1F, -1F, 1F, 1F, -1F, -1F, 1F, -1F, -1F, -1F);
        define(Direction.EAST, 0.68F, 1F, 0F, 0F, 1F, 1F, 1F, 1F, 1F, -1F, 1F, -1F, -1F, 1F, -1F, 1F);
    }

    private static void define(Direction side, float shade, float nx, float ny, float nz,
        float x0, float y0, float z0, float x1, float y1, float z1,
        float x2, float y2, float z2, float x3, float y3, float z3)
    {
        int id = side.getId();

        NORMALS[id][0] = nx;
        NORMALS[id][1] = ny;
        NORMALS[id][2] = nz;
        SHADING[id] = shade;

        float[] vertices = VERTICES[id];
        vertices[0] = x0;
        vertices[1] = y0;
        vertices[2] = z0;
        vertices[3] = x1;
        vertices[4] = y1;
        vertices[5] = z1;
        vertices[6] = x2;
        vertices[7] = y2;
        vertices[8] = z2;
        vertices[9] = x3;
        vertices[10] = y3;
        vertices[11] = z3;
    }

    private final Function<Direction, TileFacade.FaceRenderData> faces;
    private final Consumer<Direction> callback;
    private final FacePreview[] previews = new FacePreview[6];

    private Direction selected = Direction.NORTH;
    private boolean dirty = true;

    private float rotX = DEFAULT_ROT_X;
    private float rotY = DEFAULT_ROT_Y;
    private float uiScale = 1F;

    private boolean dragging;
    private float dragMoved;
    private int lastMouseX;
    private int lastMouseY;
    private Direction pressedFace;

    public GuiFacadeCubeElement(MinecraftClient mc, Function<Direction, TileFacade.FaceRenderData> faces,
        Consumer<Direction> callback)
    {
        super(mc);

        this.faces = faces;
        this.callback = callback;
    }

    public void setSelected(Direction side)
    {
        this.selected = side == null ? Direction.NORTH : side;
    }

    /** Turns the cube to a flattering angle where the initially selected face is visible. */
    public void focusInitial(Direction side)
    {
        this.setSelected(side);

        if (side == null)
        {
            return;
        }

        float yaw = switch (side)
        {
            case EAST -> -90F;
            case SOUTH -> 180F;
            case WEST -> 90F;
            default -> 0F;
        };

        this.rotY = yaw - 35F;
        this.rotX = side == Direction.DOWN ? -22F : DEFAULT_ROT_X;
    }

    public void invalidate()
    {
        this.dirty = true;
    }

    public void setUiScale(float scale)
    {
        this.uiScale = scale;
    }

    public boolean isDragging()
    {
        return this.dragging;
    }

    private float radius()
    {
        return Math.min(this.area.w, this.area.h) * 0.32F;
    }

    private List<ProjectedFace> projectVisible()
    {
        float rx = (float) Math.toRadians(this.rotX);
        float ry = (float) Math.toRadians(this.rotY);
        float cosX = (float) Math.cos(rx);
        float sinX = (float) Math.sin(rx);
        float cosY = (float) Math.cos(ry);
        float sinY = (float) Math.sin(ry);
        float cx = this.area.x + this.area.w * 0.5F;
        float cy = this.area.y + this.area.h * 0.48F;
        float radius = this.radius();
        List<ProjectedFace> visible = new ArrayList<>(3);

        for (Direction side : Direction.values())
        {
            int id = side.getId();
            float[] normal = NORMALS[id];
            float nz1 = -normal[0] * sinY + normal[2] * cosY;
            float nz = normal[1] * sinX + nz1 * cosX;

            if (nz <= 0.0001F)
            {
                continue;
            }

            float[] vertices = VERTICES[id];
            float[] points = new float[8];
            float depth = 0F;

            for (int i = 0; i < 4; i++)
            {
                float x = vertices[i * 3];
                float y = vertices[i * 3 + 1];
                float z = vertices[i * 3 + 2];
                float x1 = x * cosY + z * sinY;
                float z1 = -x * sinY + z * cosY;
                float y2 = y * cosX - z1 * sinX;
                float z2 = y * sinX + z1 * cosX;

                points[i * 2] = cx + x1 * radius;
                points[i * 2 + 1] = cy - y2 * radius;
                depth += z2;
            }

            visible.add(new ProjectedFace(side, depth * 0.25F, points));
        }

        visible.sort(Comparator.comparingDouble(ProjectedFace::depth));

        return visible;
    }

    private static boolean pointInQuad(float[] p, float x, float y)
    {
        float sign = 0F;

        for (int i = 0; i < 4; i++)
        {
            float x1 = p[i * 2];
            float y1 = p[i * 2 + 1];
            int j = (i + 1) % 4;
            float x2 = p[j * 2];
            float y2 = p[j * 2 + 1];
            float cross = (x2 - x1) * (y - y1) - (y2 - y1) * (x - x1);

            if (Math.abs(cross) < 1.0E-4F)
            {
                continue;
            }

            float current = Math.signum(cross);

            if (sign == 0F)
            {
                sign = current;
            }
            else if (current != sign)
            {
                return false;
            }
        }

        return sign != 0F;
    }

    private Direction faceAt(List<ProjectedFace> faces, int mouseX, int mouseY)
    {
        for (int i = faces.size() - 1; i >= 0; i--)
        {
            ProjectedFace face = faces.get(i);

            if (pointInQuad(face.points(), mouseX, mouseY))
            {
                return face.side();
            }
        }

        return null;
    }

    private Direction getFaceAt(int mouseX, int mouseY)
    {
        if (!this.area.isInside(mouseX, mouseY))
        {
            return null;
        }

        return this.faceAt(this.projectVisible(), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (context.mouseButton == 0 && this.area.isInside(context))
        {
            this.dragging = true;
            this.dragMoved = 0F;
            this.lastMouseX = context.mouseX;
            this.lastMouseY = context.mouseY;
            this.pressedFace = this.getFaceAt(context.mouseX, context.mouseY);
            return true;
        }

        return super.mouseClicked(context);
    }

    public void drag(int mouseX, int mouseY)
    {
        if (!this.dragging)
        {
            return;
        }

        int dx = mouseX - this.lastMouseX;
        int dy = mouseY - this.lastMouseY;

        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        this.dragMoved += Math.abs(dx) + Math.abs(dy);
        this.rotY += dx * DRAG_SENSITIVITY;
        this.rotX = Math.max(-89F, Math.min(89F, this.rotX + dy * DRAG_SENSITIVITY));
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        if (this.dragging)
        {
            Direction face = this.pressedFace;

            this.dragging = false;
            this.pressedFace = null;

            if (this.dragMoved < CLICK_THRESHOLD && face != null)
            {
                this.callback.accept(face);
            }

            return;
        }

        super.mouseReleased(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.dirty)
        {
            this.refresh();
        }

        List<ProjectedFace> visible = this.projectVisible();
        Direction hovered = null;
        int primaryRgb = McLib.primaryColor.get() & 0xffffff;
        int primary = 0xff000000 | primaryRgb;
        int primaryOverlay = (0x33 << 24) | primaryRgb;

        if (!this.dragging && this.area.isInside(context))
        {
            hovered = this.faceAt(visible, context.mouseX, context.mouseY);
        }

        for (ProjectedFace face : visible)
        {
            int id = face.side().getId();
            FacePreview preview = this.previews[id];
            float shade = SHADING[id];

            if (preview != null && preview.texture() != null)
            {
                this.drawCustomTexture(context, face, preview.texture(), shade);
            }
            else if (preview != null && preview.sprite() != null)
            {
                this.drawSprite(context, face, preview.sprite(), preview.tint(), shade);
            }
            else
            {
                GuiFacadeUi.colorQuad(context, face.points(), shadeColor(0xff181818, shade));
            }

            if (face.side() == this.selected)
            {
                GuiFacadeUi.colorQuad(context, face.points(), primaryOverlay);
            }
        }

        float selectedThickness = Math.max(1.5F, 3.5F * this.uiScale);
        float hoverThickness = Math.max(1F, 1.5F * this.uiScale);

        for (ProjectedFace face : visible)
        {
            if (face.side() == this.selected)
            {
                this.drawOutline(context, face.points(), selectedThickness, primary);
            }
            else if (face.side() == hovered)
            {
                this.drawOutline(context, face.points(), hoverThickness, 0xd8ffffff);
            }
        }
    }

    private void drawOutline(GuiContext context, float[] points, float thickness, int color)
    {
        for (int i = 0; i < 4; i++)
        {
            int j = (i + 1) % 4;

            GuiFacadeUi.line(context, points[i * 2], points[i * 2 + 1],
                points[j * 2], points[j * 2 + 1], thickness, color);
        }
    }

    private static Matrix4f faceTransform(ProjectedFace face, float baseWidth, float baseHeight)
    {
        float x0 = face.points()[0];
        float y0 = face.points()[1];
        float ux = (face.points()[2] - x0) / baseWidth;
        float uy = (face.points()[3] - y0) / baseWidth;
        float vx = (face.points()[6] - x0) / baseHeight;
        float vy = (face.points()[7] - y0) / baseHeight;
        Matrix4f matrix = new Matrix4f();

        matrix.set(
            ux, uy, 0F, 0F,
            vx, vy, 0F, 0F,
            0F, 0F, 1F, 0F,
            x0, y0, 0F, 1F
        );

        return matrix;
    }

    private void drawSprite(GuiContext context, ProjectedFace face, Sprite sprite, int tint, float shade)
    {
        DrawContext draw = context.drawContext;
        MatrixStack matrices = draw.getMatrices();
        Matrix4f transform = faceTransform(face, 16F, 16F);
        float r = Math.min(1F, (((tint >> 16) & 255) / 255F) * shade);
        float g = Math.min(1F, (((tint >> 8) & 255) / 255F) * shade);
        float b = Math.min(1F, ((tint & 255) / 255F) * shade);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        draw.setShaderColor(r, g, b, 1F);
        matrices.push();
        matrices.multiplyPositionMatrix(transform);
        draw.drawSprite(0, 0, 0, 16, 16, sprite);
        matrices.pop();
        draw.setShaderColor(1F, 1F, 1F, 1F);
    }

    private void drawCustomTexture(GuiContext context, ProjectedFace face, Identifier texture, float shade)
    {
        DrawContext draw = context.drawContext;
        FacadeTextures.Dimensions dimensions = FacadeTextures.dimensions(texture);
        int width = Math.max(1, dimensions.width());
        int height = Math.max(1, dimensions.height());
        MatrixStack matrices = draw.getMatrices();
        Matrix4f transform = faceTransform(face, width, height);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        FacadeTextures.get(texture);
        draw.setShaderColor(shade, shade, shade, 1F);
        matrices.push();
        matrices.multiplyPositionMatrix(transform);
        draw.drawTexture(texture, 0, 0, 0F, 0F, width, height, width, height);
        matrices.pop();
        draw.setShaderColor(1F, 1F, 1F, 1F);
    }

    private static int shadeColor(int argb, float shade)
    {
        int red = Math.min(255, Math.round(((argb >> 16) & 255) * shade));
        int green = Math.min(255, Math.round(((argb >> 8) & 255) * shade));
        int blue = Math.min(255, Math.round((argb & 255) * shade));

        return (argb & 0xff000000) | (red << 16) | (green << 8) | blue;
    }

    private void refresh()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        BlockPos pos = mc.player == null ? BlockPos.ORIGIN : mc.player.getBlockPos();

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData data = this.faces.apply(side);
            BlockState state = data == null ? null : data.state();
            Identifier texture = data == null ? null : data.texture();
            Sprite sprite = null;
            int tint = 0xffffff;

            if (texture == null && state != null && !state.isAir())
            {
                Direction source = data.sourceFace() == null ? side : data.sourceFace();
                FacadeBakedModel.FaceTexture faceTexture = FacadeBakedModel.resolveFaceTexture(state, source, Random.create(42L));

                if (faceTexture != null)
                {
                    sprite = faceTexture.sprite();

                    if (mc.world != null)
                    {
                        int color = FacadeBakedModel.resolveTintColor(state, faceTexture, mc.world, pos);

                        if (color != -1)
                        {
                            tint = color & 0xffffff;
                        }
                    }
                }
            }

            this.previews[side.getId()] = new FacePreview(sprite, texture, tint);
        }

        this.dirty = false;
    }
}
