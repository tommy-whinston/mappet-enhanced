package mchorse.mappet.api.ui.utils;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GuiClick extends GuiElement
{
    public UIComponent component;
    public UIContext context;

    public GuiClick(MinecraftClient mc, UIComponent component, UIContext context)
    {
        super(mc);

        this.component = component;
        this.context = context;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (this.area.isInside(context) && !this.component.id.isEmpty())
        {
            NbtList list = new NbtList();

            list.add(NbtFloat.of(context.mouseX - this.area.x));
            list.add(NbtFloat.of(context.mouseY - this.area.y));
            list.add(NbtFloat.of((context.mouseX - this.area.x) / (float) this.area.w));
            list.add(NbtFloat.of((context.mouseY - this.area.y) / (float) this.area.h));
            list.add(NbtFloat.of(context.mouseButton));

            this.context.data.put(this.component.id, list);
            this.context.dirty(this.component.id, this.component.updateDelay);

            return true;
        }

        return false;
    }
}