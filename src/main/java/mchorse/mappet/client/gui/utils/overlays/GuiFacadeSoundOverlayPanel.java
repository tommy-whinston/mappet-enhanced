package mchorse.mappet.client.gui.utils.overlays;

import mchorse.mappet.utils.FacadeSound;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiLabelSearchListElement;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.BlockSoundGroup;

import java.util.function.Consumer;

/** Searchable overlay for picking a texture block sound, with a preview button. */
public class GuiFacadeSoundOverlayPanel extends GuiOverlayPanel
{
    public GuiLabelSearchListElement<FacadeSound> sounds;

    private final Consumer<FacadeSound> callback;

    public GuiFacadeSoundOverlayPanel(MinecraftClient mc, FacadeSound current, Consumer<FacadeSound> callback)
    {
        super(mc, IKey.lang("mappet.gui.facade.sound_title"));

        this.callback = callback;

        this.sounds = new GuiLabelSearchListElement<>(mc, (list) -> this.accept(list.get(0)));
        this.sounds.label = IKey.lang("mappet.gui.search");
        this.sounds.flex().relative(this.content).wh(1F, 1F);

        for (FacadeSound sound : FacadeSound.values())
        {
            this.sounds.list.add(new Label<>(IKey.lang("mappet.gui.facade.sound." + sound.asString()), sound));
        }

        this.sounds.list.update();
        this.sounds.list.scroll.scrollSpeed *= 3;

        this.content.add(this.sounds);

        GuiIconElement play = new GuiIconElement(mc, Icons.SOUND, (b) -> this.playSound());

        play.flex().wh(16, 16);
        this.icons.add(play);

        this.set(current);
    }

    public GuiFacadeSoundOverlayPanel set(FacadeSound sound)
    {
        this.sounds.filter("", true);

        for (Label<FacadeSound> label : this.sounds.list.getList())
        {
            if (label.value == sound)
            {
                this.sounds.list.setCurrentScroll(label);
                break;
            }
        }

        return this;
    }

    private void accept(Label<FacadeSound> label)
    {
        if (label != null && this.callback != null)
        {
            this.callback.accept(label.value);
        }
    }

    private void playSound()
    {
        Label<FacadeSound> label = this.sounds.list.getCurrentFirst();

        if (label == null || label.value == null)
        {
            return;
        }

        BlockSoundGroup group = label.value.getGroup();

        if (group == null)
        {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        mc.getSoundManager().play(PositionedSoundInstance.master(group.getStepSound(),
            group.getPitch(), group.getVolume() * 0.6F));
    }
}
