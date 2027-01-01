package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.api.ui.utils.UIContextItem;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import mchorse.mappet.api.ui.utils.UIKeybind;
import mchorse.mappet.api.ui.utils.UIUnit;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Keybind;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import mchorse.mclib.utils.TextUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Base UI component.
 *
 * <p>Every UI component in UI API is based off this base component, and therefore
 * they have all of the methods available for changing ID, margins, frame (x, y,
 * width, and height), tooltip, visibility, enabled, keybinds and update delay.</p>
 *
 * <p>Components are created through an {@code IMappetUIBuilder} obtained with
 * {@code mappet.createUI(...)} and then attached to a screen with
 * {@code openUI(ui)}. Most setters return the component for chaining.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var button = ui.button("Show details").id("details").tooltip("Click to show details");
 *
 *     button.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     button.margin(4).visible(true).enabled(true).callback(function (event, component, uiContext, id)
 *     {
 *         event.send("Clicked: " + id);
 *     });
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var button = ui.button("Show details").id("details").tooltip("Click to show details");
 *
 *     button.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     button.margin(4).visible(true).enabled(true).callback(function (event, component, uiContext, id)
 *     {
 *         event.send("Clicked: " + id);
 *     });
 *     c.getClient().openUI(ui);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public abstract class UIComponent implements INBTSerializable<NbtCompound>
{
    public static final int DELAY = 200;

    public String id = "";
    public String tooltip = "";
    public boolean visible = true;
    public boolean enabled = true;

    private ScriptObjectMirror callback;
    private final Map<String, ScriptObjectMirror> contextCallbacks = new HashMap<String, ScriptObjectMirror>();

    public int tooltipDirection;
    public int marginTop;
    public int marginBottom;
    public int marginLeft;
    public int marginRight;

    public UIUnit x = new UIUnit();
    public UIUnit y = new UIUnit();
    public UIUnit w = new UIUnit();
    public UIUnit h = new UIUnit();

    public int updateDelay = this.getDefaultUpdateDelay();
    public List<UIKeybind> keybinds = new ArrayList<UIKeybind>();
    public List<UIContextItem> context = new ArrayList<UIContextItem>();

    protected Set<String> changedProperties = new HashSet<String>();

    /**
     * Set the ID of the component.
     *
     * <p>Without ID, the data that can be inputted by players won't be sent
     * into the script handler, so it is <b>required</b> to set component's
     * ID if you want to receive the data from the component.</p>
     *
     * <p><b>BEWARE</b>: multiple components must not share same ID, if they will
     * it will certainly cause bugs in the data that you'll be receiving from the
     * client and the way you retrieve components using {@link IMappetUIContext#get(String)}.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox().id("player_name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox().id("player_name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id unique component ID
     * @return this component
     */
    public UIComponent id(String id)
    {
        this.id = id;

        return this;
    }

    /**
     * Set a tooltip that will be displayed at the bottom of component's frame.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hover me").tooltip("This is a tooltip");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hover me").tooltip("This is a tooltip");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tooltip tooltip text to display
     * @return this component
     */
    public UIComponent tooltip(String tooltip)
    {
        return this.tooltip(tooltip, 0);
    }

    /**
     * Set a tooltip that will be displayed at specified side of component's frame.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("component").tooltip("Enter your full name", 1);
     * }</pre>
     *
     * @param direction <code>0</code> is bottom.
     * <code>1</code> is top.
     * <code>2</code> is right.
     * <code>3</code> is left.
     */
    public UIComponent tooltip(String tooltip, int direction)
    {
        this.change("Tooltip");

        this.tooltip = tooltip;
        this.tooltipDirection = direction;

        return this;
    }

    /**
     * Set component's visibility. Hiding components also disables any user input,
     * i.e. despite button being invisible, it can't be clicked.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").visible(false);
     * }</pre>
     */
    public UIComponent visible(boolean visible)
    {
        if (this.visible != visible)
        {
            this.change("Visible");
            this.visible = visible;
        }

        return this;
    }

    /**
     * Toggle component's user input. When the component is disabled, it can't
     * receive any user input: no inputting text into or focusing textbox and
     * textareas, no clicking on click area, icon button, or button, etc.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").enabled(false);
     * }</pre>
     */
    public UIComponent enabled(boolean enabled)
    {
        if (this.enabled != enabled)
        {
            this.change("Enabled");
            this.enabled = enabled;
        }

        return this;
    }

    /**
     * Set margin to all sides.
     *
     * <p><b>IMPORTANT</b>: margins affect positioning only within layout component.
     * They do absolutely nothing outside of column, row and grid layout components.</p>
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").margin(10);
     * }</pre>
     */
    public UIComponent margin(int margin)
    {
        this.change("Margin");

        this.marginTop = margin;
        this.marginBottom = margin;
        this.marginLeft = margin;
        this.marginRight = margin;

        return this;
    }

    /**
     * Set top margin. See {@link #margin(int)} method for more information about
     * restrictions.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.column(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginTop(10);
     *     ui.button("Second");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.column(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginTop(10);
     *     ui.button("Second");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param margin top margin in pixels
     * @return this component
     */
    public UIComponent marginTop(int margin)
    {
        this.change("Margin");

        this.marginTop = margin;

        return this;
    }

    /**
     * Set bottom margin. See {@link #margin(int)} method for more information
     * about restrictions.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.column(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginBottom(10);
     *     ui.button("Second");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.column(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginBottom(10);
     *     ui.button("Second");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param margin bottom margin in pixels
     * @return this component
     */
    public UIComponent marginBottom(int margin)
    {
        this.change("Margin");

        this.marginBottom = margin;

        return this;
    }

    /**
     * Set left margin. See {@link #margin(int)} method for more information about
     * restrictions.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.row(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginLeft(12);
     *     ui.button("Second");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.row(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginLeft(12);
     *     ui.button("Second");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param margin left margin in pixels
     * @return this component
     */
    public UIComponent marginLeft(int margin)
    {
        this.change("Margin");

        this.marginLeft = margin;

        return this;
    }

    /**
     * Set right margin. See {@link #margin(int)} method for more information about
     * restrictions.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.row(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginRight(12);
     *     ui.button("Second");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     ui.row(0, 10);
     *     var button = ui.button("First");
     *
     *     button.marginRight(12);
     *     ui.button("Second");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param margin right margin in pixels
     * @return this component
     */
    public UIComponent marginRight(int margin)
    {
        this.change("Margin");

        this.marginRight = margin;

        return this;
    }

    /**
     * Add a keybind with no modifiers. See {@link #keybind(int, String, String, boolean, boolean)} for proper example.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Action").id("action");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(32, "activate", "Activate action");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Action").id("action");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(32, "activate", "Activate action");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param keyCode LWJGL key code
     * @param action action ID passed to {@link IMappetUIContext#getHotkey()}
     * @param label keybind label
     * @return this component
     */
    public UIComponent keybind(int keyCode, String action, String label)
    {
        return this.keybind(keyCode, action, label, false, false, false);
    }

    /**
     * Add a keybind with optional Control modifier.
     * See {@link #keybind(int, String, String, boolean, boolean)} for proper example.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Copy").id("copy");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(67, "copy", "Copy", true);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Copy").id("copy");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(67, "copy", "Copy", true);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param keyCode LWJGL key code
     * @param action action ID passed to {@link IMappetUIContext#getHotkey()}
     * @param label keybind label
     * @param ctrl whether Control must be held
     * @return this component
     */
    public UIComponent keybind(int keyCode, String action, String label, boolean ctrl)
    {
        return this.keybind(keyCode, action, label, ctrl, false, false);
    }

    /**
     * Add a keybind with optional Control and/or Shift modifier(s).
     * See {@link #keybind(int, String, String, boolean, boolean)} for proper example.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Redo").id("redo");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(90, "redo", "Redo", true, true);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Redo").id("redo");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     button.keybind(90, "redo", "Redo", true, true);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param keyCode LWJGL key code
     * @param action action ID passed to {@link IMappetUIContext#getHotkey()}
     * @param label keybind label
     * @param ctrl whether Control must be held
     * @param shift whether Shift must be held
     * @return this component
     */
    public UIComponent keybind(int keyCode, String action, String label, boolean ctrl, boolean shift)
    {
        return this.keybind(keyCode, action, label, ctrl, shift, false);
    }

    /**
     * Add a keybind optionally with Control, Shift, and Alt key modifiers (i.e. while holding).
     *
     * <pre>{@code
     *    // For more reference, check this page to find the list of all key codes:
     *    // https://minecraft.fandom.com/wiki/Key_codes/Keyboard1
     *    //
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var button = ui.icon("upload").id("icon");
     *
     *        // 203 = Arrow left
     *        ui.getCurrent().keybind(203, "left", "Change icon to left");
     *        // 205 = Arrow right
     *        ui.getCurrent().keybind(205, "right", "Change icon to right");
     *        button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *        var key = uiContext.getHotkey();
     *
     *        if (key === "left")
     *        {
     *            uiContext.get("icon").icon("leftload");
     *        }
     *        else if (key === "right")
     *        {
     *            uiContext.get("icon").icon("rightload");
     *        }
     *    }
     * }</pre>
     */
    public UIComponent keybind(int keyCode, String action, String label, boolean ctrl, boolean shift, boolean alt)
    {
        this.change("Keybinds");

        this.keybinds.add(new UIKeybind(keyCode, action, label, UIKeybind.createModifier(shift, ctrl, alt)));

        return this;
    }

    /**
     * Add a context menu item.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right click me").id("label").tooltip("Right click me...");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5).labelAnchor(0.5);
     *     label.context("bubble", "say_hi", "Say hi");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right click me").id("label").tooltip("Right click me...");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5).labelAnchor(0.5);
     *     label.context("bubble", "say_hi", "Say hi");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param icon Icon ID (see {@link UIIconButtonComponent}).
     * @param action Action ID that will be used for handling with {@link IMappetUIContext#getContext()}.
     * @param label Label that will be displayed in the context menu item.
     * @return this component
     */
    public UIComponent context(String icon, String action, String label)
    {
        return this.context(icon, action, label, 0);
    }

    /**
     * Add a context menu item.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var label = ui.label("Hello!").id("label").tooltip("Right click me...");
     *
     *        label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5).labelAnchor(0.5);
     *        label.context("bubble", "a", "How are you?");
     *        label.context("remove", "b", "...", 0xff0033);
     *
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *        var data = uiContext.getData();
     *
     *        if (uiContext.getLast() === "textbox")
     *        {
     *            c.getSubject().send("Your name is: " + data.getString("textbox"));
     *        }
     *
     *        var item = uiContext.getContext();
     *
     *        if (item === "a")
     *        {
     *            uiContext.get("label").label("I'm fine, and you?");
     *        }
     *        else if (item === "b")
     *        {
     *            uiContext.get("label").label("");
     *        }
     *    }
     * }</pre>
     *
     * @param icon Icon ID (see {@link UIIconButtonComponent}).
     * @param action Action ID that will be used for handling with {@link IMappetUIContext#getContext()}.
     * @param label Label that will be displayed in the context menu item.
     * @param color Background color highlight (in RGB hex format).
     */
    public UIComponent context(String icon, String action, String label, int color)
    {
        this.change("Context");

        this.context.add(new UIContextItem(icon, action, label, color));

        return this;
    }

    /**
     * Set the callback function that is invoked when this component's value
     * changes or is interacted with. The function receives four arguments:
     * the script event, this component, the UI context and the component ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click");
     *
     *     button.callback(function (event, component, uiContext, id)
     *     {
     *         event.send("Clicked component: " + id);
     *     });
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click");
     *
     *     button.callback(function (event, component, uiContext, id)
     *     {
     *         event.send("Clicked component: " + id);
     *     });
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param function callback function to invoke
     * @return this component
     */
    public UIComponent callback(ScriptObjectMirror function)
    {
        this.callback = function;

        return this;
    }

    /**
     * Set a callback function for a specific context menu action. The function
     * receives four arguments: the script event, this component, the UI
     * context and the context action ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.context("bubble", "greet", "Greet");
     *     label.callback("greet", function (event, component, uiContext, action)
     *     {
     *         event.send("Context action: " + action);
     *     });
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.context("bubble", "greet", "Greet");
     *     label.callback("greet", function (event, component, uiContext, action)
     *     {
     *         event.send("Context action: " + action);
     *     });
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param action context menu action ID
     * @param function callback function to invoke
     * @return this component
     */
    public UIComponent callback(String action, ScriptObjectMirror function)
    {
        this.contextCallbacks.put(action, function);

        return this;
    }

    /**
     * Add a context menu item with the given icon, action ID, label and
     * highlight color, and register a callback function invoked when that menu
     * item is selected. The callback receives four arguments: the script event,
     * this component, the UI context and the context action ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.context("remove", "delete", "Delete", 0xff0033, function (event, component, uiContext, action)
     *     {
     *         event.send("Selected action: " + action);
     *     });
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.context("remove", "delete", "Delete", 0xff0033, function (event, component, uiContext, action)
     *     {
     *         event.send("Selected action: " + action);
     *     });
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param icon Icon ID (see {@link UIIconButtonComponent})
     * @param action Action ID that will be used for handling with {@link IMappetUIContext#getContext()}
     * @param label Label that will be displayed in the context menu item
     * @param color Background color highlight (in RGB hex format)
     * @param function callback function to invoke for this action
     * @return this component
     */
    public UIComponent context(String icon, String action, String label, int color, ScriptObjectMirror function)
    {
        this.contextCallbacks.put(action, function);

        return this.context(icon, action, label, color);
    }

    /**
     * Get the callback function registered with {@link #callback(ScriptObjectMirror)},
     * or {@code null} when this component has no callback.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click");
     *
     *     button.callback(function (event, component, uiContext, id) {});
     *     c.send("Callback present: " + (button.getCallback() !== null));
     * }
     * }</pre>
     *
     * @return callback function, or null
     */
    public ScriptObjectMirror getCallback()
    {
        return this.callback;
    }

    /**
     * Get the map of context menu action IDs to their callback functions
     * registered through {@link #callback(String, ScriptObjectMirror)} or the
     * overload with a callback function.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.context("bubble", "greet", "Greet");
     *     label.callback("greet", function (event, component, uiContext, action) {});
     *
     *     var callbacks = label.getContextCallbacks();
     *
     *     c.send("Context actions: " + callbacks.keySet());
     * }
     * }</pre>
     *
     * @return map of action IDs to callback functions
     */
    public Map<String, ScriptObjectMirror> getContextCallbacks()
    {
        return this.contextCallbacks;
    }

    /**
     * Whether this component has a callback registered with
     * {@link #callback(ScriptObjectMirror)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click");
     *
     *     button.callback(function (event, component, uiContext, id) {});
     *     c.send("Has callback: " + button.hasCallback());
     * }
     * }</pre>
     *
     * @return true if a component callback is set
     */
    public boolean hasCallback()
    {
        return this.callback != null;
    }

    /**
     * Whether this component has any context menu action callbacks registered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Right-click me").id("menu");
     *
     *     label.callback("greet", function (event, component, uiContext, action) {});
     *     c.send("Has context callbacks: " + label.hasContextCallbacks());
     * }
     * }</pre>
     *
     * @return true if at least one context action callback is set
     */
    public boolean hasContextCallbacks()
    {
        return !this.contextCallbacks.isEmpty();
    }

    /* Position and size */

    /**
     * Set X in pixels relative to parent component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).wh(100, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).wh(100, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value X offset in pixels
     * @return this component
     */
    public UIComponent x(int value)
    {
        this.change("X");

        this.x.value = 0F;
        this.x.offset = value;

        return this;
    }

    /**
     * Set X relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully left, and <code>1</code> is fully right.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5).wh(100, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5).wh(100, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value relative X position from 0 to 1
     * @return this component
     */
    public UIComponent rx(float value)
    {
        return this.rx(value, 0);
    }

    /**
     * Set X relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully left, and <code>1</code> is fully right.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5, -80).ry(0.5).wh(160, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5, -80).ry(0.5).wh(160, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value Percentage how far into X.
     * @param offset Offset in pixels (can be negative).
     * @return this component
     */
    public UIComponent rx(float value, int offset)
    {
        this.change("X");

        this.x.value = value;
        this.x.offset = offset;

        return this;
    }

    /**
     * Set Y in pixels relative to parent component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(20).wh(100, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(20).wh(100, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value Y offset in pixels
     * @return this component
     */
    public UIComponent y(int value)
    {
        this.change("Y");

        this.y.value = 0F;
        this.y.offset = value;

        return this;
    }

    /**
     * Set Y relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully top, and <code>1</code> is fully bottom.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).ry(0.25).wh(100, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).ry(0.25).wh(100, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value relative Y position from 0 to 1
     * @return this component
     */
    public UIComponent ry(float value)
    {
        return this.ry(value, 0);
    }

    /**
     * Set Y relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is fully top, and <code>1</code> is fully bottom.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).ry(0.5, -20).wh(160, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).ry(0.5, -20).wh(160, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value Percentage how far into Y.
     * @param offset Offset in pixels (can be negative).
     * @return this component
     */
    public UIComponent ry(float value, int offset)
    {
        this.change("Y");

        this.y.value = value;
        this.y.offset = offset;

        return this;
    }

    /**
     * Set width in pixels.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).w(160).h(20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).w(160).h(20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value width in pixels
     * @return this component
     */
    public UIComponent w(int value)
    {
        this.change("W");

        this.w.value = 0F;
        this.w.offset = value;

        return this;
    }

    /**
     * Set width relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's width, and <code>1</code> is <code>100%</code> of parent's
     * component width.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5).rw(0.5).rh(0.1);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5).rw(0.5).rh(0.1);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value relative width from 0 to 1
     * @return this component
     */
    public UIComponent rw(float value)
    {
        return this.rw(value, 0);
    }

    /**
     * Set width relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's width, and <code>1</code> is <code>100%</code> of parent's
     * component width.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5, -80).ry(0.5).rw(0.5, -20).h(20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5, -80).ry(0.5).rw(0.5, -20).h(20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value Percentage of how wide relative to parent component.
     * @param offset Offset in pixels (can be negative).
     * @return this component
     */
    public UIComponent rw(float value, int offset)
    {
        this.change("W");

        this.w.value = value;
        this.w.offset = offset;

        return this;
    }

    /**
     * Set height in pixels.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).w(160).h(20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).y(10).w(160).h(20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value height in pixels
     * @return this component
     */
    public UIComponent h(int value)
    {
        this.change("H");

        this.h.value = 0F;
        this.h.offset = value;

        return this;
    }

    /**
     * Set height relative in percents to parent component. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's height, and <code>1</code> is <code>100%</code> of parent's
     * component height.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.25).rw(0.5).rh(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.25).rw(0.5).rh(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value relative height from 0 to 1
     * @return this component
     */
    public UIComponent rh(float value)
    {
        return this.rh(value, 0);
    }

    /**
     * Set height relative in percents to parent component with offset. Passed value should be
     * <code>0..1</code>, where <code>0</code> is element will be <code>0%</code> of
     * parent component's height, and <code>1</code> is <code>100%</code> of parent's
     * component height.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5, -10).rw(0.5).rh(0.5, -10);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.25).ry(0.5, -10).rw(0.5).rh(0.5, -10);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param value Percentage of how tall relative to parent component.
     * @param offset Offset in pixels (can be negative).
     * @return this component
     */
    public UIComponent rh(float value, int offset)
    {
        this.change("H");

        this.h.value = value;
        this.h.offset = offset;

        return this;
    }

    /**
     * Set X and Y in pixels relative to parent component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.xy(10, 20).wh(100, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.xy(10, 20).wh(100, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X offset in pixels
     * @param y Y offset in pixels
     * @return this component
     */
    public UIComponent xy(int x, int y)
    {
        return this.x(x).y(y);
    }

    /**
     * Set X and Y in pixels in percentage relative to parent component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x relative X position from 0 to 1
     * @param y relative Y position from 0 to 1
     * @return this component
     */
    public UIComponent rxy(float x, float y)
    {
        return this.rx(x).ry(y);
    }

    /**
     * Set width and height in pixels.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.xy(10, 20).wh(160, 20);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.xy(10, 20).wh(160, 20);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param w width in pixels
     * @param h height in pixels
     * @return this component
     */
    public UIComponent wh(int w, int h)
    {
        return this.w(w).h(h);
    }

    /**
     * Set relative width and height in percentage relative to parent component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.25, 0.25).rwh(0.5, 0.25);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.25, 0.25).rwh(0.5, 0.25);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param w relative width from 0 to 1
     * @param h relative height from 0 to 1
     * @return this component
     */
    public UIComponent rwh(float w, float h)
    {
        return this.rw(w).rh(h);
    }

    /**
     * Set horizontal and vertical alignment anchor.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param anchor Horizontal and vertical anchor.
     * @return this component
     */
    public UIComponent anchor(float anchor)
    {
        return this.anchor(anchor, anchor);
    }

    /**
     * Set horizontal and vertical alignment anchor.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5, 1);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rxy(0.5, 0.5).wh(160, 20).anchor(0.5, 1);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param anchorX Horizontal anchor.
     * @param anchorY Vertical anchor.
     * @return this component
     */
    public UIComponent anchor(float anchorX, float anchorY)
    {
        return this.anchorX(anchorX).anchorY(anchorY);
    }

    /**
     * Set horizontal alignment anchor.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).y(20).wh(160, 20).anchorX(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.rx(0.5).y(20).wh(160, 20).anchorX(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param anchor horizontal anchor from 0 to 1
     * @return this component
     */
    public UIComponent anchorX(float anchor)
    {
        this.change("X");

        this.x.anchor = anchor;

        return this;
    }

    /**
     * Set vertical alignment anchor.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).ry(0.5).wh(160, 20).anchorY(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello!");
     *
     *     label.x(10).ry(0.5).wh(160, 20).anchorY(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param anchor vertical anchor from 0 to 1
     * @return this component
     */
    public UIComponent anchorY(float anchor)
    {
        this.change("Y");

        this.y.anchor = anchor;

        return this;
    }

    /**
     * Set update delay in milliseconds (<code>1000</code> = <code>1</code> second).
     *
     * <p>Update delay allows to limit how frequently data gets sent from the client
     * to the hanlder script.</p>
     *
     * <pre>{@code
     *    // Assuming that ui is a IMappetUIBuilder
     *
     *    // Change text box's update delay to 1 second meaning
     *    // that a second after user didn't type anything into
     *    // the text box it will send all the data to the handler script
     *    ui.textbox().id("name").updateDelay(1000);
     * }</pre>
     */
    public UIComponent updateDelay(int updateDelay)
    {
        this.change("UpdateDelay");

        this.updateDelay = updateDelay;

        return this;
    }

    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return 0;
    }

    /**
     * Applies this component's tooltip, visibility, enabled state, margins,
     * position, size, keybinds and context menu to the given GUI element and
     * registers the element in the UI context when this component has an ID.
     * Called internally by {@link #create(Object, UIContext)} on the client and
     * returns the same configured element.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param element GUI element to configure
     * @param context UI context used to apply the component
     * @return the configured GUI element
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement apply(GuiElement element, UIContext context)
    {
        if (!this.tooltip.isEmpty())
        {
            applyTooltip(element);
        }

        element.setVisible(this.visible);
        element.setEnabled(this.enabled);

        element.marginTop(this.marginTop);
        element.marginBottom(this.marginBottom);
        element.marginLeft(this.marginLeft);
        element.marginRight(this.marginRight);

        this.x.apply(element.flex().x, context);
        this.y.apply(element.flex().y, context);
        this.w.apply(element.flex().w, context);
        this.h.apply(element.flex().h, context);

        if (!this.id.isEmpty())
        {
            context.registerElement(this.id, element, this.isDataReserved());
        }

        this.applyKeybinds(element, context);
        this.applyContext(element, context);

        return element;
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected GuiElement applyKeybinds(GuiElement element, UIContext context)
    {
        element.keys().keybinds.clear();

        for (UIKeybind keybind : this.keybinds)
        {
            Keybind key = element.keys().register(IKey.str(keybind.label), keybind.keyCode, () ->
            {
                context.sendKey(keybind.action);
            });

            List<Integer> held = new ArrayList<Integer>();

            if (keybind.isCtrl())
            {
                held.add(Keyboard.KEY_LCONTROL);
            }
            if (keybind.isShift())
            {
                held.add(Keyboard.KEY_LSHIFT);
            }
            if (keybind.isAlt())
            {
                held.add(Keyboard.KEY_LMENU);
            }

            if (!held.isEmpty())
            {
                key.held(held.stream().mapToInt(i -> i).toArray());
            }
        }

        return element;
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected boolean isDataReserved()
    {
        return false;
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTooltip(GuiElement element)
    {
        Direction direction = Direction.BOTTOM;

        if (this.tooltipDirection == 1)
        {
            direction = Direction.TOP;
        }
        else if (this.tooltipDirection == 2)
        {
            direction = Direction.RIGHT;
        }
        else if (this.tooltipDirection == 3)
        {
            direction = Direction.LEFT;
        }

        if (this.tooltip.trim().isEmpty())
        {
            element.tooltip = null;
        }
        else
        {
            element.tooltip(IKey.str(TextUtils.processColoredText(this.tooltip)), direction);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyContext(GuiElement element, UIContext context)
    {
        mchorse.mappet.client.gui.utils.UIComponentClientBridge.applyContext(this, element, context);
    }

    @Environment(EnvType.CLIENT)
    protected void resetContext(GuiElement element, UIContext context)
    {
        mchorse.mappet.client.gui.utils.UIComponentClientBridge.resetContext(this, element, context);
    }

    /* Changes API (to being able to update data from the server on the client) */

    @DiscardMethod
    protected void change(String property)
    {
        if (property != null)
        {
            this.changedProperties.add(property);
        }
    }

    @DiscardMethod
    protected void change(String... properties)
    {
        for (String property : properties)
        {
            if (property != null)
            {
                this.changedProperties.add(property);
            }
        }
    }

    /**
     * Check whether this component has any unsynced property changes.
     *
     * <pre>{@code
     * var label = mappet.createUI(c, "handler").label("Hello");
     * label.label("Hi");
     * c.send("Pending changes: " + label.hasChanges());
     * }</pre>
     *
     * @return true when at least one property was changed since the last sync
     */
    @DiscardMethod
    public boolean hasChanges()
    {
        return !this.changedProperties.isEmpty();
    }

    /**
     * Serialize this component's own properties without its child components.
     * For leaf components this is the same as {@link #serializeNBT()}; parent
     * components skip writing the {@code "Components"} list so partial
     * property updates stay small and fast.
     *
     * <pre>{@code
     * var panel = mappet.createUI(c, "handler").panel();
     * panel.label("Inside");
     * var tag = panel.getCurrent().serializeOwnNBT();
     * c.send("Own properties: " + tag.getKeys().size());
     * }</pre>
     *
     * @return NBT compound with this component's own properties only
     */
    @DiscardMethod
    public NbtCompound serializeOwnNBT()
    {
        return this.serializeNBT();
    }

    /**
     * Clear the set of changed property names tracked for syncing component
     * updates from the server to the client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello");
     *
     *     label.x(10).y(20);
     *     label.clearChanges();
     *     c.send("Pending changes: " + label.getChanges().size());
     * }
     * }</pre>
     */
    @DiscardMethod
    public void clearChanges()
    {
        this.changedProperties.clear();
    }

    /**
     * Get the names of properties changed on this component since the last
     * sync (for example {@code "X"}, {@code "Visible"} or {@code "Tooltip"}).
     * Returns an unmodifiable set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hello");
     *
     *     label.x(10).visible(false);
     *     c.send("Changed properties: " + label.getChanges());
     * }
     * }</pre>
     *
     * @return unmodifiable set of changed property names
     */
    @DiscardMethod
    public Set<String> getChanges()
    {
        return Collections.unmodifiableSet(this.changedProperties);
    }

    /**
     * Apply a partial NBT update received from the server to the client GUI
     * element: deserializes the changed properties from {@code changes} and
     * reapplies only the properties contained in that compound to the element.
     * Called internally by the client UI when a handler script modifies
     * components.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "button")
     *     {
     *         // The client applies these changes through handleChanges()
     *         uiContext.get("button").tooltip("Clicked!");
     *         uiContext.sendToPlayer();
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.getLast() === "button")
     *     {
     *         uiContext.get("button").tooltip("Clicked!");
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param context UI context used to apply changed properties
     * @param changes NBT compound containing only changed properties
     * @param element GUI element to update
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public void handleChanges(UIContext context, NbtCompound changes, GuiElement element)
    {
        this.deserializeNBT(changes);

        for (String key : changes.getKeys())
        {
            this.applyProperty(context, key, element);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        if (key.equals("Tooltip"))
        {
            this.applyTooltip(element);
        }
        else if (key.equals("Visible"))
        {
            element.setVisible(this.visible);
        }
        else if (key.equals("Enabled"))
        {
            element.setEnabled(this.enabled);
        }
        else if (key.equals("Margin"))
        {
            element.marginTop(this.marginTop);
            element.marginBottom(this.marginBottom);
            element.marginLeft(this.marginLeft);
            element.marginRight(this.marginRight);
        }
        else if (key.equals("X"))
        {
            this.x.apply(element.flex().x, context);
        }
        else if (key.equals("Y"))
        {
            this.y.apply(element.flex().y, context);
        }
        else if (key.equals("W"))
        {
            this.w.apply(element.flex().w, context);
        }
        else if (key.equals("H"))
        {
            this.h.apply(element.flex().h, context);
        }
        else if (key.equals("Keybinds"))
        {
            this.applyKeybinds(element, context);
        }
        else if (key.equals("Context"))
        {
            this.applyContext(element, context);
        }
    }

    /* Main implementation */

    /**
     * Create and return the client-side GUI element for this component using
     * the given Minecraft client instance and UI context. Implemented by each
     * component subclass and called internally when a UI is opened on the
     * client.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to create and register the component
     * @return created GUI element
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public abstract Object create(Object client, UIContext context);

    /**
     * Populate the given NBT compound with this component's current data used
     * by the UI handler. The base implementation does nothing; subclasses
     * override it to write their values under this component's ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.toggle("Enabled", true).id("enabled");
     *     var tag = mappet.createCompound();
     *
     *     toggle.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with component data
     */
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {}

    /**
     * Get child components of this component. The base implementation returns
     * an empty list; parent components like layouts override it to return their
     * children.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me");
     *     var children = button.getChildComponents();
     *
     *     c.send("Children: " + children.size());
     * }
     * }</pre>
     *
     * @return list of child components
     */
    @DiscardMethod
    public List<UIComponent> getChildComponents()
    {
        return Collections.emptyList();
    }

    /**
     * Serialize this component into a new NBT compound and return it. Equivalent
     * to creating a fresh compound and passing it to
     * {@link #serializeNBT(NbtCompound)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click");
     *     var tag = button.serializeNBT();
     *
     *     c.send("Serialized ID: " + tag.getString("Id"));
     * }
     * }</pre>
     *
     * @return NBT compound containing this component's serialized data
     */
    @DiscardMethod
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        this.serializeNBT(tag);

        return tag;
    }

    /**
     * Serialize this component's base properties into the given NBT compound:
     * ID, tooltip, visibility, enabled state, margins, position, size, update
     * delay, keybinds and context menu items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Click me").id("click").tooltip("A button");
     *     var tag = mappet.createCompound();
     *
     *     button.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        tag.putString("Id", this.id);

        NbtCompound tooltip = new NbtCompound();

        tooltip.putString("Label", this.tooltip);
        tooltip.putInt("Direction", this.tooltipDirection);

        tag.put("Tooltip", tooltip);

        tag.putBoolean("Visible", this.visible);
        tag.putBoolean("Enabled", this.enabled);

        NbtList margins = new NbtList();

        margins.add(NbtInt.of(this.marginTop));
        margins.add(NbtInt.of(this.marginBottom));
        margins.add(NbtInt.of(this.marginLeft));
        margins.add(NbtInt.of(this.marginRight));

        tag.put("Margin", margins);
        tag.put("X", this.x.serializeNBT());
        tag.put("Y", this.y.serializeNBT());
        tag.put("W", this.w.serializeNBT());
        tag.put("H", this.h.serializeNBT());
        tag.putInt("UpdateDelay", this.updateDelay);

        NbtList keybinds = new NbtList();

        for (UIKeybind keybind : this.keybinds)
        {
            keybinds.add(keybind.serializeNBT());
        }

        tag.put("Keybinds", keybinds);

        NbtList context = new NbtList();

        for (UIContextItem contextItem : this.context)
        {
            context.add(contextItem.serializeNBT());
        }

        tag.put("Context", context);
    }

    /**
     * Deserialize this component's base properties from the given NBT
     * compound, only overwriting fields that are present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = mappet.createUI(c, "handler").button("OK").id("confirm").tooltip("Confirm action");
     *     var tag = mappet.createCompound();
     *
     *     source.serializeNBT(tag.getNbtCompound());
     *
     *     var target = mappet.createUI(c, "handler").button("Placeholder");
     *
     *     target.deserializeNBT(tag.getNbtCompound());
     *
     *     var check = mappet.createCompound();
     *
     *     target.serializeNBT(check.getNbtCompound());
     *     c.send(check.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Id"))
        {
            this.id = tag.getString("Id");
        }

        if (tag.contains("Tooltip", Constants.NBT.TAG_COMPOUND))
        {
            NbtCompound tooltip = tag.getCompound("Tooltip");

            this.tooltip = tooltip.getString("Label");
            this.tooltipDirection = tooltip.getInt("Direction");
        }

        if (tag.contains("Visible"))
        {
            this.visible = tag.getBoolean("Visible");
        }

        if (tag.contains("Enabled"))
        {
            this.enabled = tag.getBoolean("Enabled");
        }

        if (tag.contains("Margin"))
        {
            NbtList margins = tag.getList("Margin", Constants.NBT.TAG_INT);

            if (margins.size() >= 4)
            {
                this.marginTop = margins.getInt(0);
                this.marginBottom = margins.getInt(1);
                this.marginLeft = margins.getInt(2);
                this.marginRight = margins.getInt(3);
            }
        }

        if (tag.contains("X"))
        {
            this.x.deserializeNBT(tag.getCompound("X"));
        }
        if (tag.contains("Y"))
        {
            this.y.deserializeNBT(tag.getCompound("Y"));
        }
        if (tag.contains("W"))
        {
            this.w.deserializeNBT(tag.getCompound("W"));
        }
        if (tag.contains("H"))
        {
            this.h.deserializeNBT(tag.getCompound("H"));
        }

        if (tag.contains("UpdateDelay"))
        {
            this.updateDelay = tag.getInt("UpdateDelay");
        }

        if (tag.contains("Keybinds"))
        {
            this.keybinds.clear();

            NbtList keybinds = tag.getList("Keybinds", Constants.NBT.TAG_COMPOUND);

            for (int i = 0, c = keybinds.size(); i < c; i++)
            {
                UIKeybind keybind = new UIKeybind();

                keybind.deserializeNBT(keybinds.getCompound(i));
                this.keybinds.add(keybind);
            }
        }

        if (tag.contains("Context"))
        {
            this.context.clear();

            NbtList context = tag.getList("Context", Constants.NBT.TAG_COMPOUND);

            for (int i = 0, c = context.size(); i < c; i++)
            {
                UIContextItem contextItem = new UIContextItem();

                contextItem.deserializeNBT(context.getCompound(i));
                this.context.add(contextItem);
            }
        }
    }
}
