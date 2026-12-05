package mchorse.mappet.client.renders.tile;

import mchorse.mappet.api.regions.shapes.AbstractShape;
import mchorse.mappet.api.regions.shapes.BoxShape;
import mchorse.mappet.api.regions.shapes.CylinderShape;
import mchorse.mappet.api.regions.shapes.SphereShape;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.tile.TileRegion;
import mchorse.mclib.utils.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class TileRegionRenderer extends TileBaseBlockRenderer<TileRegion>
{
    private static final int SEGMENTS = 32;
    private static final Color SELECTED = new Color(0, .5F, 1F, .5F);
    private static final Color NORMAL = new Color(1, 1, 1, 1);
    private TileRegion selected;

    public TileRegionRenderer() { super(new Color(1F, .098F, .72F, .5F)); }

    @Override protected Color getBoxColor(TileRegion tile) { return tile == this.selected ? SELECTED : super.getBoxColor(tile); }

    @Override
    protected boolean canRender(MinecraftClient client, TileRegion tile)
    {
        if (client.currentScreen instanceof GuiMappetDashboard dashboard && dashboard.panels.view.delegate == dashboard.region)
        {
            this.selected = dashboard.region.getTile();
            return true;
        }
        this.selected = null;
        return super.canRender(client, tile);
    }

    @Override
    protected void renderMoreDebug(TileRegion tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        Color color = tile == this.selected ? SELECTED : NORMAL;
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        for (AbstractShape shape : tile.region.shapes) this.renderShape(shape, matrices, lines, color);
    }

    private void renderShape(AbstractShape shape, MatrixStack matrices, VertexConsumer lines, Color color)
    {
        matrices.push();
        matrices.translate(shape.pos.x + .5, shape.pos.y + .5, shape.pos.z + .5);

        if (shape instanceof BoxShape box)
        {
            WorldRenderer.drawBox(matrices, lines, -box.size.x, -box.size.y, -box.size.z, box.size.x, box.size.y, box.size.z, color.r, color.g, color.b, color.a);
        }
        else if (shape instanceof CylinderShape cylinder)
        {
            this.renderCylinder(matrices, lines, cylinder, color);
        }
        else if (shape instanceof SphereShape sphere)
        {
            this.renderSphere(matrices, lines, sphere, color);
        }

        matrices.pop();
    }

    private void renderCylinder(MatrixStack matrices, VertexConsumer lines, CylinderShape shape, Color color)
    {
        double horizontal = shape.horizontal;
        double vertical = shape.vertical;

        for (int i = 0; i < SEGMENTS; i++)
        {
            double a1 = i * Math.PI * 2 / SEGMENTS;
            double a2 = (i + 1) * Math.PI * 2 / SEGMENTS;

            double x1 = Math.cos(a1) * horizontal;
            double z1 = Math.sin(a1) * horizontal;
            double x2 = Math.cos(a2) * horizontal;
            double z2 = Math.sin(a2) * horizontal;

            this.line(matrices, lines, color, x1, vertical, z1, x2, vertical, z2);
            this.line(matrices, lines, color, x1, -vertical, z1, x2, -vertical, z2);
            this.line(matrices, lines, color, x1, -vertical, z1, x1, vertical, z1);
        }
    }

    private void renderSphere(MatrixStack matrices, VertexConsumer lines, SphereShape shape, Color color)
    {
        double horizontal = shape.horizontal;
        double vertical = shape.vertical;
        double diagonal = Math.sqrt(0.5);

        for (int i = 0; i < SEGMENTS; i++)
        {
            double a1 = i * Math.PI * 2 / SEGMENTS;
            double a2 = (i + 1) * Math.PI * 2 / SEGMENTS;

            double x1 = Math.cos(a1) * horizontal;
            double y1 = Math.sin(a1) * vertical;
            double x2 = Math.cos(a2) * horizontal;
            double y2 = Math.sin(a2) * vertical;

            /* Horizontal equator */
            this.line(matrices, lines, color, x1, 0, Math.sin(a1) * horizontal, x2, 0, Math.sin(a2) * horizontal);

            /* Vertical ring along the X axis */
            this.line(matrices, lines, color, x1, y1, 0, x2, y2, 0);

            /* Two vertical rings rotated 45 degrees around Y */
            this.line(matrices, lines, color, x1 * diagonal, y1, -x1 * diagonal, x2 * diagonal, y2, -x2 * diagonal);
            this.line(matrices, lines, color, x1 * diagonal, y1, x1 * diagonal, x2 * diagonal, y2, x2 * diagonal);
        }
    }

    private void line(MatrixStack matrices, VertexConsumer lines, Color color, double x1, double y1, double z1, double x2, double y2, double z2)
    {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f position = entry.getPositionMatrix();
        Matrix3f normal = entry.getNormalMatrix();

        lines.vertex(position, (float) x1, (float) y1, (float) z1).color(color.r, color.g, color.b, color.a).normal(normal, 0, 1, 0).next();
        lines.vertex(position, (float) x2, (float) y2, (float) z2).color(color.r, color.g, color.b, color.a).normal(normal, 0, 1, 0).next();
    }

    @Override public boolean rendersOutsideBoundingBox(TileRegion tile) { return true; }
}
