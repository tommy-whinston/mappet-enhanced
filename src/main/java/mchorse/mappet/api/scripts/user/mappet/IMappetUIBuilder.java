package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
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
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.List;

/**
 * This is user interface builder interface. You can create GUIs with this thing.
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI();
 *
 *        // Build a UI using ui...
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 */
public interface IMappetUIBuilder
{
    /**
     * Get current UI component on to which it adds children components.
     *
     * <p>It's useful only after using {@link IMappetUIBuilder#layout()},
     * {@link IMappetUIBuilder#column(int)}, {@link IMappetUIBuilder#row(int)}, and
     * {@link IMappetUIBuilder#grid(int)} to being able to position layout element.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var column = ui.column(4, 10);
     *     var current = column.getCurrent();
     *
     *     current.rxy(0.5, 0.5).w(200).h(120).anchor(0.5);
     * }
     * }</pre>
     *
     * @return currently active UI component of this builder
     */
    public UIComponent getCurrent();

    /**
     * Enable default background (subtle gradient of two half transparent dark colors).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, world!");
     *
     *     label.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder background();

    /**
     * Disable an ability for players to manually close opened screens built with an API
     * by pressing escape.
     *
     * <p><b>BEWARE</b>: players will get stuck if you won't provide a way to close your
     * custom UI manually. ProTip: use {@link IScriptPlayer#closeUI()} to close player's
     * screen.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").notClosable().background();
     *        var close = ui.icon("close").id("exit");
     *
     *        ui.text("[oTo close this screen, gently click on the button in the top right corner...").rxy(0.5, 0.5).w(200).anchor(0.5);
     *
     *        close.rx(1, -25).y(5).wh(20, 20);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        if (uiContext.getLast() === "exit")
     *        {
     *            c.getSubject().closeUI();
     *        }
     *    }
     * }</pre>
     */
    public default IMappetUIBuilder notClosable()
    {
        return this.closable(false);
    }

    /**
     * Toggle closability of this UI screen.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background().closable(false);
     *     var label = ui.label("This screen cannot be closed with Escape");
     *
     *     label.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param closable Whether this UI screen can be closed or not (by default it is closable).
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder closable(boolean closable);

    /**
     * Toggle pausing of this UI screen.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background().paused(true);
     *     var label = ui.label("The game is paused while this screen is open");
     *
     *     label.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param paused Whether this UI screen is paused when opened.
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder paused(boolean paused);

    /**
     * Create and insert a UI component based on its ID into UI being built by this builder.
     *
     * <p>This method is future proof for in case other modders will be adding their own
     * components, and the only way to create 3rd party UI components is using this method by
     * providing the ID of 3rd party UI component.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var label = ui.create("label").label("Welcome, [l" + c.getSubject().getName() + "[r!");
     *
     *        label.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     *        label.color(0x00ee22).background(0x88000000).labelAnchor(0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param id ID of desired component to be created.
     */
    public UIComponent create(String id);

    /**
     * Create and insert a graphics UI component into UI being built by this builder.
     *
     * <p>Check {@link UIGraphicsComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var canvas = ui.graphics();
     *
     *     canvas.rxy(0.5, 0.5).wh(120, 60).anchor(0.5);
     *     canvas.rect(0, 0, 120, 60, 0x88000000);
     * }
     * }</pre>
     *
     * @return created graphics component
     */
    public UIGraphicsComponent graphics();

    /**
     * Create and insert a button UI component into UI being built by this builder.
     *
     * <p>Check {@link UIButtonComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var button = ui.button("Press me").id("press");
     *
     *     button.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param label text displayed on the button
     * @return created button component
     */
    public UIButtonComponent button(String label);

    /**
     * Create and insert an icon button UI component into UI being built by this builder.
     *
     * <p>Check {@link UIIconButtonComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var button = ui.icon("close").id("exit");
     *
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return created icon button component
     */
    public UIIconButtonComponent icon(String icon);

    /**
     * Create and insert a label UI component into UI being built by this builder.
     *
     * <p>Check {@link UILabelComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Settings").background(0x88000000);
     *
     *     label.rxy(0.5, 0.25).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param label text displayed by the label
     * @return created label component
     */
    public UILabelComponent label(String label);

    /**
     * Create and insert a text UI component into UI being built by this builder.
     *
     * <p>Check {@link UILabelComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var text = ui.text("This is a multi-line text component");
     *
     *     text.rxy(0.5, 0.5).wh(200, 40).anchor(0.5);
     * }
     * }</pre>
     *
     * @param text text displayed by the component
     * @return created text component
     */
    public UITextComponent text(String text);

    /**
     * Create and insert a textbox UI component into UI being built by this builder.
     *
     * <p>Check {@link UITextboxComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var textbox = ui.textbox().id("name");
     *
     *     textbox.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created textbox component
     */
    public default UITextboxComponent textbox()
    {
        return this.textbox("");
    }

    /**
     * Create and insert a textbox UI component into UI, with default value filled,
     * being built by this builder.
     *
     * <p>Check {@link UITextboxComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var textbox = ui.textbox("Steve").id("name");
     *
     *     textbox.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param text default text value of the textbox
     * @return created textbox component
     */
    public default UITextboxComponent textbox(String text)
    {
        return this.textbox(text, 32);
    }

    /**
     * Create and insert a textbox UI component into UI, with default value filled
     * and maximum length, being built by this builder.
     *
     * <p>Check {@link UITextboxComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var textbox = ui.textbox("Steve", 16).id("name");
     *
     *     textbox.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param text default text value of the textbox
     * @param maxLength maximum number of characters allowed in the textbox
     * @return created textbox component
     */
    public UITextboxComponent textbox(String text, int maxLength);

    /**
     * Create and insert a textarea UI component into UI being built by this builder.
     *
     * <p>Check {@link UITextareaComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var textarea = ui.textarea().id("notes");
     *
     *     textarea.rxy(0.5, 0.5).wh(200, 80).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created textarea component
     */
    public default UITextareaComponent textarea()
    {
        return this.textarea("");
    }

    /**
     * Create and insert a textarea UI component into UI, with default value filled,
     * being built by this builder.
     *
     * <p>Check {@link UITextareaComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var textarea = ui.textarea("Line one\nLine two").id("notes");
     *
     *     textarea.rxy(0.5, 0.5).wh(200, 80).anchor(0.5);
     * }
     * }</pre>
     *
     * @param text default text value of the textarea
     * @return created textarea component
     */
    public UITextareaComponent textarea(String text);

    /**
     * Create and insert a toggle UI component into UI being built by this builder.
     *
     * <p>Check {@link UIToggleComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var toggle = ui.toggle("Enabled").id("enabled");
     *
     *     toggle.rxy(0.5, 0.5).wh(100, 14).anchor(0.5);
     * }
     * }</pre>
     *
     * @param label text displayed next to the toggle
     * @return created toggle component
     */
    public default UIToggleComponent toggle(String label)
    {
        return this.toggle(label, false);
    }

    /**
     * Create and insert a toggle UI component into UI, with default toggled state,
     * being built by this builder.
     *
     * <p>Check {@link UIToggleComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var toggle = ui.toggle("Enabled", true).id("enabled");
     *
     *     toggle.rxy(0.5, 0.5).wh(100, 14).anchor(0.5);
     * }
     * }</pre>
     *
     * @param label text displayed next to the toggle
     * @param state default toggled state
     * @return created toggle component
     */
    public UIToggleComponent toggle(String label, boolean state);

    /**
     * Create and insert a trackpad UI component into UI being built by this builder.
     *
     * <p>Check {@link UITrackpadComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var trackpad = ui.trackpad().id("amount");
     *
     *     trackpad.rxy(0.5, 0.5).wh(100, 100).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created trackpad component
     */
    public default UITrackpadComponent trackpad()
    {
        return this.trackpad(0);
    }

    /**
     * Create and insert a trackpad UI component into UI, with default filled value,
     * being built by this builder.
     *
     * <p>Check {@link UITrackpadComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var trackpad = ui.trackpad(0.5).id("amount");
     *
     *     trackpad.rxy(0.5, 0.5).wh(100, 100).anchor(0.5);
     * }
     * }</pre>
     *
     * @param value default value of the trackpad
     * @return created trackpad component
     */
    public UITrackpadComponent trackpad(double value);

    /**
     * Create and insert a string list UI component into UI, with list of possible
     * values in the list, being built by this builder.
     *
     * <p>Check {@link UIStringListComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var list = ui.stringList(["Option A", "Option B", "Option C"]).id("choice");
     *
     *     list.rxy(0.5, 0.5).wh(120, 100).anchor(0.5);
     * }
     * }</pre>
     *
     * @param values list of strings displayed by the component
     * @return created string list component
     */
    public default UIStringListComponent stringList(List<String> values)
    {
        return this.stringList(values, -1);
    }

    /**
     * Create and insert a string list UI component into UI, with list of possible
     * values in the list and selected index by default, being built by this builder.
     *
     * <p>Check {@link UIStringListComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var list = ui.stringList(["Apple", "Orange", "Pineapple"], 1).id("fruit");
     *
     *     list.rxy(0.5, 0.5).wh(120, 100).anchor(0.5);
     * }
     * }</pre>
     *
     * @param values list of strings displayed by the component
     * @param selected zero-based index of the initially selected value
     * @return created string list component
     */
    public UIStringListComponent stringList(List<String> values, int selected);

    /**
     * Create and insert an item stack UI component into UI being built by this builder.
     *
     * <p>Check {@link UIStackComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created item stack component
     */
    public default UIStackComponent item()
    {
        return this.item((IScriptItemStack) null);
    }

    /**
     * Create and insert an item stack UI component into UI, with default item stack
     * picked, being built by this builder.
     *
     * <p>Check {@link UIStackComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var stack = ui.item(mappet.createItem("minecraft:diamond", 1)).id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     * }
     * }</pre>
     *
     * @param stack default item stack displayed in the component
     * @return created item stack component
     */
    public UIStackComponent item(IScriptItemStack stack);

    /**
     * Client-script overload accepting a client-side item stack wrapper. Creates
     * and inserts an item stack UI component initialized with the given local item
     * stack into the UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var stack = ui.item(c.getPlayer().getMainItem()).id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     * }
     * }</pre>
     *
     * @param stack default item stack displayed in the component
     * @return created item stack component
     */
    public UIStackComponent item(mchorse.mappet.api.scripts.client.user.IScriptItemStack stack);

    /**
     * Create and insert a progress bar UI component with value {@code 0} and the
     * default {@code 0..1} range into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var bar = ui.progressBar().id("progress");
     *
     *     bar.rxy(0.5, 0.5).wh(120, 12).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created progress bar component
     */
    public default UIProgressBarComponent progressBar()
    {
        return this.progressBar(0);
    }

    /**
     * Create and insert a progress bar UI component with the given initial value
     * and the default {@code 0..1} range into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var bar = ui.progressBar(0.75).id("progress");
     *
     *     bar.rxy(0.5, 0.5).wh(120, 12).anchor(0.5);
     * }
     * }</pre>
     *
     * @param value initial progress value
     * @return created progress bar component
     */
    public UIProgressBarComponent progressBar(double value);

    /**
     * Create and insert a progress bar UI component with the given initial value
     * and value range into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var bar = ui.progressBar(50, 0, 100).id("health");
     *
     *     bar.rxy(0.5, 0.5).wh(120, 12).anchor(0.5);
     * }
     * }</pre>
     *
     * @param value initial progress value
     * @param min minimum value of the progress bar range
     * @param max maximum value of the progress bar range
     * @return created progress bar component
     */
    public UIProgressBarComponent progressBar(double value, double min, double max);

    /**
     * Create and insert a slider UI component with the given range and initial
     * value into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var slider = ui.slider(0, 100, 50).id("volume");
     *
     *     slider.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param min minimum slider value
     * @param max maximum slider value
     * @param value initial slider value
     * @return created slider component
     */
    public UISliderComponent slider(double min, double max, double value);

    /**
     * Create and insert a keybind UI component with no key assigned ({@code 0})
     * into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var keybind = ui.keybind().id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created keybind component
     */
    public default UIKeybindComponent keybind()
    {
        return this.keybind(0);
    }

    /**
     * Create and insert a keybind UI component initialized with the given key code
     * into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var keybind = ui.keybind(30).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param keyCode initial LWJGL key code
     * @return created keybind component
     */
    public UIKeybindComponent keybind(int keyCode);

    /**
     * Create and insert an image UI component displaying the given texture into UI
     * being built by this builder. The texture size defaults to {@code 256x256}
     * pixels; use {@link #image(String, int, int)} for other texture sizes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var image = ui.image("minecraft:textures/gui/container/inventory.png");
     *
     *     image.rxy(0.5, 0.5).wh(176, 166).anchor(0.5);
     * }
     * }</pre>
     *
     * @param texture resource identifier of the texture
     * @return created image component
     */
    public UIImageComponent image(String texture);

    /**
     * Create and insert an image UI component for the given texture and native
     * texture size into UI being built by this builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var image = ui.image("minecraft:textures/gui/container/inventory.png", 176, 166);
     *
     *     image.rxy(0.5, 0.5).wh(176, 166).anchor(0.5);
     * }
     * }</pre>
     *
     * @param texture resource identifier of the texture
     * @param textureWidth texture width in pixels
     * @param textureHeight texture height in pixels
     * @return created image component
     */
    public UIImageComponent image(String texture, int textureWidth, int textureHeight);

    /**
     * Enable a solid custom background color for this UI screen.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background(0xcc101820);
     *     ui.label("Dark themed screen").rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color background ARGB color
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder background(int color);

    /**
     * Enable a vertical gradient custom background for this UI screen.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background(0xff203040, 0xff0a0a12);
     *     ui.label("Gradient screen").rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param topColor top ARGB color of the gradient
     * @param bottomColor bottom ARGB color of the gradient
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder background(int topColor, int bottomColor);

    /**
     * Set a full-screen background image texture for this UI screen. The native
     * texture size defaults to {@code 256x256} pixels.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler")
     *         .backgroundImage("minecraft:textures/gui/options_background.png");
     *     ui.label("Menu").rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param texture texture resource location
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder backgroundImage(String texture);

    /**
     * Set a full-screen background image texture and its native texture size.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler")
     *         .backgroundImage("minecraft:textures/gui/container/inventory.png", 176, 166);
     *     ui.label("Inventory").rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param texture texture resource location
     * @param textureWidth native texture width in pixels
     * @param textureHeight native texture height in pixels
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder backgroundImage(String texture, int textureWidth, int textureHeight);

    /**
     * Create and insert a color picker UI component with a white default color.
     *
     * <p>Check {@link UIColorComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color().id("color");
     *
     *     color.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created color component
     */
    public default UIColorComponent color()
    {
        return this.color(0xffffffff);
    }

    /**
     * Create and insert a color picker UI component with the given initial ARGB color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff4444).id("color");
     *
     *     color.alpha(true).showValue(true).rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color initial ARGB color
     * @return created color component
     */
    public UIColorComponent color(int color);

    /**
     * Create and insert a cycling selector UI component with the given values.
     *
     * <p>Check {@link UICycleComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.cycle("Easy", "Normal", "Hard").id("mode");
     *
     *     mode.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @return created cycle component
     */
    public UICycleComponent cycle(String... values);

    /**
     * Create and insert a cycling selector UI component with the given list of values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.cycle(["Easy", "Normal", "Hard"]).id("mode");
     *
     *     mode.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @return created cycle component
     */
    public UICycleComponent cycle(List<String> values);

    /**
     * Create and insert a cycling selector UI component with a preselected index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.cycle(["Easy", "Normal", "Hard"], 1).id("mode");
     *
     *     mode.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @param selected initially selected zero-based index
     * @return created cycle component
     */
    public UICycleComponent cycle(List<String> values, int selected);

    /**
     * Create and insert a collapsible section container with the given title and
     * return a child builder for adding its content.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced");
     *
     *     section.label("Advanced settings").h(16);
     *     section.button("Reset").h(20);
     *     section.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param title section title
     * @return builder for adding children to the section
     */
    public IMappetUIBuilder collapse(String title);

    /**
     * Create and insert a collapsible section container with the given initial state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced", true);
     *
     *     section.button("Reset").h(20);
     *     section.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param title section title
     * @param collapsed whether the section starts collapsed
     * @return builder for adding children to the section
     */
    public IMappetUIBuilder collapse(String title, boolean collapsed);

    /**
     * Create and insert a horizontal separator UI component.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 8);
     *
     *     column.label("First part").h(16);
     *     column.separator().h(4).marginTop(4).marginBottom(4);
     *     column.label("Second part").h(16);
     *     column.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created separator component
     */
    public default UISeparatorComponent separator()
    {
        return this.separator(0xffaaaaaa);
    }

    /**
     * Create and insert a separator UI component with the given color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator(0xffffcc00).thickness(2);
     *
     *     separator.rxy(0.5, 0.5).wh(160, 4).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color separator ARGB color
     * @return created separator component
     */
    public UISeparatorComponent separator(int color);

    /**
     * Create and insert a separator UI component with color and thickness.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var separator = ui.separator(0xff00ff88, 2);
     *
     *     separator.rxy(0.5, 0.5).wh(160, 4).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color separator ARGB color
     * @param thickness line thickness in pixels
     * @return created separator component
     */
    public UISeparatorComponent separator(int color, int thickness);

    /**
     * Create and insert a badge/tag UI component with the given text into UI
     * being built by this builder.
     *
     * <p>Check {@link UIBadgeComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var badge = ui.badge("NEW").background(0xccaa3333).padding(4);
     *
     *     badge.icon("gear").iconColor(0xffffff).rxy(0.5, 0.5).wh(90, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param label text displayed inside the badge
     * @return created badge component
     */
    public UIBadgeComponent badge(String label);

    /**
     * Create and insert a searchable string list UI component.
     *
     * <p>Check {@link UISearchListComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *     list.rxy(0.5, 0.5).wh(140, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values list values to display
     * @return created searchable list component
     */
    public UISearchListComponent searchList(List<String> values);

    /**
     * Create and insert a searchable string list UI component with a selected index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.searchList(["Apple", "Orange", "Pineapple"], 1).id("fruit");
     *
     *     list.searchLabel("Search fruits...").rxy(0.5, 0.5).wh(140, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values list values to display
     * @param selected initially selected index
     * @return created searchable list component
     */
    public UISearchListComponent searchList(List<String> values, int selected);

    /**
     * Create and insert a texture picker UI component.
     *
     * <p>Check {@link UITextureComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var texture = ui.texture().id("texture");
     *
     *     texture.rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created texture component
     */
    public default UITextureComponent texture()
    {
        return this.texture("");
    }

    /**
     * Create and insert a texture picker UI component initialized with a texture.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var texture = ui.texture("minecraft:textures/block/stone.png").id("texture");
     *
     *     texture.textureSize(16, 16).rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param texture initial texture resource location
     * @return created texture component
     */
    public UITextureComponent texture(String texture);

    /**
     * Create and insert a texture picker UI component with an initial texture and size.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var texture = ui.texture("minecraft:textures/block/stone.png", 16, 16).id("texture");
     *
     *     texture.rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param texture initial texture resource location
     * @param textureWidth native texture width in pixels
     * @param textureHeight native texture height in pixels
     * @return created texture component
     */
    public UITextureComponent texture(String texture, int textureWidth, int textureHeight);

    /**
     * Create and insert a range slider UI component spanning the given range.
     *
     * <p>Check {@link UIRangeComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100).id("range");
     *
     *     range.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min minimum possible value
     * @param max maximum possible value
     * @return created range component
     */
    public UIRangeComponent range(double min, double max);

    /**
     * Create and insert a range slider UI component with initial selected values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).id("range");
     *
     *     range.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min minimum possible value
     * @param max maximum possible value
     * @param valueMin initial lower selected value
     * @param valueMax initial upper selected value
     * @return created range component
     */
    public UIRangeComponent range(double min, double max, double valueMin, double valueMax);

    /**
     * Create and insert a dropdown UI component with the given values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown("Red", "Green", "Blue").id("color");
     *
     *     dropdown.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values dropdown values
     * @return created dropdown component
     */
    public UIDropdownComponent dropdown(String... values);

    /**
     * Create and insert a dropdown UI component from a list of values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Red", "Green", "Blue"]).id("color");
     *
     *     dropdown.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values dropdown values
     * @return created dropdown component
     */
    public UIDropdownComponent dropdown(List<String> values);

    /**
     * Create and insert a dropdown UI component with a preselected index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var dropdown = ui.dropdown(["Red", "Green", "Blue"], 1).id("color");
     *
     *     dropdown.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values dropdown values
     * @param selected initially selected index
     * @return created dropdown component
     */
    public UIDropdownComponent dropdown(List<String> values, int selected);

    /**
     * Create and insert a multi-select list UI component.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.multiList("Sword", "Shield", "Bow").id("items");
     *
     *     list.rxy(0.5, 0.5).wh(160, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @return created multi-select component
     */
    public UIMultiSelectComponent multiList(String... values);

    /**
     * Create and insert a multi-select list UI component from a list of values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.multiList(["Sword", "Shield", "Bow"]).id("items");
     *
     *     list.rxy(0.5, 0.5).wh(160, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @return created multi-select component
     */
    public UIMultiSelectComponent multiList(List<String> values);

    /**
     * Create and insert a multi-select list UI component with preselected values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.multiList(["Sword", "Shield", "Bow"], ["Shield"]).id("items");
     *
     *     list.rxy(0.5, 0.5).wh(160, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values selectable values
     * @param selected initially selected values
     * @return created multi-select component
     */
    public UIMultiSelectComponent multiList(List<String> values, List<String> selected);

    /**
     * Create and insert a tab container UI component with the given tab titles and
     * return a builder for adding pages.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     var general = tabs.layout();
     *     general.label("General settings").h(16);
     *     general.end();
     *     var advanced = tabs.layout();
     *     advanced.label("Advanced settings").h(16);
     *     advanced.end();
     *     tabs.getCurrent().rxy(0.5, 0.5).wh(240, 160).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param titles tab titles
     * @return builder for adding pages to the tabs
     */
    public IMappetUIBuilder tabs(String... titles);

    /**
     * Create and insert a tab container UI component with a list of tab titles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs(["General", "Advanced"]);
     *
     *     var general = tabs.layout();
     *     general.label("General settings").h(16);
     *     general.end();
     *     var advanced = tabs.layout();
     *     advanced.label("Advanced settings").h(16);
     *     advanced.end();
     *     tabs.getCurrent().rxy(0.5, 0.5).wh(240, 160).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param titles tab titles
     * @return builder for adding pages to the tabs
     */
    public IMappetUIBuilder tabs(List<String> titles);

    /**
     * Create and insert a bar chart UI component.
     *
     * <p>Check {@link UIBarChartComponent} for details and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart().id("chart");
     *
     *     chart.values([10, 25, 40, 15]).rxy(0.5, 0.5).wh(160, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created bar chart component
     */
    public default UIBarChartComponent barChart()
    {
        return this.barChart(new double[0]);
    }

    /**
     * Create and insert a bar chart UI component with the given values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart(10, 25, 40, 15).id("chart");
     *
     *     chart.rxy(0.5, 0.5).wh(160, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values bar values
     * @return created bar chart component
     */
    public UIBarChartComponent barChart(double... values);

    /**
     * Create and insert a bar chart UI component from a list of values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("chart");
     *
     *     chart.rxy(0.5, 0.5).wh(160, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values bar values
     * @return created bar chart component
     */
    public UIBarChartComponent barChart(List<Double> values);

    /**
     * Create and insert a scrollable table UI component.
     *
     * <p>Check {@link UITableComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var table = ui.table().id("players");
     *
     *     table.columns("Player", "Level", "Status");
     *     table.addRow("Steve", "30", "Online").addRow("Alex", "24", "Away");
     *     table.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created table component
     */
    public UITableComponent table();

    /**
     * Create and insert an information / stat card UI component.
     *
     * <p>Check {@link UIInfoCardComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var card = ui.infoCard().title("Balance").value("$1,250").subtitle("Updated just now");
     *
     *     card.icon("server").rxy(0.5, 0.5).wh(180, 70).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created info card component
     */
    public UIInfoCardComponent infoCard();

    /**
     * Create and insert an alert / callout UI component with default
     * {@code "info"} variant, icon and styling.
     *
     * <p>Check {@link UIAlertComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var alert = ui.alert().variant("warning").title("Careful!")
     *         .text("Your inventory will be cleared when you leave the zone.")
     *         .icon("help").radius(4).shadow(true);
     *
     *     alert.rxy(0.5, 0.5).wh(240, 56).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created alert component
     */
    public UIAlertComponent alert();

    /**
     * Create and insert an alert / callout UI component with the given title
     * and body text.
     *
     * <p>Check {@link UIAlertComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var alert = ui.alert("Saved", "All changes were stored successfully.")
     *         .variant("success").icon("saved").radius(4);
     *
     *     alert.rxy(0.5, 0.5).wh(220, 50).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param title alert title text
     * @param text alert body text
     * @return created alert component
     */
    public UIAlertComponent alert(String title, String text);

    /**
     * Create and insert a segmented control UI component with the given
     * segment labels.
     *
     * <p>Check {@link UISegmentedComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(0);
     *
     *     mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values segment labels in display order
     * @return created segmented control component
     */
    public UISegmentedComponent segmented(String... values);

    /**
     * Create and insert a segmented control UI component from a list of
     * segment labels.
     *
     * <p>Check {@link UISegmentedComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var mode = ui.segmented(["Low", "Medium", "High"]).id("quality").selected(1);
     *
     *     mode.rxy(0.5, 0.5).wh(200, 24).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values segment labels in display order
     * @return created segmented control component
     */
    public UISegmentedComponent segmented(List<String> values);

    /**
     * Create and insert a pagination UI component with a single page and
     * the first page selected.
     *
     * <p>Check {@link UIPaginationComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pager = ui.pagination().pages(5).current(0).id("pager");
     *
     *     pager.rxy(0.5, 0.5).wh(180, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created pagination component
     */
    public default UIPaginationComponent pagination()
    {
        return this.pagination(1, 0);
    }

    /**
     * Create and insert a pagination UI component with the given number of
     * pages and the first page selected.
     *
     * <p>Check {@link UIPaginationComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pager = ui.pagination(5).id("pager");
     *
     *     pager.rxy(0.5, 0.5).wh(180, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param pages total number of pages, at least 1
     * @return created pagination component
     */
    public UIPaginationComponent pagination(int pages);

    /**
     * Create and insert a pagination UI component with the given number of
     * pages and the selected zero-based page index.
     *
     * <p>Check {@link UIPaginationComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var pager = ui.pagination(5, 2).id("pager");
     *
     *     pager.rxy(0.5, 0.5).wh(180, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param pages total number of pages, at least 1
     * @param current zero-based index of the selected page
     * @return created pagination component
     */
    public UIPaginationComponent pagination(int pages, int current);

    /**
     * Create and insert an empty progress steps UI component.
     *
     * <p>Check {@link UIProgressStepsComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var steps = ui.progressSteps().steps("Cart", "Payment", "Done").id("checkout");
     *
     *     steps.rxy(0.5, 0.5).wh(240, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created progress steps component
     */
    public default UIProgressStepsComponent progressSteps()
    {
        return this.progressSteps(new String[0]);
    }

    /**
     * Create and insert a progress steps UI component with the given step labels.
     *
     * <p>Check {@link UIProgressStepsComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var steps = ui.progressSteps("Cart", "Payment", "Done").id("checkout").selected(1);
     *
     *     steps.rxy(0.5, 0.5).wh(240, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param steps step labels in order
     * @return created progress steps component
     */
    public UIProgressStepsComponent progressSteps(String... steps);

    /**
     * Create and insert a progress steps UI component from a list of step labels.
     *
     * <p>Check {@link UIProgressStepsComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var steps = ui.progressSteps(["Cart", "Payment", "Done"]).id("checkout");
     *
     *     steps.rxy(0.5, 0.5).wh(240, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param steps step labels in order
     * @return created progress steps component
     */
    public UIProgressStepsComponent progressSteps(List<String> steps);

    /**
     * Create and insert an empty item grid UI component.
     *
     * <p>Check {@link UIItemGridComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid().items("minecraft:diamond", "minecraft:emerald").id("shop");
     *
     *     grid.columns(2).rxy(0.5, 0.5).wh(80, 60).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created item grid component
     */
    public default UIItemGridComponent itemGrid()
    {
        return this.itemGrid(new String[0]);
    }

    /**
     * Create and insert an item grid UI component with the given item IDs.
     *
     * <p>Check {@link UIItemGridComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald")
     *         .itemCounts(16, 8, 32).id("shop").columns(3);
     *
     *     grid.rxy(0.5, 0.5).wh(104, 84).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param itemIds item IDs rendered in row-major order
     * @return created item grid component
     */
    public UIItemGridComponent itemGrid(String... itemIds);

    /**
     * Create and insert an item grid UI component from a list of item IDs.
     *
     * <p>Check {@link UIItemGridComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid(["minecraft:diamond", "minecraft:emerald"]).id("shop");
     *
     *     grid.rxy(0.5, 0.5).wh(80, 60).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param itemIds item IDs rendered in row-major order
     * @return created item grid component
     */
    public UIItemGridComponent itemGrid(List<String> itemIds);

    /**
     * Create and insert an empty radio group UI component.
     *
     * <p>Check {@link UIRadioGroupComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var group = ui.radioGroup().options("Low", "Medium", "High").id("quality");
     *
     *     group.rxy(0.5, 0.5).wh(140, 70).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created radio group component
     */
    public default UIRadioGroupComponent radioGroup()
    {
        return this.radioGroup(new String[0]);
    }

    /**
     * Create and insert a radio group UI component with the given options.
     *
     * <p>Check {@link UIRadioGroupComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var group = ui.radioGroup("Low", "Medium", "High").id("quality").selected(1);
     *
     *     group.horizontal(true).rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param options option labels in display order
     * @return created radio group component
     */
    public UIRadioGroupComponent radioGroup(String... options);

    /**
     * Create and insert a radio group UI component from a list of options.
     *
     * <p>Check {@link UIRadioGroupComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var group = ui.radioGroup(["Low", "Medium", "High"]).id("quality");
     *
     *     group.rxy(0.5, 0.5).wh(140, 70).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param options option labels in display order
     * @return created radio group component
     */
    public UIRadioGroupComponent radioGroup(List<String> options);

    /**
     * Create and insert a numeric stepper UI component with a zero value.
     *
     * <p>Check {@link UIStepperComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var amount = ui.stepper().id("amount").min(0).max(64).step(1).integer();
     *
     *     amount.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created stepper component
     */
    public default UIStepperComponent stepper()
    {
        return this.stepper(0);
    }

    /**
     * Create and insert a numeric stepper UI component with the given value.
     *
     * <p>Check {@link UIStepperComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var amount = ui.stepper(5).id("amount").min(0).max(64).step(1).integer();
     *
     *     amount.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param value initial value of the stepper
     * @return created stepper component
     */
    public UIStepperComponent stepper(double value);

    /**
     * Create and insert an empty line chart UI component.
     *
     * <p>Check {@link UILineChartComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart().values(10, 25, 40, 15).min(0).max(50).label("Stats");
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return created line chart component
     */
    public default UILineChartComponent lineChart()
    {
        return this.lineChart(new double[0]);
    }

    /**
     * Create and insert a line chart UI component with the given values.
     *
     * <p>Check {@link UILineChartComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart(10, 25, 40, 15).min(0).max(50).label("Stats");
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values chart values, one per point
     * @return created line chart component
     */
    public UILineChartComponent lineChart(double... values);

    /**
     * Create and insert a line chart UI component from a list of values.
     *
     * <p>Check {@link UILineChartComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart([10, 25, 40, 15]).min(0).max(50).label("Stats");
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values chart values, one per point
     * @return created line chart component
     */
    public UILineChartComponent lineChart(List<Double> values);

    /**
     * Changes the handler script/function of this UI builder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background().handler("ui.js", "onInput");
     *     var button = ui.button("OK").id("ok");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @param script script ID that handles user input from this UI
     * @param function function name within the handler script
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder handler(String script, String function);

    /**
     * Returns to the parent layout builder, or this builder at the root.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var column = ui.column(4, 10);
     *
     *     column.getCurrent().rxy(0.5, 0.5).w(200).h(120).anchor(0.5);
     *     column.label("Inside column");
     *     column.end();
     *     ui.button("Outside column").rxy(0.5, 0.75).wh(100, 20).anchor(0.5);
     * }
     * }</pre>
     *
     * @return parent layout builder, or this builder when already at the root
     */
    public IMappetUIBuilder end();

    /**
     * Removes a child component from the current container.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Temporary");
     *
     *     label.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
     *     ui.remove(label);
     * }
     * }</pre>
     *
     * @param component child component to remove
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder remove(UIComponent component);

    /**
     * Removes all child components from the current container.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *
     *     ui.label("First");
     *     ui.label("Second");
     *     ui.clear();
     *     c.send("Children left: " + ui.getChildren().size());
     * }
     * }</pre>
     *
     * @return this UI builder for chaining
     */
    public IMappetUIBuilder clear();

    /**
     * Child components of the current container.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *
     *     ui.label("First");
     *     ui.button("Second");
     *
     *     var children = ui.getChildren();
     *
     *     c.send("Child components: " + children.size());
     * }
     * }</pre>
     *
     * @return live list of child components of the current container
     */
    public List<UIComponent> getChildren();

    /**
     * Create and insert a morph UI component into UI being built by this builder.
     *
     * <p>Check {@link UIMorphComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *     var preview = ui.morph(morph);
     *
     *     preview.rxy(0.5, 0.5).wh(120, 120).anchor(0.5);
     * }
     * }</pre>
     *
     * @param morph morph displayed by the component
     * @return created morph component
     */
    public default UIMorphComponent morph(AbstractMorph morph)
    {
        return this.morph(morph, false);
    }

    /**
     * Create and insert a morph UI component into UI, with a flag whether the player
     * can pick or edit the morph, being built by this builder.
     *
     * <p>Check {@link UIMorphComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *     var preview = ui.morph(morph, true);
     *
     *     preview.rxy(0.5, 0.5).wh(120, 120).anchor(0.5);
     * }
     * }</pre>
     *
     * @param morph morph displayed by the component
     * @param editing whether the player can pick or edit the morph
     * @return created morph component
     */
    public UIMorphComponent morph(AbstractMorph morph, boolean editing);

    /**
     * Create and insert a click area UI component into UI being built by this builder.
     *
     * <p>Check {@link UIClickComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var area = ui.click().id("area");
     *
     *     area.rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     * }
     * }</pre>
     *
     * @return created click area component
     */
    public UIClickComponent click();

    /**
     * Create and insert a styled panel container into UI being built by this
     * builder.
     *
     * <p>Check {@link UIPanelComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var panel = ui.panel();
     *
     *     panel.getCurrent().background(0xcc15181d).padding(8)
     *         .borderColors(0x3a4150, 0x3a4150, 0x22252b)
     *         .rxy(0.5, 0.5).wh(220, 140).anchor(0.5);
     *     panel.label("Profile").xy(0, 0).wh(204, 12);
     *     panel.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return panel builder for adding children into the created panel component
     */
    public IMappetUIBuilder panel();

    /**
     * Create and insert a styled panel container with the given ARGB background
     * color into UI being built by this builder.
     *
     * <p>Check {@link UIPanelComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var panel = ui.panel(0xcc15181d);
     *
     *     panel.getCurrent().padding(8).rxy(0.5, 0.5).wh(220, 140).anchor(0.5);
     *     panel.label("Profile").xy(0, 0).wh(204, 12);
     *     panel.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param background panel background ARGB color
     * @return panel builder for adding children into the created panel component
     */
    public IMappetUIBuilder panel(int background);

    /**
     * Create and insert a layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var layout = ui.layout();
     *
     *     layout.getCurrent().rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     layout.label("Hello").xy(10, 10).wh(80, 20);
     * }
     * }</pre>
     *
     * @return layout builder for adding children into the created layout component
     */
    public IMappetUIBuilder layout();

    /**
     * Create and insert a column layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var column = ui.column(4);
     *
     *     column.getCurrent().rxy(0.5, 0.5).w(200).h(120).anchor(0.5);
     *     column.label("Name").h(8);
     *     column.textbox().id("name").h(20);
     * }
     * }</pre>
     *
     * @param margin vertical spacing between child components in pixels
     * @return layout builder for adding children into the created column
     */
    public default IMappetUIBuilder column(int margin)
    {
        return this.column(margin, 0);
    }

    /**
     * Create and insert a column layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var column = ui.column(4, 10);
     *
     *     column.getCurrent().rxy(0.5, 0.5).w(200).h(120).anchor(0.5);
     *     column.label("Name").h(8);
     *     column.textbox().id("name").h(20);
     * }
     * }</pre>
     *
     * @param margin vertical spacing between child components in pixels
     * @param padding inner padding around the column contents in pixels
     * @return layout builder for adding children into the created column
     */
    public IMappetUIBuilder column(int margin, int padding);

    /**
     * Create and insert a row layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var row = ui.row(5);
     *
     *     row.getCurrent().rxy(0.5, 0.5).wh(220, 24).anchor(0.5);
     *     row.button("OK").wh(100, 20);
     *     row.button("Cancel").wh(100, 20);
     * }
     * }</pre>
     *
     * @param margin horizontal spacing between child components in pixels
     * @return layout builder for adding children into the created row
     */
    public default IMappetUIBuilder row(int margin)
    {
        return this.row(margin, 0);
    }

    /**
     * Create and insert a row layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var row = ui.row(5, 10);
     *
     *     row.getCurrent().rxy(0.5, 0.5).wh(220, 24).anchor(0.5);
     *     row.button("OK").wh(100, 20);
     *     row.button("Cancel").wh(100, 20);
     * }
     * }</pre>
     *
     * @param margin horizontal spacing between child components in pixels
     * @param padding inner padding around the row contents in pixels
     * @return layout builder for adding children into the created row
     */
    public IMappetUIBuilder row(int margin, int padding);

    /**
     * Create and insert a grid layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var grid = ui.grid(4);
     *
     *     grid.getCurrent().width(80).items(2).rxy(0.5, 0.5).wh(180, 120).anchor(0.5);
     *     grid.button("Slot 1").h(20);
     *     grid.button("Slot 2").h(20);
     * }
     * }</pre>
     *
     * @param margin spacing between grid cells in pixels
     * @return layout builder for adding children into the created grid
     */
    public default IMappetUIBuilder grid(int margin)
    {
        return this.grid(margin, 0);
    }

    /**
     * Create and insert a grid layout UI component into UI being built by this builder.
     *
     * <p>Check {@link UILayoutComponent} for description and examples.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var grid = ui.grid(4, 8);
     *
     *     grid.getCurrent().width(80).items(2).rxy(0.5, 0.5).wh(180, 120).anchor(0.5);
     *     grid.button("Slot 1").h(20);
     *     grid.button("Slot 2").h(20);
     * }
     * }</pre>
     *
     * @param margin spacing between grid cells in pixels
     * @param padding inner padding around the grid contents in pixels
     * @return layout builder for adding children into the created grid
     */
    public IMappetUIBuilder grid(int margin, int padding);

    /**
     * Create and insert a status dot component into this UI.
     *
     * <p>A compact colored status indicator with a label and an optional pulse
     * animation. Check {@link UIStatusDotComponent} for all styling methods.</p>
     *
     * <pre>{@code
     * var status = ui.statusDot("Сервер онлайн", 0xff22c55e).pulse(true);
     * status.xy(10, 10).wh(140, 20);
     * }</pre>
     *
     * @return created status dot component
     */
    public UIStatusDotComponent statusDot();

    /**
     * Create and insert a status dot component with the given label.
     *
     * <pre>{@code ui.statusDot("Ожидание").dotColor(0xfff59e0b);}</pre>
     *
     * @param label status label
     * @return created status dot component
     */
    public UIStatusDotComponent statusDot(String label);

    /**
     * Create and insert a status dot component with the given label and dot
     * color.
     *
     * <pre>{@code ui.statusDot("Оффлайн", 0xff64748b).wh(120, 18);}</pre>
     *
     * @param label status label
     * @param color dot color in ARGB format
     * @return created status dot component
     */
    public UIStatusDotComponent statusDot(String label, int color);

    /**
     * Create and insert an animated loading spinner component into this UI.
     *
     * <pre>{@code
     * var spinner = ui.spinner().thickness(3).speed(420).label("Загрузка...");
     * spinner.rxy(0.5, 0.5).wh(48, 48).anchor(0.5);
     * }</pre>
     *
     * @return created spinner component
     */
    public UISpinnerComponent spinner();

    /**
     * Create and insert a modern toggle switch component into this UI.
     *
     * <pre>{@code
     * var sw = ui.switchControl("Автосохранение", true).id("autosave");
     * sw.wh(180, 20);
     * }</pre>
     *
     * @return created switch component
     */
    public UISwitchComponent switchControl();

    /**
     * Create and insert a modern toggle switch with the given state.
     *
     * <pre>{@code ui.switchControl(true).id("enabled").width(180);}</pre>
     *
     * @param state initial switch state
     * @return created switch component
     */
    public UISwitchComponent switchControl(boolean state);

    /**
     * Create and insert a modern toggle switch with the given label and state.
     *
     * <pre>{@code ui.switchControl("PvP", false).onColor(0xff22c55e);}</pre>
     *
     * @param label switch label
     * @param state initial switch state
     * @return created switch component
     */
    public UISwitchComponent switchControl(String label, boolean state);

    /**
     * Create and insert a five-star rating component into this UI.
     *
     * <pre>{@code
     * var rating = ui.starRating(3).id("rating").showValue(true);
     * rating.wh(120, 20);
     * }</pre>
     *
     * @return created star rating component
     */
    public UIStarRatingComponent starRating();

    /**
     * Create and insert a star rating component with the given value.
     *
     * <pre>{@code ui.starRating(4).max(5).id("rating");}</pre>
     *
     * @param value initial rating value
     * @return created star rating component
     */
    public UIStarRatingComponent starRating(int value);

    /**
     * Create and insert a star rating component with the given value and
     * maximum number of stars.
     *
     * <pre>{@code ui.starRating(2, 10).wh(180, 20);}</pre>
     *
     * @param value initial rating value
     * @param max maximum number of stars
     * @return created star rating component
     */
    public UIStarRatingComponent starRating(int value, int max);

    /**
     * Create and insert an empty color palette component into this UI.
     *
     * <pre>{@code
     * var palette = ui.palette().colors("#38bdf8", "#22c55e", "#f43f5e").id("color");
     * palette.wh(120, 44);
     * }</pre>
     *
     * @return created palette component
     */
    public UIPaletteComponent palette();

    /**
     * Create and insert a color palette with the given colors.
     *
     * <pre>{@code ui.palette("#38bdf8", "#22c55e", "#f43f5e").columns(3);}</pre>
     *
     * @param colors hex color strings
     * @return created palette component
     */
    public UIPaletteComponent palette(String... colors);

    /**
     * Create and insert a color palette with the given colors list.
     *
     * <pre>{@code ui.palette(["#38bdf8", "#22c55e"]).swatchSize(16);}</pre>
     *
     * @param colors list of hex color strings
     * @return created palette component
     */
    public UIPaletteComponent palette(List<String> colors);

    /**
     * Create and insert a rotary knob component into this UI.
     *
     * <pre>{@code
     * var knob = ui.knob(0, 100, 40).label("Громкость").showValue(true);
     * knob.wh(72, 72);
     * }</pre>
     *
     * @return created knob component
     */
    public UIKnobComponent knob();

    /**
     * Create and insert a rotary knob with the given range and initial value.
     *
     * <pre>{@code ui.knob(0, 1, 0.5).step(0.05).id("zoom");}</pre>
     *
     * @param min minimum value
     * @param max maximum value
     * @param value initial value
     * @return created knob component
     */
    public UIKnobComponent knob(double min, double max, double value);

    /**
     * Create and insert an empty circular progress ring into this UI.
     *
     * <pre>{@code
     * var ring = ui.circularProgress().value(65).max(100).showValue(true);
     * ring.wh(64, 64);
     * }</pre>
     *
     * @return created circular progress component
     */
    public UICircularProgressComponent circularProgress();

    /**
     * Create and insert a circular progress ring with the given value.
     *
     * <pre>{@code ui.circularProgress(50).max(100).wh(56, 56);}</pre>
     *
     * @param value initial value
     * @return created circular progress component
     */
    public UICircularProgressComponent circularProgress(double value);

    /**
     * Create and insert a circular progress ring with the given value and
     * maximum.
     *
     * <pre>{@code ui.circularProgress(3, 5).showLabel(true).label("3/5");}</pre>
     *
     * @param value initial value
     * @param max maximum value
     * @return created circular progress component
     */
    public UICircularProgressComponent circularProgress(double value, double max);

    /**
     * Create and insert an empty avatar component into this UI.
     *
     * <pre>{@code
     * var avatar = ui.avatar("Tommy_Whinston").status("online");
     * avatar.wh(36, 36);
     * }</pre>
     *
     * @return created avatar component
     */
    public UIAvatarComponent avatar();

    /**
     * Create and insert an avatar for the given player name.
     *
     * <pre>{@code ui.avatar("Steve").initials("ST").status("online");}</pre>
     *
     * @param name name used to derive initials
     * @return created avatar component
     */
    public UIAvatarComponent avatar(String name);

    /**
     * Create and insert an avatar with the given name and texture.
     *
     * <pre>{@code ui.avatar("Steve", "minecraft:textures/block/stone.png");}</pre>
     *
     * @param name name used to derive initials
     * @param texture texture identifier drawn as the avatar image
     * @return created avatar component
     */
    public UIAvatarComponent avatar(String name, String texture);

    /**
     * Create and insert an empty breadcrumb navigation component into this UI.
     *
     * <pre>{@code
     * var crumb = ui.breadcrumb().items("Главная", "Игроки", "Tommy").id("crumb");
     * crumb.wh(240, 22);
     * }</pre>
     *
     * @return created breadcrumb component
     */
    public UIBreadcrumbComponent breadcrumb();

    /**
     * Create and insert a breadcrumb component with the given items.
     *
     * <pre>{@code ui.breadcrumb("Главная", "Настройки", "Мир").id("crumb");}</pre>
     *
     * @param items breadcrumb item labels
     * @return created breadcrumb component
     */
    public UIBreadcrumbComponent breadcrumb(String... items);

    /**
     * Create and insert a breadcrumb component with the given items list.
     *
     * <pre>{@code ui.breadcrumb(["Главная", "Профиль"]).separator("›");}</pre>
     *
     * @param items list of breadcrumb item labels
     * @return created breadcrumb component
     */
    public UIBreadcrumbComponent breadcrumb(List<String> items);

    /**
     * Create and insert an empty code block component into this UI.
     *
     * <pre>{@code
     * var code = ui.codeBlock().title("console.log").lineNumbers(true).text("Hello!");
     * code.wh(240, 80);
     * }</pre>
     *
     * @return created code block component
     */
    public UICodeBlockComponent codeBlock();

    /**
     * Create and insert a code block component with the given text.
     *
     * <pre>{@code ui.codeBlock("function main(c) {\n    c.send('Hi');\n}").lineNumbers(true);}</pre>
     *
     * @param text code or console text
     * @return created code block component
     */
    public UICodeBlockComponent codeBlock(String text);

    /**
     * Create and insert an empty marquee component into this UI.
     *
     * <pre>{@code
     * var ticker = ui.marquee().text("Добро пожаловать на сервер!").speed(50);
     * ticker.wh(220, 20);
     * }</pre>
     *
     * @return created marquee component
     */
    public UIMarqueeComponent marquee();

    /**
     * Create and insert a marquee ticker component with the given text.
     *
     * <pre>{@code ui.marquee("Сервер работает стабильно").wh(220, 20);}</pre>
     *
     * @param text scrolling text
     * @return created marquee component
     */
    public UIMarqueeComponent marquee(String text);

    /**
     * Create and insert an empty timeline component into this UI.
     *
     * <pre>{@code
     * var line = ui.timeline().items("Вход\n06:00", "Команда\n06:01").activeIndex(1);
     * line.wh(220, 90);
     * }</pre>
     *
     * @return created timeline component
     */
    public UITimelineComponent timeline();

    /**
     * Create and insert a timeline component with the given items.
     *
     * <pre>{@code ui.timeline("Событие 1\nОписание", "Событие 2").wh(200, 80);}</pre>
     *
     * @param items timeline item labels, optionally containing a newline with a description
     * @return created timeline component
     */
    public UITimelineComponent timeline(String... items);

    /**
     * Create and insert a timeline component with the given items list.
     *
     * <pre>{@code ui.timeline(["Старт", "Финиш"]).markerColor(0xff22c55e);}</pre>
     *
     * @param items list of timeline item labels
     * @return created timeline component
     */
    public UITimelineComponent timeline(List<String> items);
}
