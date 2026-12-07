package mchorse.mappet.client.scripts;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import org.joml.Quaternionf;

public final class HudTransform
{
    private HudTransform() {}

    public static void push(DrawContext context, String... names)
    {
        if (names.length == 0)
        {
            return;
        }

        boolean render = true;

        for (String name : names)
        {
            if (!ClientRenderState.hud(name).getBoolean("render"))
            {
                render = false;
                break;
            }
        }

        NbtCompound hud = ClientRenderState.hud(names[0]);
        MatrixStack matrices = context.getMatrices();

        matrices.push();

        if (!render)
        {
            matrices.scale(0, 0, 0);
            return;
        }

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
