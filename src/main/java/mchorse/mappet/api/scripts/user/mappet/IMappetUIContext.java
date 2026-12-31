package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.components.UIComponent;

import java.util.List;

/**
 * This interface represents an UI context, which is an object that
 * stores UI data when player has opened custom GUI made with
 * {@link IMappetUIBuilder}.
 *
 * <p>It's usually available after the UI has been sent using {@link IScriptPlayer#openUI(IMappetUIBuilder)}
 * in the handler function.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var button = ui.button("Push me").id("button");
 *
 *        // Place a button in the middle of the screen
 *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *
 *        // Do something with UI context...
 *    }
 * }</pre>
 */
public interface IMappetUIContext
{
    /**
     * Get the NBT compound of the UI data.
     *
     * <p>This data is formed by the UI components that have ID. The data will
     * be populated only when the UI elements will actually change their values.
     * Until then this data will be empty.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var name = ui.textbox().id("name");
     *        var lastname = ui.textbox().id("lastname");
     *
     *        // Place two text fields in the middle of the screen
     *        name.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *        lastname.rx(0.5).ry(0.5, 25).wh(140, 20).anchor(0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        // If the user will input first in the name text box, the data
     *        // will be just {name:"John"}. If the user will input first
     *        // the lastname, then the data will be {lastname:"Appleseed"}.
     *        // Once both fields will be edited, you'll get:
     *        // {name:"John",lastname:"Appleseed"}
     *        c.send(uiContext.getData().stringify());
     *    }
     * }</pre>
     */
    public INBTCompound getData();

    /**
     * Returns the UI data converted into a real JavaScript object.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getDataJS();
     *
     *     c.send("Name: " + data.name);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var data = uiContext.getDataJS();
     *
     *     c.send("Name: " + data.name);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return UI data as a JavaScript object
     */
    public Object getDataJS();

    /**
     * Returns the current value of the given UI data ID converted to a JS
     * value, or the fallback when the ID is missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var name = uiContext.getValue("name", "Player");
     *
     *     c.send("Hello, " + name + "!");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var name = uiContext.getValue("name", "Player");
     *
     *     c.send("Hello, " + name + "!");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing
     * @return value converted to JS, or the fallback
     */
    public Object getValue(String id, Object fallback);

    /**
     * Returns the current value of the given UI data ID as an integer, or the
     * fallback when the ID is missing or its value is not numeric.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var hp = uiContext.getInt("hp", 0);
     *
     *     c.send("HP: " + hp);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var hp = uiContext.getInt("hp", 0);
     *
     *     c.send("HP: " + hp);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing or not numeric
     * @return integer value, or the fallback
     */
    public int getInt(String id, int fallback);

    /**
     * Returns the current value of the given UI data ID as a double, or the
     * fallback when the ID is missing or its value is not numeric.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var speed = uiContext.getDouble("speed", 1.0);
     *
     *     c.send("Speed: " + speed);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var speed = uiContext.getDouble("speed", 1.0);
     *
     *     c.send("Speed: " + speed);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing or not numeric
     * @return double value, or the fallback
     */
    public double getDouble(String id, double fallback);

    /**
     * Returns the current value of the given UI data ID as a boolean, or the
     * fallback when the ID is missing or its value is not boolean-like.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var enabled = uiContext.getBoolean("enabled", false);
     *
     *     c.send("Enabled: " + enabled);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var enabled = uiContext.getBoolean("enabled", false);
     *
     *     c.send("Enabled: " + enabled);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing or not boolean-like
     * @return boolean value, or the fallback
     */
    public boolean getBoolean(String id, boolean fallback);

    /**
     * Returns the current value of the given UI data ID as a string, or the
     * fallback when the ID is missing or its value is not a string or number.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var name = uiContext.getString("name", "Player");
     *
     *     c.send("Hello, " + name + "!");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var name = uiContext.getString("name", "Player");
     *
     *     c.send("Hello, " + name + "!");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing or not a string
     * @return string value, or the fallback
     */
    public String getString(String id, String fallback);

    /**
     * Returns the current value of the given UI data ID as a list of strings,
     * or the fallback when the ID is missing or its value is not a list.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var tags = uiContext.getStrings("tags", null);
     *
     *     if (tags != null)
     *     {
     *         for (var i = 0; i < tags.size(); i++)
     *         {
     *             c.send("Tag: " + tags.get(i));
     *         }
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var tags = uiContext.getStrings("tags", null);
     *
     *     if (tags != null)
     *     {
     *         for (var i = 0; i < tags.size(); i++)
     *         {
     *             c.send("Tag: " + tags.get(i));
     *         }
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param fallback value returned when the ID is missing or not a list
     * @return list of strings, or the fallback
     */
    public List<String> getStrings(String id, List<String> fallback);

    /**
     * Whether UI data contains a value for the given ID. This is an alias for
     * {@link #has(String)}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var hp = uiContext.getInt("hp", 0);
     *
     *     c.send("Has HP: " + uiContext.hasValue("hp"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var hp = uiContext.getInt("hp", 0);
     *
     *     c.send("Has HP: " + uiContext.hasValue("hp"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @return whether the data contains a value for the given ID
     */
    public boolean hasValue(String id);

    /**
     * Sets a UI data value (accepts JS values, NBT values and primitives).
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     uiContext.setValue("score", 42);
     *     uiContext.setValue("title", "Welcome");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     uiContext.setValue("score", 42);
     *     uiContext.setValue("title", "Welcome");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @param value value to store; {@code null} removes the entry
     */
    public void setValue(String id, Object value);

    /**
     * Whether UI data contains the given ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.has("name"))
     *     {
     *         c.send("Name is present: " + uiContext.getValue("name", ""));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.has("name"))
     *     {
     *         c.send("Name is present: " + uiContext.getValue("name", ""));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id UI data ID
     * @return whether the data contains the given ID
     */
    public boolean has(String id);

    /**
     * IDs present in current UI data.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var ids = uiContext.getIds();
     *
     *     for (var i = 0; i < ids.size(); i++)
     *     {
     *         c.send("UI field: " + ids.get(i));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var ids = uiContext.getIds();
     *
     *     for (var i = 0; i < ids.size(); i++)
     *     {
     *         c.send("UI field: " + ids.get(i));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return list of IDs present in UI data
     */
    public List<String> getIds();

    /**
     * Clears all UI data.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     uiContext.resetData();
     *     c.send("Remaining fields: " + uiContext.getIds().size());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     uiContext.resetData();
     *     c.send("Remaining fields: " + uiContext.getIds().size());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void resetData();

    /**
     * Whether the UI is still open (not closed).
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.isOpen())
     *     {
     *         c.send("The UI is still open");
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.isOpen())
     *     {
     *         c.send("The UI is still open");
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return whether the UI is still open
     */
    public boolean isOpen();

    /**
     * Closes the UI.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.isOpen())
     *     {
     *         uiContext.close();
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.isOpen())
     *     {
     *         uiContext.close();
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void close();

    /**
     * Returns whether the UI was just closed.
     *
     * <p>The return value is <code>true</code> only when the user closed the
     * screen, and the UI context is about to get cleared from the player.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var button = ui.button("Push me").id("button");
     *
     *        // Place a button in the middle of the screen
     *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        // Check if the user closed the screen
     *        if (uiContext.isClosed())
     *        {
     *            // Do something with the data
     *            c.getSubject().send("Welcome back to the world!");
     *        }
     *    }
     * }</pre>
     */
    public boolean isClosed();

    /**
     * Get the ID of last edited UI component.
     *
     * <p>If there were multiple UI elements were changed (see {@link UIComponent#updateDelay(int)}),
     * then only the last one will be provided.</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var title = ui.label("...").id("title");
     *        var name = ui.textbox().id("name");
     *        var lastname = ui.textbox().id("lastname");
     *
     *        // Place two text fields in the middle of the screen
     *        name.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *        lastname.rx(0.5).ry(0.5, 25).wh(140, 20).anchor(0.5);
     *        title.rx(0.5).y(20).wh(140, 20).anchorX(0.5);
     *        title.labelAnchor(0.5, 0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *        var last = uiContext.getLast();
     *
     *        // Depending on the last value, update the title accordingly
     *        if (last === "name")
     *        {
     *            uiContext.get("title").label("Name: " + uiContext.getData().getString("name"));
     *        }
     *        else if (last === "lastname")
     *        {
     *            uiContext.get("title").label("Last name: " + uiContext.getData().getString("lastname"));
     *        }
     *    }
     * }</pre>
     */
    public String getLast();

    /**
     * Get the ID of the last pressed hot key.
     *
     * <p>If no keybind was pressed, it will be an empty string (<code>""</code>).
     * See {@link UIComponent#keybind(int, String, String, boolean, boolean, boolean)} method
     * for an example.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getSubject().getUIContext().getHotkey();
     *
     *     if (hotkey !== "")
     *     {
     *         c.send("Pressed hotkey: " + hotkey);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().getUIContext().getHotkey();
     *
     *     if (hotkey !== "")
     *     {
     *         c.send("Pressed hotkey: " + hotkey);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return ID of the last pressed hotkey, or an empty string
     */
    public String getHotkey();

    /**
     * Get the ID of the last context menu item.
     *
     * <p>If no context menu was activated, it will be an empty string (<code>""</code>).
     * See {@link UIComponent#context(String, String, String, int)} method for an example.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var action = uiContext.getContext();
     *
     *     if (action !== "")
     *     {
     *         c.send("Context menu action: " + action);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var action = uiContext.getContext();
     *
     *     if (action !== "")
     *     {
     *         c.send("Context menu action: " + action);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return ID of the last context menu action, or an empty string
     */
    public String getContext();

    /**
     * Handle callbacks registered on UI components.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext != null)
     *     {
     *         uiContext.handleCallbacks(c);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext != null)
     *     {
     *         uiContext.handleCallbacks(c);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param event script event passed to the registered callbacks
     */
    public void handleCallbacks(IScriptEvent event);

    /* Server side modification */

    /**
     * Returns a UI component by given ID or <code>null</code>. You can use this
     * in the handler script of the UI to change certain properties.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var button = ui.button("Push me").id("button");
     *
     *        // Place a button in the middle of the screen
     *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        if (uiContext.getLast() === "button")
     *        {
     *            uiContext.get("button").label("Push me harder!");
     *        }
     *    }
     * }</pre>
     */
    public UIComponent get(String id);

    /**
     * Sends UI changes to the player.
     *
     * <p>If you edited the UI context's component data using {@link IMappetUIContext#get(String)}
     * outside of the UI handler script (UI context, after executing the handler script, sends the
     * changed data afterwards automatically), you need to manually send the data to the player
     * using this function.</p>
     *
     * <pre>{@code
     *    // ui.js
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var button = ui.button("Push me").id("button");
     *
     *        // Place a button in the middle of the screen
     *        button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    // other.js
     *    function main(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        // Assuming that UI context is still present (i.e. the UI is still open)
     *        if (uiContext)
     *        {
     *            uiContext.get("button").label("Too late!");
     *            uiContext.sendToPlayer();
     *        }
     *    }
     * }</pre>
     */
    public void sendToPlayer();
}