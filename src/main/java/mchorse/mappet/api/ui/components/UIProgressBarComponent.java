package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiProgressBarElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Progress bar UI component.
 *
 * <p>Displays a value between {@link #min} and {@link #max} (both default to
 * {@code 0..1}). When an ID is assigned, the current value is written to the
 * UI context data as a number.</p>
 */
public class UIProgressBarComponent extends UIComponent
{
    public double value;
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public String label = "";
    public boolean showLabel = true;

    public UIProgressBarComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    public UIProgressBarComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    public UIProgressBarComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    public UIProgressBarComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    public UIProgressBarComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    public UIProgressBarComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiProgressBarElement element = new GuiProgressBarElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiProgressBarElement element)
    {
        element.value = this.value;
        element.min = this.min;
        element.max = this.max;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.label = this.label;
        element.showLabel = this.showLabel;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiProgressBarElement bar)
        {
            this.applyTo(bar);
        }
    }

    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putDouble(this.id, this.value);
        }
    }

    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putDouble("Value", this.value);
        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
        tag.putString("Label", this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
    }
}
