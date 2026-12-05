package mchorse.mappet.api.ui.utils;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIParentComponent;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class UIRootComponent extends UIParentComponent
{
    @Override
    @Environment(EnvType.CLIENT)
    public Object create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiElement element = new GuiElement(mc);

        for (UIComponent component : this.getChildComponents())
        {
            GuiElement created = (GuiElement) component.create(mc, context);

            created.flex().relative(element);
            element.add(created);
        }

        return this.applyKeybinds(element, context);
    }
}
