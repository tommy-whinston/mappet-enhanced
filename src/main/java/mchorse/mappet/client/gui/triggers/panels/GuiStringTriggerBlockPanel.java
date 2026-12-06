package mchorse.mappet.client.gui.triggers.panels;

import mchorse.mappet.api.triggers.blocks.StringTriggerBlock;
import mchorse.mappet.api.utils.ContentType;
import mchorse.mappet.client.gui.triggers.GuiTriggerOverlayPanel;
import mchorse.mappet.client.gui.utils.GuiMappetUtils;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

public abstract class GuiStringTriggerBlockPanel <T extends StringTriggerBlock> extends GuiAbstractTriggerBlockPanel<T>
{
    public GuiButtonElement picker;

    public GuiStringTriggerBlockPanel(MinecraftClient mc, GuiTriggerOverlayPanel overlay, T block)
    {
        super(mc, overlay, block);

        this.picker = new GuiButtonElement(mc, this.getLabel(), (b) -> this.openOverlay());

        this.updatePickerLabel();
    }

    public void addPicker()
    {
        this.add(this.picker);
    }

    protected abstract IKey getLabel();

    protected abstract ContentType getType();

    protected void openOverlay()
    {
        GuiMappetUtils.openPicker(this.getType(), this.block.string, this::setString);
    }

    private void setString(String string)
    {
        this.block.string = string;
        this.updatePickerLabel();
        this.changed();
    }

    protected void updatePickerLabel()
    {
        String value = this.block.string;

        if (value != null && !value.isEmpty())
        {
            ContentType type = this.getType();

            if (type == ContentType.SCRIPTS || type == ContentType.CLIENT_SCRIPTS)
            {
                value += ".js";
            }
        }

        this.picker.label = value == null || value.isEmpty() ? this.getLabel() : IKey.str(value);
    }
}