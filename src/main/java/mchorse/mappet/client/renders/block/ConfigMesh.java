package mchorse.mappet.client.renders.block;

import net.minecraft.util.math.Direction;

import java.util.List;

/**
 * Geometry parsed from a config model (OBJ, Blockbuster limbs or Chameleon
 * Bedrock geometry), converted to block units and placed in a block cell.
 */
public final class ConfigMesh
{
    public record Vertex(float x, float y, float z, float u, float v) {}

    public record Quad(Vertex[] vertices, Direction face) {}

    public final List<Quad> quads;
    public final float minX;
    public final float minY;
    public final float minZ;
    public final float maxX;
    public final float maxY;
    public final float maxZ;

    public ConfigMesh(List<Quad> quads, float minX, float minY, float minZ, float maxX, float maxY, float maxZ)
    {
        this.quads = quads;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    /** Whether any part of the mesh extends outside one block cell (0..1). */
    public boolean isOversized()
    {
        final float eps = 1.0E-4F;

        return this.minX < -eps || this.minY < -eps || this.minZ < -eps
            || this.maxX > 1F + eps || this.maxY > 1F + eps || this.maxZ > 1F + eps;
    }
}
