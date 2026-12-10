package org.lwjgl.input;

import net.minecraft.client.MinecraftClient;
import mchorse.mclib.utils.KeyCodes;
import org.lwjgl.glfw.GLFW;

/**
 * Source-compatibility bridge for Mappet's 1.12 UI key constants.
 * McLib's modern GuiBase converts GLFW events back to LWJGL2 codes before it
 * dispatches GuiContext events. Keep these constants in that legacy domain;
 * only convert when polling GLFW directly.
 */
public final class Keyboard
{
    public static final int KEY_ESCAPE = 1;
    public static final int KEY_0 = 11;
    public static final int KEY_1 = 2;
    public static final int KEY_2 = 3;
    public static final int KEY_9 = 10;
    public static final int KEY_APOSTROPHE = 40;
    public static final int KEY_GRAVE = 41;
    public static final int KEY_LEFT_BRACKET = 26;
    public static final int KEY_RIGHT_BRACKET = 27;
    public static final int KEY_A = 30;
    public static final int KEY_BACK = 14;
    public static final int KEY_C = 46;
    public static final int KEY_D = 32;
    public static final int KEY_DELETE = 211;
    public static final int KEY_DOWN = 208;
    public static final int KEY_END = 207;
    public static final int KEY_EQUALS = 13;
    public static final int KEY_F = 33;
    public static final int KEY_F6 = 64;
    public static final int KEY_HOME = 199;
    public static final int KEY_J = 36;
    public static final int KEY_LCONTROL = 29;
    public static final int KEY_LEFT = 203;
    public static final int KEY_LMENU = 56;
    public static final int KEY_LSHIFT = 42;
    public static final int KEY_M = 50;
    public static final int KEY_N = 49;
    public static final int KEY_P = 25;
    public static final int KEY_RETURN = 28;
    public static final int KEY_RIGHT = 205;
    public static final int KEY_SLASH = 53;
    public static final int KEY_SPACE = 57;
    public static final int KEY_TAB = 15;
    public static final int KEY_U = 22;
    public static final int KEY_UP = 200;
    public static final int KEY_V = 47;
    public static final int KEY_X = 45;
    public static final int KEY_Y = 21;
    public static final int KEY_Z = 44;

    private Keyboard() {}

    public static boolean isKeyDown(int key)
    {
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        int glfw = KeyCodes.lwjgl2ToGlfw(key);

        return glfw >= 0 && GLFW.glfwGetKey(window, glfw) == GLFW.GLFW_PRESS;
    }

    /**
     * Layout-specific name of the key, e.g. {@code "["} on a US layout or
     * {@code "х"} on a Russian one. Used to avoid treating letter keys as
     * punctuation on non-US keyboard layouts.
     */
    public static String getKeyName(int key)
    {
        int glfw = KeyCodes.lwjgl2ToGlfw(key);

        return glfw < 0 ? null : GLFW.glfwGetKeyName(glfw, GLFW.glfwGetKeyScancode(glfw));
    }

    public static void enableRepeatEvents(boolean enabled)
    {
        if (MinecraftClient.getInstance().currentScreen instanceof mchorse.mclib.client.gui.framework.GuiBase gui)
        {
            gui.context.repeatEvents = enabled;
        }
    }

    /* Legacy event polling is replaced in KeyboardHandler by Fabric ticks. */
    public static boolean getEventKeyState() { return false; }
    public static int getEventKey() { return 0; }
    public static char getEventCharacter() { return 0; }
}
