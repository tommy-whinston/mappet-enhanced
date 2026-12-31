package mchorse.mappet.api.ui.components;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.utils.factory.MapFactory;

/**
 * Helpers for creating and naming UI components, including built-in
 * components added by the client API even when the common factory was
 * registered before they existed.
 */
public final class UIComponentRegistry
{
    private UIComponentRegistry()
    {}

    public static UIComponent create(String id)
    {
        if ("progressbar".equals(id))
        {
            return new UIProgressBarComponent();
        }
        else if ("slider".equals(id))
        {
            return new UISliderComponent();
        }
        else if ("keybind".equals(id))
        {
            return new UIKeybindComponent();
        }
        else if ("image".equals(id))
        {
            return new UIImageComponent();
        }

        try
        {
            return CommonProxy.getUiComponents().create(id);
        }
        catch (RuntimeException e)
        {
            return null;
        }
    }

    public static String getType(UIComponent component)
    {
        if (component instanceof UIProgressBarComponent)
        {
            return "progressbar";
        }
        else if (component instanceof UISliderComponent)
        {
            return "slider";
        }
        else if (component instanceof UIKeybindComponent)
        {
            return "keybind";
        }
        else if (component instanceof UIImageComponent)
        {
            return "image";
        }

        return CommonProxy.getUiComponents().getType(component);
    }

    @SuppressWarnings("unchecked")
    public static void registerDefaults()
    {
        if (CommonProxy.getUiComponents() instanceof MapFactory)
        {
            MapFactory<UIComponent> factory = (MapFactory<UIComponent>) CommonProxy.getUiComponents();

            factory.register("progressbar", UIProgressBarComponent.class, 0xffffff);
            factory.register("slider", UISliderComponent.class, 0xffffff);
            factory.register("keybind", UIKeybindComponent.class, 0xffffff);
            factory.register("image", UIImageComponent.class, 0xffffff);
        }
    }
}
