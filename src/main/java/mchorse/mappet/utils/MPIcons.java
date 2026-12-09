package mchorse.mappet.utils;

import mchorse.mappet.Mappet;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.utils.resources.ResourceLocation;

public class MPIcons
{
    public static final ResourceLocation TEXTURE = new ResourceLocation(Mappet.MOD_ID, "textures/gui/icons.png");

    public static final Icon CONSOLE = new Icon(TEXTURE, 0, 0);
    public static final Icon IN = new Icon(TEXTURE, 16, 0);
    public static final Icon OUT = new Icon(TEXTURE, 32, 0);

    public static void register()
    {
        IconRegistry.register("console", CONSOLE);
        IconRegistry.register("in", IN);
        IconRegistry.register("out", OUT);
    }
}
