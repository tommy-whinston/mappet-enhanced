package mchorse.mappet.api.scripts.code.mappet;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.ui.components.UIAvatarComponent;
import mchorse.mappet.api.ui.components.UIAlertComponent;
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
import mchorse.mappet.api.ui.components.UIKnobComponent;
import mchorse.mappet.api.ui.components.UIKeybindComponent;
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
import mchorse.mappet.api.ui.components.UISeparatorComponent;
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
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.List;

public class MappetUIBuilder implements IMappetUIBuilder
{
    private final UI ui;
    private UIComponent current;
    private final MappetUIBuilder parent;
    private String script;
    private String function;

    public MappetUIBuilder(UI ui, String script, String function)
    {
        this(ui, ui.root, null, script, function);
    }

    public MappetUIBuilder(UIComponent component)
    {
        this(null, component, null, null, null);
    }

    private MappetUIBuilder(UI ui, UIComponent current, MappetUIBuilder parent, String script, String function)
    {
        this.ui = ui;
        this.current = current;
        this.parent = parent;
        this.script = script;
        this.function = function;
    }

    private MappetUIBuilder child(UIComponent component)
    {
        return new MappetUIBuilder(this.ui, component, this, this.script, this.function);
    }

    @Override
    public UIComponent getCurrent()
    {
        return this.current;
    }

    public UI getUI()
    {
        return this.ui;
    }

    public String getScript()
    {
        return this.script;
    }

    public String getFunction()
    {
        return this.function;
    }

    @Override
    public IMappetUIBuilder background()
    {
        if (this.ui != null)
        {
            this.ui.background = true;
        }
        else if (this.parent != null)
        {
            this.parent.background();
        }

        return this;
    }

    @Override
    public IMappetUIBuilder background(int color)
    {
        if (this.ui != null)
        {
            this.ui.background = true;
            this.ui.backgroundTop = color;
            this.ui.backgroundBottom = color;
            this.ui.backgroundImage = "";
        }
        else if (this.parent != null)
        {
            this.parent.background(color);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder background(int topColor, int bottomColor)
    {
        if (this.ui != null)
        {
            this.ui.background = true;
            this.ui.backgroundTop = topColor;
            this.ui.backgroundBottom = bottomColor;
            this.ui.backgroundImage = "";
        }
        else if (this.parent != null)
        {
            this.parent.background(topColor, bottomColor);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder backgroundImage(String texture)
    {
        return this.backgroundImage(texture, 256, 256);
    }

    @Override
    public IMappetUIBuilder backgroundImage(String texture, int textureWidth, int textureHeight)
    {
        if (this.ui != null)
        {
            this.ui.background = true;
            this.ui.backgroundImage = texture == null ? "" : texture;
            this.ui.backgroundImageWidth = Math.max(1, textureWidth);
            this.ui.backgroundImageHeight = Math.max(1, textureHeight);
        }
        else if (this.parent != null)
        {
            this.parent.backgroundImage(texture, textureWidth, textureHeight);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder closable(boolean closable)
    {
        if (this.ui != null)
        {
            this.ui.closable = closable;
        }
        else if (this.parent != null)
        {
            this.parent.closable(closable);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder paused(boolean paused)
    {
        if (this.ui != null)
        {
            this.ui.paused = paused;
        }
        else if (this.parent != null)
        {
            this.parent.paused(paused);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder handler(String script, String function)
    {
        this.script = script;
        this.function = function;

        if (this.parent != null)
        {
            this.parent.handler(script, function);
        }

        return this;
    }

    @Override
    public IMappetUIBuilder end()
    {
        return this.parent == null ? this : this.parent;
    }

    @Override
    public IMappetUIBuilder remove(UIComponent component)
    {
        this.current.getChildComponents().remove(component);

        return this;
    }

    @Override
    public IMappetUIBuilder clear()
    {
        this.current.getChildComponents().clear();

        return this;
    }

    @Override
    public List<UIComponent> getChildren()
    {
        return this.current.getChildComponents();
    }

    @Override
    public UIComponent create(String id)
    {
        UIComponent component = mchorse.mappet.api.ui.components.UIComponentRegistry.create(id);

        if (component == null)
        {
            return null;
        }

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIGraphicsComponent graphics()
    {
        UIGraphicsComponent component = new UIGraphicsComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIButtonComponent button(String label)
    {
        UIButtonComponent component = new UIButtonComponent();

        this.current.getChildComponents().add(component);
        component.label(label);

        return component;
    }

    @Override
    public UIIconButtonComponent icon(String icon)
    {
        UIIconButtonComponent component = new UIIconButtonComponent();

        this.current.getChildComponents().add(component);
        component.icon(icon);

        return component;
    }

    @Override
    public UILabelComponent label(String label)
    {
        UILabelComponent component = new UILabelComponent();

        this.current.getChildComponents().add(component);
        component.label(label);

        return component;
    }

    @Override
    public UITextComponent text(String text)
    {
        UITextComponent component = new UITextComponent();

        this.current.getChildComponents().add(component);
        component.label(text);

        return component;
    }

    @Override
    public UITextboxComponent textbox(String text, int maxLength)
    {
        UITextboxComponent component = new UITextboxComponent();

        this.current.getChildComponents().add(component);
        component.maxLength(maxLength).label(text);

        return component;
    }

    @Override
    public UITextareaComponent textarea(String text)
    {
        UITextareaComponent component = new UITextareaComponent();

        this.current.getChildComponents().add(component);
        component.label(text);

        return component;
    }

    @Override
    public UIToggleComponent toggle(String label, boolean state)
    {
        UIToggleComponent component = new UIToggleComponent();

        this.current.getChildComponents().add(component);
        component.state(state).label(label);

        return component;
    }

    @Override
    public UITrackpadComponent trackpad(double value)
    {
        UITrackpadComponent component = new UITrackpadComponent();

        this.current.getChildComponents().add(component);
        component.value(value);

        return component;
    }

    @Override
    public UIStringListComponent stringList(List<String> values, int selected)
    {
        UIStringListComponent component = new UIStringListComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        if (selected >= 0)
        {
            component.selected(selected);
        }

        return component;
    }

    @Override
    public UIStackComponent item(IScriptItemStack stack)
    {
        UIStackComponent component = new UIStackComponent();

        this.current.getChildComponents().add(component);

        if (stack != null && !stack.isEmpty())
        {
            component.stack(stack.getMinecraftItemStack());
        }

        return component;
    }

    @Override
    public UIStackComponent item(mchorse.mappet.api.scripts.client.user.IScriptItemStack stack)
    {
        UIStackComponent component = new UIStackComponent();

        this.current.getChildComponents().add(component);

        if (stack != null && !stack.isEmpty())
        {
            component.stack(stack.getMinecraftItemStack());
        }

        return component;
    }

    @Override
    public UIProgressBarComponent progressBar(double value)
    {
        return this.progressBar(value, 0, 1);
    }

    @Override
    public UIProgressBarComponent progressBar(double value, double min, double max)
    {
        UIProgressBarComponent component = new UIProgressBarComponent();

        this.current.getChildComponents().add(component);
        component.value(value);

        if (min != 0 || max != 1)
        {
            component.min(min).max(max);
        }

        return component;
    }

    @Override
    public UISliderComponent slider(double min, double max, double value)
    {
        UISliderComponent component = new UISliderComponent();

        this.current.getChildComponents().add(component);
        component.min(min).max(max).value(value);

        return component;
    }

    @Override
    public UIKeybindComponent keybind(int keyCode)
    {
        UIKeybindComponent component = new UIKeybindComponent();

        this.current.getChildComponents().add(component);
        component.key(keyCode);

        return component;
    }

    @Override
    public UIImageComponent image(String texture)
    {
        return this.image(texture, 256, 256);
    }

    @Override
    public UIImageComponent image(String texture, int textureWidth, int textureHeight)
    {
        UIImageComponent component = new UIImageComponent();

        this.current.getChildComponents().add(component);
        component.texture(texture).textureSize(textureWidth, textureHeight);

        return component;
    }

    @Override
    public UIColorComponent color(int color)
    {
        UIColorComponent component = new UIColorComponent();

        this.current.getChildComponents().add(component);
        component.color(color);

        return component;
    }

    @Override
    public UICycleComponent cycle(String... values)
    {
        UICycleComponent component = new UICycleComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UICycleComponent cycle(List<String> values)
    {
        UICycleComponent component = new UICycleComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UICycleComponent cycle(List<String> values, int selected)
    {
        UICycleComponent component = this.cycle(values);

        component.selected(selected);

        return component;
    }

    @Override
    public IMappetUIBuilder collapse(String title)
    {
        return this.collapse(title, false);
    }

    @Override
    public IMappetUIBuilder collapse(String title, boolean collapsed)
    {
        UICollapseComponent component = new UICollapseComponent();

        this.current.getChildComponents().add(component);
        component.title(title).collapsed(collapsed);

        return this.child(component);
    }

    @Override
    public UISeparatorComponent separator(int color)
    {
        return this.separator(color, 1);
    }

    @Override
    public UISeparatorComponent separator(int color, int thickness)
    {
        UISeparatorComponent component = new UISeparatorComponent();

        this.current.getChildComponents().add(component);
        component.color(color).thickness(thickness);

        return component;
    }

    @Override
    public UIBadgeComponent badge(String label)
    {
        UIBadgeComponent component = new UIBadgeComponent();

        this.current.getChildComponents().add(component);
        component.label(label);

        return component;
    }

    @Override
    public UISearchListComponent searchList(List<String> values)
    {
        return this.searchList(values, -1);
    }

    @Override
    public UISearchListComponent searchList(List<String> values, int selected)
    {
        UISearchListComponent component = new UISearchListComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        if (selected >= 0)
        {
            component.selected(selected);
        }

        return component;
    }

    @Override
    public UITextureComponent texture(String texture)
    {
        return this.texture(texture, 256, 256);
    }

    @Override
    public UITextureComponent texture(String texture, int textureWidth, int textureHeight)
    {
        UITextureComponent component = new UITextureComponent();

        this.current.getChildComponents().add(component);
        component.texture(texture).textureSize(textureWidth, textureHeight);

        return component;
    }

    @Override
    public UIRangeComponent range(double min, double max)
    {
        return this.range(min, max, min, max);
    }

    @Override
    public UIRangeComponent range(double min, double max, double valueMin, double valueMax)
    {
        UIRangeComponent component = new UIRangeComponent();

        this.current.getChildComponents().add(component);
        component.min(min).max(max).values(valueMin, valueMax);

        return component;
    }

    @Override
    public UIDropdownComponent dropdown(String... values)
    {
        UIDropdownComponent component = new UIDropdownComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIDropdownComponent dropdown(List<String> values)
    {
        UIDropdownComponent component = new UIDropdownComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIDropdownComponent dropdown(List<String> values, int selected)
    {
        UIDropdownComponent component = this.dropdown(values);

        component.selected(selected);

        return component;
    }

    @Override
    public UIMultiSelectComponent multiList(String... values)
    {
        UIMultiSelectComponent component = new UIMultiSelectComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIMultiSelectComponent multiList(List<String> values)
    {
        UIMultiSelectComponent component = new UIMultiSelectComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIMultiSelectComponent multiList(List<String> values, List<String> selected)
    {
        UIMultiSelectComponent component = this.multiList(values);

        component.selected(selected);

        return component;
    }

    @Override
    public IMappetUIBuilder tabs(String... titles)
    {
        UITabsComponent component = new UITabsComponent();

        this.current.getChildComponents().add(component);
        component.tabs(titles);

        return this.child(component);
    }

    @Override
    public IMappetUIBuilder tabs(List<String> titles)
    {
        UITabsComponent component = new UITabsComponent();

        this.current.getChildComponents().add(component);
        component.tabs(titles);

        return this.child(component);
    }

    @Override
    public UIBarChartComponent barChart(double... values)
    {
        UIBarChartComponent component = new UIBarChartComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIBarChartComponent barChart(List<Double> values)
    {
        UIBarChartComponent component = new UIBarChartComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIMorphComponent morph(AbstractMorph morph, boolean editing)
    {
        UIMorphComponent component = new UIMorphComponent();

        this.current.getChildComponents().add(component);
        component.morph(morph);

        if (editing)
        {
            component.editing();
        }

        return component;
    }

    @Override
    public UIClickComponent click()
    {
        UIClickComponent component = new UIClickComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public IMappetUIBuilder panel()
    {
        UIPanelComponent component = new UIPanelComponent();

        this.current.getChildComponents().add(component);

        return this.child(component);
    }

    @Override
    public IMappetUIBuilder panel(int background)
    {
        UIPanelComponent component = new UIPanelComponent();

        this.current.getChildComponents().add(component);
        component.background(background);

        return this.child(component);
    }

    @Override
    public IMappetUIBuilder layout()
    {
        return this.child(this.layout(0, 0));
    }

    public UILayoutComponent layout(int margin, int padding)
    {
        UILayoutComponent layout = new UILayoutComponent();

        layout.margin = margin;
        layout.padding = padding;
        this.current.getChildComponents().add(layout);

        return layout;
    }

    @Override
    public IMappetUIBuilder column(int margin, int padding)
    {
        UILayoutComponent layout = this.layout(margin, padding);

        layout.layoutType = LayoutType.COLUMN;

        return this.child(layout);
    }

    @Override
    public IMappetUIBuilder row(int margin, int padding)
    {
        UILayoutComponent layout = this.layout(margin, padding);

        layout.layoutType = LayoutType.ROW;

        return this.child(layout);
    }

    @Override
    public IMappetUIBuilder grid(int margin, int padding)
    {
        UILayoutComponent layout = this.layout(margin, padding);

        layout.layoutType = LayoutType.GRID;

        return this.child(layout);
    }

    @Override
    public UITableComponent table()
    {
        UITableComponent component = new UITableComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIInfoCardComponent infoCard()
    {
        UIInfoCardComponent component = new UIInfoCardComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIAlertComponent alert()
    {
        UIAlertComponent component = new UIAlertComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIAlertComponent alert(String title, String text)
    {
        UIAlertComponent component = this.alert();

        component.title(title).text(text);

        return component;
    }

    @Override
    public UISegmentedComponent segmented(String... values)
    {
        UISegmentedComponent component = new UISegmentedComponent();

        this.current.getChildComponents().add(component);
        component.options(values);

        return component;
    }

    @Override
    public UISegmentedComponent segmented(List<String> values)
    {
        UISegmentedComponent component = new UISegmentedComponent();

        this.current.getChildComponents().add(component);
        component.options(values);

        return component;
    }

    @Override
    public UIPaginationComponent pagination()
    {
        return this.pagination(1, 0);
    }

    @Override
    public UIPaginationComponent pagination(int pages)
    {
        return this.pagination(pages, 0);
    }

    @Override
    public UIPaginationComponent pagination(int pages, int current)
    {
        UIPaginationComponent component = new UIPaginationComponent();

        this.current.getChildComponents().add(component);
        component.pages(pages).current(current);

        return component;
    }

    @Override
    public UIProgressStepsComponent progressSteps()
    {
        return this.progressSteps(new String[0]);
    }

    @Override
    public UIProgressStepsComponent progressSteps(String... steps)
    {
        UIProgressStepsComponent component = new UIProgressStepsComponent();

        this.current.getChildComponents().add(component);
        component.steps(steps);

        return component;
    }

    @Override
    public UIProgressStepsComponent progressSteps(List<String> steps)
    {
        UIProgressStepsComponent component = new UIProgressStepsComponent();

        this.current.getChildComponents().add(component);
        component.steps(steps);

        return component;
    }

    @Override
    public UIItemGridComponent itemGrid()
    {
        return this.itemGrid(new String[0]);
    }

    @Override
    public UIItemGridComponent itemGrid(String... itemIds)
    {
        UIItemGridComponent component = new UIItemGridComponent();

        this.current.getChildComponents().add(component);
        component.items(itemIds);

        return component;
    }

    @Override
    public UIItemGridComponent itemGrid(List<String> itemIds)
    {
        UIItemGridComponent component = new UIItemGridComponent();

        this.current.getChildComponents().add(component);
        component.items(itemIds);

        return component;
    }

    @Override
    public UIRadioGroupComponent radioGroup()
    {
        return this.radioGroup(new String[0]);
    }

    @Override
    public UIRadioGroupComponent radioGroup(String... options)
    {
        UIRadioGroupComponent component = new UIRadioGroupComponent();

        this.current.getChildComponents().add(component);
        component.options(options);

        return component;
    }

    @Override
    public UIRadioGroupComponent radioGroup(List<String> options)
    {
        UIRadioGroupComponent component = new UIRadioGroupComponent();

        this.current.getChildComponents().add(component);
        component.options(options);

        return component;
    }

    @Override
    public UIStepperComponent stepper()
    {
        return this.stepper(0);
    }

    @Override
    public UIStepperComponent stepper(double value)
    {
        UIStepperComponent component = new UIStepperComponent();

        this.current.getChildComponents().add(component);
        component.value(value);

        return component;
    }

    @Override
    public UILineChartComponent lineChart()
    {
        return this.lineChart(new double[0]);
    }

    @Override
    public UILineChartComponent lineChart(double... values)
    {
        UILineChartComponent component = new UILineChartComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UILineChartComponent lineChart(List<Double> values)
    {
        UILineChartComponent component = new UILineChartComponent();

        this.current.getChildComponents().add(component);
        component.values(values);

        return component;
    }

    @Override
    public UIStatusDotComponent statusDot()
    {
        UIStatusDotComponent component = new UIStatusDotComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIStatusDotComponent statusDot(String label)
    {
        UIStatusDotComponent component = this.statusDot();

        component.label(label);

        return component;
    }

    @Override
    public UIStatusDotComponent statusDot(String label, int color)
    {
        UIStatusDotComponent component = this.statusDot();

        component.label(label).dotColor(color);

        return component;
    }

    @Override
    public UISpinnerComponent spinner()
    {
        UISpinnerComponent component = new UISpinnerComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UISwitchComponent switchControl()
    {
        UISwitchComponent component = new UISwitchComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UISwitchComponent switchControl(boolean state)
    {
        UISwitchComponent component = this.switchControl();

        component.value(state);

        return component;
    }

    @Override
    public UISwitchComponent switchControl(String label, boolean state)
    {
        UISwitchComponent component = this.switchControl();

        component.label(label).value(state);

        return component;
    }

    @Override
    public UIStarRatingComponent starRating()
    {
        UIStarRatingComponent component = new UIStarRatingComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIStarRatingComponent starRating(int value)
    {
        UIStarRatingComponent component = this.starRating();

        component.value(value);

        return component;
    }

    @Override
    public UIStarRatingComponent starRating(int value, int max)
    {
        UIStarRatingComponent component = this.starRating();

        component.max(max).value(value);

        return component;
    }

    @Override
    public UIPaletteComponent palette()
    {
        UIPaletteComponent component = new UIPaletteComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIPaletteComponent palette(String... colors)
    {
        UIPaletteComponent component = this.palette();

        component.colors(colors);

        return component;
    }

    @Override
    public UIPaletteComponent palette(List<String> colors)
    {
        UIPaletteComponent component = this.palette();

        component.colors(colors);

        return component;
    }

    @Override
    public UIKnobComponent knob()
    {
        UIKnobComponent component = new UIKnobComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIKnobComponent knob(double min, double max, double value)
    {
        UIKnobComponent component = this.knob();

        component.min(min).max(max).value(value);

        return component;
    }

    @Override
    public UICircularProgressComponent circularProgress()
    {
        UICircularProgressComponent component = new UICircularProgressComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UICircularProgressComponent circularProgress(double value)
    {
        UICircularProgressComponent component = this.circularProgress();

        component.value(value);

        return component;
    }

    @Override
    public UICircularProgressComponent circularProgress(double value, double max)
    {
        UICircularProgressComponent component = this.circularProgress();

        component.max(max).value(value);

        return component;
    }

    @Override
    public UIAvatarComponent avatar()
    {
        UIAvatarComponent component = new UIAvatarComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIAvatarComponent avatar(String name)
    {
        UIAvatarComponent component = this.avatar();

        component.name(name);

        return component;
    }

    @Override
    public UIAvatarComponent avatar(String name, String texture)
    {
        UIAvatarComponent component = this.avatar();

        component.name(name).texture(texture);

        return component;
    }

    @Override
    public UIBreadcrumbComponent breadcrumb()
    {
        UIBreadcrumbComponent component = new UIBreadcrumbComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIBreadcrumbComponent breadcrumb(String... items)
    {
        UIBreadcrumbComponent component = this.breadcrumb();

        component.items(items);

        return component;
    }

    @Override
    public UIBreadcrumbComponent breadcrumb(List<String> items)
    {
        UIBreadcrumbComponent component = this.breadcrumb();

        component.items(items);

        return component;
    }

    @Override
    public UICodeBlockComponent codeBlock()
    {
        UICodeBlockComponent component = new UICodeBlockComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UICodeBlockComponent codeBlock(String text)
    {
        UICodeBlockComponent component = this.codeBlock();

        component.text(text);

        return component;
    }

    @Override
    public UIMarqueeComponent marquee()
    {
        UIMarqueeComponent component = new UIMarqueeComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UIMarqueeComponent marquee(String text)
    {
        UIMarqueeComponent component = this.marquee();

        component.text(text);

        return component;
    }

    @Override
    public UITimelineComponent timeline()
    {
        UITimelineComponent component = new UITimelineComponent();

        this.current.getChildComponents().add(component);

        return component;
    }

    @Override
    public UITimelineComponent timeline(String... items)
    {
        UITimelineComponent component = this.timeline();

        component.items(items);

        return component;
    }

    @Override
    public UITimelineComponent timeline(List<String> items)
    {
        UITimelineComponent component = this.timeline();

        component.items(items);

        return component;
    }
}