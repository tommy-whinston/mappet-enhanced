package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class GuiEntityOverlayPanel extends GuiResourceLocationOverlayPanel
{
    private static Set<Identifier> getKeys()
    {
        Set<Identifier> keys = new HashSet<Identifier>(Registries.ENTITY_TYPE.getIds());

        return keys;
    }

    public GuiEntityOverlayPanel(MinecraftClient mc, Consumer<Identifier> callback)
    {
        super(mc, IKey.lang("mappet.gui.overlays.entities.main"), getKeys(), callback);
    }
}