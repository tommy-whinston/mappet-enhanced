package mchorse.mappet.client.scripts;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Client-side implementation of the server-controlled client API. */
public final class ClientControl
{
    private static final Map<String, SimpleOption<?>> SETTINGS = new TreeMap<String, SimpleOption<?>>(String.CASE_INSENSITIVE_ORDER);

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

    public static ScriptVector getMousePositionNow()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return new ScriptVector(client.mouse.getX(), client.mouse.getY(), isMouseInsideWindow() ? 1 : 0);
    }

    public static ScriptVector getResolution()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return new ScriptVector(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight(), 0);
    }

    public static ScriptVector getScaledResolution()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        return new ScriptVector(client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight(), 0);
    }

    public static List<String> getSettingKeys()
    {
        ensureSettings();

        return new ArrayList<String>(SETTINGS.keySet());
    }

    public static boolean saveSettings()
    {
        try
        {
            MinecraftClient.getInstance().options.write();

            return true;
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to save client settings", e);

            return false;
        }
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
        setSettingValue(key, value);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean setSettingValue(String key, Object value)
    {
        SimpleOption option = setting(key);

        if (option == null)
        {
            Mappet.LOGGER.warn("Unknown client setting: {}", key);

            return false;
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
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to parse client setting '{}' value '{}': {}", key, value, e.getMessage());

            return false;
        }

        try
        {
            option.setValue(parsed);
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to apply client setting '{}': {}", key, e.getMessage());

            return false;
        }

        return true;
    }

    private static void ensureSettings()
    {
        if (!SETTINGS.isEmpty())
        {
            return;
        }

        GameOptions options = MinecraftClient.getInstance().options;

            SETTINGS.put("options.fov", options.getFov());
            SETTINGS.put("options.gamma", options.getGamma());
            SETTINGS.put("options.renderDistance", options.getViewDistance());
            SETTINGS.put("options.simulationDistance", options.getSimulationDistance());
            SETTINGS.put("options.sensitivity", options.getMouseSensitivity());
            SETTINGS.put("options.guiScale", options.getGuiScale());
            SETTINGS.put("options.framerateLimit", options.getMaxFps());
            SETTINGS.put("options.chat.opacity", options.getChatOpacity());
            SETTINGS.put("options.chat.scale", options.getChatScale());
            SETTINGS.put("options.chat.width", options.getChatWidth());
            SETTINGS.put("options.chat.height.unfocused", options.getChatHeightUnfocused());
            SETTINGS.put("options.chat.height.focused", options.getChatHeightFocused());
            SETTINGS.put("options.chat.line_spacing", options.getChatLineSpacing());
            SETTINGS.put("options.chat.delay", options.getChatDelay());
            SETTINGS.put("options.chat.visibility", options.getChatVisibility());
            SETTINGS.put("options.chat.links", options.getChatLinks());
            SETTINGS.put("options.chat.links.prompt", options.getChatLinksPrompt());
            SETTINGS.put("options.chat.colors", options.getChatColors());
            SETTINGS.put("options.mainHand", options.getMainArm());
            SETTINGS.put("options.autoJump", options.getAutoJump());
            SETTINGS.put("options.invertYMouse", options.getInvertYMouse());
            SETTINGS.put("options.viewBobbing", options.getBobView());
            SETTINGS.put("options.fullscreen", options.getFullscreen());
            SETTINGS.put("options.vsync", options.getEnableVsync());
            SETTINGS.put("options.entityShadows", options.getEntityShadows());
            SETTINGS.put("options.forceUnicodeFont", options.getForceUnicodeFont());
            SETTINGS.put("options.particles", options.getParticles());
            SETTINGS.put("options.narrator", options.getNarrator());
            SETTINGS.put("options.attackIndicator", options.getAttackIndicator());
            SETTINGS.put("options.graphics", options.getGraphicsMode());
            SETTINGS.put("options.renderClouds", options.getCloudRenderMode());
            SETTINGS.put("options.ao", options.getAo());
            SETTINGS.put("options.reducedDebugInfo", options.getReducedDebugInfo());
            SETTINGS.put("options.touchscreen", options.getTouchscreen());
            SETTINGS.put("options.rawMouseInput", options.getRawMouseInput());
            SETTINGS.put("options.discrete_mouse_scroll", options.getDiscreteMouseScroll());
            SETTINGS.put("options.mipmapLevels", options.getMipmapLevels());
            SETTINGS.put("options.biomeBlendRadius", options.getBiomeBlendRadius());
            SETTINGS.put("options.damageTiltStrength", options.getDamageTiltStrength());
            SETTINGS.put("options.glintSpeed", options.getGlintSpeed());
            SETTINGS.put("options.glintStrength", options.getGlintStrength());
            SETTINGS.put("options.darknessEffectScale", options.getDarknessEffectScale());
            SETTINGS.put("options.fovEffectScale", options.getFovEffectScale());
            SETTINGS.put("options.distortionEffectScale", options.getDistortionEffectScale());
            SETTINGS.put("options.panoramaSpeed", options.getPanoramaSpeed());
            SETTINGS.put("options.highContrast", options.getHighContrast());
            SETTINGS.put("options.backgroundForChatOnly", options.getBackgroundForChatOnly());
            SETTINGS.put("options.notificationDisplayTime", options.getNotificationDisplayTime());
            SETTINGS.put("options.showSubtitles", options.getShowSubtitles());
            SETTINGS.put("options.directionalAudio", options.getDirectionalAudio());
            SETTINGS.put("options.soundDevice", options.getSoundDevice());
            SETTINGS.put("options.sneakToggled", options.getSneakToggled());
            SETTINGS.put("options.sprintToggled", options.getSprintToggled());
            SETTINGS.put("options.hideMatchedNames", options.getHideMatchedNames());
            SETTINGS.put("options.showAutosaveIndicator", options.getShowAutosaveIndicator());
            SETTINGS.put("options.onlyShowSecureChat", options.getOnlyShowSecureChat());
            SETTINGS.put("options.telemetryOptInExtra", options.getTelemetryOptInExtra());
            SETTINGS.put("options.mouseWheelSensitivity", options.getMouseWheelSensitivity());
            SETTINGS.put("options.realmsNotifications", options.getRealmsNotifications());
            SETTINGS.put("options.allowServerListing", options.getAllowServerListing());
            SETTINGS.put("options.operatorItemsTab", options.getOperatorItemsTab());
            SETTINGS.put("options.autoSuggestions", options.getAutoSuggestions());
            SETTINGS.put("options.chunkBuilderMode", options.getChunkBuilderMode());
    }

    private static SimpleOption<?> setting(String key)
    {
        ensureSettings();

        return SETTINGS.get(key);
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
