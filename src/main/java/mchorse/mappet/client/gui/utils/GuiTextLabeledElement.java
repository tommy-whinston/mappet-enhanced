package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;

import java.util.function.Consumer;

public class GuiTextLabeledElement extends GuiTextElement
{
    public IKey label = IKey.EMPTY;

    public GuiTextLabeledElement(MinecraftClient mc, Consumer<String> callback)
    {
        super(mc, callback);
    }

    public GuiTextLabeledElement label(IKey label)
    {
        this.label = label;
        return this;
    }

    @Override
    public void draw(GuiContext context)
    {
        super.draw(context);
        if (!this.field.isFocused() && this.field.getText().isEmpty())
        {
            mchorse.mclib.client.gui.framework.elements.utils.GuiDraw.drawStringWithShadow(this.font, this.label.get(), this.area.x + 5, this.area.y + 6, 8947848);
        }
    }
}
