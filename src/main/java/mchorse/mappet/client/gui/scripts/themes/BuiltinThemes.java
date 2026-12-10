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
    private static final int MARKER_VERSION = 3;

    private static final ThemeSpec[] EXTRA_THEMES = {
        new ThemeSpec("3024.json", "3024", "090300", "807d7c", true,
            "db2d20", "01a0e4", "fded02", "e8bbd0", "01a252", "5c5855", "a16a94", "a5a2a2"),
        new ThemeSpec("ashes.json", "Ashes", "1C2023", "ADB3BA", true,
            "C7AE95", "AE95C7", "AEC795", "C7C795", "95C7AE", "747C84", "C795AE", "C7CCD1"),
        new ThemeSpec("ayu-dark.json", "Ayu Dark", "0F1419", "BFBDB6", true,
            "F07178", "59C2FF", "FFB454", "FF8F40", "B8CC52", "515d6a", "D2A6FF", "E6E1CF"),
        new ThemeSpec("bespin.json", "Bespin", "28211c", "797977", true,
            "cf6a4c", "5ea6ea", "f9ee98", "cf7d34", "54be0d", "666666", "9b859d", "8a8986"),
        new ThemeSpec("circus.json", "Circus", "191919", "595959", true,
            "dc657d", "639ee4", "c3ba63", "4bb1a7", "84b97c", "5f5a60", "b888e2", "a7a7a7"),
        new ThemeSpec("classic-dark.json", "Classic Dark", "151515", "B0B0B0", true,
            "AC4142", "6A9FB5", "F4BF75", "D28445", "90A959", "595959", "AA759F", "D0D0D0"),
        new ThemeSpec("codeschool.json", "Codeschool", "232c31", "84898c", true,
            "5576a7", "6d7194", "b3624b", "43820d", "2e808c", "656d69", "c59820", "9ea7a6"),
        new ThemeSpec("darcula.json", "Darcula", "2b2b2b", "a4a3a3", true,
            "4eade5", "9876aa", "bbb529", "689757", "6a8759", "686b6e", "cc7832", "a9b7c6"),
        new ThemeSpec("darkmoss.json", "Darkmoss", "171e1f", "818f80", true,
            "ff4658", "498091", "fdb11f", "e6db74", "499180", "555e5f", "9bc0c8", "c7c7a5"),
        new ThemeSpec("darktooth.json", "Darktooth", "1D2021", "928374", true,
            "FB543F", "257586", "FAC03B", "FE8625", "95C085", "665C54", "9a5881", "A89984"),
        new ThemeSpec("decaf.json", "Decaf", "2d2d2d", "b4b7b4", true,
            "ff7f7b", "90bee1", "ffd67c", "ffbf70", "beda78", "777777", "efb3f7", "cccccc"),
        new ThemeSpec("default-dark.json", "Default Dark", "181818", "b8b8b8", true,
            "ab4642", "7cafc2", "f7ca88", "dc9656", "a1b56c", "606060", "ba8baf", "d8d8d8"),
        new ThemeSpec("edge-dark.json", "Edge Dark", "262729", "73b3e7", true,
            "e77171", "73b3e7", "dbb774", "e77171", "a1bf78", "65686d", "d390e7", "b7bec9"),
        new ThemeSpec("eighties.json", "Eighties", "2d2d2d", "a09f93", true,
            "f2777a", "6699cc", "ffcc66", "f99157", "99cc99", "747369", "cc99cc", "d3d0c8"),
        new ThemeSpec("embers.json", "Embers", "16130F", "8A8075", true,
            "826D57", "745f88", "6D8257", "828257", "57826D", "625950", "82576D", "A39A90"),
        new ThemeSpec("equilibrium-dark.json", "Equilibrium Dark", "0c1118", "949088", true,
            "f04339", "008dd1", "bb8801", "df5923", "7f8b00", "7b776e", "6a7fd2", "afaba2"),
        new ThemeSpec("espresso.json", "Espresso", "2d2d2d", "b4b7b4", true,
            "d25252", "6c99bb", "ffc66d", "f9a959", "a5c261", "777777", "d197d9", "cccccc"),
        new ThemeSpec("eva-dim.json", "Eva Dim", "2a3b4d", "7e90a3", true,
            "c4676c", "1ae1dc", "cfd05d", "ff9966", "5de561", "55799c", "9c6cd3", "a4a7aa"),
        new ThemeSpec("gotham.json", "Gotham", "0c1014", "2f5c69", true,
            "c23127", "3c6e7d", "edb443", "d26937", "33859E", "3b5f6d", "888ca6", "599cab"),
        new ThemeSpec("hopscotch.json", "Hopscotch", "322931", "989498", true,
            "dd464c", "1290bf", "fdcc59", "fd8b19", "8fc13e", "797379", "c85e7c", "b9b5b8"),
        new ThemeSpec("irblack.json", "IR Black", "000000", "918f88", true,
            "ff6c60", "96cbfe", "ffffb6", "e9c062", "a8ff60", "6c6c66", "ff73fd", "b5b3aa"),
        new ThemeSpec("material-darker.json", "Material Darker", "212121", "B2CCD6", true,
            "F07178", "82AAFF", "FFCB6B", "F78C6C", "C3E88D", "656565", "C792EA", "EEFFFF"),
        new ThemeSpec("oxocarbon-dark.json", "Oxocarbon Dark", "161616", "dde1e6", true,
            "3ddbd9", "42be65", "ee5396", "78a9ff", "33b1ff", "5b5b5b", "be95ff", "f2f4f8"),
        new ThemeSpec("rebecca.json", "Rebecca", "292a44", "a0a0c5", true,
            "a0a0c5", "2de0a7", "ae81ff", "efe4a1", "6dfedf", "666699", "7aa5ff", "f1eff8"),
        new ThemeSpec("shades-of-purple.json", "Shades of Purple", "1e1e3f", "6871ff", true,
            "d90429", "704cff", "ffe700", "f92a1c", "3ad900", "808080", "ff2c70", "c7c7c7"),
        new ThemeSpec("snazzy.json", "Snazzy", "282a36", "a5a5a9", true,
            "ff5c57", "57c7ff", "f3f99d", "ff9f43", "5af78e", "78787e", "ff6ac1", "e2e4e5"),
        new ThemeSpec("spaceduck.json", "Spaceduck", "16172d", "818596", true,
            "e33400", "7a5ccc", "f2ce00", "e39400", "5ccc96", "686f9a", "b3a1e6", "ecf0c1"),
        new ThemeSpec("zenburn.json", "Zenburn", "383838", "808080", true,
            "dca3a3", "7cb8bb", "e0cf9f", "dfaf8f", "6f8c6f", "767676", "dc8cc3", "dcdccc"),
        new ThemeSpec("ayu-light.json", "Ayu Light", "FAFAFA", "828C99", false,
            "e46b72", "3193c3", "b68237", "d47835", "729800", "9a9ea4", "A37ACC", "5C6773"),
        new ThemeSpec("brushtrees.json", "Brush Trees", "E3EFEF", "8299A1", false,
            "a17979", "7f85aa", "808664", "978371", "6c8f6b", "81959a", "a179a0", "576872"),
        new ThemeSpec("classic-light.json", "Classic Light", "F5F5F5", "505050", false,
            "AC4142", "5f8fa3", "ab8652", "bd773e", "7a904c", "969696", "AA759F", "303030"),
        new ThemeSpec("cupcake.json", "Cupcake", "fbf1f2", "9d95a6", false,
            "c07178", "6c8fb0", "a58551", "a48065", "828f52", "99949e", "9f8299", "6f677a"),
        new ThemeSpec("cupertino.json", "Cupertino", "ffffff", "808080", false,
            "c41a15", "0000ff", "826b28", "d47800", "007400", "808080", "a90d91", "404040"),
        new ThemeSpec("danqing-light.json", "Danqing Light", "fcfefd", "95a09b", false,
            "d47a5e", "968bc1", "a88828", "B38A61", "759852", "98a29e", "a383b6", "5a605d"),
        new ThemeSpec("default-light.json", "Default Light", "f8f8f8", "585858", false,
            "ab4642", "6995a5", "a18358", "bb8049", "819156", "9c9c9c", "a77d9e", "383838"),
        new ThemeSpec("dirtysea.json", "Dirtysea", "e0e0e0", "202020", false,
            "840000", "007300", "755B00", "006565", "730073", "707070", "000090", "000000"),
        new ThemeSpec("edge-light.json", "Edge Light", "fafafa", "6587bf", false,
            "db7070", "6587bf", "b6811d", "db7070", "769747", "5e646f", "b870ce", "5e646f"),
        new ThemeSpec("equilibrium-light.json", "Equilibrium Light", "f5f0e7", "5a5f66", false,
            "d02023", "0073b5", "9d6f00", "bf3e05", "637200", "73777f", "4e66b6", "43474e"),
        new ThemeSpec("fruit-soda.json", "Fruit Soda", "f1ecf1", "979598", false,
            "fe3e31", "2931df", "948802", "d85d07", "2b942e", "919092", "611fce", "515151"),
        new ThemeSpec("google-light.json", "Google Light", "ffffff", "969896", false,
            "CC342B", "3971ED", "c9871b", "ed6535", "198844", "999c99", "A36AC7", "373b41"),
        new ThemeSpec("sakura.json", "Sakura", "feedf3", "665055", false,
            "df2d52", "006e93", "a57e52", "dd5c1b", "2e916d", "755f64", "5e2180", "564448"),
        new ThemeSpec("selenized-light.json", "Selenized Light", "fbf3db", "909995", false,
            "cc1729", "006dce", "a78300", "bc5819", "428b00", "909995", "825dc0", "53676d"),
        new ThemeSpec("unikitty-light.json", "Unikitty Light", "ffffff", "89878b", false,
            "d8137f", "775dff", "d1830d", "d65407", "16a490", "9f9da0", "aa17e6", "6c696e"),
    };

    private BuiltinThemes() {}

    public static void install(File folder)
    {
        File marker = new File(folder, MARKER);

        if (readMarker(marker) >= MARKER_VERSION)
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
        install(folder, "trench_night.json", trenchNight());
        install(folder, "one_light.json", oneLight());
        install(folder, "github_dark.json", githubDark());
        install(folder, "material_palenight.json", materialPalenight());
        install(folder, "oceanic_next.json", oceanicNext());
        install(folder, "night_owl.json", nightOwl());
        install(folder, "tomorrow_night.json", tomorrowNight());
        install(folder, "monokai_pro.json", monokaiPro());
        install(folder, "horizon.json", horizon());
        install(folder, "rose_pine_dawn.json", rosePineDawn());
        install(folder, "kanagawa_lotus.json", kanagawaLotus());

        for (ThemeSpec spec : EXTRA_THEMES)
        {
            install(folder, spec.file, spec.style);
        }

        try
        {
            Files.writeString(marker.toPath(), String.valueOf(MARKER_VERSION));
        }
        catch (IOException e)
        {
            Mappet.LOGGER.warn("Could not write editor themes marker {}", marker, e);
        }
    }

    private static int readMarker(File marker)
    {
        if (!marker.isFile())
        {
            return 0;
        }

        try
        {
            return Integer.parseInt(Files.readString(marker.toPath()).trim());
        }
        catch (Exception e)
        {
            return 0;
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

    private static SyntaxStyle trenchNight()
    {
        SyntaxStyle style = base("Trench Night", 0x1b1b1b, 0x4e4e4e, true);

        style.primary = 0xff8bb9;
        style.secondary = 0x6ba5ff;
        style.identifier = 0xffdd4c;
        style.special = 0xff79d2;
        style.strings = 0xff9d71;
        style.comments = 0x496552;
        style.numbers = 0x99ff8f;
        style.other = 0xd2e2ff;

        return style;
    }

    private static SyntaxStyle oneLight()
    {
        SyntaxStyle style = base("One Light", 0xfafafa, 0x8a8a8f, false);

        style.primary = 0xa626a4;
        style.secondary = 0x4078f2;
        style.identifier = 0x9a6a00;
        style.special = 0x986801;
        style.strings = 0x50a14f;
        style.comments = 0x8a8a8f;
        style.numbers = 0x986801;
        style.other = 0x383a42;

        return style;
    }

    private static SyntaxStyle githubDark()
    {
        SyntaxStyle style = base("GitHub Dark", 0x0d1117, 0x6e7681, true);

        style.primary = 0xff7b72;
        style.secondary = 0xd2a8ff;
        style.identifier = 0x79c0ff;
        style.special = 0xffa657;
        style.strings = 0xa5d6ff;
        style.comments = 0x8b949e;
        style.numbers = 0x79c0ff;
        style.other = 0xc9d1d9;

        return style;
    }

    private static SyntaxStyle materialPalenight()
    {
        SyntaxStyle style = base("Material Palenight", 0x292d3e, 0x7a82a8, true);

        style.primary = 0xc792ea;
        style.secondary = 0x82aaff;
        style.identifier = 0xffcb6b;
        style.special = 0xf78c6c;
        style.strings = 0xc3e88d;
        style.comments = 0x7a82a8;
        style.numbers = 0xf78c6c;
        style.other = 0xa6accd;

        return style;
    }

    private static SyntaxStyle oceanicNext()
    {
        SyntaxStyle style = base("Oceanic Next", 0x1b2b34, 0x7a8a96, true);

        style.primary = 0xc594c5;
        style.secondary = 0x6699cc;
        style.identifier = 0xfac863;
        style.special = 0xf99157;
        style.strings = 0x99c794;
        style.comments = 0x7a8a96;
        style.numbers = 0xf99157;
        style.other = 0xc0c5ce;

        return style;
    }

    private static SyntaxStyle nightOwl()
    {
        SyntaxStyle style = base("Night Owl", 0x011627, 0x5f7e97, true);

        style.primary = 0xc792ea;
        style.secondary = 0x82aaff;
        style.identifier = 0xaddb67;
        style.special = 0x7fdbca;
        style.strings = 0xecc48d;
        style.comments = 0x637777;
        style.numbers = 0xf78c6c;
        style.other = 0xd6deeb;

        return style;
    }

    private static SyntaxStyle tomorrowNight()
    {
        SyntaxStyle style = base("Tomorrow Night", 0x1d1f21, 0x7a7a7a, true);

        style.primary = 0xb294bb;
        style.secondary = 0x81a2be;
        style.identifier = 0xf0c674;
        style.special = 0xde935f;
        style.strings = 0xb5bd68;
        style.comments = 0x969896;
        style.numbers = 0xde935f;
        style.other = 0xc5c8c6;

        return style;
    }

    private static SyntaxStyle monokaiPro()
    {
        SyntaxStyle style = base("Monokai Pro", 0x2d2a2e, 0x8a888a, true);

        style.primary = 0xff6188;
        style.secondary = 0xa9dc76;
        style.identifier = 0xffd866;
        style.special = 0xfc9867;
        style.strings = 0xffd866;
        style.comments = 0x8a888a;
        style.numbers = 0xab9df2;
        style.other = 0xfcfcfa;

        return style;
    }

    private static SyntaxStyle horizon()
    {
        SyntaxStyle style = base("Horizon", 0x1c1e26, 0x6c6f93, true);

        style.primary = 0xe95678;
        style.secondary = 0x25b0bc;
        style.identifier = 0xfab795;
        style.special = 0xf09483;
        style.strings = 0xfab795;
        style.comments = 0x6c6f93;
        style.numbers = 0xfac29a;
        style.other = 0xd5d8da;

        return style;
    }

    private static SyntaxStyle rosePineDawn()
    {
        SyntaxStyle style = base("Rosé Pine Dawn", 0xfaf4ed, 0x7a7590, false);

        style.primary = 0x7a6394;
        style.secondary = 0x3d7a85;
        style.identifier = 0xb35b79;
        style.special = 0xb35b79;
        style.strings = 0xa66a00;
        style.comments = 0x7a7590;
        style.numbers = 0x9c4a63;
        style.other = 0x575279;

        return style;
    }

    private static SyntaxStyle kanagawaLotus()
    {
        SyntaxStyle style = base("Kanagawa Lotus", 0xf2ecbc, 0x6f6f65, false);

        style.primary = 0x624c83;
        style.secondary = 0x4d699b;
        style.identifier = 0x77713f;
        style.special = 0xb35b79;
        style.strings = 0x5a7339;
        style.comments = 0x6f6f65;
        style.numbers = 0xb35b79;
        style.other = 0x545464;

        return style;
    }

    private static final class ThemeSpec
    {
        private final String file;
        private final SyntaxStyle style;

        private ThemeSpec(String file, String title, String background, String lineNumbers, boolean shadow,
            String primary, String secondary, String identifier, String special, String strings,
            String comments, String numbers, String other)
        {
            this.file = file;
            this.style = base(title, parse(background), parse(lineNumbers), shadow);

            this.style.primary = parse(primary);
            this.style.secondary = parse(secondary);
            this.style.identifier = parse(identifier);
            this.style.special = parse(special);
            this.style.strings = parse(strings);
            this.style.comments = parse(comments);
            this.style.numbers = parse(numbers);
            this.style.other = parse(other);
        }

        private static int parse(String color)
        {
            return Integer.parseInt(color, 16);
        }
    }
}
