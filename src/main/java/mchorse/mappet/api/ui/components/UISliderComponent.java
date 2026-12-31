package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiSliderElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Horizontal slider UI component.
 *
 * <p>When an ID is assigned, the slider value is written to the UI context
 * data as a number and updates are sent according to {@link #updateDelay}.</p>
 */
public class UISliderComponent extends UIComponent
{
    public double min = 0;
    public double max = 1;
    public double value = 0;
    public double step = 0;
    public String label = "";
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;

    public UISliderComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    public UISliderComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    public UISliderComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    public UISliderComponent step(double step)
    {
        this.change("Step");

        this.step = Math.max(0, step);

        return this;
    }

    public UISliderComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    public UISliderComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiSliderElement element = new GuiSliderElement(mc);

        element.callback = (v) ->
        {
            this.value = v;

            if (!this.id.isEmpty())
            {
                context.data.putDouble(this.id, v);
                context.dirty(this.id, this.updateDelay);
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiSliderElement element)
    {
        element.min = this.min;
        element.max = this.max;
        element.step = this.step;
        element.label = this.label;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.setValueInternal(this.value);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiSliderElement slider)
        {
            this.applyTo(slider);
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

        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putDouble("Value", this.value);
        tag.putDouble("Step", this.step);
        tag.putString("Label", this.label);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Step"))
        {
            this.step = tag.getDouble("Step");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
    }
}
