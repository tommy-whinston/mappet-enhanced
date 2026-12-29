package mchorse.mappet.client.scripts;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import org.joml.Quaternionf;

public final class HudTransform
{
    private HudTransform() {}

    /** Whether any of the given HUD elements is disabled with setRender(false). */
    public static boolean anyHidden(String... names)
    {
        if (names == null)
        {
            return false;
        }

        for (String name : names)
        {
            if (name != null && !ClientRenderState.hud(name).getBoolean("render"))
            {
                return true;
            }
        }

        return false;
    }

    public static void push(DrawContext context, String... names)
    {
        if (names == null || names.length == 0)
        {
            return;
        }

        NbtCompound hud = ClientRenderState.hud(names[0]);
        MatrixStack matrices = context.getMatrices();

        matrices.push();

        double x = hud.getDouble("positionX");
        double y = hud.getDouble("positionY");
        float sx = (float) hud.getDouble("scaleX");
        float sy = (float) hud.getDouble("scaleY");
        double angle = hud.getDouble("angle");
        float rx = (float) hud.getDouble("rotateX");
        float ry = (float) hud.getDouble("rotateY");
        float rz = (float) hud.getDouble("rotateZ");

        matrices.translate(x, y, 0);
        matrices.scale(sx, sy, 1);

        if (angle != 0)
        {
            matrices.multiply(new Quaternionf().rotateAxis((float) Math.toRadians(angle), rx, ry, rz));
        }
    }

    public static void pop(DrawContext context)
    {
        context.getMatrices().pop();
    }
}
