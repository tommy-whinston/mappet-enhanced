package mchorse.mappet.client.scripts;

import com.mojang.blaze3d.platform.GlStateManager;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Client-side implementation of the server-controlled client API. */
public final class ClientControl
{
    private static final Map<String, SimpleOption<?>> SETTINGS = new HashMap<String, SimpleOption<?>>();

    private ClientControl() {}

    public static void setPerspective(int perspective)
    {
        Perspective[] values = Perspective.values();

        if (perspective >= 0 && perspective < values.length)
        {
            MinecraftClient.getInstance().options.setPerspective(values[perspective]);
        }
    }

    public static int getPerspective()
    {
        return MinecraftClient.getInstance().options.getPerspective().ordinal();
    }

    public static void setClipboard(String text)
    {
        MinecraftClient.getInstance().keyboard.setClipboard(text == null ? "" : text);
    }

    public static String getClipboard()
    {
        return MinecraftClient.getInstance().keyboard.getClipboard();
    }

    public static void openWebLink(String address)
    {
        try
        {
            Util.getOperatingSystem().open(new URI(address));
        }
        catch (Exception ignored)
        {}
    }

    public static void setMousePosition(int x, int y)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getWindow() != null)
        {
            GLFW.glfwSetCursorPos(client.getWindow().getHandle(), x, y);
        }
    }

    public static boolean isMouseInsideWindow()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return client.getWindow() != null && GLFW.glfwGetWindowAttrib(client.getWindow().getHandle(), GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
    }

    public static ScriptVector getMousePosition()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return new ScriptVector(client.mouse.getX(), client.mouse.getY(), 0);
    }

    public static ScriptVector getResolution()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return new ScriptVector(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight(), 0);
    }

    public static Object getSetting(String key)
    {
        SimpleOption<?> option = setting(key);

        return option == null ? null : option.getValue();
    }

    public static void soundUpdate()
    {
        MinecraftClient.getInstance().getSoundManager().reloadSounds();
    }

    public static void textureUpdate()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen != null)
        {
            client.currentScreen.resize(client, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
        }
    }

    public static void setSetting(String key, Object value)
    {
        SimpleOption option = setting(key);

        if (option == null)
        {
            return;
        }

        Object current = option.getValue();
        Object parsed = value;

        try
        {
            if (current instanceof Integer)
            {
                parsed = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(String.valueOf(value));
            }
            else if (current instanceof Double)
            {
                parsed = value instanceof Number ? ((Number) value).doubleValue() : Double.parseDouble(String.valueOf(value));
            }
            else if (current instanceof Boolean)
            {
                parsed = value instanceof Boolean ? value : Boolean.parseBoolean(String.valueOf(value));
            }
            else if (current instanceof Enum)
            {
                parsed = Enum.valueOf((Class<Enum>) current.getClass(), String.valueOf(value).toUpperCase());
            }
            else
            {
                parsed = String.valueOf(value);
            }
        }
        catch (Exception ignored)
        {
            return;
        }

        option.setValue(parsed);
    }

    private static SimpleOption<?> setting(String key)
    {
        if (SETTINGS.isEmpty())
        {
            GameOptions options = MinecraftClient.getInstance().options;

            SETTINGS.put("fov", options.getFov());
            SETTINGS.put("gamma", options.getGamma());
            SETTINGS.put("render_distance", options.getViewDistance());
            SETTINGS.put("view_distance", options.getViewDistance());
            SETTINGS.put("simulation_distance", options.getSimulationDistance());
            SETTINGS.put("mouse_sensitivity", options.getMouseSensitivity());
            SETTINGS.put("gui_scale", options.getGuiScale());
            SETTINGS.put("max_fps", options.getMaxFps());
            SETTINGS.put("chat_opacity", options.getChatOpacity());
            SETTINGS.put("chat_scale", options.getChatScale());
            SETTINGS.put("chat_width", options.getChatWidth());
            SETTINGS.put("chat_height_unfocused", options.getChatHeightUnfocused());
            SETTINGS.put("main_arm", options.getMainArm());
            SETTINGS.put("auto_jump", options.getAutoJump());
            SETTINGS.put("invert_mouse", options.getInvertYMouse());
            SETTINGS.put("bob_view", options.getBobView());
            SETTINGS.put("fullscreen", options.getFullscreen());
            SETTINGS.put("vsync", options.getEnableVsync());
            SETTINGS.put("entity_shadows", options.getEntityShadows());
            SETTINGS.put("force_unicode_font", options.getForceUnicodeFont());
            SETTINGS.put("particles", options.getParticles());
            SETTINGS.put("narrator", options.getNarrator());
            SETTINGS.put("attack_indicator", options.getAttackIndicator());
            SETTINGS.put("graphics", options.getGraphicsMode());
            SETTINGS.put("clouds", options.getCloudRenderMode());
            SETTINGS.put("ao", options.getAo());
            SETTINGS.put("chat_visibility", options.getChatVisibility());
            SETTINGS.put("chat_links", options.getChatLinks());
            SETTINGS.put("chat_colors", options.getChatColors());
            SETTINGS.put("reduced_debug_info", options.getReducedDebugInfo());
            SETTINGS.put("touchscreen", options.getTouchscreen());
        }

        return SETTINGS.get(key.toLowerCase());
    }

    public static NbtCompound handle(String action, NbtCompound data)
    {
        NbtCompound response = new NbtCompound();

        switch (action)
        {
            case "perspective_set":
                setPerspective(data.getInt("value"));
                break;

            case "perspective_get":
                response.putInt("value", getPerspective());
                break;

            case "clipboard_set":
                setClipboard(data.getString("value"));
                break;

            case "clipboard_get":
                response.putString("value", getClipboard());
                break;

            case "web_link":
                openWebLink(data.getString("value"));
                break;

            case "mouse_set":
                setMousePosition(data.getInt("x"), data.getInt("y"));
                break;

            case "mouse_get":
                ScriptVector mouse = getMousePosition();

                response.putDouble("x", mouse.x);
                response.putDouble("y", mouse.y);
                response.putBoolean("inside", isMouseInsideWindow());
                break;

            case "resolution_get":
                ScriptVector resolution = getResolution();

                response.putInt("x", (int) resolution.x);
                response.putInt("y", (int) resolution.y);
                break;

            case "setting_set":
                setSetting(data.getString("key"), data.getString("value"));
                break;

            case "setting_get":
                Object value = getSetting(data.getString("key"));

                if (value != null)
                {
                    response.putString("value", String.valueOf(value));
                }
                break;

            case "sound_update":
                soundUpdate();
                break;

            case "texture_update":
                textureUpdate();
                break;

            case "render_state":
                ClientRenderState.apply(data.getString("type"), data.getCompound("state"));
                break;

            default:
                break;
        }

        return response;
    }
}
