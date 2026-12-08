package mchorse.mappet.client.gui.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.utils.UIContextItem;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class UIComponentClientBridge
{
    private UIComponentClientBridge() {}

    public static void applyContext(UIComponent component, GuiElement element, UIContext context)
    {
        if (component.context.isEmpty())
        {
            resetContext(component, element, context);
            return;
        }

        element.context(() -> createMenu(component, context));
    }

    public static void resetContext(UIComponent component, GuiElement element, UIContext context)
    {
        element.context(null);
    }

    public static void resetMorphContext(UIMorphComponent component, GuiElement element, UIContext context)
    {
        GuiMorphRenderer renderer = (GuiMorphRenderer) element;
        renderer.context(() ->
        {
            GuiSimpleContextMenu menu = createMenu(component, context);
            addMorphDebug(component, renderer, menu);
            return menu;
        });
    }

    private static GuiSimpleContextMenu createMenu(UIComponent component, UIContext context)
    {
        GuiSimpleContextMenu menu = new GuiSimpleContextMenu(MinecraftClient.getInstance());

        for (UIContextItem item : component.context)
        {
            Runnable runnable = () -> context.sendContext(item.action);
            Icon icon = IconRegistry.icons.get(item.icon);
            if (icon == null) icon = Icons.NONE;

            if (item.color > 0) menu.action(icon, IKey.str(item.label), runnable, item.color);
            else menu.action(icon, IKey.str(item.label), runnable);
        }

        return menu;
    }

    private static void addMorphDebug(UIMorphComponent component, GuiMorphRenderer renderer, GuiSimpleContextMenu menu)
    {
        if (Mappet.scriptUIDebug.get())
        {
            menu.action(Icons.SEARCH, IKey.lang("mappet.gui.context.copy_camera"), () -> UIMorphComponentRenderer.copyCameraProperties(component, renderer));
        }
    }
}
