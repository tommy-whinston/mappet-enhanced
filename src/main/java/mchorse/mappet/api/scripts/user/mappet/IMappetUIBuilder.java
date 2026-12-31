package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.ui.components.UIButtonComponent;
import mchorse.mappet.api.ui.components.UIClickComponent;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.ui.components.UIGraphicsComponent;
import mchorse.mappet.api.ui.components.UIIconButtonComponent;
import mchorse.mappet.api.ui.components.UIImageComponent;
import mchorse.mappet.api.ui.components.UIKeybindComponent;
import mchorse.mappet.api.ui.components.UILabelComponent;
import mchorse.mappet.api.ui.components.UILayoutComponent;
import mchorse.mappet.api.ui.components.UIMorphComponent;
import mchorse.mappet.api.ui.components.UIProgressBarComponent;
import mchorse.mappet.api.ui.components.UISliderComponent;
import mchorse.mappet.api.ui.components.UIStackComponent;
import mchorse.mappet.api.ui.components.UIStringListComponent;
import mchorse.mappet.api.ui.components.UITextComponent;
import mchorse.mappet.api.ui.components.UITextareaComponent;
import mchorse.mappet.api.ui.components.UITextboxComponent;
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
}
