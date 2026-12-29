package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mappet.client.CustomBlockPack;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.function.Consumer;

/** Texture picker including Minecraft block textures and config models textures. */
public class GuiBlockTextureOverlayPanel extends GuiResourceLocationOverlayPanel
{
    public GuiBlockTextureOverlayPanel(MinecraftClient mc, Consumer<Identifier> callback)
    {
        this(mc, callback, mchorse.mappet.client.renders.block.CustomBlockTextures.getAvailable());
    }

    public GuiBlockTextureOverlayPanel(MinecraftClient mc, Consumer<Identifier> callback,
        java.util.Set<Identifier> textures)
    {
        super(mc, IKey.lang("mappet.gui.texture_picker.title"), textures, callback);

        /* Put the user's own config model textures first so "benz.png" is
           immediately visible near the top instead of after all mod/vanilla
           textures. */
        List<String> list = this.rls.list.getList();
        String none = I18n.translate("mappet.gui.none");

        list.remove(none);
        list.sort((a, b) ->
        {
            int priorityA = texturePriority(a);
            int priorityB = texturePriority(b);

            return priorityA != priorityB ? Integer.compare(priorityA, priorityB) : a.compareTo(b);
        });
        list.add(0, none);
        this.rls.list.update();
    }

    @Override
    public GuiResourceLocationOverlayPanel set(String rl)
    {
        super.set(rl);

        /* Always open at the top so config model textures (which are sorted
           first) are visible instead of being scrolled away to a previously
           selected vanilla/mod texture that happens to be far down the list. */
        this.rls.list.scroll.scrollTo(0);

        return this;
    }

    private static int texturePriority(String value)
    {
        if (value.startsWith(CustomBlockPack.MODEL_NS + ":"))
        {
            return 0;
        }

        if (value.startsWith(CustomBlockPack.BLOCK_NS + ":"))
        {
            return 1;
        }

        return 2;
    }
}
