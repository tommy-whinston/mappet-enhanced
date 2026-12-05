package mchorse.mappet.client.gui.utils.overlays;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import mchorse.mappet.utils.Utils;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.client.gui.utils.keys.LangKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.resource.Resource;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.registry.Registries;
import org.apache.commons.io.IOUtils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class GuiSoundOverlayPanel extends GuiResourceLocationOverlayPanel
{
    private static Set<Identifier> extraSounds = new HashSet<Identifier>();
    private static long lastUpdate;

    private static Set<Identifier> getSoundEvents()
    {
        Set<Identifier> locations = new HashSet<Identifier>();

        if (lastUpdate < LangKey.lastTime)
        {
            extraSounds.clear();

            updateSounds("b.a");
            updateSounds("mp.sounds");

            lastUpdate = LangKey.lastTime;
        }

        locations.addAll(Registries.SOUND_EVENT.getIds());
        locations.addAll(extraSounds);

        return locations;
    }

    private static void updateSounds(String rp)
    {
        try
        {
            Resource resource = MinecraftClient.getInstance().getResourceManager().getResource(new Identifier(rp, "sounds.json")).orElseThrow();
            JsonElement element = new JsonParser().parse(IOUtils.toString(resource.getInputStream(), Utils.getCharset()));

            if (element.isJsonObject())
            {
                for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet())
                {
                    extraSounds.add(new Identifier(rp, entry.getKey()));
                }
            }
        }
        catch (Exception e)
        {}
    }

    public GuiSoundOverlayPanel(MinecraftClient mc, Consumer<Identifier> callback)
    {
        super(mc, IKey.lang("mappet.gui.overlays.sounds.main"), getSoundEvents(), callback);

        GuiIconElement edit = new GuiIconElement(mc, Icons.SOUND, (b) -> this.playSound());

        edit.flex().wh(16, 16);
        this.icons.add(edit);
    }

    private void playSound()
    {
        if (this.rls.list.getIndex() <= 0)
        {
            return;
        }

        Identifier location = new Identifier(this.rls.list.getCurrentFirst());
        float x = (float) this.mc.player.getX();
        float y = (float) this.mc.player.getY();
        float z = (float) this.mc.player.getZ();

        this.mc.getSoundManager().play(new PositionedSoundInstance(location, SoundCategory.MASTER, 1, 1,
            Random.create(), false, 0, SoundInstance.AttenuationType.LINEAR, x, y, z, false));
    }
}
