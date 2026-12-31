package mchorse.mappet.api.ui.components;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.utils.factory.MapFactory;

/**
 * Helpers for creating and naming UI components, including built-in
 * components added by the client API even when the common factory was
 * registered before they existed.
 *
 * <p>Used internally by the UI builder and UI serialization. In scripts the
 * registry can be reached through {@code Java.type} to create a component by
 * its type ID or to look up the type name of an existing component.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var Registry = Java.type("mchorse.mappet.api.ui.components.UIComponentRegistry");
 *     var component = Registry.create("image");
 *
 *     if (component !== null)
 *     {
 *         component.id("icon").rxy(0.5, 0.5).wh(32, 32).anchor(0.5);
 *
 *         var image = component.texture("minecraft:textures/item/diamond.png").color(0x80ffffff);
 *         var tag = mappet.createCompound();
 *
 *         image.serializeNBT(tag.getNbtCompound());
 *         c.send("Component type: " + Registry.getType(image));
 *         c.send("Serialized: " + tag.stringify());
 *     }
 * }
 * }</pre>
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
        else if ("color".equals(id))
        {
            return new UIColorComponent();
        }
        else if ("cycle".equals(id))
        {
            return new UICycleComponent();
        }
        else if ("collapse".equals(id))
        {
            return new UICollapseComponent();
        }
        else if ("separator".equals(id))
        {
            return new UISeparatorComponent();
        }
        else if ("searchlist".equals(id))
        {
            return new UISearchListComponent();
        }
        else if ("colorpalette".equals(id))
        {
            return new UIColorPaletteComponent();
        }
        else if ("texture".equals(id))
        {
            return new UITextureComponent();
        }
        else if ("range".equals(id))
        {
            return new UIRangeComponent();
        }
        else if ("dropdown".equals(id))
        {
            return new UIDropdownComponent();
        }
        else if ("multilist".equals(id))
        {
            return new UIMultiSelectComponent();
        }
        else if ("tabs".equals(id))
        {
            return new UITabsComponent();
        }
        else if ("progressring".equals(id))
        {
            return new UIProgressRingComponent();
        }
        else if ("barchart".equals(id))
        {
            return new UIBarChartComponent();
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
        else if (component instanceof UIColorComponent)
        {
            return "color";
        }
        else if (component instanceof UICycleComponent)
        {
            return "cycle";
        }
        else if (component instanceof UICollapseComponent)
        {
            return "collapse";
        }
        else if (component instanceof UISeparatorComponent)
        {
            return "separator";
        }
        else if (component instanceof UISearchListComponent)
        {
            return "searchlist";
        }
        else if (component instanceof UIColorPaletteComponent)
        {
            return "colorpalette";
        }
        else if (component instanceof UITextureComponent)
        {
            return "texture";
        }
        else if (component instanceof UIRangeComponent)
        {
            return "range";
        }
        else if (component instanceof UIDropdownComponent)
        {
            return "dropdown";
        }
        else if (component instanceof UIMultiSelectComponent)
        {
            return "multilist";
        }
        else if (component instanceof UITabsComponent)
        {
            return "tabs";
        }
        else if (component instanceof UIProgressRingComponent)
        {
            return "progressring";
        }
        else if (component instanceof UIBarChartComponent)
        {
            return "barchart";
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
            factory.register("color", UIColorComponent.class, 0xffffff);
            factory.register("cycle", UICycleComponent.class, 0xffffff);
            factory.register("collapse", UICollapseComponent.class, 0xffffff);
            factory.register("separator", UISeparatorComponent.class, 0xffffff);
            factory.register("searchlist", UISearchListComponent.class, 0xffffff);
            factory.register("colorpalette", UIColorPaletteComponent.class, 0xffffff);
            factory.register("texture", UITextureComponent.class, 0xffffff);
            factory.register("range", UIRangeComponent.class, 0xffffff);
            factory.register("dropdown", UIDropdownComponent.class, 0xffffff);
            factory.register("multilist", UIMultiSelectComponent.class, 0xffffff);
            factory.register("tabs", UITabsComponent.class, 0xffffff);
            factory.register("progressring", UIProgressRingComponent.class, 0xffffff);
            factory.register("barchart", UIBarChartComponent.class, 0xffffff);
        }
    }
}
