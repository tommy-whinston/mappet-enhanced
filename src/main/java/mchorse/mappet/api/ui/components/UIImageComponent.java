package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiImageElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Image UI component.
 *
 * <p>Draws a texture resource location inside the component's frame. The
 * texture is scaled to fit the component size.</p>
 */
public class UIImageComponent extends UIComponent
{
    public String texture = "";
    public int color = 0xffffffff;
    public int textureWidth = 256;
    public int textureHeight = 256;

    public UIImageComponent texture(String texture)
    {
        this.change("Texture");

        this.texture = texture == null ? "" : texture;

        return this;
    }

    public UIImageComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    public UIImageComponent textureSize(int width, int height)
    {
        this.change("TextureSize");

        this.textureWidth = Math.max(1, width);
        this.textureHeight = Math.max(1, height);

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiImageElement element = new GuiImageElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiImageElement element)
    {
        element.texture = this.texture;
        element.color = this.color;
        element.textureWidth = this.textureWidth;
        element.textureHeight = this.textureHeight;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiImageElement image)
        {
            this.applyTo(image);
        }
    }

    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Texture", this.texture);
        tag.putInt("Color", this.color);
        tag.putInt("TextureWidth", this.textureWidth);
        tag.putInt("TextureHeight", this.textureHeight);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Texture"))
        {
            this.texture = tag.getString("Texture");
        }
        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("TextureWidth"))
        {
            this.textureWidth = tag.getInt("TextureWidth");
        }
        if (tag.contains("TextureHeight"))
        {
            this.textureHeight = tag.getInt("TextureHeight");
        }
    }
}
