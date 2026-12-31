package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IClientHotkey;

/**
 * Dynamic hotkey registered from a client script.
 */
public class ClientHotkeyImpl implements IClientHotkey
{
    private final String id;
    private final int keyCode;
    private final String script;
    private final String function;
    private final boolean toggle;
    private final boolean activeInGui;
    private boolean enabled = true;
    private boolean pressed;
    private boolean unregistered;

    public ClientHotkeyImpl(String id, int keyCode, String script, String function, boolean toggle, boolean activeInGui)
    {
        this.id = id;
        this.keyCode = keyCode;
        this.script = script;
        this.function = function;
        this.toggle = toggle;
        this.activeInGui = activeInGui;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public int getKeyCode()
    {
        return this.keyCode;
    }

    @Override
    public boolean isPressed()
    {
        return this.pressed;
    }

    @Override
    public boolean isEnabled()
    {
        return this.enabled && !this.unregistered;
    }

    @Override
    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;

        if (!enabled)
        {
            this.pressed = false;
        }
    }

    @Override
    public void unregister()
    {
        this.unregistered = true;
        ClientScriptInput.unregister(this);
    }

    public String getScript()
    {
        return this.script;
    }

    public String getFunction()
    {
        return this.function;
    }

    public boolean isToggle()
    {
        return this.toggle;
    }

    public boolean isActiveInGui()
    {
        return this.activeInGui;
    }

    public boolean isUnregistered()
    {
        return this.unregistered;
    }

    public void setPressed(boolean pressed)
    {
        this.pressed = pressed;
    }
}
