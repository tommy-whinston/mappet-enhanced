package mchorse.mappet.api.ui;

import mchorse.mappet.api.ui.utils.UIRootComponent;
import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public class UI extends AbstractData
{
    private UUID id;

    public UIRootComponent root = new UIRootComponent();
    public boolean background;
    public boolean closable = true;
    public boolean paused;

    public UI()
    {
        this(UUID.randomUUID());
    }

    public UI(UUID id)
    {
        this.id = id;
    }

    public UUID getUIId()
    {
        return this.id;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putUuid("ID", this.id);
        tag.put("Root", this.root.serializeNBT());
        tag.putBoolean("Background", this.background);
        tag.putBoolean("Closeable", this.closable);
        tag.putBoolean("Paused", this.paused);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.root.deserializeNBT(tag.getCompound("Root"));

        if (tag.containsUuid("ID"))
        {
            this.id = tag.getUuid("ID");
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getBoolean("Background");
        }

        if (tag.contains("Closeable"))
        {
            this.closable = tag.getBoolean("Closeable");
        }

        if (tag.contains("Paused"))
        {
            this.paused = tag.getBoolean("Paused");
        }
    }
}
