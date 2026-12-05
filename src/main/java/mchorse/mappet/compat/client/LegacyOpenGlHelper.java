package mchorse.mappet.compat.client;

import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

/** Compatibility state for legacy light-map and shader calls. */
public final class LegacyOpenGlHelper
{
    public static final int defaultTexUnit = GL13.GL_TEXTURE0;
    public static final int lightmapTexUnit = GL13.GL_TEXTURE1;
    public static float lastBrightnessX;
    public static float lastBrightnessY;

    private LegacyOpenGlHelper() {}

    public static void setLightmapTextureCoords(int unit, float x, float y)
    {
        lastBrightnessX = x;
        lastBrightnessY = y;
    }

    public static void glUseProgram(int program)
    {
        GL20.glUseProgram(program);
    }
}
