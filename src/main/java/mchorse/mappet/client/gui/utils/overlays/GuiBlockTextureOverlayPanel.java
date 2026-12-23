package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.util.function.Consumer;

/** Texture picker including Minecraft block textures and config models textures. */
public class GuiBlockTextureOverlayPanel extends GuiResourceLocationOverlayPanel
{
    public GuiBlockTextureOverlayPanel(MinecraftClient mc, Consumer<Identifier> callback)
    {
        super(mc, IKey.lang("mappet.gui.texture_picker.title"),
            mchorse.mappet.client.renders.block.CustomBlockTextures.getAvailable(), callback);
    }
}
