package mchorse.mappet.client.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.api.scripts.client.user.IScriptWorldOverlay;
import mchorse.mappet.api.scripts.client.user.IScriptWorldShape;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Local world-space overlay shapes rendered via Fabric world render events.
 */
@Environment(EnvType.CLIENT)
public class ClientWorldOverlay implements IScriptWorldOverlay
{
    public static final ClientWorldOverlay INSTANCE = new ClientWorldOverlay();

    private final List<ClientWorldShape> shapes = new ArrayList<ClientWorldShape>();

    @Override
    public IScriptWorldShape line(ScriptVector from, ScriptVector to, int color, float width)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.LINE, this);

        shape.addPoint(from).addPoint(to);
        shape.color = color;
        shape.width = Math.max(0.5f, width);

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape box(ScriptBox box, int color, float width)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.BOX, this);

        shape.box = box;
        shape.color = color;
        shape.width = Math.max(0.5f, width);

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape filledBox(ScriptBox box, int fillColor, int outlineColor, float width)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.FILLED_BOX, this);

        shape.box = box;
        shape.color = fillColor;
        shape.outlineColor = outlineColor;
        shape.width = Math.max(0.5f, width);

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape beam(ScriptVector from, ScriptVector to, int color, float width)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.BEAM, this);

        shape.addPoint(from).addPoint(to);
        shape.color = color;
        shape.width = Math.max(1f, width);

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape polyline(List<ScriptVector> points, int color, float width)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.POLYLINE, this);

        if (points != null)
        {
            for (ScriptVector point : points)
            {
                shape.addPoint(point);
            }
        }

        shape.color = color;
        shape.width = Math.max(0.5f, width);

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape sprite(ScriptVector pos, String texture, float width, float height, int color)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.SPRITE, this);

        shape.addPoint(pos);
        shape.texture = texture;
        shape.width = width;
        shape.height = height;
        shape.color = color;

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public IScriptWorldShape text(ScriptVector pos, String text, int color, float scale)
    {
        ClientWorldShape shape = new ClientWorldShape(ClientWorldShape.Type.TEXT, this);

        shape.addPoint(pos);
        shape.text = text == null ? "" : text;
        shape.color = color;
        shape.scale = scale <= 0 ? 1 : scale;

        this.shapes.add(shape);

        return shape;
    }

    @Override
    public void clear()
    {
        for (ClientWorldShape shape : this.shapes)
        {
            shape.removed = true;
        }

        this.shapes.clear();
    }

    public void forget(ClientWorldShape shape)
    {
        this.shapes.remove(shape);
    }

    public void reset()
    {
        for (ClientWorldShape shape : this.shapes)
        {
            shape.removed = true;
        }

        this.shapes.clear();
    }

    public void tick()
    {
        if (this.shapes.isEmpty())
        {
            return;
        }

        for (int i = this.shapes.size() - 1; i >= 0; i--)
        {
            ClientWorldShape shape = this.shapes.get(i);

            if (shape.removed)
            {
                this.shapes.remove(i);
            }
            else if (shape.ticksLeft > 0)
            {
                shape.ticksLeft--;

                if (shape.ticksLeft <= 0)
                {
                    shape.removed = true;
                    this.shapes.remove(i);
                }
            }
        }
    }

    /**
     * Renders text shapes using the entity vertex consumers during
     * {@code WorldRenderEvents.AFTER_ENTITIES}.
     */
    public void renderText(WorldRenderContext context)
    {
        VertexConsumerProvider consumers = context.consumers();

        if (consumers == null)
        {
            return;
        }

        Vec3d cam = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        TextRenderer font = MinecraftClient.getInstance().textRenderer;

        for (ClientWorldShape shape : this.shapes)
        {
            if (shape.type != ClientWorldShape.Type.TEXT || shape.points.isEmpty())
            {
                continue;
            }

            double[] shift = shape.shift();
            double[] p = shape.points.get(0);
            double px = p[0] + shift[0];
            double py = p[1] + shift[1];
            double pz = p[2] + shift[2];

            if (!this.inRange(shape, cam, px, py, pz))
            {
                continue;
            }

            matrices.push();
            matrices.translate(px - cam.x, py - cam.y, pz - cam.z);
            matrices.scale(shape.scale * 0.025f, shape.scale * 0.025f, shape.scale * 0.025f);

            int width = font.getWidth(shape.text);
            float a = ((shape.color >> 24) & 0xff) / 255f;
            float r = ((shape.color >> 16) & 0xff) / 255f;
            float g = ((shape.color >> 8) & 0xff) / 255f;
            float b = (shape.color & 0xff) / 255f;
            int color = ((int) (a * 255) << 24) | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);

            font.draw(shape.text, -width / 2f, 0, color, true, matrices.peek().getPositionMatrix(),
                consumers, shape.throughWalls ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL,
                0, 0xF000F0);

            matrices.pop();
        }
    }

    /**
     * Renders line, box and sprite shapes directly during
     * {@code WorldRenderEvents.LAST}.
     */
    public void renderWorld(WorldRenderContext context)
    {
        if (this.shapes.isEmpty())
        {
            return;
        }

        Camera camera = context.camera();
        Vec3d cam = camera.getPos();
        MatrixStack matrices = context.matrixStack();
        float tickDelta = context.tickDelta();

        float yaw = (float) Math.toRadians(camera.getYaw());
        float pitch = (float) Math.toRadians(camera.getPitch());
        Vector3f right = new Vector3f((float) Math.cos(yaw), 0, (float) Math.sin(yaw));
        Vector3f forward = new Vector3f(-(float) Math.sin(yaw) * (float) Math.cos(pitch), -(float) Math.sin(pitch), (float) Math.cos(yaw) * (float) Math.cos(pitch));
        Vector3f up = new Vector3f(forward).cross(right).normalize();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        for (ClientWorldShape shape : this.shapes)
        {
            if (shape.removed || shape.type == ClientWorldShape.Type.TEXT)
            {
                continue;
            }

            double[] shift = shape.shift();
            double[] anchor = this.anchor(shape, shift);

            if (!this.inRange(shape, cam, anchor[0], anchor[1], anchor[2]))
            {
                continue;
            }

            if (shape.throughWalls)
            {
                RenderSystem.disableDepthTest();
            }
            else
            {
                RenderSystem.enableDepthTest();
            }

            switch (shape.type)
            {
                case LINE:
                case BEAM:
                    this.drawLines(matrices, cam, shape, false, shape.width, shift);
                    break;
                case POLYLINE:
                    this.drawLines(matrices, cam, shape, true, shape.width, shift);
                    break;
                case BOX:
                    this.drawBox(matrices, cam, shiftBox(shape.box, shift), shape.color, shape.width);
                    break;
                case FILLED_BOX:
                    this.drawFilledBox(matrices, cam, shape, shift);
                    break;
                case SPRITE:
                    this.drawSprite(matrices, cam, shape, right, up, shift);
                    break;
                default:
                    break;
            }
        }

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.lineWidth(1f);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
    }

    private double[] anchor(ClientWorldShape shape, double[] shift)
    {
        if (shape.box != null)
        {
            return new double[] {(shape.box.minX + shape.box.maxX) / 2.0 + shift[0],
                (shape.box.minY + shape.box.maxY) / 2.0 + shift[1],
                (shape.box.minZ + shape.box.maxZ) / 2.0 + shift[2]};
        }

        if (!shape.points.isEmpty())
        {
            double[] p = shape.points.get(0);

            return new double[] {p[0] + shift[0], p[1] + shift[1], p[2] + shift[2]};
        }

        return new double[] {0, 0, 0};
    }

    private boolean inRange(ClientWorldShape shape, Vec3d cam, double x, double y, double z)
    {
        if (shape.maxDistance <= 0)
        {
            return true;
        }

        double dx = x - cam.x;
        double dy = y - cam.y;
        double dz = z - cam.z;

        return dx * dx + dy * dy + dz * dz <= shape.maxDistance * shape.maxDistance;
    }

    private static ScriptBox shiftBox(ScriptBox box, double[] shift)
    {
        if (box == null)
        {
            return null;
        }

        return new ScriptBox(box.minX + shift[0], box.minY + shift[1], box.minZ + shift[2],
            box.maxX + shift[0], box.maxY + shift[1], box.maxZ + shift[2]);
    }

    private void drawLines(MatrixStack matrices, Vec3d cam, ClientWorldShape shape, boolean polyline, float width, double[] shift)
    {
        if (shape.points.size() < 2)
        {
            return;
        }

        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(Math.max(1f, width));

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Matrix3f normal = matrices.peek().getNormalMatrix();

        buffer.begin(polyline ? VertexFormat.DrawMode.LINE_STRIP : VertexFormat.DrawMode.LINES, VertexFormats.LINES);

        for (int i = 0; i < shape.points.size() - 1; i++)
        {
            double[] a = shape.points.get(i);
            double[] b = shape.points.get(i + 1);

            this.emitLine(buffer, matrix, normal, new double[] {a[0] + shift[0] - cam.x, a[1] + shift[1] - cam.y, a[2] + shift[2] - cam.z}, shape.color);
            this.emitLine(buffer, matrix, normal, new double[] {b[0] + shift[0] - cam.x, b[1] + shift[1] - cam.y, b[2] + shift[2] - cam.z}, shape.color);
        }

        tessellator.draw();
    }

    private void drawBox(MatrixStack matrices, Vec3d cam, ScriptBox box, int color, float width)
    {
        if (box == null)
        {
            return;
        }

        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(Math.max(1f, width));

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Matrix3f normal = matrices.peek().getNormalMatrix();

        buffer.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

        double x1 = box.minX - cam.x, y1 = box.minY - cam.y, z1 = box.minZ - cam.z;
        double x2 = box.maxX - cam.x, y2 = box.maxY - cam.y, z2 = box.maxZ - cam.z;

        double[][] corners = {
            {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}, {x1, y1, z2},
            {x1, y2, z1}, {x2, y2, z1}, {x2, y2, z2}, {x1, y2, z2}
        };
        int[][] edges = {
            {0, 1}, {1, 2}, {2, 3}, {3, 0},
            {4, 5}, {5, 6}, {6, 7}, {7, 4},
            {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        for (int[] edge : edges)
        {
            double[] a = corners[edge[0]];
            double[] b = corners[edge[1]];

            this.emitLine(buffer, matrix, normal, a, color);
            this.emitLine(buffer, matrix, normal, b, color);
        }

        tessellator.draw();
    }

    private void emitLine(BufferBuilder buffer, Matrix4f matrix, Matrix3f normal, double[] p, int color)
    {
        buffer.vertex(matrix, (float) p[0], (float) p[1], (float) p[2])
            .color((color >> 16) & 0xff, (color >> 8) & 0xff, color & 0xff, (color >> 24) & 0xff)
            .normal(normal, 0f, 1f, 0f)
            .next();
    }

    private void drawFilledBox(MatrixStack matrices, Vec3d cam, ClientWorldShape shape, double[] shift)
    {
        ScriptBox box = shiftBox(shape.box, shift);

        if (box == null)
        {
            return;
        }

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float x1 = (float) (box.minX - cam.x), y1 = (float) (box.minY - cam.y), z1 = (float) (box.minZ - cam.z);
        float x2 = (float) (box.maxX - cam.x), y2 = (float) (box.maxY - cam.y), z2 = (float) (box.maxZ - cam.z);

        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        this.quad(buffer, matrix, shape.color, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        this.quad(buffer, matrix, shape.color, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        this.quad(buffer, matrix, shape.color, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        this.quad(buffer, matrix, shape.color, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
        this.quad(buffer, matrix, shape.color, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        this.quad(buffer, matrix, shape.color, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);

        tessellator.draw();

        if (((shape.outlineColor >> 24) & 0xff) != 0)
        {
            this.drawBox(matrices, cam, box, shape.outlineColor, shape.width);
        }
    }

    private void quad(BufferBuilder buffer, Matrix4f matrix, int color, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4)
    {
        int r = (color >> 16) & 0xff;
        int g = (color >> 8) & 0xff;
        int b = color & 0xff;
        int a = (color >> 24) & 0xff;

        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).next();
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).next();
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a).next();
        buffer.vertex(matrix, x4, y4, z4).color(r, g, b, a).next();
    }

    private void drawSprite(MatrixStack matrices, Vec3d cam, ClientWorldShape shape, Vector3f right, Vector3f up, double[] shift)
    {
        if (shape.points.isEmpty() || shape.texture == null)
        {
            return;
        }

        Identifier id = Identifier.tryParse(shape.texture);

        if (id == null)
        {
            return;
        }

        double[] p = shape.points.get(0);
        float px = (float) (p[0] + shift[0] - cam.x);
        float py = (float) (p[1] + shift[1] - cam.y);
        float pz = (float) (p[2] + shift[2] - cam.z);
        float hw = shape.width / 2f;
        float hh = shape.height / 2f;

        Vector3f r = new Vector3f(right).mul(hw);
        Vector3f u = new Vector3f(up).mul(hh);

        float x1 = px - r.x - u.x, y1 = py - r.y - u.y, z1 = pz - r.z - u.z;
        float x2 = px + r.x - u.x, y2 = py + r.y - u.y, z2 = pz + r.z - u.z;
        float x3 = px + r.x + u.x, y3 = py + r.y + u.y, z3 = pz + r.z + u.z;
        float x4 = px - r.x + u.x, y4 = py - r.y + u.y, z4 = pz - r.z + u.z;

        int color = shape.color;
        float a = ((color >> 24) & 0xff) / 255f;
        float rr = ((color >> 16) & 0xff) / 255f;
        float g = ((color >> 8) & 0xff) / 255f;
        float b = (color & 0xff) / 255f;

        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, id);
        RenderSystem.setShaderColor(rr, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        buffer.vertex(matrix, x1, y1, z1).texture(0f, 1f).color(255, 255, 255, 255).next();
        buffer.vertex(matrix, x2, y2, z2).texture(1f, 1f).color(255, 255, 255, 255).next();
        buffer.vertex(matrix, x3, y3, z3).texture(1f, 0f).color(255, 255, 255, 255).next();
        buffer.vertex(matrix, x4, y4, z4).texture(0f, 0f).color(255, 255, 255, 255).next();

        tessellator.draw();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
