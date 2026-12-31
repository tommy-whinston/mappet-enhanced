package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.client.user.IClientHotkey;
import mchorse.mclib.utils.KeyCodes;
import mchorse.mclib.utils.Keys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.nbt.NbtCompound;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client input state polling, dynamic hotkeys and raw input events.
 */
@Environment(EnvType.CLIENT)
public final class ClientScriptInput
{
    public static final int MOUSE_CODE_BASE = 1000;

    private static final Map<String, ClientHotkeyImpl> HOTKEYS = new LinkedHashMap<String, ClientHotkeyImpl>();
    private static final Map<String, Integer> KEY_CODES = new LinkedHashMap<String, Integer>();
    private static final Map<Integer, String> KEY_NAMES = new LinkedHashMap<Integer, String>();
    private static int hotkeyCounter;

    private static final boolean[] prevKeys = new boolean[GLFW.GLFW_KEY_LAST + 1];
    private static final boolean[] prevMouse = new boolean[8];
    private static boolean inputInitialized;

    private static GLFWScrollCallback scrollCallback;
    private static long scrollWindow = 0L;
    private static Method mouseScrollMethod;
    private static boolean scrollSetupTried;

    private ClientScriptInput()
    {}

    /* Dynamic hotkeys */

    public static IClientHotkey register(int keyCode, String script, String function, boolean toggle, boolean activeInGui)
    {
        String id = "hotkey_" + (++hotkeyCounter);

        return register(id, keyCode, script, function, toggle, activeInGui);
    }

    public static IClientHotkey register(String id, int keyCode, String script, String function, boolean toggle, boolean activeInGui)
    {
        if (id == null || id.isEmpty())
        {
            id = "hotkey_" + (++hotkeyCounter);
        }

        ClientHotkeyImpl old = HOTKEYS.remove(id);

        if (old != null)
        {
            old.unregister();
        }

        ClientHotkeyImpl hotkey = new ClientHotkeyImpl(id, keyCode, script == null ? "" : script,
            function == null || function.isEmpty() ? "main" : function, toggle, activeInGui);

        HOTKEYS.put(id, hotkey);

        return hotkey;
    }

    public static void unregister(IClientHotkey hotkey)
    {
        if (hotkey == null)
        {
            return;
        }

        HOTKEYS.remove(hotkey.getId(), hotkey);
    }

    public static List<IClientHotkey> getHotkeys()
    {
        return new ArrayList<IClientHotkey>(HOTKEYS.values());
    }

    public static void updateHotkeys(MinecraftClient mc)
    {
        if (HOTKEYS.isEmpty() || mc.getWindow() == null)
        {
            return;
        }

        long window = mc.getWindow().getHandle();

        for (ClientHotkeyImpl hotkey : new ArrayList<ClientHotkeyImpl>(HOTKEYS.values()))
        {
            if (hotkey.isUnregistered())
            {
                HOTKEYS.remove(hotkey.getId());
                continue;
            }

            if (!hotkey.isEnabled())
            {
                hotkey.setPressed(false);
                continue;
            }

            boolean allowed = hotkey.isActiveInGui() || mc.currentScreen == null;

            if (!allowed)
            {
                hotkey.setPressed(false);
                continue;
            }

            int glfwKey = KeyCodes.lwjgl2ToGlfw(hotkey.getKeyCode());

            if (glfwKey < 0)
            {
                glfwKey = hotkey.getKeyCode();
            }

            boolean down = glfwKey >= 0 && GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;

            if (down && !hotkey.isPressed())
            {
                hotkey.setPressed(true);
                runHotkey(hotkey, true);
            }
            else if (!down && hotkey.isPressed())
            {
                hotkey.setPressed(false);

                if (hotkey.isToggle())
                {
                    runHotkey(hotkey, false);
                }
            }
        }
    }

    private static void runHotkey(ClientHotkeyImpl hotkey, boolean down)
    {
        if (hotkey.getScript().isEmpty())
        {
            return;
        }

        NbtCompound data = new NbtCompound();

        data.putInt("key", hotkey.getKeyCode());
        data.putInt("down", down ? 1 : 0);
        data.putString("key_name", getKeyName(hotkey.getKeyCode()));
        ClientScriptManager.get().execute(hotkey.getScript(), hotkey.getFunction(), data);
    }

    public static void reset()
    {
        HOTKEYS.clear();
        hotkeyCounter = 0;
        inputInitialized = false;
        java.util.Arrays.fill(prevKeys, false);
        java.util.Arrays.fill(prevMouse, false);
    }

    /* Raw input state */

    public static boolean isKeyDown(int keyCode)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.getWindow() == null)
        {
            return false;
        }

        if (keyCode >= MOUSE_CODE_BASE)
        {
            return isMouseButtonDown(keyCode - MOUSE_CODE_BASE);
        }

        int glfwKey = KeyCodes.lwjgl2ToGlfw(keyCode);

        if (glfwKey < 0)
        {
            glfwKey = keyCode;
        }

        return glfwKey >= 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), glfwKey) == GLFW.GLFW_PRESS;
    }

    public static boolean isMouseButtonDown(int button)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.getWindow() == null || button < 0 || button > 7)
        {
            return false;
        }

        return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), button) == GLFW.GLFW_PRESS;
    }

    /* Key names and codes */

    private static void ensureKeyTables()
    {
        if (!KEY_CODES.isEmpty())
        {
            return;
        }

        for (Field field : Keyboard.class.getFields())
        {
            String name = field.getName();

            if (!name.startsWith("KEY_"))
            {
                continue;
            }

            try
            {
                int value = field.getInt(null);

                if (value < 0)
                {
                    continue;
                }

                String shortName = name.substring(4);
                KEY_CODES.put(shortName, value);

                if (!KEY_NAMES.containsKey(value))
                {
                    KEY_NAMES.put(value, shortName);
                }
            }
            catch (Exception ignored)
            {}
        }

        KEY_CODES.putIfAbsent("CTRL", Keyboard.KEY_LCONTROL);
        KEY_CODES.putIfAbsent("SHIFT", Keyboard.KEY_LSHIFT);
        KEY_CODES.putIfAbsent("ALT", Keyboard.KEY_LMENU);
    }

    public static int getKeyCode(String name)
    {
        if (name == null || name.trim().isEmpty())
        {
            return -1;
        }

        String normalized = name.trim().toUpperCase().replace(' ', '_');

        if (normalized.startsWith("MOUSE_"))
        {
            try
            {
                int button = Integer.parseInt(normalized.substring(6));

                if (button >= 1 && button <= 8)
                {
                    return MOUSE_CODE_BASE + button - 1;
                }
            }
            catch (NumberFormatException ignored)
            {}

            return -1;
        }

        try
        {
            return Integer.parseInt(normalized);
        }
        catch (NumberFormatException ignored)
        {}

        ensureKeyTables();

        Integer code = KEY_CODES.get(normalized);

        if (code != null)
        {
            return code;
        }

        if (normalized.length() == 1)
        {
            code = KEY_CODES.get(normalized);

            if (code != null)
            {
                return code;
            }
        }

        return -1;
    }

    public static String getKeyName(int keyCode)
    {
        if (keyCode >= MOUSE_CODE_BASE)
        {
            return "MOUSE_" + (keyCode - MOUSE_CODE_BASE + 1);
        }

        ensureKeyTables();

        String name = KEY_NAMES.get(keyCode);

        if (name != null)
        {
            return name;
        }

        try
        {
            String fallback = Keys.getKeyName(keyCode);

            if (fallback != null && !fallback.isEmpty())
            {
                return fallback.toUpperCase().replace(' ', '_');
            }
        }
        catch (Exception ignored)
        {}

        return keyCode < 0 ? "NONE" : String.valueOf(keyCode);
    }

    public static boolean isCtrlDown()
    {
        return isGlfwKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL) || isGlfwKeyDown(GLFW.GLFW_KEY_RIGHT_CONTROL);
    }

    public static boolean isShiftDown()
    {
        return isGlfwKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || isGlfwKeyDown(GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    public static boolean isAltDown()
    {
        return isGlfwKeyDown(GLFW.GLFW_KEY_LEFT_ALT) || isGlfwKeyDown(GLFW.GLFW_KEY_RIGHT_ALT);
    }

    private static boolean isGlfwKeyDown(int glfwKey)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        return mc.getWindow() != null && GLFW.glfwGetKey(mc.getWindow().getHandle(), glfwKey) == GLFW.GLFW_PRESS;
    }

    /* Global input events */

    public static void pollInputEvents(MinecraftClient mc)
    {
        if (mc.getWindow() == null || mc.player == null)
        {
            return;
        }

        long window = mc.getWindow().getHandle();

        if (!inputInitialized)
        {
            for (int key = 0; key <= GLFW.GLFW_KEY_LAST; key++)
            {
                prevKeys[key] = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            }

            for (int button = 0; button < prevMouse.length; button++)
            {
                prevMouse[button] = GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
            }

            inputInitialized = true;

            return;
        }

        for (int glfwKey = 0; glfwKey <= GLFW.GLFW_KEY_LAST; glfwKey++)
        {
            boolean down = GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;

            if (down != prevKeys[glfwKey])
            {
                prevKeys[glfwKey] = down;

                int code = KeyCodes.glfwToLwjgl2(glfwKey);

                if (code < 0)
                {
                    code = glfwKey;
                }

                NbtCompound data = new NbtCompound();

                data.putInt("key", code);
                data.putString("key_name", getKeyName(code));
                data.putBoolean("down", down);
                data.putBoolean("ctrl", isCtrlDown());
                data.putBoolean("shift", isShiftDown());
                data.putBoolean("alt", isAltDown());
                ClientTriggerManager.get().run("client_key", data);
            }
        }

        double mouseX = mc.mouse.getX();
        double mouseY = mc.mouse.getY();

        for (int button = 0; button < prevMouse.length; button++)
        {
            boolean down = GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;

            if (down != prevMouse[button])
            {
                prevMouse[button] = down;

                NbtCompound data = new NbtCompound();

                data.putInt("button", button);
                data.putBoolean("down", down);
                data.putDouble("x", mouseX);
                data.putDouble("y", mouseY);
                ClientTriggerManager.get().run("client_mouse_click", data);
            }
        }
    }

    /**
     * Installs a chained GLFW scroll callback so mouse wheel events can be
     * dispatched to client triggers while preserving vanilla scrolling.
     */
    public static void installScrollCallback(MinecraftClient mc)
    {
        if (mc.getWindow() == null || scrollSetupTried)
        {
            return;
        }

        scrollSetupTried = true;

        long handle = mc.getWindow().getHandle();

        try
        {
            /* Yarn name and its intermediary runtime name (method_1598). */
            for (Method method : Mouse.class.getDeclaredMethods())
            {
                Class<?>[] params = method.getParameterTypes();

                if (params.length == 3 && params[0] == long.class && params[1] == double.class && params[2] == double.class
                    && method.getReturnType() == void.class
                    && ("onMouseScroll".equals(method.getName()) || "method_1598".equals(method.getName())))
                {
                    mouseScrollMethod = method;
                    mouseScrollMethod.setAccessible(true);
                    break;
                }
            }

            if (mouseScrollMethod == null)
            {
                return;
            }

            scrollCallback = GLFWScrollCallback.create((window, xoffset, yoffset) ->
            {
                MinecraftClient client = MinecraftClient.getInstance();

                if (client.player != null && yoffset != 0)
                {
                    NbtCompound data = new NbtCompound();

                    data.putInt("direction", yoffset > 0 ? 1 : -1);
                    data.putDouble("x", client.mouse.getX());
                    data.putDouble("y", client.mouse.getY());
                    ClientTriggerManager.get().run("client_mouse_scroll", data);
                }

                client.execute(() ->
                {
                    try
                    {
                        mouseScrollMethod.invoke(client.mouse, window, xoffset, yoffset);
                    }
                    catch (Exception e)
                    {
                        Mappet.LOGGER.error("Failed to dispatch vanilla mouse scroll", e);
                    }
                });
            });

            GLFW.glfwSetScrollCallback(handle, scrollCallback);
            scrollWindow = handle;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to install Mappet scroll callback", e);
        }
    }
}
