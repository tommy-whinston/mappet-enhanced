package mchorse.mappet.compat.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;

/** Bridges the fixed-function calls used by Mappet's legacy render paths. */
public final class LegacyGlStateManager
{
    public enum SourceFactor { SRC_ALPHA }
    public enum DestFactor { ONE_MINUS_SRC_ALPHA }

    private LegacyGlStateManager() {}

    private static MatrixStack matrices() { return RenderSystem.getModelViewStack(); }
    private static void apply() { RenderSystem.applyModelViewMatrix(); }

    public static void pushMatrix() { matrices().push(); apply(); }
    public static void popMatrix() { matrices().pop(); apply(); }
    public static void translate(double x, double y, double z) { matrices().translate(x, y, z); apply(); }
    public static void scale(double x, double y, double z) { matrices().scale((float) x, (float) y, (float) z); apply(); }
    public static void rotate(float angle, float x, float y, float z) { matrices().multiply(new Quaternionf().rotationAxis((float) Math.toRadians(angle), x, y, z)); apply(); }
    public static void color(float r, float g, float b) { color(r, g, b, 1F); }
    public static void color(float r, float g, float b, float a) { RenderSystem.setShaderColor(r, g, b, a); }

    public static void enableBlend() { RenderSystem.enableBlend(); }
    public static void disableBlend() { RenderSystem.disableBlend(); }
    public static void blendFunc(SourceFactor source, DestFactor destination) { RenderSystem.defaultBlendFunc(); }
    public static void enableDepth() { RenderSystem.enableDepthTest(); }
    public static void disableDepth() { RenderSystem.disableDepthTest(); }
    public static void enableCull() { RenderSystem.enableCull(); }
    public static void disableCull() { RenderSystem.disableCull(); }
    public static void glLineWidth(float width) { RenderSystem.lineWidth(width); }
    public static void viewport(int x, int y, int width, int height) { RenderSystem.viewport(x, y, width, height); }
    public static void clear(int mask) { RenderSystem.clear(mask, MinecraftOnOsx.VALUE); }
    public static void setActiveTexture(int texture) { RenderSystem.activeTexture(texture); }

    public static void enableLighting() {}
    public static void disableLighting() {}
    public static void enableTexture2D() {}
    public static void disableTexture2D() {}
    public static void enableAlpha() {}
    public static void disableAlpha() {}
    public static void enableRescaleNormal() {}
    public static void disableRescaleNormal() {}
    /* Fixed-function matrix/shading calls are unavailable in Minecraft's
       modern core OpenGL context. Keep the legacy API surface, but route
       model-view state through RenderSystem's MatrixStack. */
    public static void shadeModel(int mode) {}
    public static void matrixMode(int mode) {}
    public static void loadIdentity() { matrices().loadIdentity(); apply(); }
    public static void ortho(double left, double right, double bottom, double top, double near, double far) {}

    private static final class MinecraftOnOsx
    {
        private static final boolean VALUE = net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC;
    }
}
