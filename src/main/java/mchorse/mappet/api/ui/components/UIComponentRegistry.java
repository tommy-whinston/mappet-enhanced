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
        else if ("panel".equals(id))
        {
            return new UIPanelComponent();
        }
        else if ("table".equals(id))
        {
            return new UITableComponent();
        }
        else if ("infocard".equals(id))
        {
            return new UIInfoCardComponent();
        }
        else if ("progresssteps".equals(id))
        {
            return new UIProgressStepsComponent();
        }
        else if ("itemgrid".equals(id))
        {
            return new UIItemGridComponent();
        }
        else if ("radiogroup".equals(id))
        {
            return new UIRadioGroupComponent();
        }
        else if ("stepper".equals(id))
        {
            return new UIStepperComponent();
        }
        else if ("linechart".equals(id))
        {
            return new UILineChartComponent();
        }
        else if ("badge".equals(id))
        {
            return new UIBadgeComponent();
        }
        else if ("barchart".equals(id))
        {
            return new UIBarChartComponent();
        }
        else if ("alert".equals(id))
        {
            return new UIAlertComponent();
        }
        else if ("segmented".equals(id))
        {
            return new UISegmentedComponent();
        }
        else if ("pagination".equals(id))
        {
            return new UIPaginationComponent();
        }
        else if ("switch".equals(id))
        {
            return new UISwitchComponent();
        }
        else if ("statusdot".equals(id))
        {
            return new UIStatusDotComponent();
        }
        else if ("spinner".equals(id))
        {
            return new UISpinnerComponent();
        }
        else if ("palette".equals(id))
        {
            return new UIPaletteComponent();
        }
        else if ("starrating".equals(id))
        {
            return new UIStarRatingComponent();
        }
        else if ("knob".equals(id))
        {
            return new UIKnobComponent();
        }
        else if ("circularprogress".equals(id))
        {
            return new UICircularProgressComponent();
        }
        else if ("avatar".equals(id))
        {
            return new UIAvatarComponent();
        }
        else if ("breadcrumb".equals(id))
        {
            return new UIBreadcrumbComponent();
        }
        else if ("codeblock".equals(id))
        {
            return new UICodeBlockComponent();
        }
        else if ("marquee".equals(id))
        {
            return new UIMarqueeComponent();
        }
        else if ("timeline".equals(id))
        {
            return new UITimelineComponent();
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
        else if (component instanceof UIPanelComponent)
        {
            return "panel";
        }
        else if (component instanceof UITableComponent)
        {
            return "table";
        }
        else if (component instanceof UIInfoCardComponent)
        {
            return "infocard";
        }
        else if (component instanceof UIProgressStepsComponent)
        {
            return "progresssteps";
        }
        else if (component instanceof UIItemGridComponent)
        {
            return "itemgrid";
        }
        else if (component instanceof UIRadioGroupComponent)
        {
            return "radiogroup";
        }
        else if (component instanceof UIStepperComponent)
        {
            return "stepper";
        }
        else if (component instanceof UILineChartComponent)
        {
            return "linechart";
        }
        else if (component instanceof UIBadgeComponent)
        {
            return "badge";
        }
        else if (component instanceof UIBarChartComponent)
        {
            return "barchart";
        }
        else if (component instanceof UIAlertComponent)
        {
            return "alert";
        }
        else if (component instanceof UISegmentedComponent)
        {
            return "segmented";
        }
        else if (component instanceof UIPaginationComponent)
        {
            return "pagination";
        }
        else if (component instanceof UISwitchComponent)
        {
            return "switch";
        }
        else if (component instanceof UIStatusDotComponent)
        {
            return "statusdot";
        }
        else if (component instanceof UISpinnerComponent)
        {
            return "spinner";
        }
        else if (component instanceof UIPaletteComponent)
        {
            return "palette";
        }
        else if (component instanceof UIStarRatingComponent)
        {
            return "starrating";
        }
        else if (component instanceof UIKnobComponent)
        {
            return "knob";
        }
        else if (component instanceof UICircularProgressComponent)
        {
            return "circularprogress";
        }
        else if (component instanceof UIAvatarComponent)
        {
            return "avatar";
        }
        else if (component instanceof UIBreadcrumbComponent)
        {
            return "breadcrumb";
        }
        else if (component instanceof UICodeBlockComponent)
        {
            return "codeblock";
        }
        else if (component instanceof UIMarqueeComponent)
        {
            return "marquee";
        }
        else if (component instanceof UITimelineComponent)
        {
            return "timeline";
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
            factory.register("texture", UITextureComponent.class, 0xffffff);
            factory.register("range", UIRangeComponent.class, 0xffffff);
            factory.register("dropdown", UIDropdownComponent.class, 0xffffff);
            factory.register("multilist", UIMultiSelectComponent.class, 0xffffff);
            factory.register("tabs", UITabsComponent.class, 0xffffff);
            factory.register("panel", UIPanelComponent.class, 0xffffff);
            factory.register("table", UITableComponent.class, 0xffffff);
            factory.register("infocard", UIInfoCardComponent.class, 0xffffff);
            factory.register("progresssteps", UIProgressStepsComponent.class, 0xffffff);
            factory.register("itemgrid", UIItemGridComponent.class, 0xffffff);
            factory.register("radiogroup", UIRadioGroupComponent.class, 0xffffff);
            factory.register("stepper", UIStepperComponent.class, 0xffffff);
            factory.register("linechart", UILineChartComponent.class, 0xffffff);
            factory.register("badge", UIBadgeComponent.class, 0xffffff);
            factory.register("barchart", UIBarChartComponent.class, 0xffffff);
            factory.register("alert", UIAlertComponent.class, 0xffffff);
            factory.register("segmented", UISegmentedComponent.class, 0xffffff);
            factory.register("pagination", UIPaginationComponent.class, 0xffffff);
            factory.register("switch", UISwitchComponent.class, 0xffffff);
            factory.register("statusdot", UIStatusDotComponent.class, 0xffffff);
            factory.register("spinner", UISpinnerComponent.class, 0xffffff);
            factory.register("palette", UIPaletteComponent.class, 0xffffff);
            factory.register("starrating", UIStarRatingComponent.class, 0xffffff);
            factory.register("knob", UIKnobComponent.class, 0xffffff);
            factory.register("circularprogress", UICircularProgressComponent.class, 0xffffff);
            factory.register("avatar", UIAvatarComponent.class, 0xffffff);
            factory.register("breadcrumb", UIBreadcrumbComponent.class, 0xffffff);
            factory.register("codeblock", UICodeBlockComponent.class, 0xffffff);
            factory.register("marquee", UIMarqueeComponent.class, 0xffffff);
            factory.register("timeline", UITimelineComponent.class, 0xffffff);
        }
    }
}
