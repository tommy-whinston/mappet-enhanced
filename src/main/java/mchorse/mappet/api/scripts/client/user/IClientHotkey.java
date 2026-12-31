package mchorse.mappet.api.scripts.client.user;

/**
 * Dynamic client hotkey registered from a script.
 *
 * <p>Obtained from {@code c.getClient().registerHotkey(...)}. A hotkey can be
 * enabled or disabled, queried for its pressed state and unregistered when it
 * is no longer needed.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var client = c.getClient();
 *     var hotkey = client.registerHotkey("menu", 34, c.getScript(), "onKey", false, false);
 *
 *     hotkey.setEnabled(true);
 *     c.send("Hotkey " + hotkey.getId() + " uses key code " + hotkey.getKeyCode());
 *     c.send("Enabled: " + hotkey.isEnabled() + ", pressed: " + hotkey.isPressed());
 *
 *     hotkey.setEnabled(false);
 *     hotkey.unregister();
 *     c.send("Hotkeys left: " + client.getHotkeys().size());
 * }
 * }</pre>
 */
public interface IClientHotkey
{
    /**
     * Get the unique ID of this hotkey. Auto-registered hotkeys receive a
     * generated ID such as {@code hotkey_1}, while an explicit ID can be
     * passed when registering the hotkey.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("my_hotkey", 34, c.getScript(), "onKey", false, false);
     *
     *     c.send("Registered hotkey: " + hotkey.getId());
     * }
     * }</pre>
     *
     * @return hotkey ID
     */
    String getId();

    /**
     * Legacy LWJGL2 key code of this hotkey.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("menu", 34, c.getScript(), "onKey", false, false);
     *
     *     c.send("Key code: " + hotkey.getKeyCode());
     * }
     * }</pre>
     *
     * @return legacy LWJGL2 key code
     */
    int getKeyCode();

    /**
     * Check whether this hotkey is currently held down. Disabled or
     * unregistered hotkeys always report {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkeys = c.getClient().getHotkeys();
     *
     *     if (hotkeys.size() > 0 && hotkeys.get(0).isPressed())
     *     {
     *         c.send("First hotkey is pressed");
     *     }
     * }
     * }</pre>
     *
     * @return true while the hotkey is pressed
     */
    boolean isPressed();

    /**
     * Check whether this hotkey is enabled and still registered. Only enabled
     * hotkeys trigger their callback function.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("my_hotkey", 34, c.getScript(), "onKey", false, false);
     *
     *     c.send("Enabled: " + hotkey.isEnabled());
     *     hotkey.setEnabled(false);
     *     c.send("Enabled after toggle: " + hotkey.isEnabled());
     * }
     * }</pre>
     *
     * @return true if this hotkey is enabled
     */
    boolean isEnabled();

    /**
     * Enable or disable this hotkey. Disabling also clears its pressed state;
     * disabled hotkeys do not call their callback until enabled again.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("my_hotkey", 34, c.getScript(), "onKey", false, false);
     *
     *     hotkey.setEnabled(false);
     * }
     * }</pre>
     *
     * @param enabled true to enable the hotkey, false to disable it
     */
    void setEnabled(boolean enabled);

    /**
     * Unregister this hotkey and remove it from the client's active hotkey
     * list. After unregistering it no longer receives input.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hotkey = c.getClient().registerHotkey("my_hotkey", 34, c.getScript(), "onKey", false, false);
     *
     *     hotkey.unregister();
     *     c.send("Remaining hotkeys: " + c.getClient().getHotkeys().size());
     * }
     * }</pre>
     */
    void unregister();
}
