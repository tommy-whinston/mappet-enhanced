package mchorse.mappet.client.gui.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeMeshRenderer;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Draggable 3D preview of the texture block.
 *
 * <p>The preview renders the quads of the current shape template (cube, slab,
 * stairs, fence, door and so on) with the face materials or custom textures
 * substituted in, using a simple orthographic projection. Each part can use
 * its own face data, which lets a door preview show both halves with their
 * separate textures. Clicking a visible quad of the edited part selects the
 * facade face it belongs to, dragging rotates the preview.</p>
 */
public class GuiFacadeCubeElement extends GuiElement
{
    private static final float DEFAULT_ROT_X = 22F;
    private static final float DEFAULT_ROT_Y = -35F;
    private static final float DRAG_SENSITIVITY = 0.55F;
    private static final float CLICK_THRESHOLD = 6F;
    private static final float MIN_ZOOM = 0.45F;
    private static final float MAX_ZOOM = 5.0F;
    private static final float ZOOM_STEP = 1.15F;

    private static final float[] SHADING = new float[6];

    static
    {
        SHADING[Direction.UP.getId()] = 1.12F;
        SHADING[Direction.DOWN.getId()] = 0.55F;
        SHADING[Direction.NORTH.getId()] = 0.78F;
        SHADING[Direction.SOUTH.getId()] = 0.92F;
        SHADING[Direction.WEST.getId()] = 0.80F;
        SHADING[Direction.EAST.getId()] = 0.68F;
    }

    /** One shape template rendered in the preview. */
    public record PreviewPart(BlockState templateState, float yOffset,
        Function<Direction, TileFacade.FaceRenderData> faces, boolean fallbackDominant, boolean interactive,
        String tintType, String model, FacadeForm form, Direction rotationFront, Direction rotationUp)
    {
        public PreviewPart(BlockState templateState, float yOffset,
            Function<Direction, TileFacade.FaceRenderData> faces, boolean fallbackDominant, boolean interactive)
        {
            this(templateState, yOffset, faces, fallbackDominant, interactive, null, null, null, Direction.NORTH, Direction.UP);
        }

        public PreviewPart(BlockState templateState, float yOffset,
            Function<Direction, TileFacade.FaceRenderData> faces, boolean fallbackDominant, boolean interactive,
            String tintType)
        {
            this(templateState, yOffset, faces, fallbackDominant, interactive, tintType, null, null, Direction.NORTH,
                Direction.UP);
        }

        public PreviewPart(BlockState templateState, float yOffset,
            Function<Direction, TileFacade.FaceRenderData> faces, boolean fallbackDominant, boolean interactive,
            String tintType, String model, FacadeForm form)
        {
            this(templateState, yOffset, faces, fallbackDominant, interactive, tintType, model, form,
                Direction.NORTH, Direction.UP);
        }
    }

    /** One translucent/wireframe hitbox box in block-local -1..2 coordinates. */
    public record PreviewBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color) {}

    private record FacePreview(Sprite sprite, Identifier texture, int tint) {}

    private static final class QuadDef
    {
        final Direction face;
        final int partIndex;
        final boolean interactive;
        final FacePreview preview;
        final float[] vertices;
        final float[] uvs;
        final float nx;
        final float ny;
        final float nz;

        QuadDef(Direction face, int partIndex, boolean interactive, FacePreview preview, float[] vertices, float[] uvs,
            float nx, float ny, float nz)
        {
            this.face = face;
            this.partIndex = partIndex;
            this.interactive = interactive;
            this.preview = preview;
            this.vertices = vertices;
            this.uvs = uvs;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }
    }

    private static final class ProjectedQuad
    {
        final QuadDef quad;
        final Direction face;
        final float[] points;
        final float depth;
        final boolean frontFacing;

        ProjectedQuad(QuadDef quad, Direction face, float[] points, float depth, boolean frontFacing)
        {
            this.quad = quad;
            this.face = face;
            this.points = points;
            this.depth = depth;
            this.frontFacing = frontFacing;
        }
    }

    private final Supplier<List<PreviewPart>> parts;
    private Supplier<List<PreviewBox>> boxes = () -> List.of();
    private final BiConsumer<Direction, Integer> callback;
    private final List<QuadDef> geometry = new ArrayList<>();

    private Direction selected = Direction.NORTH;
    private boolean dirty = true;

    private float rotX = DEFAULT_ROT_X;
    private float rotY = DEFAULT_ROT_Y;
    private float zoom = 1F;
    private float panX = 0F;
    private float panY = 0F;
    private float uiScale = 1F;
    private float fitScale = 1F;
    private float groundY = -1F;

    private boolean dragging;
    private boolean panning;
    private float dragMoved;
    private int lastMouseX;
    private int lastMouseY;
    private Direction pressedFace;
    private int pressedPart = -1;

    public GuiFacadeCubeElement(MinecraftClient mc, BiConsumer<Direction, Integer> callback, Supplier<List<PreviewPart>> parts)
    {
        super(mc);

        this.callback = callback;
        this.parts = parts;
    }

    public void setSelected(Direction side)
    {
        this.selected = side == null ? Direction.NORTH : side;
    }

    public void setBoxes(Supplier<List<PreviewBox>> boxes)
    {
        this.boxes = boxes == null ? () -> List.of() : boxes;
    }

    /** Turns the preview to a flattering angle where the initially selected face is visible. */
    public void focusInitial(Direction side)
    {
        this.setSelected(side);

        if (side == null)
        {
            return;
        }

        float yaw = switch (side)
        {
            case SOUTH -> 0F;
            case EAST -> -90F;
            case NORTH -> 180F;
            case WEST -> 90F;
            default -> 0F;
        };

        this.rotY = yaw - 35F;
        this.rotX = side == Direction.DOWN ? -22F : DEFAULT_ROT_X;
        this.panX = 0F;
        this.panY = 0F;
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
        return Math.min(this.area.w, this.area.h) * 0.27F * this.fitScale * this.zoom;
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (this.area.isInside(context) && context.mouseWheel != 0)
        {
            float step = context.mouseWheel < 0 ? ZOOM_STEP : 1F / ZOOM_STEP;

            this.zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, this.zoom * step));

            return true;
        }

        return super.mouseScrolled(context);
    }

    private List<ProjectedQuad> projectAll()
    {
        float rx = (float) Math.toRadians(this.rotX);
        float ry = (float) Math.toRadians(this.rotY);
        float cosX = (float) Math.cos(rx);
        float sinX = (float) Math.sin(rx);
        float cosY = (float) Math.cos(ry);
        float sinY = (float) Math.sin(ry);
        float radius = this.radius();
        float cx = this.area.x + this.area.w * 0.5F + this.panX * radius;
        float cy = this.area.y + this.area.h * 0.5F + this.panY * radius;
        List<ProjectedQuad> visible = new ArrayList<>(this.geometry.size());

        for (QuadDef quad : this.geometry)
        {
            float nx1 = quad.nx * cosY + quad.nz * sinY;
            float nz1 = -quad.nx * sinY + quad.nz * cosY;
            boolean frontFacing = quad.ny * sinX + nz1 * cosX > 0.0001F;
            float[] points = new float[8];
            float depth = 0F;

            for (int i = 0; i < 4; i++)
            {
                float x = quad.vertices[i * 3];
                float y = quad.vertices[i * 3 + 1];
                float z = quad.vertices[i * 3 + 2];
                float x1 = x * cosY + z * sinY;
                float z1 = -x * sinY + z * cosY;
                float y2 = y * cosX - z1 * sinX;

                points[i * 2] = cx + x1 * radius;
                points[i * 2 + 1] = cy - y2 * radius;
                depth += y * sinX + z1 * cosX;
            }

            visible.add(new ProjectedQuad(quad, quad.face, points, depth * 0.25F, frontFacing));
        }

        return visible;
    }

    /** Backface-culled quads sorted from farthest to nearest. */
    private static List<ProjectedQuad> visibleOnly(List<ProjectedQuad> all)
    {
        List<ProjectedQuad> visible = new ArrayList<ProjectedQuad>(all.size());

        for (ProjectedQuad quad : all)
        {
            if (quad.frontFacing)
            {
                visible.add(quad);
            }
        }

        visible.sort(Comparator.comparingDouble(q -> q.depth));

        return visible;
    }

    private List<ProjectedQuad> projectVisible()
    {
        return visibleOnly(this.projectAll());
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

    private ProjectedQuad quadAt(List<ProjectedQuad> quads, int mouseX, int mouseY)
    {
        for (int i = quads.size() - 1; i >= 0; i--)
        {
            ProjectedQuad quad = quads.get(i);

            if (pointInQuad(quad.points, mouseX, mouseY))
            {
                return quad;
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if ((context.mouseButton == 0 || context.mouseButton == 1) && this.area.isInside(context))
        {
            this.dragging = true;
            this.dragMoved = 0F;
            this.lastMouseX = context.mouseX;
            this.lastMouseY = context.mouseY;

            if (context.mouseButton == 0)
            {
                this.panning = false;
                ProjectedQuad pressed = this.quadAt(this.projectVisible(), context.mouseX, context.mouseY);
                this.pressedFace = pressed == null ? null : pressed.face;
                this.pressedPart = pressed == null ? -1 : pressed.quad.partIndex;
            }
            else
            {
                /* Right mouse button pans the camera, never picks a face. */
                this.panning = true;
                this.pressedFace = null;
                this.pressedPart = -1;
            }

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

        if (this.panning)
        {
            float radius = Math.max(1F, this.radius());

            this.panX += dx / radius;
            this.panY += dy / radius;
        }
        else
        {
            this.rotY += dx * DRAG_SENSITIVITY;
            this.rotX = Math.max(-89F, Math.min(89F, this.rotX + dy * DRAG_SENSITIVITY));
        }
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        if (this.dragging)
        {
            Direction face = this.pressedFace;
            int part = this.pressedPart;

            this.dragging = false;
            this.panning = false;
            this.pressedFace = null;
            this.pressedPart = -1;

            if (this.dragMoved < CLICK_THRESHOLD && face != null)
            {
                this.callback.accept(face, part);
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

        if (this.area.w <= 0 || this.area.h <= 0)
        {
            return;
        }

        if (this.dragging)
        {
            this.drag(context.mouseX, context.mouseY);
        }

        GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);
        this.drawGroundGrid(context);

        List<ProjectedQuad> all = this.projectAll();
        List<ProjectedQuad> visible = visibleOnly(all);
        ProjectedQuad hovered = null;
        int primaryRgb = McLib.primaryColor.get() & 0xffffff;
        int primary = 0xff000000 | primaryRgb;
        int primaryOverlay = (0x0A << 24) | primaryRgb;

        if (!this.dragging && this.area.isInside(context))
        {
            hovered = this.quadAt(visible, context.mouseX, context.mouseY);
        }

        for (ProjectedQuad quad : visible)
        {
            this.drawQuad(context, quad);
        }

        for (ProjectedQuad quad : visible)
        {
            if (quad.frontFacing && quad.quad.interactive && quad.face == this.selected
                && quad.quad.preview != null
                && (quad.quad.preview.texture() != null || quad.quad.preview.sprite() != null))
            {
                GuiFacadeUi.colorQuad(context, quad.points, primaryOverlay);
            }
        }

        float selectedThickness = Math.max(1F, 1.2F * this.uiScale);
        float hoverThickness = Math.max(1F, 0.9F * this.uiScale);

        /* Faces are backface-culled, but the selected face outline is kept as
           a guide even when the selected side is currently turned away. */
        for (ProjectedQuad quad : all)
        {
            if (quad.quad.interactive && quad.face == this.selected)
            {
                this.drawOutline(context, quad.points, selectedThickness, primary);
            }
        }

        if (hovered != null)
        {
            this.drawOutline(context, hovered.points, hoverThickness, 0xd8ffffff);
        }

        this.drawPreviewBoxes(context);
        GuiDraw.unscissor(context);
    }

    private void drawPreviewBoxes(GuiContext context)
    {
        List<PreviewBox> list = this.boxes.get();

        if (list == null || list.isEmpty())
        {
            return;
        }

        float rx = (float) Math.toRadians(this.rotX);
        float ry = (float) Math.toRadians(this.rotY);
        float cosX = (float) Math.cos(rx);
        float sinX = (float) Math.sin(rx);
        float cosY = (float) Math.cos(ry);
        float sinY = (float) Math.sin(ry);
        float radius = this.radius();
        float cx = this.area.x + this.area.w * 0.5F + this.panX * radius;
        float cy = this.area.y + this.area.h * 0.5F + this.panY * radius;
        float edgeThickness = Math.max(1F, 1.4F * this.uiScale);
        int[][] faces = {{0, 4, 5, 1}, {2, 3, 7, 6}, {0, 1, 3, 2}, {4, 6, 7, 5}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        float[][] normals = {{0F, -1F, 0F}, {0F, 1F, 0F}, {0F, 0F, -1F}, {0F, 0F, 1F}, {-1F, 0F, 0F}, {1F, 0F, 0F}};
        int[][] edges = {
            {0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3},
            {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        for (PreviewBox box : list)
        {
            float minX = Math.min(box.minX(), box.maxX());
            float maxX = Math.max(box.minX(), box.maxX());
            float minY = Math.min(box.minY(), box.maxY());
            float maxY = Math.max(box.minY(), box.maxY());
            float minZ = Math.min(box.minZ(), box.maxZ());
            float maxZ = Math.max(box.minZ(), box.maxZ());

            if (maxX - minX <= 0F || maxY - minY <= 0F || maxZ - minZ <= 0F)
            {
                continue;
            }

            float[][] points = new float[8][];

            for (int i = 0; i < 8; i++)
            {
                float x = (i & 1) != 0 ? maxX : minX;
                float y = (i & 2) != 0 ? maxY : minY;
                float z = (i & 4) != 0 ? maxZ : minZ;
                float vx = (x - 0.5F) * 2F;
                float vy = (y - 0.5F) * 2F;
                float vz = (z - 0.5F) * 2F;
                float x1 = vx * cosY + vz * sinY;
                float z1 = -vx * sinY + vz * cosY;
                float y2 = vy * cosX - z1 * sinX;

                points[i] = new float[] {cx + x1 * radius, cy - y2 * radius};
            }

            int rgb = box.color() & 0xffffff;
            int faceColor = (0x20 << 24) | rgb;
            int edgeColor = (0xee << 24) | rgb;

            for (int f = 0; f < faces.length; f++)
            {
                float[] normal = normals[f];
                float nx1 = normal[0] * cosY + normal[2] * sinY;
                float nz1 = -normal[0] * sinY + normal[2] * cosY;

                if (normal[1] * sinX + nz1 * cosX <= 0.0001F)
                {
                    continue;
                }

                int[] face = faces[f];
                float[] quadPoints = {
                    points[face[0]][0], points[face[0]][1],
                    points[face[1]][0], points[face[1]][1],
                    points[face[2]][0], points[face[2]][1],
                    points[face[3]][0], points[face[3]][1]
                };

                GuiFacadeUi.colorQuad(context, quadPoints, faceColor);
            }

            for (int[] edge : edges)
            {
                GuiFacadeUi.line(context, points[edge[0]][0], points[edge[0]][1],
                    points[edge[1]][0], points[edge[1]][1], edgeThickness, edgeColor);
            }
        }
    }

    private void drawGroundGrid(GuiContext context)
    {
        float rx = (float) Math.toRadians(this.rotX);
        float ry = (float) Math.toRadians(this.rotY);
        float cosX = (float) Math.cos(rx);
        float sinX = (float) Math.sin(rx);
        float cosY = (float) Math.cos(ry);
        float sinY = (float) Math.sin(ry);
        float radius = this.radius();
        float cx = this.area.x + this.area.w * 0.5F + this.panX * radius;
        float cy = this.area.y + this.area.h * 0.5F + this.panY * radius;
        float y = this.groundY;
        int coarse = 0x6690a2b5;
        int fine = 0x3d8fa2b8;

        for (float line : new float[] {-3F, -1F, 1F, 3F})
        {
            this.drawGridLine(context, -3F, y, line, 3F, y, line, 1F, coarse,
                cosX, sinX, cosY, sinY, cx, cy, radius);
            this.drawGridLine(context, line, y, -3F, line, y, 3F, 1F, coarse,
                cosX, sinX, cosY, sinY, cx, cy, radius);
        }

        for (int i = 1; i < 16; i++)
        {
            float line = -1F + i * (2F / 16F);

            this.drawGridLine(context, -1F, y, line, 1F, y, line, 0.75F, fine,
                cosX, sinX, cosY, sinY, cx, cy, radius);
            this.drawGridLine(context, line, y, -1F, line, y, 1F, 0.75F, fine,
                cosX, sinX, cosY, sinY, cx, cy, radius);
        }

        /* X (red) and Z (blue) axes along the front edges of the centre cell. */
        this.drawGridLine(context, -1F, y, 1F, 1F, y, 1F, 1.8F, 0xd9ff4b4b,
            cosX, sinX, cosY, sinY, cx, cy, radius);
        this.drawGridLine(context, 1F, y, -1F, 1F, y, 1F, 1.8F, 0xd94d88ff,
            cosX, sinX, cosY, sinY, cx, cy, radius);

        /* Direction marker pointing toward the north label (Minecraft north is -Z). */
        float[] base = this.projectPoint(0F, y, -1.25F, cosX, sinX, cosY, sinY, cx, cy, radius);
        float[] tip = this.projectPoint(0F, y, -2F, cosX, sinX, cosY, sinY, cx, cy, radius);
        float[] wingLeft = this.projectPoint(-0.14F, y, -1.8F, cosX, sinX, cosY, sinY, cx, cy, radius);
        float[] wingRight = this.projectPoint(0.14F, y, -1.8F, cosX, sinX, cosY, sinY, cx, cy, radius);
        int compass = 0xbfc8d0dc;

        GuiFacadeUi.line(context, base[0], base[1], tip[0], tip[1], 1.2F, compass);
        GuiFacadeUi.line(context, tip[0], tip[1], wingLeft[0], wingLeft[1], 1.2F, compass);
        GuiFacadeUi.line(context, tip[0], tip[1], wingRight[0], wingRight[1], 1.2F, compass);

        float[] label = this.projectPoint(0F, y, -2.35F, cosX, sinX, cosY, sinY, cx, cy, radius);
        int textWidth = this.font.getWidth("N");

        GuiFacadeUi.drawText(context, this.font, "N", label[0] - textWidth * 0.5F, label[1] - 4F,
            0xccd8e0ea, true, 1F);
    }

    private void drawGridLine(GuiContext context, float x1, float y1, float z1,
        float x2, float y2, float z2, float thickness, int color,
        float cosX, float sinX, float cosY, float sinY, float cx, float cy, float radius)
    {
        float[] a = this.projectPoint(x1, y1, z1, cosX, sinX, cosY, sinY, cx, cy, radius);
        float[] b = this.projectPoint(x2, y2, z2, cosX, sinX, cosY, sinY, cx, cy, radius);

        GuiFacadeUi.line(context, a[0], a[1], b[0], b[1], thickness, color);
    }

    private float[] projectPoint(float x, float y, float z,
        float cosX, float sinX, float cosY, float sinY, float cx, float cy, float radius)
    {
        float x1 = x * cosY + z * sinY;
        float z1 = -x * sinY + z * cosY;
        float y2 = y * cosX - z1 * sinX;

        return new float[] {cx + x1 * radius, cy - y2 * radius};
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

    private void drawQuad(GuiContext context, ProjectedQuad projected)
    {
        Direction face = projected.face;
        FacePreview preview = projected.quad.preview;
        float shade = SHADING[face.getId()];

        if (preview != null && preview.texture() != null)
        {
            Identifier texture = FacadeTextures.resolve(preview.texture());
            int tint = preview.tint();
            float red = Math.min(1F, (((tint >> 16) & 255) / 255F) * shade);
            float green = Math.min(1F, (((tint >> 8) & 255) / 255F) * shade);
            float blue = Math.min(1F, ((tint & 255) / 255F) * shade);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            FacadeTextures.get(texture);
            GuiFacadeUi.texturedQuad(context, projected.points, projected.quad.uvs, texture,
                red, green, blue, 1F);
            return;
        }

        if (preview != null && preview.sprite() != null)
        {
            Sprite sprite = preview.sprite();
            float[] uvs = new float[8];
            float spanU = sprite.getMaxU() - sprite.getMinU();
            float spanV = sprite.getMaxV() - sprite.getMinV();

            for (int i = 0; i < 4; i++)
            {
                uvs[i * 2] = sprite.getMinU() + projected.quad.uvs[i * 2] * spanU;
                uvs[i * 2 + 1] = sprite.getMinV() + projected.quad.uvs[i * 2 + 1] * spanV;
            }

            int tint = preview.tint();
            float red = Math.min(1F, (((tint >> 16) & 255) / 255F) * shade);
            float green = Math.min(1F, (((tint >> 8) & 255) / 255F) * shade);
            float blue = Math.min(1F, ((tint & 255) / 255F) * shade);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiFacadeUi.texturedQuad(context, projected.points, uvs, sprite.getAtlasId(), red, green, blue, 1F);
            return;
        }

        /* Cleared or untextured faces stay transparent; only the outline marks selection. */
    }

    private void refresh()
    {
        this.geometry.clear();
        List<PreviewPart> parts = this.parts.get();
        MinecraftClient mc = MinecraftClient.getInstance();
        BlockPos pos = mc.player == null ? BlockPos.ORIGIN : mc.player.getBlockPos();
        float maxExtent = 1F;
        float minY = Float.MAX_VALUE;

        if (parts != null)
        {
            for (int partIndex = 0; partIndex < parts.size(); partIndex++)
            {
                PreviewPart part = parts.get(partIndex);

                if (part.templateState() == null)
                {
                    continue;
                }

                FacePreview[] previews = this.resolvePreviews(part, mc, pos);
                List<QuadDef> meshQuads = this.createMeshQuads(part, partIndex, previews);

                if (meshQuads != null)
                {
                    for (QuadDef def : meshQuads)
                    {
                        for (int i = 0; i < 4; i++)
                        {
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3]));
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3 + 1]));
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3 + 2]));
                            minY = Math.min(minY, def.vertices[i * 3 + 1]);
                        }

                        this.geometry.add(def);
                    }

                    continue;
                }

                List<BakedQuad> quads = this.collectQuads(part.templateState());

                for (BakedQuad quad : quads)
                {
                    QuadDef def = this.createQuad(quad, part, partIndex, previews);

                    if (def != null)
                    {
                        for (int i = 0; i < 4; i++)
                        {
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3]));
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3 + 1]));
                            maxExtent = Math.max(maxExtent, Math.abs(def.vertices[i * 3 + 2]));
                            minY = Math.min(minY, def.vertices[i * 3 + 1]);
                        }

                        this.geometry.add(def);
                    }
                }
            }
        }

        List<PreviewBox> boxList = this.boxes.get();

        if (boxList != null)
        {
            for (PreviewBox box : boxList)
            {
                float boxMinX = Math.min(box.minX(), box.maxX()) - 0.5F;
                float boxMaxX = Math.max(box.minX(), box.maxX()) - 0.5F;
                float boxMinY = Math.min(box.minY(), box.maxY()) - 0.5F;
                float boxMaxY = Math.max(box.minY(), box.maxY()) - 0.5F;
                float boxMinZ = Math.min(box.minZ(), box.maxZ()) - 0.5F;
                float boxMaxZ = Math.max(box.minZ(), box.maxZ()) - 0.5F;

                maxExtent = Math.max(maxExtent, Math.abs(boxMinX * 2F));
                maxExtent = Math.max(maxExtent, Math.abs(boxMaxX * 2F));
                maxExtent = Math.max(maxExtent, Math.abs(boxMinY * 2F));
                maxExtent = Math.max(maxExtent, Math.abs(boxMaxY * 2F));
                maxExtent = Math.max(maxExtent, Math.abs(boxMinZ * 2F));
                maxExtent = Math.max(maxExtent, Math.abs(boxMaxZ * 2F));
            }
        }

        this.fitScale = 1F / maxExtent;
        this.groundY = minY == Float.MAX_VALUE ? -1F : minY;
        this.dirty = false;
    }

    private FacePreview[] resolvePreviews(PreviewPart part, MinecraftClient mc, BlockPos pos)
    {
        TileFacade.FaceRenderData[] data = new TileFacade.FaceRenderData[6];

        for (Direction side : Direction.values())
        {
            data[side.getId()] = part.faces().apply(side);
        }

        BlockState dominant = dominantMaterial(data);
        FacePreview[] previews = new FacePreview[6];
        BlockRenderView view = mc.world;
        int blockTint = part.tintType() == null ? -1
            : mchorse.mappet.client.CustomBlockTint.blockTintColor(part.tintType(), view, pos);

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData faceData = data[side.getId()];
            BlockState state = faceData == null ? null : faceData.state();
            Identifier texture = faceData == null ? null : faceData.texture();
            Direction source = faceData == null || faceData.sourceFace() == null ? side : faceData.sourceFace();
            Sprite sprite = null;
            int tint = 0xffffff;

            if (texture == null && (state == null || state.isAir()) && part.fallbackDominant())
            {
                state = dominant;
            }

            if (texture == null && state != null && !state.isAir())
            {
                FacadeBakedModel.FaceTexture faceTexture = FacadeBakedModel.resolveFaceTexture(state, source, Random.create(42L));

                if (faceTexture != null)
                {
                    sprite = faceTexture.sprite();

                    /* resolveTintColor falls back to the item/map colour when
                       no world is available (e.g. previews outside a world). */
                    int color = FacadeBakedModel.resolveTintColor(state, faceTexture, view, view == null ? null : pos);

                    if (color != -1)
                    {
                        tint = color & 0xffffff;
                    }
                }
            }
            else if (texture != null && blockTint != -1)
            {
                tint = blockTint;
            }

            previews[side.getId()] = new FacePreview(sprite, texture, tint);
        }

        return previews;
    }

    private List<BakedQuad> collectQuads(BlockState templateState)
    {
        List<BakedQuad> quads = new ArrayList<>();

        try
        {
            BakedModel model = MinecraftClient.getInstance().getBlockRenderManager().getModel(templateState);
            Random random = Random.create(42L);

            for (Direction direction : Direction.values())
            {
                quads.addAll(model.getQuads(templateState, direction, random));
            }

            quads.addAll(model.getQuads(templateState, null, random));
        }
        catch (Exception ignored)
        {
            quads.clear();
        }

        return quads;
    }

    private List<QuadDef> createMeshQuads(PreviewPart part, int partIndex, FacePreview[] previews)
    {
        if (part.model() == null || part.model().isEmpty() || part.form() == null)
        {
            return null;
        }

        List<FacadeMeshRenderer.PreviewQuad> quads = FacadeMeshRenderer.previewQuads(part.model(), part.form(),
            part.templateState(), part.rotationFront(), part.rotationUp());

        if (quads.isEmpty())
        {
            return null;
        }

        List<QuadDef> result = new ArrayList<QuadDef>(quads.size());

        for (FacadeMeshRenderer.PreviewQuad quad : quads)
        {
            float[] source = quad.positions();
            float[] vertices = new float[12];

            for (int i = 0; i < 4; i++)
            {
                vertices[i * 3] = (source[i * 3] - 0.5F) * 2F;
                vertices[i * 3 + 1] = (source[i * 3 + 1] + part.yOffset() - 0.5F) * 2F;
                vertices[i * 3 + 2] = (source[i * 3 + 2] - 0.5F) * 2F;
            }

            float ax = vertices[3] - vertices[0];
            float ay = vertices[4] - vertices[1];
            float az = vertices[5] - vertices[2];
            float bx = vertices[6] - vertices[0];
            float by = vertices[7] - vertices[1];
            float bz = vertices[8] - vertices[2];
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;

            if (nx == 0F && ny == 0F && nz == 0F)
            {
                continue;
            }

            Direction slot = quad.slot() == null ? Direction.NORTH : quad.slot();
            Direction previewFace = slot;

            result.add(new QuadDef(previewFace, partIndex, part.interactive(), previews[slot.getId()],
                vertices, quad.uvs(), nx, ny, nz));
        }

        return result;
    }

    private QuadDef createQuad(BakedQuad quad, PreviewPart part, int partIndex, FacePreview[] previews)
    {
        Direction face = quad.getFace() != null ? quad.getFace() : FacadeBakedModel.quadDirection(quad);

        if (face == null)
        {
            return null;
        }

        float[] vertices = new float[12];
        float[] uvs = new float[8];

        for (int i = 0; i < 4; i++)
        {
            vertices[i * 3] = (FacadeBakedModel.quadX(quad, i) - 0.5F) * 2F;
            vertices[i * 3 + 1] = (FacadeBakedModel.quadY(quad, i) + part.yOffset() - 0.5F) * 2F;
            vertices[i * 3 + 2] = (FacadeBakedModel.quadZ(quad, i) - 0.5F) * 2F;
            uvs[i * 2] = FacadeBakedModel.quadRelU(quad, i);
            uvs[i * 2 + 1] = FacadeBakedModel.quadRelV(quad, i);
        }

        float ax = vertices[3] - vertices[0];
        float ay = vertices[4] - vertices[1];
        float az = vertices[5] - vertices[2];
        float bx = vertices[6] - vertices[0];
        float by = vertices[7] - vertices[1];
        float bz = vertices[8] - vertices[2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;

        if (nx == 0F && ny == 0F && nz == 0F)
        {
            return null;
        }

        return new QuadDef(face, partIndex, part.interactive(), previews[face.getId()], vertices, uvs, nx, ny, nz);
    }

    private static BlockState dominantMaterial(TileFacade.FaceRenderData[] data)
    {
        BlockState dominant = null;
        int maximum = 0;

        for (int i = 0; i < data.length; i++)
        {
            TileFacade.FaceRenderData face = data[i];

            if (face == null || face.state() == null || face.state().isAir())
            {
                continue;
            }

            int count = 1;

            for (int j = i + 1; j < data.length; j++)
            {
                TileFacade.FaceRenderData other = data[j];

                if (other != null && face.state().equals(other.state()))
                {
                    count++;
                }
            }

            if (count > maximum)
            {
                dominant = face.state();
                maximum = count;
            }
        }

        return dominant;
    }
}
