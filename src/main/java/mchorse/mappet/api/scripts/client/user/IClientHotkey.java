package mchorse.mappet.api.scripts.client.user;

/**
 * Dynamic client hotkey registered from a script.
 */
public interface IClientHotkey
{
    String getId();

    /** Legacy LWJGL2 key code of this hotkey. */
    int getKeyCode();

    boolean isPressed();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    void unregister();
}
