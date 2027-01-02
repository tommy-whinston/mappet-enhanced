package mchorse.mappet.client.gui.uibuilder;

import mchorse.mappet.api.ui.components.UIAlertComponent;
import mchorse.mappet.api.ui.components.UIAvatarComponent;
import mchorse.mappet.api.ui.components.UIBadgeComponent;
import mchorse.mappet.api.ui.components.UIBarChartComponent;
import mchorse.mappet.api.ui.components.UIBreadcrumbComponent;
import mchorse.mappet.api.ui.components.UIButtonComponent;
import mchorse.mappet.api.ui.components.UICircularProgressComponent;
import mchorse.mappet.api.ui.components.UIClickComponent;
import mchorse.mappet.api.ui.components.UICodeBlockComponent;
import mchorse.mappet.api.ui.components.UICollapseComponent;
import mchorse.mappet.api.ui.components.UIColorComponent;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UICycleComponent;
import mchorse.mappet.api.ui.components.UIDropdownComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UIIconButtonComponent;
import mchorse.mappet.api.ui.components.UIImageComponent;
import mchorse.mappet.api.ui.components.UIInfoCardComponent;
import mchorse.mappet.api.ui.components.UIItemGridComponent;
import mchorse.mappet.api.ui.components.UIKeybindComponent;
import mchorse.mappet.api.ui.components.UIKnobComponent;
import mchorse.mappet.api.ui.components.UILabelComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UILineChartComponent;
import mchorse.mappet.api.ui.components.UIMarqueeComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIMultiSelectComponent;
import mchorse.mappet.api.ui.components.UIPaginationComponent;
import mchorse.mappet.api.ui.components.UIPaletteComponent;
import mchorse.mappet.api.ui.components.UIPanelComponent;
import mchorse.mappet.api.ui.components.UIProgressBarComponent;
import mchorse.mappet.api.ui.components.UIProgressStepsComponent;
import mchorse.mappet.api.ui.components.UIRadioGroupComponent;
import mchorse.mappet.api.ui.components.UIRangeComponent;
import mchorse.mappet.api.ui.components.UISearchListComponent;
import mchorse.mappet.api.ui.components.UISegmentedComponent;
import mchorse.mappet.api.ui.components.UISliderComponent;
import mchorse.mappet.api.ui.components.UISpinnerComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UIStarRatingComponent;
import mchorse.mappet.api.ui.components.UIStatusDotComponent;
import mchorse.mappet.api.ui.components.UIStepperComponent;
import mchorse.mappet.api.ui.components.UIStringListComponent;
import mchorse.mappet.api.ui.components.UISwitchComponent;
import mchorse.mappet.api.ui.components.UITableComponent;
import mchorse.mappet.api.ui.components.UITabsComponent;
import mchorse.mappet.api.ui.components.UITextComponent;
import mchorse.mappet.api.ui.components.UITextareaComponent;
import mchorse.mappet.api.ui.components.UITextboxComponent;
import mchorse.mappet.api.ui.components.UITextureComponent;
import mchorse.mappet.api.ui.components.UITimelineComponent;
import mchorse.mappet.api.ui.components.UIToggleComponent;
import mchorse.mappet.api.ui.components.UITrackpadComponent;
import mchorse.mappet.api.ui.utils.LayoutType;
import mchorse.mappet.client.gui.utils.graphics.RectGraphic;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Sensible starting values for freshly added UI builder components, so every
 * component is immediately visible and usable in the live preview.
 */
public final class UIBuilderDefaults
{
    private UIBuilderDefaults()
    {}

    private static String t(String key)
    {
        return I18n.translate("mappet.gui.ui_builder.default." + key);
    }

    private static List<String> list(String... values)
    {
        return new ArrayList<String>(Arrays.asList(values));
    }

    public static void apply(UIComponent component)
    {
        String type = UIBuilderCatalog.typeId(component);

        if (type == null)
        {
            return;
        }

        switch (type)
        {
            case "button":
                ((UIButtonComponent) component).label = t("button");
                break;
            case "icon":
            {
                UIIconButtonComponent icon = (UIIconButtonComponent) component;
                icon.icon = "refresh";
                icon.iconColor = 0xffffffff;
                icon.iconSize = 16;
                break;
            }
            case "label":
            {
                UILabelComponent label = (UILabelComponent) component;
                label.label = t("label");
                label.color(0xffffffff);
                break;
            }
            case "text":
            {
                UITextComponent text = (UITextComponent) component;
                text.label = t("text");
                text.color(0xffffffff);
                break;
            }
            case "textbox":
            {
                UITextboxComponent textbox = (UITextboxComponent) component;
                textbox.placeholder = t("placeholder");
                break;
            }
            case "textarea":
            {
                UITextareaComponent textarea = (UITextareaComponent) component;
                textarea.placeholder = t("placeholder");
                break;
            }
            case "toggle":
            {
                UIToggleComponent toggle = (UIToggleComponent) component;
                toggle.label = t("toggle");
                break;
            }
            case "switch":
                ((UISwitchComponent) component).label = t("switch");
                break;
            case "trackpad":
            {
                UITrackpadComponent trackpad = (UITrackpadComponent) component;
                trackpad.value = 50D;
                trackpad.min = 0D;
                trackpad.max = 100D;
                break;
            }
            case "slider":
            {
                UISliderComponent slider = (UISliderComponent) component;
                slider.label = t("slider");
                slider.value = 0.5D;
                break;
            }
            case "range":
            {
                UIRangeComponent range = (UIRangeComponent) component;
                range.label = t("range");
                range.valueMin = 0.25D;
                range.valueMax = 0.75D;
                break;
            }
            case "stepper":
            {
                UIStepperComponent stepper = (UIStepperComponent) component;
                stepper.label = t("stepper");
                stepper.value = 50D;
                break;
            }
            case "knob":
            {
                UIKnobComponent knob = (UIKnobComponent) component;
                knob.label = t("knob");
                knob.value = 0.5D;
                knob.showValue = true;
                break;
            }
            case "starrating":
                ((UIStarRatingComponent) component).value = 3;
                break;
            case "palette":
            {
                UIPaletteComponent palette = (UIPaletteComponent) component;
                palette.colors = list("ef4444", "f59e0b", "22c55e", "3b82f6", "a855f7");
                palette.selected = 0;
                break;
            }
            case "color":
                ((UIColorComponent) component).color = 0xff38bdf8;
                break;
            case "keybind":
            {
                UIKeybindComponent keybind = (UIKeybindComponent) component;
                keybind.keyCode = Keyboard.KEY_J;
                break;
            }
            case "dropdown":
            {
                UIDropdownComponent dropdown = (UIDropdownComponent) component;
                dropdown.values = list(t("option") + " 1", t("option") + " 2", t("option") + " 3");
                dropdown.selected = 0;
                break;
            }
            case "cycle":
            {
                UICycleComponent cycle = (UICycleComponent) component;
                cycle.values = list(t("option") + " 1", t("option") + " 2", t("option") + " 3");
                cycle.selected = 0;
                break;
            }
            case "segmented":
            {
                UISegmentedComponent segmented = (UISegmentedComponent) component;
                segmented.options = list(t("option") + " 1", t("option") + " 2", t("option") + " 3");
                segmented.selected = 0;
                break;
            }
            case "radiogroup":
            {
                UIRadioGroupComponent radio = (UIRadioGroupComponent) component;
                radio.options = list(t("option") + " 1", t("option") + " 2", t("option") + " 3");
                radio.selected = 0;
                break;
            }
            case "multilist":
            {
                UIMultiSelectComponent multi = (UIMultiSelectComponent) component;
                multi.values = list(t("option") + " 1", t("option") + " 2", t("option") + " 3");
                multi.selected = list(multi.values.get(0));
                break;
            }
            case "strings":
            {
                UIStringListComponent strings = (UIStringListComponent) component;
                strings.values = list(t("item") + " 1", t("item") + " 2", t("item") + " 3");
                strings.selected = 0;
                break;
            }
            case "searchlist":
            {
                UISearchListComponent search = (UISearchListComponent) component;
                search.values = list(t("item") + " 1", t("item") + " 2", t("item") + " 3");
                search.selected = 0;
                search.searchLabel = t("search");
                break;
            }
            case "pagination":
            {
                UIPaginationComponent pagination = (UIPaginationComponent) component;
                pagination.pages = 5;
                pagination.current = 1;
                break;
            }
            case "progressbar":
            {
                UIProgressBarComponent bar = (UIProgressBarComponent) component;
                bar.value = 0.65D;
                bar.label = t("progress");
                break;
            }
            case "progresssteps":
            {
                UIProgressStepsComponent steps = (UIProgressStepsComponent) component;
                steps.steps = list(t("step") + " 1", t("step") + " 2", t("step") + " 3");
                steps.selected = 1;
                break;
            }
            case "circularprogress":
            {
                UICircularProgressComponent circular = (UICircularProgressComponent) component;
                circular.value = 65D;
                circular.label = "65%";
                break;
            }
            case "spinner":
                ((UISpinnerComponent) component).label = "";
                break;
            case "statusdot":
                ((UIStatusDotComponent) component).label = t("status");
                break;
            case "avatar":
                ((UIAvatarComponent) component).initials = "AB";
                break;
            case "codeblock":
            {
                UICodeBlockComponent code = (UICodeBlockComponent) component;
                code.title = t("example");
                code.text = t("code");
                break;
            }
            case "marquee":
                ((UIMarqueeComponent) component).text = t("marquee");
                break;
            case "timeline":
            {
                UITimelineComponent timeline = (UITimelineComponent) component;
                timeline.items = list(t("timeline_1"), t("timeline_2"), t("timeline_3"));
                break;
            }
            case "breadcrumb":
            {
                UIBreadcrumbComponent crumb = (UIBreadcrumbComponent) component;
                crumb.items = list(t("breadcrumb_home"), t("breadcrumb_section"), t("breadcrumb_page"));
                crumb.selected = -1;
                break;
            }
            case "tabs":
            {
                UITabsComponent tabs = (UITabsComponent) component;
                tabs.tabs = list(t("tab") + " 1", t("tab") + " 2", t("tab") + " 3");
                tabs.selected = 0;
                break;
            }
            case "collapse":
                ((UICollapseComponent) component).title = t("collapse");
                break;
            case "panel":
            {
                UIPanelComponent panel = (UIPanelComponent) component;
                panel.background = 0xCC0F172A;
                panel.borderColor = 0x66334155;
                panel.padding = 6;
                break;
            }
            case "layout":
            {
                UILayoutComponent layout = (UILayoutComponent) component;
                layout.layoutType = LayoutType.COLUMN;
                layout.padding = 4;
                layout.background = 0x66111822;
                layout.borderColor = 0x55334159;
                break;
            }
            case "table":
            {
                UITableComponent table = (UITableComponent) component;
                table.columns = list(t("column") + " 1", t("column") + " 2", t("column") + " 3");
                table.rows = new ArrayList<List<String>>();
                table.rows.add(list("A1", "B1", "C1"));
                table.rows.add(list("A2", "B2", "C2"));
                table.rows.add(list("A3", "B3", "C3"));
                break;
            }
            case "infocard":
            {
                UIInfoCardComponent card = (UIInfoCardComponent) component;
                card.title = t("card_title");
                card.subtitle = t("card_subtitle");
                card.value = "123";
                card.icon = "info";
                break;
            }
            case "itemgrid":
            {
                UIItemGridComponent grid = (UIItemGridComponent) component;
                grid.items = list("minecraft:diamond", "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:emerald", "minecraft:redstone");
                grid.counts = new ArrayList<Integer>(Arrays.asList(1, 16, 4, 1, 32));
                grid.selected = 0;
                break;
            }
            case "linechart":
            {
                UILineChartComponent chart = (UILineChartComponent) component;
                chart.values = new ArrayList<Double>(Arrays.asList(0.2D, 0.55D, 0.4D, 0.8D, 0.65D));
                chart.labels = list("A", "B", "C", "D", "E");
                break;
            }
            case "barchart":
            {
                UIBarChartComponent chart = (UIBarChartComponent) component;
                chart.values = new ArrayList<Double>(Arrays.asList(0.4D, 0.7D, 0.3D, 0.85D, 0.55D));
                break;
            }
            case "badge":
            {
                UIBadgeComponent badge = (UIBadgeComponent) component;
                badge.label = t("badge");
                badge.background = 0xFF3B82F6;
                break;
            }
            case "alert":
            {
                UIAlertComponent alert = (UIAlertComponent) component;
                alert.title = t("alert_title");
                alert.text = t("alert_text");
                alert.icon = "info";
                break;
            }
            case "image":
            {
                UIImageComponent image = (UIImageComponent) component;
                image.texture = "minecraft:textures/block/stone.png";
                image.textureWidth = 16;
                image.textureHeight = 16;
                break;
            }
            case "texture":
            {
                UITextureComponent texture = (UITextureComponent) component;
                texture.texture = "minecraft:textures/block/stone.png";
                texture.textureWidth = 16;
                texture.textureHeight = 16;
                break;
            }
            case "morph":
            {
                UIMorphComponent morph = (UIMorphComponent) component;
                morph.background = 0xCC0F172A;
                morph.borderColor = 0x66334155;
                break;
            }
            case "item":
            {
                UIStackComponent stack = (UIStackComponent) component;
                stack.stack = new ItemStack(Items.DIAMOND_SWORD);
                break;
            }
            case "clickarea":
            {
                UIClickComponent click = (UIClickComponent) component;
                click.background = 0x331E293B;
                click.hoverBackground = 0x55233446;
                click.borderColor = 0x55334159;
                break;
            }
            case "graphics":
            {
                UIGraphicsComponent graphics = (UIGraphicsComponent) component;
                RectGraphic rect = new RectGraphic();

                rect.primary = 0xCC38BDF8;
                rect.pixels.set(0, 0, 220, 130);
                rect.setOwner(graphics);
                graphics.graphics.add(rect);
                break;
            }
            default:
                break;
        }
    }
}
