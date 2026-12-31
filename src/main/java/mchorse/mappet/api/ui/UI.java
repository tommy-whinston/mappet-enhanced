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
    public Integer backgroundTop;
    public Integer backgroundBottom;
    public String backgroundImage = "";
    public int backgroundImageWidth = 256;
    public int backgroundImageHeight = 256;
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

        if (this.backgroundTop != null)
        {
            tag.putInt("BackgroundTop", this.backgroundTop);
        }

        if (this.backgroundBottom != null)
        {
            tag.putInt("BackgroundBottom", this.backgroundBottom);
        }

        if (this.backgroundImage != null && !this.backgroundImage.isEmpty())
        {
            tag.putString("BackgroundImage", this.backgroundImage);
        }

        tag.putInt("BackgroundImageWidth", this.backgroundImageWidth);
        tag.putInt("BackgroundImageHeight", this.backgroundImageHeight);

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

        if (tag.contains("BackgroundTop"))
        {
            this.backgroundTop = tag.getInt("BackgroundTop");
        }

        if (tag.contains("BackgroundBottom"))
        {
            this.backgroundBottom = tag.getInt("BackgroundBottom");
        }

        if (tag.contains("BackgroundImage"))
        {
            this.backgroundImage = tag.getString("BackgroundImage");
        }

        if (tag.contains("BackgroundImageWidth"))
        {
            this.backgroundImageWidth = tag.getInt("BackgroundImageWidth");
        }

        if (tag.contains("BackgroundImageHeight"))
        {
            this.backgroundImageHeight = tag.getInt("BackgroundImageHeight");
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
