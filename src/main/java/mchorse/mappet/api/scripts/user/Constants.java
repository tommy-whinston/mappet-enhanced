package mchorse.mappet.api.scripts.user;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** Constants exposed through {@code mappet.getConstants()}. */
public class Constants
{
    public final int MAIN = 0;
    public final int OFF = 1;

    public final String FOV = "fov";
    public final String GAMMA = "gamma";
    public final String RENDER_DISTANCE = "render_distance";
    public final String VIEW_DISTANCE = "view_distance";
    public final String SIMULATION_DISTANCE = "simulation_distance";
    public final String MOUSE_SENSITIVITY = "mouse_sensitivity";
    public final String GUI_SCALE = "gui_scale";
    public final String MAX_FPS = "max_fps";
    public final String CHAT_OPACITY = "chat_opacity";
    public final String CHAT_SCALE = "chat_scale";
    public final String CHAT_WIDTH = "chat_width";
    public final String MAIN_ARM = "main_arm";
    public final String AUTO_JUMP = "auto_jump";
    public final String INVERT_MOUSE = "invert_mouse";
    public final String BOB_VIEW = "bob_view";
    public final String FULLSCREEN = "fullscreen";
    public final String VSYNC = "vsync";
    public final String ENTITY_SHADOWS = "entity_shadows";
    public final String FORCE_UNICODE_FONT = "force_unicode_font";
    public final String PARTICLES = "particles";
    public final String NARRATOR = "narrator";
    public final String ATTACK_INDICATOR = "attack_indicator";
    public final String GRAPHICS = "graphics";
    public final String CLOUDS = "clouds";
    public final String AO = "ao";
    public final String CHAT_VISIBILITY = "chat_visibility";
    public final String CHAT_LINKS = "chat_links";
    public final String CHAT_COLORS = "chat_colors";
    public final String REDUCED_DEBUG_INFO = "reduced_debug_info";
    public final String TOUCHSCREEN = "touchscreen";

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
