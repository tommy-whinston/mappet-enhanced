package mchorse.mappet.api.scripts.user;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** Constants exposed through {@code mappet.getConstants()}. */
public class Constants
{
    public final int MAIN = 0;
    public final int OFF = 1;

    public final String FOV = "options.fov";
    public final String GAMMA = "options.gamma";
    public final String RENDER_DISTANCE = "options.renderDistance";
    public final String VIEW_DISTANCE = "options.renderDistance";
    public final String SIMULATION_DISTANCE = "options.simulationDistance";
    public final String MOUSE_SENSITIVITY = "options.sensitivity";
    public final String GUI_SCALE = "options.guiScale";
    public final String MAX_FPS = "options.framerateLimit";
    public final String CHAT_OPACITY = "options.chat.opacity";
    public final String CHAT_SCALE = "options.chat.scale";
    public final String CHAT_WIDTH = "options.chat.width";
    public final String CHAT_HEIGHT_UNFOCUSED = "options.chat.height.unfocused";
    public final String CHAT_HEIGHT_FOCUSED = "options.chat.height.focused";
    public final String CHAT_LINE_SPACING = "options.chat.line_spacing";
    public final String CHAT_DELAY = "options.chat.delay";
    public final String CHAT_VISIBILITY = "options.chat.visibility";
    public final String CHAT_LINKS = "options.chat.links";
    public final String CHAT_LINKS_PROMPT = "options.chat.links.prompt";
    public final String CHAT_COLORS = "options.chat.colors";
    public final String MAIN_ARM = "options.mainHand";
    public final String AUTO_JUMP = "options.autoJump";
    public final String INVERT_MOUSE = "options.invertYMouse";
    public final String BOB_VIEW = "options.viewBobbing";
    public final String FULLSCREEN = "options.fullscreen";
    public final String VSYNC = "options.vsync";
    public final String ENTITY_SHADOWS = "options.entityShadows";
    public final String FORCE_UNICODE_FONT = "options.forceUnicodeFont";
    public final String PARTICLES = "options.particles";
    public final String NARRATOR = "options.narrator";
    public final String ATTACK_INDICATOR = "options.attackIndicator";
    public final String GRAPHICS = "options.graphics";
    public final String CLOUDS = "options.renderClouds";
    public final String AO = "options.ao";
    public final String REDUCED_DEBUG_INFO = "options.reducedDebugInfo";
    public final String TOUCHSCREEN = "options.touchscreen";
    public final String RAW_MOUSE_INPUT = "options.rawMouseInput";
    public final String DISCRETE_MOUSE_SCROLL = "options.discrete_mouse_scroll";
    public final String MIPMAP_LEVELS = "options.mipmapLevels";
    public final String BIOME_BLEND_RADIUS = "options.biomeBlendRadius";
    public final String DAMAGE_TILT_STRENGTH = "options.damageTiltStrength";
    public final String GLINT_SPEED = "options.glintSpeed";
    public final String GLINT_STRENGTH = "options.glintStrength";
    public final String DARKNESS_EFFECT_SCALE = "options.darknessEffectScale";
    public final String FOV_EFFECT_SCALE = "options.fovEffectScale";
    public final String DISTORTION_EFFECT_SCALE = "options.distortionEffectScale";
    public final String PANORAMA_SPEED = "options.panoramaSpeed";
    public final String HIGH_CONTRAST = "options.highContrast";
    public final String BACKGROUND_FOR_CHAT_ONLY = "options.backgroundForChatOnly";
    public final String NOTIFICATION_DISPLAY_TIME = "options.notificationDisplayTime";
    public final String SHOW_SUBTITLES = "options.showSubtitles";
    public final String DIRECTIONAL_AUDIO = "options.directionalAudio";
    public final String SOUND_DEVICE = "options.soundDevice";
    public final String SNEAK_TOGGLED = "options.sneakToggled";
    public final String SPRINT_TOGGLED = "options.sprintToggled";
    public final String HIDE_MATCHED_NAMES = "options.hideMatchedNames";
    public final String SHOW_AUTOSAVE_INDICATOR = "options.showAutosaveIndicator";
    public final String ONLY_SHOW_SECURE_CHAT = "options.onlyShowSecureChat";
    public final String TELEMETRY_OPT_IN_EXTRA = "options.telemetryOptInExtra";
    public final String MOUSE_WHEEL_SENSITIVITY = "options.mouseWheelSensitivity";
    public final String REALMS_NOTIFICATIONS = "options.realmsNotifications";
    public final String ALLOW_SERVER_LISTING = "options.allowServerListing";
    public final String OPERATOR_ITEMS_TAB = "options.operatorItemsTab";
    public final String AUTO_SUGGESTIONS = "options.autoSuggestions";
    public final String CHUNK_BUILDER_MODE = "options.chunkBuilderMode";

    public Set<String> getHuds()
    {
        return new LinkedHashSet<String>(Arrays.asList(
            "ALL", "HELMET", "PORTAL", "CROSSHAIRS", "BOSSHEALTH", "BOSSINFO",
            "ARMOR", "HEALTH", "FOOD", "AIR", "HOTBAR", "EXPERIENCE",
            "TEXT", "HEALTHMOUNT", "JUMPBAR", "CHAT", "PLAYER_LIST",
            "DEBUG", "POTION_ICONS", "SUBTITLES", "FPS_GRAPH", "VIGNETTE"
        ));
    }
}
