package mchorse.mappet.client.gui.scripts.themes;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.scripts.utils.SyntaxStyle;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Built-in editor themes.
 *
 * <p>Themes are written into the config folder on first launch. Existing files
 * are never overwritten, so user edits are preserved. A marker file prevents
 * deleted themes from being restored on every game start.</p>
 */
public final class BuiltinThemes
{
    private static final String MARKER = ".builtin";
    private static final String MARKER_VERSION = "1";

    private BuiltinThemes() {}

    public static void install(File folder)
    {
        File marker = new File(folder, MARKER);

        if (marker.isFile())
        {
            return;
        }

        install(folder, "monokai.json", new SyntaxStyle());
        install(folder, "dracula.json", dracula());
        install(folder, "one_dark.json", oneDark());
        install(folder, "nord.json", nord());
        install(folder, "gruvbox_dark.json", gruvboxDark());
        install(folder, "tokyo_night.json", tokyoNight());
        install(folder, "catppuccin_mocha.json", catppuccinMocha());
        install(folder, "rose_pine.json", rosePine());
        install(folder, "kanagawa.json", kanagawa());
        install(folder, "solarized_dark.json", solarizedDark());
        install(folder, "solarized_light.json", solarizedLight());
        install(folder, "github_light.json", githubLight());
        install(folder, "catppuccin_latte.json", catppuccinLatte());
        install(folder, "gruvbox_light.json", gruvboxLight());
        install(folder, "everforest_dark.json", everforestDark());
        install(folder, "ayu_mirage.json", ayuMirage());

        try
        {
            Files.writeString(marker.toPath(), MARKER_VERSION);
        }
        catch (IOException e)
        {
            Mappet.LOGGER.warn("Could not write editor themes marker {}", marker, e);
        }
    }

    private static void install(File folder, String fileName, SyntaxStyle style)
    {
        File file = new File(folder, fileName);

        if (!file.isFile())
        {
            Themes.writeTheme(file, style);
        }
    }

    private static SyntaxStyle base(String title, int background, int lineNumbers, boolean shadow)
    {
        SyntaxStyle style = new SyntaxStyle();

        style.title = title;
        style.background = background;
        style.lineNumbers = lineNumbers;
        style.shadow = shadow;

        return style;
    }

    private static SyntaxStyle dracula()
    {
        SyntaxStyle style = base("Dracula", 0x2b2b2b, 0x5e6163, true);

        style.primary = 0xcc7832;
        style.secondary = 0x9876aa;
        style.identifier = 0xffc66d;
        style.special = 0xcc7832;
        style.strings = 0x619554;
        style.comments = 0x808080;
        style.numbers = 0x6694b8;
        style.other = 0xa9b7c6;

        return style;
    }

    private static SyntaxStyle oneDark()
    {
        SyntaxStyle style = base("One Dark", 0x282c34, 0x7f848e, true);

        style.primary = 0xc678dd;
        style.secondary = 0x61afef;
        style.identifier = 0xe5c07b;
        style.special = 0xe5c07b;
        style.strings = 0x98c379;
        style.comments = 0x7f848e;
        style.numbers = 0xd19a66;
        style.other = 0xabb2bf;

        return style;
    }

    private static SyntaxStyle nord()
    {
        SyntaxStyle style = base("Nord", 0x2e3440, 0x7b88a1, true);

        style.primary = 0x81a1c1;
        style.secondary = 0x88c0d0;
        style.identifier = 0x8fbcbb;
        style.special = 0xebcb8b;
        style.strings = 0xa3be8c;
        style.comments = 0x7b88a1;
        style.numbers = 0xb48ead;
        style.other = 0xd8dee9;

        return style;
    }

    private static SyntaxStyle gruvboxDark()
    {
        SyntaxStyle style = base("Gruvbox Dark", 0x282828, 0x7c6f64, true);

        style.primary = 0xfb4934;
        style.secondary = 0x83a598;
        style.identifier = 0xb8bb26;
        style.special = 0xfe8019;
        style.strings = 0xb8bb26;
        style.comments = 0x928374;
        style.numbers = 0xd3869b;
        style.other = 0xebdbb2;

        return style;
    }

    private static SyntaxStyle tokyoNight()
    {
        SyntaxStyle style = base("Tokyo Night", 0x1a1b26, 0x737aa2, true);

        style.primary = 0xbb9af7;
        style.secondary = 0x7aa2f7;
        style.identifier = 0x7dcfff;
        style.special = 0xe0af68;
        style.strings = 0x9ece6a;
        style.comments = 0x737aa2;
        style.numbers = 0xff9e64;
        style.other = 0xa9b1d6;

        return style;
    }

    private static SyntaxStyle catppuccinMocha()
    {
        SyntaxStyle style = base("Catppuccin Mocha", 0x1e1e2e, 0x7f849c, true);

        style.primary = 0xcba6f7;
        style.secondary = 0x89b4fa;
        style.identifier = 0x94e2d5;
        style.special = 0xf5c2e7;
        style.strings = 0xa6e3a1;
        style.comments = 0x6c7086;
        style.numbers = 0xfab387;
        style.other = 0xcdd6f4;

        return style;
    }

    private static SyntaxStyle rosePine()
    {
        SyntaxStyle style = base("Rosé Pine", 0x191724, 0x6e6a86, true);

        style.primary = 0xc4a7e7;
        style.secondary = 0x9ccfd8;
        style.identifier = 0x9ccfd8;
        style.special = 0xebbcba;
        style.strings = 0xf6c177;
        style.comments = 0x6e6a86;
        style.numbers = 0xeb6f92;
        style.other = 0xe0def4;

        return style;
    }

    private static SyntaxStyle kanagawa()
    {
        SyntaxStyle style = base("Kanagawa", 0x1f1f28, 0x727169, true);

        style.primary = 0x957fb8;
        style.secondary = 0x7e9cd8;
        style.identifier = 0x7fb4ca;
        style.special = 0xe6c384;
        style.strings = 0x98bb6c;
        style.comments = 0x727169;
        style.numbers = 0xd27e99;
        style.other = 0xdcd7ba;

        return style;
    }

    private static SyntaxStyle solarizedDark()
    {
        SyntaxStyle style = base("Solarized Dark", 0x002b36, 0x586e75, true);

        style.primary = 0x859900;
        style.secondary = 0x268bd2;
        style.identifier = 0xb58900;
        style.special = 0xcb4b16;
        style.strings = 0x2aa198;
        style.comments = 0x586e75;
        style.numbers = 0xd33682;
        style.other = 0x839496;

        return style;
    }

    private static SyntaxStyle solarizedLight()
    {
        SyntaxStyle style = base("Solarized Light", 0xfdf6e3, 0x7a8a8a, false);

        style.primary = 0x6c7a00;
        style.secondary = 0x1e6fa8;
        style.identifier = 0x8a6a00;
        style.special = 0xcb4b16;
        style.strings = 0x1f7a73;
        style.comments = 0x7a8a8a;
        style.numbers = 0xd33682;
        style.other = 0x657b83;

        return style;
    }

    private static SyntaxStyle githubLight()
    {
        SyntaxStyle style = base("GitHub Light", 0xffffff, 0x8c959f, false);

        style.primary = 0xcf222e;
        style.secondary = 0x8250df;
        style.identifier = 0x8250df;
        style.special = 0x953800;
        style.strings = 0x0a3069;
        style.comments = 0x6e7781;
        style.numbers = 0x0550ae;
        style.other = 0x24292f;

        return style;
    }

    private static SyntaxStyle catppuccinLatte()
    {
        SyntaxStyle style = base("Catppuccin Latte", 0xeff1f5, 0x7c7f93, false);

        style.primary = 0x8839ef;
        style.secondary = 0x1e66f5;
        style.identifier = 0x179299;
        style.special = 0xd20f39;
        style.strings = 0x2e7d32;
        style.comments = 0x7c7f93;
        style.numbers = 0xc2410c;
        style.other = 0x4c4f69;

        return style;
    }

    private static SyntaxStyle gruvboxLight()
    {
        SyntaxStyle style = base("Gruvbox Light", 0xfbf1c7, 0x928374, false);

        style.primary = 0x9d0006;
        style.secondary = 0x076678;
        style.identifier = 0x427b58;
        style.special = 0xaf3a03;
        style.strings = 0x79740e;
        style.comments = 0x928374;
        style.numbers = 0x8f3f71;
        style.other = 0x3c3836;

        return style;
    }

    private static SyntaxStyle everforestDark()
    {
        SyntaxStyle style = base("Everforest Dark", 0x2d353b, 0x7a8478, true);

        style.primary = 0xe67e80;
        style.secondary = 0x7fbbb3;
        style.identifier = 0xdbbc7f;
        style.special = 0xe69875;
        style.strings = 0xa7c080;
        style.comments = 0x859289;
        style.numbers = 0xd699b6;
        style.other = 0xd3c6aa;

        return style;
    }

    private static SyntaxStyle ayuMirage()
    {
        SyntaxStyle style = base("Ayu Mirage", 0x1f2430, 0x6a7480, true);

        style.primary = 0xf28779;
        style.secondary = 0x73d0ff;
        style.identifier = 0x73d0ff;
        style.special = 0xffa759;
        style.strings = 0xbae67e;
        style.comments = 0x6a7480;
        style.numbers = 0xffcc66;
        style.other = 0xcbccc6;

        return style;
    }
}
